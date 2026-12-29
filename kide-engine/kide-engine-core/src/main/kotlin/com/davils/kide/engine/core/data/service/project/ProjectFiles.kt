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
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.ProjectFileRecord
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.store.Opening
import com.davils.konfig.store.configStore
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

private const val DIRECTORY: String = ".kide"
private const val MAX_BYTES: Long = 65_536
private const val MAX_NAME: Int = 255

private val DIRECTIONS: List<CharRange> = listOf('\u202A'..'\u202E', '\u2066'..'\u2069')

internal val projectConfiguration: ConfigDefinition<ProjectFileRecord> = configuration(id = "project")

internal fun stateOf(key: String): Path = Path.parse("state://projects/$key")

internal class ProjectFiles(private val files: FileSystem, private val scope: CoroutineScope) {
    suspend fun read(root: Path, key: String): Outcome<ProjectFileRecord, ProjectFault> =
        opening(root = root, key = key) { opening ->
            when (opening) {
                is Opening.Opened -> checked(opening.config.value.value)
                is Opening.TooNew -> Outcome.Failure(ProjectFault.TooNew)
                is Opening.Invalid, is Opening.Corrupt -> Outcome.Failure(ProjectFault.Unreadable)
                is Opening.Unavailable -> Outcome.Failure(ProjectFault.Unreadable)
            }
        }

    suspend fun write(root: Path, key: String, record: ProjectFileRecord): Boolean =
        opening(root = root, key = key) { opening ->
            val config = (opening as? Opening.Opened)?.config
            val result = config?.update { record }
            result?.isSaved == true
        }

    private fun checked(record: ProjectFileRecord): Outcome<ProjectFileRecord, ProjectFault> {
        val name = record.name ?: return Outcome.Success(record)
        val isPlain = name.none { char -> char.isISOControl() || DIRECTIONS.any { range -> char in range } }
        val isGood = isPlain && name.isNotBlank() && name.length <= MAX_NAME
        return Outcome.Success(record).takeIf { isGood } ?: Outcome.Failure(ProjectFault.Unreadable)
    }

    private suspend fun <R> opening(root: Path, key: String, block: suspend (Opening<ProjectFileRecord>) -> R): R {
        val store = configStore(scope) {
            inFiles(fileSystem = files, root = root.child(DIRECTORY), state = stateOf(key))
            isWatching = false
            maxResourceSize = MAX_BYTES
        }
        try {
            return block(store.open(projectConfiguration))
        } finally {
            withContext(NonCancellable) { store.close() }
        }
    }
}
