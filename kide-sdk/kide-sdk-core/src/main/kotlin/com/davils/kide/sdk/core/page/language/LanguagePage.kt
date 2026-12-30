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

package com.davils.kide.sdk.core.page.language

import com.davils.kide.sdk.core.page.Page

/**
 * The page with the language in the settings.
 *
 * What a plugin changes here waits like a change of the user until the user applies it, and a value the administrator
 * decided stays as it is.
 *
 * @since 1.0.0
 */
public interface LanguagePage : Page<LanguagePageState> {
    /**
     * Chooses the language of Kide.
     *
     * @param tag the tag of one of [LanguagePageState.languages], or `null` for the language of the system; any other
     *   changes nothing.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun speak(tag: String?)
}
