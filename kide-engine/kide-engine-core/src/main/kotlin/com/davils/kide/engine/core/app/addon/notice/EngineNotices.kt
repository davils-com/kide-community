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

import com.davils.kide.engine.core.data.repository.FileRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.domain.model.file.FileProblem
import com.davils.kide.engine.core.domain.model.file.FileProblemReason
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.domain.model.project.LayoutProblem
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.usecase.theme.WatchThemes
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.messageOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.application.core.domain.invoke
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 5.seconds

private val BROKEN: Set<RefusalReason> = setOf(RefusalReason.Crashed, RefusalReason.Failed, RefusalReason.Altered)

internal class EngineNotices(
    private val service: NoticeService,
    private val projects: ProjectRepository,
    private val plugins: PluginRepository,
    private val files: FileRepository,
    private val watchThemes: WatchThemes,
    private val patience: Duration = PATIENCE,
) {
    suspend fun follow() {
        coroutineScope {
            launch { followPlugins() }
            launch { followProjects() }
            launch { followFiles() }
            launch { followThemes() }
        }
    }

    private suspend fun followPlugins() {
        var known = emptyMap<String, Refusal?>()
        plugins.overview.changes.collect { overview ->
            val fresh = overview.plugins.filter { plugin -> plugin.refusal != known[plugin.id] }
            fresh.forEach(::tell)
            known = overview.plugins.associate { plugin -> plugin.id to plugin.refusal }
        }
    }

    private suspend fun followProjects() {
        var known = emptyMap<String, Project>()
        projects.projects.changes.collect { open ->
            open.forEach { project -> tell(project = project, before = known[project.key]) }
            known = open.associateBy { project -> project.key }
        }
    }

    private suspend fun followFiles() {
        var known = emptySet<FileProblem>()
        files.problems.changes.collect { found ->
            val fresh = found.filterNot { problem -> problem in known }
            fresh.forEach { problem -> service.show(noticeOf(problem)) }
            known = found.toSet()
        }
    }

    private suspend fun followThemes() {
        var known = emptySet<String>()
        val lost = watchThemes().changes.map { overview -> overview.missing.toSet() }
        lost.distinctUntilChanged().collectLatest { missing ->
            delay(patience)
            (missing - known).forEach { theme -> service.show(noticeOf(theme)) }
            known = missing
        }
    }

    private fun tell(plugin: InstalledPlugin) {
        val refusal = plugin.refusal ?: return
        val level = NoticeLevel.Error.takeIf { refusal.reason in BROKEN } ?: NoticeLevel.Warning
        service.show(Notice(title = Message.of(plugin.name), text = messageOf(refusal), level = level))
    }

    private fun tell(project: Project, before: Project?) {
        val texts = EngineTexts.project.missing
        val isLost = project.isMissing && before?.isMissing != true
        val problem = project.layoutProblem.takeIf { found -> found != before?.layoutProblem }
        if (isLost) {
            val notice = Notice(title = texts.title, text = texts.text, level = NoticeLevel.Warning)
            service.show(notice = notice, source = project.name)
        }
        problem?.let { found -> service.show(notice = noticeOf(found), source = project.name) }
    }

    private fun noticeOf(theme: String): Notice {
        val texts = EngineTexts.notices.theme
        return Notice(title = texts.title(theme), text = texts.text, level = NoticeLevel.Warning)
    }

    private fun noticeOf(problem: LayoutProblem): Notice {
        val texts = EngineTexts.notices.layout
        val [title, text] = when (problem) {
            LayoutProblem.Unread -> texts.lost to texts.unread
            LayoutProblem.Refused -> texts.lost to texts.refused
            LayoutProblem.Unsaved -> texts.unsaved.title to texts.unsaved.text
            LayoutProblem.Newer -> texts.newer.title to texts.newer.text
        }
        return Notice(title = title, text = text, level = NoticeLevel.Warning)
    }

    private fun noticeOf(problem: FileProblem): Notice {
        val texts = EngineTexts.notices.file
        val name = problem.name
        val [title, text] = when (problem.reason) {
            FileProblemReason.Newer -> texts.newer.title(file = name) to texts.newer.text
            FileProblemReason.Invalid -> texts.invalid.title(file = name) to texts.invalid.text
            FileProblemReason.Refused -> texts.refused.title(file = name) to texts.refused.text
            FileProblemReason.Unread -> texts.unread.title(file = name) to texts.unread.text
        }
        return Notice(title = title, text = text, level = NoticeLevel.Warning)
    }
}
