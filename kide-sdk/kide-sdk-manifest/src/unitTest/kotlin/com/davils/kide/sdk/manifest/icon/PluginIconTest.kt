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

package com.davils.kide.sdk.manifest.icon

import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString

private const val START: String = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'>"
private const val END: String = "</svg>"
private const val STYLE: String = "style"
private const val CIRCLE: String = "<circle cx='12' cy='12' r='9' fill='#2563eb'/>"

private fun svg(content: String): ByteString = "$START$content$END".encodeToByteString()

private fun failureOf(content: String): IconFailure? = PluginIcon.read(svg(content)).failureOrNull()

private fun failureOfText(text: String): IconFailure? = PluginIcon.read(text.encodeToByteString()).failureOrNull()

class PluginIconTest : FunSpec({
    context("an icon") {
        test("is made of shapes, gradients and clip paths") {
            val content = listOf(
                "<title>Ping</title>",
                "<defs><linearGradient id='a'><stop offset='0' stop-color='red'/></linearGradient>",
                "<clipPath id='b'><rect width='24' height='24'/></clipPath></defs>",
                "<g clip-path='url(#b)' style='fill:url(#a)'><path d='M0 0h24v24z'/></g>",
            ).joinToString(separator = "")
            val icon = PluginIcon.read(svg(content)).getOrNull()
            icon.shouldNotBeNull()
            icon.bytes shouldBe svg(content)
        }

        test("may declare UTF-8 and is equal to one of the same bytes") {
            failureOfText("<?xml version='1.0' encoding='utf-8'?>$START$CIRCLE$END") shouldBe null
            val icon = PluginIcon.read(svg(CIRCLE)).getOrNull()
            icon shouldBe PluginIcon.read(svg(CIRCLE)).getOrNull()
            icon.hashCode() shouldBe svg(CIRCLE).hashCode()
            icon shouldNotBe PluginIcon.read(svg("")).getOrNull()
            icon.shouldNotBeNull()
            icon.toString() shouldBe "PluginIcon(size=${svg(CIRCLE).size})"
        }
    }

    context("an icon that is refused") {
        test("runs, loads or repeats something") {
            val refused = mapOf(
                "<script>alert(1)</script>" to "script",
                "<image width='1' height='1'/>" to "image",
                "<foreignObject/>" to "foreignObject",
                "<style>path{}</style>" to STYLE,
                "<use/>" to "use",
                "<svg/>" to "svg",
                "<x:path xmlns:x='urn:other'/>" to "path",
                "<linearGradient xmlns:x='http://www.w3.org/1999/xlink' x:href='#a'/>" to "href",
                "<path fill='url(https://acme.example/a)'/>" to "fill",
                "<path style='fill:URL(file:/etc/passwd)'/>" to STYLE,
                "<path style='fill:u\\72l(#a)'/>" to STYLE,
                "<clipPath id='a'><path clip-path='url(#a)'/></clipPath>" to "clip-path",
            )
            refused.forEach { (content, name) -> failureOf(content) shouldBe IconFailure.Unsupported(name) }
        }

        test("is no SVG in UTF-8 with a view box") {
            val refused = listOf(
                "",
                "ping",
                "$START<path>$END",
                "<html/>",
                "<svg viewBox='0 0 1 1'/>",
                "<svg xmlns='http://www.w3.org/2000/svg'/>",
                "<?xml version='1.0' encoding='UTF-16'?>$START$END",
                "<!DOCTYPE svg>$START$END",
                "<!DOCTYPE svg [<!ENTITY a 'b'>]>$START<title>&a;</title>$END",
                "$START<?php ?>$END",
            )
            refused.forEach { text -> failureOfText(text) shouldBe IconFailure.Malformed }
            PluginIcon.read(ByteString(Byte.MIN_VALUE)).failureOrNull() shouldBe IconFailure.Malformed
        }

        test("is too large or too complex") {
            val size = PluginIcons.MAX_BYTES + 1
            failureOfText(" ".repeat(size)) shouldBe IconFailure.TooLarge(size)
            failureOf("<g/>".repeat(PluginIcons.MAX_ELEMENTS - 1)) shouldBe null
            failureOf("<g/>".repeat(PluginIcons.MAX_ELEMENTS)) shouldBe IconFailure.TooComplex
            val depth = PluginIcons.MAX_DEPTH
            failureOf("<g>".repeat(depth - 1) + "</g>".repeat(depth - 1)) shouldBe null
            failureOf("<g>".repeat(depth) + "</g>".repeat(depth)) shouldBe IconFailure.TooComplex
        }

        test("says why without its content") {
            val failures = listOf(
                IconFailure.TooLarge(1),
                IconFailure.Unsupported("use"),
                IconFailure.Malformed,
                IconFailure.TooComplex,
            )
            failures.map(IconFailure::toString) shouldBe
                listOf("TooLarge(size=1)", "Unsupported(name=use)", "Malformed", "TooComplex")
            failures.map(IconFailure::hashCode).take(2) shouldBe listOf(1, "use".hashCode())
            PluginIcons.PATH shouldBe "META-INF/kide/icon.svg"
        }
    }
})
