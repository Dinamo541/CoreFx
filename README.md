<div align="center">
   <img width=100% src=https://capsule-render.vercel.app/api?type=waving&height=100&color=gradient&reversal=true />

# CoreFx

### The CORE family: three independent libraries for Java and JavaFX applications

_`corefx` for JavaFX navigation and UI, `coreutil` for validation and results, `coreps` for persistence — use them separately, add only what you need._

<br/>

[![Maven Central](https://img.shields.io/maven-central/v/io.github.dinamo541/corefx?label=Maven%20Central&color=blue)](https://central.sonatype.com/artifact/io.github.dinamo541/corefx)
[![Build](https://github.com/Dinamo541/CoreFx/actions/workflows/build.yml/badge.svg)](https://github.com/Dinamo541/CoreFx/actions/workflows/build.yml)
[![Docs](https://img.shields.io/badge/Docs-GitHub%20Pages-1f9bcf)](https://dinamo541.github.io/CoreFx/)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-25-1f9bcf?logo=openjdk&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-3fb950)

<sub>The Maven Central badge shows the latest published version of <code>corefx</code> (1.4.0). 2.0.0 is not on Maven Central yet — see <a href="#-publication-status">Publication status</a>.</sub>

</div>

---

## 📖 Table of Contents

- [What is CORE?](#-what-is-core)
- [Installation](#-installation) ⭐
  - [Publication status](#-publication-status)
  - [Install corefx](#install-corefx)
  - [Install coreutil](#install-coreutil)
  - [Install coreps](#install-coreps)
- [Migrating from 1.4.0](#-migrating-from-140)
- [Quick Start](#-quick-start)
- [The Three Dependencies](#-the-three-dependencies)
  - [corefx](#-corefx)
  - [coreutil](#-coreutil)
  - [coreps](#-coreps)
- [Recipes](#-recipes)
- [Requirements](#-requirements)
- [Project Structure](#-project-structure)
- [Building from Source](#-building-from-source)
- [Contributing](#-contributing)
- [License](#-license)

---

## 💡 What is CORE?

Every application re-implements the same plumbing: a singleton to switch
screens, a place to stash the logged-in user, helpers to wire up tables, a way to
theme scenes, a validation toolkit, a holder for the `EntityManager`. **CORE is
that plumbing, done once and done well** — as a family of three dependencies
that are used separately. None of them depends on another, so you add only the
ones you use:

| Dependency     | What you get                                                                                                                                                                                                                              |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 🗺️ **`corefx`**   | Navigation and UI for JavaFX: one `FlowController` to load FXML views, swap scenes and open modals; a thread-safe `AppContext` for shared state; live theming with `ThemeManager`; i18n through an injected `ResourceBundle`; `TableUtils`, `Format` input filters, alerts, image loading and property binding. |
| 🧰 **`coreutil`** | Utilities in plain Java, no JavaFX: a null-safe `Validator`, a standardized `Answer` response wrapper and the `StatusCodes` enum.                                                                                                          |
| 💾 **`coreps`**   | Persistence in plain Java, no JavaFX: `EntityManagerHelper`, a single place to register and retrieve your `EntityManager`.                                                                                                                |

"CORE" is the family; "CoreFx" is only the JavaFX dependency (and the historical
name of this project and repository).

Every class is documented and null-safe by contract, and the three dependencies
ship with **110 JUnit 5 tests** between them (`corefx` 19, `coreutil` 64,
`coreps` 27).

---

## 📦 Installation

Since 2.0.0, CORE is three dependencies with the same `groupId`
(`io.github.dinamo541`) and version (`2.0.0`). They do not depend on each other,
so **add only the ones you use**:

| Dependency     | Java module     | Package                                                                          | What it brings                                                                                                                                                                  | Requires                                                    |
| -------------- | --------------- | -------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------- |
| **`corefx`**   | `core.corefx`   | `io.github.dinamo541.corefx.navigation`, `io.github.dinamo541.corefx.ui`         | Navigation and UI for JavaFX: `FlowController`, `Controller`, `AppContext`, `StageManager`, `ThemeManager`, `AlertUtil`, `Message`, `TableUtils`, `Format`, `BindingUtils`, `ImageUtil` | JavaFX 25 (`provided` scope: your application supplies it) |
| **`coreutil`** | `core.coreutil` | `io.github.dinamo541.coreutil`                                                   | Utilities in plain Java: `Validator`, `Answer`, `StatusCodes`                                                                                                                   | nothing                                                     |
| **`coreps`**   | `core.coreps`   | `io.github.dinamo541.coreps`                                                     | Persistence: `EntityManagerHelper`                                                                                                                                              | nothing                                                     |

### 🚦 Publication status

> ⚠️ **2.0.0 is not on Maven Central yet.** Today only
> [`corefx`](https://central.sonatype.com/artifact/io.github.dinamo541/corefx)
> exists on Maven Central, and its latest published version is 1.4.0.
> `coreutil` and `coreps` are not published yet. Until 2.0.0 is released, build
> it from the source code with `mvn install` (see
> [Building from Source](#-building-from-source)), which puts the three
> dependencies in your local Maven repository.

Web-service clients (REST and SOAP) are not part of 2.0.0; they are planned for 3.0.

One snippet per dependency: copy only the ones you use. The Gradle snippets use
the Kotlin DSL; in the Groovy DSL the same coordinates go in single quotes, e.g.
`implementation 'io.github.dinamo541:coreutil:2.0.0'`.

### Install corefx

> **`corefx`** · module `core.corefx`

```xml
<!-- Navigation and UI for JavaFX -->
<dependency>
  <groupId>io.github.dinamo541</groupId>
  <artifactId>corefx</artifactId>
  <version>2.0.0</version>
</dependency>
```

```kotlin
dependencies {
    implementation("io.github.dinamo541:corefx:2.0.0")
}
```

> ⚠️ **JavaFX is a requirement of `corefx` only.** It declares JavaFX 25 with
> **`provided`** scope and does not bundle a JavaFX runtime, so your application
> must add JavaFX itself — or you will hit `NoClassDefFoundError` /
> `ClassNotFoundException` at runtime. `coreutil` and `coreps` do not need
> JavaFX at all.

<details>
<summary><b>Maven — adding JavaFX</b></summary>

```xml
<dependency>
  <groupId>org.openjfx</groupId>
  <artifactId>javafx-controls</artifactId>
  <version>25</version>
</dependency>
<dependency>
  <groupId>org.openjfx</groupId>
  <artifactId>javafx-fxml</artifactId>
  <version>25</version>
</dependency>
```

</details>

<details>
<summary><b>Gradle — adding JavaFX (via the JavaFX plugin)</b></summary>

```kotlin
plugins {
    id("org.openjfx.javafxplugin") version "0.1.0"
}

javafx {
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}
```

</details>

### Install coreutil

> **`coreutil`** · module `core.coreutil` · _not published yet_

```xml
<!-- Validator, Answer, StatusCodes: plain Java, no JavaFX -->
<dependency>
  <groupId>io.github.dinamo541</groupId>
  <artifactId>coreutil</artifactId>
  <version>2.0.0</version>
</dependency>
```

```kotlin
dependencies {
    implementation("io.github.dinamo541:coreutil:2.0.0")
}
```

### Install coreps

> **`coreps`** · module `core.coreps` · _not published yet_

```xml
<!-- Persistence: EntityManagerHelper, no JavaFX -->
<dependency>
  <groupId>io.github.dinamo541</groupId>
  <artifactId>coreps</artifactId>
  <version>2.0.0</version>
</dependency>
```

```kotlin
dependencies {
    implementation("io.github.dinamo541:coreps:2.0.0")
}
```

> **Coming from 1.4.0?** Everything used to live inside `corefx`. See
> [Migrating from 1.4.0](#-migrating-from-140) below.

---

## 🔄 Migrating from 1.4.0

1.4.0 was a single `corefx` artifact. Since 2.0.0, CORE is a family of three
dependencies that are used separately. The classes are the same; what changes is
the dependency, the package and the module some of them live in:

1. **`Answer` and `Validator` moved to `coreutil`.** Dependency `corefx` →
   `coreutil`; package `io.github.dinamo541.corefx.util` →
   `io.github.dinamo541.coreutil`; on the module path, `requires core.coreutil;`.
   `StatusCodes` is new in `coreutil` 2.0.0.

   ```diff
   - import io.github.dinamo541.corefx.util.Answer;
   - import io.github.dinamo541.corefx.util.Validator;
   + import io.github.dinamo541.coreutil.Answer;
   + import io.github.dinamo541.coreutil.Validator;
   ```

2. **`EntityManagerHelper` moved to `coreps`.** Dependency `corefx` → `coreps`;
   package `io.github.dinamo541.corefx.persistence` →
   `io.github.dinamo541.coreps`; on the module path, `requires core.coreps;`.

   ```diff
   - import io.github.dinamo541.corefx.persistence.EntityManagerHelper;
   + import io.github.dinamo541.coreps.EntityManagerHelper;
   ```

3. **`corefx` no longer brings those classes.** `corefx` 2.0.0 does not contain
   `Answer`, `Validator` or `EntityManagerHelper`, and they do not arrive
   transitively either: add `coreutil` and/or `coreps` explicitly if you use
   them. If your code only uses those classes, you can drop `corefx` — and
   JavaFX — altogether.

4. **The `corefx` module was renamed.** `requires io.github.dinamo541.corefx;` →
   `requires core.corefx;`. This only affects applications that have a
   `module-info.java`; require just the modules you use.

   ```diff
     module com.example.app {
   -     requires io.github.dinamo541.corefx;
   +     requires core.corefx;
   +     requires core.coreutil;   // Answer, Validator, StatusCodes
   +     requires core.coreps;     // EntityManagerHelper
     }
   ```

5. **`Answer`: `statusCode` counts for equality.** The status code of an
   `Answer` now takes part in `equals()`, `hashCode()` and `toString()`. Two
   answers that differ only in their status code are no longer equal, and the
   `toString()` output includes it. Answers that never set a status compare
   exactly as before — review tests or collections that compare answers after
   giving them a status, or that assert on that text.

**What does not change**

- The `groupId` `io.github.dinamo541` and the artifactId `corefx`.
- The packages `io.github.dinamo541.corefx.navigation` and
  `io.github.dinamo541.corefx.ui` — those imports stay as they are.
- The API of the navigation and UI classes.

See the [migration notes](CHANGELOG.md#migration-from-140) in the changelog; the
same guide, in English and Spanish, is in
[`docs/migration.html`](docs/migration.html).

---

## 🚀 Quick Start

> **Uses:** `corefx` (plus JavaFX, which your application supplies).

A complete, minimal JavaFX application built on `corefx`:

```java
import io.github.dinamo541.corefx.navigation.FlowController;
import javafx.application.Application;
import javafx.stage.Stage;

public class MyApp extends Application {

    @Override
    public void start(Stage stage) {
        FlowController flow = FlowController.getInstance();

        flow.initialize(
            stage,                         // the primary stage
            "My Application",              // window title
            "/com/example/views/",        // folder holding your .fxml files
            "/com/example/resources/",    // folder holding other resources
            "/com/example/icon.png",      // application icon
            MyApp.class                    // class used to resolve resources
        );

        // Loads /com/example/views/Home.fxml, builds the scene,
        // and shows the stage automatically.
        flow.goViewMain("Home");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

From any controller, navigate without touching `FXMLLoader` again:

```java
FlowController flow = FlowController.getInstance();

flow.goViewMain("Dashboard");        // swap the main scene's content
flow.goViewInModal("EditUser");      // open a non-blocking modal
flow.goViewInModalAndWait("Confirm");// open a blocking modal, wait for it to close
```

> **Uses:** `coreps` — on its own, with or without `corefx`.

If your app uses JPA, add the `coreps` dependency and wire up
`EntityManagerHelper` once at startup:

```java
import io.github.dinamo541.coreps.EntityManagerHelper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;

// Once at startup — register the supplier (lazy, never called until first use):
EntityManagerHelper.getInstance().initialize(() ->
        Persistence.createEntityManagerFactory("myUnit")
                   .createEntityManager());

// Anywhere afterwards — typed, cast-free retrieval:
EntityManager em = EntityManagerHelper.getInstance().getManager(EntityManager.class);
em.getTransaction().begin();
em.persist(entity);
em.getTransaction().commit();

// On application shutdown:
EntityManagerHelper.getInstance().close();
```

---

## 🧱 The Three Dependencies

CORE is three separate dependencies, each with its own Java module and its own
package under `io.github.dinamo541`. The classes below are grouped by the
dependency that brings them.

### 🧭 corefx

> Dependency **`corefx`** · module `core.corefx` · _requires JavaFX 25
> (`provided`)_

#### Navigation & Flow

> `io.github.dinamo541.corefx.navigation`

| Class                | Responsibility                                                                                                                                                                                                                       |
| -------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **`FlowController`** | The heart of `corefx`. Loads & caches FXML views, swaps scenes, opens windows and modals (blocking & non-blocking), swaps regions of a `BorderPane`, manages full-screen and min-size, and carries i18n + a typed transfer value. |
| **`Controller`**    | Base class for all controllers in the application. Provides common functionality and lifecycle methods.                                                                                 |
| **`AppContext`**     | Thread-safe, process-wide key-value store for shared application state. Backed by `ConcurrentHashMap`; keys must be non-blank, values non-null.                                                                                      |
| **`StageManager`**   | Helpers for creating, configuring, and controlling JavaFX stages and windows.                                                                                                                                                        |

#### UI Utilities

> `io.github.dinamo541.corefx.ui`

| Class              | Responsibility                                                                                                                           |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------- |
| **`ThemeManager`** | Register named CSS theme sets, activate one, and apply it to scenes. Live-switches all managed scenes; tracks them with weak references. |
| **`AlertUtil`**    | Themed alert/confirmation dialogs (recommended for new code).                                                                            |
| **`Message`**      | Lightweight, theme-free alert/confirmation dialogs — a static utility.                                                                   |
| **`TableUtils`**   | Type-safe `TableView` setup: lambda-based columns, items, selection, placeholders, and a ready-made live search filter.                  |
| **`Format`**       | `TextFormatter` input filters (integers, 2-decimal, IDs, Unicode-aware letters, max-length) plus shared date/decimal formatters.         |
| **`BindingUtils`** | Two-way binding between a `ToggleGroup` and an `ObjectProperty`.                                                                         |
| **`ImageUtil`**    | Robust image loading from classpath resources, URLs, and local files.                                                                    |

### 🧰 coreutil

> Dependency **`coreutil`** · module `core.coreutil` · package
> `io.github.dinamo541.coreutil` · _requires nothing: no JavaFX, no external
> dependencies_ · _not published yet_

| Class             | Responsibility                                                                                                                                                                        |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **`Validator`**   | A null-safe predicate suite (`isBlank`, `isEmail`, `isInRange`, …) **and** throwing contract validators (`requireNotBlank`, `requireInRange`, …). Regex pre-compiled and linear-time. |
| **`Answer`**      | An immutable-friendly response wrapper: success/failure state, user + internal messages, an optional HTTP status, and a keyed result payload with a fluent builder.                   |
| **`StatusCodes`** | HTTP status codes (IANA / RFC 9110) with their reason phrases, `Series` classification, constant-time lookup, and classifiers that also work on raw `int` codes.                      |

Because an operation that crosses the network still returns an `Answer`, a whole
HTTP response collapses into one call — the state and the user-facing message are
derived from the status.

> **Uses:** `coreutil` for `Answer`; the `Message` dialog in the `else` branch
> comes from `corefx`.

```java
Answer a = Answer.fromStatus(response.statusCode()).with("body", body);

if (a.isSuccess()) {                 // 2xx, even for an unlisted 299
    User u = a.getResult("body", User.class);
} else {
    Message.show(AlertType.ERROR, "Error", a.getMessage());
}
```

### 💾 coreps

> Dependency **`coreps`** · module `core.coreps` · package
> `io.github.dinamo541.coreps` · _requires nothing: no JavaFX, no external
> dependencies_ · _not published yet_

| Class                     | Responsibility                                                    |
| ------------------------- | ----------------------------------------------------------------- |
| **`EntityManagerHelper`** | Simplified management of JPA/Hibernate `EntityManager` instances. |

---

## 🍳 Recipes

Each recipe names the dependency it uses.

<details open>
<summary><b>Share state across screens with <code>AppContext</code></b> — <code>corefx</code></summary>

```java
AppContext ctx = AppContext.getInstance();

// After login:
ctx.put("currentUser", user);

// Anywhere else — the type is inferred:
User current = ctx.get("currentUser");
String role  = ctx.getOrDefault("role", "guest");
```

</details>

<details>
<summary><b>Apply and live-switch themes</b> — <code>corefx</code></summary>

```java
ThemeManager themes = ThemeManager.getInstance();
themes.registerTheme("dark",  "/app/css/dark.css");
themes.registerTheme("light", "/app/css/light.css");
themes.setActiveTheme("dark");

// Let every scene FlowController builds be themed automatically:
FlowController.getInstance().setThemeApplier(themes.asApplier());

// Flip the theme at runtime — all managed scenes update instantly:
themes.setActiveTheme("light");
```

</details>

<details>
<summary><b>Localize your views (i18n)</b> — <code>corefx</code></summary>

```java
ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.forLanguageTag("es"));

// Pass it at init time...
flow.initialize(stage, "Mi App", "/views/", "/res/", "/icon.png",
                MyApp.class, themes.asApplier(), bundle);

// ...or switch the language later (clears the view cache for you):
flow.setIdioma(ResourceBundle.getBundle("i18n.messages", Locale.ENGLISH));
```

FXML `%key` references resolve automatically.

</details>

<details>
<summary><b>Pass a value between views</b> — <code>corefx</code></summary>

```java
// Sending screen:
flow.setTransferValue(selectedInvoice);
flow.goViewInModalAndWait("InvoiceDetail");

// Receiving controller:
Invoice invoice = flow.getTransferValue(Invoice.class);
```

</details>

<details>
<summary><b>Validate input and return a structured result</b> — <code>coreutil</code></summary>

```java
Validator v = Validator.getInstance();

if (!v.isEmail(emailField.getText())) {
    return Answer.failure("Please enter a valid e-mail address");
}

return Answer.success("Account created")
             .with("userId", newUser.getId())
             .with("user", newUser);
```

</details>

<details>
<summary><b>Wire up a searchable table</b> — <code>corefx</code></summary>

```java
TableUtils.addColumn(table, "Name",  Person::getName);
TableUtils.addColumn(table, "Email", Person::getEmail);

ObservableList<Person> data = TableUtils.setItems(table, people);
TableUtils.installFilter(table, data, searchField,
        (person, query) -> person.getName().toLowerCase().contains(query.toLowerCase()));
```

</details>

<details>
<summary><b>Restrict a text field to Unicode letters</b> — <code>corefx</code></summary>

```java
// Accepts "María", "Ñoño", "José" — rejects digits & symbols, max 50 chars:
nameField.setTextFormatter(Format.getInstance().lettersFormat(50));
```

</details>

---

## 🧪 Requirements

| Tool           | Version                             |
| -------------- | ----------------------------------- |
| **JDK**        | 25                                  |
| **JavaFX**     | 25 — only for `corefx` _(provided by your application)_; `coreutil` and `coreps` do not need it |
| **Build tool** | Maven or Gradle                     |

---

## 📂 Project Structure

This repository is a Maven multi-module project. Each of the three modules is
its own artifact and can be depended on independently.

```
CORE/
├── pom.xml                       # Parent POM — versions, plugins, metadata
├── .github/
│   ├── workflows/build.yml       # CI: build + test on every push / PR
│   └── CONTRIBUTING.md
├── CHANGELOG.md
├── LICENSE                       # MIT
├── corefx/                       # ← artifact: corefx · module: core.corefx
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/github/dinamo541/corefx/
│       │   ├── navigation/       # FlowController, Controller, AppContext, StageManager
│       │   └── ui/               # ThemeManager, AlertUtil, Message, TableUtils, …
│       └── test/java/…           # JUnit 5 suite
├── coreutil/                     # ← artifact: coreutil · module: core.coreutil
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/github/dinamo541/coreutil/
│       │                         # Validator, Answer, StatusCodes
│       └── test/java/…           # JUnit 5 suite
├── coreps/                       # ← artifact: coreps · module: core.coreps
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/github/dinamo541/coreps/
│       │                         # EntityManagerHelper
│       └── test/java/…           # JUnit 5 suite
├── corewsr/                      # REST client — planned for 3.0, not part of the 2.0.0 release
└── corewss/                      # SOAP client — planned for 3.0, not part of the 2.0.0 release
```

The three modules do not depend on each other: `coreutil` and `coreps` are plain
Java with no dependencies, and `corefx` is the JavaFX one.

---

## 🔨 Building from Source

```bash
# Clone
git clone https://github.com/Dinamo541/CoreFx.git
cd CoreFx

# Build, run tests, and install to your local Maven repo
mvn install

# Run all the tests
mvn test

# Run the tests of a single module (corefx, coreutil, coreps)
mvn -pl coreutil test

# Also build the web-service modules planned for 3.0 (off by default)
mvn -Pwebservices test
```

The CI workflow runs `mvn -B verify` on Temurin JDK 25 for every push and pull
request to `main`.

---

## 🤝 Contributing

Contributions are welcome! Please read the contribution guide first:
👉 [CONTRIBUTING.md](./.github/CONTRIBUTING.md)

For the full version history, see the
📝 [CHANGELOG.md](./CHANGELOG.md).

---

## 📜 License

Released under the **MIT License**. See [LICENSE](./LICENSE) for details.

<div align="center">
<br/>
Built with care by 
<a href="https://github.com/Dinamo541">Dominique</a>
 & 
<a href="https://github.com/SemMora">Sem</a>
</div>
