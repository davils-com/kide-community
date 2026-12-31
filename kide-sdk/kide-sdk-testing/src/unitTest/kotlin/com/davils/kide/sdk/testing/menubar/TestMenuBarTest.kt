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

package com.davils.kide.sdk.testing.menubar

import com.davils.kide.sdk.testing.fixture.EchoPlugin
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.addon.navigation.menu.Badge
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val VIEW: String = "View"

private const val ECHO: String = "Echo"

private const val LOUD: String = "Loud"

class TestMenuBarTest : FunSpec({
    context("the menu bar of a test") {
        test("shows what the plugin adds under the menus of Kide") {
            testPlugin(EchoPlugin()) {
                val entry = menuBar.await(VIEW, ECHO)
                entry.badge shouldBe Badge.Count(0)
                entry.isOn shouldBe null
                menuBar.labels() shouldContainExactly
                    listOf("View/Echo", "View/Shout", "Echo/Speak", "Echo/-", "Echo/Loud")
                menuBar.await(ECHO).isEnabled shouldBe true
                "$menuBar" shouldBe "TestMenuBar"
            }
        }

        test("chooses an entry once its project is open") {
            testPlugin(EchoPlugin()) {
                val _ = openProject("Nori")
                menuBar.choose(ECHO, "Speak") shouldBe true
                state.spoken shouldBe 1
                menuBar.choose(VIEW, ECHO) shouldBe true
                val entry = menuBar.await(ECHO, LOUD) { found -> found.isOn == true }
                "$entry" shouldBe "TestMenuEntry(Loud, isEnabled=true, isOn=true)"
            }
        }

        test("leaves an entry that is grey alone and says what is there") {
            testPlugin(EchoPlugin()) {
                menuBar.choose(ECHO, "Speak") shouldBe false
                menuBar.choose(VIEW, "Shout") shouldBe false
                state.spoken shouldBe 0
                val failure = shouldThrow<IllegalStateException> { menuBar.await(ECHO, "Whisper") }
                failure.message shouldContain "Echo/Loud"
            }
        }
    }
})
