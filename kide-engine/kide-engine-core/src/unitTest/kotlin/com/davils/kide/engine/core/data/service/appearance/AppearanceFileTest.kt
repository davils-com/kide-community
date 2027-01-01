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

package com.davils.kide.engine.core.data.service.appearance

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kide.engine.core.data.dto.AppearanceFileRecord
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.appearance.ContrastMode
import com.davils.kiro.application.addon.navigation.appearance.MotionMode
import com.davils.kiro.application.core.Application
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val FILE: String = "appearance.yaml"

private const val DARK: String = "mode: dark"

private const val NIGHT: String = "night"

private const val CHANGED: String = """
mode: light
interfaceScale: 1.25
contrast: high
motion: reduced
"""

private const val OLD: String = "\$version: 1\nmode: dark\ninterfaceScale: 1.25"

private val PATIENCE: Duration = 20.seconds

private val Application.appearance: AppearanceState
    get() {
        val router = checkNotNull(host.addons.find(Navigation)) { "The engine shows nothing" }
        return router.appearance
    }

private suspend fun rootWith(root: File, text: String): File {
    running(root) { _ -> }
    root.configFile(FILE).writeText(text)
    return root
}

class AppearanceFileTest : FunSpec({
    context("the file of the appearance") {
        test("is written, kept for the next start and followed") {
            val root = tempdir()
            running(root) { application ->
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Dark) } shouldBe true
            }
            root.configFile(FILE).readText() shouldContain DARK
            running(root) { application ->
                application.appearance.value.value.mode shouldBe ColorMode.Dark
                application.appearance.settled.value shouldBe true
                root.configFile(FILE).writeText(CHANGED)
                eventually(PATIENCE) {
                    application.appearance.value.value shouldBe Appearance(
                        mode = ColorMode.Light,
                        interfaceScale = 1.25f,
                        contrast = ContrastMode.High,
                        motion = MotionMode.Reduced,
                    )
                }
            }
        }

        test("leaves the defaults while it is broken, and stays as it is") {
            listOf("mode: [\n", "textScale: 9", "interfaceScale: 9", "lightTheme: ../day", "ink: red").forEach { text ->
                val root = rootWith(tempdir(), text)
                running(root) { application ->
                    application.appearance.value.value shouldBe Appearance()
                    application.host.health().status shouldBe HealthStatus.Degraded
                    application.appearance.change { shown -> shown.copy(mode = ColorMode.Dark) } shouldBe false
                }
                root.configFile(FILE).readText() shouldBe text
            }
        }

        test("of version 1 keeps what it says and is written anew with the first change") {
            val root = rootWith(tempdir(), OLD)
            running(root) { application ->
                application.appearance.value.value shouldBe Appearance(mode = ColorMode.Dark, interfaceScale = 1.25f)
                application.appearance.change { shown -> shown.copy(darkTheme = NIGHT) } shouldBe true
            }
            val text = root.configFile(FILE).readText()
            text shouldContain "version: 2"
            text shouldContain "darkTheme: $NIGHT"
            text shouldContain "interfaceScale: 1.25"
        }
    }

    context("the policy of an administrator") {
        test("cannot be changed, and everything else can") {
            val policy = "mode: dark\ninterfaceScale: 1.5\ncontrast: high"
            val shared = tempdir().enforcing(name = FILE, text = policy)
            running(root = tempdir(), shared = shared) { application ->
                application.appearance.enforcement.value shouldBe AppearanceEnforcement(
                    isModeEnforced = true,
                    isInterfaceScaleEnforced = true,
                    isContrastEnforced = true,
                )
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Light) } shouldBe false
                application.appearance.change { shown -> shown.copy(interfaceScale = 1f) } shouldBe false
                application.appearance.value.value.mode shouldBe ColorMode.Dark
                application.appearance.change { shown -> shown.copy(motion = MotionMode.Reduced) } shouldBe true
            }
        }

        test("is followed while Kide runs") {
            val shared = tempdir().enforcing(name = FILE, text = DARK)
            val policy = shared.resolve("policy").resolve(FILE)
            running(root = tempdir(), shared = shared) { application ->
                application.appearance.change { shown -> shown.copy(contrast = ContrastMode.High) } shouldBe true
                policy.writeText("mode: dark\ncontrast: high")
                val both = AppearanceEnforcement(isModeEnforced = true, isContrastEnforced = true)
                eventually(PATIENCE) { application.appearance.enforcement.value shouldBe both }
                policy.writeText(DARK)
                val one = AppearanceEnforcement(isModeEnforced = true)
                eventually(PATIENCE) { application.appearance.enforcement.value shouldBe one }
            }
        }
    }

    test("every choice leads to its file and back") {
        ColorMode.entries.forEach { mode -> shouldReturn(Appearance(mode = mode)) }
        ContrastMode.entries.forEach { contrast -> shouldReturn(Appearance(contrast = contrast)) }
        MotionMode.entries.forEach { motion -> shouldReturn(Appearance(motion = motion)) }
        shouldReturn(Appearance(lightTheme = "day", darkTheme = NIGHT, areOwnThemesAllowed = false))
    }
})

private fun shouldReturn(appearance: Appearance) {
    val record = AppearanceFileRecord.of(appearance)
    record.toAppearance() shouldBe appearance
}
