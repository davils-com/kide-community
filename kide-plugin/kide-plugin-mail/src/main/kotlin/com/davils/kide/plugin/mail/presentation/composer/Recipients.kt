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

package com.davils.kide.plugin.mail.presentation.composer

import com.davils.kide.plugin.mail.domain.model.mail.Person

internal class Recipients private constructor(val people: List<Person>, val entry: String) {
    val text: String get() = textOf(people) + entry

    fun typed(entry: String): Recipients = Recipients(people = people, entry = balanced(entry.trimStart()))

    fun added(text: String): Recipients = Recipients(people = people + Person.parse(text), entry = "")

    fun without(index: Int): Recipients =
        Recipients(people = people.filterIndexed { place, _ -> place != index }, entry = entry)

    fun suggestions(contacts: List<Person>): List<String> {
        val chosen = people.map(Person::key)
        val open = contacts.filterNot { contact -> contact.key in chosen }
        return open.map(Person::written)
    }

    override fun toString(): String = "Recipients(people=${people.size})"

    companion object {
        fun of(text: String): Recipients {
            val entry = Person.unfinished(text)
            return Recipients(people = Person.parse(text.dropLast(entry.length)), entry = entry.trimStart())
        }

        fun textOf(people: List<Person>): String = people.joinToString(separator = "") { person ->
            "${person.written}, "
        }

        private fun balanced(entry: String): String {
            val isBalanced = entry.count { char -> char == '"' } % 2 == 0
            return entry.takeIf { isBalanced } ?: entry.replace(oldValue = "\"", newValue = "")
        }
    }
}
