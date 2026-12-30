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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding.stage

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW_SIZE
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val HALF: Float = 0.5f
private const val SPLASH_PLACE: Float = 800f
private const val SPLASH_HEIGHT: Float = 268.8f
private const val TOLERANCE: Float = 0.1f

private fun placed(
    act: StageAct,
    stage: DpSize = START_WINDOW_SIZE,
    direction: LayoutDirection = LayoutDirection.Ltr,
): StagePlace = placeOf(act = act, stage = stage, direction = direction)

class StagePlaceTest : FunSpec({
    context("the place of the figure") {
        test("begins where the splash screen shows it, and as large") {
            val place = placed(StageAct.Arrival)
            place.center.x * START_WINDOW_SIZE.width.value shouldBe (SPLASH_PLACE plusOrMinus TOLERANCE)
            placed(act = StageAct.Arrival, direction = LayoutDirection.Rtl).center.x shouldBeLessThan HALF
            place.size * START_WINDOW_SIZE.height.value shouldBe (SPLASH_HEIGHT plusOrMinus TOLERANCE)
        }

        test("is beside the text, on the other side for a language from right to left") {
            placed(StageAct.Play).center.x shouldBeGreaterThan HALF
            placed(act = StageAct.Play, direction = LayoutDirection.Rtl).center.x shouldBeLessThan HALF
        }

        test("is behind the text in a narrow window") {
            val narrow = DpSize(width = 600.dp, height = 720.dp)
            LayoutDirection.entries.forEach { direction ->
                placed(act = StageAct.Play, stage = narrow, direction = direction).center.x shouldBe HALF
            }
        }

        test("keeps its size and its distance from the middle in a large window") {
            val large = DpSize(width = 2560.dp, height = 1440.dp)
            LayoutDirection.entries.forEach { direction ->
                val usual = placed(act = StageAct.Play, direction = direction)
                val place = placed(act = StageAct.Play, stage = large, direction = direction)
                val aside = (place.center.x - HALF) * large.width.value
                aside shouldBe ((usual.center.x - HALF) * START_WINDOW_SIZE.width.value plusOrMinus TOLERANCE)
                place.size * large.height.value shouldBe
                    (usual.size * START_WINDOW_SIZE.height.value plusOrMinus TOLERANCE)
            }
        }

        test("is above the window at the end, with nothing left in it") {
            val place = placed(StageAct.Departure)
            place.center.y + place.size / 2 shouldBeLessThan 0f
        }

        test("holds in a window without a size") {
            placed(act = StageAct.Arrival, stage = DpSize.Zero).size.isFinite() shouldBe true
        }
    }
})
