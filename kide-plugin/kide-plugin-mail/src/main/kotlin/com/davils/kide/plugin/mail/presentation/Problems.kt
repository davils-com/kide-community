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

package com.davils.kide.plugin.mail.presentation

import androidx.compose.runtime.getValue
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message

private val MESSAGES: Map<Problem, Message> = mapOf(
    Problem.Offline to MailTexts.problem.offline,
    Problem.TimedOut to MailTexts.problem.timedOut,
    Problem.Insecure to MailTexts.problem.insecure,
    Problem.Untrusted to MailTexts.problem.untrusted,
    Problem.LoginFailed to MailTexts.problem.loginFailed,
    Problem.PasswordMissing to MailTexts.problem.passwordMissing,
    Problem.VaultClosed to MailTexts.problem.vaultClosed,
    Problem.PasswordLeft to MailTexts.problem.passwordLeft,
    Problem.Busy to MailTexts.problem.busy,
    Problem.Gone to MailTexts.problem.gone,
    Problem.TooLarge to MailTexts.problem.tooLarge,
    Problem.Refused to MailTexts.problem.refused,
    Problem.RecipientRefused to MailTexts.problem.recipientRefused,
    Problem.PartlyRefused to MailTexts.problem.partlyRefused,
    Problem.Ambiguous to MailTexts.problem.ambiguous,
    Problem.NoRecipient to MailTexts.problem.noRecipient,
    Problem.InvalidAddress to MailTexts.problem.invalidAddress,
    Problem.NoFolder to MailTexts.problem.noFolder,
    Problem.InvalidFolder to MailTexts.problem.invalidFolder,
    Problem.NotCopied to MailTexts.problem.notCopied,
    Problem.Unsaved to MailTexts.problem.unsaved,
)

internal fun messageOf(problem: Problem): Message = MESSAGES.getValue(problem)
