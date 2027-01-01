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

package com.davils.kide.sdk.core.service.internal.creation

import com.davils.kide.sdk.core.service.ServiceScope
import com.davils.kide.sdk.core.service.internal.Service

internal sealed interface Creation<T : Any> {
    val close: (suspend (service: T) -> Unit)?

    @Suppress("UNCHECKED_CAST")
    fun closing(): (suspend (Service) -> Unit)? = close?.let { end -> { service -> end(service.value as T) } }

    class Direct<T : Any>(
        private val create: ServiceScope.() -> T,
        override val close: (suspend (service: T) -> Unit)?,
    ) : Creation<T> {
        fun createIn(scope: ServiceScope): Service = Service(scope.create())
    }

    class Early<T : Any>(
        private val create: suspend ServiceScope.() -> T,
        override val close: (suspend (service: T) -> Unit)?,
    ) : Creation<T> {
        suspend fun createIn(scope: ServiceScope): Service = Service(scope.create())
    }
}
