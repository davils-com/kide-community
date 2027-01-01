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

package com.davils.kide.sdk.core.settings

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.fixture.CollectedPages
import com.davils.kide.sdk.core.fixture.Probe
import com.davils.kide.sdk.core.fixture.ProbeMode
import com.davils.kide.sdk.core.fixture.ProbePart
import com.davils.kide.sdk.core.fixture.ProbePlugin
import com.davils.kide.sdk.core.fixture.ProbeSettings
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf

private val ID: AddonId = AddonId("com.davils.probe")
private val LABEL: Message = Message.of("Label")
private const val ADDRESS: String = "address"
private const val OTHER: String = "other"
private const val SECONDS: Int = 9

private fun builder(): SettingsPageBuilder<ProbeSettings> = SettingsPageBuilder(setOf(ADDRESS))

private fun pagesOf(navigation: TestNavigation): List<SettingsPage<*>> {
    val pages = navigation.host.addons.find(CollectedPages) ?: return emptyList()
    return pages.values.value.map { extension -> extension.value }
}

class SettingsPageTest : FunSpec({
    context("the settings of a plugin") {
        test("are offered as a page, saved in a file and followed by the plugin") {
            val root = tempdir()
            hosted(root = root) { navigation ->
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val page = pagesOf(navigation).single()
                page.plugin shouldBe ID
                page.fields.map { field -> field.name } shouldBe listOf(ADDRESS, "timeout", "isLoud", "mode")
                val probe = navigation.host.addons.find(ID, Probe::class)
                probe.shouldNotBeNull()
                val _ = probe.settings.update { settings -> settings.copy(timeout = SECONDS) }
                val _ = probe.settings.flush()
                probe.settings.value.value.timeout shouldBe SECONDS
                val files = root.walkTopDown().filter { file -> file.name == "com-davils-probe.yaml" }
                val text = files.single().readText()
                text shouldContain "timeout: $SECONDS"
                text shouldNotContain ADDRESS
                navigation.host.unload(ID).failureOrNull() shouldBe null
                pagesOf(navigation) shouldBe emptyList()
            }
        }

        test("change one value and keep the others") {
            val builder = builder()
            builder.text(ProbeSettings::address, label = LABEL) { value -> copy(address = value) }
            val field = builder.build().single()
            field.shouldBeInstanceOf<SettingsField.Text<ProbeSettings>>()
            val changed = field.write(ProbeSettings(timeout = SECONDS), OTHER)
            changed shouldBe ProbeSettings(address = OTHER, timeout = SECONDS)
            field.read(changed) shouldBe OTHER
            field.toString() shouldBe "Text(address)"
        }

        test("have a field for a number, a switch and a choice") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val page = pagesOf(navigation).single()
                page.toString() shouldBe "SettingsPage(com.davils.probe, fields=4)"
                page.fields.map { field -> "$field" } shouldBe
                    listOf("Text(address)", "Number(timeout)", "Toggle(isLoud)", "Choice(mode)")
            }
        }

        test("have a field for lines, a font, a color and a list") {
            val builder = SettingsPageBuilder<ProbeSettings>(setOf(ADDRESS, "folders", "parts"))
            builder.lines(ProbeSettings::folders, label = LABEL) { value -> copy(folders = value) }
            builder.font(ProbeSettings::address, label = LABEL, isFixedWidth = true) { value -> copy(address = value) }
            builder.items(
                property = ProbeSettings::parts,
                label = LABEL,
                add = LABEL,
                titleOf = ProbePart::name,
                create = { parts -> ProbePart("part ${parts.size}") },
                change = { value -> copy(parts = value) },
            ) {
                color(ProbePart::color, label = LABEL) { value -> copy(color = value) }
            }
            val fields = builder.build()
            fields.map { field -> "$field" } shouldBe listOf("Lines(folders)", "Font(address)", "Items(parts)")
            val list = fields.last()
            list.shouldBeInstanceOf<SettingsField.Items<ProbeSettings, ProbePart>>()
            val color = list.fields.single()
            color.shouldBeInstanceOf<SettingsField.Color<ProbePart>>()
            "$color" shouldBe "Color(color)"
            val part = color.write(list.create(emptyList()), "#102030")
            list.titleOf(part) shouldBe "part 0"
            part shouldBe ProbePart(name = "part 0", color = "#102030")
            list.read(list.write(ProbeSettings(), listOf(part))) shouldBe listOf(part)
        }

        test("offer options that are equal when their values and labels are") {
            val option = SettingsOption(value = ProbeMode.Quick, label = LABEL)
            option shouldBe SettingsOption(value = ProbeMode.Quick, label = LABEL)
            option.hashCode() shouldBe SettingsOption(value = ProbeMode.Quick, label = LABEL).hashCode()
            option shouldNotBe SettingsOption(value = ProbeMode.Thorough, label = LABEL)
            option.toString() shouldBe "SettingsOption($LABEL)"
        }

        test("have one field for a value that exists") {
            val builder = builder()
            shouldThrow<IllegalArgumentException> { builder.toggle(ProbeSettings::isLoud, LABEL) { copy() } }
            builder.text(ProbeSettings::address, LABEL) { copy() }
            shouldThrow<IllegalArgumentException> { builder.text(ProbeSettings::address, LABEL) { copy() } }
        }

        test("are opened by the id of the plugin") {
            SettingsRoute(ID) shouldBe SettingsRoute(ID)
            SettingsRoute(ID).hashCode() shouldBe ID.hashCode()
            SettingsRoute(ID) shouldNotBe SettingsRoute(AddonId("com.davils.other"))
            SettingsRoute(ID).toString() shouldBe "SettingsRoute(com.davils.probe)"
        }
    }
})
