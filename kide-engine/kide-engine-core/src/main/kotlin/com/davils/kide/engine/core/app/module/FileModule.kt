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

import com.davils.kide.engine.core.data.mock.FileMock
import com.davils.kide.engine.core.data.repository.FileRepository
import com.davils.kide.engine.core.data.service.FileService
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.data.source.FileSource
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Module
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.definition.singleOf
import com.davils.kontext.core.module
import com.davils.kore.kheck.Logger

internal val fileModule: Module = module("kide.files") {
    variant(Profiles.LIVE) {
        single { StateFaults(get<Logger>().child("files")) }
        singleOf(::FileService).bind<FileSource>()
    }
    variant(Profiles.MOCK) { single<FileSource> { FileMock() } }
    single { FileRepository(get()) }
}
