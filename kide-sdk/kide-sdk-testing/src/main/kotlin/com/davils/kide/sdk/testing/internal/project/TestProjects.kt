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

package com.davils.kide.sdk.testing.internal.project

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.write
import com.davils.katalog.directories.HostPath
import com.davils.katalog.local.local
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.io.bytestring.ByteString
import java.util.concurrent.atomic.AtomicInteger
import java.nio.file.Path as Directory

internal class TestProjects(private val directory: Directory) : Projects {
    private val count: AtomicInteger = AtomicInteger()
    private val opened: MutableStateFlow<List<Project>> = MutableStateFlow(emptyList())
    private val worked: MutableStateFlow<Project?> = MutableStateFlow(null)

    override val open: StateFlow<List<Project>> = opened.asStateFlow()

    override val focused: StateFlow<Project?> = worked.asStateFlow()

    override fun of(window: WindowHandle): LiveValue<Project?> = focused.asLiveValue()

    override fun folderOf(project: Project): String? {
        val folder = directory.resolve(project.root.scheme.value)
        return "$folder".takeIf { project in opened.value }
    }

    suspend fun open(disk: FileSystem, name: String, files: Map<String, ByteString>): Project {
        val scheme = Scheme.of("project-${count.incrementAndGet()}")
        val place = HostPath.parse("${directory.resolve(scheme.value)}")
        val mounted = disk.mount(scheme) {
            local {
                root = place
                isRootCreated = true
            }
        }
        check(mounted is FileResult.Success) { "The directory of the project cannot be opened" }
        val project = Project(name = name, root = Path.root(scheme))
        files.forEach { [path, content] ->
            val written = disk.write(project.root.resolve(path), content)
            check(written is FileResult.Success) { "A file of the project cannot be written" }
        }
        opened.update { known -> known + project }
        worked.value = project
        return project
    }

    suspend fun close(disk: FileSystem, project: Project): Boolean {
        if (project !in opened.value) return false
        opened.update { known -> known - project }
        worked.value = opened.value.lastOrNull()
        return disk.unmount(project.root.scheme)
    }
}
