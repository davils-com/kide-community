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

package com.davils.kide.sdk.core.plugin

import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.plugin.internal.isInvolvedIn
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.Flow

/**
 * What the engine holds of a plugin that is loaded.
 *
 * @property notices what the plugin tells the user, for one collector. It ends when the plugin is unloaded.
 * @property failures the titles of its entries of the menu bar that failed when the user chose them, for one collector.
 *   It ends when the plugin is unloaded.
 * @since 1.0.0
 */
public class PluginHandle internal constructor(
    private val manifest: AddonManifest,
    private val loader: ClassLoader,
    public val notices: Flow<Notice>,
    public val failures: Flow<Message>,
) {
    /**
     * The id of the plugin.
     *
     * @since 1.0.0
     */
    public val id: String get() = manifest.id.value

    /**
     * The name of the plugin.
     *
     * @since 1.0.0
     */
    public val name: String get() = manifest.name

    /**
     * Tells whether [failure] or one of its causes passed through the code of the plugin.
     *
     * @param failure what ended a window.
     * @return whether the plugin takes part in it.
     * @since 1.0.0
     */
    public fun isInvolvedIn(failure: Throwable): Boolean = loader.isInvolvedIn(failure)

    override fun toString(): String = "PluginHandle($id)"
}
