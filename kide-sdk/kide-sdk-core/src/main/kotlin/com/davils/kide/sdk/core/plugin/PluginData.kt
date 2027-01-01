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

import com.davils.katalog.core.path.Path

/**
 * The directory for the data of a plugin. `service<PluginData>()` finds it.
 *
 * @since 1.0.0
 */
public interface PluginData {
    /**
     * The directory in the files of Kide, the same as [PluginScope.data].
     *
     * @since 1.0.0
     */
    public val path: Path

    /**
     * The directory as the system names it, such as `/home/ada/.local/share/kide/plugins/com.acme.hello`, or `null` if
     * it does not lie on a disk.
     *
     * It is for a program of the system that reads what the plugin wrote, such as a shell. The plugin itself uses
     * [path].
     *
     * @since 1.0.0
     */
    public val folder: String?
}
