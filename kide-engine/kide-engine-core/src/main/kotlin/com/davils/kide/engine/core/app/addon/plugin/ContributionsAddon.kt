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

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.Extension
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.domain.model.plugin.PluginOverview
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.presentation.composable.slot.Contribution
import com.davils.kide.sdk.core.slot.Injection
import com.davils.kide.sdk.core.slot.Injections
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

private const val ID: String = "com.davils.kide.contributions"

internal typealias ContributionsAddon = Addon<UnconfiguredBuilder, Unconfigured, LiveValue<List<Contribution<*>>>>

internal fun contributionsAddon(plugins: PluginsAddon): ContributionsAddon = createAddon(id = ID) {
    val injections = declare(Injections)
    val installed = requires(plugins)
    start {
        val overview = PluginRepository(installed.get()).overview
        contributionsOf(injections = injections.values, overview = overview)
    }
}

private fun contributionsOf(
    injections: StateFlow<List<Extension<Injection<*>>>>,
    overview: LiveValue<PluginOverview>,
): LiveValue<List<Contribution<*>>> {
    val changes = combine(injections, overview.changes, ::contributionsOf)
    return liveValueOf(changes = changes) { contributionsOf(injections.value, overview.current()) }
}

private fun contributionsOf(
    injections: List<Extension<Injection<*>>>,
    overview: PluginOverview,
): List<Contribution<*>> {
    val icons = overview.plugins.associate { plugin -> plugin.id to plugin.icon }
    val crashed = overview.plugins.filter { plugin -> plugin.refusal?.reason == RefusalReason.Crashed }
    val hidden = crashed.map { plugin -> plugin.id }
    val added = injections.map { extension -> extension.value }.filterNot { added -> added.plugin in hidden }
    val ordered = added.sortedBy { injection -> injection.plugin }
    return ordered.map { injection -> Contribution(injection = injection, icon = icons[injection.plugin]) }
}
