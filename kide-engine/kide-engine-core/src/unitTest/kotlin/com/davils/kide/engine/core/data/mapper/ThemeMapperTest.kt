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

import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOwner
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.NightRecord
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ThemeMapperTest : FunSpec({
    context("a theme") {
        test("says whose it is") {
            val mapper = ThemeMapper()
            val owners = ThemeOrigin.entries.map { origin -> mapper.toDomain(NightRecord.copy(origin = origin)).owner }
            owners shouldBe listOf(
                ThemeOwner.Kide,
                ThemeOwner.Plugin,
                ThemeOwner.Computer,
                ThemeOwner.User,
                ThemeOwner.Administrator,
            )
            val theme = mapper.toDomain(NightRecord)
            theme shouldBe Theme(id = "night", scheme = Night, owner = ThemeOwner.User)
            theme.isOwn shouldBe true
        }

        test("says why its text cannot be used") {
            val mapper = ThemeMapper()
            mapper.readOf(ThemeText.Read(Night)) shouldBe Outcome.Success(Night)
            mapper.readOf(ThemeText.Newer) shouldBe Outcome.Failure(ThemeProblem.Newer)
            mapper.readOf(ThemeText.Invalid) shouldBe Outcome.Failure(ThemeProblem.Invalid)
        }
    }
})
