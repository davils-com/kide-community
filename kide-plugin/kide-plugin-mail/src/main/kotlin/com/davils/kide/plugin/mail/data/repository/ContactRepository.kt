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

package com.davils.kide.plugin.mail.data.repository

import com.davils.kide.plugin.mail.data.mapper.ContactMapper
import com.davils.kide.plugin.mail.data.mapper.ProblemMapper
import com.davils.kide.plugin.mail.data.source.ContactSource
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map

internal class ContactRepository(
    source: ContactSource,
    private val contact: ContactMapper = ContactMapper(),
    private val problem: ProblemMapper = ProblemMapper(),
) : Repository<ContactSource>(source) {
    val contacts: LiveValue<List<Person>> = source.contacts.map { records -> contact.toDomainList(records) }

    suspend fun change(edit: (List<Person>) -> List<Person>): Problem? {
        val fault = source.change { records -> edit(contact.toDomainList(records)).map(contact::toDto) }
        return fault?.let(problem::toDomain)
    }
}
