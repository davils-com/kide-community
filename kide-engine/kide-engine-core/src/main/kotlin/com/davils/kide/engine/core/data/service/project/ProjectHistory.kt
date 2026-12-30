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
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path

private const val JOURNAL: String = "journal"

internal class ProjectHistory(private val files: FileSystem, private val place: Path) {
    suspend fun forget() {
        val isRepairable = files.exists(place.child(JOURNAL)).getOrNull() ?: true
        if (isRepairable) return
        listOf("manifest", "blobs").forEach { name ->
            val _ = files.delete(place.child(name), isRecursive = true)
        }
    }
}
