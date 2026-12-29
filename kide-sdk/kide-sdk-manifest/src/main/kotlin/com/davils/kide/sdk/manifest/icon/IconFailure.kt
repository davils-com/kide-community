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

/**
 * Why the icon of a plugin was refused. No failure repeats the content of the icon.
 *
 * @since 1.0.0
 */
public sealed interface IconFailure {
    /**
     * The icon is larger than [PluginIcons.MAX_BYTES].
     *
     * @property size the size of the icon in bytes.
     * @since 1.0.0
     */
    public class TooLarge internal constructor(public val size: Int) : IconFailure {
        override fun equals(other: Any?): Boolean = other is TooLarge && other.size == size

        override fun hashCode(): Int = size

        override fun toString(): String = "TooLarge(size=$size)"
    }

    /**
     * The icon has more than [PluginIcons.MAX_ELEMENTS] elements or nests them deeper than [PluginIcons.MAX_DEPTH].
     *
     * @since 1.0.0
     */
    public object TooComplex : IconFailure {
        override fun toString(): String = "TooComplex"
    }

    /**
     * The icon is no SVG in UTF-8 with a view box, or declares a document type or a processing instruction.
     *
     * @since 1.0.0
     */
    public object Malformed : IconFailure {
        override fun toString(): String = "Malformed"
    }

    /**
     * The icon has an element or an attribute an icon may not have, such as a script, an image or a link.
     *
     * @property name the name of the element or attribute, shortened to what is safe to show.
     * @since 1.0.0
     */
    public class Unsupported internal constructor(public val name: String) : IconFailure {
        override fun equals(other: Any?): Boolean = other is Unsupported && other.name == name

        override fun hashCode(): Int = name.hashCode()

        override fun toString(): String = "Unsupported(name=$name)"
    }
}
