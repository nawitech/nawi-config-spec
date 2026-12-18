/*
 * Copyright 2026 Open Health Stack Foundation
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidKotlinMultiplatformLibrary)
  alias(libs.plugins.kotlinSerialization)
  id("spotless-conventions")
  alias(libs.plugins.mavenPublish)
  signing
}

kotlin {
  androidLibrary {
    namespace = "ke.nawi.config.spec"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    minSdk = libs.versions.android.minSdk.get().toInt()
    compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    withHostTest {}
  }

  iosArm64()
  iosSimulatorArm64()
  jvm()
  js { browser() }

  @OptIn(ExperimentalWasmDsl::class) wasmJs { browser() }

  sourceSets {
    commonMain.dependencies { api(libs.kotlinx.serialization.json) }
    commonTest.dependencies { implementation(libs.kotlin.test) }
  }
}

signing { isRequired = true }

gradle.taskGraph.whenReady {
  if (allTasks.any { it.name.contains("MavenLocal", ignoreCase = true) }) {
    tasks.withType<Sign>().configureEach { isEnabled = false }
  }
}

mavenPublishing {
  publishToMavenCentral()

  signAllPublications()

  pom {
    name = "nawi-config-spec"
    description =
      "Declarative app configuration model: settings, navigation, screens and sync, for Kotlin Multiplatform."
    inceptionYear = "2026"
    url = "https://github.com/nawitech/nawi-config-spec"
    licenses {
      license {
        name.set("The Apache License, Version 2.0")
        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
        distribution = "https://www.apache.org/licenses/LICENSE-2.0.txt"
      }
    }
    developers {
      developer {
        id.set("nawitech")
        name.set("Nawi")
        url.set("https://nawi.ke")
      }
    }
    scm {
      url.set("https://github.com/nawitech/nawi-config-spec")
      connection.set("scm:git:git://github.com/nawitech/nawi-config-spec.git")
      developerConnection.set("scm:git:ssh://git@github.com/nawitech/nawi-config-spec.git")
    }
  }
}
