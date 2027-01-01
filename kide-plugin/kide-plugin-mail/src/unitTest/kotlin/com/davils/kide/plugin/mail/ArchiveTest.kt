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

package com.davils.kide.plugin.mail

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import java.util.zip.ZipFile

class ArchiveTest : FunSpec({
    context("the archive of the plugin") {
        test("brings the libraries of kourier that Kide does not share with plugins") {
            val names = ZipFile(System.getProperty("kide.archive")).use { zip ->
                val entries = zip.entries().toList()
                entries.map { entry -> entry.name }
            }
            names shouldContainAll listOf(
                "com/davils/kourier/imap/ImapClient.class",
                "com/davils/kourier/smtp/SmtpClient.class",
                "com/davils/krypt/tls/TlsContext.class",
                "com/davils/krypt/primitive/Crypto.class",
            )
            names shouldNotContain "com/davils/kide/sdk/core/Sdk.class"
        }
    }
})
