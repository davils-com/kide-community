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

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.account.ServerRecord
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.Security
import com.davils.kide.plugin.mail.domain.model.account.Server
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.data.Mapper

internal class AccountMapper : Mapper<Account, AccountRecord> {
    override fun toDomain(dto: AccountRecord): Account = Account(
        id = dto.id,
        person = Person(address = dto.address, name = dto.name),
        user = dto.user,
        incoming = serverOf(dto.imap),
        outgoing = serverOf(dto.smtp),
        isCopying = dto.isCopying,
        signature = dto.signature,
    )

    override fun toDto(model: Account): AccountRecord = AccountRecord(
        id = model.id,
        address = model.person.address.trim(),
        name = model.person.name?.trim(),
        user = model.user.trim(),
        imap = recordOf(model.incoming),
        smtp = recordOf(model.outgoing),
        isCopying = model.isCopying,
        signature = model.signature.trim(),
    )

    private fun serverOf(record: ServerRecord): Server = Server(
        host = record.host,
        port = record.port,
        security = Security.StartTls.takeIf { record.isStartTls } ?: Security.Tls,
    )

    private fun recordOf(server: Server): ServerRecord = ServerRecord(
        host = server.host.trim(),
        port = server.port,
        isStartTls = server.security == Security.StartTls,
    )
}
