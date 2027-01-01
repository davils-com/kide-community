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

package com.davils.kide.sdk.core.plugin.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.davils.kide.sdk.core.service.internal.LocalServices
import com.davils.kide.sdk.core.service.internal.PluginServices
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.JvmResourceReader
import org.jetbrains.compose.resources.LocalResourceReader

@OptIn(ExperimentalResourceApi::class)
@Composable
internal fun PluginResources(loader: ClassLoader, services: PluginServices?, content: @Composable () -> Unit) {
    val reader = remember(loader) { JvmResourceReader(loader) }
    CompositionLocalProvider(
        LocalResourceReader provides reader,
        LocalServices provides services,
        content = content,
    )
}
