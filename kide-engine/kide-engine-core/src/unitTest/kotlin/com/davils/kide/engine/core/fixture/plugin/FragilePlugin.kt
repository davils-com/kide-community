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

package com.davils.kide.engine.core.fixture.plugin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message

@Composable
private fun Fragile(fuse: Fuse) {
    BasicText(text = "${fuse.name} ${fuse.count}", modifier = Modifier.clickable(onClick = fuse::light))
    fuse.burn()
}

internal class FragilePlugin : Plugin<Pair<Fuse, Fuse>>({
    start { Fuse("Page") to Fuse("Tool") }
    val _ = page(FragileRoute, id = "page", title = Message.of("Fragile")) { (page) -> Fragile(page) }
    val _ = toolWindow(
        route = FragileToolRoute,
        id = "tool",
        title = Message.of("Fragile tool"),
        icon = IconKey("bug"),
        place = ToolWindowPlace.Bottom,
    ) { (_, tool) -> Fragile(tool) }
})
