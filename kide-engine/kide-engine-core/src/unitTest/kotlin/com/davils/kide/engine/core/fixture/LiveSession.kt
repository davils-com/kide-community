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

package com.davils.kide.engine.core.fixture

import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.core.Application
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class LiveSession(override val application: Application, private val scope: CoroutineScope) : DesktopSession {
    override val router: Router
        get() {
            val addons = application.host.addons
            return addons.find(Navigation).shouldNotBeNull()
        }

    override fun show() = Unit

    override fun quit() = Unit

    override fun launch(action: suspend DesktopSession.() -> Unit) {
        val _ = scope.launch { action() }
    }
}
