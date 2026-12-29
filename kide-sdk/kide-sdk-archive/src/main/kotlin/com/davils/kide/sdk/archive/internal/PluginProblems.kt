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

package com.davils.kide.sdk.archive.internal

import com.davils.kaddon.archive.Archive
import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.archive.RELEASE
import com.davils.kide.sdk.manifest.PluginManifests
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kide.sdk.manifest.icon.PluginIcons
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion

internal fun problemsOf(archive: Archive, projectVersion: String?): List<String> {
    val manifest = archive.manifest
    return listOfNotNull(
        sdkProblemOf(manifest),
        versionProblemOf(manifest, projectVersion),
        entryProblemOf(archive),
        iconProblemOf(archive),
        packageProblemOf(archive),
    )
}

private fun sdkProblemOf(manifest: AddonManifest): String? {
    val versions = manifest.host ?: return null
    val isOffered = versions.contains(SemanticVersion.parse(RELEASE))
    return "The sdk $versions does not include $RELEASE, which it is built with".takeUnless { isOffered }
}

private fun versionProblemOf(manifest: AddonManifest, projectVersion: String?): String? {
    val expected = projectVersion ?: return null
    val version = manifest.version.toString()
    val isSame = expected == version
    return "The version $version in ${PluginManifests.PATH} is not $expected of the project".takeUnless { isSame }
}

private fun entryProblemOf(archive: Archive): String? {
    val entry = archive.manifest.entry
    val name = "${entry.replace(oldChar = '.', newChar = '/')}.class"
    return "The entry $entry is no class of the plugin".takeUnless { name in archive.entries }
}

private fun iconProblemOf(archive: Archive): String? {
    val icon = archive.entries[PluginIcons.PATH] ?: return null
    val failure = PluginIcon.read(icon).failureOrNull()
    return failure?.let { found -> "Kide cannot show ${PluginIcons.PATH}: $found" }
}

private fun packageProblemOf(archive: Archive): String? {
    val name = archive.entries.keys.firstOrNull(::isShared) ?: return null
    return "The class $name lies in a package of Kide"
}
