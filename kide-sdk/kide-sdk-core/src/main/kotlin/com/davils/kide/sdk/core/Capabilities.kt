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

package com.davils.kide.sdk.core

import com.davils.kaddon.core.service.Capability

/**
 * What a plugin names under `capabilities` in its `META-INF/kide/plugin.yaml` before it can use it.
 *
 * Capabilities tell the user what a plugin works with. They are no sandbox: a plugin runs with the rights of the user.
 *
 * @since 1.0.0
 */
public object Capabilities {
    /**
     * The files of Kide and of the plugin, `kide.files`.
     *
     * @since 1.0.0
     */
    public val FILES: Capability = Capability("kide.files")

    /**
     * The projects that are open, `kide.projects`. Whoever reads or writes their files names [FILES] as well.
     *
     * @since 1.0.0
     */
    public val PROJECTS: Capability = Capability("kide.projects")

    /**
     * The pages of Kide, `kide.pages`. A plugin needs it to change something on a page it adds to with `inject`, such
     * as to open a project. Adding to a page and reading what it shows needs no capability.
     *
     * @since 1.0.0
     */
    public val PAGES: Capability = Capability("kide.pages")

    /**
     * The passwords, tokens and keys the plugin keeps, `kide.secrets`. It reaches those of no other plugin.
     *
     * @since 1.0.0
     */
    public val SECRETS: Capability = Capability("kide.secrets")

    /**
     * Connections to other computers, `kide.network`. Kide offers no client of its own: a plugin that brings one names
     * this, so that the user knows it before the installation.
     *
     * @since 1.0.0
     */
    public val NETWORK: Capability = Capability("kide.network")

    /**
     * The terminals, `kide.terminals`: to open one, to type or start a command in it and to add profiles, snippets and
     * links. What a terminal shows stays with the user.
     *
     * @since 1.0.0
     */
    public val TERMINALS: Capability = Capability("kide.terminals")
}
