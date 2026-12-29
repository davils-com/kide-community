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

import com.davils.kide.sdk.manifest.icon.internal.iconFailureOf
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString

/**
 * The icon of a plugin: an SVG that is safe to draw, even if nobody trusts the publisher of the plugin yet.
 *
 * An icon has a view box and consists of shapes, groups, gradients and clip paths. It has no scripts, images, text,
 * style sheets or links, so drawing it loads nothing, runs nothing and ends.
 *
 * @property bytes the SVG as UTF-8 text.
 * @since 1.0.0
 */
public class PluginIcon private constructor(public val bytes: ByteString) {
    override fun equals(other: Any?): Boolean = other is PluginIcon && other.bytes == bytes

    override fun hashCode(): Int = bytes.hashCode()

    override fun toString(): String = "PluginIcon(size=${bytes.size})"

    /**
     * Reads icons.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Reads the icon in [bytes].
         *
         * @param bytes the SVG as UTF-8 text.
         * @return the icon, or why it was refused.
         * @since 1.0.0
         */
        public fun read(bytes: ByteString): Outcome<PluginIcon, IconFailure> {
            val failure = iconFailureOf(bytes) ?: return Outcome.Success(PluginIcon(bytes))
            return Outcome.Failure(failure)
        }
    }
}
