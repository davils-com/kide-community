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

package com.davils.kide.sdk.manifest

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.service.Capability
import com.davils.kaddon.manifest.AddonManifest
import com.davils.kaddon.manifest.Isolation
import com.davils.kaddon.manifest.Limits
import com.davils.kaddon.manifest.ManifestBuilder
import com.davils.kaddon.manifest.addonManifest
import com.davils.kaddon.manifest.codec.MalformedReason
import com.davils.kaddon.manifest.codec.ManifestFailure
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.version.SemanticVersion
import com.davils.kore.core.version.SemanticVersionRange
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString

private val SMALLEST: List<String> = listOf(
    "id: com.acme.ping",
    "name: Ping",
    "version: 1.0.0",
    "entry: com.acme.ping.PingPlugin",
    "sdk: ^1.0",
)

private val FILES: Capability = Capability("kide.files")

private val codec: YamlManifestCodec = YamlManifestCodec()

private fun decoded(lines: List<String>): Outcome<AddonManifest, ManifestFailure> {
    val text = lines.joinToString(separator = "\n")
    return codec.decode(text.encodeToByteString())
}

private fun failureOf(vararg lines: String): ManifestFailure? = decoded(lines.toList()).failureOrNull()

private fun with(vararg lines: String): Outcome<AddonManifest, ManifestFailure> = decoded(SMALLEST + lines)

private fun without(key: String): Outcome<AddonManifest, ManifestFailure> =
    decoded(SMALLEST.filterNot { line -> line.startsWith("$key:") })

private fun malformed(reason: MalformedReason, at: String = ""): ManifestFailure =
    ManifestFailure.Malformed(reason = reason, at = at)

private fun manifest(block: ManifestBuilder.() -> Unit = {}): AddonManifest =
    addonManifest(id = AddonId("com.acme.ping"), version = SemanticVersion.parse("1.0.0")) {
        name = "Ping"
        entry = "com.acme.ping.PingPlugin"
        host = SemanticVersionRange.parse("^1.0")
        block()
    }

class YamlManifestCodecTest : FunSpec({
    context("the manifest of a plugin") {
        test("needs its id, name, version, entry and the versions of Kide") {
            with().getOrNull() shouldBe manifest()
            listOf("id", "name", "version", "entry", "sdk").forEach { key ->
                without(key).failureOrNull() shouldBe malformed(MalformedReason.MissingMember, key)
            }
        }

        test("holds what the plugin needs and offers") {
            val found = with(
                "description: Tells whether an address answers.",
                "vendor: { name: ACME, url: https://acme.example }",
                "license: Apache-2.0",
                "capabilities: [kide.files]",
                "dependencies:",
                "  - { id: com.acme.network, range: ^1.0, optional: true }",
                "exports: [com.acme.ping.api]",
            )
            found.getOrNull() shouldBe manifest {
                description = "Tells whether an address answers."
                vendor(name = "ACME", url = "https://acme.example")
                license = "Apache-2.0"
                uses(FILES)
                optional(AddonId("com.acme.network"), SemanticVersionRange.parse("^1.0"))
                export("com.acme.ping.api")
            }
        }

        test("is written as it is read") {
            val written = codec.encode(manifest { uses(FILES) })
            written.decodeToString() shouldNotContain "host"
            codec.decode(written).getOrNull() shouldBe manifest { uses(FILES) }
        }
    }

    context("a manifest that is refused") {
        test("names the key that is unknown or belongs to Kaddon") {
            listOf("api: ^1.0", "host: ^1.0", "isolation: process").forEach { line ->
                val key = line.substringBefore(":")
                with(line).failureOrNull() shouldBe malformed(MalformedReason.UnknownMember, key)
            }
            val unknown = with("secret-key: hunter2").failureOrNull()
            unknown.shouldBeInstanceOf<ManifestFailure.Malformed>()
            unknown.reason shouldBe MalformedReason.UnknownMember
            unknown.toString() shouldNotContain "hunter2"
        }

        test("is no YAML, no mapping, more than one document or beyond the limits") {
            failureOf("id: [") shouldBe malformed(MalformedReason.Syntax)
            failureOf("- id") shouldBe malformed(MalformedReason.WrongType)
            failureOf("a: 1", "---", "b: 2") shouldBe malformed(MalformedReason.Syntax)
            failureOf("? [a]", ": b") shouldBe malformed(MalformedReason.WrongType)
            val long = "#".repeat(Limits.MAX_BYTES + 1)
            failureOf(long).shouldBeInstanceOf<ManifestFailure.TooLarge>()
        }

        test("has a value of the wrong type or outside of the rules") {
            val number = decoded(SMALLEST.dropLast(1) + "sdk: 1.0")
            number.failureOrNull() shouldBe malformed(MalformedReason.WrongType, "sdk")
            val invalid = with("exports: [not a package]").failureOrNull()
            invalid.shouldBeInstanceOf<ManifestFailure.Invalid>()
        }
    }

    context("a manifest a plugin cannot have") {
        test("is not written") {
            val refused = listOf(
                manifest { host = null },
                manifest { api = SemanticVersionRange.parse("^2.0") },
                manifest { isolation = Isolation.Process },
            )
            refused.forEach { manifest -> shouldThrow<IllegalArgumentException> { codec.encode(manifest) } }
        }
    }

    test("the codec names itself and the path of the manifest is fixed") {
        codec.toString() shouldBe "YamlManifestCodec"
        PluginManifests.PATH shouldBe "META-INF/kide/plugin.yaml"
    }
})
