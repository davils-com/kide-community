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

package com.davils.kide.plugin.terminal.link

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TARGET: String = "https://a.example/x"

private const val LONGEST: Int = 2_048

private fun targetIn(text: String, column: Int = 6): String? {
    val terminal = Terminal(size = TerminalSize(columns = 80, rows = 2))
    terminal.feed(text.encodeToByteArray())
    return LinkFinder.at(terminal, TerminalPlace(line = 0, column = column))?.target
}

private fun marked(target: String): String = "\u001B]8;;$target\u001B\\click here\u001B]8;;\u001B\\"

class LinkFinderTest : FunSpec({
    test("finds an address without the signs of the sentence around it") {
        targetIn("see $TARGET.") shouldBe TARGET
        targetIn("see ($TARGET), or") shouldBe TARGET
        targetIn("see $TARGET(a)!") shouldBe "$TARGET(a)"
        targetIn("see '$TARGET'") shouldBe TARGET
        targetIn("see mailto:me@a.example") shouldBe "mailto:me@a.example"
        targetIn("no address here") shouldBe null
    }

    test("takes the target a program names, but only an address that is known to be safe") {
        targetIn(marked(TARGET)) shouldBe TARGET
        listOf("file:///etc/passwd", "javascript:alert(1)", "vscode://x", "a.example").forEach { target ->
            targetIn(marked(target)) shouldBe null
        }
    }

    test("knows few kinds of addresses and no long or unclean one") {
        LinkFinder.isKnown("HTTPS://a.example") shouldBe true
        LinkFinder.isKnown("https://a.example/\u0007") shouldBe false
        LinkFinder.isKnown(TARGET + "x".repeat(LONGEST)) shouldBe false
        LinkFinder.isKnown("") shouldBe false
    }
})
