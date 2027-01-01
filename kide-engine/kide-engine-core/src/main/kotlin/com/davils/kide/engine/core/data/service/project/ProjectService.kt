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

package com.davils.kide.engine.core.data.service.project

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.directories.HostPath
import com.davils.katalog.local.local
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.dto.project.NewProjectRecord
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.ProjectPlanRecord
import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kide.engine.core.data.service.window.WindowSizes
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kide.engine.core.data.source.project.ProjectWindowSource
import com.davils.kide.engine.core.infrastructure.existingDirectoryOf
import com.davils.kide.engine.core.infrastructure.stableKey
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.project.template.ProjectFile
import com.davils.kide.sdk.core.project.template.ProjectTemplate
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowStore
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kiro.application.core.domain.map
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.file.Path
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.katalog.core.path.Path as StoragePath

private fun recordOf(template: ProjectTemplate): TemplateRecord = TemplateRecord(
    id = template.id,
    title = template.title,
    description = template.description,
    icon = template.icon,
)

private suspend fun contentOf(offered: List<ProjectTemplate>, template: String?, name: String): List<ProjectFile>? {
    if (template == null) return emptyList()
    val found = offered.find { known -> known.id == template }
    val described = attempted { found?.filesOf(name) }
    return described.getOrNull()
}

private suspend fun FileSystem.isMounted(scheme: Scheme, place: Path): Boolean {
    val mounted = mount(scheme) {
        isWatched = false
        local { root = HostPath.parse("$place") }
    }
    return mounted is FileResult.Success
}

private val PULSE: Duration = 2.seconds

internal class ProjectService(
    private val files: FileSystem,
    private val project: ProjectFiles,
    private val menus: ProjectMenus,
    private val sizes: WindowSizes,
    private val layouts: ProjectLayouts,
    private val offered: LiveValue<List<ProjectTemplate>>,
    private val log: ProjectLog,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ProjectSource,
    ProjectWindowSource,
    Projects,
    Service {
    private val writer: ProjectWriter = ProjectWriter(files = files, project = project, dispatcher = dispatcher)
    private val turn: Mutex = Mutex()
    private val looking: Mutex = Mutex()
    private val kept: MutableStateFlow<List<ProjectRecord>> = MutableStateFlow(emptyList())
    private val shared: MutableStateFlow<List<Project>> = MutableStateFlow(emptyList())
    private val worked: MutableStateFlow<Project?> = MutableStateFlow(null)

    private val places: MutableStateFlow<Map<WindowId, String>> = MutableStateFlow(emptyMap())

    override val records: LiveValue<List<ProjectRecord>> = kept.asLiveValue()

    override val templates: LiveValue<List<TemplateRecord>> = offered.map { templates -> templates.map(::recordOf) }

    override val open: StateFlow<List<Project>> = shared.asStateFlow()

    override val focused: StateFlow<Project?> = worked.asStateFlow()

    override val startSize: WindowStore get() = sizes.start

    override fun of(window: WindowHandle): LiveValue<Project?> {
        val shown = window.workspace?.owner ?: window
        val changes = combine(flow = places, flow2 = shared) { _, _ -> projectIn(shown.id) }
        return liveValueOf(changes) { projectIn(shown.id) }
    }

    override fun folderOf(project: Project): String? {
        val record = kept.value.find { record -> record.root == project.root }
        return record?.path
    }

    override suspend fun plan(project: NewProjectRecord): ProjectPlanRecord = withContext(dispatcher) {
        ProjectPlanRecord(path = placeOf(project)?.toString(), fault = faultOf(project))
    }

    override suspend fun create(project: NewProjectRecord): Outcome<ProjectRecord, ProjectFault> {
        val created = turn.withLock { written(project) }
        log.created(created.failureOrNull())
        return when (created) {
            is Outcome.Failure -> created
            is Outcome.Success -> open(created.value)
        }
    }

    override suspend fun open(path: String): Outcome<ProjectRecord, ProjectFault> {
        val place = withContext(dispatcher) { existingDirectoryOf(path) }
        val opened = turn.withLock { place?.let { found -> mounted(found) } ?: Outcome.Failure(ProjectFault.Missing) }
        log.opened(key = place?.stableKey(), fault = opened.failureOrNull())
        return opened
    }

    override suspend fun close(key: String) {
        turn.withLock {
            val closing = kept.value.find { record -> record.key == key } ?: return
            kept.update { known -> known - closing }
            places.update { known -> known.filterValues { place -> place != key } }
            shared.update { known -> known.filterNot { project -> project.root == closing.root } }
            worked.update { project -> project?.takeUnless { found -> found.root == closing.root } }
            val _ = files.unmount(closing.root.scheme)
            log.closed(key)
        }
    }

    override suspend fun keepMenu(key: String, menu: MenuShapeRecord) {
        val known = kept.value.find { record -> record.key == key }
        if (known == null || known.menu == menu) return
        change(key) { record -> record.copy(menu = menu) }
        if (!menus.write(key = key, menu = menu)) log.unkept(key)
    }

    suspend fun follow() {
        val watched = kept.map { records -> records.isNotEmpty() }
        watched.distinctUntilChanged().collectLatest { isAny ->
            while (isAny) {
                delay(PULSE)
                check()
            }
        }
    }

    override suspend fun check() {
        looking.withLock { kept.value.forEach { record -> check(record) } }
    }

    override fun sizeOf(key: String): WindowStore = sizes.of(key)

    override fun layoutOf(key: String): WorkspaceStore = layouts.of(key) { fault ->
        change(key) { record -> record.copy(layoutFault = fault) }
        log.arranged(key = key, fault = fault)
    }

    override fun focus(key: String?) {
        worked.value = projectOf(key) ?: return
    }

    override fun show(window: WindowId, key: String) {
        places.update { known -> known + (window to key) }
    }

    private fun projectIn(window: WindowId): Project? = projectOf(places.value[window])

    private fun projectOf(key: String?): Project? {
        val record = kept.value.find { found -> found.key == key } ?: return null
        return shared.value.find { project -> project.root == record.root }
    }

    private suspend fun check(record: ProjectRecord) {
        val isReached = files.stat(record.root) is FileResult.Success
        val lost = record.takeUnless { isReached }
        val place = lost?.let { found -> directoryOfOpen(found) }
        turn.withLock {
            val known = kept.value.find { found -> found.key == record.key } ?: return
            val isMissing = !isReached && !isMountedAgain(known, place)
            if (isMissing == known.isMissing) return
            change(record.key) { found -> found.copy(isMissing = isMissing) }
            log.found(key = record.key, isMissing = isMissing)
        }
    }

    private suspend fun directoryOfOpen(record: ProjectRecord): Path? {
        val place = withContext(dispatcher) { existingDirectoryOf(record.path) }
        return place?.takeIf { found -> "$found" == record.path }
    }

    private suspend fun isMountedAgain(record: ProjectRecord, place: Path?): Boolean {
        if (place == null) return false
        return withContext(NonCancellable) {
            val scheme = record.root.scheme
            val _ = files.unmount(scheme)
            files.isMounted(scheme, place) && files.stat(record.root) is FileResult.Success
        }
    }

    private fun change(key: String, change: (ProjectRecord) -> ProjectRecord) {
        kept.update { records ->
            records.map { record -> record.takeUnless { found -> found.key == key } ?: change(record) }
        }
    }

    private suspend fun written(project: NewProjectRecord): Outcome<String, ProjectFault> {
        val plan = plan(project)
        val path = plan.path ?: return Outcome.Failure(plan.fault ?: ProjectFault.Failed)
        val fault = plan.fault ?: write(project = project, target = Path.of(path))
        return fault?.let { found -> Outcome.Failure(found) } ?: Outcome.Success(path)
    }

    private suspend fun write(project: NewProjectRecord, target: Path): ProjectFault? {
        val name = project.name.trim()
        val content = contentOf(offered = offered.current(), template = project.template, name = name)
            ?: return ProjectFault.TemplateFailed
        val isWritten = writer.write(target = target, name = name, content = content)
        return ProjectFault.Failed.takeUnless { isWritten }
    }

    private suspend fun mounted(place: Path): Outcome<ProjectRecord, ProjectFault> {
        val key = place.stableKey()
        val known = kept.value.find { record -> record.key == key }
        return known?.let { record -> Outcome.Success(record) } ?: mount(place = place, key = key)
    }

    private suspend fun mount(place: Path, key: String): Outcome<ProjectRecord, ProjectFault> {
        val scheme = Scheme.of("$MOUNT$key")
        if (!files.isMounted(scheme, place)) return Outcome.Failure(ProjectFault.Failed)
        val root = StoragePath.root(scheme)
        val opened = named(place = place, key = key, root = root)
        opened.getOrNull()?.let(::show) ?: files.unmount(scheme)
        return opened
    }

    private suspend fun named(place: Path, key: String, root: StoragePath): Outcome<ProjectRecord, ProjectFault> =
        when (val read = project.read(root = root, key = key)) {
            is Outcome.Failure -> {
                read
            }

            is Outcome.Success -> {
                val folder = place.fileName ?: place
                val name = read.value.name ?: "$folder"
                val menu = menus.read(key)
                Outcome.Success(ProjectRecord(key = key, name = name, path = "$place", root = root, menu = menu))
            }
        }

    private fun show(record: ProjectRecord) {
        shared.update { known -> known + Project(name = record.name, root = record.root) }
        kept.update { known -> known + record }
    }
}
