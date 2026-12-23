import React, { useState } from 'react';
import { Download, FileText, Trash2 } from 'lucide-react';
import { HELP_ORGANISATIONS } from '../data/handbookSeed';
import type { ComplaintDraft, RecordingMetadata } from '../types/handbook';
import { StatusTag } from './StatusTag';

interface GetHelpViewProps {
  recordings: RecordingMetadata[];
  drafts: ComplaintDraft[];
  setDrafts: React.Dispatch<React.SetStateAction<ComplaintDraft[]>>;
}

export const GetHelpView: React.FC<GetHelpViewProps> = ({
  recordings,
  drafts,
  setDrafts,
}) => {
  const [orgId, setOrgId] = useState(HELP_ORGANISATIONS[0].id);
  const [subject, setSubject] = useState('');
  const [incidentDate, setIncidentDate] = useState('');
  const [location, setLocation] = useState('');
  const [summary, setSummary] = useState('');
  const [selectedHashes, setSelectedHashes] = useState<string[]>([]);

  const toggleHash = (hash: string) => {
    setSelectedHashes((prev) =>
      prev.includes(hash) ? prev.filter((h) => h !== hash) : [...prev, hash]
    );
  };

  const handleSaveDraft = (e: React.FormEvent) => {
    e.preventDefault();
    if (!subject.trim() || !summary.trim()) return;
    const draft: ComplaintDraft = {
      id: `draft-${Date.now()}`,
      organisationId: orgId,
      subject: subject.trim(),
      incidentDate,
      location: location.trim(),
      summary: summary.trim(),
      evidenceHashes: selectedHashes,
      updatedAt: new Date().toISOString(),
    };
    setDrafts((prev) => [draft, ...prev]);
    setSubject('');
    setLocation('');
    setSummary('');
    setSelectedHashes([]);
  };

  const exportDraft = (d: ComplaintDraft) => {
    const org = HELP_ORGANISATIONS.find((o) => o.id === d.organisationId);
    const content = [
      'LOCAL COMPLAINT DRAFT — NOT SUBMITTED ONLINE',
      `Target Organisation: ${org?.name ?? d.organisationId}`,
      `Subject: ${d.subject}`,
      `Incident Date: ${d.incidentDate || 'Not specified'}`,
      `Location: ${d.location || 'Not specified'}`,
      '',
      'Factual Summary:',
      d.summary,
      '',
      'Referenced Evidence SHA-256 Hashes:',
      ...(d.evidenceHashes.length > 0 ? d.evidenceHashes : ['None attached']),
      '',
      'Notice: Prepared locally using The Citizen’s Handbook (development build).',
      'This draft has NOT been transmitted to any agency or institution.',
    ].join('\n');
    const blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${d.id}-complaint-draft.txt`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="Redress directory (§15)" tone="forest" />
          <StatusTag label="No invented contact details" tone="terracotta" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">
          Get Help &amp; Complaint Drafts
        </h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Organisations named in the Project Bible for oversight, human rights, and legal-aid
          referrals. Contact numbers and addresses remain intentionally blank until verified from
          official sources.
        </p>
      </header>

      {/* Organisations Directory */}
      <div className="grid md:grid-cols-2 gap-4">
        {HELP_ORGANISATIONS.map((org) => (
          <article key={org.id} className="border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-2.5">
            <div className="flex items-start justify-between gap-2">
              <div>
                <h2 className="font-display text-xl font-medium text-[#1C1917]">{org.name}</h2>
                <div className="font-mono text-[11px] text-[#78716C]">{org.scope}</div>
              </div>
              <StatusTag label={org.lastVerified} tone="neutral" />
            </div>
            <p className="text-xs text-[#1C1917] leading-relaxed">{org.mandate}</p>
            <div className="border border-[#9A3412]/30 bg-[#9A3412]/8 p-2.5 text-xs text-[#9A3412]">
              {org.contactStatus}
            </div>
            <div className="text-[11px] text-[#57534E]">
              <strong>Typical info needed:</strong> {org.requiredInfo.join(', ')}.
            </div>
          </article>
        ))}
      </div>

      {/* Local Complaint Draft Builder */}
      <section className="grid lg:grid-cols-12 gap-5 pt-2">
        <form
          onSubmit={handleSaveDraft}
          className="lg:col-span-6 border border-[#1C1917]/20 bg-white p-5 space-y-3"
        >
          <h2 className="font-display text-xl font-medium text-[#1C1917] flex items-center gap-2">
            <FileText className="w-4 h-4 text-[#14532D]" /> Prepare Complaint Draft (Local Only)
          </h2>
          <p className="text-xs text-[#9A3412]">
            Preparation is NOT submission (§15). This tool never transmits complaints online.
          </p>
          <select
            value={orgId}
            onChange={(e) => setOrgId(e.target.value)}
            className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          >
            {HELP_ORGANISATIONS.map((o) => (
              <option key={o.id} value={o.id}>
                {o.name}
              </option>
            ))}
          </select>
          <input
            type="text"
            required
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            placeholder="Subject line"
            className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
          <div className="grid sm:grid-cols-2 gap-2">
            <input
              type="date"
              value={incidentDate}
              onChange={(e) => setIncidentDate(e.target.value)}
              className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            />
            <input
              type="text"
              value={location}
              onChange={(e) => setLocation(e.target.value)}
              placeholder="State / location"
              className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            />
          </div>
          <textarea
            required
            rows={4}
            value={summary}
            onChange={(e) => setSummary(e.target.value)}
            placeholder="Calm, factual account of what occurred…"
            className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
          {recordings.length > 0 && (
            <div className="space-y-1 text-xs">
              <div className="font-mono uppercase text-[10px] text-[#78716C]">
                Optionally reference SHA-256 hashes from Rights Recorder:
              </div>
              {recordings.map((r) => (
                <label key={r.id} className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={selectedHashes.includes(r.sha256)}
                    onChange={() => toggleHash(r.sha256)}
                  />
                  <span className="truncate font-mono text-[11px]">
                    {r.title} ({r.sha256.slice(0, 10)}…)
                  </span>
                </label>
              ))}
            </div>
          )}
          <button
            type="submit"
            className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-4 py-2 text-xs font-medium cursor-pointer"
          >
            Save draft locally
          </button>
        </form>

        <div className="lg:col-span-6 space-y-3">
          <h2 className="font-display text-lg font-medium text-[#1C1917]">
            Saved Local Drafts ({drafts.length})
          </h2>
          {drafts.length === 0 ? (
            <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-4 text-xs text-[#57534E]">
              No complaint drafts saved.
            </div>
          ) : (
            <div className="space-y-2.5">
              {drafts.map((d) => (
                <article key={d.id} className="border border-[#D6CEBE] bg-white p-4 space-y-2">
                  <div className="flex items-start justify-between gap-2">
                    <h3 className="font-medium text-sm text-[#1C1917]">{d.subject}</h3>
                    <StatusTag label="NOT SUBMITTED" tone="terracotta" />
                  </div>
                  <p className="text-xs text-[#57534E] line-clamp-3">{d.summary}</p>
                  <div className="flex gap-2 pt-1">
                    <button
                      type="button"
                      onClick={() => exportDraft(d)}
                      className="border border-[#14532D]/40 text-[#14532D] px-2.5 py-1 text-xs flex items-center gap-1 cursor-pointer"
                    >
                      <Download className="w-3 h-3" /> Export .txt
                    </button>
                    <button
                      type="button"
                      onClick={() => setDrafts((prev) => prev.filter((item) => item.id !== d.id))}
                      className="text-[#9A3412] text-xs flex items-center gap-1 ml-auto cursor-pointer"
                    >
                      <Trash2 className="w-3 h-3" /> Delete
                    </button>
                  </div>
                </article>
              ))}
            </div>
          )}
        </div>
      </section>
    </div>
  );
};
