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

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.controller.ControllerState

internal data class ComposerState(
    val accounts: List<Account> = emptyList(),
    val contacts: List<Person> = emptyList(),
    val draft: Draft = Draft(account = ""),
    val to: String = "",
    val cc: String = "",
    val bcc: String = "",
    val problem: Problem? = null,
    val revision: Int = 0,
    val saved: Int = 0,
    val isSaving: Boolean = false,
    val isSending: Boolean = false,
    val isSent: Boolean = false,
    val isErased: Boolean = false,
) : ControllerState {
    val account: Account? get() = accounts.firstOrNull { found -> found.id == draft.account }
    val isEditable: Boolean get() = !isSending && !isSent && !isErased
    val isUnsaved: Boolean get() = (revision != saved || isSending) && !isSent && !isErased
    val isTouched: Boolean get() = revision > 0 || draft.stored != null
    val written: Draft
        get() = draft.copy(to = Person.parse(to), cc = Person.parse(cc), bcc = Person.parse(bcc))

    override fun toString(): String =
        "ComposerState(isSending=$isSending, isSent=$isSent, problem=${problem ?: "none"})"
}
