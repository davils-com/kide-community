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

import com.davils.kaddon.core.addon.AddonLookup
import com.davils.kaddon.manifest.AddonManifest
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.service.Services
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.konfetti.core.EventBus
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineScope

/**
 * What Kide hands to a running plugin. Everything here is ready to use and shared with the engine, so a plugin never
 * creates a scope or a logger of its own.
 *
 * It finds the services the plugin describes with `services` and those of Kide, see [Services]. The state of the plugin
 * takes it as [Services] for what it asks for later, such as the services of a project.
 *
 * Thread-safe. It works until the plugin is unloaded.
 *
 * @since 1.0.0
 */
public interface PluginScope : Services {
    /**
     * The manifest of the plugin.
     *
     * @since 1.0.0
     */
    public val manifest: AddonManifest

    /**
     * The scope the plugin works in. It is cancelled when the plugin is unloaded, and with it every call it made.
     *
     * @since 1.0.0
     */
    public val scope: CoroutineScope

    /**
     * The files of Kide.
     *
     * @throws IllegalStateException if the manifest does not name the capability `kide.files`.
     * @since 1.0.0
     */
    public val files: FileSystem

    /**
     * The directory for the data of the plugin in [files], `data://plugins/<id>`. It outlives an update of the plugin
     * and exists once the plugin wrote to it.
     *
     * @since 1.0.0
     */
    public val data: Path

    /**
     * The projects that are open now. Their files are reached through [files].
     *
     * @throws IllegalStateException if the manifest does not name the capability `kide.projects`.
     * @since 1.0.0
     */
    public val projects: Projects

    /**
     * Tells the user something in the tool window "Notices".
     *
     * @since 1.0.0
     */
    public val notices: Notices

    /**
     * The log of the plugin.
     *
     * @since 1.0.0
     */
    public val log: Logger

    /**
     * The events of Kide and of every plugin.
     *
     * @since 1.0.0
     */
    public val events: EventBus

    /**
     * The windows of Kide.
     *
     * @since 1.0.0
     */
    public val windows: WindowRouter

    /**
     * The plugins and addons that are installed now.
     *
     * @since 1.0.0
     */
    public val plugins: AddonLookup
}
