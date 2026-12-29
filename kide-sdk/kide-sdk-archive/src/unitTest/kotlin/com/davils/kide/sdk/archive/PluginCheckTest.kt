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

package com.davils.kide.sdk.archive

import com.davils.kide.sdk.archive.fixture.PLUGIN
import com.davils.kide.sdk.archive.fixture.jar
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File

private const val ICON: String = "META-INF/kide/icon.svg"
private const val VERSION: String = "1.0.0"
private const val YAML: String = "META-INF/kide/plugin.yaml"

private fun File.problems(entries: Map<String, String>, version: String? = VERSION): List<String> =
    problemsIn(archive = jar(name = "ping.jar", entries = entries), projectVersion = version)

private fun File.refusal(entries: Map<String, String>, version: String? = VERSION): String =
    problems(entries = entries, version = version).joinToString(separator = "\n")

private fun described(old: String, new: String): Map<String, String> =
    PLUGIN + (YAML to PLUGIN.getValue(YAML).replace(oldValue = old, newValue = new))

class PluginCheckTest : FunSpec({
    context("an archive") {
        test("passes when Kide takes it, also for a project without a version") {
            tempdir().problems(PLUGIN) shouldBe emptyList()
            tempdir().problems(entries = PLUGIN, version = null) shouldBe emptyList()
            tempdir().problems(PLUGIN - ICON) shouldBe emptyList()
        }

        test("fails without a manifest or with one that is wrong") {
            tempdir().problems(PLUGIN - YAML).size shouldBe 1
            tempdir().refusal(described(old = "sdk:", new = "sdkk:")) shouldContain "sdk"
        }

        test("fails with every problem at once") {
            val changed = described(old = "^1.0", new = "^2.0") - "com/acme/ping/PingPlugin.class"
            val broken = mapOf(ICON to "<svg", "org/slf4j/Own.class" to "x")
            val refusal = tempdir().refusal(entries = changed + broken, version = "1.1.0")
            val expected = listOf(
                "does not include 1.0.0, which it is built with",
                "The version 1.0.0 in META-INF/kide/plugin.yaml is not 1.1.0 of the project",
                "The entry com.acme.ping.PingPlugin is no class of the plugin",
                "Kide cannot show META-INF/kide/icon.svg",
                "The class org/slf4j/Own.class lies in a package of Kide",
            )
            expected.filterNot { problem -> problem in refusal } shouldBe emptyList()
        }
    }
})
