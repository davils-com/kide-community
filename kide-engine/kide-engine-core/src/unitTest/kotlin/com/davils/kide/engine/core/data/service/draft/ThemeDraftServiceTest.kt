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

package com.davils.kide.engine.core.data.service.draft

import com.davils.kide.engine.core.data.dto.DraftRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.NightRecord
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class ThemeDraftServiceTest : FunSpec({
    context("the draft of the themes") {
        test("keeps a theme back until it is applied, and then stores it before the choice of it") {
            val draft = DraftService()
            val source = ThemeMock()
            val themes = ThemeDraftService(source = source, draft = draft)
            val look = AppearanceDraftService(source = AppearanceMock(), draft = draft)
            look.writeTheme(isDark = true, id = NightRecord.id) shouldBe true
            themes.write(id = NightRecord.id, scheme = Night) shouldBe true
            themes.records.current() shouldContain NightRecord
            source.records.current() shouldNotContain NightRecord
            draft.records.current() shouldBe DraftRecord(changes = 2)
            draft.apply() shouldBe true
            source.records.current() shouldContain NightRecord
            draft.records.current() shouldBe DraftRecord()
        }

        test("changes a theme in its place and takes it away") {
            val draft = DraftService()
            val source = ThemeMock(records = listOf(NightRecord))
            val themes = ThemeDraftService(source = source, draft = draft)
            val renamed = Night.copy(name = "Late night")
            val before = themes.records.current().map(ThemeRecord::id)
            themes.write(id = NightRecord.id, scheme = renamed) shouldBe true
            themes.records.current().map(ThemeRecord::id) shouldBe before
            themes.write(id = NightRecord.id, scheme = Night) shouldBe true
            draft.records.current() shouldBe DraftRecord()
            themes.remove(NightRecord.id) shouldBe true
            themes.records.current() shouldNotContain NightRecord
            source.records.current() shouldContain NightRecord
            draft.discard()
            themes.records.current() shouldContain NightRecord
        }

        test("gives every new theme an id of its own") {
            val themes = ThemeDraftService(source = ThemeMock(), draft = DraftService())
            themes.freeId(Night.name) shouldBe NightRecord.id
            themes.write(id = NightRecord.id, scheme = Night) shouldBe true
            themes.freeId(Night.name) shouldBe "night-2"
        }

        test("reads and writes texts without a draft") {
            val source = ThemeMock(texts = mapOf("text" to ThemeText.Read(Night)))
            val themes = ThemeDraftService(source = source, draft = DraftService())
            themes.textOf(Night) shouldBe "name: Night"
            themes.read(text = "text", name = "other") shouldBe ThemeText.Read(Night)
        }
    }
})
