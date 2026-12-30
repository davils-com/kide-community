/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
    id("kide.gradle-plugin")
    id("kide.native-platform")
}

kreate {
    project {
        description = "The Gradle plugin for plugins of Kide: packs them into one archive, checks the archive as Kide " +
            "does and signs it."
    }
}

gradlePlugin {
    website = "https://github.com/davils-com/kide"
    vcsUrl = "https://github.com/davils-com/kide"
    plugins {
        register("plugin") {
            id = "com.davils.kide.plugin"
            displayName = "Kide"
            description = "Builds plugins of Kide: one signed archive with META-INF/kide/plugin.yaml."
            implementationClass = "com.davils.kide.sdk.gradle.SdkPlugin"
            tags = listOf("kide", "kotlin", "compose", "plugin", "davils")
        }
    }
}

dependencies {
    compileOnly(project(":kide-sdk:kide-sdk-archive"))
    compileOnly(libs.kotlin.gradle.plugin)
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.gradleApi())
    dependencies.add(project.dependencies.gradleTestKit())
    dependencies.add(project.dependencies.project(":kide-sdk:kide-sdk-archive"))
    dependencies.add(project.dependencies.project(":kide-sdk:kide-sdk-core"))
    dependencies.add(project.dependencies.project(":kide-sdk:kide-sdk-manifest"))
    dependencies.add(project.dependencies.create(libs.kaddon.loader.get()))
    dependencies.add(project.dependencies.create(libs.kiro.application.core.get()))
    dependencies.add(project.dependencies.create(libs.compose.compiler.gradle.plugin.get()))
    dependencies.add(project.dependencies.create(libs.kotlin.gradle.plugin.get()))
}
