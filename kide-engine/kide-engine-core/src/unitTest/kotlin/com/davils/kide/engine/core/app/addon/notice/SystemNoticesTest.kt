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

package com.davils.kide.engine.core.app.addon.notice

import com.davils.kide.sdk.core.notice.Notice
import com.davils.kiro.application.addon.desktop.notification.Notification
import com.davils.kiro.translation.core.message.Message
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SOURCE: String = "Terminal"

private val GENERAL: Message = Message.of("A command is done")

private val NOTICE: Notice = Notice(title = Message.of("secret"), outside = GENERAL)

private suspend fun sentFor(notice: Notice, isInFront: Boolean): List<Notification> {
    val sent = mutableListOf<Notification>()
    val notices = SystemNotices(isInFront = { isInFront }, send = { notification -> sent += notification })
    notices.tell(notice = notice, source = SOURCE)
    return sent
}

class SystemNoticesTest : FunSpec({
    context("a notice for the system") {
        test("is sent while the user works elsewhere, without what it holds") {
            val sent = sentFor(notice = NOTICE, isInFront = false).single()
            sent.title shouldBe GENERAL
            sent.message shouldBe Message.of(SOURCE)
            sent.tag shouldBe "kide.$SOURCE"
        }

        test("stays in Kide while Kide is in front or the plugin wants nothing outside") {
            sentFor(notice = NOTICE, isInFront = true) shouldBe emptyList()
            sentFor(notice = Notice(title = GENERAL), isInFront = false) shouldBe emptyList()
        }
    }
})
