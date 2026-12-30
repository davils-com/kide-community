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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding.figure

import com.davils.kiro.ui.motion.art.swarm.SwarmPoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val HALF_TURN: Float = 180f

private fun isLandAt(longitude: Float, latitude: Float): Boolean {
    val east = longitude * PI.toFloat() / HALF_TURN
    val north = latitude * PI.toFloat() / HALF_TURN
    val point = SwarmPoint(x = sin(east) * cos(north), y = -sin(north), z = cos(east) * cos(north))
    return isLand(point = point, radius = 1f)
}

class LandMapTest : FunSpec({
    context("the map of the globe") {
        test("has land where people live") {
            isLandAt(longitude = 10f, latitude = 51f) shouldBe true
            isLandAt(longitude = -100f, latitude = 42f) shouldBe true
            isLandAt(longitude = -55f, latitude = -10f) shouldBe true
            isLandAt(longitude = 134f, latitude = -25f) shouldBe true
        }

        test("has water in the oceans") {
            isLandAt(longitude = -35f, latitude = 30f) shouldBe false
            isLandAt(longitude = -150f, latitude = 0f) shouldBe false
            isLandAt(longitude = 80f, latitude = -30f) shouldBe false
        }
    }
})
