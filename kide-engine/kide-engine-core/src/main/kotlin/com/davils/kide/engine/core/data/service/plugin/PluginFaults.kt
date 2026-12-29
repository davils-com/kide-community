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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.archive.ArchiveFailure
import com.davils.kaddon.archive.verification.VerificationFailure
import com.davils.kaddon.core.UnloadFailure
import com.davils.kaddon.loader.ArchiveLoadFailure
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault

internal fun faultOf(failure: ArchiveFailure): PluginFault = when (failure) {
    is ArchiveFailure.OverLimit -> PluginFault(FaultKind.TooLarge)

    is ArchiveFailure.MissingManifest,
    is ArchiveFailure.InvalidManifest,
    -> PluginFault(FaultKind.NoPlugin)

    is ArchiveFailure.Unreadable,
    is ArchiveFailure.Faulted,
    is ArchiveFailure.Malformed,
    is ArchiveFailure.Encrypted,
    is ArchiveFailure.InvalidName,
    is ArchiveFailure.Duplicate,
    is ArchiveFailure.Collision,
    is ArchiveFailure.Nested,
    -> PluginFault(FaultKind.Unreadable)
}

internal fun faultOf(failure: VerificationFailure): PluginFault = when (failure) {
    is VerificationFailure.Unsigned -> PluginFault(FaultKind.Unsigned)

    is VerificationFailure.Expired -> PluginFault(FaultKind.Expired)

    is VerificationFailure.Revoked -> PluginFault(FaultKind.Blocked)

    is VerificationFailure.Untrusted,
    is VerificationFailure.NotPinned,
    is VerificationFailure.NoneAccepted,
    is VerificationFailure.Faulted,
    -> PluginFault(FaultKind.Untrusted)

    is VerificationFailure.TooManySigners,
    is VerificationFailure.Malformed,
    is VerificationFailure.SignatureRefused,
    is VerificationFailure.Tampered,
    is VerificationFailure.UnknownEntry,
    is VerificationFailure.MissingEntry,
    is VerificationFailure.PartiallySigned,
    is VerificationFailure.MixedSigners,
    -> PluginFault(FaultKind.Altered)
}

internal fun faultOf(failure: ArchiveLoadFailure): PluginFault = when (failure) {
    is ArchiveLoadFailure.NotRead -> {
        faultOf(failure.failure)
    }

    is ArchiveLoadFailure.NotVerified -> {
        faultOf(failure.failure)
    }

    is ArchiveLoadFailure.IncompatibleApi,
    is ArchiveLoadFailure.IncompatibleHost,
    is ArchiveLoadFailure.RequiresProcess,
    -> {
        PluginFault(FaultKind.Incompatible)
    }

    is ArchiveLoadFailure.MissingDependency -> {
        PluginFault(FaultKind.MissingPlugin, plugins = listOf(failure.dependency.value))
    }

    is ArchiveLoadFailure.IncompatibleDependency -> {
        PluginFault(FaultKind.MissingPlugin, plugins = listOf(failure.dependency.value))
    }

    is ArchiveLoadFailure.Duplicate,
    is ArchiveLoadFailure.Busy,
    is ArchiveLoadFailure.MalformedJarManifest,
    is ArchiveLoadFailure.Conflict,
    is ArchiveLoadFailure.UnreadableSigners,
    is ArchiveLoadFailure.InvalidEntry,
    is ArchiveLoadFailure.EntryFailed,
    is ArchiveLoadFailure.WrongAddon,
    is ArchiveLoadFailure.NotLoaded,
    -> {
        PluginFault(FaultKind.Failed)
    }
}

internal fun faultOf(failure: UnloadFailure): PluginFault {
    val needed = failure as? UnloadFailure.HasDependents ?: return PluginFault(FaultKind.Failed)
    return PluginFault(FaultKind.StillNeeded, plugins = needed.dependents.map { id -> id.value })
}
