"""Reconcile trusted site builds on main. Never import or execute a preview."""
import io
import json
import os
import re
import shutil
import stat
import subprocess
import sys
import zipfile
from datetime import datetime, timedelta, timezone
from pathlib import Path
from urllib.parse import urlencode

REPO = os.getenv('GITHUB_REPOSITORY', 'bwoester/cold-frontier')
REF = 'refs/heads/pages-snapshots'
LIMIT = 950_000_000


def git(*args, data=None):
    return subprocess.check_output(['git', *args], input=data)


def api(path, payload=None):
    cmd = ['gh', 'api', f'repos/{REPO}/{path}']
    if payload is not None:
        cmd += ['--input', '-']
    return json.loads(subprocess.check_output(
        cmd, input=None if payload is None else json.dumps(payload).encode()))


def pages(path):
    for page in range(1, 10000):
        items = api(f'{path}&per_page=100&page={page}')
        yield from items
        if len(items) < 100:
            return


def output(key, value):
    with open(os.environ['GITHUB_OUTPUT'], 'a') as f:
        print(key + '=' + json.dumps(value, separators=(',', ':')), file=f)


def trusted(pr):
    head = pr['head']
    return (pr['state'] == 'open' and pr['base']['ref'] == 'main'
            and (head['repo'] or {}).get('full_name') == REPO
            and pr['user']['login'] == REPO.split('/')[0]
            and re.fullmatch('[0-9a-f]{40}', head['sha']) is not None)


def eligible(pr):
    # A passing merge check is required, including for drafts opened before rollout.
    query = urlencode(dict(event='pull_request', head_sha=pr['head']['sha'],
                           branch=pr['head']['ref'], per_page=100))
    runs = api('actions/workflows/pages.yml/runs?' + query)['workflow_runs']
    for run in runs:
        if (run['head_repository'] or {}).get('full_name') != REPO:
            continue
        if any(p['number'] == pr['number'] for p in run['pull_requests']):
            return run['conclusion'] == 'success'
    return False


def load():
    ref = git('ls-remote', 'origin', REF).split()
    if not ref:
        return '', {}
    git('fetch', '--depth=1', 'origin', REF)
    old = git('rev-parse', 'FETCH_HEAD').decode().strip()
    return old, json.loads(git('show', old + ':manifest.json'))


def plan():
    _, state = load()
    result = []
    for pr in pages('pulls?state=open&base=main'):
        number, sha = str(pr['number']), pr['head']['sha']
        if trusted(pr) and state.get(number, {}).get('sha') != sha and eligible(pr):
            result.append(dict(number=number, sha=sha))
    output('previews', result)


def save(old, state, archives):
    # Only fixed filenames and numeric slots enter Git. Replace the snapshot
    # without keeping a growing reachable history of compressed builds.
    entries = []
    for name, data in [('manifest.json', json.dumps(state).encode()), *archives.items()]:
        blob = git('hash-object', '-w', '--stdin', data=data).strip()
        entries.append(b'100644 blob ' + blob + b'\t' + name.encode() + b'\n')
    tree = git('mktree', data=b''.join(entries)).decode().strip()
    commit = git('-c', 'user.name=github-actions[bot]', '-c',
                 'user.email=41898282+github-actions[bot]@users.noreply.github.com',
                 'commit-tree', tree, '-m', 'Store latest verified Pages snapshots').decode().strip()
    git('push', f'--force-with-lease={REF}:{old}', 'origin', f'{commit}:{REF}')


def download(run_id, name):
    items = api(f'actions/runs/{run_id}/artifacts?name={name}')['artifacts']
    for item in items:
        if item['name'] == name and not item['expired']:
            if item['size_in_bytes'] > 95_000_000:
                raise ValueError('Snapshot too large for Git')
            return subprocess.check_output([
                'gh', 'api', f"repos/{REPO}/actions/artifacts/{item['id']}/zip"])
    return None


def extract(data, target, slot, sha, budget):
    # Process ZIP entries as regular files, never as links or commands.
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        for entry in archive.infolist():
            parts = entry.filename.rstrip('/').split('/')
            if (any(not p or p.startswith('.') or '\\' in p for p in parts)
                    or parts[0] == 'pr' or stat.S_ISLNK(entry.external_attr >> 16)):
                raise ValueError(entry.filename)
            if entry.is_dir():
                continue
            budget -= entry.file_size
            if budget < 0:
                raise ValueError('Combined Pages size limit exceeded')
            path = target.joinpath(*parts)
            path.parent.mkdir(parents=True, exist_ok=True)
            with archive.open(entry) as src, path.open('xb') as dest:
                shutil.copyfileobj(src, dest)
    for name in ['index.html', 'docs/index.html', 'storybook/index.html', 'storybook/iframe.html']:
        if not (target / name).is_file():
            raise ValueError(f'Missing {name}')
    if slot != 'main':
        for path in target.rglob('*.html'):
            if path.name == 'iframe.html':
                continue
            html = path.read_text()
            label = f'PR #{slot} · {sha[:12]}'
            if path == target / 'storybook/index.html':
                # Storybook owns the viewport and updates its title dynamically.
                badge = f'<div style="position:fixed;right:4px;bottom:2px;z-index:9999;pointer-events:none;background:#13243a;color:white;font:12px monospace;padding:3px">{label}</div>'
                html = html.replace('</body>', badge + '</body>')
            else:
                html = re.sub(r'(<body\b[^>]*>)', r'\1' + f'<div style="background:#13243a;color:white;text-align:center">{label}</div>', html, count=1)
            path.write_text(html)
    return budget


def expired(pr, now):
    return (pr['state'] == 'closed' and pr['closed_at'] is not None
            and datetime.fromisoformat(pr['closed_at']) + timedelta(days=7) <= now)


def main_candidate(previous):
    runs = api('actions/workflows/pages.yml/runs?branch=main&status=success&per_page=100')
    for run in sorted(runs['workflow_runs'], key=lambda r: r['run_number'], reverse=True):
        if run['event'] not in ('push', 'workflow_dispatch'):
            continue
        if run['run_number'] <= previous.get('run', 0):
            return None
        sha = run['head_sha']
        if api(f'compare/{sha}...main')['status'] not in ('ahead', 'identical'):
            continue
        data = download(run['id'], f"checked-main-{run['run_attempt']}")
        if data:
            return dict(sha=sha, run=run['run_number']), data
    return None


def assemble():
    old, state = load()
    before = state.copy()
    archives = {}
    candidate = main_candidate(state.get('main', {}))
    if candidate:
        state['main'], archives['main.zip'] = candidate
    if 'main' not in state:
        print('Waiting for the first successful main build')
        return
    for item in json.loads(os.environ['PREVIEWS']):
        number, sha = item['number'], item['sha']
        data = download(os.environ['GITHUB_RUN_ID'],
                        f"preview-{number}-{sha}-{os.environ['GITHUB_RUN_ATTEMPT']}")
        if data:
            pr = api('pulls/' + number)
            if trusted(pr) and pr['head']['sha'] == sha and eligible(pr):
                state[number] = dict(sha=sha)
                archives[number + '.zip'] = data
    checks = []
    for number in list(state):
        if number == 'main':
            continue
        if not re.fullmatch('[1-9][0-9]*', number):
            raise ValueError(number)
        pr = api('pulls/' + number)
        if os.getenv('CLEANUP') == 'true' and expired(pr, datetime.now(timezone.utc)):
            del state[number]
            archives.pop(number + '.zip', None)
        elif trusted(pr) and pr['head']['sha'] == state[number]['sha']:
            checks.append(dict(number=number, sha=state[number]['sha']))
    if state == before and os.environ['GITHUB_EVENT_NAME'] == 'workflow_run':
        return
    budget = LIMIT
    root = Path('public-site')
    root.mkdir()
    for slot, info in state.items():
        name = slot + '.zip'
        if name not in archives:
            archives[name] = git('show', old + ':' + name)
        target = root if slot == 'main' else root / 'pr' / slot
        budget = extract(archives[name], target, slot, info['sha'], budget)
    if state != before:
        save(old, state, archives)
    output('deploy', True)
    output('checks', checks)


def links():
    for item in json.loads(os.environ['CHECKS']):
        number, sha = item['number'], item['sha']
        pr = api('pulls/' + number)
        if not trusted(pr) or pr['head']['sha'] != sha:
            continue
        url = os.environ['SITE'].rstrip('/') + '/pr/' + number + '/'
        name = 'Project site preview #' + number
        existing = api(f'commits/{sha}/check-runs?' + urlencode(dict(check_name=name)))
        if any(c['details_url'] == url for c in existing['check_runs']):
            continue
        api('check-runs', dict(name=name, head_sha=sha, status='completed',
            conclusion='success', details_url=url, output=dict(
                title=f'PR #{number} · {sha[:12]}',
                summary=f'[Preview]({url}) · [Documentation]({url}docs/) · [Storybook]({url}storybook/)')))


if __name__ == '__main__':
    {'plan': plan, 'assemble': assemble, 'links': links}[sys.argv[1]]()
