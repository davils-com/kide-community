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

package com.davils.kide.sdk.core.settings

import com.davils.kiro.translation.core.message.Message

/**
 * A field on the page of the settings of a plugin. Kide draws it, saves what the user enters and locks it when an
 * administrator enforces its value.
 *
 * @param T the class of the settings.
 * @since 1.0.0
 */
public sealed interface SettingsField<T> {
    /**
     * The name of the value in the file of the settings.
     *
     * @since 1.0.0
     */
    public val name: String

    /**
     * What the user reads next to the field.
     *
     * @since 1.0.0
     */
    public val label: Message

    /**
     * What explains the field, or `null`.
     *
     * @since 1.0.0
     */
    public val hint: Message?

    /**
     * A line of text.
     *
     * @param T the class of the settings.
     * @property read reads the value from the settings.
     * @property write returns the settings with another value.
     * @since 1.0.0
     */
    public class Text<T> internal constructor(
        override val name: String,
        override val label: Message,
        override val hint: Message?,
        public val read: (settings: T) -> String,
        public val write: (settings: T, value: String) -> T,
    ) : SettingsField<T> {
        override fun toString(): String = "Text($name)"
    }

    /**
     * A whole number.
     *
     * @param T the class of the settings.
     * @property range the numbers the user may choose.
     * @property read reads the value from the settings.
     * @property write returns the settings with another value.
     * @since 1.0.0
     */
    public class Number<T> internal constructor(
        override val name: String,
        override val label: Message,
        override val hint: Message?,
        public val range: IntRange,
        public val read: (settings: T) -> Int,
        public val write: (settings: T, value: Int) -> T,
    ) : SettingsField<T> {
        override fun toString(): String = "Number($name)"
    }

    /**
     * Something that is on or off.
     *
     * @param T the class of the settings.
     * @property read reads the value from the settings.
     * @property write returns the settings with another value.
     * @since 1.0.0
     */
    public class Toggle<T> internal constructor(
        override val name: String,
        override val label: Message,
        override val hint: Message?,
        public val read: (settings: T) -> Boolean,
        public val write: (settings: T, value: Boolean) -> T,
    ) : SettingsField<T> {
        override fun toString(): String = "Toggle($name)"
    }

    /**
     * One of several values.
     *
     * @param T the class of the settings.
     * @param V the class of the values.
     * @param options the values the user may choose.
     * @property read reads the value from the settings.
     * @property write returns the settings with another value.
     * @since 1.0.0
     */
    public class Choice<T, V : Any> internal constructor(
        override val name: String,
        override val label: Message,
        override val hint: Message?,
        options: List<SettingsOption<V>>,
        public val read: (settings: T) -> V,
        public val write: (settings: T, value: V) -> T,
    ) : SettingsField<T> {
        /**
         * The values the user may choose, in the order they are shown.
         *
         * @since 1.0.0
         */
        public val options: List<SettingsOption<V>> = buildList { addAll(options) }

        override fun toString(): String = "Choice($name)"
    }
}
