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

package com.davils.kide.engine.core.app.module

import com.davils.katalog.directories.StorageDirectories
import com.davils.kheck.konfig.loggingConfiguration
import com.davils.kide.engine.core.app.module.sample.LogSamples
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.service.log.LogService
import com.davils.kide.engine.core.data.source.LogSource
import com.davils.kide.engine.core.infrastructure.hostLocationOf
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Module
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.module

internal val logModule: Module = module("kide.log") {
    variant(Profiles.LIVE) {
        single {
            val config = checkNotNull(get<Configs>().find(loggingConfiguration)) { "The logging has no configuration" }
            LogService(config = config, locate = get<StorageDirectories>()::hostLocationOf)
        }.bind<LogSource>()
    }
    variant(Profiles.MOCK) { single<LogSource> { LogMock(LogSamples.record) } }
}
