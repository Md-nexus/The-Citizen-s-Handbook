import Ajv2020 from 'ajv/dist/2020';
import addFormats from 'ajv-formats';
import type {
  CorpusRecordWrapper,
  InvalidFixtureWrapper,
  RecordType,
  ValidationIssue,
  ValidationResult,
} from '../types/handbook';

// Load real repository JSON Schemas and fictional fixtures via Vite glob imports.
const schemaModules = import.meta.glob('../../legal-data/schema/*.schema.json', {
  eager: true,
  import: 'default',
}) as Record<string, Record<string, unknown>>;

const validFixtureModules = import.meta.glob('../../legal-data/examples/valid/*.json', {
  eager: true,
  import: 'default',
}) as Record<string, Record<string, unknown>>;

const invalidFixtureModules = import.meta.glob('../../legal-data/examples/invalid/*.json', {
  eager: true,
  import: 'default',
}) as Record<string, { expect_failure_reason?: string; record?: Record<string, unknown> }>;

export const ID_FIELD_MAP: Record<RecordType, string> = {
  source_record: 'source_id',
  legal_document: 'document_id',
  legal_provision: 'provision_id',
  court_case: 'case_id',
  case_passage: 'passage_id',
  legal_rule: 'rule_id',
  review_record: 'review_id',
  content_release: 'release_id',
};

export const RECORD_TYPES = Object.keys(ID_FIELD_MAP) as RecordType[];

export const SCHEMA_VERSION = '0.1.0';

function baseName(path: string): string {
  const parts = path.split('/');
  return parts[parts.length - 1] ?? path;
}

export function getLoadedSchemas(): Array<{
  fileName: string;
  id: string;
  title: string;
  description: string;
  schema: Record<string, unknown>;
}> {
  return Object.entries(schemaModules)
    .map(([path, schema]) => ({
      fileName: baseName(path),
      id: String(schema.$id ?? baseName(path)),
      title: String(schema.title ?? baseName(path)),
      description: String(schema.description ?? ''),
      schema,
    }))
    .sort((a, b) => a.fileName.localeCompare(b.fileName));
}

export function getValidFixtures(): CorpusRecordWrapper[] {
  return Object.entries(validFixtureModules)
    .map(([path, data]) => {
      const recordType = String(data.record_type ?? 'source_record') as RecordType;
      const pk = ID_FIELD_MAP[recordType] ?? 'id';
      return {
        id: String(data[pk] ?? baseName(path)),
        fileName: baseName(path),
        recordType,
        data,
        isFixture: true,
      };
    })
    .sort((a, b) => a.fileName.localeCompare(b.fileName));
}

export function getInvalidFixtures(): InvalidFixtureWrapper[] {
  return Object.entries(invalidFixtureModules)
    .map(([path, raw]) => ({
      fileName: baseName(path),
      expectFailureReason: String(raw.expect_failure_reason ?? 'Expected schema rejection'),
      record: (raw.record ?? {}) as Record<string, unknown>,
    }))
    .sort((a, b) => a.fileName.localeCompare(b.fileName));
}

let cachedAjv: Ajv2020 | null = null;

function getAjv(): Ajv2020 {
  if (cachedAjv) return cachedAjv;
  const ajv = new Ajv2020({
    allErrors: true,
    strict: false,
    validateFormats: true,
  });
  addFormats(ajv);
  for (const [, schema] of Object.entries(schemaModules)) {
    ajv.addSchema(schema);
  }
  cachedAjv = ajv;
  return ajv;
}

function schemaUriFor(recordType: RecordType): string | null {
  const targetFile = `${recordType.replace(/_/g, '-')}.schema.json`;
  for (const [path, schema] of Object.entries(schemaModules)) {
    if (baseName(path) === targetFile) {
      return String(schema.$id ?? '');
    }
  }
  return null;
}

function checkExampleIds(record: Record<string, unknown>, issues: ValidationIssue[]) {
  const walk = (key: string, value: unknown) => {
    if (
      typeof value === 'string' &&
      (key.endsWith('_id') || key === 'source_ids') &&
      !value.startsWith('example-')
    ) {
      issues.push({
        path: `/${key}`,
        message: `Example fixture "${key}" value "${value}" must start with "example-"`,
        source: 'example_policy',
      });
    } else if (Array.isArray(value)) {
      for (const item of value) {
        walk(key, item);
      }
    } else if (value && typeof value === 'object') {
      for (const [k, v] of Object.entries(value as Record<string, unknown>)) {
        walk(k, v);
      }
    }
  };
  walk('', record);
}

function checkDates(record: Record<string, unknown>, issues: ValidationIssue[]) {
  const from = record.effective_from;
  const to = record.effective_to;
  if (typeof from === 'string' && typeof to === 'string' && to < from) {
    issues.push({
      path: '/effective_to',
      message: `effective_to (${to}) is before effective_from (${from})`,
      source: 'date_order',
    });
  }
}

export function validateRecord(
  record: Record<string, unknown>,
  options?: { enforceExamplePolicy?: boolean }
): ValidationResult {
  const issues: ValidationIssue[] = [];
  const rawType = record.record_type;
  if (typeof rawType !== 'string' || !RECORD_TYPES.includes(rawType as RecordType)) {
    return {
      valid: false,
      recordType: String(rawType ?? 'unknown'),
      issues: [
        {
          path: '/record_type',
          message: `Unknown or missing record_type "${String(rawType ?? '')}". Expected one of: ${RECORD_TYPES.join(', ')}`,
          source: 'schema',
        },
      ],
    };
  }
  const recordType = rawType as RecordType;
  const ajv = getAjv();
  const uri = schemaUriFor(recordType);
  const validate = uri ? ajv.getSchema(uri) : undefined;
  if (!validate) {
    return {
      valid: false,
      recordType,
      issues: [
        {
          path: '/',
          message: `Could not locate compiled schema for ${recordType}`,
          source: 'schema',
        },
      ],
    };
  }

  const ok = Boolean(validate(record));
  if (!ok && validate.errors) {
    for (const err of validate.errors) {
      issues.push({
        path: err.instancePath || '/',
        message: err.message ?? 'Schema validation error',
        source: 'schema',
      });
    }
  }

  if (options?.enforceExamplePolicy && record.example_only === true) {
    checkExampleIds(record, issues);
  }
  checkDates(record, issues);

  return {
    valid: issues.length === 0,
    recordType,
    issues,
  };
}

export interface CrossReferenceEdge {
  fromType: RecordType;
  fromId: string;
  field: string;
  toId: string;
  expectedTypes: RecordType[];
  resolved: boolean;
}

/**
 * Mirrors tools/legal_data_validator/lib/validator.dart _checkReferences
 */
export function checkCorpusCrossReferences(allRecords: CorpusRecordWrapper[]): {
  edges: CrossReferenceEdge[];
  problems: ValidationIssue[];
} {
  const byType: Record<RecordType, Map<string, Record<string, unknown>>> = {
    source_record: new Map(),
    legal_document: new Map(),
    legal_provision: new Map(),
    court_case: new Map(),
    case_passage: new Map(),
    legal_rule: new Map(),
    review_record: new Map(),
    content_release: new Map(),
  };

  for (const wrapper of allRecords) {
    byType[wrapper.recordType].set(wrapper.id, wrapper.data);
  }

  const edges: CrossReferenceEdge[] = [];
  const problems: ValidationIssue[] = [];

  const has = (t: RecordType, id: string) => byType[t].has(id);
  const hasAny = (id: string) => RECORD_TYPES.some((t) => byType[t].has(id));
  const strs = (v: unknown): string[] =>
    Array.isArray(v) ? v.filter((x): x is string => typeof x === 'string') : [];

  const need = (
    fromType: RecordType,
    fromId: string,
    field: string,
    toId: string,
    expectedTypes: RecordType[]
  ) => {
    const resolved = expectedTypes.some((t) => has(t, toId));
    edges.push({ fromType, fromId, field, toId, expectedTypes, resolved });
    if (!resolved) {
      problems.push({
        path: `${fromType}:${fromId}.${field}`,
        message: `"${toId}" does not match any ${expectedTypes.join(' or ')}`,
        source: 'cross_reference',
      });
    }
  };

  for (const [id, data] of byType.legal_document.entries()) {
    for (const s of strs(data.source_ids)) {
      need('legal_document', id, 'source_ids', s, ['source_record']);
    }
    const amendments = Array.isArray(data.amendments) ? data.amendments : [];
    for (const a of amendments) {
      const amId = (a as Record<string, unknown>)?.amending_document_id;
      if (typeof amId === 'string') {
        need('legal_document', id, 'amendments.amending_document_id', amId, ['legal_document']);
      }
    }
  }

  for (const [id, data] of byType.legal_provision.entries()) {
    if (typeof data.document_id === 'string') {
      need('legal_provision', id, 'document_id', data.document_id, ['legal_document']);
    }
    for (const s of strs(data.source_ids)) {
      need('legal_provision', id, 'source_ids', s, ['source_record']);
    }
    if (typeof data.parent_provision_id === 'string') {
      need('legal_provision', id, 'parent_provision_id', data.parent_provision_id, [
        'legal_provision',
      ]);
      const parent = byType.legal_provision.get(data.parent_provision_id);
      if (parent && parent.document_id !== data.document_id) {
        problems.push({
          path: `legal_provision:${id}.parent_provision_id`,
          message: `Parent "${data.parent_provision_id}" belongs to a different document`,
          source: 'cross_reference',
        });
      }
    }
  }

  for (const [id, data] of byType.court_case.entries()) {
    for (const s of strs(data.source_ids)) {
      need('court_case', id, 'source_ids', s, ['source_record']);
    }
    for (const p of strs(data.summary_passage_ids)) {
      need('court_case', id, 'summary_passage_ids', p, ['case_passage']);
      const passage = byType.case_passage.get(p);
      if (passage && passage.case_id !== id) {
        problems.push({
          path: `court_case:${id}.summary_passage_ids`,
          message: `Summary passage "${p}" belongs to a different case`,
          source: 'cross_reference',
        });
      }
    }
    const principles = Array.isArray(data.legal_principles) ? data.legal_principles : [];
    for (const lp of principles) {
      for (const p of strs((lp as Record<string, unknown>)?.passage_ids)) {
        need('court_case', id, 'legal_principles.passage_ids', p, ['case_passage']);
      }
    }
    const considered = Array.isArray(data.statutes_considered) ? data.statutes_considered : [];
    for (const sc of considered) {
      const m = sc as Record<string, unknown>;
      if (typeof m.document_id === 'string') {
        need('court_case', id, 'statutes_considered.document_id', m.document_id, [
          'legal_document',
        ]);
      }
      for (const p of strs(m.provision_ids)) {
        need('court_case', id, 'statutes_considered.provision_ids', p, ['legal_provision']);
      }
    }
    const history = Array.isArray(data.subsequent_history) ? data.subsequent_history : [];
    for (const h of history) {
      const rel = (h as Record<string, unknown>)?.related_case_id;
      if (typeof rel === 'string') {
        need('court_case', id, 'subsequent_history.related_case_id', rel, ['court_case']);
      }
    }
  }

  for (const [id, data] of byType.case_passage.entries()) {
    if (typeof data.case_id === 'string') {
      need('case_passage', id, 'case_id', data.case_id, ['court_case']);
    }
    for (const s of strs(data.source_ids)) {
      need('case_passage', id, 'source_ids', s, ['source_record']);
    }
  }

  for (const [id, data] of byType.legal_rule.entries()) {
    for (const field of ['supporting_source_ids', 'contrary_source_ids']) {
      for (const s of strs(data[field])) {
        need('legal_rule', id, field, s, ['legal_provision', 'case_passage']);
      }
    }
  }

  for (const [id, data] of byType.review_record.entries()) {
    if (typeof data.subject_type === 'string' && typeof data.subject_id === 'string') {
      if (RECORD_TYPES.includes(data.subject_type as RecordType)) {
        need('review_record', id, 'subject_id', data.subject_id, [data.subject_type as RecordType]);
      }
    }
    if (typeof data.supersedes_review_id === 'string') {
      need('review_record', id, 'supersedes_review_id', data.supersedes_review_id, [
        'review_record',
      ]);
    }
  }

  for (const [id, data] of byType.content_release.entries()) {
    const manifest = Array.isArray(data.source_manifest) ? data.source_manifest : [];
    for (const m of manifest) {
      const sid = (m as Record<string, unknown>)?.source_id;
      if (typeof sid === 'string') {
        need('content_release', id, 'source_manifest.source_id', sid, ['source_record']);
      }
    }
    const items = Array.isArray(data.items) ? data.items : [];
    for (const it of items) {
      const m = it as Record<string, unknown>;
      if (typeof m.record_type === 'string' && typeof m.record_id === 'string') {
        if (RECORD_TYPES.includes(m.record_type as RecordType)) {
          need('content_release', id, 'items.record_id', m.record_id, [
            m.record_type as RecordType,
          ]);
        }
      }
      for (const rid of strs(m.review_ids)) {
        need('content_release', id, 'items.review_ids', rid, ['review_record']);
      }
    }
    for (const rid of strs(data.reviewer_approvals)) {
      need('content_release', id, 'reviewer_approvals', rid, ['review_record']);
    }
    for (const supId of strs(data.superseded_record_ids)) {
      if (!hasAny(supId)) {
        problems.push({
          path: `content_release:${id}.superseded_record_ids`,
          message: `"${supId}" matches no record in the corpus`,
          source: 'cross_reference',
        });
      }
    }
  }

  return { edges, problems };
}
