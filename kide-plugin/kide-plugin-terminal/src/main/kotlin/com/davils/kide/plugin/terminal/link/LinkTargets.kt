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

import com.davils.kide.sdk.core.terminal.TerminalAddition
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.HostFiles
import com.davils.kore.core.failure.attempted

internal class LinkTargets(
    private val facts: HostFacts,
    private val files: HostFiles,
    private val opener: PathOpener,
    private val additions: TerminalAdditions,
) {
    suspend fun openAdded(target: String) {
        val links = additions.all.value.filterIsInstance<TerminalAddition.Link>()
        val link = links.firstOrNull { link -> link.pattern.matches(target) } ?: return
        val _ = attempted { link.open(target) }
    }

    suspend fun open(target: String, folder: String?) {
        val path = pathOf(target.replace(PLACE, ""), folder) ?: return
        val isText = path.substringAfterLast('.').lowercase() in TEXTS
        when {
            files.isFolder(path) && !path.endsWith(APP) -> opener.open(path)
            files.isFile(path) && isText && !files.isProgram(path) -> opener.open(path)
            files.isFile(path) || files.isFolder(path) -> opener.reveal(path)
        }
    }

    private fun pathOf(target: String, folder: String?): String? {
        val isWhole = target.startsWith('/') || DRIVE.containsMatchIn(target)
        val own = "${facts.home}${target.drop(1)}".takeIf { target.startsWith("~/") }
        return target.takeIf { isWhole } ?: own ?: folder?.let { base -> "$base/${target.removePrefix("./")}" }
    }

    private companion object {
        val PLACE: Regex = Regex("""(?::\d+){1,2}$""")
        val DRIVE: Regex = Regex("""^[A-Za-z]:[\\/]""")
        const val APP: String = ".app"
        val TEXTS: Set<String> = setOf(
            "adoc", "c", "cc", "conf", "cpp", "cs", "css", "csv", "go", "gradle", "h", "hpp", "ini", "java", "json",
            "kt", "kts", "less", "lock", "log", "md", "properties", "rs", "scss", "sql", "swift", "toml", "ts",
            "tsx", "txt", "xml", "yaml", "yml", "gif", "jpeg", "jpg", "pdf", "png", "webp",
        )
    }
}
