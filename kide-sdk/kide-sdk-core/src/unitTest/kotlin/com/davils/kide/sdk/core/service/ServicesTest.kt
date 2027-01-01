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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.manifest.AddonManifest
import com.davils.katalog.core.FileSystem
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.SharedProjects
import com.davils.kide.sdk.core.fixture.SharedProjectsAddon
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.service.Book
import com.davils.kide.sdk.core.fixture.service.SHELF
import com.davils.kide.sdk.core.fixture.service.offer
import com.davils.kide.sdk.core.fixture.service.shelf
import com.davils.kide.sdk.core.fixture.service.shelfPlugin
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kide.sdk.core.plugin.PluginBuilder
import com.davils.kide.sdk.core.plugin.PluginData
import com.davils.kide.sdk.core.plugin.PluginEnvironment
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.kheck.Logger
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeSameInstanceAs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val FILES: String = "kide.files"
private const val PROJECTS: String = "kide.projects"
private const val OLD: String = "old"
private const val NEW: String = "new"
private val PATIENCE: Duration = 5.seconds
private val SHORT: Duration = 1.milliseconds

private val REFUSED: Map<String, PluginBuilder<*>.() -> Unit> = mapOf(
    "describes its services once" to { repeat(2) { services { } } },
    "The service Book is described twice" to { services { repeat(2) { single { Book(OLD) } } } },
    "The service Book old is described twice" to {
        services {
            single(name = OLD) { Book(OLD) }
            mock { factory(name = OLD) { Book(NEW) } }
        }
    },
    "The service Projects belongs to Kide" to { services { single<Projects> { SharedProjects() } } },
    "does not have the capability $PROJECTS" to { services { perProject { Book(OLD) } } },
    "holds no other variant" to { services { live { mock { } } } },
    "holds no other variant of its kind" to { services { on(HostSystem.Linux) { on(HostSystem.MacOs) { } } } },
    "names a system" to { services { on { } } },
)

private fun TestNavigation.projects(): SharedProjects {
    val found = host.addons.find(SharedProjectsAddon)
    return found.shouldNotBeNull()
}

class ServicesTest : FunSpec({
    context("the services of a plugin") {
        test("live as long as they are described to") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf {
                    services {
                        single { Book(OLD) }
                        single(name = NEW, expiry = SHORT) { Book(NEW) }
                        factory(name = "each") { Book("${service<Book>()} again") }
                    }
                }
                val plugin = shelf.plugin
                plugin.service<Book>() shouldBeSameInstanceAs plugin.service<Book>()
                plugin.service<Book>("each").title shouldBe "old again"
                plugin.service<Book>("each") shouldNotBeSameInstanceAs plugin.service<Book>("each")
                val first = plugin.service<Book>(NEW)
                eventually(PATIENCE) { plugin.service<Book>(NEW) shouldNotBeSameInstanceAs first }
            }
        }

        test("are there before the start, and are closed with the plugin") {
            val early = Book(OLD)
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf {
                    services {
                        early(close = Book::close) {
                            delay(SHORT)
                            early
                        }
                    }
                }
                shelf.plugin.service<Book>() shouldBeSameInstanceAs early
                early.isClosed shouldBe false
                navigation.unload(AddonId(SHELF))?.isClean shouldBe true
                early.isClosed shouldBe true
                val gone = shouldThrow<IllegalStateException> { shelf.plugin.service<Book>() }
                gone.message shouldBe "The plugin $SHELF does not run"
            }
        }

        test("work in a scope that ends with them") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf { services { factory { scope } } }
                val scope = shelf.plugin.service<CoroutineScope>()
                scope.isActive shouldBe true
                val _ = navigation.unload(AddonId(SHELF))
                scope.isActive shouldBe false
            }
        }

        test("are closed when the plugin does not start") {
            val early = Book(OLD)
            hosted(root = tempdir()) { navigation ->
                val plugin = shelfPlugin {
                    services {
                        early(close = Book::close) { early }
                        early<String> { error("broken") }
                    }
                }
                val failure = navigation.host.load(plugin).failureOrNull()
                failure shouldNotBe null
            }
        }

        test("may fail to close without keeping the plugin") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf {
                    services { single(close = { _ -> error("stuck") }) { Book(OLD) } }
                }
                val _ = shelf.plugin.service<Book>()
                navigation.unload(AddonId(SHELF)) shouldNotBe null
                navigation.host.addons.find(AddonId(SHELF), Any::class) shouldBe null
            }
        }
    }

    context("what Kide offers") {
        test("is found like a service of the plugin") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(FILES, PROJECTS) {}
                val plugin = shelf.plugin
                plugin.service<Projects>() shouldBeSameInstanceAs navigation.projects()
                plugin.service<FileSystem>() shouldBeSameInstanceAs plugin.files
                plugin.service<Notices>() shouldBeSameInstanceAs plugin.notices
                plugin.service<Logger>() shouldBeSameInstanceAs plugin.log
                plugin.service<WindowRouter>() shouldBeSameInstanceAs plugin.windows
                plugin.service<AddonManifest>().id shouldBe AddonId(SHELF)
                val data = plugin.service<PluginData>()
                data.path shouldBe plugin.data
                data.folder shouldBe null
                "$data" shouldContain SHELF
            }
        }

        test("needs the capability the plugin names") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf {
                    services { single { Book("${service<FileSystem>()}") } }
                }
                val refused = shouldThrow<IllegalStateException> { shelf.plugin.service<Projects>() }
                refused.message shouldContain "does not have the capability $PROJECTS"
                val failed = shouldThrow<IllegalStateException> { shelf.plugin.service<Book>() }
                failed.message shouldContain "The service Book cannot be created"
                failed.message shouldContain "does not have the capability $FILES"
            }
        }

        test("says what is not there") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(PROJECTS) { services { perProject { Book(OLD) } } }
                val absent = shouldThrow<IllegalStateException> { shelf.plugin.service<Book>(NEW) }
                absent.message shouldBe "The plugin $SHELF has no service Book new"
                val elsewhere = shouldThrow<IllegalStateException> { shelf.plugin.service<Book>() }
                elsewhere.message shouldContain "The service Book belongs to a project or a window"
            }
        }
    }

    context("the services of a place") {
        test("belong to one project and end with it") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(PROJECTS) {
                    services { perProject(close = Book::close) { Book(service<Project>().name) } }
                }
                val services = shelf.plugin
                val nori = navigation.projects().show("Nori")
                val book = services.of(nori).service<Book>()
                book.title shouldBe "Nori"
                services.of(nori).service<Book>() shouldBeSameInstanceAs book
                val inside = services.of(nori)
                inside.of(nori).service<Book>() shouldBeSameInstanceAs book
                navigation.projects().close()
                eventually(PATIENCE) { book.isClosed shouldBe true }
                val closed = shouldThrow<IllegalStateException> { services.of(nori) }
                closed.message shouldBe "The project Nori is not open"
            }
        }

        test("belong to one window, which knows its project") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(PROJECTS) {
                    services {
                        perProject { service<Project>().name }
                        perWindow(close = Book::close) { Book("${service<WindowHandle>().id} of ${service<String>()}") }
                    }
                }
                val _ = navigation.projects().show("Nori")
                val window = navigation.awaitWindow(HomeWindow)
                val services = shelf.plugin
                val book = services.of(window).service<Book>()
                book.title shouldBe "${window.id} of Nori"
                val inside = services.of(window)
                inside.of(window).service<Book>() shouldBeSameInstanceAs book
                navigation.router.windows.close(window)
                eventually(PATIENCE) { book.isClosed shouldBe true }
                val closed = shouldThrow<IllegalStateException> { services.of(window) }
                closed.message shouldBe "The window is closed"
            }
        }

        test("need no project") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf { services { perWindow { Book("${service<WindowHandle>().id}") } } }
                val window = navigation.awaitWindow(HomeWindow)
                val services = shelf.plugin.of(window)
                val book = services.service<Book>()
                book.title shouldBe "${window.id}"
            }
        }
    }

    context("several services of one type") {
        test("are found together where they live") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(PROJECTS) {
                    services {
                        single(name = NEW) { Book(NEW) }
                        perProject(name = "project") { Book(service<Project>().name) }
                        single { Book(OLD) }
                    }
                }
                val plugin = shelf.plugin
                plugin.allServices<Book>().map { book -> book.title } shouldBe listOf(NEW, OLD)
                val nori = plugin.of(navigation.projects().show("Nori"))
                nori.allServices<Book>().map { book -> book.title } shouldBe listOf(NEW, "Nori", OLD)
                plugin.allServices<String>() shouldBe emptyList()
            }
        }
    }

    context("a session") {
        test("has services of its own and sees those around it") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(PROJECTS) {
                    services {
                        perProject { service<Project>().name }
                        perSession(close = Book::close) { Book(service<String>()) }
                    }
                }
                val nori = shelf.plugin.of(navigation.projects().show("Nori"))
                val first = nori.openSession()
                val second = nori.openSession()
                val book = first.service<Book>()
                book.title shouldBe "Nori"
                first.service<Book>() shouldBeSameInstanceAs book
                second.service<Book>() shouldNotBeSameInstanceAs book
                first.close()
                first.close()
                book.isClosed shouldBe true
                val other = second.service<Book>()
                other.isClosed shouldBe false
                navigation.projects().close()
                eventually(PATIENCE) { other.isClosed shouldBe true }
                "$second" shouldBe "ServiceSession"
            }
        }

        test("ends with the plugin") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf { services { perSession(close = Book::close) { Book(OLD) } } }
                val session = shelf.plugin.openSession()
                val book = session.service<Book>()
                navigation.unload(AddonId(SHELF))?.isClean shouldBe true
                book.isClosed shouldBe true
                session.close()
            }
        }

        test("ends with its window") {
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf { services { perSession(close = Book::close) { Book(OLD) } } }
                val window = navigation.awaitWindow(HomeWindow)
                val inside = shelf.plugin.of(window).openSession()
                val outside = shelf.plugin.openSession()
                val books = listOf(inside, outside).map { session -> session.service<Book>() }
                navigation.router.windows.close(window)
                eventually(PATIENCE) { books.first().isClosed shouldBe true }
                books.last().isClosed shouldBe false
            }
        }
    }

    context("another host") {
        test("chooses what fits the operating system") {
            val chosen = mutableListOf<String>()
            HostSystem.entries.forEach { system ->
                hosted(root = tempdir()) { navigation ->
                    navigation.offer(PluginEnvironment(system = system))
                    val shelf = navigation.shelf {
                        services {
                            on(HostSystem.MacOs, HostSystem.Linux) { live { single { Book(OLD) } } }
                            on(HostSystem.Windows, HostSystem.Other) { single { Book(NEW) } }
                        }
                    }
                    chosen += shelf.plugin.service<Book>().title
                }
            }
            chosen shouldBe listOf(OLD, OLD, NEW, NEW)
            val names = listOf("Mac OS X", "Linux", "Windows 11", "FreeBSD")
            names.map(HostSystem::of) shouldBe HostSystem.entries.toList()
        }

        test("chooses the variant") {
            val chosen = mutableListOf<String>()
            ServiceMode.entries.forEach { mode ->
                hosted(root = tempdir()) { navigation ->
                    navigation.offer(PluginEnvironment(mode))
                    val shelf = navigation.shelf {
                        services {
                            live { single { Book(OLD) } }
                            mock { single { Book(NEW) } }
                        }
                    }
                    chosen += shelf.plugin.service<Book>().title
                }
            }
            chosen shouldBe listOf(OLD, NEW)
        }

        test("replaces services of the plugin and of Kide, and sees them") {
            hosted(root = tempdir()) { navigation ->
                val seen = mutableListOf<Services>()
                val projects = SharedProjects()
                val replaced: ServicesBuilder.() -> Unit = {
                    single { Book(NEW) }
                    single<Projects> { projects }
                }
                navigation.offer(PluginEnvironment(replacements = replaced, onServices = seen::add))
                val shelf = navigation.shelf { services { single { Book(OLD) } } }
                shelf.plugin.service<Book>().title shouldBe NEW
                shelf.plugin.service<Projects>() shouldBeSameInstanceAs projects
                val [services] = seen
                services.service<Book>() shouldBeSameInstanceAs shelf.plugin.service<Book>()
            }
        }
    }

    context("a description") {
        REFUSED.forEach { [reason, describe] ->
            test("is refused: $reason") {
                hosted(root = tempdir()) { navigation ->
                    val _ = navigation.shelf {
                        val refused = shouldThrow<IllegalArgumentException> { describe() }
                        refused.message shouldContain reason
                    }
                }
            }
        }

        test("tells nothing about what it creates") {
            val builder = ServicesBuilder()
            builder.single { Book(OLD) }
            "$builder" shouldBe "ServicesBuilder(services=1)"
            "${PluginEnvironment(ServiceMode.Mock)}" shouldBe "PluginEnvironment(Mock)"
        }
    }
})
