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

package com.davils.kide.sdk.testing.internal

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.sdk.core.plugin.DataFolders
import java.nio.file.Path

internal fun testFolders(root: Path): Addon<UnconfiguredBuilder, Unconfigured, DataFolders> =
    createAddon(id = DataFolders.ADDON) {
        start {
            DataFolders { path ->
                val place = path.segments.fold(root.resolve(path.scheme.value)) { folder, name -> folder.resolve(name) }
                "$place"
            }
        }
    }
