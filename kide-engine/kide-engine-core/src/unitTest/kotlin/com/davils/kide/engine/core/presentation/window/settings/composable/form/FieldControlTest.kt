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

package com.davils.kide.engine.core.presentation.window.settings.composable.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.app.addon.EnginePoints
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.container
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldBeSorted
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import java.io.File

private const val USUAL: String = "Usual font"

private const val ADD: String = "Add a part"

private val TYPED: String = listOf("one", "", " two ", "").joinToString(separator = "\n")

@Suppress("UNCHECKED_CAST")
@OptIn(ExperimentalTestApi::class)
private suspend fun showing(
    root: File,
    name: String,
    isEnabled: Boolean = true,
    block: suspend ComposeUiTest.(text: () -> String) -> Unit,
) {
    val archives = PluginArchives.create()
    running(root) { application ->
        application.plugins.install(archive = archives.signed(), isTrusting = true) shouldBe null
        val points = application.container.get<EnginePoints>()
        val pages = points.pages.values.first { found -> found.isNotEmpty() }
        val page = pages.single().value as SettingsPage<Any>
        val field = page.fields.single { found -> found.name == name }
        val configs = application.host.addons.find(Config)
        val config = configs?.find(page.definition)
        var settings by mutableStateOf(config.shouldNotBeNull().value.value)
        runComposeUiTest {
            setContent {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    FieldControl(field = field, settings = settings, isEnabled = isEnabled) { transform ->
                        settings = transform(settings)
                    }
                }
            }
            block { "$settings" }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class FieldControlTest : FunSpec({
    context("a field of a plugin") {
        test("takes one value from every line that is not empty") {
            showing(root = tempdir(), name = "tags") { text ->
                onNode(hasSetTextAction()).performTextReplacement(TYPED)
                waitUntil { "tags=[one, two]" in text() }
                onNode(hasSetTextAction() and hasText(TYPED)).assertExists()
            }
        }

        test("takes the name of an installed font, or none") {
            showing(root = tempdir(), name = "font") { text ->
                onNodeWithText("Mine").performClick()
                onNodeWithText(USUAL).performClick()
                waitUntil { "font=," in text() }
            }
        }

        test("takes a color, or none") {
            showing(root = tempdir(), name = "tint") { text ->
                onNode(hasSetTextAction()).performTextReplacement("#102030")
                waitUntil { "tint=#102030" in text() }
                onNodeWithContentDescription("Reset Tint", substring = true).performClick()
                waitUntil { "tint=," in text() }
            }
        }

        test("adds, changes and removes the entries of a list") {
            showing(root = tempdir(), name = "parts") { text ->
                repeat(2) { onNodeWithText(ADD).performClick() }
                waitUntil { "parts=[NotePart(name=), NotePart(name=)]" in text() }
                onNode(hasSetTextAction()).performTextReplacement("roof")
                waitUntil { "parts=[NotePart(name=), NotePart(name=roof)]" in text() }
                onNodeWithText("Unnamed").performClick()
                onNodeWithText("Remove").performClick()
                waitUntil { "parts=[NotePart(name=roof)]" in text() }
            }
        }

        test("is locked as a whole") {
            listOf("tags", "tint", "parts").forEach { name ->
                showing(root = tempdir(), name = name, isEnabled = false) { _ ->
                    val usable = onAllNodes(isEnabled() and (hasSetTextAction() or hasClickAction()))
                    usable.assertCountEquals(0)
                    val locked = onAllNodes(isNotEnabled())
                    locked.fetchSemanticsNodes().shouldNotBeEmpty()
                }
            }
        }
    }

    context("the installed fonts") {
        test("are named once, in their order, and those with a fixed width on request") {
            val all = InstalledFonts.names(isFixedWidth = false)
            all.shouldNotBeEmpty()
            all.map(String::lowercase).shouldBeSorted()
            all shouldContainAll InstalledFonts.names(isFixedWidth = true)
        }
    }
})
