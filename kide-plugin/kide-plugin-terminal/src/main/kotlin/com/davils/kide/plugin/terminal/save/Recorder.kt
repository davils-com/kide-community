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

package com.davils.kide.plugin.terminal.save

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.platform.terminal.TerminalSize
import kotlin.time.DurationUnit
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private const val MOST: Int = 32 * 1_024 * 1_024

private const val HEX: Int = 16

private const val DIGITS: Int = 4

private const val LEAD: Int = 0xC0

private const val TAIL: Int = 24

private const val LONGEST_SIGN: Int = 4

internal class Recorder(private val most: Int = MOST, private val time: TimeSource = TimeSource.Monotonic) {
    private val text = StringBuilder()
    private var rest: ByteArray = ByteArray(0)
    private var begun: TimeMark? = null

    var isRunning: Boolean by mutableStateOf(false)
        private set

    @Synchronized
    fun begin(size: TerminalSize) {
        text.clear()
        rest = ByteArray(0)
        begun = time.markNow()
        text.appendLine("""{"version": 2, "width": ${size.columns}, "height": ${size.rows}}""")
        isRunning = true
    }

    @Synchronized
    fun take(bytes: ByteArray, count: Int) {
        if (begun == null) return
        val all = rest + bytes.copyOf(count)
        val end = wholeIn(all)
        rest = all.copyOfRange(fromIndex = end, toIndex = all.size)
        write(kind = "o", words = all.decodeToString(startIndex = 0, endIndex = end))
    }

    @Synchronized
    fun resize(size: TerminalSize) {
        write(kind = "r", words = "${size.columns}x${size.rows}")
    }

    @Synchronized
    fun end(): String {
        begun = null
        isRunning = false
        return text.toString().also { text.clear() }
    }

    override fun toString(): String = "Recorder(isRunning=$isRunning)"

    private fun write(kind: String, words: String) {
        if (text.length + words.length > most) begun = null
        val start = begun?.takeIf { words.isNotEmpty() } ?: return
        val seconds = start.elapsedNow().toDouble(DurationUnit.SECONDS)
        text.append("""[$seconds, "$kind", """")
        words.forEach(::sign)
        text.appendLine("\"]")
    }

    private fun sign(sign: Char) {
        val isPlain = sign >= ' ' && sign != '"' && sign != '\\'
        val code = sign.code.toString(HEX).padStart(length = DIGITS, padChar = '0')
        text.append(sign.takeIf { isPlain } ?: "\\u$code")
    }

    private fun wholeIn(bytes: ByteArray): Int {
        val from = maxOf(a = 0, b = bytes.size - LONGEST_SIGN + 1)
        val lead = (bytes.lastIndex downTo from).firstOrNull { index -> bytes[index].isLead() } ?: return bytes.size
        return lead.takeIf { bytes.size - lead < lengthAt(bytes[lead]) } ?: bytes.size
    }

    private fun Byte.isLead(): Boolean = toInt() and LEAD == LEAD

    private fun lengthAt(lead: Byte): Int {
        val rest = lead.toInt().inv() shl TAIL
        return rest.countLeadingZeroBits()
    }
}
