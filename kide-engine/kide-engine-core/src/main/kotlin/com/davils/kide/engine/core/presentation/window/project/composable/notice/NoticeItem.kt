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

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.domain.model.notice.ShownNotice
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.presentation.composable.ageOf
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemActions
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.LocalIconStyle
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.TriangleExclamationPoint
import com.davils.kiro.ui.icons.lucide.X
import kotlin.time.Instant

@Composable
internal fun NoticeItem(notice: ShownNotice, now: Instant, controller: ProjectController, onOpen: () -> Unit) {
    val texts = EngineTexts.notices
    val title = notice.title.text()
    val open = {
        controller.open(notice)
        onOpen()
    }
    Item {
        ItemMedia { LevelIcon(notice.level) }
        ItemContent {
            Text(text = title, style = style.titleStyle)
            notice.text?.let { text -> Text(text = text.text(), style = style.descriptionStyle) }
            Text(
                text = "${notice.source ?: Product.NAME} · ${ageOf(opened = notice.shown, now = now)}",
                style = style.descriptionStyle,
                color = style.descriptionColor,
            )
            if (notice.route != null) {
                Button(onClick = open, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                    Text(texts.open.text())
                }
            }
        }
        ItemActions {
            Button(onClick = { controller.remove(notice) }, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm) {
                Icon(icon = Lucide.X, contentDescription = texts.remove(title).text())
            }
        }
    }
}

@Composable
private fun LevelIcon(level: NoticeLevel) {
    val texts = EngineTexts.notices.level
    val status = Theme.current.colors.status
    val [icon, name, colors] = when (level) {
        NoticeLevel.Info -> Triple(Lucide.Info, texts.info, status.info)
        NoticeLevel.Warning -> Triple(Lucide.TriangleExclamationPoint, texts.warning, status.warning)
        NoticeLevel.Error -> Triple(Lucide.CircleX, texts.error, status.critical)
    }
    Icon(
        icon = icon,
        contentDescription = name.text(),
        style = LocalIconStyle.current.copy(color = colors.content),
    )
}
