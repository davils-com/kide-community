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

import com.davils.kide.sdk.core.page.Page

/**
 * The page that creates a project. Its functions change nothing while Kide creates one.
 *
 * @since 1.0.0
 */
public interface NewProjectPage : Page<NewProjectPageState> {
    /**
     * Names the project.
     *
     * @param name the name, which the page checks like one the user types.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun rename(name: String)

    /**
     * Chooses the directory the project is created in.
     *
     * @param location the directory, which the page checks like one the user types.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun relocate(location: String)

    /**
     * Chooses the kind of the project. An id that is not in [NewProjectPageState.kinds] changes nothing.
     *
     * @param kind the id of the kind, or `null` for an empty project.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun choose(kind: String?)

    /**
     * Creates the project and opens it. The page shows what is wrong if it cannot be created.
     *
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun create()

    /**
     * Goes back without creating a project.
     *
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun cancel()
}
