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

package com.davils.kide.engine.core.splash

import com.davils.kide.engine.core.ENGINE_NAME
import com.davils.kide.engine.core.phoenix
import com.davils.kiro.application.addon.desktop.splash.SplashBuilder
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.process.Process
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal const val VENDOR: String = "Davils"

internal const val EDITION: String = "Community"

internal const val COPYRIGHT: String = "Copyright © 2026 Davils"

private val MINIMUM_DURATION: Duration = 4.seconds

internal fun SplashBuilder.engineSplash() {
    name = ENGINE_NAME
    edition = EDITION
    vendor = VENDOR
    copyright = COPYRIGHT
    minimumDuration = MINIMUM_DURATION
    step(Logging, "Opening the log")
    step(Process, "Preparing the shutdown")
    step(Navigation, "Opening the window")
    icon { phoenix() }
    style { engineSplashWindowStyle() }
    content { start -> SplashContent(start) }
}
