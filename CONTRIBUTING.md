# Contributing to The Citizen's Handbook

Thank you for helping. This project handles legal information that people may rely on under pressure, so **accuracy and traceability matter more than speed**. That shapes the rules below.

## Before you start

1. Read the [README](README.md), then [`project-bible.md`](project-bible.md) §0 (the mandatory operating rules).
2. Check [`decisions.md`](decisions.md). Items marked `PROPOSED` or `OPEN` are not settled. Raise them in an issue rather than building on them.
3. Look at [`task-registry.md`](task-registry.md) to see what exists and who holds it. Please do not duplicate a task that is already `Assigned` or `In Progress`.

> **Licensing.** Code is licensed under Apache-2.0 and project-written documentation and content under CC BY 4.0 (see [`LICENSING.md`](LICENSING.md)). By submitting a contribution you confirm that you wrote it or have the right to submit it, and you agree that it is licensed that way. Do not submit third-party legal documents, media, or code that you cannot license.

## Ways to contribute

| If you are… | Useful contributions |
| --- | --- |
| A lawyer or legal researcher | Review a provision or judgment, locate a primary source, check a case's subsequent history, flag an inaccurate summary. |
| A law student or legal clinic | Help locate and structure primary sources, with a reviewer checking the result. |
| A developer | Take a small, scoped task once a task has acceptance criteria. Tests are part of the task. |
| A security or privacy specialist | Review the threat model, the update and signing design, and the recording-safety design. |
| A translator or civic educator | Plain-language and translation help, once reviewed English source text exists. |
| Anyone | Report an error, a broken source link, or something confusing. |

## Ground rules

These apply to everyone, including AI-assisted work.

1. **Never invent Nigerian law.** No made-up sections, cases, quotations, warrant requirements, legal tests, or policies. If you are unsure, say so.
2. **Do not import foreign law** (for example US "probable cause" or Miranda) as if it governed Nigeria.
3. **Cite primary sources.** Prefer official legislation, gazettes, court judgments, and official agency publications. A news report, headnote, or commentary is not the judgment.
4. **Distinguish different legal acts.** A stop, request, search, seizure, device examination, compelled unlocking, arrest, and detention are not interchangeable.
5. **Respect jurisdiction and date.** Federal vs state law, agency jurisdiction, commencement and amendment dates, and later judgments all matter.
6. **Legal content is `unverified` until a qualified reviewer approves it.** Mark it that way. Legal text produced with AI assistance is treated like any other unreviewed content.
7. **Respect rights.** Public availability is not permission to redistribute. Do not add third-party legal documents, videos, or images without confirming the licence or permission.
8. **No personal incident data.** Do not put real people's incident reports, recordings, locations, or identifying details in issues, tests, fixtures, or examples.
9. **No secrets** in the repository, issues, or logs.
10. **Safety first.** Never write guidance that tells a user to physically resist, threaten, provoke, or escalate an encounter.

## What a legal source record needs

When you propose a source, record as much of this as you can (see [`project-bible.md`](project-bible.md) §9):

- Title and document type
- Issuing authority and jurisdiction (federal, state, other)
- Identifier (Act number, suit or appeal number) and relevant dates (assent, commencement, judgment)
- Source URL and the date you retrieved it
- Amendment, repeal, or subsequent-history status, if you checked it
- Licence or reuse status
- What you have checked and what you have not

## Workflow

1. **Open or find an issue** (or task ID) describing the work and its acceptance criteria.
2. **Branch** from `main`. Use `task/<TASK-ID>-<short-slug>` where there is a task ID.
3. **Keep changes small and focused.** One concern per pull request.
4. **Test and verify.** Run what exists. Do not claim something works unless you checked it, and say how. If you change anything in `legal-data/`, run `bash tools/legal_data_validator/run_tests.sh` (needs the Dart SDK) and follow [`legal-data/README.md`](legal-data/README.md).
5. **Update the records.** Change the relevant documents when you change a contract or decision. Update `task-registry.md`, add a line to `changelog.md` for meaningful changes, and add a `handover.md` entry for substantial work.
6. **Open a pull request** using the template. A maintainer reviews it. Legal content also needs qualified legal review before it can be marked approved.

### Commit messages

Write a short imperative subject (about 72 characters or fewer), a blank line, then the reason for the change. Reference the task ID if there is one.

Commit messages in this repository must not credit AI tools: no `Co-authored-by` trailers for tools and no "generated with" lines. Repository checks will flag them. Crediting a *human* co-author is fine.

After cloning, enable the repository's hooks once:

```bash
git config core.hooksPath .githooks
```

## Review

- **Legal content** follows the workflow in [`project-bible.md`](project-bible.md) §19.2: source authenticity check, structured extraction, qualified review, a second review for high-impact or disputed rules, recorded approval, versioned release.
- **High-impact or disputed rules** need two reviewers.
- **Conflicts of interest** must be disclosed by reviewers and advisers.
- **Disagreements** are settled with evidence and documented reasoning. Unresolved major decisions go to the project owner, who has final authority.

## Reporting errors in legal content

Wrong citation, outdated law, missing amendment, incorrect case summary, misstated principle, misleading video, or broken link: use the **Legal correction** issue form. Corrections are triaged, reviewed, documented, and released. Approved legal rules are never silently edited, and history is kept.

## Reporting security issues

Do not open a public issue. See [`SECURITY.md`](SECURITY.md).

## Conduct

All participation is covered by the [Code of Conduct](CODE_OF_CONDUCT.md).

## AI agents

Agents follow [`AGENTS.md`](AGENTS.md) in addition to this guide. Where the two differ, `AGENTS.md` takes precedence for agents.
