# plexus-utils

Follow the [Plexus guide](https://github.com/codehaus-plexus/.github/blob/master/CONTRIBUTING.md). Report vulnerabilities privately. Keep one concern per PR and show failing then passing regression tests.

- Link twin PRs for fixes affecting both 4.x and `plexus-utils-3.x`. The 3.x XML classes moved to [plexus-xml](https://github.com/codehaus-plexus/plexus-xml).
- Discuss API changes first. Preserve public and protected signatures for Maven 3 and 4 consumers. Report downstream testing or gaps for behavior changes.
- Check multi-release variants under `src/main/java9`, `java10` and `java11` alongside `src/main/java`. Keep Surefire’s `childDelegation` so tests load this build.
- Document the XML split in `src/site/markdown/index.md` and release lines, Java requirements and upgrades in README.md.

