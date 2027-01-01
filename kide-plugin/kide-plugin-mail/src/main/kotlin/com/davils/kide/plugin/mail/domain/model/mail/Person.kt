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

package com.davils.kide.plugin.mail.domain.model.mail

import com.davils.kiro.application.core.domain.DomainModel
import com.davils.kourier.core.address.MailAddress

internal data class Person(val address: String, val name: String? = null) : DomainModel {
    val key: String get() = address.lowercase()
    val label: String get() = name?.takeIf(String::isNotBlank) ?: address
    val initials: String
        get() {
            val words = label.split(' ', '.', '@', '-').filter { word -> word.firstOrNull()?.isLetter() == true }
            val named = words.takeUnless { name.isNullOrBlank() } ?: words.take(1)
            val letters = listOfNotNull(named.firstOrNull(), named.drop(1).lastOrNull()).map(String::first)
            return letters.joinToString(separator = "").uppercase()
        }
    val isValid: Boolean get() = MailAddress(address = address, name = name).isValid
    val tidy: Person
        get() {
            val plain = name.orEmpty().replace(CONTROLS, " ")
            return Person(address = address.trim(), name = plain.trim().ifEmpty { null })
        }
    val written: String
        get() {
            val shown = name?.takeIf(String::isNotBlank) ?: return address
            return "${quoted(shown)} <$address>"
        }

    override fun toString(): String = "Person"

    companion object {
        private val CONTROLS: Regex = Regex("""\p{Cntrl}+""")
        private const val SPECIAL: String = ",;<>"
        private val NAMED: Regex = Regex("""^\s*"?([^"<]*?)"?\s*<([^<>]+)>\s*$""")
        private val SEPARATOR: Regex = Regex("""[,;\n](?=(?:[^"]*"[^"]*")*[^"]*$)""")

        fun parse(text: String): List<Person> {
            val parts = text.split(SEPARATOR).filter(String::isNotBlank)
            return parts.map(::personOf)
        }

        fun unfinished(text: String): String = text.split(SEPARATOR).last()

        private fun quoted(name: String): String {
            val plain = name.filterNot { char -> char == '"' }
            return "\"$plain\"".takeIf { plain.any { char -> char in SPECIAL } } ?: plain
        }

        private fun personOf(text: String): Person {
            val match = NAMED.matchEntire(text) ?: return Person(text.trim())
            val [_, name, address] = match.groupValues
            return Person(address = address.trim(), name = name.trim().ifEmpty { null })
        }
    }
}
