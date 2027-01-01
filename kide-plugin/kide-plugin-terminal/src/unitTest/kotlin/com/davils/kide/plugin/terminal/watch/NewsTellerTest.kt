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
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

private const val NAME: String = "deploy"

private const val WORDS: String = "secret"

private val formats: Formats = Formats(Language.Root)

private fun noticeOf(news: PaneNews): Notice {
    val shown = mutableListOf<Notice>()
    NewsTeller { notice -> shown += notice }.tell(NAME, news)
    return shown.single()
}

class NewsTellerTest : FunSpec({
    test("a notice leads to the terminals and shows nothing of them outside") {
        val all = listOf(
            PaneNews.Active,
            PaneNews.Silent,
            PaneNews.Ended(code = 0, duration = 75.seconds),
            PaneNews.Ended(code = 2, duration = 75.seconds),
            PaneNews.Told(title = WORDS, text = WORDS),
        )
        all.forEach { news ->
            val notice = noticeOf(news)
            notice.route shouldBe TerminalRoute
            val outside = notice.outside.shouldNotBeNull().text(formats)
            outside shouldNotContain NAME
            outside shouldNotContain WORDS
            "$news" shouldNotContain WORDS
        }
    }

    test("a command that failed is a warning with its code and its time") {
        val notice = noticeOf(PaneNews.Ended(code = 2, duration = 75.seconds))
        notice.level shouldBe NoticeLevel.Warning
        notice.text.shouldNotBeNull().text(formats) shouldContain "01:15"
        noticeOf(PaneNews.Ended(code = 0, duration = 1.seconds)).level shouldBe NoticeLevel.Info
    }

    test("what a program wrote is shown with the name of the terminal") {
        val notice = noticeOf(PaneNews.Told(title = "", text = WORDS))
        notice.title.text(formats) shouldContain NAME
        notice.text.shouldNotBeNull().text(formats) shouldBe WORDS
    }

    test("a time is written like on a clock") {
        listOf(5.seconds, 75.seconds, 1.hours + 2.seconds).map(::clockOf) shouldBe listOf("00:05", "01:15", "01:00:02")
    }
})
