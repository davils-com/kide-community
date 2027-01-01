# Security Policy

## Supported Versions

Kide has not been released yet. Security fixes will be released for the latest minor version of the current major
release. The build refuses a version this table does not name.

| Version | Supported |
|---------|-----------|
| 1.0.x   | Yes       |

## Reporting a Vulnerability

**Do not open a public issue for a security problem.**

Report it privately through GitHub's
[private vulnerability reporting](https://github.com/davils-com/kide/security/advisories/new),
or by email to development@davils.com.

Please include:

- the affected Kide version, module and operating system,
- a description of the impact — what an attacker gains,
- the steps to reproduce it,
- any mitigation you are already aware of.

We acknowledge a report within three working days and agree on a disclosure date with you.

## Threat Model

Kide is a desktop program that runs with the privileges of the user who starts it. The engine opens no connection of its
own and has no HTTP client, and the SDK offers none; a plugin that connects to other computers names `kide.network`, and
Kide says so before the installation. Its attack surface is its process, the plugins somebody installs, its dependencies
and its build.

- **A plugin has the rights of the user.** It runs in the process of Kide. Its class space keeps it away from classes it
  should not use and is no sandbox: reflection, files and the network stay within its reach. Whoever trusts a publisher
  trusts its code.
- **Capabilities are information, not a boundary.** `kide.files` decides what the SDK hands to a plugin, and Kide
  shows it before the installation. It does not stop code that goes around the SDK.
- **Secrets of plugins are encrypted.** What a plugin keeps with `kide.secrets` lies in a vault of Kiro, below the data of
  Kide, whose key is in the keychain of the system. Without a keychain Kide refuses to keep a secret. The SDK hands each
  plugin only its own, which is no boundary either: a plugin that goes around the SDK runs as the user and can reach what
  Kide can. An audit file beside the vault holds the names of the secrets and never a value.
- **A project may come from a stranger.** Kide runs nothing out of it when it opens one, limits the size of what it
  reads and refuses names with control characters, which could pretend to be another name. It creates files only in a
  new project, below its directory. A plugin with `kide.projects` reads and writes in every open project.
- **Only signed plugins run.** At the installation and at every start Kide checks the limits of the archive, its
  manifest, its signature over every file, its publisher, the blocks of the policy, the digest of what was installed and
  the version of the SDK. A plugin somebody changed on the disk does not start.
- **Who is trusted.** The publishers an administrator names, and those a user accepts at an installation unless the
  policy forbids that. Kide shows the name in the certificate, which nobody verified, and its fingerprint; compare the
  fingerprint with the one the publisher names. Trust ends with the last plugin of a publisher. No certificate of Davils
  is built in yet.
- **An expired certificate stops a plugin**, because Kide reads no timestamp of a signature. The publisher signs the
  plugin again with a new one. Kide asks no server whether a certificate was revoked; block it in the policy.
- **Unsigned plugins** run only when the user allows them in the settings, which asks first, or when Kide was started with
  `--allow-unsigned-plugins`. Both are off at first and meant for the development of plugins. `unsigned: false` in the
  policy forbids both. Whoever turns the setting off stops every unsigned plugin that runs, and those that need one. Kide
  says so on the page of the plugins and in the log. Without a signature nobody can say where a plugin comes from; Kide
  still notices when its file was changed after the installation.
- **Kide downloads no plugins** and has no updates of its own for them. They come from files on this computer.
- **The policy lies where only an administrator can write**, see
  [For administrators](README.md#plugins-for-administrators). A key `policy` in the file of a user has no effect.
- **A notice may hold anything a plugin says.** Kide shows it as text, keeps at most 200 until it ends and writes neither
  its title nor its text into the log or into a file.
- **The arrangement of a project** names the pages that were open, with the values in their addresses. It lies with the
  files of the user, never in the project, and goes with its entry in the list.
- **The log records every decision**: what was found at a start, installed, switched, removed, trusted and refused, with
  the version and the digest of the plugin.
- **The log goes to the standard error stream** and names ids, states and counts, never a secret or the message of an
  exception.
- **The build is locked and verified.** Every dependency is verified by signature or checksum. Every configuration is
  locked, except those that resolve a local build of Kiro or Kaddon until these have a release.
