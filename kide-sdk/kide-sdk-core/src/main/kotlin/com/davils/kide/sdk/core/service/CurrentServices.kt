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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kide.sdk.core.project.currentProject
import com.davils.kide.sdk.core.service.internal.LocalServices

/**
 * Returns the services of the plugin that draws this page: in the window of a project those of the project, otherwise
 * those of the plugin.
 *
 * @return the services.
 * @throws IllegalStateException outside of what a plugin adds to Kide.
 * @since 1.0.0
 */
@Composable
public fun currentServices(): Services {
    val services = checkNotNull(LocalServices.current) { "Only what a plugin adds to Kide has services" }
    val project = currentProject()
    return remember(services, project) { services.shownIn(project) }
}

/**
 * Finds a service of the plugin that draws this page, see [currentServices].
 *
 * ```
 * page(NotesRoute, id = "notes", title = Texts.notes) { _ -> NotesPage(currentService<Notebook>()) }
 * ```
 *
 * @param T the type of the service.
 * @param name the name, for one of several services of the same type.
 * @return the service, the same as long as the page shows it.
 * @throws IllegalStateException if there is no such service, or outside of what a plugin adds to Kide.
 * @since 1.0.0
 */
@Composable
public inline fun <reified T : Any> currentService(name: String? = null): T {
    val services = currentServices()
    return remember(services, name) { services.service(name) }
}
