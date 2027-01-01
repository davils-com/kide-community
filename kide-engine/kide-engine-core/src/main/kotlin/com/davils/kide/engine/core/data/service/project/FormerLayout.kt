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
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.decodeToString

private const val MAX_READ: Long = Limits.MAX_WORKSPACE_LENGTH + 1L

internal class FormerLayout(private val files: FileSystem, directory: Path) {
    private val kept: Path = directory.child("workspace.layout")
    private val aside: Path = directory.child("workspace.refused")

    suspend fun read(): Outcome<WorkspaceRecord, SnapshotRefusal>? {
        val read = files.readBytes(kept, length = MAX_READ)
        if (read.failureOrNull()?.failure == FileFailure.NotFound) return null
        val content = read.getOrThrow()
        return WorkspaceRecord.parse(content.decodeToString())
    }

    suspend fun refuse() {
        val _ = files.move(source = kept, target = aside, isOverwriting = true)
    }

    suspend fun drop() {
        val _ = files.delete(kept)
    }
}
