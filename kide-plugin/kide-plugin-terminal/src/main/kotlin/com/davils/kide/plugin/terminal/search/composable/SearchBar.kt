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

package com.davils.kide.plugin.terminal.search.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.terminal.search.PaneSearch
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.platform.terminal.search.TerminalQuery
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toggle.Toggle
import com.davils.kiro.ui.components.toggle.ToggleSize
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.ChevronUp
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

@Composable
internal fun SearchBar(search: PaneSearch, onTurn: (steps: Int) -> Unit, onClose: () -> Unit, modifier: Modifier) {
    val query by search.query.collectAsState()
    val asked = query ?: return
    val texts = TerminalTexts.search
    val field = remember { FocusRequester() }
    LaunchedEffect(search) { field.requestFocus() }
    val back = modifier.background(Theme.current.colors.surface.raised)
    Row(
        modifier = back.padding(4.dp).onPreviewKeyEvent { event -> isTaken(event, onTurn, onClose) },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Input(
            value = asked.text,
            onValueChange = { text -> search.look(asked.copy(text = text)) },
            modifier = Modifier.width(220.dp).focusRequester(field),
            placeholder = texts.hint.text(),
            isInvalid = asked.text.isNotEmpty() && !asked.isValid,
        )
        Count(search = search, query = asked)
        Choice(sign = "Aa", name = texts.capital, isOn = asked.isCaseSensitive) { isOn ->
            search.look(asked.copy(isCaseSensitive = isOn))
        }
        Choice(sign = "W", name = texts.word, isOn = asked.isWholeWord) { isOn ->
            search.look(asked.copy(isWholeWord = isOn))
        }
        Choice(sign = ".*", name = texts.pattern, isOn = asked.isPattern) { isOn ->
            search.look(asked.copy(isPattern = isOn))
        }
        Step(icon = Lucide.ChevronUp, name = TerminalTexts.tool.findOlder) { onTurn(-1) }
        Step(icon = Lucide.ChevronDown, name = TerminalTexts.tool.findNewer) { onTurn(1) }
        Step(icon = Lucide.X, name = texts.close, onClick = onClose)
    }
}

@Composable
private fun Count(search: PaneSearch, query: TerminalQuery) {
    val texts = TerminalTexts.search
    val count = texts.count(count = search.ranges.size.toLong(), place = search.place.toLong())
    val broken = texts.broken.takeIf { query.text.isNotEmpty() && !query.isValid }
    val message = broken ?: count.takeIf { search.ranges.isNotEmpty() } ?: texts.none
    if (query.text.isEmpty()) return
    Text(text = message.text(), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, maxLines = 1)
}

@Composable
private fun Choice(sign: String, name: Message, isOn: Boolean, onChange: (Boolean) -> Unit) {
    val spoken = name.text()
    Toggle(
        pressed = isOn,
        onPressedChange = onChange,
        modifier = Modifier.semantics { contentDescription = spoken },
        size = ToggleSize.Sm,
    ) { Text(sign) }
}

@Composable
private fun Step(icon: IconGraphic, name: Message, onClick: () -> Unit) {
    Button(onClick = onClick, variant = ButtonVariant.Ghost, size = ButtonSize.IconXs) {
        Icon(icon = icon, contentDescription = name.text())
    }
}

private fun isTaken(event: KeyEvent, onTurn: (steps: Int) -> Unit, onClose: () -> Unit): Boolean {
    val isEnter = event.key == Key.Enter || event.key == Key.NumPadEnter
    val isKnown = isEnter || event.key == Key.Escape
    if (!isKnown || event.type != KeyEventType.KeyDown) return isKnown
    when (isEnter) {
        true -> onTurn(1.takeIf { event.isShiftPressed } ?: -1)
        false -> onClose()
    }
    return true
}

private fun TerminalQuery.copy(
    text: String = this.text,
    isPattern: Boolean = this.isPattern,
    isCaseSensitive: Boolean = this.isCaseSensitive,
    isWholeWord: Boolean = this.isWholeWord,
): TerminalQuery = TerminalQuery(
    text = text,
    isPattern = isPattern,
    isCaseSensitive = isCaseSensitive,
    isWholeWord = isWholeWord,
)
