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
import com.davils.kide.sdk.core.service.ServiceSession
import com.davils.kide.sdk.core.service.Services
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kontext.core.Resolver
import kotlin.reflect.KType

internal class ResolvedServices(private val owner: PluginServices, private val resolver: Resolver) : Services {
    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> find(type: KType, name: String?): T =
        owner.find(key = ServiceKey(type, name), resolver = resolver) as T

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> findAll(type: KType): List<T> = owner.findAll(type, resolver) as List<T>

    override fun openSession(): ServiceSession = owner.openSession(resolver)

    override fun of(project: Project): Services = owner.of(project)

    override fun of(window: WindowHandle): Services = owner.of(window)

    override fun toString(): String = "Services($owner)"
}
