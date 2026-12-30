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

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.dto.DraftRecord
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.fixture.PingRecord
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kore.core.size.gibibytes
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.days

private const val LARGE: Float = 1.5f

private fun PluginSource.only(): PluginRecord {
    val plugins = records.current()
    return plugins.single()
}

class DraftServiceTest : FunSpec({
    context("the draft of the settings") {
        test("shows changes that are not stored yet and stores them together") {
            val draft = DraftService()
            val source = AppearanceMock()
            val drafted = AppearanceDraftService(source = source, draft = draft)
            drafted.writeMode(ColorMode.Dark) shouldBe true
            drafted.writeTextScale(LARGE) shouldBe true
            drafted.writeInterfaceScale(LARGE) shouldBe true
            val whole = AppearanceRecord(textScale = LARGE, interfaceScale = LARGE, mode = ColorMode.Dark)
            drafted.records.current() shouldBe whole
            source.records.current() shouldBe AppearanceRecord(textScale = 1f, interfaceScale = 1f)
            draft.records.current() shouldBe DraftRecord(changes = 3)
            draft.apply() shouldBe true
            source.records.current() shouldBe whole
            drafted.records.current() shouldBe whole
            draft.records.current() shouldBe DraftRecord()
        }

        test("knows no change when a value is what is stored") {
            val draft = DraftService()
            val drafted = AppearanceDraftService(source = AppearanceMock(), draft = draft)
            drafted.writeTextScale(LARGE) shouldBe true
            drafted.writeTextScale(2f) shouldBe true
            draft.records.current() shouldBe DraftRecord(changes = 1)
            drafted.writeTextScale(1f) shouldBe true
            draft.records.current() shouldBe DraftRecord()
        }

        test("keeps a refused change until it is taken back") {
            val draft = DraftService()
            val drafted = AppearanceDraftService(source = AppearanceMock(isWritable = false), draft = draft)
            drafted.writeTextScale(LARGE) shouldBe true
            draft.apply() shouldBe false
            draft.records.current() shouldBe DraftRecord(changes = 1, isFailed = true)
            drafted.records.current().textScale shouldBe LARGE
            draft.discard()
            draft.records.current() shouldBe DraftRecord()
            drafted.records.current().textScale shouldBe 1f
        }

        test("holds the language and the log") {
            val draft = DraftService()
            val language = LanguageMock(LanguageRecord(chosen = null, languages = EngineLanguages.all))
            val file = LogFileRecord(location = "/logs", maxAge = 7.days, maxTotalSize = 1.gibibytes)
            val log = LogMock(LogRecord(level = LogLevel.Info, file = file))
            val spoken = LanguageDraftService(source = language, draft = draft)
            val logged = LogDraftService(source = log, draft = draft)
            spoken.write("de") shouldBe true
            logged.writeLevel(LogLevel.Debug) shouldBe true
            logged.writeMaxAge(1.days) shouldBe true
            logged.writeMaxTotalSize(2.gibibytes) shouldBe true
            val changed = LogRecord(
                level = LogLevel.Debug,
                file = file.copy(maxAge = 1.days, maxTotalSize = 2.gibibytes),
            )
            logged.records.current() shouldBe changed
            draft.apply() shouldBe true
            language.records.current().chosen shouldBe "de"
            log.records.current() shouldBe changed
        }
    }

    context("the draft of the plugins") {
        test("switches a plugin when it is applied") {
            val draft = DraftService()
            val source = PluginMock(plugins = listOf(PingRecord))
            val drafted = PluginDraftService(source = source, draft = draft)
            drafted.enable(id = PingRecord.id, isEnabled = false) shouldBe null
            drafted.only().isEnabled shouldBe false
            source.only().isEnabled shouldBe true
            draft.apply() shouldBe true
            source.only().isEnabled shouldBe false
        }

        test("says why a plugin was not switched until the change is taken back") {
            val draft = DraftService()
            val fault = PluginFault(FaultKind.StillNeeded)
            val source = PluginMock(plugins = listOf(PingRecord), fault = fault)
            val drafted = PluginDraftService(source = source, draft = draft)
            drafted.enable(id = PingRecord.id, isEnabled = false) shouldBe null
            draft.apply() shouldBe false
            drafted.only().refused shouldBe fault
            draft.discard()
            drafted.records.current() shouldBe listOf(PingRecord)
        }

        test("allows unsigned plugins when it is applied") {
            val draft = DraftService()
            val source = PluginMock()
            val drafted = PluginDraftService(source = source, draft = draft)
            drafted.allowUnsigned(true) shouldBe null
            drafted.unsigned.current().isAllowed shouldBe true
            source.unsigned.current().isAllowed shouldBe false
            draft.records.current() shouldBe DraftRecord(changes = 1)
            draft.apply() shouldBe true
            source.unsigned.current().isAllowed shouldBe true
        }

        test("forgets the switch of a removed plugin") {
            val draft = DraftService()
            val drafted = PluginDraftService(source = PluginMock(plugins = listOf(PingRecord)), draft = draft)
            drafted.enable(id = PingRecord.id, isEnabled = false) shouldBe null
            drafted.uninstall(id = PingRecord.id, isErasing = true) shouldBe null
            draft.records.current() shouldBe DraftRecord()
            drafted.records.current() shouldBe emptyList()
        }
    }
})
