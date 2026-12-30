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

package com.davils.kide.sdk.core.page

private const val HASH: Int = 31

private const val NOTHING: String = "nothing"

/**
 * A value on a page of the settings.
 *
 * Immutable and thread-safe.
 *
 * @param T the class of the value.
 * @property value the value, also one the user has not applied yet.
 * @property isLocked whether the administrator decided it, so that nobody can change it here.
 * @since 1.0.0
 */
public class PageValue<out T>(public val value: T, public val isLocked: Boolean = false) {
    override fun equals(other: Any?): Boolean =
        other is PageValue<*> && other.value == value && other.isLocked == isLocked

    override fun hashCode(): Int = HASH * value.hashCode() + isLocked.hashCode()

    override fun toString(): String = "PageValue(${value ?: NOTHING}, isLocked=$isLocked)"
}
