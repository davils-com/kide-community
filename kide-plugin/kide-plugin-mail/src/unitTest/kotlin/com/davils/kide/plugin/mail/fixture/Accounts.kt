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

package com.davils.kide.plugin.mail.fixture

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.Security
import com.davils.kide.plugin.mail.domain.model.account.Server
import com.davils.kide.plugin.mail.domain.model.mail.Person

internal val ADA: Account = Account(
    id = "ada",
    person = Person(address = "ada@example.com", name = "Ada"),
    user = "ada",
    incoming = Server(host = "imap.example.com", port = 993, security = Security.Tls),
    outgoing = Server(host = "smtp.example.com", port = 587, security = Security.StartTls),
)
