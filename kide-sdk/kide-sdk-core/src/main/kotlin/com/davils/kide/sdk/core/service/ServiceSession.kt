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

package com.davils.kide.sdk.core.service

/**
 * The services of one session, such as a tab of a terminal: also those that live as long as the session.
 *
 * It ends with [close], and by itself when the project or the window it was opened in ends or the plugin is unloaded.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface ServiceSession : Services {
    /**
     * Ends the session and closes its services. A second call does nothing.
     *
     * @since 1.0.0
     */
    public suspend fun close()
}
