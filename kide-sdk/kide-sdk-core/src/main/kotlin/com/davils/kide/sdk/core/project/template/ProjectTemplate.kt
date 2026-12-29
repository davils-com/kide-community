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

package com.davils.kide.sdk.core.project.template

import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message

/**
 * A kind of project a plugin offers to whoever creates one. A plugin declares it with `projectTemplate` in its
 * description.
 *
 * It only describes files. Kide writes them, all or none, so a template never touches the disk.
 *
 * Thread-safe.
 *
 * @property id the id of the template, which starts with the id of its plugin.
 * @property title what the user reads.
 * @property description what explains the template, or `null`.
 * @property icon the icon of the template.
 * @param describe describes the files.
 * @since 1.0.0
 */
public class ProjectTemplate internal constructor(
    public val id: String,
    public val title: Message,
    public val description: Message?,
    public val icon: IconKey,
    private val describe: suspend ProjectTemplateBuilder.() -> Unit,
) {
    /**
     * Describes the files of a project with the name [name].
     *
     * Whatever the plugin throws reaches the caller.
     *
     * @param name the name of the project.
     * @return the files, in the order the plugin added them.
     * @throws IllegalArgumentException if the plugin breaks a rule of [ProjectTemplateBuilder].
     * @throws IllegalStateException if the plugin is unloaded.
     * @since 1.0.0
     */
    public suspend fun filesOf(name: String): List<ProjectFile> {
        val builder = ProjectTemplateBuilder(name)
        builder.describe()
        return builder.build()
    }

    override fun toString(): String = "ProjectTemplate($id)"
}
