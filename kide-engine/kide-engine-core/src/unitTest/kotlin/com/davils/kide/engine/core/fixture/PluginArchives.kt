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

package com.davils.kide.engine.core.fixture

import com.davils.kaddon.testing.TestArchives
import com.davils.kide.engine.core.fixture.plugin.NotePlugin
import com.davils.kide.sdk.manifest.PluginManifests
import com.davils.kide.sdk.manifest.icon.PluginIcons
import com.davils.krypt.x509.Certificate
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString
import java.io.File
import java.util.Base64
import kotlin.reflect.KClass

private const val ICON: String = """
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10" fill="#e4572e"/></svg>
"""

internal class PluginArchives private constructor(private val archives: TestArchives) {
    val authority: String = pemOf(archives.anchor)

    fun unsigned(
        id: String = NOTE,
        version: String = "1.0.0",
        entry: KClass<*> = NotePlugin::class,
        lines: List<String> = listOf("sdk: ^1.0"),
        capabilities: String = "kide.files",
    ): ByteString {
        val described = listOf(
            "id: $id",
            "name: Note",
            "version: $version",
            "vendor: { name: Davils, url: 'https://davils.com' }",
            "entry: ${entry.java.name}",
            "capabilities: [$capabilities]",
        )
        val manifest = (described + lines).joinToString(separator = "\n", postfix = "\n")
        val entries = mapOf(PluginManifests.PATH to manifest, PluginIcons.PATH to ICON.trim())
        return archives.archive(entries.mapValues { (_, text) -> text.encodeToByteString() } + classesOf(entry))
    }

    suspend fun signed(archive: ByteString = unsigned()): ByteString = archives.sign(archive, archives.trusted)

    suspend fun foreign(archive: ByteString = unsigned()): ByteString = archives.sign(archive, archives.untrusted)

    suspend fun expired(): ByteString = archives.sign(unsigned(), archives.expired)

    suspend fun altered(): ByteString =
        archives.withEntry(archive = signed(), name = PluginIcons.PATH, content = "<svg/>".encodeToByteString())

    companion object {
        const val NOTE: String = "com.davils.note"
        private const val PEM_LINE: Int = 64

        suspend fun create(): PluginArchives = PluginArchives(TestArchives.create())

        private fun classesOf(entry: KClass<*>): Map<String, ByteString> {
            val place = entry.java.packageName.replace(oldChar = '.', newChar = '/')
            val source = entry.java.protectionDomain.codeSource
            val classes = File(source.location.toURI()).resolve(place)
            val files = classes.listFiles().orEmpty()
            return files.associate { file -> "$place/${file.name}" to ByteString(file.readBytes()) }
        }

        private fun pemOf(certificate: Certificate): String {
            val encoder = Base64.getMimeEncoder(PEM_LINE, "\n".toByteArray())
            val body = encoder.encodeToString(certificate.encoded.toByteArray())
            return "-----BEGIN CERTIFICATE-----\n$body\n-----END CERTIFICATE-----"
        }
    }
}
