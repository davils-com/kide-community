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

package com.davils.kide.sdk.core.plugin.internal

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.MissingResourceException
import java.net.URLClassLoader

private const val SHARED: String = "composeResources/com.davils.kiro.ui.core.resources/font/inter.ttf"
private const val OWN: String = "composeResources/com.acme/files/hello.txt"
private const val FONT_START: Long = 4

@OptIn(ExperimentalResourceApi::class)
internal class PluginResourceReaderTest : FunSpec({
    val folder = tempdir()
    val own = folder.resolve(OWN)
    own.parentFile.mkdirs()
    own.writeText("hello")
    val covered = folder.resolve(SHARED)
    covered.parentFile.mkdirs()
    covered.writeText("covered")
    val loader = autoClose(URLClassLoader(arrayOf(folder.toURI().toURL()), null))
    val empty = autoClose(URLClassLoader(emptyArray(), null))

    test("a plugin reads its own resources") {
        PluginResourceReader(loader).read(OWN) shouldBe "hello".encodeToByteArray()
    }

    test("a plugin reads the resources of a library Kide shares with it") {
        val reader = PluginResourceReader(empty)

        reader.readPart(path = SHARED, offset = 0, size = FONT_START).toList() shouldBe listOf<Byte>(0, 1, 0, 0)
        reader.getUri(SHARED) shouldStartWith "jar:"
    }

    test("its own resource goes first") {
        PluginResourceReader(loader).read(SHARED) shouldBe "covered".encodeToByteArray()
    }

    test("a resource nobody has is missing") {
        shouldThrow<MissingResourceException> { PluginResourceReader(empty).read(OWN) }
    }
})
