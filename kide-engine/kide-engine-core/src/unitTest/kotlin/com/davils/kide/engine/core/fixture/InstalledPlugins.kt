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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.app.addon.notice.RunningNotices
import com.davils.kide.engine.core.app.addon.plugin.PluginPages
import com.davils.kide.engine.core.data.dto.notice.NoticeRecord
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.fixture.project.contributions
import com.davils.kiro.application.core.Application
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.flow.first

private val PLUGINS: AddonId = AddonId("com.davils.kide.plugins")
private val NOTICES: AddonId = AddonId("com.davils.kide.notices")

internal val Application.pluginSource: PluginSource
    get() {
        val addons = host.addons
        return addons.find(PLUGINS, PluginSource::class).shouldNotBeNull()
    }

internal val Application.plugins: PluginRepository get() = PluginRepository(pluginSource)

internal val Application.notices: RunningNotices
    get() {
        val addons = host.addons
        return addons.find(NOTICES, RunningNotices::class).shouldNotBeNull()
    }

internal val Application.told: List<NoticeRecord>
    get() {
        val service = notices.service
        return service.records.current()
    }

internal val Application.pluginPages: PluginPages
    get() = PluginPages(
        findContributions = { contributions },
        findPlugins = { pluginSource },
        findHandles = { notices.plugins },
        onNotice = { notice, plugin -> notices.service.show(notice = notice, plugin = plugin?.id) },
    )

internal val PluginRepository.installed: List<InstalledPlugin>
    get() = overview.current().plugins

internal suspend fun PluginRepository.await(condition: (List<InstalledPlugin>) -> Boolean): List<InstalledPlugin> {
    val found = overview.changes.first { overview -> condition(overview.plugins) }
    return found.plugins
}

internal fun policyOf(authority: String, lines: List<String> = emptyList()): String {
    val certificate = authority.lines().joinToString("\n") { line -> "      $line" }
    val named = listOf("policy:", "  publishers:", "    - |", certificate) + lines.map { line -> "  $line" }
    return named.joinToString(separator = "\n", postfix = "\n")
}
