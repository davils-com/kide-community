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

import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.plugin.internal.missingCapability

/**
 * What a plugin may do on the pages it adds to. Whoever offers a [Page] to a plugin runs every change through it; a
 * plugin has no use for it.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public class PageAccess internal constructor(private val manifest: AddonManifest) {
    /**
     * Runs [action] if the plugin may change pages.
     *
     * @param action the change.
     * @throws IllegalStateException if the manifest of the plugin does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun change(action: () -> Unit) {
        check(Capabilities.PAGES in manifest.capabilities) {
            missingCapability(plugin = manifest.id, capability = Capabilities.PAGES)
        }
        action()
    }

    override fun toString(): String = "PageAccess(${manifest.id})"
}
