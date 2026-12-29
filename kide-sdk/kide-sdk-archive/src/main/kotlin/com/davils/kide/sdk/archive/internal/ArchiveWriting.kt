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

package com.davils.kide.sdk.archive.internal

import java.io.File
import java.time.LocalDateTime
import java.util.jar.JarFile
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private const val MANIFEST: String = "Manifest-Version: 1.0\r\n\r\n"

private val WRITTEN: LocalDateTime = LocalDateTime.of(1980, 2, 1, 0, 0)

internal fun writeArchive(entries: Map<String, ByteArray>, target: File) {
    ZipOutputStream(target.outputStream().buffered()).use { zip ->
        zip.write(name = JarFile.MANIFEST_NAME, content = MANIFEST.toByteArray())
        entries.forEach { [name, content] -> zip.write(name = name, content = content) }
    }
}

private fun ZipOutputStream.write(name: String, content: ByteArray) {
    val entry = ZipEntry(name)
    entry.timeLocal = WRITTEN
    putNextEntry(entry)
    write(content)
    closeEntry()
}
