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

package com.davils.kide.plugin.mail.presentation.composer

import com.davils.kiro.application.core.controller.ControllerState

internal data class LettersState(
    val open: List<Composer> = emptyList(),
    val shown: String? = null,
    val closing: String? = null,
    val discarding: String? = null,
) : ControllerState {
    val current: Composer? get() = composerOf(shown)
    val isAsking: Boolean get() = closing != null || discarding != null

    override fun toString(): String = "LettersState(open=${open.size})"
}

internal fun LettersState.composerOf(id: String?): Composer? = open.firstOrNull { composer -> composer.id == id }
