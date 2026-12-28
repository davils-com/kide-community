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

package com.davils.kide.engine.core.presentation.splash.page.phoenix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import com.davils.kide.engine.core.fixture.LeftHalf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val HALF: Float = 0.5f

class SilhouetteTest : FunSpec({
    context("the silhouette of a picture") {
        test("holds the center of every cell the picture covers") {
            val cells = silhouetteOf(ColorPainter(Color.Black)).cells
            cells.size shouldBe SILHOUETTE_CELLS * SILHOUETTE_CELLS
            cells.first() shouldBe Offset(x = HALF / SILHOUETTE_CELLS, y = HALF / SILHOUETTE_CELLS)
        }

        test("leaves out the cells the picture does not cover") {
            silhouetteOf(ColorPainter(Color.Transparent)).cells.shouldBeEmpty()
            val cells = silhouetteOf(LeftHalf).cells
            cells.size shouldBe SILHOUETTE_CELLS * SILHOUETTE_CELLS / 2
            cells.none { cell -> cell.x > HALF } shouldBe true
        }
    }
})
