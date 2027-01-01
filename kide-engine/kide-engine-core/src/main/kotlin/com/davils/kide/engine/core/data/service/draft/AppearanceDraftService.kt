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

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.source.AppearanceSource
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue

private const val MODE: String = "mode"

private const val TEXT_SCALE: String = "textScale"

private const val INTERFACE_SCALE: String = "interfaceScale"

private const val LIGHT_THEME: String = "lightTheme"

private const val DARK_THEME: String = "darkTheme"

internal class AppearanceDraftService(private val source: AppearanceSource, draft: DraftService) :
    AppearanceSource,
    Service {
    private val drafted: DraftedRecords<AppearanceRecord> = DraftedRecords(stored = source.records, draft = draft)

    override val records: LiveValue<AppearanceRecord> = drafted.records

    override suspend fun writeMode(mode: ColorMode): Boolean =
        drafted.write(name = MODE, save = { source.writeMode(mode) }) { record -> record.copy(mode = mode) }

    override suspend fun writeTextScale(scale: Float): Boolean =
        drafted.write(name = TEXT_SCALE, save = { source.writeTextScale(scale) }) { record ->
            record.copy(textScale = scale)
        }

    override suspend fun writeInterfaceScale(scale: Float): Boolean =
        drafted.write(name = INTERFACE_SCALE, save = { source.writeInterfaceScale(scale) }) { record ->
            record.copy(interfaceScale = scale)
        }

    override suspend fun writeTheme(isDark: Boolean, id: String?): Boolean {
        val save: suspend () -> Boolean = { source.writeTheme(isDark = isDark, id = id) }
        return when (isDark) {
            true -> drafted.write(name = DARK_THEME, save = save) { record -> record.copy(darkTheme = id) }
            false -> drafted.write(name = LIGHT_THEME, save = save) { record -> record.copy(lightTheme = id) }
        }
    }
}
