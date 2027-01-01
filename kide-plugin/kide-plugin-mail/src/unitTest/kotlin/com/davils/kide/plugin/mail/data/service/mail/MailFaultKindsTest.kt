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
import com.davils.kontinuity.core.CallRejectedException
import com.davils.kontinuity.core.InstanceName
import com.davils.kontinuity.core.ResilienceKind
import com.davils.kore.core.outcome.Outcome
import com.davils.kourier.core.address.MailAddress
import com.davils.kourier.core.security.TlsFailure
import com.davils.kourier.imap.mailbox.ImapMailboxName
import com.davils.kourier.imap.message.ImapUidValidity
import com.davils.kourier.imap.outcome.ImapFailure
import com.davils.kourier.imap.outcome.ImapResult
import com.davils.kourier.imap.protocol.ImapResponse
import com.davils.kourier.imap.protocol.ImapStatus
import com.davils.kourier.smtp.outcome.SmtpFailure
import com.davils.kourier.smtp.outcome.SmtpRecipientRejection
import com.davils.kourier.smtp.outcome.SmtpSendResult
import com.davils.kourier.smtp.protocol.SmtpReply
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val REASON: String = "test"

private val NO: ImapResponse = ImapResponse(status = ImapStatus.No, code = null, text = REASON)

private val REPLY: SmtpReply = SmtpReply(code = 550, lines = listOf(REASON))

private val READING: Map<ImapFailure, MailFault> = mapOf(
    ImapFailure.ConnectionFailed(REASON) to MailFault.Offline,
    ImapFailure.ConnectionLost(REASON) to MailFault.Offline,
    ImapFailure.TimedOut(REASON) to MailFault.TimedOut,
    ImapFailure.ServiceUnavailable(NO) to MailFault.Busy,
    ImapFailure.TlsUnavailable to MailFault.Insecure,
    ImapFailure.TlsFailed(TlsFailure.Revoked) to MailFault.Untrusted,
    ImapFailure.AuthenticationUnavailable(reason = REASON, isTransient = false) to MailFault.PasswordMissing,
    ImapFailure.AuthenticationFailed(NO) to MailFault.LoginFailed,
    ImapFailure.CommandRejected(NO) to MailFault.Refused,
    ImapFailure.MailboxNotFound(ImapMailboxName.INBOX) to MailFault.Gone,
    ImapFailure.UidValidityChanged(expected = ImapUidValidity(1), actual = ImapUidValidity(2)) to MailFault.Gone,
    ImapFailure.TooManyWatches(1) to MailFault.Busy,
    ImapFailure.MessageTooLarge(size = 2, limit = 1) to MailFault.TooLarge,
    ImapFailure.MailboxExists(ImapMailboxName.INBOX) to MailFault.Refused,
    ImapFailure.ExtensionUnavailable(REASON) to MailFault.Refused,
    ImapFailure.ProtocolViolation(REASON) to MailFault.Refused,
    ImapFailure.Ambiguous(REASON) to MailFault.Ambiguous,
)

private val SENDING: Map<SmtpFailure, MailFault> = mapOf(
    SmtpFailure.ConnectionFailed(REASON) to MailFault.Offline,
    SmtpFailure.ConnectionLost(REASON) to MailFault.Offline,
    SmtpFailure.TimedOut(REASON) to MailFault.TimedOut,
    SmtpFailure.ServiceUnavailable(REPLY) to MailFault.Busy,
    SmtpFailure.TlsUnavailable to MailFault.Insecure,
    SmtpFailure.AuthenticationUnavailable(reason = REASON, isTransient = false) to MailFault.PasswordMissing,
    SmtpFailure.AuthenticationFailed(REPLY) to MailFault.LoginFailed,
    SmtpFailure.SenderRejected(REPLY) to MailFault.Refused,
    SmtpFailure.RecipientsRejected(emptyList()) to MailFault.RecipientRefused,
    SmtpFailure.MessageTooLarge(size = 2, limit = 1) to MailFault.TooLarge,
    SmtpFailure.TlsFailed(TlsFailure.Expired) to MailFault.Untrusted,
    SmtpFailure.MessageRejected(REPLY) to MailFault.Refused,
    SmtpFailure.InternationalUnsupported to MailFault.Refused,
    SmtpFailure.ProtocolViolation(REASON) to MailFault.Refused,
    SmtpFailure.Ambiguous(REASON) to MailFault.Ambiguous,
)

class MailFaultKindsTest : FunSpec({
    context("a failure of a server") {
        test("has a reason the person can act on") {
            READING.forEach { (failure, fault) -> faultOf(failure) shouldBe fault }
            SENDING.forEach { (failure, fault) -> faultOf(failure) shouldBe fault }
        }

        test("is kept by the result of a call") {
            val failure = ImapFailure.TimedOut(REASON)
            val rejected = ImapResult.Rejected(failure = failure, attempts = 1)
            rejected.toOutcome() shouldBe Outcome.Failure(MailFault.TimedOut)
            val failed = ImapResult.Failed(failure = failure, attempts = 1)
            failed.toOutcome().faultOrNull() shouldBe MailFault.TimedOut
            val refusal = object : CallRejectedException(
                instance = InstanceName.of(REASON),
                kind = ResilienceKind.CircuitBreaker,
                message = REASON,
            ) {}
            ImapResult.Refused(refusal).toOutcome() shouldBe Outcome.Failure(MailFault.Busy)
            ImapResult.Closed.toOutcome() shouldBe Outcome.Failure(MailFault.Offline)
            faultOf(SmtpSendResult.Refused(refusal)) shouldBe MailFault.Busy
            faultOf(SmtpSendResult.Closed) shouldBe MailFault.Offline
            faultOf(SmtpSendResult.Rejected(SmtpFailure.TimedOut(REASON), attempts = 1)) shouldBe MailFault.TimedOut
        }

        test("of some recipients is told although the mail left") {
            val refused = SmtpRecipientRejection(recipient = MailAddress("bob@example.com"), reply = REPLY)
            val delivered = SmtpSendResult.Delivered(
                messageId = REASON,
                accepted = emptyList(),
                rejected = listOf(refused),
                attempts = 1,
            )
            faultOf(delivered) shouldBe MailFault.PartlyRefused
        }
    }
})
