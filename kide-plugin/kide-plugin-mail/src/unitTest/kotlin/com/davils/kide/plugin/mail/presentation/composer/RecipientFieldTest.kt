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

package com.davils.kide.plugin.mail.presentation.composer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.entry
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.showing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val BOB: Person = Person(address = "bob@example.com", name = "Bob")
private val EVE: Person = Person(address = "eve@example.com", name = "Lovelace, Eve")

@Composable
private fun Field(text: String, contacts: List<Person>, onTextChange: (String) -> Unit) {
    RecipientField(text = text, onTextChange = onTextChange, contacts = contacts, isEnabled = true)
}

@OptIn(ExperimentalTestApi::class)
class RecipientFieldTest : FunSpec({
    context("the field for recipients") {
        test("completes a contact by its name or its address") {
            var text by mutableStateOf("")
            showing(page = { Field(text, listOf(BOB, EVE)) { text = it } }) {
                entry(0).performTextInput("love")
                press(EVE.written)
                text shouldBe Recipients.textOf(listOf(EVE))
                entry(0).performTextInput("bob@")
                await(BOB.written)
                entry(0).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                text shouldBe Recipients.textOf(listOf(EVE, BOB))
            }
        }

        test("takes an address that is no contact, and gives up the last one") {
            var text by mutableStateOf("")
            showing(page = { Field(text, listOf(BOB)) { text = it } }) {
                entry(0).performTextInput("dan@example.com")
                entry(0).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                text shouldBe "dan@example.com, "
                entry(0).performKeyInput { pressKey(Key.Backspace) }
                waitForIdle()
                text shouldBe ""
            }
        }
    }
})
