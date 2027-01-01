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

package com.davils.kide.engine.core.data.source.project

import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowStore
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.core.data.DataSource

internal interface ProjectWindowSource : DataSource {
    val startSize: WindowStore?

    fun sizeOf(key: String): WindowStore?

    fun layoutOf(key: String): WorkspaceStore?

    fun show(window: WindowId, key: String)

    fun focus(key: String?)

    suspend fun check()
}
