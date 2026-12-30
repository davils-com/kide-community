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
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.write
import com.davils.katalog.directories.HostPath
import com.davils.katalog.local.local
import com.davils.kide.engine.core.data.dto.project.ProjectFileRecord
import com.davils.kide.engine.core.infrastructure.missingDirectories
import com.davils.kide.engine.core.infrastructure.stableKey
import com.davils.kide.sdk.core.project.template.ProjectFile
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.io.path.deleteIfExists
import kotlin.io.path.name
import java.nio.file.Path as Directory

private const val STAGE: String = ".kide-new-"

internal class ProjectWriter(
    private val files: FileSystem,
    private val project: ProjectFiles,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val states: ProjectStates = ProjectStates(files)

    suspend fun write(target: Directory, name: String, content: List<ProjectFile>): Boolean {
        val location = target.parent ?: return false
        val missing = withContext(dispatcher) { location.missingDirectories() }
        val isWritten = mounted(location) { root ->
            staged(root = root, target = target, name = name, content = content)
        }
        if (!isWritten) withContext(NonCancellable + dispatcher) { missing.forEach(::removeEmpty) }
        return isWritten
    }

    private suspend fun mounted(location: Directory, block: suspend (root: Path) -> Boolean): Boolean {
        val scheme = Scheme.of("new-${location.stableKey()}")
        val mounted = files.mount(scheme) {
            isWatched = false
            local {
                root = HostPath.parse("$location")
                isRootCreated = true
            }
        }
        if (mounted !is FileResult.Success) return false
        try {
            return block(Path.root(scheme))
        } finally {
            withContext(NonCancellable) { files.unmount(scheme) }
        }
    }

    private suspend fun staged(root: Path, target: Directory, name: String, content: List<ProjectFile>): Boolean {
        val key = UUID.randomUUID().toString()
        val stage = root.child("$STAGE$key")
        try {
            val isComplete = fill(stage = stage, content = content) &&
                project.write(root = stage, key = key, record = ProjectFileRecord(name))
            return isComplete && moved(stage = stage, target = root.child(target.name))
        } finally {
            withContext(NonCancellable) {
                val _ = files.delete(stage, isRecursive = true)
                states.drop(key)
            }
        }
    }

    private suspend fun fill(stage: Path, content: List<ProjectFile>): Boolean = content.all { file ->
        files.write(stage.resolve(file.path), file.content) is FileResult.Success
    }

    private suspend fun moved(stage: Path, target: Path): Boolean {
        val isThere = files.exists(target).getOrNull() == true
        if (isThere && files.delete(target) !is FileResult.Success) return false
        return files.move(source = stage, target = target) is FileResult.Success
    }

    private fun removeEmpty(directory: Directory) {
        val _ = isolated { directory.deleteIfExists() }
    }
}
