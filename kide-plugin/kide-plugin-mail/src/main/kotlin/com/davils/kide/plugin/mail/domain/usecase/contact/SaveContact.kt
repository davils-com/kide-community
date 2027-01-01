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
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.domain.UseCase

internal class SaveContact(private val contacts: ContactRepository) : UseCase<SaveContactInput, Problem?> {
    override suspend fun invoke(input: SaveContactInput): Problem? {
        val person = input.person.tidy
        if (!person.isValid) return Problem.InvalidAddress
        val replaced = setOfNotNull(person.key, input.former?.key)
        return contacts.change { known -> listOf(person) + known.filterNot { found -> found.key in replaced } }
    }
}
