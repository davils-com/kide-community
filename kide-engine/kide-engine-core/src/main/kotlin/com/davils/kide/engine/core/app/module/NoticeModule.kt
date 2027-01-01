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

import com.davils.kaddon.core.Host
import com.davils.kide.engine.core.app.addon.EnginePoints
import com.davils.kide.engine.core.app.addon.notice.EngineNotices
import com.davils.kide.engine.core.app.addon.notice.PluginNotices
import com.davils.kide.engine.core.app.addon.notice.SystemNotices
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.data.repository.notice.NoticeRepository
import com.davils.kide.engine.core.data.service.notice.NoticeLog
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.data.source.notice.NoticeSource
import com.davils.kide.engine.core.domain.usecase.notice.ClearNotices
import com.davils.kide.engine.core.domain.usecase.notice.ReadNotices
import com.davils.kide.engine.core.domain.usecase.notice.RemoveNotice
import com.davils.kide.engine.core.domain.usecase.notice.WatchNotices
import com.davils.kide.engine.core.domain.usecase.theme.WatchThemes
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.definition.factoryOf
import com.davils.kontext.core.definition.singleOf
import com.davils.kontext.core.module
import com.davils.kore.kheck.Logger
import java.awt.KeyboardFocusManager

internal val noticeModule: Module = module("kide.notices") {
    single { NoticeLog(get<Logger>().child("notices")) }
    singleOf(::NoticeService).bind<NoticeSource>()
    single { NoticeRepository(get()) }
    factoryOf(::WatchNotices)
    factoryOf(::ReadNotices)
    factoryOf(::RemoveNotice)
    factoryOf(::ClearNotices)
    single {
        EngineNotices(
            service = get(),
            projects = get(),
            plugins = get(),
            files = get(),
            watchThemes = WatchThemes(themes = ThemeRepository(get()), appearance = AppearanceRepository(get())),
        )
    }
    single {
        val host = get<Host>()
        SystemNotices(
            isInFront = { KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow != null },
            send = { notification ->
                val desktop = host.addons.find(Desktop)
                desktop?.run { val _ = notifications.send(notification) }
            },
        )
    }
    single {
        val translator = get<Translator>()
        PluginNotices(service = get(), system = get(), formats = { translator.formats.value })
    }
    single(Qualifier("kide.notices.engine")) { Follower(get<EngineNotices>()::follow) }
    single(Qualifier("kide.notices.plugins")) {
        val notices = get<PluginNotices>()
        val points = get<EnginePoints>()
        Follower { notices.follow(points.handles.values) }
    }
}
