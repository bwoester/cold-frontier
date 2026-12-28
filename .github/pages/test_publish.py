import io
import os
import tempfile
import unittest
import zipfile
from contextlib import chdir
from datetime import datetime, timedelta, timezone
from pathlib import Path
from unittest.mock import patch

import publish as p


def archive(extra=None):
    data = io.BytesIO()
    with zipfile.ZipFile(data, 'w') as z:
        for name in ['index.html', 'docs/index.html', 'storybook/index.html', 'storybook/iframe.html']:
            z.writestr(name, '<body>site</body>')
        if extra:
            z.writestr(extra, 'bad')
    return data.getvalue()


def pull(sha='a' * 40):
    return dict(number=123, user=dict(login=p.REPO.split('/')[0]), state='open',
                base=dict(ref='main'), head=dict(ref='test', sha=sha, repo=dict(full_name=p.REPO)))


class Publication(unittest.TestCase):
    def setUp(self):
        self.enterContext(chdir(self.enterContext(tempfile.TemporaryDirectory())))
        self.enterContext(patch.dict(os.environ, GITHUB_EVENT_NAME='workflow_run',
                                     GITHUB_RUN_ID='1', GITHUB_RUN_ATTEMPT='1',
                                     GITHUB_OUTPUT='results', PREVIEWS='[]', CLEANUP='true'))

    def test_owner_drafts_only(self):
        pr = pull()
        self.assertTrue(p.trusted(dict(pr, draft=True)))
        self.assertFalse(p.trusted(dict(pr, user=dict(login='other'))))
        self.assertFalse(p.trusted(dict(pr, state='closed')))
        self.assertFalse(p.trusted(dict(pr, base=dict(ref='other'))))
        pr['head']['repo'] = dict(full_name='fork/test')
        self.assertFalse(p.trusted(pr))

    def test_failed_checks_and_older_main_cannot_win(self):
        failed = dict(head_repository=dict(full_name=p.REPO), pull_requests=[dict(number=123)],
                      conclusion='failure', run_number=4, event='push')
        with patch.object(p, 'api', return_value=dict(workflow_runs=[failed])):
            self.assertFalse(p.eligible(pull()))
            self.assertIsNone(p.main_candidate(dict(run=5)))

    def test_stale_or_missing_preview_preserves_snapshot(self):
        with patch.object(p, 'main_candidate', return_value=None), \
             patch.object(p, 'load', return_value=('old', {'main': {}, '123': dict(sha='b'*40)})), \
             patch.object(p, 'api', return_value=pull()), patch.object(p, 'save') as save:
            os.environ['PREVIEWS'] = '[{"number":"123","sha":"outdated"}]'
            for value in (archive(), None):
                with patch.object(p, 'download', return_value=value):
                    p.assemble()
            save.assert_not_called()

    def test_cleanup_and_reopen(self):
        now = datetime.now(timezone.utc)
        pr = dict(pull(), state='closed', closed_at=(now - timedelta(days=7)).isoformat())
        self.assertFalse(p.expired(pr, now - timedelta(seconds=1)))
        self.assertTrue(p.expired(pr, now))
        self.assertFalse(p.expired(dict(pr, state='open'), now))
        state = {slot: dict(sha='a'*40) for slot in ['main', '123', '456']}
        with patch.object(p, 'load', return_value=('old', state)), \
             patch.object(p, 'main_candidate', return_value=None), \
             patch.object(p, 'api', side_effect=lambda path: pr if path == 'pulls/123' else pull()), \
             patch.object(p, 'git', return_value=archive()), patch.object(p, 'save') as save:
            p.assemble()
            self.assertEqual(set(save.call_args.args[2]), {'main.zip', '456.zip'})
        self.assertFalse(Path('public-site/pr/123').exists())
        self.assertNotIn('PR #', Path('public-site/index.html').read_text())
        for name in ['docs/index.html', 'storybook/index.html']:
            self.assertIn('PR #456', Path('public-site/pr/456', name).read_text())

    def test_zip_boundaries(self):
        for i, bad in enumerate(['../escape', '/absolute', '.git/config', 'pr/123/file', 'a\\b']):
            with self.assertRaises(ValueError):
                p.extract(archive(bad), Path(str(i)), 'main', '', 10000)
        with self.assertRaises(ValueError):
            p.extract(archive(), Path('limit'), 'main', '', 1)

    def test_durable_snapshot_and_refresh(self):
        p.git('init', '--bare', '-q', 'store')
        p.git('init', '-q', 'client')
        with chdir('client'):
            p.git('remote', 'add', 'origin', '../store')
            old, state = p.load()
            for n in (1, 2):
                state['main'] = dict(run=n)
                p.save(old, state, {'main.zip': archive()})
                old, actual = p.load()
                self.assertEqual(actual, state)
                self.assertEqual(p.git('show', old + ':main.zip')[:2], b'PK')
