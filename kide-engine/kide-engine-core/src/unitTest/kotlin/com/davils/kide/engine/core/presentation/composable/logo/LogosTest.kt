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

package com.davils.kide.engine.core.presentation.composable.logo

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.presentation.composable.phoenix.SILHOUETTE_CELLS
import com.davils.kide.engine.core.presentation.composable.phoenix.silhouetteOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.shouldBeBetween
import io.kotest.matchers.shouldBe

private const val LEAST: Double = 0.1
private const val MOST: Double = 0.7

@OptIn(ExperimentalTestApi::class)
class LogosTest : FunSpec({
    test("both logos are square pictures without a background") {
        val shown = mutableSetOf<Painter>()
        runComposeUiTest {
            setContent { shown += listOf(kideLogo(), davilsLogo()) }
            waitForIdle()
        }
        shown.size shouldBe 2
        shown.forEach { logo ->
            logo.intrinsicSize.width shouldBe logo.intrinsicSize.height
            val cells = silhouetteOf(logo).cells
            val share = cells.size.toDouble() / (SILHOUETTE_CELLS * SILHOUETTE_CELLS)
            share.shouldBeBetween(a = LEAST, b = MOST, tolerance = 0.0)
        }
    }
})
