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

import com.davils.kaddon.archive.ArchiveSource
import com.davils.kaddon.archive.archiveReader
import com.davils.kide.sdk.archive.internal.problemsOf
import com.davils.kide.sdk.manifest.PluginManifests
import com.davils.kide.sdk.manifest.YamlManifestCodec
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.runBlocking
import kotlinx.io.bytestring.ByteString
import java.io.File

/**
 * Finds why Kide would not run the plugin in [archive]: its limits, its manifest, its icon, its entry point, the
 * versions of the SDK it runs with and classes in packages of Kide. The signature is not looked at.
 *
 * @param archive the archive.
 * @param projectVersion the version of the project, which the manifest has to repeat, or `null` if it has none.
 * @return what is wrong, or nothing if Kide takes the plugin.
 * @since 1.0.0
 */
public fun problemsIn(archive: File, projectVersion: String?): List<String> {
    val reader = archiveReader {
        manifest = PluginManifests.PATH
        codec = YamlManifestCodec()
    }
    val source = ArchiveSource.of(ByteString(archive.readBytes()))
    return when (val read = runBlocking { reader.read(source) }) {
        is Outcome.Success -> problemsOf(archive = read.value, projectVersion = projectVersion)
        is Outcome.Failure -> listOf("${read.failure}")
    }
}
