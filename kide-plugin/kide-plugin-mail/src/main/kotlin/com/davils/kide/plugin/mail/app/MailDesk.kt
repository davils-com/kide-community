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

package com.davils.kide.plugin.mail.app

import com.davils.kide.sdk.core.plugin.PluginScope
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.core.settings.openSettings
import com.davils.kiro.application.addon.navigation.route.Route
import java.util.concurrent.atomic.AtomicReference

internal class MailDesk {
    private val services: AtomicReference<PluginScope?> = AtomicReference()

    val current: Services get() = checkNotNull(services.get()) { "The plugin Mail does not run" }

    fun open(scope: PluginScope) {
        services.set(scope)
    }

    suspend fun openSettings(route: Route) {
        val _ = services.get()?.openSettings(route)
    }

    fun close() {
        services.set(null)
    }

    inline fun <reified T : Any> find(): T = current.service()
}
