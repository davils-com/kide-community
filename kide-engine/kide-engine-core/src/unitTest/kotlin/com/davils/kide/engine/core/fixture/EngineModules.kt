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

import com.davils.kaddon.core.Host
import com.davils.katalog.core.FileSystem
import com.davils.kide.engine.core.app.EngineOptions
import com.davils.kide.engine.core.app.addon.EnginePoints
import com.davils.kide.engine.core.app.module.EnginePlatform
import com.davils.kide.engine.core.app.module.engineModule
import com.davils.kide.engine.core.app.module.platformModule
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.theme.ThemeCatalog
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.core.Application
import com.davils.kontext.core.Module
import com.davils.kontext.core.module
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CompletableDeferred
import java.io.File

internal fun Application.modulesIn(root: File): Array<Module> {
    val running = container
    val platform = EnginePlatform(
        host = CompletableDeferred<Host>(host),
        options = EngineOptions(),
        places = placesIn(root),
        gate = running.get(),
        kinds = running.get(),
    )
    val bound = module("kide.bound") {
        single<EnginePoints> { running.get() }
        single<FileSystem> { running.get() }
        single<Configs> { running.get() }
        single<SecretVault> { running.get() }
        single<Translator> { running.get() }
        single<Logger> { running.get() }
        single<AppearanceState> { running.get() }
        single<WindowRouter> { running.get() }
        single<ThemeCatalog> { running.get() }
    }
    return arrayOf(platformModule(platform), engineModule, bound)
}
