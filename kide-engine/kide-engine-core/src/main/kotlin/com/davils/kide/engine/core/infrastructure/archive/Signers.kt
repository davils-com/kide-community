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

package com.davils.kide.engine.core.infrastructure.archive

import com.davils.kaddon.archive.Archive
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.cms.Cms
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.x509.Certificate
import kotlinx.io.bytestring.ByteString

private const val META_INF: String = "META-INF/"
private const val SIGNATURE_FILE: String = ".SF"
private val SIGNATURE_BLOCKS: List<String> = listOf(".EC", ".RSA", ".DSA")

internal suspend fun signerOf(archive: Archive): Certificate? {
    val files = archive.entries.keys.filter(::isSignatureFile)
    val signers = files.mapNotNull { file -> signerOf(archive.entries, file) }
    return signers.distinct().singleOrNull()
}

private suspend fun signerOf(entries: Map<String, ByteString>, file: String): Certificate? {
    val name = file.dropLast(SIGNATURE_FILE.length)
    val block = SIGNATURE_BLOCKS.firstNotNullOfOrNull { suffix -> entries[name + suffix] }
    val cms = Cms(Crypto())
    val decoded = block?.let(cms::decodeSigned)
    val signed = decoded?.getOrNull() ?: return null
    val verified = cms.verify(signedData = signed, content = entries.getValue(file))
    return verified.getOrNull()?.singleOrNull()?.certificate
}

private fun isSignatureFile(name: String): Boolean = name.startsWith(META_INF) && name.endsWith(SIGNATURE_FILE)
