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

import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import kotlinx.serialization.Serializable

@Serializable
private const val ID: String = "com.davils.kide.mail.settings.account"
private const val PATH: String = "plugins/com.davils.kide.mail/settings/account/{id}"

internal data class AccountRoute(val id: String = NEW) : Route {
    companion object {
        const val NEW: String = "new"
    }
}

internal fun accountDestination(
    create: (EntryContext<AccountRoute>) -> AccountController,
): Destination<AccountRoute, AccountController> = destination(id = ID, path = PATH) {
    val id = parameter(name = "id", type = ParameterTypes.Text)
    encode { route -> this[id] = route.id }
    decode { AccountRoute(get(id)) }
    title { _ -> MailTexts.account.title }
    controller { context -> create(context) }
    content { controller -> AccountPage(controller) }
}
