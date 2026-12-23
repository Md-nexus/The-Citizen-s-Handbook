<div align="center">

# The Citizen's Handbook

**Know your rights. Understand the law. Protect yourself.**

An open-source, offline-first Nigerian civic-rights and legal-literacy platform.

*You shouldn't need to be a lawyer to understand your rights.*

</div>

---

> [!IMPORTANT]
> **Project status: early planning (Phase 0).** There is no released app yet, and no legal content in this repository has been verified by a qualified reviewer. Nothing here is legal advice. See [Status](#status) and [Legal notice](#legal-notice).

## Why this project exists

Many Nigerians do not know the rights the law gives them, and the cost of that gap is highest during encounters with police and other enforcement personnel. A person who does not know what an officer may lawfully demand, search, seize, or compel is more exposed to intimidation, misinformation, and unlawful demands.

A digital copy of the Constitution is not enough. Legal text is hard to navigate, harder to interpret under pressure, and the Constitution is not the only source: agency powers come from enabling legislation, procedure, regulations, and court decisions. The Citizen's Handbook aims to turn ordinary-language questions into short, source-backed answers that point to the actual Nigerian legal authority.

The goal is **not** to encourage confrontation. It is to help people recognise the limits of lawful authority, communicate their position calmly, preserve evidence, and seek redress.

## What it is meant to become

Everything in this list is **planned**, not built. Detailed requirements are in [`project-bible.md`](project-bible.md).

| Capability | Intent |
| --- | --- |
| **Ask the Law** | Ask a question in plain language and get a concise answer grounded in a local, verified legal corpus. |
| **Emergency Mode** | Large-text, one-screen answers for people under pressure: direct answer first, safe steps, a short suggested statement, the exact legal source, and exceptions on demand. |
| **Legal library** | The Constitution, federal and state legislation, regulations, and Nigerian court judgments, searchable offline. |
| **Agency encounter guides** | Separate legal profiles for the Police, FRSC, VIO, Customs, Immigration, DSS, the Correctional Service, and others. No agency is assumed to have another's powers. |
| **Case law and Similar Cases** | Real judgments with court, date, holding, precedential status, and subsequent history, linked to the original document. |
| **Rights Recorder** | Local-first recording with hashing and an export log, to help preserve evidence. It does not promise admissibility. |
| **Video library** | Official, verified, and reviewed educational clips, labelled by what was actually checked, with redistribution rights confirmed. |
| **Rights Practice and Quick Rights Cards** | Learn common scenarios before an encounter, and save verified summaries for offline use. |
| **Get Help** | Verified complaint and legal-aid routes, such as the NHRC and the Legal Aid Council. |

## Principles

1. **Answer first.** In an urgent situation the direct legal position comes before explanation or caveats.
2. **Never invent law.** No fabricated sections, cases, quotations, warrant requirements, or legal tests.
3. **The legal corpus is the authority, not the AI model.** The model interprets retrieved sources. It does not supply legal conclusions from memory.
4. **Use Nigerian law.** Foreign legal standards are not imported as Nigerian rules.
5. **Safety first.** The app never advises physical resistance, threats, or escalation.
6. **Offline-first and free.** Core rights information needs no account, no subscription, and no network connection.
7. **Private by design.** Questions, recordings, and locations are not uploaded by default.
8. **Traceable and reviewed.** Every legal claim links to a source record, and legal conclusions need qualified human review.
9. **Independent.** Institutional partnership must never control legal conclusions or corrections.

The full operating rules are in [`project-bible.md` §0](project-bible.md).

## How it is intended to work

```mermaid
flowchart LR
    Q["Question"] --> C["Classify: agency, action, jurisdiction"]
    C --> R["Retrieve from local legal corpus"]
    R --> L["Apply reviewed legal rules"]
    L --> V["Validate authority and citations"]
    V --> A["Answer first, then steps, wording, sources"]
```

The target design is a Flutter Android app with an on-device quantised language model, a local legal database, local search, and a deterministic rules layer. Flutter is decided (D-085); the other technology choices are **proposals** until prototyped and benchmarked. See [`decisions.md`](decisions.md) §11.

## Status

| Phase | Focus | State |
| --- | --- | --- |
| 0 | Foundation: governance, requirements, schemas, review workflow, threat model | In progress |
| 1 | Legal corpus prototype | Not started |
| 2 | Rights Intelligence prototype (retrieval, rules, local model) | Not started |
| 3 | Android MVP | Not started |
| 4 | More agencies and case law | Not started |
| 5 | Rights Recorder | Not started |
| 6 | Video library and Rights Practice | Not started |
| 7 | Public beta | Not started |
| 8 | Institutional engagement | Not started |

The live task list is [`task-registry.md`](task-registry.md), and session notes are in [`handover.md`](handover.md). The full roadmap is in [`project-bible.md` §23](project-bible.md).

## Repository guide

| File | What it is |
| --- | --- |
| [`idea.md`](idea.md) | How the idea started and evolved. Context, not a specification. |
| [`project-bible.md`](project-bible.md) | The canonical product, engineering, legal-data, AI-behaviour, and governance reference. |
| [`decisions.md`](decisions.md) | The decision register. Shows what is `DECIDED`, `PROPOSED`, and `OPEN`. |
| [`Master prompt.md`](Master%20prompt.md) | The collaboration and development directive for humans and AI agents. |
| [`AGENTS.md`](AGENTS.md) | Rules every AI agent follows. Start here if you are an agent. |
| [`task-registry.md`](task-registry.md) | Work items, status, and acceptance criteria. |
| [`handover.md`](handover.md) | Session-to-session handover log. |
| [`changelog.md`](changelog.md) | Meaningful changes to the project. |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | How to take part. |
| [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) | Expected behaviour. |
| [`SECURITY.md`](SECURITY.md) | How to report a vulnerability. |
| [`LICENSING.md`](LICENSING.md), [`LICENSE`](LICENSE), [`LICENSE-CONTENT`](LICENSE-CONTENT) | Which licence covers what, and the licence texts. |
| [`RESEARCH_REGISTER.md`](RESEARCH_REGISTER.md) | Legal and technical research questions, sources consulted, and findings. Seeded, nothing researched yet; not a source of law. |
| [`docs/legal-governance/`](docs/legal-governance/primary-sources.md) | Governance research, starting with a survey of primary sources for Nigerian legislation and judgments. |
| [`legal-data/`](legal-data/README.md) | JSON Schema contracts for legal sources, legislation, cases, rules, reviews, and releases, with fictional examples only. Real legal text is not stored here yet. |
| [`tools/`](tools/legal_data_validator/README.md) | Project tooling. Currently the Dart validator for `legal-data/`. |
| [`app/`](app) | Offline-first Android prototype (Kotlin + Jetpack Compose) implementing the handbook UI, local legal-data validator, Rights Recorder (audio-only local capture, SHA-256 hashing, export), practice scenarios, and governance views. All legal content remains **unverified**. |
| [`.github/`](.github) | Issue forms, pull-request template, and repository checks. |
| [`.githooks/`](.githooks) | Commit and push guards (see [Working with AI agents](#working-with-ai-agents)). |

The Android debug APK builds via `./gradlew :app:assembleDebug` (output: `app/build/outputs/apk/debug/app-debug.apk`). It requests no `INTERNET` permission and stores all data locally on device. The real, reviewer-approved legal corpus will be added once reviewed; see the proposed structure in [`project-bible.md` §20](project-bible.md).

## How you can help

The project needs more than developers. Small, well-defined tasks are welcome from:

- Constitutional, criminal-law, human-rights, and evidence-law practitioners
- Legal researchers, law students, and legal clinics
- Software developers and AI researchers
- Security and privacy specialists
- Translators and civic educators

Read [`CONTRIBUTING.md`](CONTRIBUTING.md), then look at [`task-registry.md`](task-registry.md) or open an issue. If you spot an incorrect citation, an outdated law, or a misleading summary, use the **Legal correction** issue form.

## Working with AI agents

AI agents are welcome as contributors under the same rules as everyone else. Every agent must start from [`AGENTS.md`](AGENTS.md), which covers read order, protected files, change safety, and handover duties.

Commits in this repository are authored by their human owner. Tooling adds nothing to commit messages: no `Co-authored-by` trailers and no "generated by" lines. This is enforced by the hooks in `.githooks/`. After cloning, enable them once:

```bash
git config core.hooksPath .githooks
```

## Legal notice

The Citizen's Handbook is an independent public-interest project. It is **not** a law firm, a court, a government service, or a police system, and it does not provide legal advice or create a lawyer-client relationship. It aims to provide accurate, source-backed legal *information*.

Legal material in this repository is **unverified** unless it is explicitly marked as reviewed and approved. Laws change and courts overrule one another, so check the source and consult a qualified Nigerian lawyer for advice on a specific situation. If you are in immediate danger, your physical safety comes before asserting a legal position.

No endorsement, partnership, or participation by any person, agency, or institution should be assumed unless it is stated and documented here.

## Licence

The Citizen's Handbook is open source. Different kinds of material need different licences, and [`LICENSING.md`](LICENSING.md) is the full guide.

- **Source code:** [Apache License 2.0](LICENSE).
- **Documentation and original content** written by the project (guides, Quick Rights Cards, project documents): [Creative Commons Attribution 4.0 International](LICENSE-CONTENT) (CC BY 4.0).
- **Third-party legal documents** (legislation, gazettes, judgments, official publications): **not relicensed**. Each keeps its own status and terms, and public availability does not by itself grant redistribution rights.
- **Media and AI model weights:** decided per item and recorded in its metadata.

This licensing scheme has not yet been reviewed by a lawyer (see [`LICENSING.md`](LICENSING.md)). The decision is recorded as D-083 in [`decisions.md`](decisions.md).

## Independence

The project serves the law and the citizen, not the institution being questioned. It intends to remain independent of government and political parties, even if institutions later collaborate with it.
