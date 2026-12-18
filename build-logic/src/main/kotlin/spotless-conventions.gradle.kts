import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
  id("com.diffplug.spotless")
}

val ktfmtVersion: String =
  extensions
    .getByType(VersionCatalogsExtension::class.java)
    .named("libs")
    .findVersion("ktfmt")
    .get()
    .requiredVersion

val licenseText: String =
  checkNotNull(
      Thread.currentThread().contextClassLoader.getResourceAsStream("license-header.txt")
    )
    .use { it.reader().readText() }

// A tag or single-ref checkout has no origin/main to ratchet from, and the build must still run.
val hasMainRef: Boolean =
  runCatching {
      providers
        .exec {
          commandLine("git", "rev-parse", "--verify", "--quiet", "origin/main")
          workingDir = rootDir
          isIgnoreExitValue = true
        }
        .result
        .get()
        .exitValue == 0
    }
    .getOrDefault(false)

configure<com.diffplug.gradle.spotless.SpotlessExtension> {
  if (hasMainRef) ratchetFrom = "origin/main"
  kotlin {
    target("src/**/*.kt")
    ktfmt(ktfmtVersion).googleStyle()
    licenseHeader(licenseText)
  }
  kotlinGradle {
    target("*.gradle.kts")
    ktfmt(ktfmtVersion).googleStyle()
    licenseHeader(licenseText, "(^(?![\\/ ]\\*).*\$)")
  }
}
