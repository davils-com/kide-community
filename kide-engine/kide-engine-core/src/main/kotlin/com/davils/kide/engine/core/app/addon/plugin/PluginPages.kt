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

package com.davils.kide.engine.core.app.addon.plugin

import com.davils.kide.engine.core.app.addon.EnginePoints
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.presentation.composable.slot.Contribution
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kide.sdk.core.plugin.PluginHandle
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.culpritOf
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.domain.LiveValue

internal class PluginPages(
    val contributions: LiveValue<List<Contribution<*>>>,
    private val plugins: PluginSource,
    private val points: EnginePoints,
    private val notices: NoticeService,
) {
    private val handles: List<PluginHandle>
        get() {
            val offered = points.handles.values
            return offered.value.map { extension -> extension.value }
        }

    fun recover(window: WindowHandle, failure: Throwable): WindowRecovery {
        val culprit = window.workspace?.culpritOf(failure)
        val involved = handles.filter { handle -> handle.isInvolvedIn(failure) }
        val plugins = involved.map { handle -> handle.id }
        val isSolved = window.putAside(listOfNotNull(culprit)) ||
            isTakenOut(window = window, failure = failure) { plugin -> plugin in plugins } ||
            isTakenOut(window = window, failure = failure) { true }
        return WindowRecovery.Rebuild.takeIf { isSolved } ?: WindowRecovery.Fail
    }

    private fun isTakenOut(window: WindowHandle, failure: Throwable, isMeant: (plugin: String) -> Boolean): Boolean {
        val views = window.shownViews().filter { view -> pluginOf(view)?.let { handle -> isMeant(handle.id) } == true }
        if (window.putAside(views.map { view -> view.id })) return true
        val added = contributions.current().map { contribution -> contribution.injection.plugin }
        val crashed = added.distinct().filter(isMeant)
        crashed.forEach { plugin -> plugins.crashed(id = plugin, failure = failure.javaClass.name) }
        return crashed.isNotEmpty()
    }

    private fun WindowHandle.putAside(views: List<String>): Boolean {
        val shown = workspace ?: return false
        val known = shown.state.value.views
        val plugins = known.associate { view -> view.id to pluginOf(view) }
        val failed = views.filter(shown::fail)
        failed.forEach { view -> tell(plugins[view]) }
        return failed.isNotEmpty()
    }

    private fun tell(plugin: PluginHandle?) {
        notices.show(notice = CRASHED, source = plugin?.name, plugin = plugin?.id)
    }

    private fun pluginOf(view: WorkspaceView): PluginHandle? {
        val shown = view.shownPage() ?: return null
        val named = handles.filter { handle -> shown.startsWith("${handle.id}.") }
        return named.maxByOrNull { handle -> handle.id.length }
    }

    private fun WorkspaceView.shownPage(): String? {
        val open = state.value as? WorkspaceViewState.Open ?: return null
        val stack = open.pages.stack.value
        return stack.page?.run { destination.id }
    }

    private fun WindowHandle.shownViews(): List<WorkspaceView> {
        val workspace = workspace ?: return emptyList()
        val state = workspace.state.value
        val layout = state.layout
        return state.views.filter { view -> view.id in layout.shown && layout.windowOf(view.id)?.id == part }
    }

    private companion object {
        val CRASHED: Notice = Notice(
            title = EngineTexts.notices.crash.title,
            text = EngineTexts.notices.crash.text,
            level = NoticeLevel.Error,
        )
    }
}
