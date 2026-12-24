# AGENTS.md for plexus-utils 3.x

The [Codehaus Plexus contributing guide](https://github.com/codehaus-plexus/.github/blob/master/CONTRIBUTING.md) covers the build, formatting, compatibility and pull requests. In short: one concern per pull request, a bug fix carries a test that fails without it, ask on the issue before changing public API, and report vulnerabilities privately. This file adds only what is easy to miss here.

- This is the maintenance line that lets Maven 3 consumers stay where they are; `master` is 4.x. Keep the public API and add no dependencies.
- A fix for a class that exists on both lines goes to `master` first and is ported here, or the reverse; say which pull request is its twin, and update the documentation of both lines in the same step.
- Unlike 4.x, this line still bundles the XML classes. A fix to `MXParser`, `Xpp3Dom` or another of them usually also belongs on the `3.x` branch of [plexus-xml](https://github.com/codehaus-plexus/plexus-xml), and on its `master` where it applies.
- A change that only makes sense for 4.x, such as removing the XML classes, does not come here.
- The JAR is multi-release. `src/main/java9`, `java10` and `java11` hold newer variants of classes in `src/main/java`, so a change to one may need the others.
- Surefire runs with `childDelegation` so that the tests use the classes built here, not Surefire's own `plexus-utils`. Do not remove it.
- Label every pull request: Release Drafter builds this line's notes from the labels.
- The site is published from `master` only, and CI deploys no snapshot from this branch. Keep `src/site/markdown/index.md` consistent with the page on `master`.

