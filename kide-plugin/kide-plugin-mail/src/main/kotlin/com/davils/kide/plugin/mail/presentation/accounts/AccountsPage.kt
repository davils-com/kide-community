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

package com.davils.kide.plugin.mail.presentation.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus

@Composable
internal fun AccountsPage(controller: AccountsController) {
    val state by controller.state.collectAsState()
    Box(modifier = Modifier.fillMaxSize()) {
        ScrollArea(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProblemAlert(state.problem)
                if (state.accounts.isEmpty()) Text(MailTexts.welcome.text())
                if (state.accounts.isNotEmpty()) AccountTable(state, controller)
            }
        }
        Button(
            onClick = controller::add,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp).shadow(8.dp, RoundedCornerShape(8.dp)),
        ) {
            Icon(Lucide.Plus, contentDescription = null)
            Text(MailTexts.addAccount.text())
        }
    }
}
