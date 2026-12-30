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

package com.davils.kide.engine.core.presentation.window.settings.composable

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.outlet.leaveDialogStyle
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun DiscardDialog(request: LeaveRequest?, confirmation: LeaveConfirmation) {
    val texts = EngineTexts.settings.draft.question
    val title = texts.title.text()
    val description = texts.description.text()
    LeaveDialog(
        request = request,
        onLeave = confirmation::confirm,
        onStay = confirmation::cancel,
        title = { _ -> title },
        description = { _ -> description },
        style = leaveDialogStyle().copy(leaveLabel = texts.discard.text(), stayLabel = texts.stay.text()),
    )
}
