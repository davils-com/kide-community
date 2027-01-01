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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.NightRecord
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.core.Application
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain as shouldHold

private const val OTHER: String = "other"

private fun Application.themes(): ThemeService {
    val addons = host.addons
    val router = addons.find(Navigation).shouldNotBeNull()
    return ThemeService(router.themes)
}

class ThemeServiceTest : FunSpec({
    context("the themes of the user") {
        test("lie in a file each and are there after the next start") {
            val root = tempdir()
            running(root) { application ->
                val themes = application.themes()
                themes.freeId("Night") shouldBe NightRecord.id
                themes.write(id = NightRecord.id, scheme = Night) shouldBe true
            }
            val file = root.configFile("themes").resolve("night.yaml")
            file.readText() shouldHold "accent: \"#00ffff\""
            running(root) { application ->
                val themes = application.themes()
                themes.records.current() shouldContain NightRecord
                themes.remove(NightRecord.id) shouldBe true
                themes.records.current() shouldNotContain NightRecord
            }
        }

        test("lead to their text and back") {
            running(tempdir()) { application ->
                val themes = application.themes()
                val text = themes.textOf(Night).shouldNotBeNull()
                themes.read(text = text, name = OTHER) shouldBe ThemeText.Read(Night)
                themes.read(text = "colors: cyan", name = OTHER) shouldBe ThemeText.Invalid
                themes.read(text = "\$version: 99", name = OTHER) shouldBe ThemeText.Newer
            }
        }
    }
})
