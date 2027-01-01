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

package com.davils.kide.engine.core.app.module

import com.davils.kide.engine.core.app.addon.EnginePoints
import com.davils.kide.engine.core.app.addon.menubar.EngineMenu
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.settings.SettingsEntrance
import com.davils.kide.engine.core.app.addon.settings.headingsOf
import com.davils.kide.engine.core.domain.usecase.WatchHeadings
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectEntrance
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.definition.factoryOf
import com.davils.kontext.core.definition.singleOf
import com.davils.kontext.core.module

internal val windowModule: Module = module("kide.windows") {
    singleOf(::EngineWindows)
    singleOf(::SettingsEntrance)
    singleOf(::EngineMenu)
    single<ProjectEntrance> { ProjectEntrance(get<EngineWindows>()::enter) }
    single { headingsOf(pages = get<EnginePoints>().pages, plugins = get(), translator = get()) }
    factoryOf(::WatchHeadings)
    single(Qualifier("kide.windows")) { Follower(get<EngineWindows>()::follow) }
    single(Qualifier("kide.menu")) { Follower(get<EngineMenu>()::follow) }
}
