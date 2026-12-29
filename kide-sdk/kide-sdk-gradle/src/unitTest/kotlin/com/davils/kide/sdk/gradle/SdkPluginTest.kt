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

import com.davils.kide.sdk.gradle.archive.CheckPlugin
import com.davils.kide.sdk.gradle.archive.PackPlugin
import com.davils.kide.sdk.gradle.fixture.library
import com.davils.kide.sdk.gradle.fixture.names
import com.davils.kide.sdk.gradle.fixture.projectIn
import com.davils.kide.sdk.gradle.fixture.published
import com.davils.kide.sdk.gradle.fixture.task
import com.davils.kide.sdk.gradle.signing.SignPlugin
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.testfixtures.ProjectBuilder

private const val VERSION: String = "1.0.0"
private const val JAVA: Int = 25
private const val PACK: String = "packPlugin"
private const val SIGN: String = "signPlugin"
private const val CHECK: String = "checkPlugin"

private fun Project.needsOf(task: String): List<String> {
    val found = tasks.getByName(task)
    return found.taskDependencies.getDependencies(found).map { needed -> needed.name }
}

private fun nameOf(file: RegularFileProperty): String {
    val found = file.get()
    return found.asFile.name
}

class SdkPluginTest : FunSpec({
    context("the plugin") {
        test("aims at the Java of Kide") {
            val project = projectIn(tempdir())
            val compile = project.task("compileJava", JavaCompile::class)
            compile.options.release.orNull shouldBe JAVA
        }

        test("adds the SDK to what a plugin compiles against and to its tests, but not to what it packs") {
            val project = projectIn(tempdir())
            val places = listOf("compileClasspath", "testRuntimeClasspath", "runtimeClasspath")
            val holders = places.filter { name ->
                val dependencies = project.configurations.getByName(name).allDependencies
                dependencies.any { dependency -> dependency.name == "kide-sdk-core" }
            }
            holders shouldBe listOf("compileClasspath", "testRuntimeClasspath")
        }

        test("packs the libraries a plugin runs with, but no annotations for the compiler") {
            val project = projectIn(tempdir())
            listOf("com.acme:codec:1.0", "org.jetbrains:annotations:26.0").forEach(project::library)
            val pack = project.task(PACK, PackPlugin::class)
            pack.libraries.files.names shouldBe listOf("codec-1.0.jar")
        }

        test("knows what Kide provides from the SDK of its own version") {
            val project = projectIn(tempdir())
            project.published("com.davils:kide-sdk-core:$RELEASE")
            val pack = project.task(PACK, PackPlugin::class)
            pack.provided.files.names shouldBe listOf("kide-sdk-core-$RELEASE.jar")
        }

        test("checks the archive with the project") {
            projectIn(tempdir()).needsOf("check") shouldContain CHECK
        }
    }

    context("a project") {
        test("is refused without Kotlin, once it is evaluated") {
            val project = ProjectBuilder.builder().build()
            project.pluginManager.apply(SdkPlugin::class.java)
            val failure = shouldThrow<GradleException> { project.getTasksByName(PACK, false) }
            val cause = failure.cause.shouldNotBeNull()
            cause.message shouldContain "org.jetbrains.kotlin.jvm"
        }

        test("with Kotlin is evaluated") {
            projectIn(tempdir()).getTasksByName(PACK, false).size shouldBe 1
        }
    }

    context("the archive") {
        test("is only packed as long as there is no key") {
            val needs = projectIn(tempdir()).needsOf("assemble")
            needs shouldContain PACK
            needs shouldNotContain SIGN
        }

        test("is signed once there is one, after it was checked") {
            val project = projectIn(tempdir())
            val extension = project.extensions.getByType(PluginExtension::class.java)
            extension.signing { spec -> spec.keyStore.set(project.file("acme.p12")) }
            project.needsOf("assemble") shouldContain SIGN
            project.needsOf(SIGN) shouldContainAll listOf(PACK, CHECK)
        }

        test("is named after the project and its version, if it has one") {
            val project = projectIn(tempdir())
            val sign = project.task(SIGN, SignPlugin::class)
            nameOf(sign.signed) shouldBe "ping.jar"
            val check = project.task(CHECK, CheckPlugin::class)
            check.projectVersion.isPresent shouldBe false
            project.version = VERSION
            nameOf(sign.signed) shouldBe "ping-1.0.0.jar"
            val pack = project.task(PACK, PackPlugin::class)
            nameOf(pack.archive) shouldBe "ping-1.0.0-unsigned.jar"
            check.projectVersion.get() shouldBe VERSION
        }
    }
})
