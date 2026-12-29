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

package com.davils.kide.sdk.manifest.icon

/**
 * Where the icon of a plugin lies and how large it may be.
 *
 * @since 1.0.0
 */
public object PluginIcons {
    /**
     * The name of the entry of the archive of a plugin that holds its icon, `META-INF/kide/icon.svg`. A plugin without
     * that entry has no icon of its own.
     *
     * @since 1.0.0
     */
    public const val PATH: String = "META-INF/kide/icon.svg"

    /**
     * The largest size of an icon in bytes.
     *
     * @since 1.0.0
     */
    public const val MAX_BYTES: Int = 65_536

    /**
     * The largest number of elements of an icon.
     *
     * @since 1.0.0
     */
    public const val MAX_ELEMENTS: Int = 1_024

    /**
     * The largest number of elements of an icon that lie in each other.
     *
     * @since 1.0.0
     */
    public const val MAX_DEPTH: Int = 16
}
