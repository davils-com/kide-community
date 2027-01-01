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

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.LoginCheck
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.controller.ControllerState

internal data class AccountState(
    val account: Account,
    val password: String = "",
    val check: LoginCheck? = null,
    val problem: Problem? = null,
    val isKnown: Boolean = false,
    val isBusy: Boolean = false,
    val isSaved: Boolean = false,
    val isRemoving: Boolean = false,
    val isRemoved: Boolean = false,
) : ControllerState {
    val isComplete: Boolean get() = account.isComplete && (isKnown || password.isNotEmpty())
    val isReady: Boolean get() = isComplete && !isBusy && !isRemoved

    override fun toString(): String = "AccountState(isKnown=$isKnown, isBusy=$isBusy, problem=${problem ?: "none"})"
}
