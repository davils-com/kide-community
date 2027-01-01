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

import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.translation.core.message.Message

/**
 * Something a plugin tells the user. Kide shows it in the tool window "Notices" until the user removes it or Kide ends.
 *
 * @property title what happened, in a few words.
 * @property text what it means for the user and what to do about it, or `null`.
 * @property level how much it matters.
 * @property route the page or the tool window the user can open from it, or `null`.
 * @property outside what the system shows with the name of the plugin while the user works in another application, or
 *   `null` for nothing. It may appear on a locked screen, so it names nothing that belongs to the user.
 * @since 1.0.0
 */
public class Notice(
    public val title: Message,
    public val text: Message? = null,
    public val level: NoticeLevel = NoticeLevel.Info,
    public val route: Route? = null,
    public val outside: Message? = null,
) {
    /**
     * Shows the level, never the title or the text, which may name what belongs to the user.
     *
     * @return the notice as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Notice(level=$level, hasRoute=${route != null})"
}
