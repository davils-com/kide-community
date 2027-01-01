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

package com.davils.kide.engine.core.app

import com.davils.kiro.application.core.kontext.Profiles
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val MOCK: String = "--mock"

class EngineOptionsTest : FunSpec({
    context("the arguments of the start") {
        test("name the safe mode and unsigned plugins, and nothing else by accident") {
            EngineOptions.of(listOf("--safe-mode")) shouldBe EngineOptions(isSafeMode = true)
            EngineOptions.of(listOf("--allow-unsigned-plugins")) shouldBe EngineOptions(isUnsignedAllowed = true)
            EngineOptions.of(listOf("--allow-unsigned", "safe-mode")) shouldBe EngineOptions()
        }

        test("choose sample data, with a name and folders of its own") {
            val options = EngineOptions.of(arguments = listOf(MOCK), isRelease = false)
            options.profile shouldBe Profiles.MOCK
            options.application shouldBe "kide-mock"
            options.edition shouldBe "Community · Mock"
        }

        test("leave everything as it is without any") {
            val options = EngineOptions.of(emptyList())
            options.profile shouldBe Profiles.LIVE
            options.application shouldBe "kide"
            options.edition shouldBe "Community"
        }

        test("cannot choose sample data in a release") {
            val failure = shouldThrow<IllegalArgumentException> {
                EngineOptions.of(arguments = listOf(MOCK), isRelease = true)
            }
            failure.message.orEmpty() shouldContain MOCK
        }
    }
})
