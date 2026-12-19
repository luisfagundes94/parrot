# AGENTS.md

This file is the quick-reference guide for agents and contributors working in the Parrot repository. Detailed guidance is grouped by topic under [`.agents/skills/`](.agents/skills).
Keep work scoped: repository-wide searches, tests and builds are expensive.

## Architecture and Engineering Rules

- Use Kotlin.
- Preserve Clean Architecture boundaries: Presentation may depend on Domain; Data implements Domain
  contracts; Domain must not depend on Android or Data. Repository interfaces belong to Domain and
  implementations to Data.
- Use MVI for new compose flows.
- New screens use compose and MaterialTheme; do not add XML for new screens. Use MaterialTheme
  components and tokens.
- Use Coroutines and Flow. Handle failures explicitly in coroutine launches and flow collections.
- Never call `runBlocking` in production code paths and never expose synchronous facades over
  `suspend` functions. Convert the contract to `suspend`/`flow` instead.
- Use Hilt for all dependency injection. Use @Module and @InstallIn (SingletonComponent::class) for
  app-wide singletons (e.g., Network, Database). Use @Binds in an abstract class to bind interface
  implementations (cleaner than @Provides).
- Do not create mapper classes for layer conversion in new code. Convert DTOs/entities with
  extensions functions (`.toDomain()`), private to the repository or colocated with the DTO
- Create a UseCase only for business logic, validation, transformation or orchestration. A ViewModel
  may call a domain repository interface directly for a simple operation.
- In a `api`/`impl` split, `impl` may depend on `api`; `api` must never depend on `impl`.
- Represent the relevant loading, content, empty and error UI states. Keep state immutable and use
  established event/effect pattern for one-off actions.
- Add or update tests for changed behavior, including relevant failure paths and state transitions.
- Don't create comments unless necessary (to document something relevant)

## Modules

- `:app` wires everything together. It is the only module that depends on `:core:dictionary:impl`.
- `:core:dictionary:api` is pure Kotlin: dictionary models and repository interfaces. It must not
  depend on Android.
- `:core:dictionary:impl` holds Room, Retrofit and the Hilt bindings.
- `:core:common`, `:core:designsystem` and `:core:navigation` are shared by features.
- `:feature:<name>:api` exposes navigation keys and contracts other features need.
- `:feature:<name>:impl` holds the feature itself. An `impl` must never depend on another `impl`.
- Code used by more than one feature belongs in a `core` module or in the owning feature `api`.
- Module setup comes from the convention plugins in `build-logic`: `parrot.android.library`,
  `parrot.android.compose`, `parrot.android.feature` (for feature `impl` modules) and
  `parrot.jvm.library`.

## Working in this repo

- Inspect 3-5 representative neighboring files before introducing a structure or naming pattern.
- Make the smallest coherent diff; do not format, rename or refactor unrelated files.
- Do not run repository-wide `./gradlew test` or `./gradlew check` by default.
- Check downstream impact before changing dependencies, public contracts, navigation routes or
  shared design-system APIs.

## Build and Validation

Adapt task names to the module type and build variant.

```bash
# Android unit test class
./gradlew :<module>:testDebugUnitTest --tests "<fully.qualified.TestClass>" --no-daemon -q

# JVM unit test class
./gradlew :<module>:test --tests "<fully.qualified.TestClass>" --no-daemon -q

# Module verification after focused tests
./gradlew :<module>:check

# App integration builds, only when necessary
./gradlew :app:assembleDebug --no-daemon -q
```

## Commits

Use conventional commits. The commit message should be structured as follows:

```text
<type>[optional scope]: <description>
```

## External Documentation

- When asked to implement a functionality that you are not sure of, refer to the
  official [Android Developer Documentation](https://developer.android.com)
  or [Kotlin Documentation](https://kotlinlang.org) for additional context and best practices.

## Useful Agent Skills Recap

| Skill Folder       | Documentation                                                    |
|--------------------|------------------------------------------------------------------|
| Clean Architecture | [`android-architecture/`](.agents/skills/android-architecture)   |
| Domain Layer       | [`android-domain-layer/`](.agents/skills/android-domain-layer)   |
| Data Layer         | [`android-data-layer/`](.agents/skills/android-data-layer)       |
| ViewModel          | [`android-viewmodel/`](.agents/skills/android-viewmodel)         |
| UI                 | [`android-ui/`](.agents/skills/android-ui)                       |
| Testing            | [`android-testing/`](.agents/skills/android-testing)             |
| Navigation         | [`android-navigation/`](.agents/skills/android-navigation)       |
| Accessibility      | [`android-accessibility/`](.agents/skills/android-accessibility) |

## Definition of Done

- The requested behavior is implemented without unrelated changes
- Relevant focused tests pass
- Architecture, DI, UI, resources, error handling and local instructions are respected
- The diff has no accidental generated files, credential or broad formatting churn.
- The handoff lists validations run and any validation not run
