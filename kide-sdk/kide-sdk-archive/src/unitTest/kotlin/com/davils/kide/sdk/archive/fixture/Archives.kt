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

package com.davils.kide.sdk.archive.fixture

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

internal const val MANIFEST: String = """
id: com.acme.ping
name: Ping
version: 1.0.0
entry: com.acme.ping.PingPlugin
sdk: ^1.0
"""

internal const val ICON: String =
    """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/></svg>"""

internal val PLUGIN: Map<String, String> = mapOf(
    "META-INF/kide/plugin.yaml" to MANIFEST.trim(),
    "META-INF/kide/icon.svg" to ICON,
    "com/acme/ping/PingPlugin.class" to "ping",
)

internal fun File.jar(name: String, entries: Map<String, String>): File {
    val file = resolve(name)
    file.outputStream().use { stream ->
        ZipOutputStream(stream).use { zip ->
            entries.forEach { (entry, content) ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
        }
    }
    return file
}

internal fun File.tree(entries: Map<String, String>): File {
    entries.forEach { (name, content) ->
        val file = resolve(name)
        val _ = file.parentFile.mkdirs()
        file.writeText(content)
    }
    return this
}

internal fun File.unzipped(): Map<String, String> = ZipFile(this).use { zip ->
    val entries = zip.entries().toList()
    entries.associate { entry ->
        val bytes = zip.getInputStream(entry).use { stream -> stream.readAllBytes() }
        entry.name to bytes.decodeToString()
    }
}
