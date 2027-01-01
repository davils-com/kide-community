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
import com.davils.kore.core.outcome.Outcome
import com.davils.kourier.core.security.TlsFailure
import com.davils.kourier.imap.outcome.ImapFailure
import com.davils.kourier.imap.outcome.ImapFailureKind
import com.davils.kourier.imap.outcome.ImapResult
import com.davils.kourier.smtp.outcome.SmtpFailure
import com.davils.kourier.smtp.outcome.SmtpFailureKind
import com.davils.kourier.smtp.outcome.SmtpSendResult

private val UNPROVEN: Set<TlsFailure> =
    setOf(TlsFailure.Untrusted, TlsFailure.Expired, TlsFailure.Revoked, TlsFailure.HostnameMismatch)

internal fun <T> ImapResult<T>.toOutcome(): Outcome<T, MailFault> = when (this) {
    is ImapResult.Success -> Outcome.Success(value)
    is ImapResult.Rejected -> Outcome.Failure(faultOf(failure))
    is ImapResult.Failed -> Outcome.Failure(faultOf(failure))
    is ImapResult.Refused -> Outcome.Failure(MailFault.Busy)
    is ImapResult.Closed -> Outcome.Failure(MailFault.Offline)
}

internal fun <T> Outcome<T, MailFault>.faultOrNull(): MailFault? = (this as? Outcome.Failure)?.failure

internal fun faultOf(result: SmtpSendResult): MailFault? = when (result) {
    is SmtpSendResult.Delivered -> MailFault.PartlyRefused.takeIf { result.rejected.isNotEmpty() }
    is SmtpSendResult.Rejected -> faultOf(result.failure)
    is SmtpSendResult.Failed -> faultOf(result.failure)
    is SmtpSendResult.Refused -> MailFault.Busy
    is SmtpSendResult.Closed -> MailFault.Offline
}

internal fun faultOf(failure: ImapFailure): MailFault = when (failure.kind) {
    ImapFailureKind.ConnectionFailed, ImapFailureKind.ConnectionLost -> MailFault.Offline

    ImapFailureKind.TimedOut -> MailFault.TimedOut

    ImapFailureKind.TlsUnavailable -> MailFault.Insecure

    ImapFailureKind.TlsFailed -> faultOf((failure as? ImapFailure.TlsFailed)?.failure)

    ImapFailureKind.AuthenticationUnavailable -> MailFault.PasswordMissing

    ImapFailureKind.AuthenticationFailed -> MailFault.LoginFailed

    ImapFailureKind.ServiceUnavailable, ImapFailureKind.TooManyWatches -> MailFault.Busy

    ImapFailureKind.MailboxNotFound, ImapFailureKind.UidValidityChanged -> MailFault.Gone

    ImapFailureKind.MessageTooLarge -> MailFault.TooLarge

    ImapFailureKind.Ambiguous -> MailFault.Ambiguous

    ImapFailureKind.CommandRejected,
    ImapFailureKind.MailboxExists,
    ImapFailureKind.ExtensionUnavailable,
    ImapFailureKind.ProtocolViolation,
    -> MailFault.Refused
}

internal fun faultOf(failure: SmtpFailure): MailFault = when (failure.kind) {
    SmtpFailureKind.ConnectionFailed, SmtpFailureKind.ConnectionLost -> MailFault.Offline

    SmtpFailureKind.TimedOut -> MailFault.TimedOut

    SmtpFailureKind.TlsUnavailable -> MailFault.Insecure

    SmtpFailureKind.TlsFailed -> faultOf((failure as? SmtpFailure.TlsFailed)?.failure)

    SmtpFailureKind.AuthenticationUnavailable -> MailFault.PasswordMissing

    SmtpFailureKind.AuthenticationFailed -> MailFault.LoginFailed

    SmtpFailureKind.ServiceUnavailable -> MailFault.Busy

    SmtpFailureKind.RecipientsRejected -> MailFault.RecipientRefused

    SmtpFailureKind.MessageTooLarge -> MailFault.TooLarge

    SmtpFailureKind.Ambiguous -> MailFault.Ambiguous

    SmtpFailureKind.SenderRejected,
    SmtpFailureKind.MessageRejected,
    SmtpFailureKind.InternationalUnsupported,
    SmtpFailureKind.ProtocolViolation,
    -> MailFault.Refused
}

private fun faultOf(failure: TlsFailure?): MailFault =
    MailFault.Untrusted.takeIf { failure in UNPROVEN } ?: MailFault.Insecure
