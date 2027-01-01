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

package com.davils.kide.sdk.core.fixture.terminal

import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.terminal.OpenedTerminal
import com.davils.kide.sdk.core.terminal.TerminalRequest
import com.davils.kide.sdk.core.terminal.Terminals

internal class Counter(private val code: Int) : Terminals {
    val requests: MutableList<TerminalRequest> = mutableListOf()

    override suspend fun open(project: Project, request: TerminalRequest): OpenedTerminal {
        requests += request
        return object : OpenedTerminal {
            override suspend fun end(): Int = code

            override suspend fun close(): Unit = Unit
        }
    }
}
