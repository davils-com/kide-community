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

package com.davils.kide.sdk.manifest.icon.internal

import com.davils.kide.sdk.manifest.icon.IconFailure
import com.davils.kide.sdk.manifest.icon.PluginIcons
import kotlinx.io.bytestring.ByteString
import java.io.StringReader
import java.nio.charset.CharacterCodingException
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamException

internal fun iconFailureOf(bytes: ByteString): IconFailure? {
    if (bytes.size > PluginIcons.MAX_BYTES) return IconFailure.TooLarge(bytes.size)
    return try {
        val text = bytes.toByteArray().decodeToString(throwOnInvalidSequence = true)
        failureIn(text)
    } catch (_: CharacterCodingException) {
        IconFailure.Malformed
    } catch (_: XMLStreamException) {
        IconFailure.Malformed
    }
}

private fun failureIn(text: String): IconFailure? {
    val factory = XMLInputFactory.newDefaultFactory()
    factory.setProperty(XMLInputFactory.SUPPORT_DTD, false)
    factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
    return StringReader(text).use { source -> IconInspection(factory.createXMLStreamReader(source)).failure() }
}
