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

package com.davils.kide.plugin.mail

import com.davils.kide.plugin.mail.app.MailDesk
import com.davils.kide.plugin.mail.app.MailFollower
import com.davils.kide.plugin.mail.app.module.mailServices
import com.davils.kide.plugin.mail.data.dto.account.MailSettings
import com.davils.kide.plugin.mail.data.dto.account.ReadingRecord
import com.davils.kide.plugin.mail.presentation.account.AccountController
import com.davils.kide.plugin.mail.presentation.account.accountDestination
import com.davils.kide.plugin.mail.presentation.accounts.AccountsController
import com.davils.kide.plugin.mail.presentation.accounts.AccountsRoute
import com.davils.kide.plugin.mail.presentation.accounts.accountsDestination
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.mailDestination
import com.davils.kide.plugin.mail.presentation.unread.UnreadPage
import com.davils.kide.plugin.mail.presentation.unread.UnreadRoute
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.settings.SettingsOption
import com.davils.kide.sdk.core.settings.topic.SettingsTopic
import com.davils.kide.sdk.core.settings.topic.topic
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val ICON: IconKey = IconKey("mail")

private val TOPIC: SettingsTopic = SettingsTopic(id = "com.davils.kide.mail", title = MailTexts.title, icon = ICON)

private val READINGS: List<SettingsOption<ReadingRecord>> = listOf(
    SettingsOption(value = ReadingRecord.Opened, label = MailTexts.settings.read.opened),
    SettingsOption(value = ReadingRecord.Delayed, label = MailTexts.settings.read.delayed),
    SettingsOption(value = ReadingRecord.Never, label = MailTexts.settings.read.never),
)

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal class MailPlugin : Plugin<MailDesk>({
    val desk = MailDesk()
    val settings = settings(
        defaults = MailSettings(),
        title = MailTexts.settings.title,
        icon = IconKey("sliders-horizontal"),
        topic = TOPIC,
    ) {
        val texts = MailTexts.settings
        toggle(MailSettings::isNotifying, label = texts.notices) { value -> copy(isNotifying = value) }
        toggle(MailSettings::isUnified, label = texts.unified) { value -> copy(isUnified = value) }
        toggle(MailSettings::isThreaded, label = MailTexts.filter.threads) { value -> copy(isThreaded = value) }
        choice(MailSettings::reading, label = texts.reading, options = READINGS) { value -> copy(reading = value) }
        toggle(MailSettings::isAdvancing, label = texts.advance) { value -> copy(isAdvancing = value) }
        toggle(MailSettings::isQuoting, label = texts.quote) { value -> copy(isQuoting = value) }
        toggle(MailSettings::isSigning, label = texts.sign) { value -> copy(isSigning = value) }
        toggle(MailSettings::isKeeping, label = texts.keep) { value -> copy(isKeeping = value) }
    }
    services { mailServices(settings) }
    start {
        desk.open(this)
        val follower = desk.find<MailFollower>()
        val _ = scope.launch { follower.follow(notices) }
        desk
    }
    stop { found -> found.close() }

    val mail = mailDestination {
        MailController(
            actions = desk.find(),
            composing = desk.find(),
            book = desk.find(),
            folding = desk.find(),
            preferring = desk.find(),
            openSettings = desk::openSettings,
        )
    }
    page(mail)
    page(
        accountDestination { context ->
            AccountController(
                id = context.route.id,
                actions = desk.find(),
                leave = { val _ = context.pages.navigate(AccountsRoute, SINGLE) },
            )
        },
    )
    val accounts = accountsDestination { context ->
        AccountsController(desk.find()) { route -> val _ = context.pages.navigate(route, SINGLE) }
    }
    page(accounts)
    menu(Menus.Settings) {
        topic(SettingsTopic.Plugins) { topic(TOPIC) { item(accounts, icon = IconKey("user")) } }
    }
    val _ = toolWindow(
        route = UnreadRoute,
        id = "unread",
        title = MailTexts.title,
        icon = ICON,
        place = ToolWindowPlace.Right,
        badge = { found ->
            val activity = found.find<MailActions>().activity(Unit)
            activity.changes.map { news -> Badge.Count(news.total).takeIf { news.total > 0 } }
        },
    ) { found -> UnreadPage(found.find<MailActions>()) }
    menu(Menus.Main) { item(mail, icon = ICON) }
    menuBar { into(MenuBarSection.ViewTools) { item(mail, icon = ICON) } }
})
