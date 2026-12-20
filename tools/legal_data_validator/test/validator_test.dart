import 'dart:convert';
import 'dart:io';

import 'package:legal_data_validator/validator.dart';
import 'package:test/test.dart';

const legalData = '../../legal-data';

Map<String, dynamic> load(String name) =>
    jsonDecode(File('$legalData/examples/valid/$name').readAsStringSync())
        as Map<String, dynamic>;

Map<String, dynamic> copy(Map<String, dynamic> m) =>
    jsonDecode(jsonEncode(m)) as Map<String, dynamic>;

void main() {
  final schemas = loadSchemas(Directory('$legalData/schema'));
  bool ok(Map<String, dynamic> r) =>
      schemas[r['record_type']]!.validate(r).isValid;

  /// The record passes as given and fails once [break_] is applied.
  void rule(String name, Map<String, dynamic> good, void Function(Map<String, dynamic>) break_) {
    test(name, () {
      expect(ok(good), isTrue, reason: 'the unbroken record must be valid');
      final bad = copy(good);
      break_(bad);
      expect(ok(bad), isFalse, reason: 'the broken record must be rejected');
    });
  }

  test('shipped examples, invalid examples, and cross-references all check out', () {
    expect(validateLegalData(legalData), isEmpty);
  });

  group('review rules', () {
    final doc = load('legal-document.json');
    final reviewedDoc = copy(doc)
      ..['review_status'] = 'reviewed'
      ..['reviewed_by'] = 'Example Reviewer (fictional)'
      ..['reviewed_at'] = '2026-01-02T00:00:00Z';
    rule('reviewed document needs reviewer', reviewedDoc, (r) => r.remove('reviewed_by'));
    rule('reviewed document needs review time', reviewedDoc, (r) => r.remove('reviewed_at'));

    final kase = load('court-case.json');
    final reviewedCase = copy(kase)
      ..['review_status'] = 'reviewed'
      ..['reviewed_by'] = 'Example Reviewer (fictional)'
      ..['reviewed_at'] = '2026-01-02T00:00:00Z'
      ..['holding'] = 'Placeholder holding.'
      ..['judgment_date'] = '2020-01-01'
      ..['subsequent_history_checked'] = true;
    rule('reviewed case needs history checked', reviewedCase, (r) => r['subsequent_history_checked'] = false);
    rule('reviewed case needs a holding', reviewedCase, (r) => r.remove('holding'));
    rule('reviewed case needs traceable passages', reviewedCase, (r) => r['summary_passage_ids'] = []);
  });

  group('provenance and jurisdiction', () {
    rule('document needs a source', load('legal-document.json'), (r) => r['source_ids'] = []);
    rule('document jurisdiction must be Nigerian', load('legal-document.json'), (r) => r['jurisdiction'] = 'GB');
    rule('state jurisdiction code is accepted, bad one rejected',
        copy(load('legal-document.json'))..['jurisdiction'] = 'NG-LA', (r) => r['jurisdiction'] = 'NG-lagos');
    rule('rule needs supporting authority', load('legal-rule.json'), (r) => r['supporting_source_ids'] = []);
    rule('rule needs an origin', load('legal-rule.json'), (r) => r.remove('origin'));
    rule('source past unprocessed needs hash', load('source-record-act.json'), (r) => r.remove('source_file_hash'));
    rule('unknown reuse forbids redistribution', load('source-record-act.json'), (r) => r['redistribution_allowed'] = true);
    rule('open licence may allow redistribution',
        copy(load('source-record-act.json'))
          ..['licence_or_reuse_status'] = 'open_licence'
          ..['redistribution_allowed'] = true,
        (r) => r['licence_or_reuse_status'] = 'link_only');
    rule('unknown fields are rejected', load('legal-provision-1.json'), (r) => r['surprise'] = 1);
    rule('schema_version must match', load('legal-provision-1.json'), (r) => r['schema_version'] = '9.9.9');
  });

  group('release channels (D-086)', () {
    final dev = load('content-release-development.json');
    rule('development release must declare unverified content', dev, (r) => r['contains_unverified_content'] = false);

    final prod = copy(dev)
      ..remove('example_only')
      ..['channel'] = 'production'
      ..['contains_unverified_content'] = false
      ..['last_legal_verification_date'] = '2026-01-03'
      ..['reviewer_approvals'] = ['example-review-001']
      ..['items'] = [
        {
          'record_type': 'legal_document',
          'record_id': 'example-doc-001',
          'record_sha256': 'a' * 64,
          'review_status': 'approved_for_release',
          'review_ids': ['example-review-001'],
        }
      ];
    rule('production: item must be approved', prod, (r) => (r['items'] as List)[0]['review_status'] = 'reviewed');
    rule('production: item needs review IDs', prod, (r) => (r['items'] as List)[0].remove('review_ids'));
    rule('production: no example fixtures', prod, (r) => r['example_only'] = true);
    rule('production: cannot claim unverified content', prod, (r) => r['contains_unverified_content'] = true);
    rule('production: needs reviewer approvals', prod, (r) => r['reviewer_approvals'] = []);
    rule('production: needs a verification date', prod, (r) => r.remove('last_legal_verification_date'));
    rule('production: needs at least one item', prod, (r) => r['items'] = []);
  });

  group('cross-reference checks', () {
    late Directory tmp;
    setUp(() {
      tmp = Directory.systemTemp.createTempSync('legal-data-test');
      for (final e in Directory(legalData).listSync(recursive: true)) {
        final rel = e.path.substring(legalData.length);
        if (e is Directory) {
          Directory('${tmp.path}$rel').createSync(recursive: true);
        } else if (e is File) {
          e.copySync('${tmp.path}$rel');
        }
      }
    });
    tearDown(() => tmp.deleteSync(recursive: true));

    List<String> withEdit(String file, void Function(Map<String, dynamic>) edit) {
      final f = File('${tmp.path}/examples/valid/$file');
      final m = jsonDecode(f.readAsStringSync()) as Map<String, dynamic>;
      edit(m);
      f.writeAsStringSync(jsonEncode(m));
      return validateLegalData(tmp.path);
    }

    test('baseline copy is clean', () => expect(validateLegalData(tmp.path), isEmpty));
    test('dangling document reference is caught', () {
      final p = withEdit('legal-provision-1.json', (m) => m['document_id'] = 'example-doc-999');
      expect(p.join('\n'), contains('does not match'));
    });
    test('dangling source reference is caught', () {
      final p = withEdit('legal-document.json', (m) => m['source_ids'] = ['example-source-999']);
      expect(p.join('\n'), contains('does not match'));
    });
    test('rule pointing at nothing is caught', () {
      final p = withEdit('legal-rule.json', (m) => m['supporting_source_ids'] = ['example-prov-999']);
      expect(p.join('\n'), contains('does not match'));
    });
    test('example record without example_only is caught', () {
      final p = withEdit('legal-document.json', (m) => m.remove('example_only'));
      expect(p, isNotEmpty);
    });
    test('example ID without the example- prefix is caught', () {
      final p = withEdit('legal-document.json', (m) {
        m['document_id'] = 'real-looking-doc';
      });
      expect(p, isNotEmpty);
    });
    test('effective_to before effective_from is caught', () {
      final p = withEdit('legal-provision-1.json', (m) {
        m['effective_from'] = '2020-01-01';
        m['effective_to'] = '2019-01-01';
      });
      expect(p.join('\n'), contains('before effective_from'));
    });
  });
}
