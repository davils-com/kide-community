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

package com.davils.kide.engine.core.app.addon

import com.davils.kaddon.core.HostBuilder
import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.EngineOptions
import com.davils.kide.engine.core.app.OnboardingGate
import com.davils.kide.engine.core.app.addon.settings.SettingsEntrance
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.presentation.composable.logo.kideLogo
import com.davils.kide.engine.core.presentation.tray.engineMenu
import com.davils.kide.engine.core.presentation.window.splash.composable.phoenix.PHOENIX_ASSEMBLY
import com.davils.kide.engine.core.presentation.window.splash.controller.SplashController
import com.davils.kide.engine.core.presentation.window.splash.page.SplashPage
import com.davils.kide.engine.core.presentation.window.splash.splashWindowIcon
import com.davils.kide.engine.core.presentation.window.splash.splashWindowStyle
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.desktop.splash.SplashBuilder
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.ui.window.splash.SplashScaling
import com.davils.kiro.ui.window.tray.TrayIcon
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val APPLICATION: String = "com.davils.kide"

private val MINIMUM_DURATION: Duration = 4.seconds
private val REST: Duration = 100.milliseconds

internal fun HostBuilder.desktop(engine: EngineContainer, gate: OnboardingGate, options: EngineOptions) {
    install(Desktop) {
        notifications {
            applicationId = APPLICATION
            name = Product.NAME
        }
        splash { engineSplash(options.edition) }
        tray {
            tooltip = Product.NAME
            icon { TrayIcon(light = kideLogo()) }
            menu {
                val onSettings = { session.launch { engine.get<SettingsEntrance>().open() } }
                engineMenu(onSettings.takeIf { gate.isPassed })
            }
        }
    }
}

private fun SplashBuilder.engineSplash(shown: String) {
    name = Product.NAME
    edition = shown
    vendor = Product.VENDOR
    minimumDuration = MINIMUM_DURATION
    settleDuration = PHOENIX_ASSEMBLY + REST
    scaling = SplashScaling.Fixed
    look = StartLook.Settled()
    step(Logging, EngineTexts.step.log)
    step(Process, EngineTexts.step.shutdown)
    step(Config, EngineTexts.step.settings)
    step(Translation, EngineTexts.step.language)
    step(Navigation, EngineTexts.step.window)
    icon { splashWindowIcon() }
    style { splashWindowStyle() }
    content(controller = ::SplashController) { controller -> SplashPage(controller) }
}
