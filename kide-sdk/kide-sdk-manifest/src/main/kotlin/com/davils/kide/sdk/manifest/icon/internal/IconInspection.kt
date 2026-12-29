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
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamReader

private const val NAMESPACE: String = "http://www.w3.org/2000/svg"
private const val ROOT: String = "svg"
private const val CLIP_PATH: String = "clipPath"
private const val VIEW_BOX: String = "viewBox"
private const val LINK: String = "href"
private const val REFERENCE: String = "url("
private const val LOCAL_REFERENCE: String = "url(#"
private const val ESCAPE: Char = '\\'
private const val ENCODING: String = "UTF-8"
private const val SHOWN_LENGTH: Int = 32

private val ELEMENTS: Set<String> = setOf(
    CLIP_PATH,
    "g",
    "defs",
    "title",
    "desc",
    "path",
    "rect",
    "circle",
    "ellipse",
    "line",
    "polyline",
    "polygon",
    "linearGradient",
    "radialGradient",
    "stop",
)

private val REFUSED_EVENTS: Set<Int> = setOf(
    XMLStreamConstants.DTD,
    XMLStreamConstants.ENTITY_REFERENCE,
    XMLStreamConstants.PROCESSING_INSTRUCTION,
)

internal class IconInspection(private val reader: XMLStreamReader) {
    private val open: ArrayDeque<String> = ArrayDeque()
    private var elements: Int = 0

    fun failure(): IconFailure? {
        val encoding = reader.characterEncodingScheme ?: ENCODING
        val isUtf8 = encoding.equals(ENCODING, ignoreCase = true)
        if (!isUtf8) return IconFailure.Malformed
        val events = generateSequence { reader.takeIf(XMLStreamReader::hasNext)?.next() }
        return events.firstNotNullOfOrNull(::failureAt)
    }

    private fun failureAt(event: Int): IconFailure? {
        if (event == XMLStreamConstants.END_ELEMENT) open.removeLast()
        if (event == XMLStreamConstants.START_ELEMENT) return failureOfElement() ?: failureOfAttributes()
        return IconFailure.Malformed.takeIf { event in REFUSED_EVENTS }
    }

    private fun failureOfElement(): IconFailure? {
        val name = reader.localName
        elements += 1
        open.addLast(name)
        val isTooComplex = elements > PluginIcons.MAX_ELEMENTS || open.size > PluginIcons.MAX_DEPTH
        return IconFailure.TooComplex.takeIf { isTooComplex } ?: failureOfName(name)
    }

    private fun failureOfName(name: String): IconFailure? {
        if (open.size == 1) return IconFailure.Malformed.takeUnless { isDrawing(name) }
        val isAllowed = reader.namespaceURI == NAMESPACE && name in ELEMENTS
        return unsupported(name).takeUnless { isAllowed }
    }

    private fun isDrawing(name: String): Boolean {
        val isSvg = name == ROOT && reader.namespaceURI == NAMESPACE
        return isSvg && reader.getAttributeValue(null, VIEW_BOX) != null
    }

    private fun failureOfAttributes(): IconFailure? {
        val refused = (0 until reader.attributeCount).firstOrNull { index -> !isAllowed(index) }
        return refused?.let { index -> unsupported(reader.getAttributeLocalName(index)) }
    }

    private fun isAllowed(index: Int): Boolean {
        val value = reader.getAttributeValue(index).lowercase()
        if (reader.getAttributeLocalName(index) == LINK || ESCAPE in value) return false
        val local = value.split(LOCAL_REFERENCE).size
        val all = value.split(REFERENCE).size
        return local == all && (all == 1 || CLIP_PATH !in open)
    }
}

private fun unsupported(name: String): IconFailure {
    val shown = name.filter { character -> character in 'a'..'z' || character in 'A'..'Z' || character == '-' }
    return IconFailure.Unsupported(shown.take(SHOWN_LENGTH))
}
