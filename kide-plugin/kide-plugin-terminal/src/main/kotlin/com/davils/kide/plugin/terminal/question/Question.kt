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

package com.davils.kide.plugin.terminal.question

import com.davils.kiro.platform.terminal.input.TerminalPaste

internal sealed interface Question {
    val agree: suspend () -> Unit

    class Close(val programs: List<String>, override val agree: suspend () -> Unit) : Question {
        override fun toString(): String = "Close(programs=${programs.size})"
    }

    class Paste(val paste: TerminalPaste, override val agree: suspend () -> Unit) : Question {
        override fun toString(): String = "Paste($paste)"
    }

    class Take(val text: String, override val agree: suspend () -> Unit) : Question {
        override fun toString(): String = "Take(length=${text.length})"
    }
}
