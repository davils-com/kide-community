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

package com.davils.kide.engine.core.fixture.project

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.app.EngineShell
import com.davils.kide.engine.core.app.addon.menubar.EngineMenu
import com.davils.kide.engine.core.app.addon.menubar.productFacts
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.settings.SettingsEntrance
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.presentation.composable.slot.Contribution
import com.davils.kide.engine.core.presentation.menubar.WindowCommands
import com.davils.kide.engine.core.presentation.window.start.OnboardingRoute
import com.davils.kide.engine.core.presentation.window.start.ProjectsRoute
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHost
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 15.seconds
private val MAIN: AddonId = AddonId("com.davils.kide.main")
private val SETTINGS: AddonId = AddonId("com.davils.kide.settings")
private val CONTRIBUTIONS: AddonId = AddonId("com.davils.kide.contributions")
private val ONBOARDING: AddonId = AddonId("com.davils.kide.onboarding")

internal val Application.windowRouter: WindowRouter
    get() {
        val addons = host.addons
        return addons.find(Navigation).shouldNotBeNull().windows
    }

internal val Application.engineMenu: EngineMenu
    get() {
        val addons = host.addons
        return addons.find(MAIN, EngineMenu::class).shouldNotBeNull()
    }

internal val Application.engineWindows: EngineWindows get() = engineMenu.windows

internal fun Application.menuBarOf(window: WindowHandle): MenuTree {
    val router = host.addons.find(Navigation).shouldNotBeNull()
    return router.menuOf(window = window, key = Menus.Bar).shouldNotBeNull()
}

internal val Application.settingsEntrance: SettingsEntrance
    get() {
        val addons = host.addons
        return addons.find(SETTINGS, SettingsEntrance::class).shouldNotBeNull()
    }

internal suspend fun Application.awaitWindows(vararg kinds: String): List<WindowHandle> = withTimeout(PATIENCE) {
    windowRouter.windows.first { open -> open.map { window -> window.kind.id } == kinds.toList() }
}

internal suspend fun WindowHandle.awaitPage(condition: (Route?) -> Boolean) {
    val _ = withTimeout(PATIENCE) { pages.stack.first { stack -> condition(stack.page?.route) } }
}

internal suspend fun Application.finishOnboarding(): WindowHandle {
    val addons = host.addons
    val [start] = awaitWindows(START_WINDOW)
    start.awaitPage { route -> route == OnboardingRoute }
    val onboarding = addons.find(ONBOARDING, OnboardingRepository::class).shouldNotBeNull()
    onboarding.keep()
    onboarding.complete()
    start.awaitPage { route -> route == ProjectsRoute }
    return start
}

internal val Application.contributions: LiveValue<List<Contribution<*>>>
    get() {
        val addons = host.addons
        @Suppress("UNCHECKED_CAST")
        return addons.find(CONTRIBUTIONS, LiveValue::class).shouldNotBeNull() as LiveValue<List<Contribution<*>>>
    }

@OptIn(ExperimentalTestApi::class)
internal fun Application.showWindow(window: WindowHandle, width: Dp = Dp.Unspecified, test: ComposeUiTest.() -> Unit) {
    val router = host.addons.find(Navigation).shouldNotBeNull()
    val keymap = host.addons.find(Shortcuts).shouldNotBeNull()
    val commands = WindowCommands(source = engineMenu, details = productFacts(), isNative = false)
    runComposeUiTest {
        setContent {
            ApplicationThemeProvider(theme = Theme.dark()) {
                ShortcutHost(keymap) {
                    Box(Modifier.width(width)) {
                        WindowContent(router = router, window = window, shell = EngineShell(commands) { contributions })
                    }
                }
            }
        }
        test()
    }
}

@OptIn(ExperimentalTestApi::class)
internal suspend fun Application.createProject(
    name: String,
    location: File,
    start: WindowHandle,
    kind: String? = null,
): WindowHandle {
    val known = windowRouter.windows.value
    showWindow(start) {
        onNode(hasText("New project") and hasClickAction()).performClick()
        waitUntil { countOf("Create") == 1 }
        val [first, second] = listOf(0, 1).map { index -> onAllNodes(hasSetTextAction())[index] }
        first.performTextInput(name)
        second.performTextReplacement(location.path)
        kind?.let { title -> onNodeWithText(title).performClick() }
        onNodeWithText("Create").performClick()
        waitUntil(timeoutMillis = PATIENCE.inWholeMilliseconds) {
            windowRouter.windows.value.any { window -> window !in known }
        }
    }
    return withTimeout(PATIENCE) {
        val open = windowRouter.windows.first { open -> open.none { window -> window.id == start.id } }
        open.first { window -> window !in known }
    }
}
