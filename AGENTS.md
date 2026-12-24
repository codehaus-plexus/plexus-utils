# AGENTS.md for plexus-utils

The [Codehaus Plexus contributing guide](https://github.com/codehaus-plexus/.github/blob/master/CONTRIBUTING.md) covers the build, formatting, compatibility and pull requests. In short: one concern per pull request, a bug fix carries a test that fails without it, ask on the issue before changing public API, and report vulnerabilities privately. This file adds only what is easy to miss here.

- This is the 4.x line; the maintenance line is `plexus-utils-3.x`. A fix for a class that exists on both needs a pull request on each; say which one is its twin.
- The XML classes of 3.x are not here: they moved to [plexus-xml](https://github.com/codehaus-plexus/plexus-xml).
- Maven 3 and Maven 4 both consume this library, though it has no Maven dependency, so keep public and protected signatures.
- The JAR is multi-release. `src/main/java9`, `java10` and `java11` hold newer variants of classes in `src/main/java`, so a change to one may need the others.
- Surefire runs with `childDelegation` so that the tests use the classes built here, not Surefire's own `plexus-utils`. Do not remove it.
- `src/site/markdown/index.md` is the only site page and covers the split from `plexus-xml`. `README.md` covers the release lines, the Java requirement and the upgrade notes.

