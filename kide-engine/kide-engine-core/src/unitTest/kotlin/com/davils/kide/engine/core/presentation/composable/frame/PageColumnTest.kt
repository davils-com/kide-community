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

package com.davils.kide.engine.core.presentation.composable.frame

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HEIGHT: Int = 700
private const val NARROW: Int = 600
private const val LARGE: Int = 1600
private const val HUGE: Int = 2400
private const val TAG: String = "content"
private val EDGE: Dp = 32.dp

@OptIn(ExperimentalTestApi::class)
private fun boundsIn(width: Int, isFramed: Boolean = true): DpRect {
    var bounds = DpRect(left = 0.dp, top = 0.dp, right = 0.dp, bottom = 0.dp)
    runDesktopComposeUiTest(width = width, height = HEIGHT) {
        setContent {
            ThemeProvider(Theme.dark()) {
                CompositionLocalProvider(LocalIsFramed provides isFramed) {
                    PageColumn(modifier = Modifier.fillMaxSize()) {
                        Box(Modifier.testTag(TAG).fillMaxWidth().height(EDGE))
                    }
                }
            }
        }
        bounds = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
    }
    return bounds
}

class PageColumnTest : FunSpec({
    context("the frame of a page") {
        test("keeps its width in the middle of a large window") {
            listOf(LARGE, HUGE).forEach { width ->
                val bounds = boundsIn(width)
                bounds.right - bounds.left shouldBe PAGE_WIDTH
                bounds.left shouldBe width.dp - bounds.right
            }
        }

        test("fills a small window up to its edge") {
            val bounds = boundsIn(NARROW)
            bounds.left shouldBe EDGE
            bounds.right shouldBe NARROW.dp - EDGE
            bounds.top shouldBe EDGE
        }

        test("is gone in a window that shows the page alone, which gets all the room") {
            val bounds = boundsIn(width = LARGE, isFramed = false)
            bounds.left shouldBe 0.dp
            bounds.right shouldBe LARGE.dp
            bounds.top shouldBe 0.dp
        }
    }
})
