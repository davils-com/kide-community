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
    id("kide.jvm-module")
    id("kide.compose")
    id("kide.native-platform")
}

val catalog: VersionCatalog = the<VersionCatalogsExtension>().named("libs")
val lifted: List<String> = listOf("konnect-ipc-core", "konnect-ipc-server", "konnect-ipc-client", "krypt-keyset")

dependencies {
    constraints {
        lifted.forEach { alias ->
            add("implementation", catalog.findLibrary(alias).get()) {
                because("the version kiro names has published advisories or is behind the latest release")
            }
        }
    }
}
