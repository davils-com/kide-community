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

package com.davils.kide.sdk.testing.page

import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.page.PageValue
import com.davils.kide.sdk.core.page.appearance.AppearancePageState
import com.davils.kide.sdk.core.page.creation.NewProjectPageState
import com.davils.kide.sdk.core.page.home.HomePageState
import com.davils.kide.sdk.core.page.language.LanguagePageState
import com.davils.kide.sdk.core.page.language.PageLanguage
import com.davils.kide.sdk.core.page.log.LogPageState
import com.davils.kide.sdk.core.page.project.ProjectsPageState
import com.davils.kide.sdk.core.page.theme.ThemesPageState
import com.davils.kide.sdk.core.project.Project
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kore.kheck.LogLevel

private const val POINTS: Int = 14
private const val PERCENT: Int = 100

/**
 * The pages of Kide a plugin adds to, as [com.davils.kide.sdk.testing.PluginTest.Added] hands them to it.
 *
 * @since 1.0.0
 */
public class TestPages internal constructor() {
    /**
     * The page with the projects, at first without any.
     *
     * @since 1.0.0
     */
    public val projects: TestPage<ProjectsPageState> = TestPage(ProjectsPageState(projects = emptyList()))

    /**
     * The page that creates a project, at first with empty fields.
     *
     * @since 1.0.0
     */
    public val newProject: TestPage<NewProjectPageState> = TestPage(NewProjectPageState(name = "", location = ""))

    /**
     * The first page of a project, at first of one that has no files.
     *
     * @since 1.0.0
     */
    public val home: TestPage<HomePageState> = TestPage(
        HomePageState(Project(name = "Project", root = Path.parse("project-1://"))),
    )

    /**
     * The page with the appearance, at first as Kide has it without settings.
     *
     * @since 1.0.0
     */
    public val appearance: TestPage<AppearancePageState> = TestPage(
        AppearancePageState(
            colorMode = PageValue(ColorMode.System),
            fontSize = PageValue(POINTS),
            interfaceScale = PageValue(PERCENT),
            fontSizes = POINTS..POINTS + POINTS,
            interfaceScales = listOf(PERCENT, PERCENT + PERCENT),
        ),
    )

    /**
     * The page with the themes, at first without any.
     *
     * @since 1.0.0
     */
    public val themes: TestPage<ThemesPageState> = TestPage(ThemesPageState(themes = emptyList()))

    /**
     * The page with the language, at first in English.
     *
     * @since 1.0.0
     */
    public val language: TestPage<LanguagePageState> = TestPage(
        LanguagePageState(
            language = PageValue(null),
            languages = listOf(PageLanguage(tag = "en", name = "English")),
        ),
    )

    /**
     * The page with the log, at first without a file.
     *
     * @since 1.0.0
     */
    public val log: TestPage<LogPageState> = TestPage(LogPageState(PageValue(LogLevel.Info)))
}
