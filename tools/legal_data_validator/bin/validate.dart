import 'dart:io';

import 'package:legal_data_validator/validator.dart';

/// Usage: dart run bin/validate.dart [path/to/legal-data]
void main(List<String> args) {
  final dir = args.isNotEmpty ? args.first : '../../legal-data';
  final problems = validateLegalData(dir);
  if (problems.isEmpty) {
    stdout.writeln('Legal-data schemas, examples, and cross-references are valid.');
    return;
  }
  stderr.writeln('Legal-data validation failed (${problems.length} problem(s)):');
  for (final p in problems) {
    stderr.writeln('  - $p');
  }
  exit(1);
}
