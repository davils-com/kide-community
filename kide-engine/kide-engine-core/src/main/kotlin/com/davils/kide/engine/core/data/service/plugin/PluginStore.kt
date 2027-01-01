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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.write
import kotlinx.io.bytestring.ByteString

private const val ARCHIVES: String = "data://plugin-archives"

internal fun settingsNameOf(id: String): String = id.replace(oldChar = '.', newChar = '-')

internal class PluginStore(private val files: FileSystem, private val secrets: PluginSecrets) {
    suspend fun read(digest: String): ByteString? {
        val read = files.readBytes(placeOf(digest))
        return read.getOrNull()
    }

    suspend fun write(digest: String, archive: ByteString): Boolean =
        files.write(placeOf(digest), archive) is FileResult.Success

    suspend fun delete(digest: String): Boolean = isGone(placeOf(digest))

    suspend fun forget(id: String): Boolean = secrets.erase(id)

    suspend fun erase(id: String): Boolean {
        val isDataGone = isGone(Path.parse("data://plugins/$id"))
        val isConfigGone = isGone(Path.parse("config://${settingsNameOf(id)}.yaml"))
        return isDataGone && isConfigGone
    }

    private suspend fun isGone(path: Path): Boolean {
        val found = files.exists(path)
        if (found.getOrNull() == false) return true
        return files.delete(path, isRecursive = true) is FileResult.Success
    }

    private fun placeOf(digest: String): Path = Path.parse("$ARCHIVES/$digest.jar")
}
