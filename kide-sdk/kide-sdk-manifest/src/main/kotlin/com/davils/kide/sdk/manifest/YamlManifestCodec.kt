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

import com.davils.kaddon.manifest.AddonManifest
import com.davils.kaddon.manifest.ApiVersion
import com.davils.kaddon.manifest.Isolation
import com.davils.kaddon.manifest.Limits
import com.davils.kaddon.manifest.Manifests
import com.davils.kaddon.manifest.codec.JsonManifestCodec
import com.davils.kaddon.manifest.codec.MalformedReason
import com.davils.kaddon.manifest.codec.ManifestCodec
import com.davils.kaddon.manifest.codec.ManifestFailure
import com.davils.kaml.core.Yaml
import com.davils.kaml.core.YamlParseResult
import com.davils.kaml.serialization.json.YamlJsonConversion
import com.davils.kaml.serialization.json.toJsonElement
import com.davils.kaml.serialization.json.toYamlNode
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.flatMap
import com.davils.kore.core.version.SemanticVersionRange
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val API: SemanticVersionRange = SemanticVersionRange.caret(ApiVersion.CURRENT)

/**
 * Reads and writes the manifest of a plugin as YAML.
 *
 * ```yaml
 * id: com.acme.ping
 * name: Ping
 * version: 1.0.0
 * entry: com.acme.ping.PingPlugin
 * sdk: ^1.0
 * description: Tells whether an address answers.
 * vendor:
 *   name: ACME
 *   url: https://acme.example
 * license: Apache-2.0
 * capabilities: [kide.http]
 * dependencies:
 *   - id: com.acme.network
 *     range: ^1.0
 *     optional: true
 * exports: [com.acme.ping.api]
 * ```
 *
 * `id`, `name`, `version`, `entry` and `sdk`, the versions of Kide the plugin runs with, are required. Kide is one
 * process, so a manifest has no isolation, and the version of Kaddon follows from the one of the SDK. A key that is not
 * named here is refused, so a mistake in writing never goes unnoticed.
 *
 * The manifest may come from an attacker: its size, its depth and its aliases are limited, and every value passes the
 * rules of [JsonManifestCodec]. A failure names the key and never the content.
 *
 * Stateless and thread-safe.
 *
 * @constructor Creates the codec.
 * @since 1.0.0
 */
public class YamlManifestCodec : ManifestCodec {
    private val json: JsonManifestCodec = JsonManifestCodec()

    /**
     * Reads the manifest from [bytes], UTF-8 text with one document.
     *
     * @param bytes the text.
     * @return the valid manifest, or why it was refused.
     * @since 1.0.0
     */
    override fun decode(bytes: ByteString): Outcome<AddonManifest, ManifestFailure> {
        if (bytes.size > Limits.MAX_BYTES) return json.decode(bytes)
        val document = documentOf(bytes.decodeToString())
        val translated = document.flatMap(::translated)
        return translated.flatMap(json::decode)
    }

    /**
     * Writes [manifest] as YAML, which [decode] reads back to an equal manifest.
     *
     * @param manifest the manifest, which names the versions of Kide as its host.
     * @return the text.
     * @throws IllegalArgumentException if [manifest] names no host, another version of Kaddon than its own or a process
     *   of its own, which the manifest of a plugin cannot say.
     * @since 1.0.0
     */
    override fun encode(manifest: AddonManifest): ByteString {
        val _ = requireNotNull(manifest.host) { "The manifest of a plugin names the versions of the SDK" }
        require(manifest.api == API) { "The manifest of a plugin names no version of Kaddon" }
        require(manifest.isolation == Isolation.InProcess) { "A plugin has no process of its own" }
        val text = json.encode(manifest).decodeToString()
        val members = Json.parseToJsonElement(text) as JsonObject
        val named = members.mapKeys { (name, _) -> ManifestNames.SDK.takeIf { name == ManifestNames.HOST } ?: name }
        val kept = JsonObject(named - ManifestNames.RESERVED.toSet())
        return Yaml.Default.emit(kept.toYamlNode()).encodeToByteString()
    }

    /**
     * Names the codec.
     *
     * @return `YamlManifestCodec`.
     * @since 1.0.0
     */
    override fun toString(): String = "YamlManifestCodec"
}

private fun documentOf(text: String): Outcome<JsonObject, ManifestFailure> {
    val parsed = Yaml.Default.parse(text) as? YamlParseResult.Parsed
    val root = parsed?.stream?.single?.root ?: return Outcome.Failure(malformed(MalformedReason.Syntax))
    val converted = root.toJsonElement() as? YamlJsonConversion.Converted
    val document = converted?.element as? JsonObject
    return document?.let { found -> Outcome.Success(found) } ?: Outcome.Failure(malformed(MalformedReason.WrongType))
}

private fun translated(document: JsonObject): Outcome<ByteString, ManifestFailure> {
    val refusal = refusalOf(document)
    if (refusal != null) return Outcome.Failure(refusal)
    val defaults = mapOf(ManifestNames.SCHEMA to JsonPrimitive(Manifests.SCHEMA))
    val fixed = mapOf(
        ManifestNames.API to JsonPrimitive(API.toString()),
        ManifestNames.HOST to document.getValue(ManifestNames.SDK),
    )
    val members = JsonObject(defaults + (document - ManifestNames.SDK) + fixed)
    return Outcome.Success(members.toString().encodeToByteString())
}

private fun refusalOf(document: JsonObject): ManifestFailure? {
    val reserved = ManifestNames.RESERVED.firstOrNull { name -> name in document }
    val sdk = document[ManifestNames.SDK]
    val problems = listOf(
        reserved?.let { name -> malformed(MalformedReason.UnknownMember, name) },
        malformed(MalformedReason.MissingMember, ManifestNames.SDK).takeIf { sdk == null },
        malformed(MalformedReason.WrongType, ManifestNames.SDK).takeUnless { sdk == null || isText(sdk) },
    )
    return problems.firstNotNullOfOrNull { problem -> problem }
}

private fun isText(element: JsonElement): Boolean = element is JsonPrimitive && element.isString

private fun malformed(reason: MalformedReason, at: String = ""): ManifestFailure =
    ManifestFailure.Malformed(reason = reason, at = at)
