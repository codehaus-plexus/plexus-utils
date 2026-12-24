# AGENTS.md for plexus-utils 3.x

For everyone who changes this repository, people and coding agents alike. This is the 3.x maintenance line for Maven 3 consumers. `master` builds 4.x. Unlike 4.x, this line still bundles the XML classes (`org.codehaus.plexus.util.xml` and `...xml.pull`, including `MXParser` and `Xpp3Dom`).

## Commands

Run from the repository root, with JDK 17 or later; the parent POM sets the Java release to 8 and the minimum Maven version to 3.9.0.

|           Task            |                         Command                         |
|---------------------------|---------------------------------------------------------|
| Build with unit tests     | `mvn verify`                                            |
| One test                  | `mvn test -Dtest=ClassName`                             |
| Full check, as CI runs it | `mvn verify javadoc:javadoc`                            |
| Format                    | `mvn spotless:apply` (check only: `mvn spotless:check`) |

## Done

Before you open a pull request:

- `mvn spotless:apply` ran before every commit and its result is committed. Commit only the files you changed; anything else the formatter rewrites is a separate pull request.
- The full check above ran and passed. If you skipped a check, the pull request says which one and why.
- Javadoc, `@since` and site pages that describe the changed behaviour are updated in the same pull request. The Javadoc is the reference for the utility classes; `README.md` covers the release line, the Java or Maven requirement and the coordinates. The site is published from `master` only, so keep `src/site/markdown/index.md` consistent with it, and update the documentation of both lines in the same step.

## Scope

- One concern per pull request: no unrequested refactors, dependency bumps or reformatting, and no modernising of code you are not otherwise changing.
- Say which branch the change targets and whether it needs a backport or forward-port. Open pull requests against `plexus-utils-3.x`. A fix for a class that exists in both lines goes to `master` first and is ported here, or the reverse; say which pull request it is the twin of. A change that only makes sense for 4.x, such as removing the XML classes, does not come here.

## Stop and ask

Ask on the GitHub issue before you change public API, plugin parameters or their defaults, or user-visible behaviour, add a dependency, or raise the Java or Maven level.
A fix to `MXParser`, `Xpp3Dom` or another bundled XML class usually also belongs on the `3.x` branch of [plexus-xml](https://github.com/codehaus-plexus/plexus-xml), and on its `master` where it applies; the plexus-utils 3.6.4 fix for a surrogate pair at a buffer boundary is such a port.

## Tests

- Cover new behaviour with a unit test first.
- A bug fix carries a test that fails without the fix; check that it does.
- Unit tests use JUnit 5 and run through Surefire with `childDelegation` on, so the test classes are used, not Surefire's own `plexus-utils`.

## Compatibility

- Java: main code compiles for Java 8, tests too. Use the newest language features and APIs that level allows, and nothing above it. On Java 8 that means lambdas, streams, `Optional` and try-with-resources, and no `var`, `List.of`, `String.isBlank`, records or text blocks.
- Maven: none; this line exists so that Maven 3 consumers can stay where they are. Keep public API compatible and add no dependencies.
- The JAR is multi-release: `src/main/java` targets Java 8 and `src/main/java9`, `java10` and `java11` hold newer variants, compiled by the `jdk9+`, `jdk10+` and `jdk11+` profiles. It sets `Automatic-Module-Name: org.codehaus.plexus.util`; keep that name stable.

## Security

Never describe a vulnerability in a public issue, pull request or commit. Report it privately through the repository's Security tab, as the [codehaus-plexus security policy](https://github.com/codehaus-plexus/.github/blob/master/SECURITY.md) describes.

## Pull requests and issues

- Fill the pull request template truthfully, including what you did not run. Link the GitHub issue the change fixes (`Fixes #123`), or write "none".
- The pull request title becomes the release note line, so describe the change for a user.

## Repo-specific notes

- CI runs `.github/workflows/maven.yml` (the shared Plexus build workflow, `mvn verify javadoc:javadoc` on Linux, Windows and macOS with several JDKs including 8); its deploy job runs only for `master`, so this branch publishes nothing from CI. Release Drafter drafts this line's notes from the labels of merged pull requests, so label every pull request. Spotless also formats Markdown, except `src/site/markdown`. New conventions, build gates or test fixtures are recorded in this file.

