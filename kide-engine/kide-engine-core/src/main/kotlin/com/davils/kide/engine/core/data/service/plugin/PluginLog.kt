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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.archive.Archive
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.infrastructure.archive.Signature
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import com.davils.kore.kheck.warn

private const val PLUGIN: String = "plugin"

internal class PluginLog(private val logger: Logger) {
    fun start(isSafeMode: Boolean, isUnsignedAllowed: Boolean) {
        logger.log(levelOf(isSafeMode || isUnsignedAllowed)) {
            field(name = "safeMode", value = isSafeMode)
            field(name = "unsignedAllowed", value = isUnsignedAllowed)
            "The plugins are loaded"
        }
    }

    fun found(plugin: PluginRecord) {
        val publisher = plugin.publisher
        write(message = "A plugin is installed", plugin = plugin.id, fault = plugin.fault) {
            field(name = "version", value = plugin.version)
            field(name = "publisher", value = publisher?.fingerprint)
            field(name = "enabled", value = plugin.isEnabled)
        }
    }

    fun trusted(signature: Signature) {
        logger.warn {
            field(name = "publisher", value = signature.fingerprint)
            "The user trusts a publisher"
        }
    }

    fun refused(fault: PluginFault) {
        write(message = "An archive was refused", plugin = null, fault = fault) { }
    }

    fun failed(plugin: String, reason: String) {
        logger.warn {
            field(name = PLUGIN, value = plugin)
            field(name = "reason", value = reason)
            "A plugin could not be started or stopped"
        }
    }

    fun crashed(plugin: String, failure: String) {
        logger.warn {
            field(name = PLUGIN, value = plugin)
            field(name = "failure", value = failure)
            "A window failed, and what a plugin adds to the pages was taken out"
        }
    }

    fun installed(archive: Archive, fault: PluginFault?) {
        val manifest = archive.manifest
        write(message = "A plugin was to be installed", plugin = manifest.id.value, fault = fault) {
            field(name = "version", value = manifest.version.toString())
            field(name = "digest", value = archive.digest.hex)
        }
    }

    fun enabled(id: String, isEnabled: Boolean, fault: PluginFault?) {
        write(message = "A plugin was to be switched", plugin = id, fault = fault) {
            field(name = "enabled", value = isEnabled)
        }
    }

    fun unsigned(isAllowed: Boolean, fault: PluginFault?) {
        logger.log(levelOf(isAllowed || fault != null)) {
            field(name = "allowed", value = isAllowed)
            field(name = "fault", value = fault?.run { kind.name })
            "Unsigned plugins were to be allowed or forbidden"
        }
    }

    fun uninstalled(id: String, isErasing: Boolean, fault: PluginFault?) {
        write(message = "A plugin was to be uninstalled", plugin = id, fault = fault) {
            field(name = "erased", value = isErasing)
        }
    }

    private fun write(message: String, plugin: String?, fault: PluginFault?, fields: LogEventBuilder.() -> Unit) {
        val kind = fault?.kind
        logger.log(levelOf(kind != null)) {
            field(name = PLUGIN, value = plugin)
            field(name = "fault", value = kind?.name)
            fields()
            message
        }
    }

    private fun levelOf(isNotable: Boolean): LogLevel = LogLevel.Warn.takeIf { isNotable } ?: LogLevel.Info
}
