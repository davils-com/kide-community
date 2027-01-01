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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.data.source.ThemeSource
import com.davils.kiro.application.addon.config.text.ConfigTextReading
import com.davils.kiro.application.addon.config.text.textOf
import com.davils.kiro.application.addon.config.text.valueOf
import com.davils.kiro.application.addon.navigation.config.ThemeSettings
import com.davils.kiro.application.addon.navigation.config.themeConfiguration
import com.davils.kiro.application.addon.navigation.theme.ThemeCatalog
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kiro.ui.core.scheme.ColorScheme

internal class ThemeService(private val catalog: ThemeCatalog) : ThemeSource, Service {
    override val records: LiveValue<List<ThemeRecord>> =
        catalog.all.asLiveValue().map { entries -> entries.map(::recordOf) }

    override fun freeId(name: String): String = catalog.freeId(name)

    override suspend fun write(id: String, scheme: ColorScheme): Boolean = catalog.put(id = id, scheme = scheme)

    override suspend fun remove(id: String): Boolean = catalog.remove(id)

    override suspend fun textOf(scheme: ColorScheme): String? = themeConfiguration.textOf(ThemeSettings.of(scheme))

    override suspend fun read(text: String, name: String): ThemeText =
        when (val reading = themeConfiguration.valueOf(text)) {
            is ConfigTextReading.Read -> ThemeText.Read(reading.value.scheme(fallback = name))
            ConfigTextReading.Newer -> ThemeText.Newer
            ConfigTextReading.Invalid -> ThemeText.Invalid
        }

    private fun recordOf(entry: ThemeEntry): ThemeRecord =
        ThemeRecord(id = entry.id, scheme = entry.scheme, origin = entry.origin)
}
