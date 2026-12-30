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

package com.davils.kide.engine.core.presentation.window.start

import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.page.OnboardingPage
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.EntryContext

internal object OnboardingRoute : Route {
    override fun toString(): String = "OnboardingRoute"
}

internal fun onboardingDestination(
    create: (EntryContext<OnboardingRoute>) -> OnboardingController,
): Destination<OnboardingRoute, OnboardingController> =
    destination(id = "start.onboarding", path = "start/onboarding") {
        decode { OnboardingRoute }
        title { _ -> EngineTexts.start.onboarding.title }
        controller { context -> create(context) }
        content { controller -> OnboardingPage(controller) }
    }
