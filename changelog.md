# Changelog

> Meaningful changes to the project, newest first. Add an entry whenever you change documents, contracts, schemas, code, or governance. Do not rewrite earlier entries.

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
