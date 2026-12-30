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

package com.davils.kide.engine.core.app.addon.plugin

import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.presentation.composable.slot.Contribution
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.core.domain.LiveValue

internal class PluginPages(
    findContributions: () -> LiveValue<List<Contribution<*>>>,
    findPlugins: () -> PluginSource,
) {
    val contributions: LiveValue<List<Contribution<*>>> by lazy(findContributions)

    private val plugins: PluginSource by lazy(findPlugins)

    fun recover(failure: Throwable): WindowRecovery {
        val injections = contributions.current().map { contribution -> contribution.injection }
        val involved = injections.filter { injection -> injection.isInvolvedIn(failure) }
        val removed = involved.ifEmpty { injections }.map { injection -> injection.plugin }
        if (removed.isEmpty()) return WindowRecovery.Fail
        removed.distinct().forEach { plugin -> plugins.crashed(id = plugin, failure = failure.javaClass.name) }
        return WindowRecovery.Rebuild
    }
}
