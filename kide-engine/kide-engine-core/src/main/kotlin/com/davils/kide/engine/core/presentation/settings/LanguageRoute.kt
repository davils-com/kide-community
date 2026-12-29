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

package com.davils.kide.engine.core.presentation.settings

import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.presentation.settings.controller.language.LanguageController
import com.davils.kide.engine.core.presentation.settings.page.LanguagePage
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination

internal object LanguageRoute : Route {
    override fun toString(): String = "LanguageRoute"
}

internal fun languageDestination(repository: () -> LanguageRepository): Destination<LanguageRoute, LanguageController> =
    destination(id = "settings.language", path = "settings/language") {
        decode { LanguageRoute }
        title { _ -> EngineTexts.settings.language.title }
        controller { context -> LanguageController(repository = repository(), scope = context.scope) }
        content { controller -> LanguagePage(controller) }
    }
