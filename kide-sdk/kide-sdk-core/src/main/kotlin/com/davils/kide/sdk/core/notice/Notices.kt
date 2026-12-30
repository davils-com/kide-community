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

package com.davils.kide.sdk.core.notice

/**
 * Tells the user something through Kide. A plugin gets it as `notices` in its `start`.
 *
 * ```
 * notices.show(Notice(title = Texts.failed, text = Texts.retry, level = NoticeLevel.Error, route = HistoryRoute))
 * ```
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public fun interface Notices {
    /**
     * Shows [notice] in the tool window "Notices" of every project, with the name of the plugin. It never waits: of a
     * plugin that shows many at once the latest stay. The log names the plugin and the level, never the text.
     *
     * @param notice what the user reads.
     * @since 1.0.0
     */
    public fun show(notice: Notice)
}
