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
    id("kide.engine-library")
}

kreate {
    project {
        description = "The engine of Kide: how the application is put together, its splash screen and its window."
    }
}

dependencies {
    api(project(":kide-sdk:kide-sdk-core"))
    api(libs.kiro.application.core)
    implementation(libs.kaddon.loader)
    implementation(libs.ktor.client.java)
    implementation(libs.bundles.engine)
    implementation(libs.bundles.compose)
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.kiro.application.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
}
