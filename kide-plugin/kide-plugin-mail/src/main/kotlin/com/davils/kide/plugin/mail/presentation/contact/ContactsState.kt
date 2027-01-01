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

package com.davils.kide.plugin.mail.presentation.contact

import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.controller.ControllerState

internal data class ContactsState(
    val people: List<Person> = emptyList(),
    val query: String = "",
    val name: String = "",
    val address: String = "",
    val former: Person? = null,
    val problem: Problem? = null,
) : ControllerState {
    val found: List<Person>
        get() {
            val sorted = people.sortedBy { person -> person.label.lowercase() }
            return sorted.filter { person -> person.written.contains(query.trim(), ignoreCase = true) }
        }

    override fun toString(): String = "ContactsState(people=${people.size}, problem=${problem ?: "none"})"
}
