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

package com.davils.kide.engine.core.data.service.window

import com.davils.kide.engine.core.data.dto.window.WindowSizeRecord
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.application.addon.navigation.window.WindowStore

private val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT

internal class SizeStore(
    private val read: suspend () -> WindowSizeRecord?,
    private val write: suspend (WindowSizeRecord) -> Boolean,
) : WindowStore {
    override suspend fun load(): WindowGeometry? {
        val size = read()
        val width = size?.width?.takeIf { found -> found in SIZES }
        val height = size?.height?.takeIf { found -> found in SIZES }
        if (width == null || height == null) return null
        val mode = WindowMode.Maximized.takeIf { size.isMaximized } ?: WindowMode.Floating
        return WindowGeometry(x = 0, y = 0, width = width, height = height, mode = mode)
    }

    override suspend fun save(geometry: WindowGeometry) {
        val isMaximized = geometry.mode == WindowMode.Maximized
        val size = WindowSizeRecord(width = geometry.width, height = geometry.height, isMaximized = isMaximized)
        check(write(size)) { "The size of the window could not be kept" }
    }
}
