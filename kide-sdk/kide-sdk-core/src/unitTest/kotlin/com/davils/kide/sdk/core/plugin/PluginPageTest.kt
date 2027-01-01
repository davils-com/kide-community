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

package com.davils.kide.sdk.core.plugin

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.withKeyDown
import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.fixture.DrawnPage
import com.davils.kide.sdk.core.fixture.FOCUSED
import com.davils.kide.sdk.core.fixture.FocusedKeys
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.Probe
import com.davils.kide.sdk.core.fixture.ProbePlugin
import com.davils.kide.sdk.core.fixture.ProbeRoute
import com.davils.kide.sdk.core.fixture.arrive
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val SHOWN: String = "1"

@OptIn(ExperimentalTestApi::class)
class PluginPageTest : FunSpec({
    context("the shortcut of a plugin") {
        test("reaches the state of the plugin") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val keymap = navigation.host.addons.find(Shortcuts)
                val probe = navigation.host.addons.find(AddonId("com.davils.probe"), Probe::class)
                keymap.shouldNotBeNull()
                probe.shouldNotBeNull()
                runComposeUiTest {
                    setContent { FocusedKeys(keymap) }
                    onNodeWithTag(FOCUSED).requestFocus()
                    onNodeWithTag(FOCUSED).performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.P) } }
                    waitUntil { probe.triggered == 1 }
                }
            }
        }
    }

    context("the page of a plugin") {
        test("draws the one state of the plugin and nothing once it is unloaded") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val pages = navigation.awaitWindow(HomeWindow).pages
                pages.arrive(ProbeRoute)
                val entry = pages.stack.value.top
                entry.shouldNotBeNull()
                val id = AddonId("com.davils.probe")
                val probe = navigation.host.addons.find(id, Probe::class)
                probe?.trigger()
                runComposeUiTest {
                    setContent { DrawnPage(entry.destination) }
                    onNodeWithText(SHOWN).assertIsDisplayed()
                    navigation.unload(id)?.isClean shouldBe true
                    waitUntilDoesNotExist(hasText(SHOWN))
                }
            }
        }
    }
})
