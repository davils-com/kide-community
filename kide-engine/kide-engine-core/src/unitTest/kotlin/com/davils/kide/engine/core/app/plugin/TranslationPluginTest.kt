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

package com.davils.kide.engine.core.app.plugin

import com.davils.kide.engine.core.fixture.portable
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.process.jvm
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.testing.testApplication
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.knot.testing.RecordingShutdownRuntime
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import java.io.File

private val FRENCH: LanguageTag = LanguageTag.of("fr")

private suspend fun translated(root: File, block: suspend (Translator) -> Unit) {
    scoped { scope ->
        val application = testApplication(scope) {
            kaddon {
                enginePlugins(process = { jvm(RecordingShutdownRuntime()) }, files = { portable(root) })
            }
        }
        application.start().failureOrNull() shouldBe null
        val addons = application.host.addons
        block(addons.find(Translation).shouldNotBeNull())
        application.stop().isClean shouldBe true
    }
}

class TranslationPluginTest : FunSpec({
    context("the language of the engine") {
        test("is one of every language, drafts among them") {
            translated(tempdir()) { translator -> translator.choices shouldBe EngineLanguages.all }
        }

        test("is kept for the next start once the user chose it") {
            val root = tempdir()
            translated(root) { translator ->
                translator.choose(LanguageChoice(language = FRENCH)) shouldBe true
                val _ = translator.formats.first { formats -> formats.language.tag == FRENCH }
            }
            translated(root) { translator ->
                val formats = translator.formats.first { formats -> formats.language.tag == FRENCH }
                EngineTexts.step.window.text(formats) shouldBe "Ouverture de la fenêtre"
                val choice = translator.choice.value
                choice.language shouldBe FRENCH
            }
        }
    }
})
