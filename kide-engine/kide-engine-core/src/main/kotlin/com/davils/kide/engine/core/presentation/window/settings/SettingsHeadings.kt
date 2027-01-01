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

package com.davils.kide.engine.core.presentation.window.settings

import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.translation.core.message.Message

internal val SettingsHeadings: Map<Route, List<Message>> = EngineTexts.settings.run {
    mapOf(
        AppearanceRoute to listOf(
            topic.appearance,
            appearance.scheme.label,
            appearance.fontSize.label,
            appearance.interfaceScale.label,
            appearance.reset,
        ),
        ThemesRoute to listOf(themes.title, themes.light.label, themes.dark.label, themes.available),
        LanguageRoute to listOf(language.title, language.label),
        LogRoute to listOf(log.title, log.level.label, log.days.label, log.size.label, log.location),
        PluginsRoute to listOf(plugins.title, plugins.unsignedPlugins.label),
    )
}
