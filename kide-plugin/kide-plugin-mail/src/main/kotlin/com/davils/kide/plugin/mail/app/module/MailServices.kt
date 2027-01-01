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

package com.davils.kide.plugin.mail.app.module

import com.davils.kide.plugin.mail.app.MailFollower
import com.davils.kide.plugin.mail.data.dto.account.MailSettings
import com.davils.kide.plugin.mail.data.mock.AccountMock
import com.davils.kide.plugin.mail.data.mock.ContactMock
import com.davils.kide.plugin.mail.data.mock.FolderMock
import com.davils.kide.plugin.mail.data.mock.MailboxMock
import com.davils.kide.plugin.mail.data.mock.OutboxMock
import com.davils.kide.plugin.mail.data.mock.PreferenceMock
import com.davils.kide.plugin.mail.data.repository.AccountRepository
import com.davils.kide.plugin.mail.data.repository.ContactRepository
import com.davils.kide.plugin.mail.data.repository.FolderRepository
import com.davils.kide.plugin.mail.data.repository.MailboxRepository
import com.davils.kide.plugin.mail.data.repository.OutboxRepository
import com.davils.kide.plugin.mail.data.repository.PreferenceRepository
import com.davils.kide.plugin.mail.data.service.account.AccountService
import com.davils.kide.plugin.mail.data.service.account.PasswordStore
import com.davils.kide.plugin.mail.data.service.account.PreferenceService
import com.davils.kide.plugin.mail.data.service.client.ClientFactory
import com.davils.kide.plugin.mail.data.service.client.KourierClients
import com.davils.kide.plugin.mail.data.service.client.MailClients
import com.davils.kide.plugin.mail.data.service.contact.ContactService
import com.davils.kide.plugin.mail.data.service.mail.ImapFolderService
import com.davils.kide.plugin.mail.data.service.mail.ImapMailboxService
import com.davils.kide.plugin.mail.data.service.mail.SmtpOutboxService
import com.davils.kide.plugin.mail.data.source.AccountSource
import com.davils.kide.plugin.mail.data.source.ContactSource
import com.davils.kide.plugin.mail.data.source.FolderSource
import com.davils.kide.plugin.mail.data.source.MailboxSource
import com.davils.kide.plugin.mail.data.source.OutboxSource
import com.davils.kide.plugin.mail.data.source.PreferenceSource
import com.davils.kide.plugin.mail.domain.usecase.account.CheckLogin
import com.davils.kide.plugin.mail.domain.usecase.account.GroupConversations
import com.davils.kide.plugin.mail.domain.usecase.account.PreferAccount
import com.davils.kide.plugin.mail.domain.usecase.account.RemoveAccount
import com.davils.kide.plugin.mail.domain.usecase.account.SaveAccount
import com.davils.kide.plugin.mail.domain.usecase.account.WatchAccounts
import com.davils.kide.plugin.mail.domain.usecase.account.WatchPreferences
import com.davils.kide.plugin.mail.domain.usecase.contact.KeepContacts
import com.davils.kide.plugin.mail.domain.usecase.contact.RemoveContact
import com.davils.kide.plugin.mail.domain.usecase.contact.SaveContact
import com.davils.kide.plugin.mail.domain.usecase.contact.WatchContacts
import com.davils.kide.plugin.mail.domain.usecase.draft.DiscardDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.FindDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.OpenDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.PrepareDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.SaveDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.SendMail
import com.davils.kide.plugin.mail.domain.usecase.draft.StartDraft
import com.davils.kide.plugin.mail.domain.usecase.folder.CreateFolder
import com.davils.kide.plugin.mail.domain.usecase.folder.DeleteFolder
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolder
import com.davils.kide.plugin.mail.domain.usecase.folder.LoadFolders
import com.davils.kide.plugin.mail.domain.usecase.folder.MarkFolderRead
import com.davils.kide.plugin.mail.domain.usecase.folder.RenameFolder
import com.davils.kide.plugin.mail.domain.usecase.mail.ArchiveMail
import com.davils.kide.plugin.mail.domain.usecase.mail.EraseMail
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMails
import com.davils.kide.plugin.mail.domain.usecase.mail.MarkMail
import com.davils.kide.plugin.mail.domain.usecase.mail.MoveMail
import com.davils.kide.plugin.mail.domain.usecase.mail.ReadMail
import com.davils.kide.plugin.mail.domain.usecase.mail.WatchActivity
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.contact.ContactActions
import com.davils.kide.plugin.mail.presentation.folder.FolderActions
import com.davils.kide.plugin.mail.presentation.mailbox.DraftActions
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kide.plugin.mail.presentation.mailbox.PreferenceActions
import com.davils.kide.sdk.core.plugin.PluginSettings
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.core.service.ServicesBuilder
import com.davils.kide.sdk.core.service.service
import com.davils.konfig.store.Config

internal fun ServicesBuilder.mailServices(settings: PluginSettings<MailSettings>) {
    live {
        early<Config<MailSettings>> { settings.get() }
        single { PasswordStore(service<Secrets>()) }
        single<ClientFactory> { KourierClients(scope) }
        single(close = MailClients::close) { MailClients(factory = service(), passwords = service()) }
        single<AccountSource> { AccountService(config = service(), passwords = service(), clients = service()) }
        single<PreferenceSource> { PreferenceService(service()) }
        single<MailboxSource> { ImapMailboxService(service()) }
        single<FolderSource> { ImapFolderService(service()) }
        single<OutboxSource> { SmtpOutboxService(service()) }
        single<ContactSource> { ContactService(service()) }
    }
    mock {
        single<AccountSource> { AccountMock() }
        single<PreferenceSource> { PreferenceMock() }
        single<MailboxSource> { MailboxMock() }
        single<FolderSource> { FolderMock() }
        single<OutboxSource> { OutboxMock() }
        single<ContactSource> { ContactMock() }
    }
    single { AccountRepository(service()) }
    single { PreferenceRepository(service()) }
    single { MailboxRepository(service()) }
    single { FolderRepository(service()) }
    single { OutboxRepository(service()) }
    single { ContactRepository(service()) }
    actions()
}

private fun ServicesBuilder.actions() {
    single { KeepContacts(service()) }
    single { EnsureFolder(service()) }
    single {
        ContactActions(
            contacts = WatchContacts(service()),
            keep = service(),
            save = SaveContact(service()),
            remove = RemoveContact(service()),
        )
    }
    single {
        MailActions(
            accounts = WatchAccounts(service()),
            activity = WatchActivity(service()),
            folders = LoadFolders(service()),
            mails = LoadMails(accounts = service(), mailbox = service()),
            read = ReadMail(accounts = service(), mailbox = service()),
            mark = MarkMail(accounts = service(), mailbox = service()),
            move = MoveMail(accounts = service(), mailbox = service()),
            erase = EraseMail(accounts = service(), mailbox = service()),
            archive = ArchiveMail(accounts = service(), mailbox = service(), ensure = service()),
            drafts = service(),
        )
    }
    single { PreferenceActions(watch = WatchPreferences(service()), group = GroupConversations(service())) }
    writing()
    single {
        AccountActions(
            accounts = WatchAccounts(service()),
            check = CheckLogin(service()),
            save = SaveAccount(service()),
            remove = RemoveAccount(service()),
            prefer = PreferAccount(service()),
            activity = WatchActivity(service()),
        )
    }
    single { MailFollower(accounts = service(), mailbox = service()) }
}

private fun ServicesBuilder.writing() {
    single {
        DraftActions(
            prepare = PrepareDraft(accounts = service(), outbox = service(), preferences = service()),
            resume = OpenDraft(service()),
            start = StartDraft(accounts = service(), outbox = service()),
        )
    }
    single {
        FolderActions(
            create = CreateFolder(accounts = service(), folders = service()),
            rename = RenameFolder(accounts = service(), folders = service()),
            delete = DeleteFolder(accounts = service(), folders = service()),
            read = MarkFolderRead(accounts = service(), folders = service()),
        )
    }
    single {
        SendMail(
            accounts = service(),
            mailbox = service(),
            outbox = service(),
            keep = service(),
            ensure = service(),
            preferences = service(),
        )
    }
    single {
        ComposerActions(
            accounts = WatchAccounts(service()),
            contacts = WatchContacts(service()),
            find = FindDraft(service()),
            discard = DiscardDraft(service()),
            save = SaveDraft(accounts = service(), mailbox = service(), ensure = service()),
            erase = EraseMail(accounts = service(), mailbox = service()),
            send = service(),
        )
    }
}
