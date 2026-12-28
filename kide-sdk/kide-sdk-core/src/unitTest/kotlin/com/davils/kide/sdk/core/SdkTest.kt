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

package com.davils.kide.sdk.core

import com.davils.kore.core.version.SemanticVersion
import com.davils.kore.core.version.SemanticVersionRange
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SdkTest : FunSpec({
    context("the version of the SDK") {
        test("is the version of the release, without a suffix of a snapshot") {
            Sdk.version shouldBe SemanticVersion.parse("${Sdk.version.major}.${Sdk.version.minor}.${Sdk.version.patch}")
        }

        test("fits the range a plugin of its major version declares") {
            val range = SemanticVersionRange.parse("^${Sdk.version.major}.${Sdk.version.minor}")
            range.contains(Sdk.version) shouldBe true
        }
    }
})
