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

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.domain.usecase.ResetDisplay
import com.davils.kide.engine.core.presentation.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.settings.page.AppearancePage
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination

internal object AppearanceRoute : Route {
    override fun toString(): String = "AppearanceRoute"
}

internal fun appearanceDestination(
    repository: () -> AppearanceRepository,
): Destination<AppearanceRoute, AppearanceController> =
    destination(id = "settings.appearance", path = "settings/appearance") {
        decode { AppearanceRoute }
        title { _ -> EngineTexts.settings.appearance.title }
        controller { context ->
            val found = repository()
            AppearanceController(repository = found, resetDisplay = ResetDisplay(found), scope = context.scope)
        }
        content { controller -> AppearancePage(controller) }
    }
