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

package com.davils.kide.sdk.core.service

/**
 * The operating system a plugin runs on, which chooses the variant of its services.
 *
 * @since 1.0.0
 */
public enum class HostSystem {
    /**
     * macOS.
     *
     * @since 1.0.0
     */
    MacOs,

    /**
     * Linux.
     *
     * @since 1.0.0
     */
    Linux,

    /**
     * Windows.
     *
     * @since 1.0.0
     */
    Windows,

    /**
     * Every other system.
     *
     * @since 1.0.0
     */
    Other,
    ;

    /**
     * Finds the system.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The system this process runs on.
         *
         * @since 1.0.0
         */
        public val current: HostSystem by lazy { of(System.getProperty("os.name").orEmpty()) }

        internal fun of(name: String): HostSystem {
            val known = mapOf("mac" to MacOs, "linux" to Linux, "windows" to Windows)
            val found = known.entries.firstOrNull { [start, _] -> name.startsWith(start, ignoreCase = true) }
            return found?.value ?: Other
        }
    }
}
