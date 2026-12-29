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

package com.davils.kide.sdk.testing.internal

import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.testing.TestNavigation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class TestSession(private val navigation: TestNavigation, private val scope: CoroutineScope) : DesktopSession {
    override val application: Application get() = error("A test of a plugin runs no application")

    override val router: Router get() = navigation.router

    override fun show() {
        val windows = router.windows
        val window = windows.focused.value ?: windows.windows.value.firstOrNull()
        if (window == null) return launch { val _ = windows.open(MainWindow) }
        val _ = windows.focus(window)
    }

    override fun quit() {
        launch { val _ = router.windows.closeAll() }
    }

    override fun launch(action: suspend DesktopSession.() -> Unit) {
        val _ = scope.launch { action() }
    }
}
