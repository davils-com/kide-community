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
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.serializer
import kotlin.reflect.KProperty1

/**
 * Describes the fields of the settings of a plugin.
 *
 * @param T the class of the settings.
 * @since 1.0.0
 */
@DavilsDsl
public class SettingsPageBuilder<T> internal constructor(private val names: Set<String>) {
    private val fields: MutableList<SettingsField<T>> = mutableListOf()

    /**
     * Adds a line of text.
     *
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param change returns the settings with another value, such as `{ value -> copy(address = value) }`.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun text(
        property: KProperty1<T, String>,
        label: Message,
        hint: Message? = null,
        change: T.(value: String) -> T,
    ) {
        val field = SettingsField.Text(
            name = property.name,
            label = label,
            hint = hint,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds a whole number.
     *
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param range the numbers the user may choose.
     * @param change returns the settings with another value, such as `{ value -> copy(address = value) }`.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun number(
        property: KProperty1<T, Int>,
        label: Message,
        hint: Message? = null,
        range: IntRange,
        change: T.(value: Int) -> T,
    ) {
        val field = SettingsField.Number(
            name = property.name,
            label = label,
            hint = hint,
            range = range,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds something that is on or off.
     *
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param change returns the settings with another value, such as `{ value -> copy(address = value) }`.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun toggle(
        property: KProperty1<T, Boolean>,
        label: Message,
        hint: Message? = null,
        change: T.(value: Boolean) -> T,
    ) {
        val field = SettingsField.Toggle(
            name = property.name,
            label = label,
            hint = hint,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds one of several values.
     *
     * @param V the class of the values.
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param options the values the user may choose.
     * @param change returns the settings with another value, such as `{ value -> copy(address = value) }`.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun <V : Any> choice(
        property: KProperty1<T, V>,
        label: Message,
        hint: Message? = null,
        options: List<SettingsOption<V>>,
        change: T.(value: V) -> T,
    ) {
        val field = SettingsField.Choice(
            name = property.name,
            label = label,
            hint = hint,
            options = options,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds several lines of text, each of which is a value, such as folders. Empty lines are left out.
     *
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param change returns the settings with another value.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun lines(
        property: KProperty1<T, List<String>>,
        label: Message,
        hint: Message? = null,
        change: T.(value: List<String>) -> T,
    ) {
        val field = SettingsField.Lines(
            name = property.name,
            label = label,
            hint = hint,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds the choice of an installed font by its name; an empty name stands for the usual one.
     *
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param isFixedWidth whether only fonts are offered whose signs are all of the same width.
     * @param change returns the settings with another value.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun font(
        property: KProperty1<T, String>,
        label: Message,
        hint: Message? = null,
        isFixedWidth: Boolean = false,
        change: T.(value: String) -> T,
    ) {
        val field = SettingsField.Font(
            name = property.name,
            label = label,
            hint = hint,
            isFixedWidth = isFixedWidth,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds a color as `#rrggbb`; an empty text stands for the usual one.
     *
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param hint what explains the field, or `null`.
     * @param change returns the settings with another value.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public fun color(
        property: KProperty1<T, String>,
        label: Message,
        hint: Message? = null,
        change: T.(value: String) -> T,
    ) {
        val field = SettingsField.Color(
            name = property.name,
            label = label,
            hint = hint,
            read = property,
            write = change,
        )
        add(field)
    }

    /**
     * Adds a list whose items have fields of their own, such as profiles.
     *
     * @param I the class of an item, which is serializable.
     * @param property the property of the settings.
     * @param label what the user reads next to the field.
     * @param add the button that adds an item.
     * @param hint what explains the field, or `null`.
     * @param titleOf returns what an item is called in the list.
     * @param create returns a new item, from the ones there are.
     * @param change returns the settings with other items.
     * @param block describes the fields of an item.
     * @throws IllegalArgumentException if the settings are not saved under the name of [property], or it has a field.
     * @since 1.0.0
     */
    public inline fun <reified I : Any> items(
        property: KProperty1<T, List<I>>,
        label: Message,
        add: Message,
        hint: Message? = null,
        noinline titleOf: (item: I) -> String,
        noinline create: (items: List<I>) -> I,
        noinline change: T.(value: List<I>) -> T,
        noinline block: SettingsPageBuilder<I>.() -> Unit,
    ) {
        val field = SettingsField.Items(
            name = property.name,
            label = label,
            hint = hint,
            add = add,
            fields = fieldsOf(serializer<I>(), block),
            titleOf = titleOf,
            create = create,
            read = property,
            write = change,
        )
        add(field)
    }

    @PublishedApi
    internal fun <I : Any> fieldsOf(
        serializer: KSerializer<I>,
        block: SettingsPageBuilder<I>.() -> Unit,
    ): List<SettingsField<I>> {
        val names = serializer.descriptor.elementNames
        val builder = SettingsPageBuilder<I>(names.toSet())
        builder.block()
        return builder.build()
    }

    internal fun build(): List<SettingsField<T>> = fields.toList()

    @PublishedApi
    internal fun add(field: SettingsField<T>) {
        require(field.name in names) { "The settings have no value with the name ${field.name}" }
        require(fields.none { added -> added.name == field.name }) { "The settings show ${field.name} once" }
        fields += field
    }
}
