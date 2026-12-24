# AGENTS.md for plexus-utils

For everyone who changes this repository, people and coding agents alike. This is the 4.x line; the 3.x maintenance line is `plexus-utils-3.x`.

## Commands

Run from the repository root, with JDK 17 or later; the formatter needs 17, and CI also builds on JDK 8, 21 and 25.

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
- Javadoc, `@since` and site pages that describe the changed behaviour are updated in the same pull request. The Javadoc is the reference for the utility classes; `src/site/markdown/index.md` is the only site page and covers the split from `plexus-xml`, so update it when that changes. `README.md` covers the release lines, the Java requirement and the upgrade notes; check its status table against the latest releases.

## Scope

- One concern per pull request: no unrequested refactors, dependency bumps or reformatting, and no modernising of code you are not otherwise changing.
- Say which branch the change targets and whether it needs a backport or forward-port. A fix for a class that exists on both lines needs a matching pull request against `plexus-utils-3.x`; say which pull request is its twin.

## Stop and ask

Ask on the GitHub issue before you change public API, plugin parameters or their defaults, or user-visible behaviour, add a dependency, or raise the Java or Maven level.

## Tests

- Cover new behaviour with a unit test first.
- A bug fix carries a test that fails without the fix; check that it does.
- Unit tests use JUnit 5 and run through Surefire with `childDelegation`, so the test classes, not Surefire's own `plexus-utils`, are used.

## Compatibility

- Java: main code compiles for Java 8, tests too. Use the newest language features and APIs that level allows, and nothing above it. On Java 8 that means lambdas, streams, `Optional` and try-with-resources, and no `var`, `List.of`, `String.isBlank`, records or text blocks.
- Maven: none; this library has no Maven API dependency, and Maven 3 and 4 both consume it, so keep public and protected signatures.
- The JAR is multi-release (`src/main/java9`, `java10`, `java11`, built by the `jdk9+`, `jdk10+` and `jdk11+` profiles) and sets `Automatic-Module-Name: org.codehaus.plexus.util`; keep that name stable.

## Security

Never describe a vulnerability in a public issue, pull request or commit. Report it privately through the repository's Security tab, as the [codehaus-plexus security policy](https://github.com/codehaus-plexus/.github/blob/master/SECURITY.md) describes.

## Pull requests and issues

- Fill the pull request template truthfully, including what you did not run. Link the GitHub issue the change fixes (`Fixes #123`), or write "none".
- The pull request title becomes the release note line, so describe the change for a user.

## Repo-specific notes

- A new convention, build gate or test fixture is recorded in this file.

