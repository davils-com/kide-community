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

package com.davils.kide.sdk.core.service.internal

import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.plugin.internal.PluginOffer
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.service.ServiceSession
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.service.internal.creation.CreationScope
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kontext.core.Container
import com.davils.kontext.core.Resolver
import com.davils.kontext.core.Scope
import com.davils.kontext.core.container
import com.davils.kontext.core.container.CloseReport
import com.davils.kontext.core.error.ResolutionException
import com.davils.kontext.core.error.ResolutionFailure
import com.davils.kore.kheck.warn
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KType

internal class PluginServices(private val offer: PluginOffer, private val table: ServiceTable) : Services {
    private val opened: MutableStateFlow<Container?> = MutableStateFlow(null)

    private val scopes: ConcurrentHashMap<Any, Scope> = ConcurrentHashMap()

    private val current: Container
        get() = checkNotNull(opened.value) { "The plugin ${offer.manifest.id} does not run" }

    suspend fun <S> opened(start: suspend () -> S): S {
        val module = table.module { context ->
            CreationScope(services = ResolvedServices(this, context), scope = context.coroutineScope)
        }
        var isStarted = false
        try {
            opened.value = container {
                logger = offer.log
                coroutineContext = offer.scope.coroutineContext
                modules(module)
            }
            val started = start()
            isStarted = true
            return started
        } finally {
            if (!isStarted) withContext(NonCancellable) { close() }
        }
    }

    suspend fun close() {
        val container = opened.value ?: return
        opened.value = null
        scopes.clear()
        tell(container.close())
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> find(type: KType, name: String?): T =
        find(key = ServiceKey(type, name), resolver = current) as T

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> findAll(type: KType): List<T> = findAll(type, current) as List<T>

    override fun openSession(): ServiceSession = openSession(current)

    override fun of(project: Project): Services {
        check(project in offer.projects.open.value) { "The project ${project.name} is not open" }
        return ResolvedServices(owner = this, resolver = scopeOf(project))
    }

    override fun of(window: WindowHandle): Services {
        check(window.state.value != WindowState.Closed) { "The window is closed" }
        return ResolvedServices(owner = this, resolver = scopeOf(window))
    }

    fun shownIn(project: Project?): Services {
        val isAsked = table.isPerProject && Capabilities.PROJECTS in offer.manifest.capabilities
        return project?.takeIf { isAsked }?.let(::of) ?: this
    }

    fun find(key: ServiceKey, resolver: Resolver): Any {
        val qualifier = table.find(key)
        val found = created(key) {
            qualifier?.let { named -> resolver.get<Service>(named).value } ?: offer.find(key = key, resolver = resolver)
        }
        return checkNotNull(found) { "The plugin ${offer.manifest.id} has no service $key" }
    }

    fun findAll(type: KType, resolver: Resolver): List<Any> {
        val key = ServiceKey(type = type, name = null)
        return table.all(type).mapNotNull { named ->
            val found = created(key) { resolver.getOrNull<Service>(named) } as? Service
            found?.value
        }
    }

    fun openSession(resolver: Resolver): ServiceSession {
        val scope = current.openScope(ServiceTable.SessionScope)
        placesOf(resolver).forEach { place ->
            scope.link(place)
            place.onClosed { endLater(scope) }
        }
        return OpenedSession(ResolvedServices(owner = this, resolver = scope)) { tell(scope.close()) }
    }

    override fun toString(): String = "PluginServices(${offer.manifest.id})"

    private fun scopeOf(project: Project): Scope = scopes.computeIfAbsent(project) { _ ->
        val scope = current.openScope(ServiceTable.ProjectScope) { provide<Project>(project) }
        endWith(place = project, scope = scope) { offer.projects.open.first { open -> project !in open } }
        scope
    }

    private fun scopeOf(window: WindowHandle): Scope {
        val project = projectOf(window)?.let(::scopeOf)
        return scopes.computeIfAbsent(window.id) { _ ->
            val scope = current.openScope(ServiceTable.WindowScope) { provide<WindowHandle>(window) }
            project?.let(scope::link)
            endWith(place = window.id, scope = scope) { window.state.first { state -> state == WindowState.Closed } }
            scope
        }
    }

    private fun placesOf(resolver: Resolver): List<Scope> {
        val window = resolver.getOrNull<WindowHandle>()
        val project = resolver.getOrNull<Project>()
        return listOfNotNull(window?.let(::scopeOf), project?.let(::scopeOf))
    }

    private fun endLater(scope: Scope) {
        val work = opened.value?.coroutineScope
        val _ = work?.launch { tell(scope.close()) }
    }

    private fun projectOf(window: WindowHandle): Project? {
        if (Capabilities.PROJECTS !in offer.manifest.capabilities) return null
        val shown = offer.projects.of(window)
        return shown.current()
    }

    private fun endWith(place: Any, scope: Scope, end: suspend () -> Any) {
        val work = current.coroutineScope
        val _ = work.launch {
            val _ = end()
            val _ = scopes.remove(place)
            tell(scope.close())
        }
    }

    private fun tell(report: CloseReport) {
        if (report.isClean) return
        offer.log.warn {
            field(name = "services", value = report.failures.size)
            "Services of the plugin did not close"
        }
    }

    private fun created(key: ServiceKey, find: () -> Any?): Any? = try {
        find()
    } catch (refused: ResolutionException) {
        throw IllegalStateException("The service $key ${reasonOf(refused)}", refused)
    }

    private fun reasonOf(refused: ResolutionException): String {
        val failure = refused.failure
        if (failure is ResolutionFailure.Missing) return "belongs to a project or a window; ask for it with of()"
        return "cannot be created (${failure.reason}): ${refused.cause?.message.orEmpty()}"
    }
}
