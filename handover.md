# Handover Log

> Rolling session-to-session handover, **newest entry first**. Add an entry at the end of every substantial working session. Do not edit or delete earlier entries. Keep completed, proposed, and unfinished work clearly separate, and do not write "works" unless it was tested (say how). Template and rules: `AGENTS.md` §6–7.

---

### 2026-12-20 — Claude (AI agent) — T-002 and T-004 (research register, primary-source survey)

- **Work completed:** Created the research register with ten seeded questions, and a first survey of primary sources for Nigerian legislation and judgments.
- **Files created or modified:** created `RESEARCH_REGISTER.md` and `docs/legal-governance/primary-sources.md`. Modified `README.md`, `task-registry.md`, `changelog.md`, `handover.md`.
- **Decisions made / proposals raised:** none. The reuse statuses in the survey are proposals for T-012, not decisions.
- **Assumptions:** The owner's instruction "both actually start building this stuff" meant T-002 and T-004, the two `Ready` tasks.
- **Tests performed and results:** The CI link check passes locally. Source facts come from pages opened with a fetch tool. It sometimes returned stored copies of unknown or earlier dates, and the survey says so where it happened. **Not done:** I did not open the Constitution or ACJA files on the Ministry of Justice site, the supremecourt.gov.ng content (it needs JavaScript), PLAC's post-2002 acts page, or any court, National Assembly, or gazette site. I did not read any robots.txt.
- **Known issues:** Coverage is four sources, not a complete survey. NigeriaLII's judgments listing in the copy I saw stopped at 2017, and that may be an old copy.
- **Outstanding work:** Visit the unvisited leads in a real browser. T-012 must decide the approach to reuse rights. Ask NigeriaLII about bulk access and licensing.
- **Blockers / questions for the owner:** (1) NigeriaLII's NonCommercial licence is a poor fit for the project's CC BY content. Do you want to ask them for bulk access or a different licence? (2) Who will do the legal review in T-012?
- **Recommended next steps:** T-006 needs a narrow topic and verified texts. Choose the topic (for example, stop and search under the ACJA 2015 and the Constitution) and the base-text source before starting it.

---

### 2026-12-20 — Claude (AI agent) — T-003 (legal source and case-law schemas)

- **Work completed:** Eight JSON Schemas for the legal-data contracts, fictional valid and invalid fixtures, a Dart validator with unit tests, `legal-data/README.md`, and a CI job. Finished the test setup that an earlier session left in progress.
- **Files created or modified:** created `legal-data/` (schemas, `examples/valid/`, `examples/invalid/`, `README.md`) and `tools/legal_data_validator/` (`bin/`, `lib/`, `test/`, `run_tests.sh`, `README.md`, `pubspec.yaml`, `pubspec.lock`). Modified `.github/workflows/repo-checks.yml`, `README.md`, `CONTRIBUTING.md`, `decisions.md`, `task-registry.md`, `changelog.md`, `handover.md`.
- **Decisions made / proposals raised:** D-085 (Flutter/Dart, from the owner's instruction) and D-086 (develop before legal review, with `development` and `production` release channels, from the owner's instruction) are `DECIDED`. D-087 (JSON Schema in `legal-data/schema/`, validated by a Dart tool) is `PROPOSED`, so the owner should confirm it. T-002 and T-004 are `Ready` with acceptance criteria.
- **Assumptions:** The schemas use `schema_version` `0.1.0`. Deviations from `project-bible.md` §9 (source fields split into `SourceRecord`, passages as records, renamed review fields) are listed in `legal-data/README.md`.
- **Tests performed and results:** Local run of `bash tools/legal_data_validator/run_tests.sh`: `dart analyze` clean, validator reports all schemas, examples, and cross-references valid, 31 unit tests passed. The CI checks (required files, relative links, no AI attribution) were run before the commit. Pushed as `5b7f5b5`; the GitHub `Repository checks` run (both the `checks` and `legal-data` jobs) succeeded.
- **Known issues:** Two causes were behind the earlier test trouble. (1) `dart test` embeds the package path unescaped in a generated Dart file, so a path with an apostrophe (`The Citizen's Handbook`) fails to compile; `run_tests.sh` runs from a temporary copy in that case, and GitHub's checkout path has no apostrophe. (2) The cross-reference test helper copied each file onto itself instead of from the source; fixed. `Agency`, `AgencyPower`, `Jurisdiction` reference data, guides, cards, media, and incidents are not modelled yet. The `Dart SDK` version in CI is `stable`, not pinned.
- **Outstanding work:** Owner to review the schema shape and confirm D-087. T-002 and T-004 are next. The schemas cannot be used for real legal records until T-004 and T-012 have settled sources and reuse rights.
- **Blockers / questions for the owner:** Confirm D-087, or ask for a different contract format. Say which of T-002 or T-004 to start.
- **Recommended next steps:** Start T-004 (it feeds T-012), then T-002. Pin the Dart SDK version in CI once a version is chosen.

---

### 2026-12-20 — Claude (AI agent) — T-011 (owner confirmations)

- **Work completed:** Recorded the owner's confirmations in `decisions.md` §14 (note under the table), set D-081 to `DECIDED`, and updated `task-registry.md` and `changelog.md`. Licensing and standing rules were pushed earlier (`dbbc41a`, CI passed).
- **Files created or modified:** `decisions.md`, `task-registry.md`, `changelog.md`, `handover.md`.
- **Decisions made / proposals raised:** Owner confirmed D-083 and T-012, and approved D-081. D-081 and D-084 overlap on task branches and push-on-request. This entry treats D-084 as prevailing, as D-084 states. The owner has not yet said whether they want task branches back for some work. D-082 is still `PROPOSED`.
- **Assumptions:** The owner's dictated "DO81" meant D-081.
- **Tests performed and results:** Local repository checks run before the commit; see the next push's CI result.
- **Known issues:** None new.
- **Outstanding work:** Phase 0 tasks T-002 to T-004 still need acceptance criteria before they can move to `Ready`.
- **Blockers / questions for the owner:** Which Phase 0 task to start first, and whether to approve the acceptance criteria proposed in chat.
- **Recommended next steps:** Define acceptance criteria for T-002, T-003 and T-004, then start the one the owner picks.

---

### 2026-12-20 — Claude (AI agent) — T-011 (licensing and standing rules)

- **Work completed:** Added `LICENSE` (Apache-2.0), `LICENSE-CONTENT` (CC BY 4.0), and `LICENSING.md`. Updated `README.md` (Licence section, repository guide) and `CONTRIBUTING.md` (licensing note) and the PR template. Recorded D-083 (licensing) and D-084 (standing push approval and GitHub-docs upkeep) in `decisions.md` §14 and marked the licence questions in §12 as decided or partly decided. Rewrote `AGENTS.md` §5.2, added §5.3, and updated §3, §6, §8. Aligned `Master prompt.md` §22. Updated the `CLAUDE.md` and `GEMINI.md` pointers and added pointers for Cursor, Cline, Windsurf, Aider, and Copilot. Added the new licence files to the CI required-files check. Added T-012.
- **Files created or modified:** created `LICENSE`, `LICENSE-CONTENT`, `LICENSING.md`, `.cursor/rules/project.mdc`, `.clinerules`, `.windsurfrules`, `.aider.conf.yml`, `.github/copilot-instructions.md`. Modified `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `README.md`, `CONTRIBUTING.md`, `.github/PULL_REQUEST_TEMPLATE.md`, `.github/workflows/repo-checks.yml`, `decisions.md`, `project-bible.md`, `Master prompt.md`, `task-registry.md`, `changelog.md`, `handover.md`.
- **Decisions made / proposals raised:** D-083 `DECIDED`: Apache-2.0 for code, CC BY 4.0 for project-written content, no relicensing of third-party legal documents, media and model weights per item. The owner asked for an open-source licence; the specific licences were **selected by the agent**, so the owner should confirm or change them. D-084 `DECIDED`: standing approval to push verified work to `origin/main`, plus the duty to keep GitHub-facing documents current. It replaces the branch and push-on-request parts of D-081.
- **Assumptions:** Apache-2.0 and CC BY 4.0 fit an open civic project that wants wide reuse. Copyright holder is stated as "The Citizen's Handbook contributors". The standing approval covers `origin/main` only.
- **Tests performed and results:** Compared `LICENSE` and `LICENSE-CONTENT` with the canonical texts fetched from apache.org and creativecommons.org: word-for-word identical (only line wrapping and blank lines differ). Ran the CI checks locally: required files present, relative Markdown links resolve, no AI attribution in unpushed commits, workflow YAML parses, `git diff --check` clean. **Not tested:** rendering of the `decisions.md` tables in a Markdown viewer, and the GitHub licence-detection badge (check the repository sidebar after pushing).
- **Known issues:** CC BY 4.0 allows commercial reuse and adaptation of the project's content with credit. If the owner wants a share-alike or non-commercial term, that is a change to D-083. The legal content is unverified, and CC BY does not make it reviewed. The licensing scheme has not had legal review (T-012).
- **Outstanding work:** Owner to confirm D-083 and D-084 (and the still-`PROPOSED` D-081 and D-082). T-012 legal review. Optional dedicated conduct and security contact.
- **Blockers / questions for the owner:** Confirm Apache-2.0 plus CC BY 4.0, or choose different licences (for example CC BY-SA 4.0 for content).
- **Recommended next steps:** Define acceptance criteria for T-002 to T-004 so they can move to `Ready`.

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
