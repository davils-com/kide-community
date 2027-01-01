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

package com.davils.kide.engine.core.infrastructure

import com.davils.katalog.core.path.Path
import com.davils.katalog.directories.HostPath
import com.davils.katalog.directories.StorageArea
import com.davils.katalog.directories.StorageDirectories

internal fun StorageDirectories.hostLocationOf(path: String): String {
    val parsed = Path.parseOrNull(path) ?: return path
    return "${hostPathOf(parsed) ?: path}"
}

internal fun StorageDirectories.hostPathOf(path: Path): HostPath? {
    val area = StorageArea.entries.find { area -> area.identifier == path.scheme.value }
    val root = area?.let(::pathOrNull) ?: return null
    return path.segments.fold(root) { place, name -> place.resolve(name) }
}
