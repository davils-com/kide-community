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

package com.davils.kide.sdk.core.page

import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.page.appearance.AppearancePageState
import com.davils.kide.sdk.core.page.creation.NewProjectPageState
import com.davils.kide.sdk.core.page.creation.ProjectKind
import com.davils.kide.sdk.core.page.home.HomePageState
import com.davils.kide.sdk.core.page.language.LanguagePageState
import com.davils.kide.sdk.core.page.language.PageLanguage
import com.davils.kide.sdk.core.page.log.LogPageState
import com.davils.kide.sdk.core.page.project.ProjectColumn
import com.davils.kide.sdk.core.page.project.ProjectsPageState
import com.davils.kide.sdk.core.page.project.RecentProject
import com.davils.kide.sdk.core.page.theme.PageTheme
import com.davils.kide.sdk.core.page.theme.ThemesPageState
import com.davils.kide.sdk.core.project.Project
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Instant

private const val PERCENT: Int = 100
private const val POINTS: Int = 14
private const val SECRET: String = "secret"
private const val NIGHT: String = "night"

class PageStateTest : FunSpec({
    context("what a page shows") {
        test("keeps the lists as they were handed over") {
            val project = RecentProject(name = SECRET, path = "/$SECRET", opened = Instant.DISTANT_PAST)
            val given = mutableListOf(project)
            val state = ProjectsPageState(given)
            given.clear()
            state.projects shouldBe listOf(project)
            state.shown shouldBe listOf(project)
            state.isDescending shouldBe true
            setOf(project, project).size shouldBe 1
            ProjectsPageState(projects = given, column = ProjectColumn.Name).isDescending shouldBe false
        }

        test("keeps names and places out of the log") {
            val project = RecentProject(name = SECRET, path = "/$SECRET", opened = Instant.DISTANT_PAST)
            val kinds = listOf(ProjectKind(id = "a.b", title = Message.of(SECRET)))
            val states = listOf(
                ProjectsPageState(projects = listOf(project), query = SECRET),
                NewProjectPageState(name = SECRET, location = SECRET, kinds = kinds),
                HomePageState(Project(name = SECRET, root = Path.parse("project-1://"))),
            )
            states.forEach { state -> "$state" shouldNotContain SECRET }
            kinds.single().toString() shouldBe "ProjectKind(a.b)"
        }
    }

    context("what a page of the settings shows") {
        test("names the themes, those chosen and whether own ones are allowed") {
            val scheme = ColorScheme(name = SECRET, isDark = true)
            val theme = PageTheme(id = NIGHT, scheme = scheme, isOwn = true)
            val given = mutableListOf(theme)
            val state = ThemesPageState(themes = given, darkTheme = PageValue(NIGHT), areOwnThemesAllowed = false)
            given.clear()
            state.themes shouldBe listOf(theme)
            state.lightTheme shouldBe PageValue(null)
            state.areOwnThemesAllowed shouldBe false
            "$state" shouldNotContain SECRET
            "$theme" shouldBe "PageTheme(night)"
            setOf(theme, PageTheme(id = NIGHT, scheme = scheme, isOwn = true)).size shouldBe 1
            theme shouldNotBe PageTheme(id = NIGHT, scheme = scheme)
        }

        test("names every value and whether it is locked") {
            val appearance = AppearancePageState(
                colorMode = PageValue(value = ColorMode.Dark, isLocked = true),
                fontSize = PageValue(POINTS),
                interfaceScale = PageValue(PERCENT),
                fontSizes = POINTS..POINTS,
                interfaceScales = listOf(PERCENT),
            )
            appearance.interfaceScales shouldBe listOf(PERCENT)
            appearance.fontSizes shouldBe POINTS..POINTS
            val written = listOf(
                "PageValue(Dark, isLocked=true)",
                "PageValue(14, isLocked=false)",
                "PageValue(100, isLocked=false)",
            )
            val [mode, font, scale] = written
            "$appearance" shouldBe "AppearancePageState(colorMode=$mode, fontSize=$font, interfaceScale=$scale)"
            val german = PageLanguage(tag = "de", name = "Deutsch")
            val language = LanguagePageState(language = PageValue(null), languages = listOf(german))
            language.languages shouldBe listOf(PageLanguage(tag = "de", name = "German"))
            "$language" shouldBe "LanguagePageState(PageValue(nothing, isLocked=false))"
            "$german" shouldBe "PageLanguage(de)"
            val log = LogPageState(PageValue(LogLevel.Info))
            log.days shouldBe null
            log.mebibytes shouldBe null
            "$log" shouldBe "LogPageState(level=PageValue(Info, isLocked=false))"
        }

        test("is the same with the same value and the same lock") {
            val value = PageValue(value = POINTS, isLocked = true)
            value shouldBe PageValue(value = POINTS, isLocked = true)
            value.hashCode() shouldBe PageValue(value = POINTS, isLocked = true).hashCode()
            value shouldNotBe PageValue(POINTS)
            value shouldNotBe PageValue(value = PERCENT, isLocked = true)
            value.equals(POINTS) shouldBe false
        }
    }

    context("a kind of project and a language") {
        test("are the same by what names them") {
            val kind = ProjectKind(id = "a.b", title = Message.of("One"))
            setOf(kind, ProjectKind(id = "a.b", title = Message.of("Two"))).size shouldBe 1
            setOf(PageLanguage(tag = "de", name = "A"), PageLanguage(tag = "de", name = "B")).size shouldBe 1
            kind.equals("a.b") shouldBe false
        }
    }
})
