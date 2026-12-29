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

import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.translation.core.message.Message

internal class EchoPlugin(isBroken: Boolean = false, isTalkative: Boolean = false) : Plugin<Echo>({
    val settings = settings(defaults = EchoSettings(), title = Message.of("Echo")) {
        text(EchoSettings::word, label = Message.of("Word")) { value -> copy(word = value) }
    }
    start {
        check(!isBroken) { "broken" }
        Echo(projects = projects, files = files, note = data.resolve("word.txt"), config = settings.get())
    }
    projectTemplate(id = "echo", title = Message.of("Echo")) { echo ->
        text(path = "words/$name.txt", text = echo.word)
    }
    val _ = page(EchoRoute, id = "echo", title = Message.of("Echo")) { _ -> }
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
