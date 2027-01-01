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

package com.davils.kide.engine.core.data.mock

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.source.AppearanceSource
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class AppearanceMock(
    record: AppearanceRecord = AppearanceRecord(textScale = 1f, interfaceScale = 1f),
    private val isWritable: Boolean = true,
) : AppearanceSource,
    Mock {
    private val kept: MutableStateFlow<AppearanceRecord> = MutableStateFlow(record)

    override val records: LiveValue<AppearanceRecord> = kept.asLiveValue()

    override suspend fun writeMode(mode: ColorMode): Boolean = write { record -> record.copy(mode = mode) }

    override suspend fun writeTextScale(scale: Float): Boolean = write { record -> record.copy(textScale = scale) }

    override suspend fun writeInterfaceScale(scale: Float): Boolean =
        write { record -> record.copy(interfaceScale = scale) }

    override suspend fun writeTheme(isDark: Boolean, id: String?): Boolean = write { record ->
        when (isDark) {
            true -> record.copy(darkTheme = id)
            false -> record.copy(lightTheme = id)
        }
    }

    private fun write(change: (AppearanceRecord) -> AppearanceRecord): Boolean {
        if (isWritable) kept.update(change)
        return isWritable
    }
}
