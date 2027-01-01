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

import com.davils.kide.sdk.core.service.internal.ServiceEntry
import com.davils.kide.sdk.core.service.internal.ServiceKey
import com.davils.kide.sdk.core.service.internal.creation.Creation
import com.davils.kore.core.annotation.DavilsDsl
import kotlin.reflect.KType
import kotlin.reflect.typeOf
import kotlin.time.Duration

/**
 * Describes the services of a plugin. Kide creates each when it is first asked for and closes it when it ends.
 *
 * ```
 * services {
 *     early<Config<GitSettings>> { settings.get() }
 *     live { single<Git> { GitProcess(files = service()) } }
 *     mock { single<Git> { GitMock() } }
 *     perProject<Repository>(close = Repository::close) { Repository(git = service(), at = service()) }
 * }
 * ```
 *
 * A service asks for what it needs with [service]. The order of the descriptions does not matter.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ServicesBuilder internal constructor(
    private val modes: Set<ServiceMode> = ServiceMode.entries.toSet(),
    private val systems: Set<HostSystem> = HostSystem.entries.toSet(),
) {
    private val described: MutableList<ServiceEntry> = mutableListOf()

    internal val entries: List<ServiceEntry> get() = described.toList()

    /**
     * Describes a service there is once in the plugin.
     *
     * @param T the type it is found by.
     * @param name the name, for one of several services of the same type.
     * @param expiry how long it is used before it is created anew, such as for something that was looked up, or `null`
     *   for as long as the plugin runs.
     * @param close closes it.
     * @param create creates it.
     * @throws IllegalArgumentException if it is already described.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> single(
        name: String? = null,
        expiry: Duration? = null,
        noinline close: (suspend (service: T) -> Unit)? = null,
        noinline create: ServiceScope.() -> T,
    ) {
        describe(type = typeOf<T>(), name = name, life = ServiceLife.Plugin(expiry), close = close, create = create)
    }

    /**
     * Describes a service there is once in the plugin and that is created before its `start`, all of them at the same
     * time. A failure leaves the plugin unloaded.
     *
     * @param T the type it is found by.
     * @param name the name, for one of several services of the same type.
     * @param close closes it.
     * @param create creates it, and may take its time.
     * @throws IllegalArgumentException if it is already described.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> early(
        name: String? = null,
        noinline close: (suspend (service: T) -> Unit)? = null,
        noinline create: suspend ServiceScope.() -> T,
    ) {
        describeEarly(type = typeOf<T>(), name = name, close = close, create = create)
    }

    /**
     * Describes a service that is created each time somebody asks for it.
     *
     * @param T the type it is found by.
     * @param name the name, for one of several services of the same type.
     * @param create creates it.
     * @throws IllegalArgumentException if it is already described.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> factory(name: String? = null, noinline create: ServiceScope.() -> T) {
        describe(type = typeOf<T>(), name = name, life = ServiceLife.Call, close = null, create = create)
    }

    /**
     * Describes a service there is once in every open project. It is found with `of(project)` and in a page of the
     * project, and ends when the project is closed.
     *
     * @param T the type it is found by.
     * @param name the name, for one of several services of the same type.
     * @param close closes it.
     * @param create creates it, from the [com.davils.kide.sdk.core.project.Project] among others.
     * @throws IllegalArgumentException if it is already described.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> perProject(
        name: String? = null,
        noinline close: (suspend (service: T) -> Unit)? = null,
        noinline create: ServiceScope.() -> T,
    ) {
        describe(type = typeOf<T>(), name = name, life = ServiceLife.Project, close = close, create = create)
    }

    /**
     * Describes a service there is once in every window. It is found with `of(window)` and ends with the window.
     *
     * @param T the type it is found by.
     * @param name the name, for one of several services of the same type.
     * @param close closes it.
     * @param create creates it, from the [com.davils.kiro.application.addon.navigation.window.WindowHandle] among
     *   others.
     * @throws IllegalArgumentException if it is already described.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> perWindow(
        name: String? = null,
        noinline close: (suspend (service: T) -> Unit)? = null,
        noinline create: ServiceScope.() -> T,
    ) {
        describe(type = typeOf<T>(), name = name, life = ServiceLife.Window, close = close, create = create)
    }

    /**
     * Describes a service there is once in every session. It is found in what `openSession` returns and ends with it.
     *
     * @param T the type it is found by.
     * @param name the name, for one of several services of the same type.
     * @param close closes it.
     * @param create creates it.
     * @throws IllegalArgumentException if it is already described.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> perSession(
        name: String? = null,
        noinline close: (suspend (service: T) -> Unit)? = null,
        noinline create: ServiceScope.() -> T,
    ) {
        describe(type = typeOf<T>(), name = name, life = ServiceLife.Session, close = close, create = create)
    }

    /**
     * Describes services there are only on some operating systems.
     *
     * @param systems the systems.
     * @param block describes them.
     * @throws IllegalArgumentException if it names no system or stands within another `on`.
     * @since 1.0.0
     */
    public fun on(vararg systems: HostSystem, block: ServicesBuilder.() -> Unit) {
        require(systems.isNotEmpty()) { "A variant names a system" }
        require(this.systems.size == HostSystem.entries.size) { "A variant holds no other variant of its kind" }
        include(ServicesBuilder(modes = modes, systems = systems.toSet()), block)
    }

    /**
     * Describes services that work only in Kide.
     *
     * @param block describes them.
     * @throws IllegalArgumentException if it stands within `live` or `mock`.
     * @since 1.0.0
     */
    public fun live(block: ServicesBuilder.() -> Unit) {
        variant(mode = ServiceMode.Live, block = block)
    }

    /**
     * Describes what stands in for the services of [live] in a test with [ServiceMode.Mock].
     *
     * @param block describes them.
     * @throws IllegalArgumentException if it stands within `live` or `mock`.
     * @since 1.0.0
     */
    public fun mock(block: ServicesBuilder.() -> Unit) {
        variant(mode = ServiceMode.Mock, block = block)
    }

    override fun toString(): String = "ServicesBuilder(services=${described.size})"

    @PublishedApi
    internal fun <T : Any> describe(
        type: KType,
        name: String?,
        life: ServiceLife,
        close: (suspend (service: T) -> Unit)?,
        create: ServiceScope.() -> T,
    ) {
        add(key = ServiceKey(type, name), life = life, creation = Creation.Direct(create = create, close = close))
    }

    @PublishedApi
    internal fun <T : Any> describeEarly(
        type: KType,
        name: String?,
        close: (suspend (service: T) -> Unit)?,
        create: suspend ServiceScope.() -> T,
    ) {
        add(
            key = ServiceKey(type, name),
            life = ServiceLife.Plugin(expiry = null),
            creation = Creation.Early(create = create, close = close),
        )
    }

    private fun variant(mode: ServiceMode, block: ServicesBuilder.() -> Unit) {
        require(modes.size > 1) { "A variant holds no other variant of its kind" }
        include(ServicesBuilder(modes = setOf(mode), systems = systems), block)
    }

    private fun include(variant: ServicesBuilder, block: ServicesBuilder.() -> Unit) {
        variant.block()
        variant.entries.forEach(::add)
    }

    private fun add(key: ServiceKey, life: ServiceLife, creation: Creation<*>) {
        add(ServiceEntry(key = key, life = life, creation = creation, modes = modes, systems = systems))
    }

    private fun add(entry: ServiceEntry) {
        require(described.none(entry::isInTheWayOf)) { "The service ${entry.key} is described twice" }
        described += entry
    }
}
