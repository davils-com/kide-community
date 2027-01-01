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

package com.davils.kide.plugin.mail.presentation.mailbox

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.presentation.composable.AskDialog
import com.davils.kide.plugin.mail.presentation.composable.Question
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.platform.web.engine.WebEngine
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.engine.systemWebEngine
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.input.Textarea
import com.davils.kiro.ui.components.input.textareaStyle
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.rememberWebViewState

@Composable
internal fun MailBody(
    content: MailContent,
    isCovered: Boolean,
    modifier: Modifier = Modifier,
    engine: WebEngine = remember { systemWebEngine() },
) {
    val html = content.html
    key(content.key) {
        if (html == null) PlainBody(content.readable, modifier)
        if (html != null) {
            HtmlBody(
                html = html,
                readable = content.readable,
                isCovered = isCovered,
                engine = engine,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun PlainBody(text: String, modifier: Modifier) {
    val options = remember { InputOptions(isReadOnly = true) }
    Textarea(
        value = text,
        onValueChange = {},
        modifier = modifier.fillMaxSize(),
        options = options,
        style = textareaStyle().copy(maxHeight = Dp.Infinity, borderWidth = 0.dp, ringWidth = 0.dp),
    )
}

@Composable
private fun HtmlBody(html: String, readable: String, isCovered: Boolean, engine: WebEngine, modifier: Modifier) {
    val options = remember { lockedOptions() }
    val state = rememberWebViewState(content = WebContent.Text(html), options = options, engine = engine)
    var link by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state) {
        state.events.collect { event -> linkOf(event)?.let { address -> link = address } }
    }
    WebView(
        state = state,
        modifier = modifier.fillMaxWidth(),
        isCovered = isCovered || link != null,
        failure = { _ -> PlainBody(readable, Modifier.fillMaxSize()) },
    )
    LinkDialog(link) { link = null }
}

@Composable
internal fun LinkDialog(link: String?, onClose: () -> Unit) {
    val system = LocalUriHandler.current
    val question = Question(title = MailTexts.link.title, detail = link.orEmpty(), confirm = MailTexts.link.open)
    AskDialog(
        question = question,
        isOpen = link != null,
        onCancel = onClose,
        onConfirm = {
            link?.let(system::openUri)
            onClose()
        },
    )
}

internal fun lockedOptions(): WebOptions = WebOptions(policy = webPolicy { isScriptAllowed = false })

internal fun linkOf(event: WebEvent): String? {
    val blocked = event as? WebEvent.Blocked ?: return null
    val isWeb = WEB.any { scheme -> blocked.address.startsWith(scheme, ignoreCase = true) }
    return blocked.address.takeIf { blocked.isPersonal && isWeb }
}

private val WEB: List<String> = listOf("https://", "http://")
