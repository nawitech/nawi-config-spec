# Nawi config spec

A declarative app configuration model: application settings, navigation, screens (list, detail,
search, dashboard) and sync. Apps load a `ConfigBundle` from JSON with `loadConfigBundle`, merge flavours with `FlavorMerge`, and check it
with `ConfigValidator`. Kotlin Multiplatform: Android, iOS, JVM, JS and Wasm.

## Use

```kotlin
commonMain.dependencies { implementation("ke.nawi:nawi-config-spec:1.0.0") }
```

Releases are on Maven Central.

## Build

| Command | Does |
|---|---|
| `./gradlew spotlessCheck jvmTest` | Format check and tests |
| `./gradlew publishToMavenLocal -PVERSION_NAME=1.0.0` | Local build for a consumer checkout |

A `v*` tag publishes that version to Maven Central from CI.
