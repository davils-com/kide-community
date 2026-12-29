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

package com.davils.kide.engine.core.data.mapper

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.Display
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val mapper: AppearanceMapper = AppearanceMapper()

private fun read(textScale: Float = 1f, interfaceScale: Float = 1f): Display =
    mapper.toDomain(AppearanceRecord(textScale = textScale, interfaceScale = interfaceScale))

class AppearanceMapperTest : FunSpec({
    context("the look") {
        test("keeps every color scheme on its way to the settings and back") {
            val schemes = ColorScheme.entries
            schemes.map { scheme ->
                val record = AppearanceRecord(textScale = 1f, interfaceScale = 1f, mode = mapper.modeOf(scheme))
                mapper.toDomain(record).scheme.value
            } shouldBe schemes
        }

        test("keeps every font size on its way to the settings and back") {
            val sizes = FontSize.RANGE.map(::FontSize)
            sizes.map { size -> read(textScale = mapper.textScaleOf(size)).fontSize.value } shouldBe sizes
            mapper.textScaleOf(FontSize.Default) shouldBe 1f
        }

        test("keeps every scale on its way to the settings and back") {
            val scales = (50..300).map(::InterfaceScale)
            scales.map { scale -> read(interfaceScale = mapper.factorOf(scale)).interfaceScale.value } shouldBe scales
            mapper.factorOf(InterfaceScale.Default) shouldBe 1f
        }

        test("tells which of its values an administrator enforces") {
            val record = AppearanceRecord(textScale = 1f, interfaceScale = 2f, isTextScaleEnforced = true)
            val display = mapper.toDomain(record)
            display.fontSize shouldBe Setting(value = FontSize.Default, isEnforced = true)
            display.interfaceScale shouldBe Setting(value = InterfaceScale(percent = 200))
        }

        test("allows no size outside its range") {
            FontSize(points = 7).isAllowed shouldBe false
            FontSize(points = 33).isAllowed shouldBe false
        }
    }
})
