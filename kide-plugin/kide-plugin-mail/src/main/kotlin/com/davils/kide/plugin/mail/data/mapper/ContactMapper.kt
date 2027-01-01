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

package com.davils.kide.plugin.mail.data.mapper

import com.davils.kide.plugin.mail.data.dto.account.ContactRecord
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.data.Mapper

internal class ContactMapper : Mapper<Person, ContactRecord> {
    override fun toDomain(dto: ContactRecord): Person = Person(address = dto.address, name = dto.name)

    override fun toDto(model: Person): ContactRecord = ContactRecord(address = model.address, name = model.name)
}
