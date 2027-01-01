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

import com.davils.kide.engine.core.app.addon.plugin.PluginPages
import com.davils.kide.engine.core.data.dto.notice.NoticeRecord
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kiro.application.core.Application
import kotlinx.coroutines.flow.first

internal val Application.plugins: PluginRepository get() = container.get()

internal val Application.notices: NoticeService get() = container.get()

internal val Application.told: List<NoticeRecord> get() = notices.records.current()

internal val Application.pluginPages: PluginPages get() = container.get()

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
