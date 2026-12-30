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

package com.davils.kide.sdk.testing.page

/**
 * Something a plugin did on a page of [TestPages].
 *
 * Immutable and thread-safe.
 *
 * @property action the name of the function, such as `open`.
 * @param values what the plugin hands over, in the order of the parameters.
 * @since 1.0.0
 */
public class PageCall(public val action: String, vararg values: Any?) {
    /**
     * What the plugin handed over, in the order of the parameters.
     *
     * @since 1.0.0
     */
    public val values: List<Any?> = buildList { addAll(values) }

    override fun equals(other: Any?): Boolean = other is PageCall && other.action == action && other.values == values

    override fun hashCode(): Int = action.hashCode() + values.hashCode()

    override fun toString(): String = values.joinToString(prefix = "$action(", postfix = ")")
}
