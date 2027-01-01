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

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.search.TerminalQuery

private const val LONGEST: Int = 2_048

private const val ENDING: String = """\.[A-Za-z]\w{0,9}"""

private const val WHOLE: String = """(?:~|\.{1,2})?(?:/[\w.@+~-]++)+"""

private const val RELATIVE: String = """[\w.@+-]++(?:/[\w.@+-]++)++(?<=$ENDING)"""

private const val PLACED: String = """[\w.@+-]++(?<=$ENDING)(?=:\d)"""

private const val DRIVE: String = """[A-Za-z]:\\[^\s:*?"<>|]++"""

internal object LinkFinder {
    private val schemes: Set<String> = setOf("http", "https", "mailto")

    private val written: Regex = Regex("""\b(?:https?://|mailto:)[^\s<>"'`\u0000-\u001F]+""")

    private val hash: Regex = Regex("""\b(?=[a-f]*\d)(?=\d*[a-f])[0-9a-f]{7,40}\b""")

    private val path: Regex = Regex("""(?<![\w.@+/~-])(?:$WHOLE|$RELATIVE|$PLACED|$DRIVE)(?::\d+){0,2}""")

    private val kinds: Map<LinkKind, Regex> = mapOf(
        LinkKind.Web to written,
        LinkKind.Path to path,
        LinkKind.Hash to hash,
    )
    private val pairs: Map<Char, Char> = mapOf(')' to '(', ']' to '[', '}' to '{')

    private const val ENDINGS: String = ".,;:!?"

    fun at(terminal: Terminal, place: TerminalPlace, added: List<Regex> = emptyList()): FoundLink? {
        val marked = terminal.linkAt(place)?.takeIf { link -> isKnown(link.target) }
        return marked ?: (kinds.values + added).firstNotNullOfOrNull { pattern ->
            terminal.matchAt(place, pattern) { text -> text.take(lengthOf(text)) }
        }
    }

    fun all(terminal: Terminal, lines: LongRange, added: List<Regex> = emptyList()): List<FoundLink> {
        val written = (kinds.values + added).flatMap { pattern ->
            val isCaseSensitive = RegexOption.IGNORE_CASE !in pattern.options
            val query =
                TerminalQuery(text = pattern.pattern, isPattern = true, isCaseSensitive = isCaseSensitive)
            terminal.search(query = query, lines = lines).map { range -> range.start }
        }
        val columns = 0 until terminal.size.columns
        val places = lines.flatMap { line -> columns.map { column -> TerminalPlace(line = line, column = column) } }
        val marked = places.filter { place -> terminal.linkAt(place) != null }
        val links = (marked + written).sorted().mapNotNull { place -> at(terminal, place, added) }
        return links.distinctBy { link -> link.range.start }.filter { link -> link.range.start.line in lines }
    }

    fun kindOf(target: String): LinkKind? {
        if (isKnown(target)) return LinkKind.Web
        return listOf(LinkKind.Hash, LinkKind.Path).firstOrNull { kind -> kinds.getValue(kind).matches(target) }
    }

    fun isKnown(target: String): Boolean {
        val scheme = target.substringBefore(delimiter = ':', missingDelimiterValue = "")
        val isClean = target.length <= LONGEST && target.none(Char::isISOControl)
        return isClean && scheme.lowercase() in schemes
    }

    private fun lengthOf(text: String): Int {
        var length = text.length
        while (length > 0 && isEnding(text, length)) length -= 1
        return length
    }

    private fun isEnding(text: String, length: Int): Boolean {
        val last = text[length - 1]
        val opening = pairs[last] ?: return last in ENDINGS
        val kept = text.take(length)
        return kept.count { char -> char == last } > kept.count { char -> char == opening }
    }
}
