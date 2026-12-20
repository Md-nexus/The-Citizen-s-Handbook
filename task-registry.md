# Task Registry

> **Purpose:** Central record of project work (see `Master prompt.md` §8).
> **Rules:** Update this file whenever a task's status changes. Do not mark a task `Completed` until its acceptance criteria are met and the evidence is recorded. Do not start a task that is not `Ready` or `Assigned` to you without the owner's confirmation.
> **Statuses:** Backlog · Ready · Assigned · In Progress · Blocked · In Review · Approved · Completed · Cancelled.

## Task template

```
Task ID:
Title:
Description:
Assigned to:
Related module:
Priority:
Dependencies:
Relevant documentation:
Files affected:
Expected deliverables:
Acceptance criteria:
Testing requirements:
Status:
```

## Active and open tasks

| ID | Title | Assigned to | Status | Source | Acceptance criteria |
| --- | --- | --- | --- | --- | --- |
| T-000 | Agent governance setup: `AGENTS.md`, pointer files, owner-only commit authorship hooks, handover/task/changelog records, Master prompt §21–22, decisions D-079 to D-082 | Owner review pending | In Review | Owner request, 2026-12-20 | Owner has read `AGENTS.md` and approved it; hooks activated with `git config core.hooksPath .githooks`; D-079 to D-082 confirmed. Hook behaviour tested in a throwaway repository (see `handover.md`). |
| T-011 | Prepare the public repository: README, CONTRIBUTING, CODE_OF_CONDUCT, SECURITY, `.github/` forms and CI checks, `.gitignore`/`.gitattributes`/`.editorconfig` | Owner review pending | In Review | Owner request, 2026-12-20 | Owner has reviewed the README and policies; ~~the licence decision is made and a `LICENSE` added~~ (done 2026-12-20, D-083; owner confirmed the choice); ~~private vulnerability reporting is enabled~~ (done 2026-12-20); ~~the first CI run on GitHub passes~~ (done 2026-12-20, run succeeded). |
| T-012 | Obtain legal review of the licensing scheme (`LICENSING.md`, D-083) and of redistribution rights for third-party legal documents and media | Owner | Backlog | `LICENSING.md`, D-083 | To be defined before `Ready`. Must be done before any third-party legal text or media is added to the repository or a release. Human task. |
| T-001 | Confirm GitHub repository and organisation setup | Unassigned | Backlog | `project-bible.md` §27 item 1 | To be defined before `Ready`. A repository with an `origin` remote already exists; the owner should say whether an organisation is still needed. |
| T-002 | Create the legal research register | Claude (AI agent) | In Review | `project-bible.md` §27 item 3 | `RESEARCH_REGISTER.md` exists with an entry template (question ID, topic, agency, jurisdiction, status, sources consulted by `SourceRecord` ID, findings, confidence, reviewer). It is seeded with the legal research questions in `decisions.md` §12, all marked `unresearched`. No entry states a legal conclusion without a cited source. Passes the CI link check. **Evidence (2026-12-20):** `RESEARCH_REGISTER.md` exists with the entry template and ten entries RQ-001 to RQ-010, one per legal research question in `decisions.md` §12, all `unresearched`, none stating a legal conclusion. The CI link check passes. Owner to review. |
| T-003 | Design the legal source and case-law schemas | Claude (AI agent) | In Review | `project-bible.md` §27 item 4, §9, §17 | JSON Schema files in `legal-data/schema/` for `SourceRecord`, `LegalDocument`, `LegalProvision`, `CourtCase`, `CasePassage`, `LegalRule`, `ReviewRecord`, and `ContentRelease`, covering `project-bible.md` §9.2 to §9.6 (deviations documented). Schemas enforce provenance and jurisdiction on every record, reviewer and date on reviewed records, supporting authority on every rule, and reviewer approval for production releases (D-086). Fictional valid and invalid example records contain no real Nigerian legal claims. A Dart validator in `tools/legal_data_validator/` checks schemas, examples, and cross-references, and runs in CI. `legal-data/README.md` documents conventions and the change process. Entities not covered yet (`Agency`, `AgencyPower`, `Jurisdiction` reference data, guides, cards, media, incidents) are listed as such. **Evidence (2026-12-20):** all schemas, 12 valid and 10 invalid fixtures, `legal-data/README.md`, and the validator are in the repository; `bash tools/legal_data_validator/run_tests.sh` passes (analyse clean, validator clean, 31 tests). CI runs it in a `legal-data` job. Owner to review the schema shape and confirm D-087. |
| T-004 | Identify primary-source repositories for Nigerian legislation and judgments | Claude (AI agent) | In Review | `project-bible.md` §27 item 5 | `docs/legal-governance/primary-sources.md` lists candidate sources of Nigerian legislation and judgments. Each entry gives publisher, URL, coverage, format, access method, and reuse status, and every claim comes from a page actually visited, with the retrieval date. Anything not verified is marked `unknown`. No bulk downloading or scraping. Feeds T-012. Depends on the T-003 `SourceRecord` shape. **Evidence (2026-12-20):** `docs/legal-governance/primary-sources.md` covers four sources (NigeriaLII, PLAC Laws of Nigeria, Federal Ministry of Justice, Supreme Court of Nigeria), each with publisher, URL, coverage, format, access, and reuse status; unvisited leads are listed separately and marked `unknown`. Pages were read one at a time with no bulk download or scraping. Key finding for T-012: NigeriaLII's terms are CC BY-NC 4.0 and prohibit scraping and bulk download. Owner to review. |
| T-005 | Recruit initial legal reviewers | Owner | Backlog | `project-bible.md` §27 item 6, §19 | To be defined before `Ready`. Human task. |
| T-006 | Build a small verified legal corpus for a narrow set of police-encounter questions | Unassigned | Backlog | `project-bible.md` §27 item 7 | To be defined before `Ready`. Depends on T-003, T-004 and legal review (T-005). |
| T-007 | Prototype local retrieval before selecting a language model | Unassigned | Backlog | `project-bible.md` §27 item 8 | To be defined before `Ready`. Depends on T-006. |
| T-008 | Benchmark candidate on-device models on Nigerian legal questions | Unassigned | Backlog | `project-bible.md` §27 item 9 | To be defined before `Ready`. Depends on T-007. |
| T-009 | Prototype Emergency Mode with reviewed sample answers | Unassigned | Backlog | `project-bible.md` §27 item 10 | To be defined before `Ready`. Sample answers need legal review first. |
| T-010 | Test fully offline on representative Android devices | Unassigned | Backlog | `project-bible.md` §27 item 11 | To be defined before `Ready`. Depends on T-007 to T-009. |

`project-bible.md` §27 item 2 (add the three documents to the repository) is covered by the current repository contents. §27 item 12 (expand the corpus only after the pipeline is reliable) is a sequencing rule, not a task.

## Completed tasks

None yet.
