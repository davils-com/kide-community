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
    id("kide.sdk-ui-library")
}

kreate {
    project {
        description = "The plugin SDK of Kide: what a plugin compiles against. It hands on Kaddon, the addon system " +
            "every plugin is built on, and names the version of the SDK a plugin declares its range for."
    }
}

dependencies {
    api(libs.kaddon.core)
    api(libs.kore.core)
    api(libs.kiro.application.core)
    api(libs.kiro.application.addon.config)
    api(libs.kiro.application.addon.desktop)
    api(libs.kiro.application.addon.filesystem)
    api(libs.kiro.application.addon.navigation)
    api(libs.kiro.application.addon.shortcut)
    api(libs.kiro.platform.terminal)
    api(libs.kiro.translation.core)
    api(libs.kiro.ui.terminal)
    api(libs.kiro.ui.web)
    api(libs.compose.ui)
    api(libs.compose.foundation)
    implementation(libs.compose.resources)
    api(project(":kide-sdk:kide-sdk-manifest"))
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(libs.kiro.application.testing.get()))
}
