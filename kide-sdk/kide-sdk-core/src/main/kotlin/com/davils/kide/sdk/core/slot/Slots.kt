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

package com.davils.kide.sdk.core.slot

import com.davils.kide.sdk.core.page.appearance.AppearancePage
import com.davils.kide.sdk.core.page.creation.NewProjectPage
import com.davils.kide.sdk.core.page.home.HomePage
import com.davils.kide.sdk.core.page.language.LanguagePage
import com.davils.kide.sdk.core.page.log.LogPage
import com.davils.kide.sdk.core.page.project.ProjectsPage
import com.davils.kide.sdk.core.page.theme.ThemesPage

/**
 * The places on the pages of Kide where a plugin adds something with `inject`.
 *
 * What is added stands beside what Kide shows and never replaces it. Kide decides about the room: a toolbar and a row
 * have a fixed height, and a section has a largest height, up to which the content scrolls by its own means. Above
 * a section stand the picture and the name of the plugin. Several plugins follow each other in the order of their ids.
 *
 * @since 1.0.0
 */
public object Slots {
    /**
     * The places on the page with the projects.
     *
     * @since 1.0.0
     */
    public object Projects {
        /**
         * The end of the toolbar, for a button or two.
         *
         * @since 1.0.0
         */
        public val Toolbar: Slot<PageScope<ProjectsPage>> = Slot(id = "projects.toolbar")

        /**
         * The end of the row of each project, for a badge or a button.
         *
         * @since 1.0.0
         */
        public val Row: Slot<ProjectRowScope> = Slot(id = "projects.row")

        /**
         * A section of its own below the list.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<ProjectsPage>> = Slot(id = "projects.section")
    }

    /**
     * The places on the page that creates a project.
     *
     * @since 1.0.0
     */
    public object NewProject {
        /**
         * A section of its own below the fields.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<NewProjectPage>> = Slot(id = "creation.section")
    }

    /**
     * The places on the first page of a project.
     *
     * @since 1.0.0
     */
    public object Home {
        /**
         * The upper end of the page, for a button or two.
         *
         * @since 1.0.0
         */
        public val Toolbar: Slot<PageScope<HomePage>> = Slot(id = "home.toolbar")

        /**
         * A section of its own below what the page shows.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<HomePage>> = Slot(id = "home.section")
    }

    /**
     * The places on the page with the appearance in the settings.
     *
     * @since 1.0.0
     */
    public object Appearance {
        /**
         * A section of its own below the fields, hidden while the user searches.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<AppearancePage>> = Slot(id = "appearance.section")
    }

    /**
     * The places on the page with the themes in the settings.
     *
     * @since 1.0.0
     */
    public object Themes {
        /**
         * A section of its own below the themes, hidden while the user searches or edits a theme.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<ThemesPage>> = Slot(id = "themes.section")
    }

    /**
     * The places on the page with the language in the settings.
     *
     * @since 1.0.0
     */
    public object Language {
        /**
         * A section of its own below the fields, hidden while the user searches.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<LanguagePage>> = Slot(id = "language.section")
    }

    /**
     * The places on the page with the log in the settings.
     *
     * @since 1.0.0
     */
    public object Log {
        /**
         * A section of its own below the fields, hidden while the user searches.
         *
         * @since 1.0.0
         */
        public val Section: Slot<PageScope<LogPage>> = Slot(id = "log.section")
    }
}
