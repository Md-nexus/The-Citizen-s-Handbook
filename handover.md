# Handover Log

> Rolling session-to-session handover, **newest entry first**. Add an entry at the end of every substantial working session. Do not edit or delete earlier entries. Keep completed, proposed, and unfinished work clearly separate, and do not write "works" unless it was tested (say how). Template and rules: `AGENTS.md` §6–7.

---

### 2026-12-20 — Claude (AI agent) — T-011 (public repository preparation)

- **Work completed:** Created `README.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, `.github/` (4 issue forms, issue config, PR template, CODEOWNERS, `repo-checks` workflow and its two scripts), `.gitignore`, `.gitattributes`, `.editorconfig`. Updated `AGENTS.md` (file table), `task-registry.md`, `changelog.md`.
- **Decisions made / proposals raised:** None new. The README states the licence is not yet chosen, in line with the `OPEN` item in `decisions.md` §12. **No `LICENSE` file was created.**
- **Assumptions:** The owner's GitHub handle (`Md-nexus`, from the `origin` URL) is the right `CODEOWNERS` entry. The owner wants the AI-attribution check to apply to all contributors, not only agents. Private vulnerability reporting will be enabled on the repository.
- **Tests performed and results:** All six YAML files (four issue forms, the issue config, the workflow) parsed with PyYAML. `check-links.py` passes on the repository and flagged an injected broken link in a throwaway copy. `check-commits.sh` passed on the real history and flagged a commit with an AI co-author trailer in a throwaway copy. The workflow's required-files step logic passed locally. After pushing, the `Repository checks` workflow ran on GitHub and succeeded (commit `a7b161b`). **Not tested:** the issue forms' rendering on GitHub and `CODEOWNERS` resolution.
- **Known issues:** The conduct-report route is deliberately generic because no dedicated contact address has been decided.
- **Done at the owner's request (2026-12-20):** pushed two commits to `main` (`1b90c96`, `a7b161b`); set the GitHub repository description and topics; enabled private vulnerability reporting.
- **Outstanding work:** Choose licences (code, docs, legal data, media). Optionally add a dedicated conduct and security contact address. Optionally enable branch protection on `main` (not done; it would change how the owner and agents push).
- **Blockers / questions for the owner:** Licence choice. Whether to keep the AI-attribution CI check for external pull requests.
- **Recommended next steps:** Define acceptance criteria for T-002 to T-004 so they can move to `Ready`.

---

### 2026-12-20 — Claude (AI agent) — T-000 (agent governance setup)

- **Work completed:**
  - Read `Master prompt.md`, `project-bible.md`, `decisions.md`, and `idea.md` and inspected the repository (single commit `init` on `main`, remote `origin` configured, no hooks previously installed).
  - Created `AGENTS.md` (entry point, precedence, change-safety rules, git rules, session start/end checklists, handover template), plus `CLAUDE.md` and `GEMINI.md` as pointers.
  - Created owner-only authorship enforcement: `.githooks/commit-msg`, `.githooks/pre-push`, `.githooks/attribution-patterns.sh`, and `.claude/settings.json`.
  - Created `handover.md`, `task-registry.md`, and `changelog.md`.
  - Added `Master prompt.md` §21–22, `decisions.md` §14 (D-079 to D-082), and small notes in `project-bible.md` §0.2 and §20.
  - Set `core.hooksPath` to `.githooks` in this repository's local git config.
- **Files created or modified:** created `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `.claude/settings.json`, `.githooks/*`, `handover.md`, `task-registry.md`, `changelog.md`; modified `Master prompt.md`, `decisions.md`, `project-bible.md` (additions only).
- **Decisions made / proposals raised:** D-079 and D-080 recorded as `DECIDED` (from the owner's instructions). D-081 (task branches, push on request) and D-082 (file naming convention) recorded as `PROPOSED`, awaiting the owner.
- **Assumptions:** The owner wants any commit made in this repository to show only the owner as author. The file-naming convention follows the existing lowercase documents rather than the `Master prompt.md` suggestion.
- **Tests performed and results:** The hooks were tested in a throwaway repository with a local bare remote, not in this repository. Results: AI co-author, "Generated with", and robot-emoji lines were stripped from a commit message; a human co-author was kept; a message that was empty after stripping was refused; a commit made with `--no-verify` was refused at push, including on a new branch; the push succeeded after amending. **Not tested:** Claude Code's `.claude/settings.json` keys (the settings schema was not checked against a running Claude Code), behaviour on Windows or macOS, and other agents' tooling.
- **Known issues:** The hook patterns match known tool and vendor names, so an agent with an unlisted name could slip through `commit-msg`. `AGENTS.md` still forbids it, and the patterns can be extended in `.githooks/attribution-patterns.sh`. Hooks are local: each fresh clone needs `git config core.hooksPath .githooks`.
- **Outstanding work:** Owner review and approval of `AGENTS.md`; owner decision on D-081 and D-082. Nothing has been committed or pushed.
- **Blockers / questions for the owner:** (1) Confirm D-081 and D-082. (2) Does the repository need a `README.md`, `LICENSE`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, and `SECURITY.md` now? They are in the bible's proposed structure (§20) but absent. The licence is an `OPEN` decision, so none were created. (3) `Master prompt.md` suggests a `RESEARCH_REGISTER.md`, `MODULE_REGISTRY.md`, `ARCHITECTURE.md`, and `PRODUCT_SPECIFICATION.md`; none were created because the project is still in Phase 0 and the architecture is not yet approved.
- **Recommended next steps:** Owner reviews and commits this work. Then define acceptance criteria for T-002 to T-004 (research register, schemas, primary sources) so they can move to `Ready`.
