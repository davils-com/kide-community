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

package com.davils.kide.engine.core.data.service.state

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.ConfigStore
import com.davils.konfig.store.OnNewer
import com.davils.konfig.store.Opening

internal class StateOpener<T>(
    private val definition: ConfigDefinition<T>,
    private val files: FileSystem,
    private val formerIds: List<String> = emptyList(),
) {
    fun placeIn(root: Path): Path = fileOf(root, definition.id)

    suspend fun open(store: ConfigStore, root: Path): StateOpening<T> = when (val opening = store.open(definition)) {
        is Opening.Opened -> StateOpening(opening.config)
        is Opening.TooNew -> readable(store)
        is Opening.Invalid, is Opening.Corrupt -> anew(store, root)
        is Opening.Unavailable -> StateOpening(config = null, fault = FileFault.Unread)
    }

    suspend fun isTakenOver(place: StatePlace): Boolean {
        val target = placeIn(place.root)
        val roots = listOf(place.root) + place.former
        val ids = listOf(definition.id) + formerIds.asReversed()
        val candidates = ids.flatMap { id -> roots.map { root -> fileOf(root, id) } } - target
        val source = candidates.takeUnless { isThere(target) }?.firstOrNull { file -> isThere(file) } ?: return true
        val _ = files.createDirectory(place.root)
        return files.move(source = source, target = target) is FileResult.Success
    }

    suspend fun isRefused(root: Path): Boolean {
        val aside = root.child("${definition.id}.refused.yaml")
        return files.move(source = placeIn(root), target = aside, isOverwriting = true) is FileResult.Success
    }

    private fun fileOf(root: Path, id: String): Path = root.child("$id.yaml")

    private suspend fun isThere(file: Path): Boolean = files.exists(file).getOrNull() == true

    private suspend fun readable(store: ConfigStore): StateOpening<T> {
        val opening = store.open(definition) { onNewer = OnNewer.ReadOnly }
        return StateOpening(config = (opening as? Opening.Opened)?.config, fault = FileFault.Newer)
    }

    private suspend fun anew(store: ConfigStore, root: Path): StateOpening<T> {
        if (!isRefused(root)) return StateOpening(config = null, fault = FileFault.Unread)
        val opening = store.open(definition)
        return StateOpening(config = (opening as? Opening.Opened)?.config, fault = FileFault.Refused)
    }
}
