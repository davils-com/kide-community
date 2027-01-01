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
import com.davils.kide.engine.core.app.module.sample.ProjectSamples
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.mock.project.ProjectWindowMock
import com.davils.kide.engine.core.data.mock.project.RecentProjectMock
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.data.service.project.ProjectFiles
import com.davils.kide.engine.core.data.service.project.ProjectLayouts
import com.davils.kide.engine.core.data.service.project.ProjectLog
import com.davils.kide.engine.core.data.service.project.ProjectMenus
import com.davils.kide.engine.core.data.service.project.ProjectService
import com.davils.kide.engine.core.data.service.project.ProjectStates
import com.davils.kide.engine.core.data.service.project.RecentProjectService
import com.davils.kide.engine.core.data.service.project.RecentProjectStore
import com.davils.kide.engine.core.data.service.window.WindowSizes
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kide.engine.core.data.source.project.ProjectWindowSource
import com.davils.kide.engine.core.data.source.project.RecentProjectSource
import com.davils.kide.engine.core.domain.usecase.project.CreateProject
import com.davils.kide.engine.core.domain.usecase.project.ForgetProject
import com.davils.kide.engine.core.domain.usecase.project.KeepMenu
import com.davils.kide.engine.core.domain.usecase.project.OpenProject
import com.davils.kide.engine.core.domain.usecase.project.PlanProject
import com.davils.kide.engine.core.domain.usecase.project.RefreshRecentProjects
import com.davils.kide.engine.core.domain.usecase.project.WatchProject
import com.davils.kide.engine.core.domain.usecase.project.WatchProjectKinds
import com.davils.kide.engine.core.domain.usecase.project.WatchRecentProjects
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.definition.ModuleBuilder
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.definition.factoryOf
import com.davils.kontext.core.definition.singleOf
import com.davils.kontext.core.module
import com.davils.kore.kheck.Logger

internal val projectModule: Module = module("kide.projects") {
    variant(Profiles.LIVE) {
        openProjects()
        recentProjects()
    }
    variant(Profiles.MOCK) {
        single<ProjectSource> { ProjectMock(ProjectSamples.templates) }
        single<RecentProjectSource> {
            RecentProjectMock(projects = ProjectSamples.recent, missing = ProjectSamples.missing)
        }
        val windows = singleOf(::ProjectWindowMock)
        windows.bind<ProjectWindowSource>()
        windows.bind<Projects>()
    }
    single { ProjectRepository(get()) }
    single { RecentProjectRepository(get()) }
    single { WatchRecentProjects(get()) }
    factoryOf(::WatchProject)
    factoryOf(::WatchProjectKinds)
    factoryOf(::RefreshRecentProjects)
    factoryOf(::KeepMenu)
    factoryOf(::PlanProject)
    factoryOf(::OpenProject)
    factoryOf(::CreateProject)
    factoryOf(::ForgetProject)
}

private fun ModuleBuilder.openProjects() {
    single { ProjectLog(get<Logger>().child("projects")) }
    singleOf(::ProjectStates)
    single { ProjectFiles(files = get(), scope = coroutineScope) }
    single { ProjectMenus(files = get(), scope = coroutineScope, faults = get()) }
    single { WindowSizes(files = get(), scope = coroutineScope, faults = get()) }
    single { ProjectLayouts(files = get(), scope = coroutineScope) }
    val service = single {
        val templates = get<EnginePoints>().templates
        ProjectService(
            files = get(),
            project = get(),
            menus = get(),
            sizes = get(),
            layouts = get(),
            offered = templates.values.asLiveValue().map { found -> found.map { template -> template.value } },
            log = get(),
            dispatcher = get(),
        )
    }
    service.bind<ProjectSource>()
    service.bind<ProjectWindowSource>()
    service.bind<Projects>()
    single(Qualifier("kide.projects.open")) { Follower(get<ProjectService>()::follow) }
}

private fun ModuleBuilder.recentProjects() {
    singleAsync(eager = true) { RecentProjectStore.opened(files = get(), scope = coroutineScope, faults = get()) }
    singleOf(::RecentProjectService).bind<RecentProjectSource>()
    single(Qualifier("kide.projects.recent")) { Follower(get<RecentProjectService>()::sweep) }
}
