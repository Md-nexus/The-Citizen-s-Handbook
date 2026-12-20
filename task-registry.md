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
| T-011 | Prepare the public repository: README, CONTRIBUTING, CODE_OF_CONDUCT, SECURITY, `.github/` forms and CI checks, `.gitignore`/`.gitattributes`/`.editorconfig` | Owner review pending | In Review | Owner request, 2026-12-20 | Owner has reviewed the README and policies; ~~the licence decision is made and a `LICENSE` added~~ (done 2026-12-20, D-083; owner to confirm the choice); ~~private vulnerability reporting is enabled~~ (done 2026-12-20); ~~the first CI run on GitHub passes~~ (done 2026-12-20, run succeeded). |
| T-012 | Obtain legal review of the licensing scheme (`LICENSING.md`, D-083) and of redistribution rights for third-party legal documents and media | Owner | Backlog | `LICENSING.md`, D-083 | To be defined before `Ready`. Must be done before any third-party legal text or media is added to the repository or a release. Human task. |
| T-001 | Confirm GitHub repository and organisation setup | Unassigned | Backlog | `project-bible.md` §27 item 1 | To be defined before `Ready`. A repository with an `origin` remote already exists; the owner should say whether an organisation is still needed. |
| T-002 | Create the legal research register | Unassigned | Backlog | `project-bible.md` §27 item 3 | To be defined before `Ready`. |
| T-003 | Design the legal source and case-law schemas | Unassigned | Backlog | `project-bible.md` §27 item 4, §9, §17 | To be defined before `Ready`. |
| T-004 | Identify primary-source repositories for Nigerian legislation and judgments | Unassigned | Backlog | `project-bible.md` §27 item 5 | To be defined before `Ready`. |
| T-005 | Recruit initial legal reviewers | Owner | Backlog | `project-bible.md` §27 item 6, §19 | To be defined before `Ready`. Human task. |
| T-006 | Build a small verified legal corpus for a narrow set of police-encounter questions | Unassigned | Backlog | `project-bible.md` §27 item 7 | To be defined before `Ready`. Depends on T-003, T-004 and legal review (T-005). |
| T-007 | Prototype local retrieval before selecting a language model | Unassigned | Backlog | `project-bible.md` §27 item 8 | To be defined before `Ready`. Depends on T-006. |
| T-008 | Benchmark candidate on-device models on Nigerian legal questions | Unassigned | Backlog | `project-bible.md` §27 item 9 | To be defined before `Ready`. Depends on T-007. |
| T-009 | Prototype Emergency Mode with reviewed sample answers | Unassigned | Backlog | `project-bible.md` §27 item 10 | To be defined before `Ready`. Sample answers need legal review first. |
| T-010 | Test fully offline on representative Android devices | Unassigned | Backlog | `project-bible.md` §27 item 11 | To be defined before `Ready`. Depends on T-007 to T-009. |

`project-bible.md` §27 item 2 (add the three documents to the repository) is covered by the current repository contents. §27 item 12 (expand the corpus only after the pipeline is reliable) is a sequencing rule, not a task.

## Completed tasks

None yet.
