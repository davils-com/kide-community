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
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.failureOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import kotlinx.io.bytestring.decodeToString
import java.util.concurrent.atomic.AtomicBoolean

private const val KEPT: String = "workspace.layout"
private const val ASIDE: String = "workspace.refused"
private const val MAX_READ: Long = Limits.MAX_WORKSPACE_LENGTH + 1L

internal class ProjectLayout(
    private val files: FileSystem,
    directory: Path,
    private val onFault: (LayoutFault?) -> Unit,
) : WorkspaceStore {
    private val kept: Path = directory.child(KEPT)
    private val aside: Path = directory.child(ASIDE)
    private val isFailing: AtomicBoolean = AtomicBoolean()

    override suspend fun load(): String? {
        val read = files.readBytes(kept, length = MAX_READ)
        val failure = read.failureOrNull()?.failure
        if (failure == FileFailure.NotFound) return null
        if (failure != null) onFault(LayoutFault.Unread)
        val content = read.getOrThrow()
        return content.decodeToString()
    }

    override suspend fun save(text: String) {
        val written = files.writeText(kept, text)
        val isFailed = written.failureOrNull() != null
        val isChanged = isFailing.getAndSet(isFailed) != isFailed
        if (isChanged) onFault(LayoutFault.Unsaved.takeIf { isFailed })
        val _ = written.getOrThrow()
    }

    override suspend fun refused(text: String, refusal: SnapshotRefusal) {
        onFault(LayoutFault.Refused)
        val _ = files.move(source = kept, target = aside, isOverwriting = true).getOrThrow()
    }
}
