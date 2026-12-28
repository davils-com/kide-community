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

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import kotlinx.coroutines.flow.Flow

internal interface AppearanceSource {
    val records: Flow<AppearanceRecord>

    fun current(): AppearanceRecord

    suspend fun writeTextScale(scale: Float): Boolean

    suspend fun writeInterfaceScale(scale: Float): Boolean
}
