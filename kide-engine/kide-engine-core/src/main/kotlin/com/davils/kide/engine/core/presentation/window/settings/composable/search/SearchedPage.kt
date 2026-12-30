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

package com.davils.kide.engine.core.presentation.window.settings.composable.search

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.davils.kiro.translation.core.message.Message

internal data class SearchedPage(
    val shown: Set<Message>? = null,
    val target: Message? = null,
    val onArrive: () -> Unit = {},
) {
    val isWhole: Boolean get() = shown == null
}

internal fun SearchedPage.shows(label: Message): Boolean = shown == null || label in shown

internal val LocalSearchedPage: ProvidableCompositionLocal<SearchedPage> = staticCompositionLocalOf { SearchedPage() }

@Composable
internal fun rememberArrival(label: Message): Modifier {
    val page = LocalSearchedPage.current
    val view = remember { BringIntoViewRequester() }
    val focus = remember { FocusRequester() }
    LaunchedEffect(page.target) {
        if (page.target == label) {
            view.bringIntoView()
            val _ = focus.requestFocus()
            page.onArrive()
        }
    }
    return Modifier.bringIntoViewRequester(view).focusRequester(focus).focusGroup()
}
