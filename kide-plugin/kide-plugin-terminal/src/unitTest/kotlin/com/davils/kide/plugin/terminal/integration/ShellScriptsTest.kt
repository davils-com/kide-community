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

package com.davils.kide.plugin.terminal.integration

import com.davils.kide.plugin.terminal.TerminalPlugin
import com.davils.kide.plugin.terminal.fixture.FakeStarter
import com.davils.kide.plugin.terminal.fixture.hostOf
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.testing.testPlugin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File

private val FILES: List<String> = listOf(
    "zsh/.zshenv",
    "zsh/kide.zsh",
    "bash/kide.bash",
    "fish/vendor_conf.d/kide.fish",
    "powershell/kide.ps1",
    "elvish/kide.elv",
)

class ShellScriptsTest : FunSpec({
    context("the files of the integration") {
        test("lie in the folder of the plugin, where a shell finds them") {
            testPlugin(TerminalPlugin(hostOf(FakeStarter()))) {
                val scripts = services.service<ShellScripts>()
                val folder = scripts.folder().shouldNotBeNull()
                FILES.forEach { name ->
                    val text = File(folder, name).readText()
                    text.lowercase() shouldContain "kide"
                }
                scripts.folder() shouldBe folder
            }
        }
    }
})
