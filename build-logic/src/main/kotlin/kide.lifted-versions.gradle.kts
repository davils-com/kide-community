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
    id("kide.base")
}

val catalog: VersionCatalog = the<VersionCatalogsExtension>().named("libs")
val lifted: List<String> = listOf(
    "annotations",
    "konnect-ipc-core",
    "konnect-ipc-server",
    "konnect-ipc-client",
    "krypt-asn1",
    "krypt-cms",
    "krypt-core",
    "krypt-jose",
    "krypt-keyset",
    "krypt-primitive",
    "krypt-x509",
)

dependencies {
    constraints {
        lifted.forEach { alias ->
            add("implementation", catalog.findLibrary(alias).get()) {
                because("the version other libraries name has published advisories or differs between the modules")
            }
        }
    }
}
