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

package com.davils.kide.plugin.terminal.integration

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.writeText
import com.davils.kide.sdk.core.plugin.PluginData
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.warn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val FOLDER: String = "shell"

internal class ShellScripts(
    private val files: FileSystem,
    private val data: PluginData,
    private val log: Logger,
) {
    private val turn = Mutex()
    private var ready: String? = null

    suspend fun folder(): String? = turn.withLock {
        val found = ready ?: written()
        ready = found
        found
    }

    private suspend fun written(): String? {
        val folder = data.folder ?: return null
        val isWritten = SCRIPTS.all { [name, place] -> write(text = textOf(name), place = place) }
        if (!isWritten) log.warn { "The shells start without their integration, its files cannot be written" }
        return "$folder/$FOLDER".takeIf { isWritten }
    }

    private suspend fun write(text: String, place: String): Boolean {
        val path = Path.parse("${data.path}/$FOLDER/$place")
        return files.writeText(path, text) is FileResult.Success
    }

    private fun textOf(name: String): String {
        val stream = checkNotNull(ShellScripts::class.java.getResourceAsStream("$PLACE/$name")) { "No script $name" }
        return stream.use { found -> found.readBytes().decodeToString() }
    }

    private companion object {
        const val PLACE: String = "/com/davils/kide/plugin/terminal/shell"
        val SCRIPTS: Map<String, String> = mapOf(
            "zsh/zshenv" to "zsh/.zshenv",
            "zsh/kide.zsh" to "zsh/kide.zsh",
            "bash/kide.bash" to "bash/kide.bash",
            "fish/vendor_conf.d/kide.fish" to "fish/vendor_conf.d/kide.fish",
            "powershell/kide.ps1" to "powershell/kide.ps1",
            "elvish/kide.elv" to "elvish/kide.elv",
        )
    }
}
