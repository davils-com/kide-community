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

package com.davils.kide.sdk.core.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Returns the project of the window that shows this page.
 *
 * @return the project, or `null` in a window that belongs to none, such as the settings.
 * @since 1.0.0
 */
@Composable
public fun currentProject(): Project? = LocalProject.current

/**
 * Shows [content] as Kide does in the window of [project], such as in the test of a page.
 *
 * @param project what [currentProject] returns within [content].
 * @param content the page.
 * @since 1.0.0
 */
@Composable
public fun ProjectContent(project: Project, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalProject provides project, content = content)
}
