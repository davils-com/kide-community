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

package com.davils.kide.engine.core.data.service.notice

import com.davils.kaddon.testing.RecordingLogger
import com.davils.kide.engine.core.fixture.plugin.NoteRoute
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val PLUGIN: String = "com.davils.note"
private const val MOST: Int = 200
private const val BUILT: String = "Built"

private fun NoticeService.fill(count: Int) {
    repeat(count) { index -> show(Notice(title = Message.of("Notice $index"))) }
}

private fun NoticeService.titles(): List<String> {
    val formats = Formats(Language.Root)
    return records.current().map { notice -> notice.title.text(formats) }
}

class NoticeServiceTest : FunSpec({
    context("the notices of a run") {
        test("come newest first, and the oldest go once there are too many") {
            val service = NoticeService(NoticeLog(Logger.None))
            service.fill(MOST + 1)
            val titles = service.titles()
            titles.size shouldBe MOST
            titles.first() shouldBe "Notice $MOST"
            titles.last() shouldBe "Notice 1"
        }

        test("are read together, removed one by one and cleared at once") {
            val service = NoticeService(NoticeLog(Logger.None))
            service.fill(count = 3)
            service.read()
            val shown = service.records.current()
            shown.all { notice -> notice.isRead } shouldBe true
            service.remove(shown.first().id)
            service.titles() shouldContainExactly listOf("Notice 1", "Notice 0")
            service.clear()
            service.titles() shouldBe emptyList()
        }

        test("let go of a plugin that is gone, and stay readable") {
            val service = NoticeService(NoticeLog(Logger.None))
            val notice = Notice(title = Message.of(BUILT), text = Message.of("All of it"), route = NoteRoute)
            service.show(notice = notice, source = "Note", plugin = PLUGIN)
            service.show(notice = notice, source = "Other", plugin = "com.davils.other")
            service.release(plugin = PLUGIN, formats = Formats(Language.Root))
            service.titles() shouldBe listOf(BUILT, BUILT)
            service.records.current().map { shown -> shown.route } shouldBe listOf(NoteRoute, null)
        }

        test("leave no word of theirs in the log") {
            val logger = RecordingLogger()
            val service = NoticeService(NoticeLog(logger))
            val levels = NoticeLevel.entries
            levels.forEach { level -> service.show(Notice(title = Message.of("Secret"), level = level)) }
            logger.records.map { record -> record.level } shouldBe listOf(LogLevel.Info, LogLevel.Warn, LogLevel.Warn)
            logger.records.toString() shouldNotContain "Secret"
        }
    }
})
