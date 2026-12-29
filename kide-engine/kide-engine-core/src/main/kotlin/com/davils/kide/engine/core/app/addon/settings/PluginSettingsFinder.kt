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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.extension.Extensions
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginSettingsRepository
import com.davils.kide.engine.core.data.service.draft.DraftService
import com.davils.kide.engine.core.data.service.draft.PluginSettingsDraftService
import com.davils.kide.engine.core.data.service.plugin.PluginSettingsService
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.translation.core.message.Message

internal class PluginSettingsFinder(
    private val pages: Extensions<SettingsPage<*>>,
    private val configs: () -> Configs,
    private val plugins: () -> PluginRepository,
    private val draft: DraftService,
) {
    fun find(plugin: AddonId): PluginSettingsRepository<*>? {
        val found = pages.values.value.find { page -> page.value.plugin == plugin } ?: return null
        return repositoryOf(found.value)
    }

    fun titleOf(plugin: AddonId): Message? {
        val repository = find(plugin) ?: return null
        val settings = repository.settings.current()
        return settings.title
    }

    private fun <T> repositoryOf(page: SettingsPage<T>): PluginSettingsRepository<T>? {
        val config = configs().find(page.definition) ?: return null
        val icons = plugins().icons()
        val service = PluginSettingsService(page = page, config = config, icon = icons[page.plugin.value])
        return PluginSettingsRepository(PluginSettingsDraftService(source = service, draft = draft))
    }
}
