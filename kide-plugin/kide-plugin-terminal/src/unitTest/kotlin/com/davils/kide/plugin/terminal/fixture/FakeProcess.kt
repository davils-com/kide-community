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

package com.davils.kide.plugin.terminal.fixture

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.ProcessOutput
import com.davils.kiro.platform.terminal.process.TerminalProcess
import kotlinx.coroutines.CompletableDeferred

private const val KILLED: Int = 129

internal class FakeProcess(val command: ProcessCommand, private val output: ProcessOutput) : TerminalProcess {
    private val code: CompletableDeferred<Int> = CompletableDeferred()
    private val text = StringBuffer()

    val typed: String get() = "$text"

    val isStopped: Boolean get() = code.isCompleted

    @Volatile
    var size: TerminalSize? = null
        private set

    override val id: Long = 1

    @Volatile
    override var running: String? = null

    override fun write(bytes: ByteArray): Boolean {
        text.append(bytes.decodeToString())
        return true
    }

    override fun resize(size: TerminalSize) {
        this.size = size
    }

    override suspend fun end(): Int = code.await()

    override suspend fun stop() {
        finish(KILLED)
    }

    fun say(words: String) {
        val bytes = words.encodeToByteArray()
        output.receive(bytes, bytes.size)
    }

    fun finish(code: Int) {
        val _ = this.code.complete(code)
    }
}
