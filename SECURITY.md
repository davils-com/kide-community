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

Kide is a desktop program that runs with the privileges of the user who starts it. Today it reads no project, opens no
connection and loads no plugin, so its attack surface is its process, its dependencies and its build.

- **Plugins are not loaded yet.** Code in the same JVM is not confined by a class loader. How plugins are verified and
  isolated is decided and described here before the engine loads the first one.
- **The log goes to the standard error stream** and names ids, states and counts, never a secret or the message of an
  exception.
- **The build is locked and verified.** Every dependency is verified by signature or checksum. Every configuration is
  locked, except those that resolve a local build of Kiro until it has a release.
