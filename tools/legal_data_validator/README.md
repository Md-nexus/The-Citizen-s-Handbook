# legal_data_validator

A small Dart tool that checks the legal-data contracts in [`../../legal-data/`](../../legal-data/README.md).

It checks that:

- every schema in `legal-data/schema/` is a valid JSON Schema (draft 2020-12);
- every record in `legal-data/examples/valid/` passes its schema and is marked as an example;
- every record in `legal-data/examples/invalid/` fails, so the rules cannot silently stop working;
- cross-references resolve (documents, provisions, sources, cases, passages, rules, reviews, and release items);
- effective-date ranges are in order.

## Run it

Needs the Dart SDK (installed with Flutter). From the repository root:

```bash
bash tools/legal_data_validator/run_tests.sh
```

That runs `dart analyze`, the validator, and the unit tests. To run only the validator:

```bash
cd tools/legal_data_validator
dart pub get
dart run bin/validate.dart            # validates ../../legal-data
dart run bin/validate.dart some/dir   # validates another legal-data directory
```

It exits with a non-zero status and lists each problem when validation fails.

## Why `run_tests.sh`

`dart test` writes a generated Dart file that embeds the package path in a single-quoted string without escaping it. A checkout path that contains an apostrophe, such as `The Citizen's Handbook`, makes the test runner fail to compile. When the path contains an apostrophe, `run_tests.sh` runs everything from a temporary copy at a safe path. Otherwise (including on GitHub Actions) it runs in place.

## Tests

`test/validator_test.dart` checks that the shipped examples and cross-references are clean. Each rule is tested by taking a valid record, confirming it passes, breaking exactly one rule, and confirming it is then rejected.

All data used is fictional. Do not add real legal text or real personal data to the fixtures.
