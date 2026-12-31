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

package com.davils.kide.engine.core.data.service.project

import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import com.davils.kore.kheck.warn

private const val PROJECT: String = "project"

internal class ProjectLog(private val logger: Logger) {
    fun opened(key: String?, fault: ProjectFault?) {
        write(message = "A project was to be opened", key = key, fault = fault)
    }

    fun created(fault: ProjectFault?) {
        write(message = "A project was to be created", key = null, fault = fault)
    }

    fun closed(key: String) {
        write(message = "A project was closed", key = key, fault = null)
    }

    fun found(key: String, isMissing: Boolean) {
        val fault = ProjectFault.Missing.takeIf { isMissing }
        write(message = "The directory of an open project was looked for", key = key, fault = fault)
    }

    fun arranged(key: String, fault: LayoutFault?) {
        val level = LogLevel.Warn.takeIf { fault != null } ?: LogLevel.Info
        logger.log(level) {
            field(name = PROJECT, value = key)
            field(name = "fault", value = fault?.name)
            "The layout of a project was to be kept"
        }
    }

    fun unkept(key: String) {
        logger.warn {
            field(name = PROJECT, value = key)
            "The width of the menu of a project cannot be kept"
        }
    }

    fun unlisted(reason: String) {
        logger.warn {
            field(name = "reason", value = reason)
            "The list of the last projects cannot be kept"
        }
    }

    private fun write(message: String, key: String?, fault: ProjectFault?) {
        val level = LogLevel.Warn.takeIf { fault != null } ?: LogLevel.Info
        logger.log(level) {
            field(name = PROJECT, value = key)
            field(name = "fault", value = fault?.name)
            message
        }
    }
}
