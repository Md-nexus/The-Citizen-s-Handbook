# Security Policy

The Citizen's Handbook is designed to handle sensitive questions, locations, recordings, and incident reports, and to deliver legal content that people may rely on. Security reports are taken seriously.

## Project status

There is no released application yet. At this stage, this repository contains project documents and governance files. The policy below covers this repository now and will cover released software, content packs, and update mechanisms as they appear.

## Report privately

**Please do not open a public issue for a vulnerability.**

Use GitHub's private reporting: go to the repository's **Security** tab and choose **Report a vulnerability**. This opens a private advisory visible only to you and the maintainers.

Include:

- What you found and where
- Steps to reproduce, or a proof of concept
- The impact you believe it has
- Any suggested fix

Do **not** include real personal data, real incident recordings, or other people's information in a report.

## What counts

Examples we care about (see [`project-bible.md`](project-bible.md) §18):

- Weaknesses in the integrity or signing of updates, model packs, or legal-content packs
- Ways to tamper with legal data, citations, hashes, or the evidence export log
- Exposure of private user data, recordings, or locations
- Compromised or malicious dependencies, or leaked secrets in the repository or its history
- Weaknesses in encrypted backup or key handling
- Impersonation of official sources or accounts through project content

## What is not a security issue

- **Inaccurate or outdated legal content.** Use the **Legal correction** issue form instead. It is a public, tracked process.
- General bugs, feature requests, and questions.

## Handling

The maintainers will review reports on a best-effort basis, keep you informed, and credit you if you wish once a fix is available. Please give us reasonable time to fix an issue before disclosing it publicly. Do not access, modify, or delete other people's data, and do not degrade any service while testing.

## Supported versions

None yet. This section will list supported releases once software is published.
