import React, { useMemo, useState } from 'react';
import {
  CheckCircle2,
  ExternalLink,
  FileJson,
  GitBranch,
  Plus,
  Search,
  ShieldCheck,
  XCircle,
} from 'lucide-react';
import {
  ID_FIELD_MAP,
  checkCorpusCrossReferences,
  getInvalidFixtures,
  getLoadedSchemas,
  validateRecord,
} from '../data/legalDataLoader';
import { PRIMARY_SOURCES_SURVEY } from '../data/handbookSeed';
import type { CorpusRecordWrapper, RecordType, ValidationResult } from '../types/handbook';
import { StatusTag, reviewStatusTone } from './StatusTag';

interface LegalLibraryViewProps {
  fixtures: CorpusRecordWrapper[];
  userRecords: CorpusRecordWrapper[];
  onAddUserRecord: (rec: CorpusRecordWrapper) => void;
  onRemoveUserRecord: (id: string) => void;
}

const SAMPLE_DRAFT_RULE = `{
  "schema_version": "0.1.0",
  "record_type": "legal_rule",
  "rule_id": "dev-draft-rule-001",
  "rule_title": "Draft rule (unverified — local sandbox)",
  "topic": "Stop and search",
  "jurisdiction": "NG",
  "rule_statement": "Draft placeholder stored only in browser localStorage. Not Nigerian legal advice.",
  "supporting_source_ids": ["example-prov-002"],
  "origin": "human_drafted",
  "version": 1,
  "review_status": "needs_legal_review"
}`;

export const LegalLibraryView: React.FC<LegalLibraryViewProps> = ({
  fixtures,
  userRecords,
  onAddUserRecord,
  onRemoveUserRecord,
}) => {
  const [tab, setTab] = useState<'corpus' | 'validator' | 'schemas' | 'sources'>('corpus');
  const [searchTerm, setSearchTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [selectedRecordId, setSelectedRecordId] = useState<string>(fixtures[0]?.id ?? '');
  const [draftJson, setDraftJson] = useState(SAMPLE_DRAFT_RULE);
  const [draftValidation, setDraftValidation] = useState<ValidationResult | null>(null);
  const [draftError, setDraftError] = useState<string | null>(null);
  const [selectedSchemaFile, setSelectedSchemaFile] = useState<string>('legal-rule.schema.json');

  const schemas = useMemo(() => getLoadedSchemas(), []);
  const invalidFixtures = useMemo(() => getInvalidFixtures(), []);
  const allRecords = useMemo(() => [...fixtures, ...userRecords], [fixtures, userRecords]);

  const refCheck = useMemo(() => checkCorpusCrossReferences(allRecords), [allRecords]);

  const invalidSuiteResults = useMemo(
    () =>
      invalidFixtures.map((fx) => {
        const res = validateRecord(fx.record);
        return {
          ...fx,
          rejectedProperly: !res.valid,
          firstIssue: res.issues[0]?.message ?? 'Rejected',
        };
      }),
    [invalidFixtures]
  );

  const validSuiteResults = useMemo(
    () =>
      fixtures.map((fx) => ({
        ...fx,
        res: validateRecord(fx.data, { enforceExamplePolicy: true }),
      })),
    [fixtures]
  );

  const filteredRecords = useMemo(() => {
    const q = searchTerm.trim().toLowerCase();
    return allRecords.filter((rec) => {
      if (typeFilter !== 'all' && rec.recordType !== typeFilter) return false;
      if (!q) return true;
      return `${rec.id} ${rec.recordType} ${rec.fileName} ${JSON.stringify(rec.data)}`
        .toLowerCase()
        .includes(q);
    });
  }, [allRecords, searchTerm, typeFilter]);

  const activeRecord =
    allRecords.find((r) => r.id === selectedRecordId) ?? filteredRecords[0] ?? null;

  const activeEdgesOut = activeRecord
    ? refCheck.edges.filter((e) => e.fromId === activeRecord.id)
    : [];
  const activeEdgesIn = activeRecord
    ? refCheck.edges.filter((e) => e.toId === activeRecord.id)
    : [];

  const handleValidateDraft = () => {
    setDraftError(null);
    try {
      const parsed = JSON.parse(draftJson) as Record<string, unknown>;
      const result = validateRecord(parsed, { enforceExamplePolicy: true });
      setDraftValidation(result);
    } catch (err) {
      setDraftValidation(null);
      setDraftError(`Invalid JSON syntax: ${err instanceof Error ? err.message : String(err)}`);
    }
  };

  const handleSaveDraftToLocal = () => {
    setDraftError(null);
    try {
      const parsed = JSON.parse(draftJson) as Record<string, unknown>;
      const result = validateRecord(parsed, { enforceExamplePolicy: true });
      setDraftValidation(result);
      if (!result.valid) return;
      const rType = String(parsed.record_type) as RecordType;
      const pk = ID_FIELD_MAP[rType];
      const id = String(parsed[pk] ?? `local-${Date.now()}`);
      onAddUserRecord({
        id,
        fileName: `${id}.json`,
        recordType: rType,
        data: parsed,
        isFixture: false,
        isUserAdded: true,
      });
      setSelectedRecordId(id);
      setTab('corpus');
    } catch (err) {
      setDraftError(`Invalid JSON syntax: ${err instanceof Error ? err.message : String(err)}`);
    }
  };

  const activeSchema =
    schemas.find((s) => s.fileName === selectedSchemaFile) ?? schemas[0] ?? null;

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="Live Draft 2020-12 Ajv Validator" tone="forest" />
          <StatusTag label={`${schemas.length} repo schemas`} tone="ink" />
          <StatusTag
            label={
              refCheck.problems.length === 0
                ? `${refCheck.edges.length} refs resolved`
                : `${refCheck.problems.length} broken ref(s)`
            }
            tone={refCheck.problems.length === 0 ? 'forest' : 'terracotta'}
          />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">
          Legal Library &amp; Data Contract Explorer
        </h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Directly loads the repository’s real <code className="font-mono text-xs">legal-data/</code>{' '}
          JSON Schemas and fictional fixtures. No real Nigerian legal text is bundled yet until
          primary-source verification (T-004) and licensing review (T-012) are complete.
        </p>
      </header>

      {/* Tabs */}
      <div className="flex flex-wrap border-b border-[#D6CEBE]">
        {[
          { id: 'corpus', label: `Corpus & Graph (${allRecords.length})` },
          { id: 'validator', label: 'Live Schema Validator' },
          { id: 'schemas', label: `JSON Schemas (${schemas.length})` },
          { id: 'sources', label: `Primary Sources Survey (${PRIMARY_SOURCES_SURVEY.length})` },
        ].map((t) => (
          <button
            key={t.id}
            type="button"
            onClick={() => setTab(t.id as typeof tab)}
            className={`px-4 py-2.5 text-sm font-medium border-b-2 transition-colors cursor-pointer ${
              tab === t.id
                ? 'border-[#14532D] text-[#14532D]'
                : 'border-transparent text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'corpus' && (
        <div className="space-y-4">
          <div className="flex flex-col sm:flex-row gap-3">
            <div className="flex items-center flex-1 border border-[#D6CEBE] bg-white px-3">
              <Search className="w-4 h-4 text-[#78716C] mr-2 shrink-0" />
              <input
                type="text"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                placeholder="Search IDs, record types, titles, or JSON text…"
                className="w-full py-2.5 text-sm bg-transparent focus:outline-none"
              />
            </div>
            <select
              value={typeFilter}
              onChange={(e) => setTypeFilter(e.target.value)}
              className="border border-[#D6CEBE] bg-white px-3 py-2.5 text-sm text-[#1C1917]"
            >
              <option value="all">All record types</option>
              {Object.keys(ID_FIELD_MAP).map((t) => (
                <option key={t} value={t}>
                  {t}
                </option>
              ))}
            </select>
          </div>

          <div className="grid lg:grid-cols-12 gap-5 items-start">
            {/* Records list */}
            <div className="lg:col-span-5 border border-[#D6CEBE] bg-[#FBF9F5] divide-y divide-[#D6CEBE] max-h-[540px] overflow-y-auto">
              {filteredRecords.map((rec) => {
                const selected = activeRecord?.id === rec.id;
                return (
                  <button
                    key={rec.id}
                    type="button"
                    onClick={() => setSelectedRecordId(rec.id)}
                    className={`w-full p-3.5 text-left transition-colors cursor-pointer ${
                      selected ? 'bg-[#14532D] text-[#F7F4EE]' : 'hover:bg-[#EBE6DF]/60'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-mono text-xs font-medium truncate">{rec.id}</span>
                      <span
                        className={`font-mono text-[10px] uppercase ${
                          selected ? 'text-[#86EFAC]' : 'text-[#78716C]'
                        }`}
                      >
                        {rec.recordType}
                      </span>
                    </div>
                    <div
                      className={`text-xs mt-1 truncate ${
                        selected ? 'text-[#F7F4EE]/85' : 'text-[#57534E]'
                      }`}
                    >
                      {rec.isUserAdded ? 'Local dev record · ' : 'Fictional fixture · '}
                      status: {String(rec.data.review_status ?? 'none')}
                    </div>
                  </button>
                );
              })}
            </div>

            {/* Record Inspector + Cross-Reference Graph */}
            <div className="lg:col-span-7 border border-[#1C1917]/20 bg-white p-5 space-y-4">
              {activeRecord ? (
                <>
                  <div className="flex flex-wrap items-start justify-between gap-2 border-b border-[#D6CEBE] pb-3">
                    <div className="space-y-1">
                      <div className="font-mono text-[11px] uppercase text-[#78716C]">
                        {activeRecord.recordType} · {activeRecord.fileName}
                      </div>
                      <h2 className="font-mono text-base font-semibold text-[#1C1917]">
                        {activeRecord.id}
                      </h2>
                    </div>
                    <div className="flex items-center gap-2">
                      <StatusTag
                        label={
                          activeRecord.isFixture
                            ? 'example_only: true'
                            : 'local dev record'
                        }
                        tone={activeRecord.isFixture ? 'terracotta' : 'forest'}
                      />
                      {activeRecord.isUserAdded && (
                        <button
                          type="button"
                          onClick={() => onRemoveUserRecord(activeRecord.id)}
                          className="border border-[#9A3412]/35 px-2 py-0.5 text-[11px] font-mono text-[#9A3412] hover:bg-[#9A3412]/10 cursor-pointer"
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  </div>

                  {/* Cross references */}
                  <div className="grid sm:grid-cols-2 gap-3">
                    <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-3 space-y-1.5">
                      <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C] flex items-center gap-1">
                        <GitBranch className="w-3 h-3" /> Outgoing references ({activeEdgesOut.length})
                      </div>
                      {activeEdgesOut.length === 0 ? (
                        <div className="text-xs text-[#78716C]">None</div>
                      ) : (
                        <ul className="space-y-1 text-xs">
                          {activeEdgesOut.map((e, idx) => (
                            <li key={idx} className="flex items-center justify-between gap-2">
                              <button
                                type="button"
                                onClick={() => setSelectedRecordId(e.toId)}
                                className="font-mono text-[11px] text-[#14532D] hover:underline truncate cursor-pointer"
                              >
                                {e.toId}
                              </button>
                              <span className="text-[10px] text-[#78716C]">{e.resolved ? 'OK' : 'MISSING'}</span>
                            </li>
                          ))}
                        </ul>
                      )}
                    </div>

                    <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-3 space-y-1.5">
                      <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C] flex items-center gap-1">
                        <GitBranch className="w-3 h-3" /> Referenced by ({activeEdgesIn.length})
                      </div>
                      {activeEdgesIn.length === 0 ? (
                        <div className="text-xs text-[#78716C]">None</div>
                      ) : (
                        <ul className="space-y-1 text-xs">
                          {activeEdgesIn.map((e, idx) => (
                            <li key={idx} className="flex items-center justify-between gap-2">
                              <button
                                type="button"
                                onClick={() => setSelectedRecordId(e.fromId)}
                                className="font-mono text-[11px] text-[#14532D] hover:underline truncate cursor-pointer"
                              >
                                {e.fromId}
                              </button>
                              <span className="text-[10px] text-[#78716C]">{e.field}</span>
                            </li>
                          ))}
                        </ul>
                      )}
                    </div>
                  </div>

                  {/* JSON view */}
                  <pre className="bg-[#1C1917] text-[#F7F4EE] p-4 font-mono text-xs overflow-x-auto leading-relaxed max-h-[340px]">
                    {JSON.stringify(activeRecord.data, null, 2)}
                  </pre>
                </>
              ) : (
                <p className="text-sm text-[#57534E]">No records match the current filter.</p>
              )}
            </div>
          </div>
        </div>
      )}

      {tab === 'validator' && (
        <div className="space-y-6">
          {/* Interactive JSON editor */}
          <section className="border border-[#D6CEBE] bg-white p-5 space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <ShieldCheck className="w-4 h-4 text-[#14532D]" />
                <h2 className="font-display text-lg font-medium text-[#1C1917]">
                  Validate &amp; Add Local Development Record
                </h2>
              </div>
              <button
                type="button"
                onClick={() => setDraftJson(SAMPLE_DRAFT_RULE)}
                className="font-mono text-xs text-[#57534E] hover:text-[#1C1917] underline cursor-pointer"
              >
                Reset sample
              </button>
            </div>
            <textarea
              value={draftJson}
              onChange={(e) => setDraftJson(e.target.value)}
              rows={11}
              spellCheck={false}
              className="w-full font-mono text-xs bg-[#1C1917] text-[#F7F4EE] p-4 border border-[#D6CEBE] focus:outline-none focus:border-[#14532D]"
            />
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={handleValidateDraft}
                className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-4 py-2 text-xs font-medium cursor-pointer"
              >
                Validate JSON Schema
              </button>
              <button
                type="button"
                onClick={handleSaveDraftToLocal}
                className="border border-[#14532D] text-[#14532D] hover:bg-[#14532D]/10 px-4 py-2 text-xs font-medium flex items-center gap-1.5 cursor-pointer"
              >
                <Plus className="w-3.5 h-3.5" />
                <span>Validate &amp; save to local corpus</span>
              </button>
            </div>
            {draftError && (
              <div className="border border-[#9A3412]/40 bg-[#9A3412]/8 p-3 text-xs text-[#9A3412] font-mono">
                {draftError}
              </div>
            )}
            {draftValidation && (
              <div
                className={`border p-3.5 space-y-2 text-xs ${
                  draftValidation.valid
                    ? 'border-[#14532D]/40 bg-[#14532D]/8 text-[#14532D]'
                    : 'border-[#9A3412]/40 bg-[#9A3412]/8 text-[#9A3412]'
                }`}
              >
                <div className="font-semibold flex items-center gap-1.5">
                  {draftValidation.valid ? (
                    <>
                      <CheckCircle2 className="w-4 h-4" />
                      <span>PASS — valid {draftValidation.recordType} record</span>
                    </>
                  ) : (
                    <>
                      <XCircle className="w-4 h-4" />
                      <span>REJECTED — {draftValidation.issues.length} issue(s)</span>
                    </>
                  )}
                </div>
                {draftValidation.issues.map((iss, idx) => (
                  <div key={idx} className="font-mono text-[11px]">
                    [{iss.source}] {iss.path}: {iss.message}
                  </div>
                ))}
              </div>
            )}
          </section>

          {/* Automated repo fixture suite results */}
          <div className="grid md:grid-cols-2 gap-5">
            <section className="border border-[#D6CEBE] bg-[#FBF9F5] p-4 space-y-3">
              <h3 className="font-mono text-xs uppercase tracking-wider text-[#14532D]">
                Valid Fixtures Suite ({validSuiteResults.filter((r) => r.res.valid).length}/{validSuiteResults.length} passed)
              </h3>
              <ul className="divide-y divide-[#D6CEBE] text-xs">
                {validSuiteResults.map((item) => (
                  <li key={item.fileName} className="py-2 flex items-center justify-between gap-2">
                    <span className="font-mono text-[11px] truncate">{item.fileName}</span>
                    <StatusTag
                      label={item.res.valid ? 'PASS' : 'FAIL'}
                      tone={item.res.valid ? 'forest' : 'terracotta'}
                    />
                  </li>
                ))}
              </ul>
            </section>

            <section className="border border-[#D6CEBE] bg-[#FBF9F5] p-4 space-y-3">
              <h3 className="font-mono text-xs uppercase tracking-wider text-[#9A3412]">
                Invalid Fixtures Suite ({invalidSuiteResults.filter((r) => r.rejectedProperly).length}/{invalidSuiteResults.length} rejected as expected)
              </h3>
              <ul className="divide-y divide-[#D6CEBE] text-xs">
                {invalidSuiteResults.map((item) => (
                  <li key={item.fileName} className="py-2 space-y-0.5">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-mono text-[11px] truncate">{item.fileName}</span>
                      <StatusTag
                        label={item.rejectedProperly ? 'BLOCKED' : 'LEAKED'}
                        tone={item.rejectedProperly ? 'forest' : 'terracotta'}
                      />
                    </div>
                    <div className="text-[11px] text-[#57534E]">{item.expectFailureReason}</div>
                  </li>
                ))}
              </ul>
            </section>
          </div>
        </div>
      )}

      {tab === 'schemas' && (
        <div className="grid lg:grid-cols-12 gap-5 items-start">
          <div className="lg:col-span-4 border border-[#D6CEBE] bg-[#FBF9F5] divide-y divide-[#D6CEBE]">
            {schemas.map((s) => (
              <button
                key={s.fileName}
                type="button"
                onClick={() => setSelectedSchemaFile(s.fileName)}
                className={`w-full p-3 text-left transition-colors cursor-pointer ${
                  activeSchema?.fileName === s.fileName
                    ? 'bg-[#14532D] text-[#F7F4EE]'
                    : 'hover:bg-[#EBE6DF]/60'
                }`}
              >
                <div className="flex items-center gap-2 font-mono text-xs">
                  <FileJson className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">{s.fileName}</span>
                </div>
                <div
                  className={`text-[11px] mt-1 ${
                    activeSchema?.fileName === s.fileName ? 'text-[#F7F4EE]/80' : 'text-[#57534E]'
                  }`}
                >
                  {s.title}
                </div>
              </button>
            ))}
          </div>

          {activeSchema && (
            <div className="lg:col-span-8 border border-[#D6CEBE] bg-white p-5 space-y-3">
              <div className="space-y-1 border-b border-[#D6CEBE] pb-3">
                <div className="font-mono text-xs text-[#78716C]">{activeSchema.fileName}</div>
                <h2 className="font-display text-xl font-semibold text-[#1C1917]">
                  {activeSchema.title}
                </h2>
                <p className="text-xs text-[#57534E] leading-relaxed">{activeSchema.description}</p>
              </div>
              <pre className="bg-[#1C1917] text-[#F7F4EE] p-4 font-mono text-xs overflow-x-auto max-h-[480px] leading-relaxed">
                {JSON.stringify(activeSchema.schema, null, 2)}
              </pre>
            </div>
          )}
        </div>
      )}

      {tab === 'sources' && (
        <div className="space-y-4">
          <div className="border border-[#9A3412]/30 bg-[#9A3412]/8 p-3.5 text-xs text-[#1C1917] leading-relaxed">
            Surveyed from <code className="font-mono">docs/legal-governance/primary-sources.md</code>{' '}
            (T-004). <strong>No source surveyed has a confirmed open licence for redistribution.</strong>{' '}
            Public availability does not grant redistribution rights (T-012).
          </div>
          <div className="grid md:grid-cols-2 gap-4">
            {PRIMARY_SOURCES_SURVEY.map((src) => (
              <article
                key={src.id}
                className="border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-3 flex flex-col justify-between"
              >
                <div className="space-y-2.5">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                      Retrieved {src.retrievedDate}
                    </span>
                    <StatusTag
                      label={`reuse: ${src.reuseStatus}`}
                      tone={reviewStatusTone(src.reuseStatus)}
                    />
                  </div>
                  <h2 className="font-display text-xl font-medium text-[#1C1917]">{src.name}</h2>
                  <div className="text-xs font-medium text-[#57534E]">{src.publisher}</div>
                  <p className="text-xs text-[#1C1917] leading-relaxed">
                    <strong>Coverage:</strong> {src.coverage}
                  </p>
                  <p className="text-xs text-[#57534E] leading-relaxed">
                    <strong>Reuse terms:</strong> {src.reuseNotes}
                  </p>
                  <p className="text-xs text-[#9A3412] leading-relaxed">
                    <strong>Caveat:</strong> {src.biggestCaveat}
                  </p>
                </div>

                <div className="pt-3 border-t border-[#D6CEBE] flex flex-wrap gap-2">
                  {src.urls.map((url) => (
                    <a
                      key={url}
                      href={url}
                      target="_blank"
                      rel="noreferrer"
                      className="inline-flex items-center gap-1 font-mono text-[11px] text-[#14532D] hover:underline"
                    >
                      <span>{new URL(url).hostname}</span>
                      <ExternalLink className="w-3 h-3" />
                    </a>
                  ))}
                </div>
              </article>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};
