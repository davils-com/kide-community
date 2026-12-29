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

package com.davils.kide.engine.core.app.addon

import com.davils.kaddon.core.HostBuilder
import com.davils.kide.engine.core.app.addon.log.LOGGING_DEFAULTS
import com.davils.kide.engine.core.data.dto.OnboardingRecord
import com.davils.kide.engine.core.data.dto.plugin.RegisterRecord
import com.davils.kide.engine.core.data.service.onboardingConfiguration
import com.davils.kide.engine.core.data.service.plugin.pluginsConfiguration
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.config.crash.crashReports
import com.davils.kiro.application.addon.logging.config.logging
import com.davils.kiro.application.addon.navigation.config.appearance
import com.davils.kiro.application.addon.shortcut.config.shortcuts
import com.davils.kiro.application.addon.translation.config.language

internal fun HostBuilder.config() {
    install(Config) {
        logging(defaults = LOGGING_DEFAULTS, onInvalid = OnInvalidText.Defaults)
        language()
        appearance()
        shortcuts()
        crashReports()
        configuration(onboardingConfiguration, defaults = OnboardingRecord()) { onInvalid = OnInvalidText.Defaults }
        configuration(pluginsConfiguration, defaults = RegisterRecord()) { onInvalid = OnInvalidText.Defaults }
    }
}
