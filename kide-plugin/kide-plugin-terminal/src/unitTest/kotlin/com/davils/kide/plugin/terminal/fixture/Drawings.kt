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

package com.davils.kide.plugin.terminal.fixture

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.picture.TerminalPicture
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import kotlin.io.encoding.Base64

private const val PIXEL: Int = 4

internal const val RED: Int = -0x1_0000

internal fun terminalWith(text: String): Terminal {
    val terminal = Terminal(size = TerminalSize(columns = 20, rows = 6))
    terminal.feed(text.encodeToByteArray())
    return terminal
}

internal fun sent(keys: String, bytes: ByteArray): String = "\u001B_Ga=T,$keys;${Base64.encode(bytes)}\u001B\\"

internal fun sentPixels(side: Int, keys: String = ""): String =
    sent(keys = "${keys}s=$side,v=$side", bytes = redOf(side))

internal fun sentFile(side: Int): String = sent(keys = "f=100", bytes = pngOf(side))

internal fun pngOf(side: Int): ByteArray {
    val info = ImageInfo(
        width = side,
        height = side,
        colorType = ColorType.RGBA_8888,
        alphaType = ColorAlphaType.UNPREMUL,
    )
    val bytes = Image.makeRaster(imageInfo = info, bytes = redOf(side), rowBytes = side * PIXEL).use { image ->
        image.encodeToData()?.use { data -> data.bytes }
    }
    return checkNotNull(bytes) { "No picture" }
}

internal fun pictureOf(text: String): TerminalPicture {
    val frame = terminalWith(text).frame()
    return frame.pictures.single().picture
}

private fun redOf(side: Int): ByteArray {
    val red = byteArrayOf(-1, 0, 0, -1)
    return ByteArray(side * side * PIXEL) { index -> red[index % PIXEL] }
}
