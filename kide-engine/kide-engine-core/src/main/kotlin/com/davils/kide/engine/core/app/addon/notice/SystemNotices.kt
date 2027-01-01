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
import com.davils.kiro.application.addon.desktop.notification.notification

private const val TAG: String = "kide"

internal class SystemNotices(
    private val isInFront: () -> Boolean,
    private val send: suspend (notification: Notification) -> Unit,
) {
    suspend fun tell(notice: Notice, source: String) {
        val title = notice.outside ?: return
        if (isInFront()) return
        val sent = notification(title) {
            message(source)
            tag = "$TAG.$source"
            onActivate { show() }
        }
        send(sent)
    }
}
