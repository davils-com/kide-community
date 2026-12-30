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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding.stage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.davils.kide.engine.core.presentation.composable.phoenix.EMBER
import com.davils.kide.engine.core.presentation.composable.phoenix.FLAME
import com.davils.kide.engine.core.presentation.composable.phoenix.ORCHID
import com.davils.kide.engine.core.presentation.composable.phoenix.VIOLET
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.art.swarm.SwarmArtStyle
import com.davils.kiro.ui.motion.art.swarm.swarmArtStyle
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val BEHIND_ALPHA: Float = 0.16f
private const val FAR_ALPHA: Float = 0.05f
private const val SWAY: Float = 9f

private val SYMBOL_SIZE = 11.sp
private val FLIGHT: Duration = 1_250.milliseconds
private val FAREWELL: Duration = 420.milliseconds
private val DAY_EMBER: Color = Color(color = 0xFFF08A1D)
private val DAY_ORCHID: Color = Color(color = 0xFFB04DFF)
private val NIGHT_COLORS: List<Color> = listOf(EMBER, FLAME, VIOLET, ORCHID)
private val DAY_COLORS: List<Color> = listOf(DAY_EMBER, FLAME, VIOLET, DAY_ORCHID)

@Composable
@ReadOnlyComposable
internal fun stageStyle(act: StageAct, isWide: Boolean, isLeaving: Boolean): SwarmArtStyle {
    val style = swarmArtStyle()
    val isNight = Theme.current.isDark || act == StageAct.Arrival
    return style.copy(
        textStyle = style.textStyle.copy(fontSize = SYMBOL_SIZE),
        colors = NIGHT_COLORS.takeIf { isNight } ?: DAY_COLORS,
        sway = SWAY,
        farAlpha = FAR_ALPHA.takeIf { isWide } ?: 0f,
        nearAlpha = style.nearAlpha.takeIf { isWide } ?: BEHIND_ALPHA,
        flight = FAREWELL.takeIf { isLeaving } ?: FLIGHT,
    )
}
