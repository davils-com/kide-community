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

package com.davils.kide.sdk.gradle

import com.davils.kide.sdk.gradle.fixture.PASSWORD
import com.davils.kide.sdk.gradle.fixture.composeBuild
import com.davils.kide.sdk.gradle.fixture.key
import com.davils.kide.sdk.gradle.fixture.names
import com.davils.kide.sdk.gradle.fixture.pluginBuild
import com.davils.kide.sdk.gradle.fixture.runner
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File

private fun File.results(): List<String> {
    val files = resolve("build/kide").listFiles()
    val found = files.orEmpty().toList()
    return found.names.sorted()
}

private const val CHECK: String = "check.txt"
private const val UNSIGNED: String = "ping-1.0.0-unsigned.jar"

class PluginBuildTest : FunSpec({
    context("the build of a plugin") {
        test("packs and checks it, and signs it once there is a key") {
            val root = tempdir().pluginBuild()
            val _ = root.runner("build").build()
            root.results() shouldBe listOf(CHECK, UNSIGNED)
            root.resolve("build/kide/check.txt").readText() shouldBe "Kide takes this plugin.\n"
            val store = root.key()
            val runner = root.runner(
                "assemble",
                "-Pkide.signing.keystore=${store.path}",
                "-Pkide.signing.password=$PASSWORD",
            )
            runner.build().tasks.map { task -> task.path } shouldContain ":signPlugin"
            root.results() shouldContain "ping-1.0.0.jar"
        }

        test("compiles a page with Compose against the SDK") {
            val root = tempdir().composeBuild()
            val _ = root.runner("build").build()
            root.results() shouldBe listOf(CHECK, UNSIGNED)
        }

        test("fails where Kide would refuse the plugin") {
            val root = tempdir().pluginBuild(sdk = "^2.0")
            val result = root.runner("check").buildAndFail()
            result.output shouldContain "Kide would not run this plugin"
            result.output shouldContain "does not include 1.0.0, which it is built with"
            root.results() shouldNotContain CHECK
        }
    }
})
