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

package com.davils.kide.engine.core.infrastructure.archive

import com.davils.kaddon.archive.Archive
import com.davils.kaddon.archive.verification.ArchiveVerifier
import com.davils.kaddon.archive.verification.ArchiveVerifiers
import com.davils.kaddon.archive.verification.SignedArchiveVerifier
import com.davils.kaddon.archive.verification.Verification
import com.davils.kaddon.archive.verification.VerificationFailure
import com.davils.konfetti.core.EventBus
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.encoding.Hex
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.x509.Certificate
import com.davils.krypt.x509.Certificates
import com.davils.krypt.x509.path.TrustAnchor

private const val UNSIGNED: String = "The settings or the start of Kide allow unsigned plugins"

internal class PublisherVerifier(private val trust: PublisherTrust, events: EventBus) : ArchiveVerifier {
    private val certificates: Certificates = Certificates(Crypto())
    private val signed: ArchiveVerifier = verifierOf(trust::anchors)
    private val unsigned: ArchiveVerifier = ArchiveVerifiers.unverified(reason = UNSIGNED, events = events)

    override suspend fun verify(archive: Archive): Outcome<Verification, VerificationFailure> =
        when (val outcome = signed.verify(archive)) {
            is Outcome.Success -> admitted(outcome.value)
            is Outcome.Failure -> withoutSignature(archive, outcome)
        }

    suspend fun inspect(archive: Archive): Outcome<Signature, VerificationFailure> =
        when (val outcome = verify(archive)) {
            is Outcome.Success -> Outcome.Success(signatureOf(outcome.value, isTrusted = true))
            is Outcome.Failure -> unknown(archive, outcome)
        }

    private suspend fun unknown(
        archive: Archive,
        refused: Outcome.Failure<VerificationFailure>,
    ): Outcome<Signature, VerificationFailure> {
        val signer = signerOf(archive).takeIf { refused.failure is VerificationFailure.Untrusted } ?: return refused
        return when (val outcome = verifierOf { listOf(signer) }.verify(archive)) {
            is Outcome.Success -> pinned(outcome.value)
            is Outcome.Failure -> outcome
        }
    }

    private suspend fun pinned(verification: Verification): Outcome<Signature, VerificationFailure> =
        when (val outcome = admitted(verification)) {
            is Outcome.Success -> Outcome.Success(signatureOf(verification, isTrusted = false))
            is Outcome.Failure -> outcome
        }

    private suspend fun admitted(verification: Verification): Outcome<Verification, VerificationFailure> {
        val used = verification.signers.flatMap { signer -> signer.path + listOfNotNull(signer.anchor.certificate) }
        val isBlocked = used.any { certificate -> trust.isBlocked(fingerprintOf(certificate)) }
        if (isBlocked) return Outcome.Failure(VerificationFailure.Revoked)
        return Outcome.Success(verification)
    }

    private suspend fun withoutSignature(
        archive: Archive,
        refused: Outcome.Failure<VerificationFailure>,
    ): Outcome<Verification, VerificationFailure> {
        val isAllowed = refused.failure == VerificationFailure.Unsigned && trust.isUnsignedAllowed
        if (!isAllowed) return refused
        return unsigned.verify(archive)
    }

    private suspend fun signatureOf(verification: Verification, isTrusted: Boolean): Signature {
        val signer = verification.signers.firstOrNull()
        val path = signer?.path.orEmpty()
        val certificate = path.firstOrNull()
        val fingerprint = certificate?.let { found -> fingerprintOf(found) }
        return Signature(certificate = certificate, fingerprint = fingerprint, isTrusted = isTrusted)
    }

    private suspend fun fingerprintOf(certificate: Certificate): String =
        Hex.encode(certificates.fingerprint(certificate))

    private companion object {
        fun verifierOf(anchors: () -> List<Certificate>): ArchiveVerifier = SignedArchiveVerifier(
            anchors = { anchors().map(TrustAnchor::of) },
            revocation = null,
        )
    }
}
