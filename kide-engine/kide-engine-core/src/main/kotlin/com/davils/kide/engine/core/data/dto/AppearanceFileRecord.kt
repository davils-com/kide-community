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

package com.davils.kide.engine.core.data.dto

import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.appearance.ContrastMode
import com.davils.kiro.application.addon.navigation.appearance.MotionMode
import com.davils.kiro.application.core.data.DataTransferObject
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("com.davils.kiro.application.addon.navigation.config.AppearanceSettings")
internal data class AppearanceFileRecord(
    val mode: Mode = Mode.System,
    val textScale: Float = 1f,
    val interfaceScale: Float = 1f,
    val contrast: Contrast = Contrast.System,
    val motion: Motion = Motion.System,
    val lightTheme: String? = null,
    val darkTheme: String? = null,
    @SerialName("ownThemes")
    val areOwnThemesAllowed: Boolean = true,
) : DataTransferObject {
    fun toAppearance(): Appearance = Appearance(
        mode = mode.color,
        textScale = textScale,
        interfaceScale = interfaceScale,
        contrast = contrast.mode,
        motion = motion.mode,
        lightTheme = lightTheme,
        darkTheme = darkTheme,
        areOwnThemesAllowed = areOwnThemesAllowed,
    )

    @Serializable
    enum class Mode(val color: ColorMode) {
        @SerialName("system")
        System(ColorMode.System),

        @SerialName("light")
        Light(ColorMode.Light),

        @SerialName("dark")
        Dark(ColorMode.Dark),
    }

    @Serializable
    enum class Contrast(val mode: ContrastMode) {
        @SerialName("system")
        System(ContrastMode.System),

        @SerialName("standard")
        Standard(ContrastMode.Standard),

        @SerialName("high")
        High(ContrastMode.High),
    }

    @Serializable
    enum class Motion(val mode: MotionMode) {
        @SerialName("system")
        System(MotionMode.System),

        @SerialName("reduced")
        Reduced(MotionMode.Reduced),

        @SerialName("full")
        Full(MotionMode.Full),
    }

    companion object {
        fun of(appearance: Appearance): AppearanceFileRecord = AppearanceFileRecord(
            mode = Mode.entries.first { mode -> mode.color == appearance.mode },
            textScale = appearance.textScale,
            interfaceScale = appearance.interfaceScale,
            contrast = Contrast.entries.first { contrast -> contrast.mode == appearance.contrast },
            motion = Motion.entries.first { motion -> motion.mode == appearance.motion },
            lightTheme = appearance.lightTheme,
            darkTheme = appearance.darkTheme,
            areOwnThemesAllowed = appearance.areOwnThemesAllowed,
        )
    }
}
