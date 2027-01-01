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

package com.davils.kide.plugin.terminal.settings

import com.davils.kide.plugin.terminal.fixture.withBoard
import com.davils.kide.plugin.terminal.profile.TerminalProfile
import com.davils.kiro.platform.terminal.cursor.CursorShape
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LINES: Int = 500

private val FILE: String = listOf(
    "defaultProfile: work",
    "profiles:",
    "  - id: work",
    "    name: Work",
    "    shell: /bin/bash",
    "    arguments: [--norc]",
    "    folder: ~/work",
    "    variables: { STAGE: test }",
    "  - id: plain",
    "fontFamily: Menlo",
    "fontSize: 15",
    "hasLigatures: false",
    "cursor: bar",
    "isCursorBlinking: false",
    "historyLines: 500",
    "isOptionAlt: true",
    "isCopiedOnSelect: true",
    "isPasteAsked: false",
    "isCloseAsked: false",
    "clipboard: forbid",
).joinToString(separator = "\n")

private val WORK = TerminalProfile(
    id = "work",
    name = "Work",
    shell = "/bin/bash",
    arguments = listOf("--norc"),
    folder = "~/work",
    variables = mapOf("STAGE" to "test"),
)

private val OPTIONS = TerminalOptions(
    defaultProfile = "work",
    profiles = listOf(WORK, TerminalProfile(id = "plain")),
    fontFamily = "Menlo",
    fontSize = 15,
    hasLigatures = false,
    cursor = CursorChoice.Bar,
    isCursorBlinking = false,
    historyLines = LINES,
    isOptionAlt = true,
    isCopiedOnSelect = true,
    isPasteAsked = false,
    isCloseAsked = false,
    clipboard = ClipboardChoice.Forbid,
)

class TerminalOptionsTest : FunSpec({
    test("every setting is read from the file") {
        withBoard(settings = FILE) { store.options.value shouldBe OPTIONS }
    }

    test("a terminal gets its settings within its bounds") {
        val settings = OPTIONS.toSettings()
        settings.historyLines shouldBe LINES
        settings.cursorShape shouldBe CursorShape.Bar
        settings.isCursorBlinking shouldBe false
        settings.isClipboardWritable shouldBe false
        OPTIONS.copy(historyLines = -4).toSettings().historyLines shouldBe 0
        OPTIONS.copy(historyLines = Int.MAX_VALUE).toSettings().historyLines shouldBe HISTORY.last
    }
})
