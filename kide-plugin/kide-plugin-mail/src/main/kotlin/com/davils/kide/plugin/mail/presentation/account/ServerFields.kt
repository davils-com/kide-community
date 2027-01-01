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

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.selected
import com.davils.kide.plugin.mail.domain.model.account.Security
import com.davils.kide.plugin.mail.domain.model.account.Server
import com.davils.kide.plugin.mail.presentation.composable.LabeledField
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun ServerFields(title: Message, server: Server, onChange: (Server) -> Unit) {
    val texts = MailTexts.account
    val tls = texts.tls.text()
    val startTls = texts.startTls.text()
    Text(title.text())
    LabeledField(texts.host) {
        Input(value = server.host, onValueChange = { host -> onChange(server.copy(host = host.trim())) })
    }
    LabeledField(texts.port) {
        Input(
            value = "${server.port}".takeIf { server.port > 0 }.orEmpty(),
            onValueChange = { port -> onChange(server.copy(port = port.toIntOrNull() ?: 0)) },
        )
    }
    LabeledField(texts.security) {
        Select(selected = server.security, onSelectedChange = { kind -> onChange(server.copy(security = kind)) }) {
            option(value = Security.Tls, label = tls)
            option(value = Security.StartTls, label = startTls)
        }
    }
}
