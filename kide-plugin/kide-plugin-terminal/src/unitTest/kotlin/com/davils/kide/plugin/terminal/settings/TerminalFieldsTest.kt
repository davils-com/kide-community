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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.extension.Extensions
import com.davils.kide.plugin.terminal.TerminalPlugin
import com.davils.kide.plugin.terminal.fixture.FakeStarter
import com.davils.kide.plugin.terminal.fixture.hostOf
import com.davils.kide.plugin.terminal.look.LookChoice
import com.davils.kide.plugin.terminal.profile.TerminalProfile
import com.davils.kide.sdk.core.settings.SettingsField
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kide.sdk.testing.PluginTest
import com.davils.kide.sdk.testing.testPlugin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private val PAGES: AddonId = AddonId("com.davils.kide.settings")

private const val FIELDS: Int = 21

private val CHANGED = TerminalOptions(
    fontFamily = "Menlo",
    fontSize = 20,
    hasLigatures = false,
    cursor = CursorChoice.Bar,
    isCursorBlinking = false,
    historyLines = 1_000,
    isOptionAlt = true,
    isCopiedOnSelect = true,
    isPasteAsked = false,
    isCloseAsked = false,
    clipboard = ClipboardChoice.Forbid,
    isIntegrated = false,
    isPictureShown = false,
    noticeSeconds = 5,
    areLinksOpened = false,
    isSavable = false,
    isRecordable = false,
    allowedShells = listOf("zsh"),
    snippets = listOf(Snippet(name = "Log", text = "git log", isRun = true)),
    defaultProfile = "zsh",
    profiles = listOf(
        TerminalProfile(
            id = "profile-1",
            name = "Fish",
            shell = "/bin/fish",
            arguments = listOf("-l"),
            folder = "~",
            look = LookChoice.Kitty,
            folders = listOf("~/work"),
            hosts = listOf("ada"),
        ),
    ),
)

private fun PluginTest<*>.fields(): List<SettingsField<TerminalOptions>> {
    val addons = navigation.host.addons
    val pages = addons.find(PAGES, Extensions::class).shouldNotBeNull()
    val [extension] = pages.values.value
    val page = extension.value as SettingsPage<*>
    return page.fields.filterIsInstance<SettingsField<TerminalOptions>>()
}

private fun <T> SettingsField<T>.take(from: T, into: T): T = when (this) {
    is SettingsField.Text -> write(into, read(from))
    is SettingsField.Number -> write(into, read(from))
    is SettingsField.Toggle -> write(into, read(from))
    is SettingsField.Lines -> write(into, read(from))
    is SettingsField.Font -> write(into, read(from))
    is SettingsField.Color -> write(into, read(from))
    is SettingsField.Choice<T, *> -> choose(from, into)
    is SettingsField.Items<T, *> -> build(from, into)
}

private fun <T, I : Any> SettingsField.Items<T, I>.build(from: T, into: T): T {
    val built = read(from).fold(emptyList<I>()) { items, wanted ->
        val item = fields.fold(create(items)) { found, field -> field.take(from = wanted, into = found) }
        items + item
    }
    return write(into, built)
}

private fun <T, V : Any> SettingsField.Choice<T, V>.choose(from: T, into: T): T = write(into, read(from))

class TerminalFieldsTest : FunSpec({
    test("every field of the page changes its own setting and no other") {
        testPlugin(TerminalPlugin(hostOf(FakeStarter()))) {
            val fields = fields()
            fields.size shouldBe FIELDS
            val usual = TerminalOptions()
            fields.fold(usual) { options, field -> field.take(from = CHANGED, into = options) } shouldBe CHANGED
            fields.map { field -> field.take(from = usual, into = usual) }.distinct() shouldBe listOf(usual)
        }
    }
})
