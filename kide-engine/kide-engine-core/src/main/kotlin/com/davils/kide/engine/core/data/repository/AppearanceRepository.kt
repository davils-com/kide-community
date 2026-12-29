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

package com.davils.kide.engine.core.data.repository

import com.davils.kide.engine.core.data.mapper.displayOf
import com.davils.kide.engine.core.data.mapper.factorOf
import com.davils.kide.engine.core.data.mapper.textScaleOf
import com.davils.kide.engine.core.data.source.AppearanceSource
import com.davils.kide.engine.core.domain.model.appearance.Display
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class AppearanceRepository(private val source: AppearanceSource) {
    val changes: Flow<Display> = source.records.map(::displayOf)

    fun current(): Display = displayOf(source.current())

    suspend fun choose(size: FontSize): Boolean = source.writeTextScale(textScaleOf(size))

    suspend fun choose(scale: InterfaceScale): Boolean = source.writeInterfaceScale(factorOf(scale))
}
