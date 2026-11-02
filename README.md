# Nawi Care spec

The declarative app configuration model shared by the Nawi Care tablet app and the OpenSRP eCHIS:
application settings, navigation, screens (list, detail, search, dashboard) and sync. Apps load a
`ConfigBundle` from JSON with `loadConfigBundle`, merge flavours with `FlavorMerge`, and check it
with `ConfigValidator`. Kotlin Multiplatform: Android, iOS, JVM, JS and Wasm.

## Use

```kotlin
commonMain.dependencies { implementation("ke.nawi:nawi-care-spec:1.1.0") }
```

The package is published to GitHub Packages, which needs a token with `read:packages` even for
reads:

```kotlin
maven {
  url = uri("https://maven.pkg.github.com/nawitech/nawi-care-spec")
  credentials {
    username = System.getenv("GPR_USER")
    password = System.getenv("GPR_KEY")
  }
}
```

## Build

| Command | Does |
|---|---|
| `./gradlew spotlessCheck jvmTest` | Format check and tests |
| `./gradlew publishToMavenLocal -Pversion=1.1.0` | Local build for a consumer checkout |

A `v*` tag publishes that version from CI.
