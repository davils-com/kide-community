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

import androidx.compose.ui.geometry.Offset
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val SEED: Int = 7
private const val SYMBOLS: Int = 500

private val target: Offset = Offset(x = 0.3f, y = 0.4f)

class FlightTest : FunSpec({
    context("the flight of a symbol") {
        test("starts below the picture and ends exactly at its place") {
            repeat(SYMBOLS) { index ->
                flightOf(target = target, index = index, arrival = 0f, seed = SEED).y shouldBeGreaterThan 1f
                flightOf(target = target, index = index, arrival = 1f, seed = SEED) shouldBe target
            }
        }

        test("has not begun without progress and is over once the start is complete, for every place") {
            val places = listOf(Offset.Zero, target, Offset(x = 1f, y = 1f))
            places.forEach { place ->
                repeat(SYMBOLS) { index ->
                    arrivalOf(target = place, index = index, progress = 0f, seed = SEED) shouldBe 0f
                    arrivalOf(target = place, index = index, progress = 1f, seed = SEED) shouldBe 1f
                }
            }
        }

        test("builds the picture from the bottom to the top") {
            val low = arrivalOf(target = Offset(x = 0.5f, y = 1f), index = 0, progress = 0.4f, seed = SEED)
            val high = arrivalOf(target = Offset(x = 0.5f, y = 0f), index = 0, progress = 0.4f, seed = SEED)
            low shouldBeGreaterThan high
        }
    }
})
