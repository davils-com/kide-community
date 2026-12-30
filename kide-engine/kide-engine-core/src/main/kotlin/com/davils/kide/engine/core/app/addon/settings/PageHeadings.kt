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

package com.davils.kide.engine.core.app.addon.settings

import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.HeadingService
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.domain.model.plugin.PluginOverview
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.presentation.window.settings.SettingsHeadings
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kide.sdk.core.settings.SettingsRoute
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.combine

internal fun headingsOf(
    pages: Extensions<SettingsPage<*>>,
    plugins: PluginSource,
    translator: Translator,
): HeadingRepository {
    val labels = labelsOf(pages = pages, plugins = PluginRepository(plugins).overview)
    return HeadingRepository(HeadingService(pages = labels, formats = translator.formats))
}

private fun labelsOf(
    pages: Extensions<SettingsPage<*>>,
    plugins: LiveValue<PluginOverview>,
): LiveValue<Map<Route, List<Message>>> = liveValueOf(changes = combine(pages.values, plugins.changes, ::joined)) {
    joined(pages = pages.values.value, overview = plugins.current())
}

private fun joined(pages: List<Extension<SettingsPage<*>>>, overview: PluginOverview): Map<Route, List<Message>> {
    val names = overview.plugins.map { plugin -> Message.of(plugin.name) }
    val installed = PluginsRoute to SettingsHeadings.getValue(PluginsRoute) + names
    val described = pages.associate { page -> SettingsRoute(page.value.plugin) to labelsOf(page.value) }
    return SettingsHeadings + installed + described
}

private fun labelsOf(page: SettingsPage<*>): List<Message> =
    listOf(page.title) + page.fields.map { field -> field.label }
