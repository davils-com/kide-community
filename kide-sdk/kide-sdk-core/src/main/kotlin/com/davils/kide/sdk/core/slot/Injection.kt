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

package com.davils.kide.sdk.core.slot

import androidx.compose.runtime.Composable
import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.plugin.internal.isInvolvedIn

/**
 * What a plugin adds to a page of Kide. A plugin declares it with `inject` in its description.
 *
 * Whoever shows the page draws [Content] while [isShown] is `true`. Nothing contains what the content throws: Compose
 * ends the window with it.
 *
 * @param C what the content gets.
 * @property slot the place on the page.
 * @since 1.0.0
 */
public class Injection<C : Any> internal constructor(
    private val manifest: AddonManifest,
    public val slot: Slot<C>,
    private val loader: ClassLoader,
    private val isRunning: () -> Boolean,
    private val content: @Composable C.() -> Unit,
) {
    /**
     * The id of the plugin.
     *
     * @since 1.0.0
     */
    public val plugin: String get() = manifest.id.value

    /**
     * The name of the plugin.
     *
     * @since 1.0.0
     */
    public val name: String get() = manifest.name

    /**
     * What the plugin may do on the page.
     *
     * @since 1.0.0
     */
    public val access: PageAccess = PageAccess(manifest)

    /**
     * Whether the plugin runs and has something to show, a value that a composable follows.
     *
     * @since 1.0.0
     */
    public val isShown: Boolean get() = isRunning()

    /**
     * Draws what the plugin adds, and nothing while it does not run.
     *
     * @param scope what the content gets.
     * @since 1.0.0
     */
    @Composable
    public fun Content(scope: C) {
        scope.content()
    }

    /**
     * Tells whether [failure] or one of its causes passed through the code of the plugin.
     *
     * @param failure what ended the window.
     * @return whether the plugin takes part in it.
     * @since 1.0.0
     */
    public fun isInvolvedIn(failure: Throwable): Boolean = loader.isInvolvedIn(failure)

    override fun toString(): String = "Injection(plugin=$plugin, slot=${slot.id})"
}
