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

package com.davils.kide.plugin.terminal.look

internal class LookFile(val path: String, val text: String) {
    fun pairs(separator: Char): List<Pair<String, String>> = lines().mapNotNull { line ->
        val split = line.indexOfFirst { sign -> sign == separator || isBlankFor(separator, sign) }
        pairAt(line, split)
    }

    fun sections(): Map<String, Map<String, String>> {
        var section = ""
        val found = mutableMapOf<String, MutableMap<String, String>>()
        for (line in lines()) {
            if (line.startsWith('[')) section = line.trim('[', ']')
            val values = found.getOrPut(section, ::mutableMapOf)
            pairAt(line, line.indexOf('='))?.let { [name, value] -> values[name] = value }
        }
        return found
    }

    private fun lines(): List<String> {
        val all = text.lines().map(String::trim)
        return all.filterNot { line -> line.startsWith('#') }
    }

    private fun isBlankFor(separator: Char, sign: Char): Boolean = separator == ' ' && sign.isWhitespace()

    private fun pairAt(line: String, split: Int): Pair<String, String>? {
        if (split <= 0) return null
        return Pair(first = line.take(split).trim(), second = line.substring(split + 1).trim())
    }

    override fun toString(): String = "LookFile(length=${text.length})"
}
