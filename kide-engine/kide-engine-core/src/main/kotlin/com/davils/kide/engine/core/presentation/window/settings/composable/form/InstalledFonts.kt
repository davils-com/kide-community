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

package com.davils.kide.engine.core.presentation.window.settings.composable.form

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle

private const val HIDDEN: String = "."

internal object InstalledFonts {
    suspend fun names(isFixedWidth: Boolean, dispatcher: CoroutineDispatcher = Dispatchers.IO): List<String> =
        withContext(dispatcher) {
            val manager = FontMgr.default
            val all = List(manager.familiesCount, manager::getFamilyName)
            val shown = all.filterNot { name -> name.isBlank() || name.startsWith(HIDDEN) }
            val fitting = shown.filter { name -> !isFixedWidth || manager.isFixedWidth(name) }
            fitting.distinct().sortedWith(String.CASE_INSENSITIVE_ORDER)
        }

    private fun FontMgr.isFixedWidth(name: String): Boolean =
        matchFamilyStyle(name, FontStyle.NORMAL)?.use { face -> face.isFixedPitch } == true
}
