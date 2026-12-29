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
import com.davils.kide.sdk.archive.fixture.tree
import com.davils.kide.sdk.archive.fixture.unzipped
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File

private const val ONE: String = "com/acme/One.class"
private const val FIRST: String = "first.jar"
private const val SECOND: String = "second.jar"
private const val MANIFEST: String = "META-INF/MANIFEST.MF"

private fun File.packed(libraries: List<File> = emptyList(), provided: List<File> = emptyList()): File {
    val target = resolve("ping.jar")
    packPlugin(
        classes = setOf(resolve("classes").tree(PLUGIN)),
        libraries = libraries.toSet(),
        provided = provided.toSet(),
        target = target,
    )
    return target
}

class PluginPackingTest : FunSpec({
    context("the archive") {
        test("holds the plugin and its libraries, with their licences and services side by side") {
            val root = tempdir()
            val service = "META-INF/services/com.acme.Codec"
            val first = root.jar(
                name = FIRST,
                entries = mapOf(ONE to "1", "META-INF/LICENSE" to "MIT", service to "com.acme.One"),
            )
            val second = root.jar(
                name = SECOND,
                entries = mapOf("com/acme/Two.class" to "2", "LICENSE.txt" to "BSD", service to "com.acme.Two"),
            )
            val added = mapOf(
                MANIFEST to "Manifest-Version: 1.0\r\n\r\n",
                "META-INF/licenses/first/LICENSE" to "MIT",
                "META-INF/licenses/second/LICENSE.txt" to "BSD",
                ONE to "1",
                "com/acme/Two.class" to "2",
                service to "com.acme.One\ncom.acme.Two",
            )
            root.packed(libraries = listOf(first, second)).unzipped() shouldBe PLUGIN + added
        }

        test("leaves out what Kide provides, signatures of others and what only a compiler reads") {
            val root = tempdir()
            val kotlin = mapOf("kotlin/Unit.class" to "unit", "kotlin/kotlin.kotlin_builtins" to "builtins")
            val stdlib = root.jar(name = "stdlib.jar", entries = kotlin)
            val dropped = listOf(
                "META-INF/ACME.SF",
                "META-INF/ACME.RSA",
                "META-INF/acme.kotlin_module",
                "META-INF/maven/pom.xml",
                "META-INF/versions/9/module-info.class",
                "module-info.class",
            )
            val signed = root.jar(name = "signed.jar", entries = dropped.associateWith { "x" })
            val packed = root.packed(libraries = listOf(stdlib, signed), provided = listOf(stdlib))
            packed.unzipped().keys shouldBe PLUGIN.keys + MANIFEST
        }

        test("is the same for the same input") {
            val first = tempdir().packed()
            val second = tempdir().packed()
            first.readBytes().contentEquals(second.readBytes()) shouldBe true
        }
    }

    context("a library") {
        test("is refused with a class that would be missing in Kide") {
            val root = tempdir()
            val library = root.jar(name = "negotiation.jar", entries = mapOf("org/slf4j/Negotiation.class" to "x"))
            val failure = shouldThrow<IllegalStateException> { root.packed(libraries = listOf(library)) }
            failure.message shouldContain "negotiation.jar has classes in packages a plugin takes from Kide"
        }

        test("is refused with another file of a name that is taken") {
            val root = tempdir()
            val first = root.jar(name = FIRST, entries = mapOf(ONE to "1"))
            val second = root.jar(name = SECOND, entries = mapOf(ONE to "2"))
            val failure = shouldThrow<IllegalStateException> { root.packed(libraries = listOf(first, second)) }
            failure.message shouldBe "$ONE is in $FIRST and in $SECOND, and they differ"
        }
    }
})
