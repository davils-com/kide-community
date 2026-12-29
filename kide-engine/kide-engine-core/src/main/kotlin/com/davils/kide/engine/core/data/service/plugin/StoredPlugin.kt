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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.archive.Archive
import com.davils.kide.engine.core.data.dto.plugin.InstalledRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.infrastructure.archive.Signature

internal data class StoredPlugin(
    val id: String,
    val installed: InstalledRecord,
    val archive: Archive? = null,
    val signature: Signature? = null,
    val fault: PluginFault? = null,
) {
    val needs: Set<String>
        get() {
            val manifest = archive?.manifest
            val dependencies = manifest?.dependencies.orEmpty()
            return dependencies.mapTo(mutableSetOf()) { dependency -> dependency.id.value }
        }
}
