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

package com.davils.kide.engine.core.domain.model.product

import com.davils.kiro.application.core.domain.DomainModel

internal data class ProductDetails(
    val name: String,
    val version: String,
    val java: String,
    val system: String,
) : DomainModel {
    val summary: String get() = listOf("$name $version", java, system).joinToString(separator = "\n")
}
