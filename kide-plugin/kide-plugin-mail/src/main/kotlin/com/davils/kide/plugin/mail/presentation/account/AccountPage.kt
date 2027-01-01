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

package com.davils.kide.plugin.mail.presentation.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.account.LoginCheck
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.presentation.composable.AskDialog
import com.davils.kide.plugin.mail.presentation.composable.LabeledField
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.presentation.composable.Question
import com.davils.kide.plugin.mail.presentation.composable.TextAction
import com.davils.kide.plugin.mail.presentation.messageOf
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.Textarea
import com.davils.kiro.ui.components.passwordinput.PasswordInput
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun AccountPage(controller: AccountController) {
    val state by controller.state.collectAsState()
    ScrollArea(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TextAction(label = MailTexts.accounts.all, onClick = controller::showAll)
            if (state.isRemoved) {
                ProblemAlert(state.problem)
                Text(MailTexts.account.removed.text())
            }
            if (!state.isRemoved) AccountForm(state, controller)
        }
    }
    val removal = Question(
        title = MailTexts.account.removal.title,
        detail = MailTexts.account.removal.detail
            .text(),
        confirm = MailTexts.account.remove,
        isDestructive = true,
    )
    AskDialog(
        question = removal,
        isOpen = state.isRemoving,
        onCancel = { controller.askRemoval(false) },
        onConfirm = controller::remove,
    )
}

@Composable
private fun AccountForm(state: AccountState, controller: AccountController) {
    val texts = MailTexts.account
    val account = state.account
    FieldGroup {
        LabeledField(texts.address) { Input(value = account.person.address, onValueChange = controller::address) }
        LabeledField(texts.name) { Input(value = account.person.name.orEmpty(), onValueChange = controller::name) }
        LabeledField(texts.user) { Input(value = account.user, onValueChange = controller::user) }
        LabeledField(label = texts.password, hint = texts.passwordKept.takeIf { state.isKnown } ?: texts.passwordHint) {
            PasswordInput(value = state.password, onValueChange = controller::password)
        }
        ServerFields(title = texts.incoming, server = account.incoming, onChange = controller::incoming)
        ServerFields(title = texts.outgoing, server = account.outgoing, onChange = controller::outgoing)
        LabeledField(label = texts.signature, hint = texts.signatureHint) {
            Textarea(value = account.signature, onValueChange = controller::signature)
        }
        LabeledField(label = texts.copy, hint = texts.copyHint) {
            Switch(checked = account.isCopying, onCheckedChange = controller::copySent)
        }
    }
    state.check?.let { check -> CheckResult(check) }
    ProblemAlert(state.problem)
    if (state.isSaved) Text(texts.saved.text())
    AccountButtons(state, controller)
}

@Composable
internal fun CheckResult(check: LoginCheck) {
    val texts = MailTexts.account
    val incoming = check.incoming
    val outgoing = check.outgoing
    Text("${texts.incoming.text()}: ${resultOf(incoming)}")
    Text("${texts.outgoing.text()}: ${resultOf(outgoing)}")
}

@Composable
private fun resultOf(problem: Problem?): String = (problem?.let(::messageOf) ?: MailTexts.account.works).text()

@Composable
private fun AccountButtons(state: AccountState, controller: AccountController) {
    val texts = MailTexts.account
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        TextAction(label = texts.check, onClick = controller::check, isEnabled = state.isReady)
        TextAction(
            label = texts.save,
            onClick = controller::save,
            isEnabled = state.isReady,
            variant = ButtonVariant.Default,
        )
        if (state.isKnown) {
            TextAction(
                label = texts.remove,
                onClick = { controller.askRemoval(true) },
                isEnabled = !state.isBusy,
                variant = ButtonVariant.Destructive,
            )
        }
        if (state.isBusy) Spinner()
    }
}
