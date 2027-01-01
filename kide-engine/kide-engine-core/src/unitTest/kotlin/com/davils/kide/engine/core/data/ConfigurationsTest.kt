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

package com.davils.kide.engine.core.data

import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kiro.application.testing.configuration.ConfigurationContract
import com.davils.kiro.application.testing.configuration.definitionsBelow
import io.kotest.core.spec.style.FunSpec

class ConfigurationsTest : FunSpec({
    test("no file a released Kide wrote is lost to a later one") {
        val definitions = definitionsBelow(root = "com.davils.kide.engine.core", anchor = Product::class)
        ConfigurationContract(definitions).verify()
    }
})
