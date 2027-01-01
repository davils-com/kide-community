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

package com.davils.kide.plugin.terminal.picture

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.davils.kiro.platform.terminal.picture.PictureFormat
import com.davils.kiro.platform.terminal.picture.TerminalPicture
import org.jetbrains.skia.Codec
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val PIXEL: Int = 4

internal object PictureReader {
    fun read(picture: TerminalPicture): ImageBitmap? = when (picture.format) {
        PictureFormat.Pixels -> raw(picture)
        PictureFormat.Encoded -> runCatching { file(picture) }.getOrNull()
    }

    private fun raw(picture: TerminalPicture): ImageBitmap {
        val info = ImageInfo(
            width = picture.width,
            height = picture.height,
            colorType = ColorType.RGBA_8888,
            alphaType = ColorAlphaType.UNPREMUL,
        )
        val image = Image.makeRaster(imageInfo = info, bytes = picture.bytes, rowBytes = picture.width * PIXEL)
        return image.use(Image::toComposeImageBitmap)
    }

    private fun file(picture: TerminalPicture): ImageBitmap? {
        val isAsTold = Data.makeFromBytes(picture.bytes).use { data ->
            Codec.makeFromData(data).use { codec -> codec.width == picture.width && codec.height == picture.height }
        }
        if (!isAsTold) return null
        return Image.makeFromEncoded(picture.bytes).use(Image::toComposeImageBitmap)
    }
}
