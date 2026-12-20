import 'dart:convert';
import 'dart:io';

import 'package:json_schema/json_schema.dart';

/// Primary-key field for each record type.
const Map<String, String> idField = {
  'source_record': 'source_id',
  'legal_document': 'document_id',
  'legal_provision': 'provision_id',
  'court_case': 'case_id',
  'case_passage': 'passage_id',
  'legal_rule': 'rule_id',
  'review_record': 'review_id',
  'content_release': 'release_id',
};

String schemaFileFor(String recordType) =>
    '${recordType.replaceAll('_', '-')}.schema.json';

dynamic _readJson(File f) => jsonDecode(f.readAsStringSync());

/// Loads every schema in [schemaDir], keyed by record type, plus the shared
/// common schema. Throws if a schema does not compile.
Map<String, JsonSchema> loadSchemas(Directory schemaDir) {
  final byUri = <String, Map<String, dynamic>>{};
  final files = schemaDir
      .listSync()
      .whereType<File>()
      .where((f) => f.path.endsWith('.schema.json'))
      .toList()
    ..sort((a, b) => a.path.compareTo(b.path));
  for (final f in files) {
    final m = _readJson(f) as Map<String, dynamic>;
    byUri[m[r'$id'] as String] = m;
  }
  final provider = RefProvider.sync((String ref) {
    final base = ref.split('#').first;
    return byUri[base];
  });
  final out = <String, JsonSchema>{};
  for (final type in idField.keys) {
    final f = File('${schemaDir.path}/${schemaFileFor(type)}');
    if (!f.existsSync()) {
      throw StateError('Missing schema file for $type: ${f.path}');
    }
    out[type] = JsonSchema.create(
      _readJson(f),
      schemaVersion: SchemaVersion.draft2020_12,
      refProvider: provider,
    );
  }
  return out;
}

List<File> _jsonFiles(Directory d) => d.existsSync()
    ? (d.listSync().whereType<File>().where((f) => f.path.endsWith('.json')).toList()
      ..sort((a, b) => a.path.compareTo(b.path)))
    : <File>[];

String _name(File f) => f.uri.pathSegments.last;

/// Validates schemas, example records, and cross-references under
/// [legalDataDir]. Returns a list of problems; empty means everything passed.
List<String> validateLegalData(String legalDataDir) {
  final problems = <String>[];
  final schemaDir = Directory('$legalDataDir/schema');
  final Map<String, JsonSchema> schemas;
  try {
    schemas = loadSchemas(schemaDir);
  } catch (e) {
    return ['Schema load failed: $e'];
  }

  // ---- valid examples
  final records = <String, Map<String, Map<String, dynamic>>>{
    for (final t in idField.keys) t: {},
  };
  for (final f in _jsonFiles(Directory('$legalDataDir/examples/valid'))) {
    final label = 'valid/${_name(f)}';
    final dynamic data;
    try {
      data = _readJson(f);
    } catch (e) {
      problems.add('$label: not valid JSON ($e)');
      continue;
    }
    if (data is! Map<String, dynamic>) {
      problems.add('$label: top level must be an object');
      continue;
    }
    final type = data['record_type'];
    if (type is! String || !schemas.containsKey(type)) {
      problems.add('$label: unknown or missing record_type "$type"');
      continue;
    }
    final result = schemas[type]!.validate(data);
    if (!result.isValid) {
      for (final err in result.errors) {
        problems.add('$label: ${err.instancePath} ${err.message}');
      }
      continue;
    }
    if (data['example_only'] != true) {
      problems.add('$label: example records must set "example_only": true');
    }
    final id = data[idField[type]] as String;
    if (records[type]!.containsKey(id)) {
      problems.add('$label: duplicate $type id "$id"');
    }
    records[type]![id] = data;
    _checkExampleIds(label, data, problems);
    _checkDates(label, data, problems);
  }

  // ---- invalid examples must fail
  for (final f in _jsonFiles(Directory('$legalDataDir/examples/invalid'))) {
    final label = 'invalid/${_name(f)}';
    final dynamic data;
    try {
      data = _readJson(f);
    } catch (e) {
      problems.add('$label: not valid JSON ($e)');
      continue;
    }
    final reason = data is Map ? data['expect_failure_reason'] : null;
    final record = data is Map ? data['record'] : null;
    if (reason is! String || reason.isEmpty || record is! Map<String, dynamic>) {
      problems.add('$label: needs "expect_failure_reason" and "record"');
      continue;
    }
    final type = record['record_type'];
    if (type is! String || !schemas.containsKey(type)) {
      problems.add('$label: unknown or missing record_type "$type"');
      continue;
    }
    if (schemas[type]!.validate(record).isValid) {
      problems.add('$label: should have been rejected but passed ($reason)');
    }
  }

  _checkReferences(records, problems);
  return problems;
}

void _checkExampleIds(String label, Map<String, dynamic> rec, List<String> problems) {
  void walk(String key, dynamic v) {
    if (v is String && (key.endsWith('_id') || key == 'source_ids') && !v.startsWith('example-')) {
      problems.add('$label: "$key" value "$v" must start with "example-"');
    } else if (v is List) {
      for (final e in v) {
        walk(key, e);
      }
    } else if (v is Map) {
      v.forEach((k, e) => walk(k as String, e));
    }
  }

  rec.forEach(walk);
}

void _checkDates(String label, Map<String, dynamic> rec, List<String> problems) {
  final from = rec['effective_from'];
  final to = rec['effective_to'];
  if (from is String && to is String && to.compareTo(from) < 0) {
    problems.add('$label: effective_to ($to) is before effective_from ($from)');
  }
}

void _checkReferences(
  Map<String, Map<String, Map<String, dynamic>>> r,
  List<String> problems,
) {
  bool has(String type, String id) => r[type]!.containsKey(id);
  bool hasAny(String id) => r.values.any((m) => m.containsKey(id));

  void need(String where, String field, String id, List<String> types) {
    if (!types.any((t) => has(t, id))) {
      problems.add('$where: $field "$id" does not match any ${types.join(' or ')}');
    }
  }

  List<String> strs(dynamic v) => v is List ? v.cast<String>() : const [];

  for (final e in r['legal_document']!.entries) {
    final w = 'legal_document ${e.key}';
    for (final s in strs(e.value['source_ids'])) {
      need(w, 'source_ids', s, ['source_record']);
    }
    for (final a in (e.value['amendments'] as List? ?? const [])) {
      final id = (a as Map)['amending_document_id'];
      if (id is String) need(w, 'amending_document_id', id, ['legal_document']);
    }
  }
  for (final e in r['legal_provision']!.entries) {
    final w = 'legal_provision ${e.key}';
    need(w, 'document_id', e.value['document_id'] as String, ['legal_document']);
    for (final s in strs(e.value['source_ids'])) {
      need(w, 'source_ids', s, ['source_record']);
    }
    final p = e.value['parent_provision_id'];
    if (p is String) {
      need(w, 'parent_provision_id', p, ['legal_provision']);
      final parent = r['legal_provision']![p];
      if (parent != null && parent['document_id'] != e.value['document_id']) {
        problems.add('$w: parent "$p" belongs to a different document');
      }
    }
  }
  for (final e in r['court_case']!.entries) {
    final w = 'court_case ${e.key}';
    for (final s in strs(e.value['source_ids'])) {
      need(w, 'source_ids', s, ['source_record']);
    }
    for (final p in strs(e.value['summary_passage_ids'])) {
      need(w, 'summary_passage_ids', p, ['case_passage']);
      final passage = r['case_passage']![p];
      if (passage != null && passage['case_id'] != e.key) {
        problems.add('$w: summary passage "$p" belongs to a different case');
      }
    }
    for (final lp in (e.value['legal_principles'] as List? ?? const [])) {
      for (final p in strs((lp as Map)['passage_ids'])) {
        need(w, 'passage_ids', p, ['case_passage']);
      }
    }
    for (final sc in (e.value['statutes_considered'] as List? ?? const [])) {
      final m = sc as Map;
      need(w, 'statutes_considered.document_id', m['document_id'] as String, ['legal_document']);
      for (final p in strs(m['provision_ids'])) {
        need(w, 'statutes_considered.provision_ids', p, ['legal_provision']);
      }
    }
    for (final h in (e.value['subsequent_history'] as List? ?? const [])) {
      final id = (h as Map)['related_case_id'];
      if (id is String) need(w, 'related_case_id', id, ['court_case']);
    }
  }
  for (final e in r['case_passage']!.entries) {
    final w = 'case_passage ${e.key}';
    need(w, 'case_id', e.value['case_id'] as String, ['court_case']);
    for (final s in strs(e.value['source_ids'])) {
      need(w, 'source_ids', s, ['source_record']);
    }
  }
  for (final e in r['legal_rule']!.entries) {
    final w = 'legal_rule ${e.key}';
    for (final f in ['supporting_source_ids', 'contrary_source_ids']) {
      for (final s in strs(e.value[f])) {
        need(w, f, s, ['legal_provision', 'case_passage']);
      }
    }
  }
  for (final e in r['review_record']!.entries) {
    final w = 'review_record ${e.key}';
    need(w, 'subject_id', e.value['subject_id'] as String, [e.value['subject_type'] as String]);
    final s = e.value['supersedes_review_id'];
    if (s is String) need(w, 'supersedes_review_id', s, ['review_record']);
  }
  for (final e in r['content_release']!.entries) {
    final w = 'content_release ${e.key}';
    for (final m in (e.value['source_manifest'] as List)) {
      need(w, 'source_manifest.source_id', (m as Map)['source_id'] as String, ['source_record']);
    }
    for (final it in (e.value['items'] as List)) {
      final m = it as Map;
      need(w, 'items.record_id', m['record_id'] as String, [m['record_type'] as String]);
      for (final id in strs(m['review_ids'])) {
        need(w, 'items.review_ids', id, ['review_record']);
      }
    }
    for (final id in strs(e.value['reviewer_approvals'])) {
      need(w, 'reviewer_approvals', id, ['review_record']);
    }
    for (final id in strs(e.value['superseded_record_ids'])) {
      if (!hasAny(id)) problems.add('$w: superseded_record_ids "$id" matches no record');
    }
  }
}
