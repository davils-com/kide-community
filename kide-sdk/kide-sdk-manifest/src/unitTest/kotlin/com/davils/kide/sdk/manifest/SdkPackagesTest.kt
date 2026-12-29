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

package com.davils.kide.sdk.manifest

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain

class SdkPackagesTest : FunSpec({
    context("the shared packages") {
        test("hold what a plugin and Kide exchange") {
            val exchanged = listOf("androidx.compose", "com.davils.kide.sdk", "com.davils.kiro", "org.slf4j")
            SdkPackages.ALL shouldContainAll exchanged
        }

        test("never hold those of the engine") {
            SdkPackages.ALL shouldNotContain "com.davils.kide"
            SdkPackages.ALL shouldNotContain "com.davils.kide.engine"
        }
    }
})
