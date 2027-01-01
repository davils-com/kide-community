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

import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.service.HostSystem
import com.davils.kide.sdk.core.service.ServiceLife
import com.davils.kide.sdk.core.service.ServiceMode
import com.davils.kide.sdk.core.service.ServiceScope
import com.davils.kide.sdk.core.service.ServicesBuilder
import com.davils.kide.sdk.core.service.internal.creation.Creation
import com.davils.kide.sdk.core.service.internal.creation.Production
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kontext.core.DefinitionContext
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.ScopeKey
import com.davils.kontext.core.definition.ModuleBuilder
import com.davils.kontext.core.definition.ScopeBuilder
import com.davils.kontext.core.extension.Retention
import com.davils.kontext.core.module
import kotlin.reflect.KType

internal class ServiceTable private constructor(entries: List<ServiceEntry>) {
    private val named: Map<Qualifier, ServiceEntry> =
        entries.withIndex().associate { [index, entry] -> Qualifier("services.s$index") to entry }

    private val found: Map<ServiceKey, Qualifier> =
        named.entries.associate { [qualifier, entry] -> entry.key to qualifier }

    val isPerProject: Boolean = entries.any { entry -> entry.life == ServiceLife.Project }

    fun find(key: ServiceKey): Qualifier? = found[key]

    fun all(type: KType): List<Qualifier> = named.filterValues { entry -> entry.key.type == type }.keys.toList()

    fun module(scopeOf: (DefinitionContext) -> ServiceScope): Module = module("kide.services") {
        scope(ProjectScope) { provided<Project>() }
        scope(WindowScope) { provided<WindowHandle>() }
        scope(SessionScope) {}
        named.forEach { [qualifier, entry] -> describe(qualifier = qualifier, entry = entry, scopeOf = scopeOf) }
    }

    override fun toString(): String = "ServiceTable(${found.keys})"

    companion object {
        val ProjectScope: ScopeKey = ScopeKey("kide.project")

        val WindowScope: ScopeKey = ScopeKey("kide.window")

        val SessionScope: ScopeKey = ScopeKey("kide.session")

        fun of(
            described: ServicesBuilder,
            replaced: ServicesBuilder,
            mode: ServiceMode,
            system: HostSystem,
        ): ServiceTable {
            val instead = replaced.entries.filter { entry -> entry.isFor(mode, system) }
            val keys = instead.map { entry -> entry.key }
            val kept = described.entries.filter { entry -> entry.isFor(mode, system) && entry.key !in keys }
            return ServiceTable(kept + instead)
        }
    }
}

private fun ModuleBuilder.describe(
    qualifier: Qualifier,
    entry: ServiceEntry,
    scopeOf: (DefinitionContext) -> ServiceScope,
) {
    when (val creation = entry.creation) {
        is Creation.Early<*> -> {
            val close = creation.closing()
            val _ = singleAsync<Service>(qualifier, eager = true, close = close) { creation.createIn(scopeOf(this)) }
        }

        is Creation.Direct<*> -> {
            val direct = Production(qualifier = qualifier, close = creation.closing()) {
                creation.createIn(scopeOf(this))
            }
            describe(life = entry.life, production = direct)
        }
    }
}

private fun ModuleBuilder.describe(life: ServiceLife, production: Production) {
    when (life) {
        is ServiceLife.Plugin -> {
            val retention = life.expiry?.let(Retention::expireAfter) ?: Retention.FOREVER
            val _ = single<Service>(
                qualifier = production.qualifier,
                retention = retention,
                close = production.close,
                create = production.create,
            )
        }

        is ServiceLife.Call -> {
            val _ = factory<Service>(production.qualifier, create = production.create)
        }

        is ServiceLife.Project -> {
            scope(ServiceTable.ProjectScope) { describe(production) }
        }

        is ServiceLife.Window -> {
            scope(ServiceTable.WindowScope) { describe(production) }
        }

        is ServiceLife.Session -> {
            scope(ServiceTable.SessionScope) { describe(production) }
        }
    }
}

private fun ScopeBuilder.describe(production: Production) {
    val _ = scoped<Service>(production.qualifier, close = production.close, create = production.create)
}
