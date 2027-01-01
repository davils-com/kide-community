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

package com.davils.kide.plugin.mail.domain.usecase.contact

import com.davils.kide.plugin.mail.data.repository.ContactRepository
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.domain.UseCase

internal class KeepContacts(private val contacts: ContactRepository) : UseCase<List<Person>, Problem?> {
    override suspend fun invoke(input: List<Person>): Problem? {
        val used = input.map(Person::tidy).filter(Person::isValid)
        return contacts.change { known ->
            val named = known.associateBy(Person::key)
            val recent = used.map { person -> person.copy(name = named[person.key]?.name ?: person.name) }
            val all = recent + known
            all.distinctBy(Person::key).take(MOST)
        }
    }

    private companion object {
        const val MOST: Int = 2_000
    }
}
