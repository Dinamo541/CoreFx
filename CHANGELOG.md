# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.0.0] - 2026-12-26

> **2.0.0 — the split.** The single `corefx` artifact of 1.4.0 becomes one
> artifact per responsibility: `corefx` (JavaFX), `coreutil` (general
> utilities) and `coreps` (persistence). They do not depend on each other. The
> web-service modules (REST and SOAP) are planned for 3.0 and are not part of
> it.

### Added

- **New module `coreutil`** — the general utilities now ship as their own
  artifact, so code that never touches JavaFX no longer has to depend on a UI
  library. Published as `io.github.dinamo541:coreutil` and consumed on the module
  path as `requires core.coreutil;`.
- **New module `coreps`** — `EntityManagerHelper` now ships as its own artifact,
  with no dependencies. Published as `io.github.dinamo541:coreps` and consumed on
  the module path as `requires core.coreps;`.
- **`StatusCodes`** — a new enum covering the HTTP status codes of the IANA
  registry and RFC 9110, with the modern reason phrases (`Content Too Large`,
  `Unprocessable Content`). Beyond the constants it provides:
  - `getCode()`, `getDescription()` and a `toString()` that renders the
    status-line form, e.g. `404 Not Found`.
  - A nested `Series` enum (`INFORMATIONAL`, `SUCCESSFUL`, `REDIRECTION`,
    `CLIENT_ERROR`, `SERVER_ERROR`) plus `isSuccess()`, `isClientError()`,
    `isError()` and friends, so response handling stops doing range arithmetic
    by hand.
  - Constant-time lookup through `fromCode(int)` (returning `Optional`),
    `of(int)` (throwing) and `isKnown(int)`, backed by an unmodifiable index
    built once at class initialization.
  - **Static classifiers that work on raw `int` codes** — `isSuccess(int)`,
    `seriesOf(int)`, `isError(int)`… Services do answer with codes no registry
    lists, and these classify them correctly from the numeric range alone: an
    unlisted `299` is still reported as a success.
  - An `UNKNOWN` sentinel (reserved code `-1`) returned by `orUnknown(int)` for
    codes this enum does not declare, so callers always hold a non-`null`
    constant. It is deliberately excluded from the lookup index, and it counts as
    neither success nor error.
- **`Answer` — transport status.** An answer can now carry the HTTP status it
  came from, which keeps web-service results in the same wrapper as everything
  else:
  - `getStatusCode()`, `setStatusCode(StatusCodes)`, `setStatusCode(int)` and
    `hasStatusCode()`; the field stays optional, since a rejected business rule
    is a failure with no status.
  - Fluent `withStatus(StatusCodes)` / `withStatus(int)`, chainable with `with`.
  - `Answer.fromStatus(StatusCodes)` and `Answer.fromStatus(int)`, which derive
    the state *and* the user-facing message from the status in one call.
    **The state is classified from the number, not from the constant**, so
    `Answer.fromStatus(299)` succeeds even though its status resolves to
    `StatusCodes.UNKNOWN`; the original code is preserved in the message.
- **Navigation — `AppContext`**: on first use the context reads the optional
  file `config/properties.ini` (relative to the working directory) and, when it
  defines `propiedades.resturl`, stores that value under the key `resturl`. A
  missing file changes nothing — the context starts empty, exactly as in 1.4.0 —
  while a file that exists but cannot be read fails with a `RuntimeException`.

### Changed

- **BREAKING — `Validator` and `Answer` moved out of `corefx`.** They now live in
  the `coreutil` artifact, and their package changed from
  `io.github.dinamo541.corefx.util` to `io.github.dinamo541.coreutil`. Both the
  Maven coordinate and the `import` statements have to be updated; see the
  migration notes below.
- **BREAKING — `EntityManagerHelper` moved out of `corefx`.** It now lives in the
  `coreps` artifact, and its package changed from
  `io.github.dinamo541.corefx.persistence` to `io.github.dinamo541.coreps`. Its
  API and behaviour are unchanged.
- **BREAKING — `corefx` no longer contains (or pulls in) the moved classes.** The
  `corefx` artifact keeps only the `navigation` and `ui` packages and does not
  depend on `coreutil` or `coreps`, so `Answer`, `Validator` and
  `EntityManagerHelper` do not arrive transitively: add the new artifacts
  explicitly.
- **BREAKING — JPMS module names.** Every module now shares the `core.` prefix,
  so they read as one family: `core.corefx`, `core.coreutil` and `core.coreps`.
  The `corefx` module was renamed from
  `io.github.dinamo541.corefx` to `core.corefx`, and it no longer exports the
  `util` and `persistence` packages. Module-path consumers must update their
  `requires` directives; classpath consumers are not affected by the rename.
- **BREAKING — `Answer`**: `statusCode` now participates in `toString()`,
  `hashCode()` and `equals()`, so two answers that differ only by status are no
  longer equal, and the `toString()` output gained a `statusCode=` field.
- **`corefx`** — what did **not** change: the artifactId (`corefx`), the packages
  `io.github.dinamo541.corefx.navigation` and `io.github.dinamo541.corefx.ui`,
  and the API of every class in them.
- **Build**: the parent POM was renamed from `CoreFx-parent` to `CORE`, and each
  module's artifactId now matches its folder name (`corefx`, `coreutil`,
  `coreps`).
- **Build**: the web-service modules (`corewsr`, `corewss`) sit behind a
  `webservices` Maven profile, so the default build and the release publish only
  the parent and the three artifacts above.
- **Build**: every jar ships a real `module-info`; the `Automatic-Module-Name`
  manifest entry of `corefx` was removed, since the module descriptor already
  names the module.
- **Tests**: `coreps` gained its own JUnit 5 suite, and the `Answer` /
  `Validator` tests moved to `coreutil` together with the classes.

### Fixed

- **`Answer`** — the copy constructor did not copy `statusCode`, so `copy()` and
  `clone()` silently dropped it. Now covered by a test.

### Migration from 1.4.0

**1. Dependencies.** Keep `corefx` (bumped to `2.0.0`) and add the artifact of
each class you use:

```xml
<!-- Answer, Validator, StatusCodes -->
<dependency>
  <groupId>io.github.dinamo541</groupId>
  <artifactId>coreutil</artifactId>
  <version>2.0.0</version>
</dependency>

<!-- EntityManagerHelper -->
<dependency>
  <groupId>io.github.dinamo541</groupId>
  <artifactId>coreps</artifactId>
  <version>2.0.0</version>
</dependency>
```

If your code only uses those classes, you can drop `corefx` — and JavaFX —
altogether.

**2. Imports.**

```diff
- import io.github.dinamo541.corefx.util.Answer;
- import io.github.dinamo541.corefx.util.Validator;
- import io.github.dinamo541.corefx.persistence.EntityManagerHelper;
+ import io.github.dinamo541.coreutil.Answer;
+ import io.github.dinamo541.coreutil.Validator;
+ import io.github.dinamo541.coreps.EntityManagerHelper;
```

**3. Module path** (only if your application has a `module-info.java`). The
`corefx` module was renamed, and the moved classes need their own `requires`:

```diff
- requires io.github.dinamo541.corefx;
+ requires core.corefx;
+ requires core.coreutil;   // Answer, Validator
+ requires core.coreps;     // EntityManagerHelper
```

**4. `Answer` equality.** `statusCode` now takes part in `equals()`,
`hashCode()` and `toString()`. Answers that never set a status compare exactly
as before; review only code that parses `toString()` or that compares answers
after giving them a status.

**What does not change**

- The `corefx` artifactId and the `groupId` (`io.github.dinamo541`).
- The packages `io.github.dinamo541.corefx.navigation` and
  `io.github.dinamo541.corefx.ui`, and the API of `FlowController`,
  `Controller`, `AppContext`, `StageManager`, `ThemeManager`, `AlertUtil`,
  `Message`, `TableUtils`, `Format`, `BindingUtils` and `ImageUtil` — no import
  has to be touched for them.
- JavaFX is still declared with `provided` scope and still targets JavaFX 25.
- No behaviour changed in `Validator` or `EntityManagerHelper`, and every
  existing `Answer` API keeps working — the additions above are purely additive
  on top of it.

## [1.4.0] - 2026-08-07

### Added
- **Navigation — `FlowController`**: `hideMainStage()` and `showMainStage()` for
  hiding the primary window without destroying it and bringing it back later.
  Unlike `closeMainStage()` — which typically terminates the application — a
  hidden stage keeps its scene, size and position, so tray-style apps and
  splash/login flows can toggle the main window at will. Both validate that the
  controller has been initialized first.
- **Utilities — `Answer`**: four new shorthands that remove boilerplate from the
  most common cases.
  - `Answer(Boolean state)` — constructor for a bare state with no messages.
  - `Answer.notOk()` — the failure counterpart to the existing `ok()` ;).
  - `Answer.success(message, internalMessage, key, result)` and
    `Answer.failure(message, internalMessage, key, result)` — build a fully
    populated answer, including its first result entry, in a single call
    instead of chaining `.with(...)` afterwards. As with `setResult`, `key`
    must not be `null`.

### Changed
- **Utilities — `Answer`**: `ok()` now delegates to the new single-argument
  constructor. Behaviour is unchanged.
- **Utilities — `Answer` (source compatibility)**: because `Answer(Boolean)` and
  the copy constructor `Answer(Answer)` both accept a bare `null`, the call
  `new Answer(null)` is now ambiguous and no longer compiles. Binary
  compatibility is unaffected — already-compiled code keeps working — but source
  that used that form must disambiguate with a cast, e.g.
  `new Answer((Answer) null)`.
- **Javadoc**: normalized `@version` tags across all thirteen public classes to
  a three-part `X.Y.Z` form, so class versions read consistently with the
  project's semantic versioning.

### Documentation
- **Docs site**: documented the new `FlowController` and `Answer` members, and
  bumped the install snippets to `1.4.0`.

## [1.3.1] - 2026-08-06

### Fixed
- **Release pipeline**: Bumped `central-publishing-maven-plugin` from `0.6.0` to
  `0.11.0`. The Sonatype Central API started returning a `warnings` field that the
  old plugin could not deserialize, aborting the deploy goal with
  `UnrecognizedPropertyException: Unrecognized field "warnings"` even though the
  artifacts had already been uploaded. Publishing now completes cleanly.
- **Pages deployment**: The docs site is now deployed by an explicit
  `.github/workflows/pages.yml` instead of the auto-generated
  `pages-build-deployment` workflow. Three problems are addressed:
  - Deployments were queued for *every* push to `main`, including commits that
    never touched the site; a `paths: docs/**` filter stops that, which also
    removes the window in which one deployment cancels another
    (`Error: Deployment cancelled`).
  - Concurrent runs now queue (`cancel-in-progress: false`) rather than
    cancelling each other.
  - GitHub's Pages status API repeatedly failed to report a terminal state for
    this repo, leaving `actions/deploy-pages` polling until its hard 10-minute
    cap and aborting with `Timeout reached, aborting!` — despite the content
    publishing correctly every time. The workflow now stamps each build with the
    commit SHA (`deploy-id.txt`) and verifies the live site is serving it, so the
    run's pass/fail reflects the deployed site rather than the status API. Note
    the action's `timeout` input is capped at 600000 ms, so raising it is a no-op.

### Documentation
- **Docs site — `Controller`**: New page documenting the base class added in
  1.3.0: the re-runnable `initialize()` contract, the injected `stage`,
  `viewName` and `action`, `sendTabEvent`, and a table of the `FlowController`
  hooks that wire it up. Registered in the sidebar, the navigation package card
  grid, and the prev/next chain.
- **Docs site — `FlowController`**: Added a "Controller integration" section
  explaining why cached loaders make JavaFX call `initialize()` only once, and
  how extending `Controller` restores per-visit refresh. The stale-state callout
  now points at `Controller` as the built-in fix.
- **README**: Added a documentation-site badge linking to
  <https://dinamo541.github.io/CoreFx/>, and a `EntityManagerHelper` quick-start
  snippet covering supplier registration, typed retrieval and shutdown.

## [1.3.0] - 2026-08-06

### Added 
- **Navigation — `Controller`**: New abstract base class for FXML controllers. Exposes
  `stage`, `action`, and `viewName` metadata through getters/setters, and declares an
  abstract `initialize()` hook that subclasses implement to react every time their view
  is shown again.
- **API — `FlowController`**: Controllers that extend `Controller` are now wired up
  automatically. `viewName` is set as soon as a loader is created, the current `Stage`
  is (re-)injected on every navigation call (`goViewMain`, `changeViewInMain`,
  `goViewInWindow`, `goViewInModal`/`goViewInModalAndWait`, `changeViewInStage`,
  `changeViewInScene`, and `changeViewInBorderPane`), and `initialize()` is invoked
  again whenever a cached loader is reused — so controllers can refresh their state
  without any manual wiring.

## [1.2.1] - 2026-06-27

### Fixed
- **POM**: Renamed parent artifact from `CoreFx` to `CoreFx-parent` to eliminate a
  false Maven cycle error when consuming `corefx` as a dependency
  (`The parents form a cycle: …corefx → CoreFx → CoreFx`).

## [1.2.0] - 2026-06-14

### Added
- **Distribution**: Published to **Maven Central** under
  `io.github.dinamo541:corefx`. Releases are signed with GPG and uploaded through
  the Sonatype Central Portal via a `release` Maven profile.
- **CI**: Added a GitHub Actions workflow (`.github/workflows/build.yml`) that
  builds the project and runs the test suite on every push and pull request to `main`.
- **Tests**: Added a JUnit 5 unit-test suite (47 tests) covering the
  runtime-free classes: `Validator`, `Answer`, `AppContext`, and the non-UI
  surface of `Format`.
- **Build**: Stamped an `Automatic-Module-Name` (`io.github.dinamo541.corefx`)
  into the jar manifest so JPMS consumers get a stable module name without a
  full `module-info.java`.
- **API — `FlowController`**: Blocking modals (`goViewInModalAndWait`), a typed
  data-transfer slot (`setTransferValue` / `getTransferValue`), and
  internationalization via an injectable `ResourceBundle` (`setIdioma`, plus an
  `initialize` overload that accepts a locale bundle).
- **API — `AppContext`**: `putIfAbsent`, `getOrDefault`, `isEmpty`, `size`, and a
  generic, type-inferring `get`.
- **API — `Answer`**: Static factories (`ok`, `success`, `failure`), a fluent
  `with` builder, type-safe `getResult(key, type)`, and `copy()`.
- **API — `Validator`**: Full suite of null-safe predicates and throwing
  contract validators, including `requireInRange(double, ...)`.
- **Docs**: Added a Maven Central installation section (Maven + Gradle) to `README.md`.

### Changed
- **Docs**: Moved `CONTRIBUTING.md` into `.github/` to consolidate the
  GitHub community files, and updated the `README.md` link accordingly.
- **Environment**: Upgraded to **Java 25** and **JavaFX 25**.
- **Group/Package**: Reorganized folder structure and migrated packages to `io.github.dinamo541.corefx` from `cr.ac.una.corefx`. The Maven `groupId` remains `io.github.dinamo541`.
- **Build**: Added JUnit 5 (Jupiter) test dependencies and `maven-surefire-plugin` configuration.
- **Build**: Added Maven publication metadata (`<name>`, `<description>`, `<url>`, `<licenses>`, `<developers>`, `<scm>`) required by Maven Central.
- **Hardening (all packages)**: Sealed utility/singleton classes as `final`,
  enforced null-safety contracts with `Objects.requireNonNull`, pre-compiled
  regular expressions into reusable constants, and made `equals`/`hashCode`
  consistent with singleton identity.
- **`Format`**: `lettersFormat` is now Unicode-aware (accepts accented names such
  as *María*, *Ñoño*); `getDecimalFormat()` returns a defensive copy; primitive
  `int` parameters replace boxed `Integer` to remove auto-unboxing NPEs.
- **`Message`**: Converted from a singleton to a pure static utility class,
  consistent with the other `ui` helpers.
- **`Answer` / `AppContext`**: Made key and value null-handling consistent across
  the entire map API surface.
- **Docs**: Added `LICENSE` (MIT) and refreshed `.gitignore` / `licenseheader.txt`.

### Fixed
- **`FlowController`**: Fixed an `NullPointerException` in `prepareStage` when no
  application icon is present, added `checkInitialized` guards to every public
  navigation method, and corrected `equals`/`hashCode` to singleton identity.
- **`Message`**: `loadIcon` no longer throws an opaque `NullPointerException`
  when a resource is missing; it now delegates to `ImageUtil` and reports a clear
  `IllegalArgumentException`.
- **`Answer`**: Fixed inconsistent null-key handling where read methods silently
  accepted `null` keys while writes rejected them.

## [1.0.2] - 2026-06-10

### Added
- **Core Framework Foundation**: Initialized the project structure and base architecture for CoreFx.
- **Navigation System**:
    - `AppContext`: Central context for application state and shared data.
    - `FlowController`: Logic for managing transitions between different views/flows.
    - `StageManager`: Management of JavaFX stages and windowing operations.
- **Persistence Layer**:
    - `EntityManagerHelper`: Utility for managing JPA/Hibernate entity managers.
- **UI Utilities**:
    - `AlertUtil`: Simplified creation and display of alert dialogs.
    - `BindingUtils`: Helpers for JavaFX property binding.
    - `Format`: Utility for data and text formatting.
    - `ImageUtil`: Helpers for image loading and processing.
    - `Message`: System for managing application messages and notifications.
    - `TableUtils`: Utilities for configuring and managing JavaFX Tables.
- **Theming**:
    - `ThemeManager`: Centralized control for application themes and styles.
- **General Utilities**:
    - `Answer`: Standardized response wrapper for utility methods.
    - `Validator`: Suite of validation tools for data integrity.
- **Environment**:
    - Full support for **Java 21**.
    - Integrated **JavaFX 21.0.2**.
    - Maven multi-module project structure.

### Fixed
- Initial project configuration and dependency management in `pom.xml`.

---
[unreleased]: https://github.com/Dinamo541/CoreFx/compare/v2.0.0...HEAD
[2.0.0]: https://github.com/Dinamo541/CoreFx/compare/v1.4.0...v2.0.0
[1.4.0]: https://github.com/Dinamo541/CoreFx/compare/v1.3.1...v1.4.0
[1.3.1]: https://github.com/Dinamo541/CoreFx/compare/v1.2.1...v1.3.1
[1.3.0]: #130---2026-08-06
[1.2.1]: https://github.com/Dinamo541/CoreFx/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/Dinamo541/CoreFx/releases/tag/v1.2.0
[1.0.2]: #102---2026-06-10
