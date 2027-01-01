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

package com.davils.kide.engine.core.data.service.draft

internal class DraftEdit(
    private val owner: Any,
    val name: String,
    val isFirst: Boolean,
    val save: suspend () -> Boolean,
    val forget: () -> Unit,
) {
    fun isFor(other: DraftEdit): Boolean = other.owner === owner && other.name == name
}
