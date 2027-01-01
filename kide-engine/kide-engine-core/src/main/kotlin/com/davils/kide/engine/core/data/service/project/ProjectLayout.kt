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
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.data.service.state.StateFile
import com.davils.kide.engine.core.data.service.state.StatePlace
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.atomic.AtomicBoolean

private const val MAX_BYTES: Long = 2L * 1_024 * 1_024

internal val workspaceConfiguration: ConfigDefinition<WorkspaceRecord> = configuration(id = "workspace")

internal class ProjectLayout(
    private val files: FileSystem,
    scope: CoroutineScope,
    directory: Path,
    private val onFault: (LayoutFault?) -> Unit,
) : WorkspaceStore {
    private val place: StatePlace = StatePlace(directory)
    private val kept: Path = directory.child("${workspaceConfiguration.id}.yaml")
    private val former: FormerLayout = FormerLayout(files = files, directory = directory)
    private val isFailing: AtomicBoolean = AtomicBoolean()
    private val file: StateFile<WorkspaceRecord> = StateFile(
        definition = workspaceConfiguration,
        files = files,
        scope = scope,
        maxBytes = MAX_BYTES,
        onFault = ::tell,
    )

    override suspend fun load(): WorkspaceRecord? {
        val isKept = files.exists(kept).getOrThrow()
        if (!isKept) return takenOver()
        val opening = file.read(place)
        check(opening.fault != FileFault.Unread) { "The layout of a project cannot be read" }
        return opening.value
    }

    override suspend fun save(record: WorkspaceRecord) {
        val isSaved = file.update(place) { record }
        val isChanged = isFailing.getAndSet(!isSaved) == isSaved
        if (isChanged) onFault(LayoutFault.Unsaved.takeUnless { isSaved })
        check(isSaved) { "The layout of a project cannot be kept" }
        former.drop()
    }

    override suspend fun refused(record: WorkspaceRecord, refusal: SnapshotRefusal) {
        check(file.refuse(place)) { "The layout of a project cannot be put aside" }
    }

    private suspend fun takenOver(): WorkspaceRecord? {
        val read = attempted { former.read() }
        if (read.isFailure) onFault(LayoutFault.Unread)
        return when (val found = read.getOrThrow()) {
            null -> {
                null
            }

            is Outcome.Failure -> {
                former.refuse()
                onFault(LayoutFault.Refused)
                null
            }

            is Outcome.Success -> {
                if (file.update(place) { found.value }) former.drop()
                found.value
            }
        }
    }

    private fun tell(record: FileFaultRecord) {
        val fault = when (record.fault) {
            FileFault.Newer -> LayoutFault.Newer
            FileFault.Invalid, FileFault.Refused -> LayoutFault.Refused
            FileFault.Unread -> LayoutFault.Unread
        }
        onFault(fault)
    }
}
