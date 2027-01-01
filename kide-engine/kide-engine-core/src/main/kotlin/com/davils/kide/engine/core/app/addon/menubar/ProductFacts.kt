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

package com.davils.kide.engine.core.app.addon.menubar

import com.davils.kide.engine.core.RELEASE
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.domain.model.product.ProductDetails

private fun factOf(vararg names: String): String {
    val values = names.mapNotNull(System::getProperty)
    return values.joinToString(separator = " ")
}

internal fun productFacts(edition: String = Product.edition.label): ProductDetails = ProductDetails(
    name = "${Product.NAME} $edition",
    version = RELEASE,
    java = factOf("java.vm.name", "java.runtime.version"),
    system = factOf("os.name", "os.version", "os.arch"),
)
