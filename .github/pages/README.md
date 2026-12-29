# Pages publication

[publish.py](publish.py) selects successful builds, validates one candidate per
writer and links deployed revisions from PR checks. [Publish project site](../workflows/publish-site.yml)
uses JamesIves to update the shared branch and the official Pages actions to
publish the resulting site. See [the site guide](../../frontend/site/README.md#pr-previews)
for activation, recovery and browser tests. [test_publish.py](test_publish.py)
covers admission, isolation and links using a local Git remote and mocked API calls.
