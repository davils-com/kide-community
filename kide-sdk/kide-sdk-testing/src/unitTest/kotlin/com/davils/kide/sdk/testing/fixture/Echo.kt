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

package com.davils.kide.sdk.testing.fixture

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.katalog.core.write
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kiro.translation.core.message.Message
import com.davils.konfig.store.Config
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.io.bytestring.encodeToByteString

internal class Echo(
    val projects: Projects,
    private val files: FileSystem,
    private val note: Path,
    private val config: Config<EchoSettings>,
    private val notices: Notices,
    private val memory: ProjectState<EchoMemory>,
) {
    private val counts: MutableStateFlow<Int> = MutableStateFlow(0)

    val counted: StateFlow<Int> = counts.asStateFlow()

    var spoken: Int by mutableIntStateOf(0)
        private set

    val word: String
        get() {
            val settings = config.value.value
            return settings.phrase
        }

    fun speak() {
        spoken += 1
        counts.value = spoken
        notices.show(Notice(title = Message.of("Spoken"), route = EchoToolRoute))
    }

    suspend fun read(project: Project, file: String): String? {
        val text = files.readText(project.root.resolve(file))
        return text.getOrNull()
    }

    suspend fun remember(project: Project, word: String): Boolean =
        memory.update(project) { kept -> kept.copy(last = word) }

    suspend fun remembered(project: Project): String? = memory.read(project)?.last

    suspend fun keep(): String? {
        val _ = files.write(note, word.encodeToByteString())
        val kept = files.readText(note)
        return kept.getOrNull()
    }
}
