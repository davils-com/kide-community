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

package com.davils.kide.sdk.core.page.language

/**
 * A language Kide speaks. Two of them are equal when they have the same [tag].
 *
 * Immutable and thread-safe.
 *
 * @property tag the language as a tag of BCP 47, such as `de`.
 * @property name the name of the language in itself.
 * @since 1.0.0
 */
public class PageLanguage(public val tag: String, public val name: String) {
    override fun equals(other: Any?): Boolean = other is PageLanguage && other.tag == tag

    override fun hashCode(): Int = tag.hashCode()

    override fun toString(): String = "PageLanguage($tag)"
}
