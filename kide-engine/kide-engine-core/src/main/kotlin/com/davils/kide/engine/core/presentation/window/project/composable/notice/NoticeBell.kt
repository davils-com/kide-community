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

package com.davils.kide.engine.core.presentation.window.project.composable.notice

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.badge.badgeStyle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.Lucide

private const val MOST: Int = 99
private val WIDTH: Dp = 400.dp

@Composable
internal fun NoticeBell(controller: ProjectController) {
    val state by controller.state.collectAsState()
    var isOpen by remember { mutableStateOf(false) }
    val title = EngineTexts.notices.title.text()
    val label = title.takeIf { state.unread == 0 } ?: "$title (${state.unread})"
    LaunchedEffect(isOpen, state.unread) { if (isOpen && state.unread > 0) controller.readNotices() }
    Popover(
        expanded = isOpen,
        onExpandedChange = { isExpanded -> isOpen = isExpanded },
        trigger = {
            Box(contentAlignment = Alignment.TopEnd) {
                Button(
                    onClick = { isOpen = !isOpen },
                    modifier = Modifier.semantics { contentDescription = label },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconSm,
                ) { Icon(icon = Lucide.Bell, placement = IconPlacement.Inline) }
                UnreadBadge(state.unread)
            }
        },
        placement = Placement(align = Align.End),
        width = WIDTH,
    ) { NoticeList(controller = controller, onOpen = { isOpen = false }) }
}

@Composable
private fun UnreadBadge(count: Int) {
    if (count == 0) return
    val spacing = Theme.current.spacing
    val look = badgeStyle(BadgeVariant.Default)
    val small = look.copy(
        height = spacing(steps = 4f),
        horizontalPadding = spacing(steps = 1f),
        textStyle = look.textStyle.copy(fontSize = Theme.current.typography.scale.xs.fontSize),
    )
    Badge(modifier = Modifier.clearAndSetSemantics {}, style = small) { Text("${count.coerceAtMost(MOST)}") }
}
