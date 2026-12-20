# Changelog

> Meaningful changes to the project, newest first. Add an entry whenever you change documents, contracts, schemas, code, or governance. Do not rewrite earlier entries.

## 2026-12-20 (research register and primary-source survey, T-002 and T-004)

- Added `RESEARCH_REGISTER.md` (T-002): usage rules, entry template, and ten entries RQ-001 to RQ-010 seeded from the legal research questions in `decisions.md` §12, all `unresearched`.
- Added `docs/legal-governance/primary-sources.md` (T-004): a survey of NigeriaLII, PLAC Laws of Nigeria, the Federal Ministry of Justice, and the Supreme Court of Nigeria, with coverage, access, and reuse terms read from the pages themselves, plus a list of unvisited leads. Records that NigeriaLII's terms are CC BY-NC 4.0 and prohibit scraping and bulk download, and that no surveyed source has a confirmed open licence. No third-party legal text was added.
- Updated the repository guide in `README.md`.

## 2026-12-20 (legal-data schemas, T-003)

- Added `legal-data/`: JSON Schema (draft 2020-12) contracts for `SourceRecord`, `LegalDocument`, `LegalProvision`, `CourtCase`, `CasePassage`, `LegalRule`, `ReviewRecord`, and `ContentRelease`, with fictional valid and invalid example records and a `README.md` that documents conventions, deviations from `project-bible.md` §9, uncovered entities, and the schema change process. All examples are fictional; no real legal text was added.
- Added `tools/legal_data_validator/`: a Dart tool that validates the schemas, examples, and cross-references, with unit tests that break one rule at a time. `run_tests.sh` works around a `dart test` failure on checkout paths containing an apostrophe.
- Added a `legal-data` job to `.github/workflows/repo-checks.yml` and `legal-data/README.md` to the required-files check.
- Recorded D-085 (Flutter/Dart decided), D-086 (build before legal review; `development` and `production` release channels), and D-087 (JSON Schema contracts, `PROPOSED`) in `decisions.md`. Marked T-002 and T-004 `Ready` with acceptance criteria. Updated `README.md` and `CONTRIBUTING.md`.

## 2026-12-20 (owner confirmations)

- Recorded the founder's confirmation of D-083 (licences) and T-012 (legal review), and approved D-081 (now `DECIDED`; where it differs from D-084, D-084 prevails). D-082 remains `PROPOSED`.

## 2026-12-20 (licensing and standing rules)

- Added open-source licensing (D-083): `LICENSE` (Apache License 2.0, for source code), `LICENSE-CONTENT` (CC BY 4.0, for project-written documentation and content), and `LICENSING.md` (which licence covers which material). Both licence texts are the canonical published texts, not retyped. Third-party legal documents are explicitly **not** relicensed.
- Replaced every "licence not yet chosen" statement in `README.md` and `CONTRIBUTING.md`; added a licensing line to the pull-request template; marked the licence questions in `decisions.md` §12 as decided or partly decided; added a status note to `project-bible.md` §20.1 and listed the new files in its repository structure.
- Added D-084 (standing push approval and GitHub-docs upkeep) and D-083 to `decisions.md` §14. Rewrote `AGENTS.md` §5.2 (standing approval, conditions, local checks, CI confirmation), added §5.3 (keep `README.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, `LICENSING.md`, and `.github/` current), and updated §3, §6, and §8. Updated the push sentence in `Master prompt.md` §22 to match.
- Updated the agent pointer files (`CLAUDE.md`, `GEMINI.md`) and added pointers for other tools: `.cursor/rules/project.mdc`, `.clinerules`, `.windsurfrules`, `.aider.conf.yml`, and `.github/copilot-instructions.md`.
- Added `LICENSE`, `LICENSE-CONTENT`, and `LICENSING.md` to the CI required-files check.
- Added T-012 (legal review of the licensing scheme and of redistribution rights).

## 2026-12-20 (repository preparation)

- Added `README.md`: purpose, planned capabilities (clearly marked as planned), principles, phase status, repository guide, how to help, legal notice, and licence status.
- Added `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, and `SECURITY.md`.
- Added `.github/`: issue forms (legal correction, source suggestion, task proposal, bug report), pull-request template, `CODEOWNERS`, and a `repo-checks` workflow (required files, relative-link check, no AI attribution in commits).
- Added `.gitignore`, `.gitattributes`, and `.editorconfig`.
- No `LICENSE` added: the licence is still an open decision (`decisions.md` §12).

## 2026-12-20

- Added `AGENTS.md` as the single entry point and rule set for every AI agent and contributor.
- Added `CLAUDE.md` and `GEMINI.md` as pointers to `AGENTS.md`.
- Added owner-only commit authorship enforcement: `.githooks/` (`commit-msg`, `pre-push`, shared patterns) and `.claude/settings.json`.
- Added `handover.md`, `task-registry.md`, and this changelog.
- Added `Master prompt.md` §21 (agent entry point and safe-change protocol) and §22 (authorship and attribution).
- Added `decisions.md` §14 with D-079 to D-082 (repository and agent governance).
- Added a short note in `project-bible.md` §0.2 and updated the repository structure in §20 to list the new files.
