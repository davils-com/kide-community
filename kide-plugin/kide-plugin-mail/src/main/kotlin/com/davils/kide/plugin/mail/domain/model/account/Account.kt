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

package com.davils.kide.plugin.mail.domain.model.account

import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.domain.DomainModel
import kotlin.uuid.Uuid

internal data class Account(
    val id: String,
    val person: Person,
    val user: String,
    val incoming: Server,
    val outgoing: Server,
    val isCopying: Boolean = true,
    val signature: String = "",
) : DomainModel {
    val label: String get() = person.address
    val sign: Signature get() = Signature(signature)
    val isComplete: Boolean
        get() = person.isValid && user.isNotBlank() && incoming.isComplete && outgoing.isComplete

    override fun toString(): String = "Account($id)"
}

internal fun Account.newMessageId(): String = "${Uuid.random()}@${person.address.substringAfterLast('@')}"
