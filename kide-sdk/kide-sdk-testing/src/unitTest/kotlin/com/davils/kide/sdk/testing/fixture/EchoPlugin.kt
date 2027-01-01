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

package com.davils.kide.sdk.testing.fixture

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.map

private val Shout: ShortcutAction = shortcutAction(id = "com.davils.echo.shout", title = "Shout")

internal class EchoPlugin(isBroken: Boolean = false, isTalkative: Boolean = false) : Plugin<Echo>({
    val settings = settings(definition = echoConfiguration, defaults = EchoSettings(), title = Message.of("Echo")) {
        text(EchoSettings::phrase, label = Message.of("Word")) { value -> copy(phrase = value) }
    }
    val memory = state(echoMemory)
    start {
        check(!isBroken) { "broken" }
        Echo(
            projects = projects,
            files = files,
            note = data.resolve("word.txt"),
            config = settings.get(),
            notices = notices,
            memory = memory,
        )
    }
    projectTemplate(id = "echo", title = Message.of("Echo")) { echo ->
        text(path = "words/$name.txt", text = echo.word)
    }
    val page = page(EchoRoute, id = "echo", title = Message.of("Echo")) { _ -> }
    menuBar {
        into(MenuBarSection.ViewTools) {
            item(page, badge = { echo -> echo.counted.map { count -> Badge.Count(count) } })
            command(Shout)
        }
        menu(id = "echo", title = Message.of("Echo")) {
            action(id = "speak", title = Message.of("Speak")) { echo -> echo.speak() }
            separator()
            toggle(
                id = "loud",
                title = Message.of("Loud"),
                isOn = { echo -> echo.counted.map { count -> count > 0 } },
                needsProject = false,
            ) { echo, isOn -> if (isOn) echo.speak() }
        }
    }
    val _ = toolWindow(
        route = EchoToolRoute,
        id = "spoken",
        title = Message.of("Spoken"),
        icon = IconKey("activity"),
        place = ToolWindowPlace.Bottom,
        badge = { echo -> echo.counted.map { count -> Badge.Count(count) } },
        actions = { echo -> BasicText(text = "Speak up", modifier = Modifier.clickable(onClick = echo::speak)) },
    ) { echo -> BasicText("${echo.counted.collectAsState().value} so far") }
    tray { echo ->
        item(label = "Speak", onClick = echo::speak)
        if (isTalkative) {
            item(label = "Spoken ${echo.spoken} times", onClick = {}, enabled = false)
            item(label = "Speak later", onClick = { session.launch { echo.speak() } })
            show("Show")
            quit("Quit")
        }
    }
})
