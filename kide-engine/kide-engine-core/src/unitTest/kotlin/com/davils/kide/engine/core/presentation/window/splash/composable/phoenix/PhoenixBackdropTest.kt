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

package com.davils.kide.engine.core.presentation.window.splash.composable.phoenix

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val TAG: String = "backdrop"
private const val ASSEMBLED: Long = 3_500L
private const val INSTANT: Long = 100L
private const val BRIGHT: Float = 0.6f

private fun brightPixels(image: ImageBitmap): Int {
    val pixels = image.toPixelMap()
    return (0 until pixels.width * pixels.height).count { index ->
        pixels[index % pixels.width, index / pixels.width].isBright()
    }
}

private fun Color.isBright(): Boolean = blue > BRIGHT

@OptIn(ExperimentalTestApi::class)
private fun brightnessAt(progress: Float, theme: Theme = Theme.dark(), after: Long = ASSEMBLED): Int {
    val found = mutableListOf<Int>()
    runComposeUiTest {
        mainClock.autoAdvance = false
        val panel = Modifier.size(width = 320.dp, height = 400.dp).testTag(TAG)
        setContent {
            ApplicationThemeProvider(theme = theme) {
                PhoenixBackdrop(progress = progress, modifier = panel)
            }
        }
        mainClock.advanceTimeBy(after)
        found += brightPixels(onNodeWithTag(TAG).captureToImage())
    }
    return found.single()
}

class PhoenixBackdropTest : FunSpec({
    context("the backdrop of the splash screen") {
        test("shows no phoenix before the start made progress") {
            brightnessAt(progress = 0f) shouldBe 0
        }

        test("shows the whole phoenix once the start is complete, and more of it the further the start is") {
            val half = brightnessAt(progress = 0.5f)
            half shouldBeGreaterThan 0
            brightnessAt(progress = 1f) shouldBeGreaterThan half
        }

        test("shows the phoenix at once where the user asks for less motion") {
            val theme = Theme.dark()
            val calm = theme.copy(motion = theme.motion.copy(isReduced = true))
            brightnessAt(progress = 1f, after = INSTANT) shouldBe 0
            brightnessAt(progress = 1f, theme = calm, after = INSTANT) shouldBeGreaterThan 0
        }
    }
})
