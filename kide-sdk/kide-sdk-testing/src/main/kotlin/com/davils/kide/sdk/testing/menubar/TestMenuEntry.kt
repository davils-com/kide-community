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

package com.davils.kide.sdk.testing.menubar

import com.davils.kiro.application.addon.navigation.menu.Badge

/**
 * An entry a [TestMenuBar] found, as it stood at that moment.
 *
 * @property title the text of the entry in English.
 * @property isEnabled whether the user can choose it, which is `false` for a grey one.
 * @property isOn whether the entry is marked, or `null` for one that never has a mark.
 * @property badge what stands at the entry, or `null` for nothing.
 * @since 1.0.0
 */
public class TestMenuEntry internal constructor(
    public val title: String,
    public val isEnabled: Boolean,
    public val isOn: Boolean?,
    public val badge: Badge?,
) {
    override fun toString(): String = "TestMenuEntry($title, isEnabled=$isEnabled, isOn=${isOn ?: "-"})"
}
