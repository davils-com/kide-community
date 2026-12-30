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

package com.davils.kide.sdk.core.page.home

import com.davils.kide.sdk.core.project.Project

/**
 * What the first page of a project shows.
 *
 * Immutable and thread-safe.
 *
 * @property project the project of the window.
 * @property isMissing whether the directory of the project is gone.
 * @since 1.0.0
 */
public class HomePageState(public val project: Project, public val isMissing: Boolean = false) {
    override fun toString(): String = "HomePageState($project, isMissing=$isMissing)"
}
