import React, { useState } from 'react';
import { Download, Eye, ShieldCheck, Upload } from 'lucide-react';
import { KEY_DECISIONS, RESEARCH_REGISTER, TASK_REGISTRY } from '../data/handbookSeed';
import type {
  AccessibilityPrefs,
  CorpusPackMeta,
  CorpusRecordWrapper,
} from '../types/handbook';
import { sha256HexFromText } from '../lib/crypto';
import { StatusTag, reviewStatusTone } from './StatusTag';

interface SettingsGovernanceViewProps {
  prefs: AccessibilityPrefs;
  setPrefs: React.Dispatch<React.SetStateAction<AccessibilityPrefs>>;
  corpusMeta: CorpusPackMeta;
  setCorpusMeta: React.Dispatch<React.SetStateAction<CorpusPackMeta>>;
  userRecords: CorpusRecordWrapper[];
}

export const SettingsGovernanceView: React.FC<SettingsGovernanceViewProps> = ({
  prefs,
  setPrefs,
  corpusMeta,
  setCorpusMeta,
  userRecords,
}) => {
  const [tab, setTab] = useState<'research' | 'decisions' | 'tasks' | 'settings'>('research');
  const [packMessage, setPackMessage] = useState<string | null>(null);

  const exportPack = async () => {
    const body = {
      version: corpusMeta.version,
      channel: corpusMeta.channel,
      contains_unverified_content: true,
      exported_at: new Date().toISOString(),
      local_records: userRecords,
    };
    const json = JSON.stringify(body, null, 2);
    const hash = await sha256HexFromText(json);
    const blob = new Blob([JSON.stringify({ ...body, manifest_sha256: hash }, null, 2)], {
      type: 'application/json',
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `citizens-handbook-pack-${corpusMeta.version}.json`;
    a.click();
    URL.revokeObjectURL(url);
    setCorpusMeta((prev) => ({ ...prev, manifestSha256: hash }));
    setPackMessage(`Exported local pack manifest (SHA-256: ${hash.slice(0, 14)}…).`);
  };

  const handleImportVerify = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const text = await file.text();
      const parsed = JSON.parse(text) as Record<string, unknown>;
      const claimed = typeof parsed.manifest_sha256 === 'string' ? parsed.manifest_sha256 : null;
      const copy = { ...parsed };
      delete copy.manifest_sha256;
      const computed = await sha256HexFromText(JSON.stringify(copy, null, 2));
      if (claimed && claimed === computed) {
        setPackMessage(`Manifest verified cleanly (${computed.slice(0, 14)}…).`);
      } else if (claimed) {
        setPackMessage('REJECTED: manifest SHA-256 does not match payload contents.');
      } else {
        setPackMessage(`No manifest_sha256 found. Computed file content hash: ${computed.slice(0, 14)}…`);
      }
    } catch {
      setPackMessage('REJECTED: file is not valid JSON.');
    }
  };

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label={`Corpus ${corpusMeta.version}`} tone="forest" />
          <StatusTag label={`Channel: ${corpusMeta.channel}`} tone="terracotta" />
          <StatusTag label="Apache-2.0 / CC BY 4.0 (D-083)" tone="neutral" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">
          Settings, Offline Packs &amp; Governance
        </h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Inspect the live Research Register, Decisions Register, and Task Registry, verify corpus
          pack integrity hashes, and adjust accessibility settings.
        </p>
      </header>

      <div className="flex flex-wrap border-b border-[#D6CEBE]">
        {[
          { id: 'research', label: `Research Register (${RESEARCH_REGISTER.length})` },
          { id: 'decisions', label: `Decisions (${KEY_DECISIONS.length})` },
          { id: 'tasks', label: `Task Registry (${TASK_REGISTRY.length})` },
          { id: 'settings', label: 'Accessibility & Offline Packs' },
        ].map((t) => (
          <button
            key={t.id}
            type="button"
            onClick={() => setTab(t.id as typeof tab)}
            className={`px-4 py-2.5 text-sm font-medium border-b-2 cursor-pointer ${
              tab === t.id
                ? 'border-[#14532D] text-[#14532D]'
                : 'border-transparent text-[#57534E]'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'research' && (
        <div className="space-y-3">
          <div className="border border-[#9A3412]/30 bg-[#9A3412]/8 p-3.5 text-xs text-[#1C1917]">
            From <code className="font-mono">RESEARCH_REGISTER.md</code> (T-002). All ten legal
            research questions remain <code className="font-mono">unresearched</code>; this register
            is not a source of law.
          </div>
          <div className="divide-y divide-[#D6CEBE] border border-[#D6CEBE] bg-white">
            {RESEARCH_REGISTER.map((rq) => (
              <div key={rq.id} className="p-4 space-y-1.5">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="font-medium text-sm text-[#1C1917]">
                    <span className="font-mono text-[#14532D] mr-2">{rq.id}</span>
                    {rq.title}
                  </div>
                  <StatusTag label={rq.status} tone="neutral" />
                </div>
                <p className="text-xs text-[#57534E]">{rq.question}</p>
                <div className="text-[11px] text-[#78716C]">
                  <strong>Next:</strong> {rq.nextStep}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'decisions' && (
        <div className="divide-y divide-[#D6CEBE] border border-[#D6CEBE] bg-white">
          {KEY_DECISIONS.map((d) => (
            <div key={d.id} className="p-4 flex flex-col sm:flex-row sm:items-start justify-between gap-2">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <span className="font-mono text-xs font-semibold text-[#14532D]">{d.id}</span>
                  <span className="text-sm font-medium text-[#1C1917]">{d.title}</span>
                </div>
                <p className="text-xs text-[#57534E]">{d.summary}</p>
              </div>
              <StatusTag
                label={d.status}
                tone={d.status === 'DECIDED' ? 'forest' : d.status === 'PROPOSED' ? 'terracotta' : 'neutral'}
              />
            </div>
          ))}
        </div>
      )}

      {tab === 'tasks' && (
        <div className="divide-y divide-[#D6CEBE] border border-[#D6CEBE] bg-white">
          {TASK_REGISTRY.map((task) => (
            <div key={task.id} className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div className="space-y-0.5">
                <div className="flex items-center gap-2">
                  <span className="font-mono text-xs font-semibold text-[#14532D]">{task.id}</span>
                  <span className="text-sm font-medium text-[#1C1917]">{task.title}</span>
                </div>
                <div className="text-xs text-[#57534E]">
                  {task.owner} · {task.note}
                </div>
              </div>
              <StatusTag label={task.status} tone={reviewStatusTone(task.status.toLowerCase())} />
            </div>
          ))}
        </div>
      )}

      {tab === 'settings' && (
        <div className="grid md:grid-cols-2 gap-6">
          <section className="border border-[#D6CEBE] bg-white p-5 space-y-4">
            <h2 className="font-display text-xl font-medium text-[#1C1917] flex items-center gap-2">
              <Eye className="w-4 h-4 text-[#14532D]" /> Accessibility &amp; Privacy
            </h2>
            <label className="flex items-center justify-between gap-3 text-sm cursor-pointer">
              <span>Larger reading text across handbook</span>
              <input
                type="checkbox"
                checked={prefs.largeText}
                onChange={(e) => setPrefs((p) => ({ ...p, largeText: e.target.checked }))}
              />
            </label>
            <label className="flex items-center justify-between gap-3 text-sm cursor-pointer">
              <span>Higher contrast borders &amp; ink</span>
              <input
                type="checkbox"
                checked={prefs.highContrast}
                onChange={(e) => setPrefs((p) => ({ ...p, highContrast: e.target.checked }))}
              />
            </label>
            <label className="flex items-center justify-between gap-3 text-sm cursor-pointer">
              <span>Discreet browser tab title</span>
              <input
                type="checkbox"
                checked={prefs.discreetTitle}
                onChange={(e) => setPrefs((p) => ({ ...p, discreetTitle: e.target.checked }))}
              />
            </label>
            <div className="text-xs text-[#78716C] border-t border-[#D6CEBE] pt-3">
              Zero analytics, zero ads, zero default cloud uploads. All user records stay in browser
              storage on this device.
            </div>
          </section>

          <section className="border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-4">
            <h2 className="font-display text-xl font-medium text-[#1C1917] flex items-center gap-2">
              <ShieldCheck className="w-4 h-4 text-[#14532D]" /> Offline Pack Integrity
            </h2>
            <div className="text-xs text-[#57534E] space-y-1">
              <div>
                <strong>Version:</strong> <code className="font-mono">{corpusMeta.version}</code>
              </div>
              <div>
                <strong>Channel:</strong> <code className="font-mono">{corpusMeta.channel}</code>
              </div>
              <div>
                <strong>Contains unverified content:</strong>{' '}
                <code className="font-mono">{String(corpusMeta.containsUnverifiedContent)}</code>
              </div>
              <div>
                <strong>Last legal verification:</strong>{' '}
                {corpusMeta.lastVerificationDate ?? 'None yet (Phase 0 development build)'}
              </div>
            </div>
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={exportPack}
                className="bg-[#14532D] text-[#F7F4EE] px-3.5 py-2 text-xs font-medium flex items-center gap-1.5 cursor-pointer"
              >
                <Download className="w-3.5 h-3.5" /> Export pack manifest
              </button>
              <label className="border border-[#14532D]/40 text-[#14532D] px-3.5 py-2 text-xs font-medium flex items-center gap-1.5 cursor-pointer">
                <Upload className="w-3.5 h-3.5" /> Verify imported JSON
                <input type="file" accept=".json" onChange={handleImportVerify} className="hidden" />
              </label>
            </div>
            {packMessage && (
              <div className="font-mono text-[11px] bg-white border border-[#D6CEBE] p-2.5 text-[#1C1917]">
                {packMessage}
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
};
