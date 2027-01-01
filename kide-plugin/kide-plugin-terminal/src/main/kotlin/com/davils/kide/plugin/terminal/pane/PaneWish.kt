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

package com.davils.kide.plugin.terminal.pane

internal sealed interface PaneWish {
    data object Paste : PaneWish

    data object Restart : PaneWish

    class Copy(val text: String) : PaneWish {
        override fun toString(): String = "Copy(length=${text.length})"
    }

    class Take(val text: String) : PaneWish {
        override fun toString(): String = "Take(length=${text.length})"
    }

    class Open(val target: String) : PaneWish {
        override fun toString(): String = "Open(length=${target.length})"
    }
}
