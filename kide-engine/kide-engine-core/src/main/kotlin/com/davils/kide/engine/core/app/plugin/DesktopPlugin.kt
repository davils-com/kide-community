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

package com.davils.kide.engine.core.app.plugin

import com.davils.kaddon.core.HostBuilder
import com.davils.kide.engine.core.domain.model.Product
import com.davils.kide.engine.core.presentation.splash.controller.SplashController
import com.davils.kide.engine.core.presentation.splash.page.SplashPage
import com.davils.kide.engine.core.presentation.splash.splashWindowIcon
import com.davils.kide.engine.core.presentation.splash.splashWindowStyle
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.desktop.splash.SplashBuilder
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.process.Process
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val MINIMUM_DURATION: Duration = 4.seconds

internal fun HostBuilder.desktop() {
    install(Desktop) { splash { engineSplash() } }
}

private fun SplashBuilder.engineSplash() {
    name = Product.NAME
    edition = Product.edition.label
    vendor = Product.VENDOR
    copyright = Product.COPYRIGHT
    minimumDuration = MINIMUM_DURATION
    step(Logging, "Opening the log")
    step(Process, "Preparing the shutdown")
    step(Navigation, "Opening the window")
    icon { splashWindowIcon() }
    style { splashWindowStyle() }
    content(controller = ::SplashController) { controller -> SplashPage(controller) }
}
