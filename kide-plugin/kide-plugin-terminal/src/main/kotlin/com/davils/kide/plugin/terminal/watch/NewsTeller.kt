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

package com.davils.kide.plugin.terminal.watch

import com.davils.kide.plugin.terminal.TerminalRoute
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kiro.translation.core.message.Message

internal class NewsTeller(private val notices: Notices) {
    fun tell(name: String, news: PaneNews) {
        notices.show(noticeOf(name, news))
    }

    private fun noticeOf(name: String, news: PaneNews): Notice {
        val texts = TerminalTexts.news
        return when (news) {
            PaneNews.Active -> noticeOf(title = texts.active.title, text = texts.active.text(name))
            PaneNews.Silent -> noticeOf(title = texts.silent.title, text = texts.silent.text(name))
            is PaneNews.Ended -> endOf(name, news)
            is PaneNews.Told -> wordsOf(name, news)
        }
    }

    private fun noticeOf(title: Message, text: Message, level: NoticeLevel = NoticeLevel.Info): Notice = Notice(
        title = title,
        text = text,
        level = level,
        route = TerminalRoute,
        outside = title,
    )

    private fun wordsOf(name: String, news: PaneNews.Told): Notice {
        val texts = TerminalTexts.news.told
        val words = listOf(news.title, news.text).filter(String::isNotBlank)
        return Notice(
            title = texts.title(name),
            text = texts.text(words.joinToString(separator = ": ")),
            route = TerminalRoute,
            outside = texts.outside,
        )
    }

    private fun endOf(name: String, news: PaneNews.Ended): Notice {
        val texts = TerminalTexts.news
        val time = clockOf(news.duration)
        val isFine = news.code == 0
        val failed = texts.failed.text(code = news.code.toLong(), name = name, time = time)
        return noticeOf(
            title = texts.done.title.takeIf { isFine } ?: texts.failed.title,
            text = texts.done.text(name = name, time = time).takeIf { isFine } ?: failed,
            level = NoticeLevel.Info.takeIf { isFine } ?: NoticeLevel.Warning,
        )
    }
}
