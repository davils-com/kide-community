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

package com.davils.kide.engine.core.presentation.tray

import com.davils.kide.engine.core.fixture.RecordingSession
import com.davils.kiro.application.addon.desktop.testing.TestTray
import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val OPEN: String = "Open Kide"
private const val SETTINGS: String = "Settings"
private const val QUIT: String = "Quit Kide"
private const val RULE: String = "-"

class TrayMenuTest : FunSpec({
    context("the menu of the tray") {
        test("opens Kide and its settings and ends it") {
            val session = RecordingSession()
            val tray = TestTray(session) { engineMenu(onSettings = { session.launch {} }) }
            tray.labels shouldBe listOf(OPEN, SETTINGS, RULE, QUIT)
            listOf(OPEN, SETTINGS, QUIT).all { label -> tray.choose(label) } shouldBe true
            session.calls shouldBe listOf("show", "launch", "quit")
        }

        test("has no entry for the settings while they are not available") {
            val tray = TestTray(RecordingSession()) { engineMenu(onSettings = null) }
            tray.labels shouldBe listOf(OPEN, RULE, QUIT)
        }

        test("holds the entries of the plugins between them") {
            val entry = TrayEntry { item(label = "Ping", onClick = {}) }
            val tray = TestTray(session = RecordingSession(), entries = listOf(entry)) { engineMenu(onSettings = {}) }
            tray.labels shouldBe listOf(OPEN, SETTINGS, RULE, "Ping", RULE, QUIT)
        }
    }
})
