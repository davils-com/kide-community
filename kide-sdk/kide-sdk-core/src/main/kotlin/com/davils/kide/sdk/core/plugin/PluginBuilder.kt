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

package com.davils.kide.sdk.core.plugin

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kaddon.core.addon.Dependency
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.menubar.MenuBarBuilder
import com.davils.kide.sdk.core.menubar.internal.MenuBarLink
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.plugin.internal.NoticeChannel
import com.davils.kide.sdk.core.plugin.internal.PluginContext
import com.davils.kide.sdk.core.plugin.internal.PluginOffer
import com.davils.kide.sdk.core.plugin.internal.PluginResources
import com.davils.kide.sdk.core.plugin.internal.PluginState
import com.davils.kide.sdk.core.plugin.internal.TellingChannel
import com.davils.kide.sdk.core.plugin.internal.ToolBadge
import com.davils.kide.sdk.core.plugin.internal.missingCapability
import com.davils.kide.sdk.core.plugin.internal.servicesOf
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.project.template.ProjectTemplate
import com.davils.kide.sdk.core.project.template.ProjectTemplateBuilder
import com.davils.kide.sdk.core.project.template.ProjectTemplates
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.core.service.ServiceLife
import com.davils.kide.sdk.core.service.ServicesBuilder
import com.davils.kide.sdk.core.service.internal.isOffered
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kide.sdk.core.settings.SettingsPageBuilder
import com.davils.kide.sdk.core.settings.SettingsPages
import com.davils.kide.sdk.core.settings.SettingsRoute
import com.davils.kide.sdk.core.settings.topic.SettingsTopic
import com.davils.kide.sdk.core.settings.topic.topics
import com.davils.kide.sdk.core.slot.Injection
import com.davils.kide.sdk.core.slot.Injections
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kide.sdk.core.state.StateDefinition
import com.davils.kide.sdk.core.state.StateDefinitions
import com.davils.kide.sdk.core.state.StateFiles
import com.davils.kide.sdk.core.state.internal.OfferedState
import com.davils.kide.sdk.core.terminal.TerminalExchange
import com.davils.kide.sdk.core.terminal.TerminalParts
import com.davils.kide.sdk.core.terminal.TerminalProviders
import com.davils.kide.sdk.core.terminal.Terminals
import com.davils.kide.sdk.core.terminal.TerminalsBuilder
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.Configurations
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.kiro.application.addon.desktop.TrayEntries
import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.addon.desktop.tray.TrayMenuScope
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.navigation.Destinations
import com.davils.kiro.application.addon.navigation.MenuEntries
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.Themes
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuBuilder
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.DestinationBuilder
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.addon.navigation.workspace.ToolBuilder
import com.davils.kiro.application.addon.shortcut.ShortcutHandlings
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.shortcutHandling
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.descriptors.elementNames
import kotlin.reflect.KClass
import com.davils.kiro.application.addon.navigation.menu.menu as menuOf

private val TEMPLATE_ID: Regex = Regex("[a-z][a-z0-9-]*")

private val FOLDERS: AddonId = AddonId(DataFolders.ADDON)

private val ENVIRONMENT: AddonId = AddonId(PluginEnvironment.ADDON)

/**
 * Describes a [Plugin]: its state and what it adds to Kide. Everything it adds disappears when it is unloaded.
 *
 * It is used on one thread, while Kide loads the plugin.
 *
 * @param S the state of the plugin.
 * @property manifest the manifest of the plugin.
 * @since 1.0.0
 */
@DavilsDsl
public class PluginBuilder<S : Any> internal constructor(
    private val setup: AddonSetup<Unconfigured, Any>,
    public val manifest: AddonManifest,
    private val loader: ClassLoader,
) {
    private val state: PluginState<S> = PluginState()
    private var hasSettings: Boolean = false
    private var hasTray: Boolean = false
    private var hasMenuBar: Boolean = false
    private var hasTerminals: Boolean = false
    private var described: ServicesBuilder? = null
    private val failedEntries: TellingChannel<Message> = TellingChannel()
    private val router: Dependency<Router> by lazy { setup.requires(Navigation) }
    private val projects: Dependency<Projects> by lazy {
        setup.requires(id = AddonId(Projects.ADDON), type = Projects::class)
    }
    private val secrets: Dependency<Secrets> by lazy {
        setup.requires(id = AddonId(Secrets.ADDON), type = Secrets::class)
    }

    private val files: Dependency<StateFiles> by lazy {
        setup.requires(id = AddonId(StateFiles.ADDON), type = StateFiles::class)
    }

    private val exchange: Dependency<TerminalExchange> by lazy {
        setup.requires(id = AddonId(TerminalExchange.ADDON), type = TerminalExchange::class)
    }
    private val remembered: MutableSet<String> = mutableSetOf()

    private val slots: MutableSet<String> = mutableSetOf()
    private val themes: MutableSet<String> = mutableSetOf()
    private val badges: MutableList<ToolBadge<S>> = mutableListOf()
    private val running: S
        get() = checkNotNull(state.current.value) { "The plugin ${manifest.id} does not run" }
    private var start: (suspend PluginScope.() -> S)? = null
    private var stop: suspend (state: S) -> Unit = {}

    /**
     * Creates the state of the plugin, once each time it is loaded. A failure leaves the plugin unloaded and Kide
     * running.
     *
     * @param block creates the state.
     * @throws IllegalArgumentException if the plugin already declared its start.
     * @since 1.0.0
     */
    public fun start(block: suspend PluginScope.() -> S) {
        require(start == null) { "A plugin starts once" }
        start = block
    }

    /**
     * Closes what the state holds, before the scope of the plugin is cancelled.
     *
     * @param block gets the state.
     * @since 1.0.0
     */
    public fun stop(block: suspend (state: S) -> Unit) {
        stop = block
    }

    /**
     * Describes the services of the plugin: what it is made of, how long each part lives and what stands in for it in
     * a test. They are ready when [start] runs, and Kide closes them when the plugin is unloaded.
     *
     * ```
     * services {
     *     live { single<Git> { GitProcess(files = service()) } }
     *     mock { single<Git> { GitMock() } }
     *     perProject<Repository> { Repository(git = service(), project = service()) }
     * }
     * start { Commits(git = service()) }
     * page(HistoryRoute, id = "history", title = Texts.history) { _ -> HistoryPage(currentService<Repository>()) }
     * ```
     *
     * @param block describes the services.
     * @throws IllegalArgumentException if the plugin already described its services, or one of them is described twice,
     *   belongs to Kide or lives in a project without the capability `kide.projects`.
     * @since 1.0.0
     */
    public fun services(block: ServicesBuilder.() -> Unit) {
        require(described == null) { "A plugin describes its services once" }
        val builder = ServicesBuilder()
        builder.block()
        builder.entries.forEach { entry ->
            require(!entry.key.isOffered) { "The service ${entry.key} belongs to Kide" }
        }
        val isPerProject = builder.entries.any { entry -> entry.life == ServiceLife.Project }
        require(!isPerProject || Capabilities.PROJECTS in manifest.capabilities) {
            missingCapability(plugin = manifest.id, capability = Capabilities.PROJECTS)
        }
        described = builder
    }

    /**
     * Declares the settings of the plugin. Kide keeps them in the file `<id>.yaml` of its configuration, with `-` for
     * every `.` of the id of the plugin, and shows a page for them in the settings,
     * under the topic of the plugins.
     *
     * @param T the class of the settings, immutable and serializable.
     * @param defaults the settings the user did not change.
     * @param title the title of the page.
     * @param icon the icon of the page in the menu, that of a plugin unless another one is given.
     * @param topic what the page belongs to below the plugins, a dropdown it shares with other plugins, or `null`.
     * @param block describes the fields of the page.
     * @return the settings, for [start].
     * @throws IllegalArgumentException if the plugin already declared its settings, or a field breaks a rule.
     * @since 1.0.0
     */
    public inline fun <reified T> settings(
        defaults: T,
        title: Message,
        icon: IconKey = IconKey("puzzle"),
        topic: SettingsTopic? = null,
        noinline block: SettingsPageBuilder<T>.() -> Unit,
    ): PluginSettings<T> = settings(
        definition = configuration<T>(id = manifest.id.value.replace(oldChar = '.', newChar = '-')),
        defaults = defaults,
        title = title,
        icon = icon,
        topic = topic,
        block = block,
    )

    /**
     * Declares the settings of the plugin with a definition of its own, for migrations and rules between values.
     *
     * @param T the class of the settings, immutable and serializable.
     * @param definition the definition of the settings.
     * @param defaults the settings the user did not change.
     * @param title the title of the page.
     * @param icon the icon of the page in the menu, that of a plugin unless another one is given.
     * @param topic what the page belongs to below the plugins, a dropdown it shares with other plugins, or `null`.
     * @param block describes the fields of the page.
     * @return the settings, for [start].
     * @throws IllegalArgumentException if the plugin already declared its settings, or a field breaks a rule.
     * @since 1.0.0
     */
    public fun <T> settings(
        definition: ConfigDefinition<T>,
        defaults: T,
        title: Message,
        icon: IconKey = IconKey("puzzle"),
        topic: SettingsTopic? = null,
        block: SettingsPageBuilder<T>.() -> Unit,
    ): PluginSettings<T> {
        require(!hasSettings) { "A plugin declares its settings once" }
        hasSettings = true
        val names = definition.serializer.descriptor.elementNames
        val builder = SettingsPageBuilder<T>(names.toSet())
        builder.block()
        val page = SettingsPage(plugin = manifest.id, definition = definition, title = title, fields = builder.build())
        val configs = setup.requires(Config)
        val configuration = configurationOf(definition = definition, defaults = defaults) {
            onInvalid = OnInvalidText.Defaults
        }
        setup.extend(Configurations, configuration)
        setup.extend(SettingsPages, page)
        val route = SettingsRoute(manifest.id)
        val topics = listOfNotNull(SettingsTopic.Plugins, topic)
        menu(Menus.Settings) { topics(topics) { item(route = route, label = title, icon = icon) } }
        return PluginSettings(definition = definition, configs = configs)
    }

    /**
     * Remembers something for each project, outside its directory, such as what was open in it.
     *
     * The plugin needs the capability [Capabilities.PROJECTS]. A change of the type needs a new version of the
     * definition and a migration, as a file of an earlier version of the plugin is read again.
     *
     * @param T what is remembered.
     * @param definition what is remembered. Every value of it has a default.
     * @return the access to it, which is usable once the plugin starts.
     * @throws IllegalArgumentException if the plugin lacks the capability, or remembers the same definition already.
     * @since 1.0.0
     */
    public fun <T> state(definition: ConfigDefinition<T>): ProjectState<T> {
        require(Capabilities.PROJECTS in manifest.capabilities) {
            missingCapability(plugin = manifest.id, capability = Capabilities.PROJECTS)
        }
        require(remembered.add(definition.id)) { "The plugin already remembers ${definition.id}" }
        setup.extend(StateDefinitions, StateDefinition(plugin = manifest.id, definition = definition))
        return OfferedState(plugin = manifest.id, definition = definition, files = files)
    }

    /**
     * Adds a page.
     *
     * @param R the class of [route]; every page has a class of its own.
     * @param route the route that opens the page, an `object`.
     * @param id the id of the page within the plugin, a name in lower case such as `history`.
     * @param title the title of the page.
     * @param content draws the page from the state of the plugin.
     * @return the destination of the page, for [menu].
     * @throws com.davils.kore.core.validation.report.ValidationException if [id] breaks a rule.
     * @since 1.0.0
     */
    public inline fun <reified R : Route> page(
        route: R,
        id: String,
        title: Message,
        noinline content: @Composable (state: S) -> Unit,
    ): Destination<R, NoController> {
        val page = destination(
            id = idOf(id),
            path = pathOf(id),
            block = describedPage(route = route, title = title, content = content),
        )
        page(page)
        return page
    }

    /**
     * Adds a page with parameters or a controller, as Kiro describes it.
     *
     * @param destination the page; its id starts with the id of the plugin.
     * @throws IllegalArgumentException if the id of [destination] belongs to somebody else.
     * @since 1.0.0
     */
    public fun page(destination: Destination<*, *>) {
        require(destination.id.startsWith("${manifest.id}.")) { "The id of a page starts with the id of its plugin" }
        setup.extend(Destinations, destination)
    }

    /**
     * Adds a tool window: a page with an icon at the edge of every project, which the user opens and hides there, moves
     * to the other edge if [place] allows it, and takes out into a window of its own. It never becomes a tab.
     *
     * ```
     * val problems = toolWindow(
     *     route = ProblemsRoute,
     *     id = "problems",
     *     title = Texts.problems,
     *     icon = IconKey("bug"),
     *     place = ToolWindowPlace.Bottom,
     *     badge = { checks -> checks.count.map { count -> Badge.Count(count) } },
     * ) { checks -> ProblemsView(checks) }
     * menu(Menus.Main) { item(problems) }
     * ```
     *
     * What it shows belongs into the state of the plugin or into `rememberSaveable`: a plain `remember` starts anew
     * when the tool window moves into another window. A tool window with a controller is a [page] of its own with
     * `tool` in its description.
     *
     * @param R the class of [route]; every tool window has a class of its own.
     * @param route the route that opens the tool window, an `object`.
     * @param id the id of the tool window within the plugin, a name in lower case such as `problems`.
     * @param title the title of the tool window, also the name of its icon.
     * @param icon the icon.
     * @param place the edge it comes to first, and whether it may lie at the other one as well.
     * @param badge follows what stands at its icon, such as a count, or `null` for nothing. A flow that fails shows
     *   nothing.
     * @param actions draws buttons into its header, or `null` for none.
     * @param content draws the tool window from the state of the plugin.
     * @return the destination of the tool window, for [menu].
     * @throws com.davils.kore.core.validation.report.ValidationException if [id] breaks a rule.
     * @since 1.0.0
     */
    public inline fun <reified R : Route> toolWindow(
        route: R,
        id: String,
        title: Message,
        icon: IconKey,
        place: ToolWindowPlace = ToolWindowPlace.Right,
        noinline badge: ((state: S) -> Flow<Badge?>)? = null,
        noinline actions: (@Composable RowScope.(state: S) -> Unit)? = null,
        noinline content: @Composable (state: S) -> Unit,
    ): Destination<R, NoController> {
        val describePage = describedPage(route = route, title = title, content = content)
        val describeTool = describedTool(id = id, icon = icon, place = place, badge = badge, actions = actions)
        val page = destination<R, NoController>(id = idOf(id), path = pathOf(id)) {
            describePage()
            tool(describeTool)
        }
        page(page)
        return page
    }

    /**
     * Adds entries to a menu of Kide.
     *
     * @param key the menu, one of [com.davils.kide.sdk.core.Menus].
     * @param block describes the entries.
     * @since 1.0.0
     */
    public fun menu(key: MenuKey, block: MenuBuilder.() -> Unit) {
        setup.extend(MenuEntries, menuOf(key, block))
    }

    /**
     * Adds entries to the menu of the tray, between those of Kide. A single entry stands in the menu itself; two or
     * more share a submenu with the name of the plugin.
     *
     * The entries show while the plugin runs. They are described again when a Compose state they read changes, such as
     * one of [androidx.compose.runtime.mutableStateOf] in the state of the plugin. What an entry throws is contained.
     *
     * @param block declares the entries and gets the state of the plugin.
     * @throws IllegalArgumentException if the plugin already declared its entries of the tray.
     * @since 1.0.0
     */
    public fun tray(block: TrayMenuScope.(state: S) -> Unit) {
        require(!hasTray) { "A plugin declares its entries of the tray once" }
        hasTray = true
        val entry = TrayEntry { state.visible?.let { found -> group(manifest.name) { block(found) } } }
        setup.extend(TrayEntries, entry)
    }

    /**
     * Adds to the menu bar: entries to the menus of Kide, and menus of its own.
     *
     * ```
     * menuBar {
     *     into(MenuBarSection.ViewTools) { item(history) }
     *     menu(id = "git", title = Texts.git) {
     *         action(id = "commit", title = Texts.commit, isEnabled = { git -> git.hasChanges }) { git ->
     *             git.commit()
     *         }
     *         toggle(id = "blame", title = Texts.blame, isOn = { git -> git.isBlameShown }) { git, isOn ->
     *             git.showBlame(isOn)
     *         }
     *     }
     * }
     * ```
     *
     * On macOS the bar belongs to the system and is there for every window. On Windows and Linux it stands in the
     * title bar of a project. An entry gets the window it was chosen in with its project, and the state of the plugin.
     * What it throws is contained, and Kide tells the user which entry failed.
     *
     * @param block describes what the plugin adds.
     * @throws IllegalArgumentException if the plugin already described its part of the menu bar, or the part breaks a
     *   rule.
     * @since 1.0.0
     */
    public fun menuBar(block: MenuBarBuilder<S>.() -> Unit) {
        require(!hasMenuBar) { "A plugin describes its part of the menu bar once" }
        hasMenuBar = true
        val link = MenuBarLink(
            plugin = "${manifest.id}",
            state = state.current,
            windows = { router.get().windows },
            projects = projects::get,
            onFailure = failedEntries::tell,
            follow = ::followed,
        )
        setup.extend(MenuEntries, menuOf(Menus.Bar) { MenuBarBuilder(bar = this, link = link).block() })
    }

    /**
     * Adds a theme to those the user can choose in the settings. While the plugin does not run, Kide shows its own in
     * place of it.
     *
     * ```
     * theme(
     *     id = "night-meadow",
     *     scheme = ColorScheme(name = "Night meadow", isDark = true, base = mapOf(BaseColor.Accent to Mint)),
     * )
     * ```
     *
     * @param id the id of the theme within the plugin, a name in lower case such as `night-meadow`.
     * @param scheme its name, the appearance it is made for and its colors.
     * @throws IllegalArgumentException if [id] is not valid or the plugin already added a theme with it.
     * @since 1.0.0
     */
    public fun theme(id: String, scheme: ColorScheme) {
        require(TEMPLATE_ID.matches(id)) { "The id of a theme consists of lower-case letters, digits and hyphens" }
        require(themes.add(id)) { "The plugin already added the theme $id" }
        setup.extend(Themes, ThemeEntry(id = idOf(id), scheme = scheme, origin = ThemeOrigin.Application))
    }

    /**
     * Adds something to a page of Kide, beside what stands there.
     *
     * ```
     * inject(Slots.Projects.Toolbar) { notes ->
     *     Button(onClick = { page.search(notes.topic) }) { Text("Notes") }
     * }
     * ```
     *
     * The content reads what the page shows and changes it through the `page` it gets, for which the manifest names
     * the capability `kide.pages`. It shows while the plugin runs. If it throws, Kide builds the window again without
     * what this plugin adds to pages, until the plugin is switched on again.
     *
     * @param C what the content gets.
     * @param slot the place, one of [com.davils.kide.sdk.core.slot.Slots].
     * @param content draws what the plugin adds and gets the state of the plugin.
     * @throws IllegalArgumentException if the plugin already added something to [slot].
     * @since 1.0.0
     */
    public fun <C : Any> inject(slot: Slot<C>, content: @Composable C.(state: S) -> Unit) {
        require(slots.add(slot.id)) { "A plugin adds to ${slot.id} once" }
        val injection = Injection(
            manifest = manifest,
            slot = slot,
            loader = loader,
            isRunning = { state.visible != null },
        ) {
            state.visible?.let { found ->
                PluginResources(loader = loader, services = state.services) { content(found) }
            }
        }
        setup.extend(Injections, injection)
    }

    /**
     * Handles a shortcut, which the user can rebind like every shortcut of Kide.
     *
     * @param action the action with its default keys; its id starts with the id of the plugin.
     * @param onTrigger gets the state of the plugin.
     * @throws IllegalArgumentException if the id of [action] belongs to somebody else.
     * @since 1.0.0
     */
    public fun shortcut(action: ShortcutAction, onTrigger: suspend (state: S) -> Unit) {
        require(action.id.startsWith("${manifest.id}.")) { "The id of a shortcut starts with the id of its plugin" }
        val _ = setup.requires(Shortcuts)
        val handling = shortcutHandling(action) {
            state.current.value?.let { found -> onTrigger(found) }
        }
        setup.extend(ShortcutHandlings, handling)
    }

    /**
     * Adds profiles, snippets and kinds of links to all terminals, or offers the terminals themselves.
     *
     * @param block describes the additions and the offer.
     * @throws IllegalArgumentException if the plugin lacks [Capabilities.TERMINALS] or adds to the terminals twice.
     * @since 1.0.0
     */
    public fun terminals(block: TerminalsBuilder<S>.() -> Unit) {
        require(Capabilities.TERMINALS in manifest.capabilities) {
            missingCapability(plugin = manifest.id, capability = Capabilities.TERMINALS)
        }
        require(!hasTerminals) { "A plugin adds to the terminals once" }
        hasTerminals = true
        val builder = TerminalsBuilder(owner = "${manifest.id}", state = { state.current.value })
        builder.block()
        builder.additions.forEach { addition -> setup.extend(TerminalParts, addition) }
        val provide = builder.offer ?: return
        val provider: () -> Terminals? = { state.services?.let(provide) }
        setup.extend(TerminalProviders, provider)
    }

    /**
     * Offers a kind of project to whoever creates one. The plugin describes the files and Kide writes them, all or
     * none.
     *
     * @param id the id of the template within the plugin, a name in lower case such as `library`.
     * @param title what the user reads.
     * @param description what explains the template, or `null`.
     * @param icon the icon of the template.
     * @param files describes the files each time a project is created and gets the state of the plugin. What it throws
     *   is contained, and nothing is created.
     * @throws IllegalArgumentException if [id] breaks the rule.
     * @since 1.0.0
     */
    public fun projectTemplate(
        id: String,
        title: Message,
        description: Message? = null,
        icon: IconKey = IconKey("folder"),
        files: suspend ProjectTemplateBuilder.(state: S) -> Unit,
    ) {
        require(TEMPLATE_ID.matches(id)) { "The id of a template is a name in lower case" }
        val template = ProjectTemplate(
            id = idOf(id),
            title = title,
            description = description,
            icon = icon,
            describe = { files(this@PluginBuilder.running) },
        )
        setup.extend(ProjectTemplates, template)
    }

    /**
     * Requires another plugin, which the manifest names under `dependencies`.
     *
     * @param D the class of the state of the other plugin, from a package it names under `exports`.
     * @param id the id of the other plugin.
     * @param type the class of its state.
     * @return the state of the other plugin, once this one starts.
     * @since 1.0.0
     */
    public fun <D : Any> requires(id: String, type: KClass<D>): Dependency<D> =
        setup.requires(id = AddonId(id), type = type)

    @PublishedApi
    internal fun <R : Route> describedPage(
        route: R,
        title: Message,
        content: @Composable (state: S) -> Unit,
    ): DestinationBuilder<R, NoController>.() -> Unit = {
        decode { route }
        title { _ -> title }
        content { _ -> this@PluginBuilder.Content(content) }
    }

    @PublishedApi
    internal fun idOf(id: String): String = "${manifest.id}.$id"

    @PublishedApi
    internal fun pathOf(id: String): String = "plugins/${manifest.id}/$id"

    @PublishedApi
    internal fun describedTool(
        id: String,
        icon: IconKey,
        place: ToolWindowPlace,
        badge: ((state: S) -> Flow<Badge?>)?,
        actions: (@Composable RowScope.(state: S) -> Unit)?,
    ): ToolBuilder<NoController>.() -> Unit {
        val followed = badge?.let { find -> followed(owner = idOf(id), find = find) }
        return {
            this.icon = icon
            this.edge = place.edge
            this.edges = place.edges
            this.badge = followed
            actions?.let { draw -> actions { _ -> this@PluginBuilder.Content { found -> draw(found) } } }
        }
    }

    @Composable
    private fun Content(content: @Composable (state: S) -> Unit) {
        PluginResources(loader = loader, services = state.services) {
            state.visible?.let { found -> content(found) }
        }
    }

    internal fun complete() {
        val create = checkNotNull(start) { "The plugin ${manifest.id} declares no start" }
        val windows = router
        val disk = setup.requires(FileSystem)
        val opened = projects.takeIf { Capabilities.PROJECTS in manifest.capabilities }
        val kept = secrets.takeIf { Capabilities.SECRETS in manifest.capabilities }
        val shared = exchange.takeIf { Capabilities.TERMINALS in manifest.capabilities }
        val close = stop
        val notices = TellingChannel<Notice>()
        manifest.capabilities.forEach(setup::uses)
        val handle =
            PluginHandle(manifest = manifest, loader = loader, notices = notices.told, failures = failedEntries.told)
        setup.extend(PluginHandles, handle)
        setup.start {
            val offer = PluginOffer(
                addon = this,
                manifest = manifest,
                windows = windows.get().windows,
                notices = NoticeChannel(notices),
                shared = disk,
                opened = opened,
                kept = kept,
                folders = addons.find(FOLDERS, DataFolders::class),
                exchange = shared,
            )
            val environment = addons.find(ENVIRONMENT, PluginEnvironment::class) ?: PluginEnvironment()
            val services = environment.servicesOf(offer = offer, described = described ?: ServicesBuilder())
            state.serve(services)
            val created = state.open { services.opened { PluginContext(offer, services).create() } }
            badges.forEach { badge -> scope.launch { badge.follow(state = created, log = logger) } }
            created
        }
        setup.stop { _ ->
            state.close(close)
            state.services?.close()
            state.serve(null)
            notices.close()
            failedEntries.close()
        }
    }

    private fun followed(owner: String, find: (state: S) -> Flow<Badge?>): StateFlow<Badge?> {
        val badge = ToolBadge(owner = owner, find = find)
        badges += badge
        return badge.shown
    }
}
