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

package com.davils.kide.engine.core.data.service.appearance

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kide.engine.core.data.dto.AppearanceFileRecord
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.kiro.application.addon.config.follow
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnUnknown
import com.davils.konfig.store.Config
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal val appearanceConfiguration: ConfigDefinition<AppearanceFileRecord> = configuration(id = "appearance") {
    version = 2
    migration(from = 1) {
        up { }
        down { }
    }
    policies { onUnknown = OnUnknown.Fail }
    validation { record ->
        if (record.textScale !in Appearance.TEXT_SCALES) {
            fail(record::textScale, "must lie within ${Appearance.TEXT_SCALES}")
        }
        if (record.interfaceScale !in Appearance.INTERFACE_SCALES) {
            fail(record::interfaceScale, "must lie within ${Appearance.INTERFACE_SCALES}")
        }
        if (!isThemeId(record.lightTheme)) fail(record::lightTheme, "must be the id of a theme")
        if (!isThemeId(record.darkTheme)) fail(record::darkTheme, "must be the id of a theme")
    }
}

private fun isThemeId(id: String?): Boolean = id == null || ThemeEntry.isIdValid(id)

private fun enforcementOf(config: Config<AppearanceFileRecord>): AppearanceEnforcement {
    val isEnforced = { key: String -> config.isEnforced(JsonPointer.of(key)) }
    return AppearanceEnforcement(
        isModeEnforced = isEnforced("mode"),
        isTextScaleEnforced = isEnforced("textScale"),
        isInterfaceScaleEnforced = isEnforced("interfaceScale"),
        isContrastEnforced = isEnforced("contrast"),
        isMotionEnforced = isEnforced("motion"),
        isLightThemeEnforced = isEnforced("lightTheme"),
        isDarkThemeEnforced = isEnforced("darkTheme"),
    )
}

internal class KeptAppearance : AppearanceState {
    private val current: MutableStateFlow<Appearance> = MutableStateFlow(Appearance())
    private val enforced: MutableStateFlow<AppearanceEnforcement> = MutableStateFlow(AppearanceEnforcement())
    private val kept: MutableStateFlow<Config<AppearanceFileRecord>?> = MutableStateFlow(null)
    private val read: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val value: StateFlow<Appearance> = current.asStateFlow()
    override val settled: StateFlow<Boolean> = read.asStateFlow()
    override val enforcement: StateFlow<AppearanceEnforcement> = enforced.asStateFlow()

    fun keep(config: Config<AppearanceFileRecord>, scope: CoroutineScope) {
        kept.value = config
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            config.follow { record ->
                current.value = record.toAppearance()
                enforced.value = enforcementOf(config)
                read.value = true
            }
        }
    }

    override suspend fun change(transform: (Appearance) -> Appearance): Boolean {
        val config = kept.value ?: return false
        val result = config.update { record -> AppearanceFileRecord.of(transform(record.toAppearance())) }
        return result.isSaved
    }

    override fun toString(): String = "AppearanceState(${current.value})"
}
