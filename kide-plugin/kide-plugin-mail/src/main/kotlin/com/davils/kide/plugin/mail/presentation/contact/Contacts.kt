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
import com.davils.kide.plugin.mail.domain.usecase.contact.SaveContactInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class Contacts(private val actions: ContactActions, private val launch: (suspend () -> Unit) -> Unit) {
    private val states: MutableStateFlow<ContactsState> = MutableStateFlow(ContactsState())

    val state: StateFlow<ContactsState> = states.asStateFlow()

    suspend fun start() {
        actions.contacts(Unit).changes.collect { people -> states.update { state -> state.copy(people = people) } }
    }

    fun search(text: String) {
        states.update { state -> state.copy(query = text) }
    }

    fun name(text: String) {
        states.update { state -> state.copy(name = text, problem = null) }
    }

    fun address(text: String) {
        states.update { state -> state.copy(address = text, problem = null) }
    }

    fun edit(person: Person) {
        states.update { state ->
            state.copy(name = person.name.orEmpty(), address = person.address, former = person, problem = null)
        }
    }

    fun clear() {
        states.update { state -> state.copy(name = "", address = "", former = null, problem = null) }
    }

    fun save() {
        val current = state.value
        val written = Person(address = current.address, name = current.name)
        launch {
            val problem = actions.save(SaveContactInput(person = written, former = current.former))
            if (problem == null) clear()
            show(problem)
        }
    }

    fun keep(person: Person) {
        launch { show(actions.keep(listOf(person))) }
    }

    fun remove(person: Person) {
        if (state.value.former == person) clear()
        launch { show(actions.remove(person)) }
    }

    private fun show(problem: Problem?) {
        states.update { state -> state.copy(problem = problem) }
    }
}
