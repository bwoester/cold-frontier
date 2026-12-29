import json
import os
import subprocess
import tempfile
import unittest
from contextlib import chdir
from pathlib import Path
from unittest.mock import patch

import publish as p


def pull(sha='a' * 40, number=293):
    return dict(number=number, user=dict(login=p.REPO.split('/')[0]), state='open',
                base=dict(ref='main'), head=dict(ref='test', sha=sha, repo=dict(full_name=p.REPO)))


def checks(number, conclusion='success'):
    return dict(workflow_runs=[dict(head_repository=dict(full_name=p.REPO),
                                    pull_requests=[dict(number=number)], conclusion=conclusion)])


def site(item, root):
    for name in ['index.html', 'docs/index.html', 'storybook/index.html', 'storybook/iframe.html']:
        path = root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('<body>site</body>')


class Publication(unittest.TestCase):
    def setUp(self):
        self.enterContext(chdir(self.enterContext(tempfile.TemporaryDirectory())))
        self.enterContext(patch.dict(os.environ, GITHUB_RUN_ID='1', GITHUB_RUN_ATTEMPT='1',
                                     GITHUB_OUTPUT='results'))
        self.api = self.enterContext(patch.object(p, 'api'))
        self.api.return_value = pull()
        self.download = self.enterContext(patch.object(p, 'download', side_effect=site))
        self.files = self.enterContext(patch.object(p, 'branch', return_value={}))

    def test_owner_drafts_only(self):
        pr = pull()
        self.assertTrue(p.trusted(dict(pr, draft=True)))
        self.assertFalse(p.trusted(dict(pr, user=dict(login='other'))))
        self.assertFalse(p.trusted(dict(pr, state='closed')))
        self.assertFalse(p.trusted(dict(pr, base=dict(ref='other'))))
        pr['head']['repo'] = dict(full_name='fork/test')
        self.assertFalse(p.trusted(pr))

    def test_failed_checks_cannot_win(self):
        self.api.return_value = checks(293, 'failure')
        self.assertFalse(p.eligible(pull()))

    def reconcile(self, stored, pulls, runs=None):
        self.files.return_value = {path: 100 for path in stored}
        Path('results').write_text('')
        lines = '\n'.join(map(json.dumps, pulls)).encode()
        with (
            patch.object(subprocess, 'check_output', return_value=lines),
            patch.object(p, 'revision', side_effect=lambda files, path: stored.get(path, {})),
            patch.object(p, 'api', side_effect=runs, return_value=dict(workflow_runs=[])),
        ):
            p.plan()
        lines = Path('results').read_text().splitlines()
        return {key: json.loads(value) for key, value in (line.split('=', 1) for line in lines)}

    def test_head_changes_after_planning(self):
        plan = self.reconcile({}, [pull()], [checks(293), dict(workflow_runs=[])])
        item, = plan['previews']
        self.assertEqual(item['target'], 'pr/293')
        self.api.return_value = pull('b' * 40)
        self.assertFalse(p.prepare(item))

    def test_recheck_same_head_before_writing(self):
        first, sibling = pull(), pull('b' * 40, 456)
        main = dict(id=42, run_number=5, run_attempt=2, event='push', head_sha='c' * 40)
        runs = [checks(293), checks(456), dict(workflow_runs=[main]), dict(status='identical')]
        writes = self.reconcile({}, [first, sibling], runs)['writes']
        self.assertEqual([item['number'] for item in writes], [0, 293, 456])
        self.assertEqual((writes[0]['run'], writes[0]['artifact']), (42, 'checked-main-2'))
        self.assertEqual((writes[1]['run'], writes[1]['artifact']),
                         ('1', f"preview-293-{first['head']['sha']}-1"))

        # A queued or in-progress rerun has no conclusion. Each matrix writer
        # gets a fresh workspace and replaces its slot only on acceptance.
        for result in ('failure', None, 'success'):
            with self.subTest(conclusion=result):
                versions = {'pr/293': 'previous'}
                for item in writes:
                    if item['number'] == 293:
                        rerun = checks(293, result)
                        rerun['workflow_runs'].extend(checks(293)['workflow_runs'])
                        self.api.side_effect = [first, rerun]
                    elif item['number'] == 456:
                        self.api.side_effect = [sibling, checks(456)]
                    with tempfile.TemporaryDirectory() as d, chdir(d):
                        if p.prepare(item):
                            versions[item['target']] = item['sha']
                self.assertEqual(versions, {
                    '': main['head_sha'], 'pr/456': sibling['head']['sha'],
                    'pr/293': first['head']['sha'] if result == 'success' else 'previous',
                })

    def test_idle_open_pr_keeps_last_preview_when_new_head_fails_or_checks_expire(self):
        stored = {'revision.json': dict(sha='c' * 40, build=5),
                  'pr/293/revision.json': dict(sha='a' * 40),
                  'pr/456/revision.json': dict(sha='b' * 40)}
        pulls = [pull('d' * 40), pull('b' * 40, 456)]
        for result in (checks(293, 'failure'), dict(workflow_runs=[])):
            plan = self.reconcile(stored, pulls, [result, dict(workflow_runs=[])])
            self.assertEqual(plan, dict(previews=[], writes=[], bundle=True))
        self.download.assert_not_called()

    def test_close_without_build_and_missed_or_duplicate_events(self):
        stored = {'revision.json': dict(build=5), 'pr/293/revision.json': dict(sha='a' * 40),
                  'pr/2930/revision.json': dict(sha='b' * 40)}
        sibling = pull('b' * 40, 2930)
        plan = self.reconcile(stored, [sibling])
        self.assertEqual(plan['previews'], [])
        self.assertEqual(plan['writes'], [dict(number=293, target='pr/293', remove=True)])
        self.assertTrue(plan['bundle'])
        self.api.return_value = dict(pull(), state='closed', merged=False)
        self.assertTrue(p.prepare(plan['writes'][0]))
        self.api.assert_called_once_with('pulls/293')
        self.assertEqual(list(Path('candidate').iterdir()), [])
        self.download.assert_not_called()

        # A duplicate after the write can retry a failed deployment with no new writers.
        del stored['pr/293/revision.json']
        self.assertEqual(self.reconcile(stored, [sibling]), dict(previews=[], writes=[], bundle=True))
        self.assertFalse(self.reconcile({}, [])['bundle'])

    def test_merge_and_main_release_preserve_sibling(self):
        stored = {'revision.json': dict(build=5), 'pr/293/revision.json': dict(sha='a' * 40),
                  'pr/456/revision.json': dict(sha='b' * 40)}
        main = dict(id=45, run_number=6, run_attempt=1, event='push', head_sha='c' * 40)
        plan = self.reconcile(stored, [pull('b' * 40, 456)],
                              [dict(workflow_runs=[main]), dict(status='identical')])
        self.assertEqual([item['target'] for item in plan['writes']], ['', 'pr/293'])
        self.api.return_value = dict(pull(), state='closed', merged=True)
        self.enterContext(patch.object(p, 'revision', return_value=dict(build=5)))
        for item in plan['writes']:
            with tempfile.TemporaryDirectory() as d, chdir(d):
                self.assertTrue(p.prepare(item))
                self.assertEqual(Path('candidate/index.html').exists(), item['number'] == 0)

    def test_close_during_build_and_reopen_before_removal(self):
        item = self.reconcile({}, [pull()], [checks(293), dict(workflow_runs=[])])['previews'][0]
        self.api.return_value = dict(pull(), state='closed')
        self.assertFalse(p.prepare(item))
        removal = self.reconcile({'pr/293/revision.json': {}}, [])['writes'][0]
        self.api.return_value = pull()
        with tempfile.TemporaryDirectory() as d, chdir(d):
            self.assertFalse(p.prepare(removal))

    def test_reopen_same_sha_after_cleanup_requires_success(self):
        stored = {'revision.json': dict(build=5)}
        for result in (None, 'failure', 'success'):
            plan = self.reconcile(stored, [pull()], [checks(293, result), dict(workflow_runs=[])])
            self.assertEqual(len(plan['writes']), int(result == 'success'))
        item, = plan['previews']
        self.assertEqual((item['target'], item['sha']), ('pr/293', 'a' * 40))
        self.api.side_effect = [pull(), checks(293)]
        self.assertTrue(p.prepare(item))

    def test_uncertain_state_or_unsafe_target_cannot_remove_anything(self):
        self.assertEqual(p.preview_numbers(['pr/0/revision.json', 'pr/012/revision.json',
                                            'pr/123/revisionXjson', 'pr/../revision.json']), set())
        removal = dict(number=293, target='pr/293', remove=True)
        for response, error in [(subprocess.CalledProcessError(1, 'gh api'), subprocess.CalledProcessError),
                                (dict(number=293, state='unknown'), ValueError),
                                (dict(number=456, state='closed'), ValueError)]:
            with self.subTest(response=response), tempfile.TemporaryDirectory() as d, chdir(d):
                self.api.side_effect = [response]
                with self.assertRaises(error):
                    p.prepare(removal)
        for number, target in [(0, ''), (293, 'pr'), (293, 'pr/456'), ('../', 'pr/../')]:
            with self.assertRaises(ValueError):
                p.prepare(dict(removal, number=number, target=target))
        self.download.assert_not_called()

    def test_recheck_at_deployment_blocks_late_close_reopen_and_obsolete_tip(self):
        removal = dict(number=293, target='pr/293', remove=True)
        self.files.return_value = {'revision.json': 100, 'pr/456/revision.json': 100}
        closed = dict(pull(), state='closed')
        sibling = pull(number=456)
        with patch.object(subprocess, 'check_output', return_value='tip\n'):
            with self.assertRaisesRegex(ValueError, 'branch changed'):
                p.verify('stale', [removal])
            self.api.side_effect = [pull()]
            with self.assertRaisesRegex(ValueError, '#293'):
                p.verify('tip', [removal])
            self.api.side_effect = [closed, dict(sibling, state='closed')]
            with self.assertRaisesRegex(ValueError, '#456'):
                p.verify('tip', [removal])
            self.api.side_effect = [subprocess.CalledProcessError(1, 'gh api')]
            with self.assertRaises(subprocess.CalledProcessError):
                p.verify('tip', [removal])
            self.api.side_effect = [closed, sibling]
            p.verify('tip', [removal])

    def test_older_main_cannot_win_on_retry(self):
        with patch.object(p, 'revision', return_value=dict(build=5)):
            self.assertFalse(p.prepare(dict(number=0, sha='c'*40, build=4)))

    def test_invalid_or_over_budget_preview_leaves_other_writers_independent(self):
        # The old sites fit together. A 1.7 KB preview fits alone but not alongside its sibling.
        self.files.return_value = {'pr/293/old': 1400, 'pr/456/old': 1000}
        self.enterContext(patch.object(p, 'PREVIEW_LIMIT', 2500))

        def large(item, root):
            site(item, root)
            (root / 'extra').write_bytes(b'x' * 1100)

        # A corrupt ZIP causes the CLI to exit unsuccessfully before the write step.
        error = subprocess.CalledProcessError(1, 'gh run download')
        for failure, expected in [(error, subprocess.CalledProcessError), (large, ValueError)]:
            with self.subTest(failure=failure), tempfile.TemporaryDirectory() as d, chdir(d):
                with patch.object(p, 'download', side_effect=failure):
                    with self.assertRaises(expected):
                        p.prepare(dict(number=293, sha='a'*40))
            with tempfile.TemporaryDirectory() as d, chdir(d):
                self.assertTrue(p.prepare(dict(number=0, sha='c'*40, build=5)))
                self.assertNotIn('PR #', Path('candidate/index.html').read_text())
            with tempfile.TemporaryDirectory() as d, chdir(d):
                self.api.side_effect = [pull(number=456), checks(456)]
                self.assertTrue(p.prepare(dict(number=456, sha='a'*40)))
                for name in ['docs/index.html', 'storybook/index.html']:
                    self.assertIn('PR #456 · aaaaaaaaaaaa', Path('candidate', name).read_text())

    def test_check_only_for_current_published_head(self):
        os.environ['SITE'] = 'https://example.org/cold-frontier/'
        path = Path('site/pr/293/revision.json')
        path.parent.mkdir(parents=True)
        path.write_text(json.dumps(dict(sha='a'*40)))
        self.api.side_effect = [pull('b'*40), pull(), dict(check_runs=[]), {}]
        p.links()
        self.api.assert_called_once_with('pulls/293')
        p.links()
        endpoint, check = self.api.call_args.args
        self.assertEqual(endpoint, 'check-runs')
        self.assertEqual(check['details_url'], os.environ['SITE'] + 'pr/293/')
        self.assertEqual(check['head_sha'], 'a'*40)

    def test_extracted_tree_boundaries(self):
        for bad in ['.git/config', 'pr/123/file', 'docs/CNAME', 'a\\b', 'link']:
            with self.subTest(path=bad), tempfile.TemporaryDirectory() as d, chdir(d):
                path = Path('candidate', bad)
                path.parent.mkdir(parents=True)
                if bad == 'link':
                    path.symlink_to('../outside')
                else:
                    path.write_text('bad')
                with self.assertRaises(ValueError):
                    p.prepare(dict(number=293, sha='a'*40))

    def test_missing_site(self):
        self.download.side_effect = None
        with self.assertRaisesRegex(ValueError, 'Missing index.html'):
            p.prepare(dict(number=293, sha='a'*40))


class PublisherRuns(unittest.TestCase):
    """Keep the accepted Git tree between runs. GitHub responses are fixtures."""

    def git(self, *args):
        cmd = ['git', '-c', 'user.name=Test', '-c', 'user.email=test@example.org', *args]
        return subprocess.check_output(cmd, text=True).strip()

    def setUp(self):
        self.enterContext(chdir(self.enterContext(tempfile.TemporaryDirectory())))
        self.git('init', '-q', '-b', 'gh-pages', 'site')
        self.enterContext(chdir('site'))
        # Fetch the fixture's own tip through the publisher's normal branch reader.
        self.git('config', 'remote.origin.url', '.')
        self.enterContext(patch.dict(os.environ, GITHUB_RUN_ID='1', GITHUB_RUN_ATTEMPT='1',
                                     SITE='https://example.org/cold-frontier/'))
        self.api = self.enterContext(patch.object(p, 'api'))
        self.enterContext(patch.object(p, 'download', side_effect=site))
        self.sibling = pull('d' * 40, 456)
        for directory, sha in [('.', 'e' * 40), ('pr/293', 'a' * 40), ('pr/456', 'd' * 40)]:
            root = Path(directory)
            site(None, root)
            if directory != '.':
                p.label(root, int(root.name), sha)
            build = 5 if directory == '.' else None
            (root / 'revision.json').write_text(json.dumps(dict(sha=sha, build=build)))
        self.git('add', '.')
        self.git('commit', '-qm', 'A is live alongside main and a sibling')
        self.live = self.git('rev-parse', 'HEAD')

    def plan(self, pr, result='success'):
        pulls = [self.sibling] if pr is None else [pr, self.sibling]
        original = subprocess.check_output

        def command(cmd, **kwargs):
            if cmd[0] == 'gh':
                return '\n'.join(map(json.dumps, pulls)).encode()
            return original(cmd, **kwargs)

        def runs(path):
            if 'head_sha=' in path:
                self.assertIn('head_sha=' + pr['head']['sha'], path)
                return checks(293, result)
            return dict(workflow_runs=[])

        outputs = {}
        self.api.side_effect = runs
        with (patch.object(subprocess, 'check_output', command),
              patch.object(p, 'output', outputs.__setitem__)):
            p.plan()
        self.assertTrue(outputs['bundle'])
        return outputs['writes']

    def store(self, writes, pr):
        item, = writes
        self.assertEqual(item['target'], 'pr/293')
        self.api.side_effect = [pr, checks(293)]
        self.assertTrue(p.prepare(item))
        # Mirror only the accepted target, as the JamesIves step does.
        self.git('rm', '-qr', '--ignore-unmatch', item['target'])
        if item.get('remove'):
            Path('candidate').rmdir()
        else:
            Path('candidate').rename(item['target'])
        self.git('add', 'pr')
        self.git('commit', '-qm', 'Update preview')
        self.assertEqual(self.git('diff', '--name-only', self.live, 'HEAD', '--', '.',
                                  ':(exclude)pr/293/**'), '')
        return self.git('rev-parse', 'HEAD')

    def links(self, pr):
        posted = []

        def api(path, payload=None):
            if path == 'check-runs':
                posted.append(payload)
            elif path.startswith('commits/'):
                return dict(check_runs=[])
            else:
                return {'pulls/293': pr, 'pulls/456': self.sibling}[path]

        with chdir('..'), patch.object(p, 'api', api):
            p.links()
        return {check['head_sha']: check['details_url'] for check in posted}

    def test_failed_deployment_then_failed_check_retries_accepted_revision(self):
        b, c = pull('b' * 40), pull('c' * 40)
        writes = self.plan(b)
        accepted = self.store(writes, b)
        self.api.side_effect = [b, self.sibling]
        p.verify(accepted, writes)

        # Pages fails after verification. The success gate lives in Actions.
        workflow = Path(__file__).resolve().parents[1] / 'workflows/publish-site.yml'
        links = workflow.read_text().split('\n  links:\n')[1].split('    steps:')[0]
        self.assertIn('needs: [bundle, deploy]', links)
        condition = next(line.split('if:', 1)[1] for line in links.splitlines() if 'if:' in line)
        self.assertEqual(condition.strip().strip('"'), "!cancelled() && needs.deploy.result == 'success'")
        self.assertIn('PR #293 · aaaaaaaaaaaa', self.git('show', self.live + ':pr/293/index.html'))

        # A later reconciliation can deploy B even though C is now the head.
        writes = self.plan(c, 'failure')
        self.assertEqual(writes, [])
        self.api.side_effect = [c, self.sibling]
        p.verify(accepted, writes)
        self.assertEqual(p.revision(p.branch(), 'pr/293/revision.json')['sha'], b['head']['sha'])
        for name in ['index.html', 'docs/index.html', 'storybook/index.html']:
            self.assertIn('PR #293 · bbbbbbbbbbbb', self.git('show', accepted + ':pr/293/' + name))

        # A successful retry must not advertise B as C's preview.
        self.assertEqual(self.links(c), {self.sibling['head']['sha']: os.environ['SITE'] + 'pr/456/'})

    def test_reopen_between_stored_removal_and_deployment(self):
        pr = pull()
        original_url = self.links(pr)[pr['head']['sha']]
        removal = self.plan(None)
        self.api.side_effect = [pr]
        self.assertFalse(p.prepare(removal[0]))  # Reopened before the write.
        Path('candidate').rmdir()
        self.assertEqual(self.git('rev-parse', 'HEAD'), self.live)

        removal = self.plan(None)
        removed = self.store(removal, dict(pr, state='closed'))
        self.api.side_effect = [pr]  # Reopened after the write.
        with self.assertRaisesRegex(ValueError, 'PR #293 changed state'):
            p.verify(removed, removal)

        for result in (None, 'failure'):
            writes = self.plan(pr, result)
            self.assertEqual(writes, [])
            self.api.side_effect = [self.sibling]
            p.verify(removed, writes)
            self.assertFalse(Path('pr/293').exists())
            self.assertNotIn(pr['head']['sha'], self.links(pr))

        writes = self.plan(pr)
        restored = self.store(writes, pr)
        self.api.side_effect = [pr, self.sibling]
        p.verify(restored, writes)
        self.assertEqual(self.links(pr)[pr['head']['sha']], original_url)
        self.assertEqual(self.git('rev-parse', restored + '^{tree}'),
                         self.git('rev-parse', self.live + '^{tree}'))


class Branch(unittest.TestCase):
    def test_first_publish_and_existing_tree(self):
        with tempfile.TemporaryDirectory() as d, chdir(d):
            def git(*args):
                subprocess.run(['git', '-c', 'user.name=Test', '-c', 'user.email=test@example.org',
                                *args], check=True)

            git('init', '-q', '--bare', 'remote')
            git('init', '-q', '-b', 'gh-pages', 'client')
            with chdir('client'):
                git('remote', 'add', 'origin', '../remote')
                self.assertEqual(p.branch(), {})
                path = Path('pr/293/revision.json')
                path.parent.mkdir(parents=True)
                path.write_text('{"sha":"abc"}')
                Path('revision.json').write_text('{"sha":"def","build":5}')
                site(None, Path('.'))
                site(None, path.parent)
                git('add', '.')
                git('commit', '-qm', 'sample')
                git('push', '-q', 'origin', 'gh-pages')
                # An expired hand-off fails the writer. A fresh runner can still
                # bundle the stored main and an open PR without any artifacts.
                expired = subprocess.CalledProcessError(1, 'gh run download')
                with patch.object(p, 'download', side_effect=expired):
                    with self.assertRaises(subprocess.CalledProcessError):
                        p.prepare(dict(number=0, sha='e' * 40, build=6))
            git('clone', '-q', '--branch', 'gh-pages', 'remote', 'bundle')
            with chdir('bundle'):
                files = p.branch()
                self.assertEqual(files[str(path)], path.stat().st_size)
                self.assertEqual(p.revision(files, str(path)), dict(sha='abc'))
                self.assertEqual(p.revision(files, 'revision.json'), dict(sha='def', build=5))
                tip = subprocess.check_output(['git', 'rev-parse', 'HEAD'], text=True).strip()
                with patch.object(p, 'api', return_value=pull('d' * 40)):
                    p.verify(tip, [])
                for root in (Path('.'), path.parent):
                    self.assertTrue((root / 'index.html').is_file())
                    self.assertTrue((root / 'storybook/iframe.html').is_file())
