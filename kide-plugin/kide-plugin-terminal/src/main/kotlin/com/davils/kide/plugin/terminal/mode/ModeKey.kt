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

package com.davils.kide.plugin.terminal.mode

import com.davils.kide.plugin.terminal.input.KeyReading
import com.davils.kiro.platform.terminal.input.KeyKind
import com.davils.kiro.platform.terminal.input.TerminalKey

internal data class ModeKey(val key: TerminalKey?, val sign: String) {
    companion object {
        fun of(reading: KeyReading): ModeKey? = when (reading) {
            KeyReading.Foreign -> null
            KeyReading.Waiting -> null
            is KeyReading.Text -> ModeKey(key = null, sign = reading.text)
            is KeyReading.Press -> ofPress(reading)
        }

        private fun ofPress(reading: KeyReading.Press): ModeKey? {
            val press = reading.press
            return ModeKey(key = press.key, sign = press.text).takeIf { press.kind != KeyKind.Release }
        }
    }
}
