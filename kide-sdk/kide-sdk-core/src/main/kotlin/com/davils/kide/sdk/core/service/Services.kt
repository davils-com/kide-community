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

import com.davils.kide.sdk.core.project.Project
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * What a plugin works with: the services it describes with `services`, and those of Kide.
 *
 * Kide offers `Projects`, with the capability `kide.projects`, `FileSystem`, with the capability `kide.files`,
 * `Secrets`, with the capability `kide.secrets`, and `Notices`, `Logger`, `EventBus`, `WindowRouter`, `AddonLookup`
 * and `AddonManifest`. A plugin sees neither the services of another plugin nor what Kide is made of.
 *
 * Thread-safe. It works until the plugin is unloaded, and closes everything it created then.
 *
 * @since 1.0.0
 */
public interface Services {
    /**
     * Finds the service of [type], see [service].
     *
     * @param T the type of the service.
     * @param type [T] with its arguments.
     * @param name the name, for one of several services of the same type.
     * @return the service.
     * @throws IllegalStateException if there is no such service here, the plugin lacks its capability or the creation
     *   fails.
     * @since 1.0.0
     */
    public fun <T : Any> find(type: KType, name: String? = null): T

    /**
     * Finds every service of [type] there is here, see [allServices].
     *
     * @param T the type of the services.
     * @param type [T] with its arguments.
     * @return the services in the order they were described, empty if there is none.
     * @throws IllegalStateException if the creation of one fails.
     * @since 1.0.0
     */
    public fun <T : Any> findAll(type: KType): List<T>

    /**
     * Opens a session: a place for the services described with `perSession`, which also finds those found here.
     *
     * @return the session, which ends with [ServiceSession.close], or with the project or the window it was opened in.
     * @throws IllegalStateException if the plugin does not run.
     * @since 1.0.0
     */
    public fun openSession(): ServiceSession

    /**
     * Returns the services of [project]: also those that live as long as the project is open, and the [Project]
     * itself.
     *
     * @param project an open project.
     * @return its services.
     * @throws IllegalStateException if the project is not open or the manifest does not name `kide.projects`.
     * @since 1.0.0
     */
    public fun of(project: Project): Services

    /**
     * Returns the services of [window]: also those that live as long as the window is there, the [WindowHandle]
     * itself and, with the capability `kide.projects`, those of the project it shows.
     *
     * @param window an open window.
     * @return its services.
     * @throws IllegalStateException if the window is closed.
     * @since 1.0.0
     */
    public fun of(window: WindowHandle): Services
}

/**
 * Finds a service.
 *
 * ```
 * start { Notes(store = service(), projects = service<Projects>()) }
 * ```
 *
 * @param T the type of the service, as it was described.
 * @param name the name, for one of several services of the same type.
 * @return the service.
 * @throws IllegalStateException if there is no such service here, the plugin lacks its capability or the creation
 *   fails.
 * @since 1.0.0
 */
public inline fun <reified T : Any> Services.service(name: String? = null): T = find(type = typeOf<T>(), name = name)

/**
 * Finds every service of a type, whatever its name: what several parts of a plugin contribute to one thing.
 *
 * ```
 * services {
 *     single<ShellSource>(name = "login") { LoginShells() }
 *     single<ShellSource>(name = "path") { PathShells() }
 * }
 * start { Shells(sources = allServices()) }
 * ```
 *
 * @param T the type of the services, as they were described.
 * @return the services in the order they were described, empty if there is none.
 * @throws IllegalStateException if the creation of one fails.
 * @since 1.0.0
 */
public inline fun <reified T : Any> Services.allServices(): List<T> = findAll(typeOf<T>())
