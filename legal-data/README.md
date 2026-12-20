# Legal data contracts

This directory holds the **data contracts** for The Citizen's Handbook's legal corpus: JSON Schema files, plus small **fictional** example records that exercise them. It contains no real Nigerian legal text and no real legal claims.

> **Status:** schema version `0.1.0`, proposed in [`decisions.md`](../decisions.md) as D-087 (the owner has not yet confirmed it). All legal content built on these schemas stays `unverified` until a qualified reviewer approves it (D-086, [`project-bible.md`](../project-bible.md) §0.1).

## Layout

| Path | What it is |
| --- | --- |
| `schema/` | JSON Schema (draft 2020-12) files, one per record type, plus `common.schema.json` for shared definitions. |
| `examples/valid/` | Fictional records that must pass validation. |
| `examples/invalid/` | Fictional records that each break exactly one rule. The file states why it must fail. |
| [`../tools/legal_data_validator/`](../tools/legal_data_validator/) | The Dart tool that checks the schemas, the examples, and cross-references between records. |

## Record types

| `record_type` | Schema | Covers (project-bible.md) |
| --- | --- | --- |
| `source_record` | `source-record.schema.json` | §9.1 source hierarchy and provenance; the source fields of §9.2 and §9.3 |
| `legal_document` | `legal-document.schema.json` | §9.2 legislation record |
| `legal_provision` | `legal-provision.schema.json` | §9.2 sections and subsections as structured units |
| `court_case` | `court-case.schema.json` | §9.3 court judgment record |
| `case_passage` | `case-passage.schema.json` | §9.3 paragraph or page references |
| `legal_rule` | `legal-rule.schema.json` | §9.4 legal rule record |
| `review_record` | `review-record.schema.json` | §9.5 review workflow, §19 |
| `content_release` | `content-release.schema.json` | §9.6 versioning, plus the release channels of D-086 |

## Conventions

- **Every record** carries `schema_version`, `record_type`, and `review_status`. Unknown fields are rejected.
- **IDs** are lowercase, stable, human-readable, and never reused for a different record.
- **Provenance.** Every document, provision, case, passage, and rule points to at least one `SourceRecord` by ID. A source record past `unprocessed` needs a `source_file_hash`.
- **Jurisdiction.** Only Nigerian jurisdictions are accepted: `NG`, or an ISO 3166-2:NG code such as `NG-LA`. Foreign standards are not valid values.
- **Review.** A record at `reviewed` or later must name a reviewer and a review time. A reviewed case needs a holding, a checked subsequent history, and passages the summary can be traced to.
- **Rules.** A rule needs supporting authority, an `origin` (`human_drafted`, `ai_drafted`, `imported`), and a `version`. Origin never substitutes for review.
- **Redistribution.** `redistribution_allowed` may be `true` only when the reuse status allows it. `unknown` always forbids it (see [`LICENSING.md`](../LICENSING.md)).
- **Releases** have a `development` or `production` channel (D-086). A `development` release must declare `contains_unverified_content`. A `production` release must contain no example fixtures and no unverified content, and every item must be `approved_for_release` with review IDs, reviewer approvals, and a last legal verification date.
- **Examples** are fictional. Every example record has `example_only: true` and an ID starting with `example-`, so it cannot be mistaken for a real record or enter a production release.

## Deviations from project-bible.md §9

The bible's field lists are "suggested". These are the intentional differences.

- **Source fields are split out.** `source_url`, `source_file_hash`, `retrieved_at`, and `licence_or_reuse_status` live on `SourceRecord`. Documents, provisions, cases, passages, and rules reference sources through `source_ids`. This avoids repeating provenance and lets one source back many records.
- **Case references become records.** `paragraph_or_page_references` is modelled as `CasePassage` records, so a summary can point to specific passages through `summary_passage_ids`.
- **Renamed fields.** `reviewer` is `reviewed_by`, `review_date` is `reviewed_at`, and `agency` is `agency_id`.
- **Review state.** `confidence_or_review_state` and `legal_review_status` are folded into one `review_status` (the §9.5 values) plus an optional `confidence_note` on rules.
- **Added fields.** `example_only`, `schema_version`, and `record_type`, which the bible does not list. Provisions also carry `order` and `source_locator`. Documents carry `source_ids` rather than a single URL.

## Not covered yet

These entities are not yet modelled: `Agency`, `AgencyPower`, `Jurisdiction` reference data, guides, cards, media, and incidents. `agency_id` on a rule is a plain ID with no schema behind it yet. Storage (for example SQLite) is not decided by these schemas.

## Validating

From the repository root:

```bash
bash tools/legal_data_validator/run_tests.sh
```

This analyses the Dart package, validates the schemas, examples, and cross-references, and runs the unit tests. Each rule has a test that passes a good record and fails once exactly that rule is broken. See [`tools/legal_data_validator/README.md`](../tools/legal_data_validator/README.md).

## Changing a schema

1. Check whether the change is a breaking one. Adding an optional field is not. Removing or renaming a field, tightening a rule, or changing an enum is.
2. Change the schema, the affected valid and invalid examples, and the validator tests together.
3. Bump `schema_version` in `schema/common.schema.json` and in every example when the change is breaking, and record why in `changelog.md`.
4. If the change alters a contract that other work depends on, add or supersede a decision in `decisions.md`.
5. Run the validator and tests, and update the docs that describe the schemas ([`AGENTS.md`](../AGENTS.md) §4 and §5.3).
