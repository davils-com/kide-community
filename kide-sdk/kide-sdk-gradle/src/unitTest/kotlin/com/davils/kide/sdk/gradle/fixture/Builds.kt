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

package com.davils.kide.sdk.gradle.fixture

import com.davils.kide.sdk.gradle.RELEASE
import org.gradle.testkit.runner.GradleRunner
import java.io.File

private const val APPLIED: String = """    id("com.davils"""

private const val COMPOSE: String = """    id("org.jetbrains.kotlin.plugin.compose")"""

private const val PLACE: String = "src/main/resources/META-INF/kide/plugin.yaml"

private const val SOURCE: String = "src/main/java/com/acme/ping/PingPlugin.java"

private const val COMPOSED: String = """
package com.acme.ping

import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text

object PingRoute : Route

class PingPlugin : Plugin<StringBuilder>({
    start { StringBuilder() }

    val page = page(PingRoute, id = "ping", title = Message.of("Ping")) { answers ->
        Button(onClick = { answers.append("pong") }) { Text("Ping") }
    }
    menu(Menus.Main) { item(page) }
})
"""

private val MODULES: List<String> = listOf("archive", "core", "testing")

private val classpath: List<File>
    get() {
        val entries = System.getProperty("java.class.path").split(File.pathSeparator)
        return entries.map(::File).filterNot { file -> file.name.startsWith("gradle-api") }
    }

private val script: String
    get() {
        val files = classpath.joinToString { file -> "\"${file.invariantSeparatorsPath}\"" }
        val lines = listOf(
            "plugins {",
            "    id(\"org.jetbrains.kotlin.jvm\")",
            "    id(\"com.davils.kide.plugin\")",
            "}",
            "version = \"1.0.0\"",
            "repositories { maven { url = uri(\"repository\") } }",
            "dependencies { \"kidePackaging\"(files($files)) }",
        )
        return lines.joinToString(separator = "\n")
    }

internal fun File.pluginBuild(sdk: String = "^1.0"): File {
    MODULES.forEach { name -> publish("com.davils:kide-sdk-$name:$RELEASE") }
    val lines = listOf(
        "id: com.acme.ping",
        "name: Ping",
        "version: 1.0.0",
        "entry: com.acme.ping.PingPlugin",
        "sdk: $sdk",
    )
    return tree(
        mapOf(
            "settings.gradle.kts" to "rootProject.name = \"ping\"",
            "build.gradle.kts" to script,
            "gradle.properties" to "kotlin.stdlib.default.dependency=false",
            PLACE to lines.joinToString(separator = "\n"),
            SOURCE to "package com.acme.ping; public class PingPlugin { }",
        ),
    )
}

internal fun File.composeBuild(): File {
    val root = pluginBuild()
    val files = classpath.joinToString { file -> "\"${file.invariantSeparatorsPath}\"" }
    val lines = listOf(
        script.replace(oldValue = APPLIED, newValue = "$COMPOSE\n$APPLIED"),
        "repositories { mavenCentral() }",
        "dependencies { \"compileOnly\"(files($files)) }",
    )
    root.resolve(SOURCE).delete()
    return root.tree(
        mapOf(
            "build.gradle.kts" to lines.joinToString(separator = "\n"),
            "src/main/kotlin/com/acme/ping/PingPlugin.kt" to COMPOSED,
        ),
    )
}

internal fun File.runner(vararg arguments: String): GradleRunner {
    val runner = GradleRunner.create()
    val placed = runner.withProjectDir(this).withPluginClasspath(classpath)
    return placed.withDebug(true).withArguments(arguments.toList())
}
