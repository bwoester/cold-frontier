"""Plan checked builds, admit one directory at a time and link the deployed tree."""
import json
import os
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import urlencode

REPO = os.getenv('GITHUB_REPOSITORY', 'bwoester/cold-frontier')
# Reserve room for main even if previews arrive first. Leave space for tar headers.
MAIN_LIMIT = 200_000_000
PREVIEW_LIMIT = 750_000_000


def api(path, payload=None):
    cmd = ['gh', 'api', f'repos/{REPO}/{path}']
    if payload is not None:
        cmd += ['--input', '-']
    return json.loads(subprocess.check_output(
        cmd, input=None if payload is None else json.dumps(payload).encode()))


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
    query = urlencode(dict(event='pull_request', head_sha=pr['head']['sha'],
                           branch=pr['head']['ref'], per_page=100))
    runs = api('actions/workflows/pages.yml/runs?' + query)['workflow_runs']
    for run in runs:
        if (run['head_repository'] or {}).get('full_name') != REPO:
            continue
        if any(p['number'] == pr['number'] for p in run['pull_requests']):
            return run['conclusion'] == 'success'
    return False


def branch():
    """Fetch only the shared branch tip. A missing branch is normal on first use."""
    git = ['git', '-c', 'credential.helper=!gh auth git-credential']
    if not subprocess.check_output(git + ['ls-remote', 'origin', 'refs/heads/gh-pages']):
        return {}
    subprocess.run(git + ['fetch', '--depth=1', 'origin', 'refs/heads/gh-pages'], check=True)
    records = subprocess.check_output(['git', 'ls-tree', '-rlz', 'FETCH_HEAD']).split(b'\0')
    sizes = {}
    for record in filter(None, records):
        meta, name = record.split(b'\t', 1)
        if not meta.startswith(b'100'):
            raise ValueError('Only regular files may be published')
        sizes[name.decode()] = int(meta.split()[-1])
    return sizes


def revision(files, path):
    if path not in files:
        return {}
    return json.loads(subprocess.check_output(['git', 'show', 'FETCH_HEAD:' + path]))


def preview_numbers(files):
    return {int(match[1]) for path in files
            if (match := re.fullmatch(r'pr/([1-9][0-9]*)/revision\.json', path))}


def closed(number):
    # A missing list entry, 404 or permission error is never evidence of closure.
    pr = api(f'pulls/{number}')
    if pr['number'] != number or pr['state'] not in ('open', 'closed'):
        raise ValueError(f'Cannot verify PR #{number}')
    return pr['state'] == 'closed'


def plan():
    files = branch()
    missing = preview_numbers(files)
    # Reconcile every open PR. GitHub may coalesce pending workflow runs.
    previews = []
    pulls = subprocess.check_output(['gh', 'api', '--paginate', '--jq', '.[] | @json',
                                     f'repos/{REPO}/pulls?state=open&base=main&per_page=100'])
    for line in pulls.splitlines():
        pr = json.loads(line)
        number, sha = pr['number'], pr['head']['sha']
        missing.discard(number)
        if trusted(pr) and revision(files, f'pr/{number}/revision.json').get('sha') != sha and eligible(pr):
            previews.append(dict(number=number, sha=sha, target=f'pr/{number}',
                                 run=os.environ['GITHUB_RUN_ID'],
                                 artifact=f"preview-{number}-{sha}-{os.environ['GITHUB_RUN_ATTEMPT']}"))

    # Reconcile the entire stored inventory even if a close event was coalesced.
    writes = [dict(number=n, target=f'pr/{n}', remove=True) for n in sorted(missing)]
    writes.extend(previews)
    last = revision(files, 'revision.json').get('build', 0)
    runs = api('actions/workflows/pages.yml/runs?branch=main&status=success&per_page=100')
    for run in sorted(runs['workflow_runs'], key=lambda r: r['run_number'], reverse=True):
        if run['event'] not in ('push', 'workflow_dispatch') or run['run_number'] <= last:
            continue
        sha = run['head_sha']
        if api(f'compare/{sha}...main')['status'] in ('ahead', 'identical'):
            writes.insert(0, dict(number=0, sha=sha, target='', build=run['run_number'],
                                  run=run['id'], artifact=f"checked-main-{run['run_attempt']}"))
            break
    output('previews', previews)
    output('writes', writes)
    # A prior run may have stored changes and then failed to deploy them.
    output('bundle', bool(writes) or 'revision.json' in files)


def label(site, number, sha):
    badge = (f'<div style="background:#13243a;color:white;font:12px monospace;padding:3px;'
             f'text-align:center">PR #{number} · {sha[:12]}</div>')
    for path in site.rglob('*.html'):
        if path == site / 'storybook/index.html':
            # Keep the story canvas untouched.
            overlay = '<div style="position:fixed;right:4px;bottom:2px;z-index:9999;pointer-events:none">'
            html = path.read_text().replace('</body>', overlay + badge + '</div></body>')
        elif path.name != 'iframe.html':
            html = re.sub(r'(<body\b[^>]*>)', r'\1' + badge, path.read_text(), count=1)
        else:
            continue
        path.write_text(html)


def download(item, site):
    subprocess.run(['gh', 'run', 'download', str(item['run']), '--name', item['artifact'],
                    '--dir', str(site)], check=True)


def prepare(item):
    """Each writer has its own runner. Only a complete, current site reaches the action."""
    number = item['number']
    site = Path('candidate')
    if item.get('remove'):
        if type(number) is not int or number <= 0 or item['target'] != f'pr/{number}':
            raise ValueError('Unsafe removal target')
        # JamesIves clean mirrors this empty directory only into pr/N/.
        site.mkdir()
        return closed(number)

    sha = item['sha']
    download(item, site)
    for name in ['index.html', 'docs/index.html', 'storybook/index.html', 'storybook/iframe.html']:
        if not (site / name).is_file():
            raise ValueError(f'Missing {name}')
    for path in site.rglob('*'):
        # The writer preserves CNAME even when cleaning an empty target.
        if (path.is_symlink() or path.name == 'CNAME' or path.name.startswith('.')
                or '\\' in path.name or path == site / 'pr'
                or not (path.is_file() or path.is_dir())):
            raise ValueError('Unexpected site entry')
    if number:
        label(site, number, sha)
    (site / 'revision.json').write_text(json.dumps(dict(sha=sha, build=item.get('build'))))
    size = sum(path.stat().st_size for path in site.rglob('*') if path.is_file())
    files = branch()
    if not number:
        if size > MAIN_LIMIT:
            raise ValueError('Main exceeds the reserved budget')
        # A partial rerun can reuse an earlier plan.
        return item['build'] > revision(files, 'revision.json').get('build', 0)

    # Charge all other retained PRs, excluding the version being replaced.
    retained = sum(n for path, n in files.items()
                   if path.startswith('pr/') and not path.startswith(f'pr/{number}/'))
    if size + retained > PREVIEW_LIMIT:
        raise ValueError('Combined preview budget exceeded')
    # A rerun can change the check result even if the PR head is unchanged.
    pr = api(f'pulls/{number}')
    return trusted(pr) and pr['head']['sha'] == sha and eligible(pr)


def verify(revision, writes):
    """Reject a stale bundle, including a close or reopen during this run."""
    files = branch()
    if 'revision.json' not in files or subprocess.check_output(
            ['git', 'rev-parse', 'FETCH_HEAD'], text=True).strip() != revision:
        raise ValueError('Storage branch changed since bundling')
    current = preview_numbers(files)
    removed = {item['number'] for item in writes if item.get('remove')} - current
    for number in sorted(current | removed):
        if closed(number) != (number in removed):
            raise ValueError(f'PR #{number} changed state. Reconcile again.')


def links():
    for path in Path('site/pr').glob('*/revision.json'):
        number = path.parent.name
        sha = json.loads(path.read_text())['sha']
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
    if sys.argv[1] == 'prepare':
        output('accepted', prepare(json.loads(os.environ['ITEM'])))
    elif sys.argv[1] == 'verify':
        verify(os.environ['REVISION'], json.loads(os.environ['WRITES']))
    else:
        {'plan': plan, 'links': links}[sys.argv[1]]()
