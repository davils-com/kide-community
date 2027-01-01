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

package com.davils.kide.plugin.terminal.link

import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.io.File

internal class DesktopOpener(private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : PathOpener {
    override suspend fun open(path: String) {
        run(Desktop.Action.OPEN) { desktop -> desktop.open(File(path)) }
    }

    override suspend fun reveal(path: String) {
        val isShown = run(Desktop.Action.BROWSE_FILE_DIR) { desktop -> desktop.browseFileDirectory(File(path)) }
        val folder = File(path).parent
        if (!isShown && folder != null) open(folder)
    }

    private suspend fun run(action: Desktop.Action, block: (Desktop) -> Unit): Boolean {
        val desktop = isolated { Desktop.getDesktop() }.getOrNull()
        if (desktop?.isSupported(action) != true) return false
        return withContext(dispatcher) { isolated { block(desktop) }.isSuccess }
    }
}
