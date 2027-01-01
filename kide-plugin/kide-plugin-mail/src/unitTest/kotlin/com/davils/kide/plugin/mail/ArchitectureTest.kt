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

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kiro.application.testing.architecture.ArchitectureCheck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ROOT: String = "com.davils.kide.plugin.mail"

private val OUTSIDE: Set<String> = setOf("", "texts")

class ArchitectureTest : FunSpec({
    context("the layers of the plugin") {
        test("hold only their types and know only what they may") {
            val check = ArchitectureCheck(root = ROOT, anchor = Account::class, outside = OUTSIDE, writers = emptySet())
            check.violations() shouldBe emptyList()
        }
    }
})
