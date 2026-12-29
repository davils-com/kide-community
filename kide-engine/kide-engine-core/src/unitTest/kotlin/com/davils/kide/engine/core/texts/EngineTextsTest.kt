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

package com.davils.kide.engine.core.texts

import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.message.Message
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private val DRAFTS: List<String> = listOf("ar", "es", "fr", "it", "nl", "pl", "tr")

private val steps: List<Message> = listOf(
    EngineTexts.step.log,
    EngineTexts.step.shutdown,
    EngineTexts.step.settings,
    EngineTexts.step.language,
    EngineTexts.step.window,
)

private fun tagsOf(languages: List<Language>): List<String> = languages.map { language -> "${language.tag}" }

private fun Message.shownIn(language: Language): String = text(Formats(language = language, isDraftAllowed = true))

class EngineTextsTest : FunSpec({
    context("the languages of the engine") {
        test("are those of Kiro, written in English") {
            "${EngineLanguages.source.tag}" shouldBe "en"
            tagsOf(EngineLanguages.all) shouldContainExactlyInAnyOrder DRAFTS + listOf("de", "en")
        }

        test("are drafts until somebody who speaks them reviewed them") {
            val drafts = EngineLanguages.all.filter { language -> language.isDraft }
            tagsOf(drafts) shouldContainExactlyInAnyOrder DRAFTS
        }
    }

    context("the texts of the engine") {
        val source = EngineLanguages.source
        val translated = EngineLanguages.all - source

        test("have words of their own for every step in every language") {
            val missing = translated.flatMap { language ->
                val untranslated = steps.filter { step -> step.shownIn(language) == step.shownIn(source) }
                untranslated.map { step -> "${language.tag} ${step.id}" }
            }
            missing shouldBe emptyList()
        }

        test("name the year and the vendor of the copyright in every language") {
            val copyright = EngineTexts.splash.copyright(year = Product.COPYRIGHT_YEAR, vendor = Product.VENDOR)
            copyright.shownIn(source) shouldBe "Copyright © 2026 Davils"
            translated.forEach { language ->
                val text = copyright.shownIn(language)
                text shouldContain "©"
                text shouldContain Product.COPYRIGHT_YEAR
                text shouldContain Product.VENDOR
            }
        }
    }
})
