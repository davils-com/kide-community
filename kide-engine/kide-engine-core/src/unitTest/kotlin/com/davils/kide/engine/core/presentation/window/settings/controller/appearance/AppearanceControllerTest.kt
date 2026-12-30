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

package com.davils.kide.engine.core.presentation.window.settings.controller.appearance

import com.davils.kide.engine.core.app.addon.settings.appearanceControllerOf
import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.domain.usecase.appearance.ResetDisplay
import com.davils.kide.engine.core.fixture.started
import com.davils.kiro.application.core.domain.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private fun controllerOf(source: AppearanceMock): AppearanceController =
    appearanceControllerOf(AppearanceRepository(source))

class AppearanceControllerTest : FunSpec({
    context("the controller of the look") {
        test("changes the colors, the size and the scale and takes all back") {
            val controller = controllerOf(AppearanceMock())
            started(controller) {
                controller.recolor(ColorScheme.Dark)
                controller.resize(FontSize(points = 20))
                controller.rescale(InterfaceScale(percent = 150))
                val _ = controller.state.first { state ->
                    val display = state.display
                    display.scheme.value == ColorScheme.Dark &&
                        display.fontSize.value.points == 20 &&
                        display.interfaceScale.value.percent == 150
                }
                controller.restore()
                val _ = controller.state.first { state ->
                    val display = state.display
                    display.scheme.value == ColorScheme.System &&
                        display.fontSize.value == FontSize.Default &&
                        display.interfaceScale.value == InterfaceScale.Default
                }
            }
        }

        test("tells that a change was not saved and keeps the value") {
            val controller = controllerOf(AppearanceMock(isWritable = false))
            started(controller) {
                controller.resize(FontSize(points = 20))
                val failed = controller.state.first { state -> state.isFailed }
                failed.display.fontSize.value shouldBe FontSize.Default
            }
        }

        test("asks for no size outside the range") {
            val controller = controllerOf(AppearanceMock(isWritable = false))
            started(controller) {
                controller.resize(FontSize(points = 100))
                controller.state.value.isFailed shouldBe false
            }
        }

        test("takes back only what no administrator enforces") {
            val enforced = AppearanceRecord(textScale = 2f, interfaceScale = 2f, isTextScaleEnforced = true)
            val source = AppearanceMock(enforced)
            val resetDisplay = ResetDisplay(AppearanceRepository(source))
            resetDisplay() shouldBe true
            source.records.current() shouldBe enforced.copy(interfaceScale = 1f)
        }
    }
})
