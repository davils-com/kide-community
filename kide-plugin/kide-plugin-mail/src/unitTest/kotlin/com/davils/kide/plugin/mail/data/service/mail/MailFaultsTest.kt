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

package com.davils.kide.plugin.mail.data.service.mail

import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.mapper.ProblemMapper
import com.davils.kore.core.outcome.Outcome
import com.davils.kourier.core.security.TlsFailure
import com.davils.kourier.imap.outcome.ImapFailure
import com.davils.kourier.imap.outcome.ImapResult
import com.davils.kourier.smtp.outcome.SmtpFailure
import com.davils.kourier.smtp.outcome.SmtpSendResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MailFaultsTest : FunSpec({
    context("the reason of a failure") {
        test("is told apart for a login, a connection and a certificate") {
            faultOf(ImapFailure.ConnectionFailed("no route")) shouldBe MailFault.Offline
            faultOf(ImapFailure.TlsFailed(TlsFailure.Untrusted)) shouldBe MailFault.Untrusted
            faultOf(ImapFailure.TlsFailed(TlsFailure.HostnameMismatch)) shouldBe MailFault.Untrusted
            faultOf(SmtpFailure.TlsFailed(TlsFailure.Expired)) shouldBe MailFault.Untrusted
            faultOf(SmtpFailure.ConnectionFailed("no route")) shouldBe MailFault.Offline
        }

        test("of a closed client is that there is no connection") {
            ImapResult.Closed.toOutcome() shouldBe Outcome.Failure(MailFault.Offline)
            faultOf(SmtpSendResult.Closed) shouldBe MailFault.Offline
        }

        test("has a problem of the same name") {
            MailFault.entries.forEach { fault -> ProblemMapper().toDomain(fault).name shouldBe fault.name }
        }
    }
})
