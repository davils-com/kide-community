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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import com.davils.kide.plugin.terminal.fixture.RED
import com.davils.kide.plugin.terminal.fixture.pictureOf
import com.davils.kide.plugin.terminal.fixture.pngOf
import com.davils.kide.plugin.terminal.fixture.sent
import com.davils.kide.plugin.terminal.fixture.sentFile
import com.davils.kide.plugin.terminal.fixture.sentPixels
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val SIDE: Int = 8

private const val HEAD: Int = 40

private const val WIDTH_END: Int = 19

private fun cornerOf(image: ImageBitmap): Int {
    val pixels = image.toPixelMap()
    return pixels[0, 0].toArgb()
}

class PictureReaderTest : FunSpec({
    test("pixels and files become images") {
        listOf(sentPixels(SIDE), sentFile(SIDE)).forEach { text ->
            val image = PictureReader.read(pictureOf(text))
            image.shouldNotBeNull()
            image.width shouldBe SIDE
            cornerOf(image) shouldBe RED
        }
    }

    test("a file that is broken or larger than it says is none") {
        val cut = pngOf(SIDE).copyOf(HEAD)
        val wrong = pngOf(SIDE).also { bytes -> bytes[WIDTH_END] = 1 }
        listOf(cut, wrong).forEach { bytes ->
            PictureReader.read(pictureOf(sent(keys = "f=100", bytes = bytes))).shouldBeNull()
        }
    }
})
