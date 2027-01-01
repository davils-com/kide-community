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

package com.davils.kide.engine.core.data.source

import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kiro.application.core.data.DataSource
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.ui.core.scheme.ColorScheme

internal interface ThemeSource : DataSource {
    val records: LiveValue<List<ThemeRecord>>

    fun freeId(name: String): String

    suspend fun write(id: String, scheme: ColorScheme): Boolean

    suspend fun remove(id: String): Boolean

    suspend fun textOf(scheme: ColorScheme): String?

    suspend fun read(text: String, name: String): ThemeText
}
