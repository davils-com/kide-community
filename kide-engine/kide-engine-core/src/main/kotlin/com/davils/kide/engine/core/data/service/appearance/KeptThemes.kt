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

package com.davils.kide.engine.core.data.service.appearance

import com.davils.kide.engine.core.data.dto.theme.ThemeFileRecord
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.kiro.application.addon.config.items.ConfigItem
import com.davils.kiro.application.addon.config.items.ConfigItemOrigin
import com.davils.kiro.application.addon.config.items.ConfigItems
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.addon.navigation.theme.ThemeStore
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.store.ConfigResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val INVALID_COLORS: String = "must name known colors, each like #b4befe"

internal val themeConfiguration: ConfigDefinition<ThemeFileRecord> = configuration(id = "theme") {
    validation { record ->
        if (record.name.length > ColorScheme.MAX_NAME_LENGTH) {
            fail(record::name, "must have at most ${ColorScheme.MAX_NAME_LENGTH} characters")
        }
        if (!areValid(record.colors, BaseColor::of)) fail(record::colors, INVALID_COLORS)
        if (!areValid(record.roles, ColorRole::of)) fail(record::roles, INVALID_COLORS)
        if (!areValid(record.terminal, TerminalColor::of)) fail(record::terminal, INVALID_COLORS)
    }
}

private fun areValid(colors: Map<String, String>, find: (String) -> Any?): Boolean =
    colors.all { [key, text] -> find(key) != null && hexColor(text) != null }

private fun entryOf(item: ConfigItem<ThemeFileRecord>): ThemeEntry = ThemeEntry(
    id = item.name,
    scheme = item.value.toScheme(fallback = item.name),
    origin = when (item.origin) {
        ConfigItemOrigin.System -> ThemeOrigin.System
        ConfigItemOrigin.User -> ThemeOrigin.User
        ConfigItemOrigin.Policy -> ThemeOrigin.Policy
    },
)

internal class KeptThemes : ThemeStore {
    private val current: MutableStateFlow<List<ThemeEntry>> = MutableStateFlow(emptyList())
    private val kept: MutableStateFlow<ConfigItems<ThemeFileRecord>?> = MutableStateFlow(null)

    override val all: StateFlow<List<ThemeEntry>> = current.asStateFlow()
    override val refused: Set<String> get() = kept.value?.refused.orEmpty()

    fun keep(items: ConfigItems<ThemeFileRecord>, scope: CoroutineScope) {
        kept.value = items
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { items.all.collect { _ -> renew(items) } }
    }

    override suspend fun put(id: String, scheme: ColorScheme): Boolean =
        changed { items -> items.put(name = id, value = ThemeFileRecord.of(scheme)) }

    override suspend fun remove(id: String): Boolean = changed { items -> items.remove(id) }

    override fun toString(): String = "ThemeStore(themes=${current.value.size})"

    private suspend fun changed(change: suspend (ConfigItems<ThemeFileRecord>) -> ConfigResult): Boolean {
        val items = kept.value ?: return false
        val result = change(items)
        renew(items)
        return result.isSaved
    }

    private fun renew(items: ConfigItems<ThemeFileRecord>) {
        current.update { _ -> items.all.value.map(::entryOf) }
    }
}
