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

package com.davils.kide.sdk.archive

import com.davils.kide.sdk.archive.internal.PluginEntries
import com.davils.kide.sdk.archive.internal.SharedClasses
import com.davils.kide.sdk.archive.internal.writeArchive
import java.io.File

/**
 * Packs a plugin and the libraries Kide does not provide into one archive, which is the same for the same input.
 *
 * A library of which Kide shares every class is left out. The licences of the others are kept under
 * `META-INF/licenses`, and their services are joined.
 *
 * @param classes the directories with the classes and the resources of the plugin.
 * @param libraries the archives of the libraries the plugin runs with.
 * @param provided the archives of what Kide provides.
 * @param target the archive to write, which is not signed.
 * @throws IllegalStateException if a library has a class in a shared package that Kide does not have, as it would be
 *   missing once the plugin runs, or if two of them have different files of one name.
 * @since 1.0.0
 */
public fun packPlugin(classes: Set<File>, libraries: Set<File>, provided: Set<File>, target: File) {
    val entries = PluginEntries(SharedClasses.of(provided))
    classes.forEach(entries::addDirectory)
    libraries.forEach(entries::addLibrary)
    writeArchive(entries = entries.complete(), target = target)
}
