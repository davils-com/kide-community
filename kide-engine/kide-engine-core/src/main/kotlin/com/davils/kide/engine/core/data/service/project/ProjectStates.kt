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

import com.davils.katalog.core.FileEntry
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.project.Project
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

private val ROOT: Path = Path.parse("state://projects")
private val UNTOUCHED: Duration = 1.days
internal const val MOUNT: String = "project-"
private const val RECENT: String = "recent"

internal class ProjectStates(private val files: FileSystem, private val clock: Clock = Clock.System) {
    val recent: Path = placeOf(RECENT)

    fun placeOf(key: String): Path = ROOT.child(key)

    fun placeOf(project: Project): Path {
        val scheme = project.root.scheme
        return placeOf(scheme.value.removePrefix(MOUNT))
    }

    suspend fun drop(key: String) {
        val _ = files.delete(placeOf(key), isRecursive = true)
    }

    suspend fun sweep(keys: Set<String>) {
        val kept = keys + RECENT
        val oldest = clock.now() - UNTOUCHED
        val entries = files.list(ROOT).getOrNull() ?: return
        val strays = entries.filter { entry -> entry.name !in kept && entry.attributes.modifiedAt < oldest }
        strays.mapNotNull(FileEntry::name).forEach { name -> drop(name) }
    }
}
