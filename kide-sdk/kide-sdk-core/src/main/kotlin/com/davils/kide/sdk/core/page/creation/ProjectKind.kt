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

package com.davils.kide.sdk.core.page.creation

import com.davils.kiro.translation.core.message.Message

/**
 * A kind of project the user can create, as a plugin offers it with `projectTemplate`.
 *
 * Immutable and thread-safe.
 *
 * @property id the id of the kind, which starts with the id of the plugin that offers it.
 * @property title what the user reads.
 * @since 1.0.0
 */
public class ProjectKind(public val id: String, public val title: Message) {
    override fun equals(other: Any?): Boolean = other is ProjectKind && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "ProjectKind($id)"
}
