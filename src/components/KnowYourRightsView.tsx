import React, { useState } from 'react';
import { ArrowRight, Shield } from 'lucide-react';
import { AGENCY_PROFILES, RIGHTS_TOPICS } from '../data/handbookSeed';
import type { AgencyId, NavSection } from '../types/handbook';
import { StatusTag, reviewStatusTone } from './StatusTag';

interface KnowYourRightsViewProps {
  onNavigate: (section: NavSection, payload?: { query?: string }) => void;
}

export const KnowYourRightsView: React.FC<KnowYourRightsViewProps> = ({ onNavigate }) => {
  const [tab, setTab] = useState<'agencies' | 'topics'>('agencies');
  const [selectedAgencyId, setSelectedAgencyId] = useState<AgencyId>('npf');

  const selectedAgency =
    AGENCY_PROFILES.find((a) => a.id === selectedAgencyId) ?? AGENCY_PROFILES[0];

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="Agency-specific profiles (§11)" tone="forest" />
          <StatusTag label="No generic police-powers rule" tone="ink" />
          <StatusTag label="Pending legal verification" tone="terracotta" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">
          Know Your Rights &amp; Agency Guides
        </h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Organised by practical action and enforcing agency — not only constitutional chapters
          (D-024). Each agency profile tracks its separate scope, federal vs. state jurisdiction, and
          open research questions.
        </p>
      </header>

      <div className="flex border-b border-[#D6CEBE]">
        <button
          type="button"
          onClick={() => setTab('agencies')}
          className={`px-4 py-2.5 text-sm font-medium border-b-2 transition-colors cursor-pointer ${
            tab === 'agencies'
              ? 'border-[#14532D] text-[#14532D]'
              : 'border-transparent text-[#57534E] hover:text-[#1C1917]'
          }`}
        >
          Enforcement Agencies ({AGENCY_PROFILES.length})
        </button>
        <button
          type="button"
          onClick={() => setTab('topics')}
          className={`px-4 py-2.5 text-sm font-medium border-b-2 transition-colors cursor-pointer ${
            tab === 'topics'
              ? 'border-[#14532D] text-[#14532D]'
              : 'border-transparent text-[#57534E] hover:text-[#1C1917]'
          }`}
        >
          Rights Topics ({RIGHTS_TOPICS.length})
        </button>
      </div>

      {tab === 'agencies' ? (
        <div className="grid lg:grid-cols-12 gap-6 items-start">
          {/* Agency list */}
          <div className="lg:col-span-4 border border-[#D6CEBE] divide-y divide-[#D6CEBE] bg-[#FBF9F5]">
            {AGENCY_PROFILES.map((agency) => {
              const active = agency.id === selectedAgency.id;
              return (
                <button
                  key={agency.id}
                  type="button"
                  onClick={() => setSelectedAgencyId(agency.id)}
                  className={`w-full p-3.5 text-left transition-colors cursor-pointer ${
                    active ? 'bg-[#14532D] text-[#F7F4EE]' : 'hover:bg-[#EBE6DF]/60 text-[#1C1917]'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-medium text-sm">{agency.shortName}</span>
                    <span
                      className={`font-mono text-[10px] uppercase ${
                        active ? 'text-[#86EFAC]' : 'text-[#78716C]'
                      }`}
                    >
                      {agency.level}
                    </span>
                  </div>
                  <div
                    className={`text-xs mt-0.5 truncate ${
                      active ? 'text-[#F7F4EE]/80' : 'text-[#57534E]'
                    }`}
                  >
                    {agency.name}
                  </div>
                </button>
              );
            })}
          </div>

          {/* Selected Agency Profile */}
          <article className="lg:col-span-8 border border-[#1C1917]/20 bg-white p-5 sm:p-6 space-y-5">
            <div className="flex flex-wrap items-start justify-between gap-3 border-b border-[#D6CEBE] pb-4">
              <div className="space-y-1">
                <div className="flex items-center gap-2 text-[#14532D]">
                  <Shield className="w-4 h-4" />
                  <span className="font-mono text-[11px] uppercase tracking-wider">
                    {selectedAgency.jurisdictionScope}
                  </span>
                </div>
                <h2 className="font-display text-2xl font-semibold text-[#1C1917]">
                  {selectedAgency.name}
                </h2>
              </div>
              <StatusTag
                label={selectedAgency.reviewStatus}
                tone={reviewStatusTone(selectedAgency.reviewStatus)}
              />
            </div>

            <p className="text-sm text-[#1C1917] leading-relaxed">{selectedAgency.summary}</p>

            <div className="border border-[#9A3412]/30 bg-[#9A3412]/8 p-3.5 text-xs text-[#1C1917] leading-relaxed">
              <strong className="font-semibold text-[#9A3412]">Scope separation rule: </strong>
              {selectedAgency.distinctPowersNote}
            </div>

            <div className="grid sm:grid-cols-2 gap-4">
              <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-3.5 space-y-1">
                <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                  Enabling Legislation Status
                </div>
                <p className="text-xs text-[#1C1917] leading-relaxed">
                  {selectedAgency.enablingLawStatus}
                </p>
              </div>
              <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-3.5 space-y-1">
                <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                  Linked Research Questions
                </div>
                <div className="flex flex-wrap gap-1.5 pt-0.5">
                  {selectedAgency.researchQuestionIds.map((id) => (
                    <span
                      key={id}
                      className="font-mono text-[11px] border border-[#D6CEBE] bg-white px-2 py-0.5 text-[#14532D]"
                    >
                      {id}
                    </span>
                  ))}
                </div>
              </div>
            </div>

            <div className="space-y-2">
              <h3 className="font-mono text-xs uppercase tracking-wider text-[#14532D]">
                Practical things to check calmly
              </h3>
              <ul className="list-disc list-inside text-sm text-[#1C1917] space-y-1.5">
                {selectedAgency.whatYouCanCheck.map((item, idx) => (
                  <li key={idx}>{item}</li>
                ))}
              </ul>
            </div>

            <div className="border-l-2 border-[#14532D] bg-[#14532D]/5 pl-4 pr-3 py-3 space-y-1">
              <div className="font-mono text-[10px] uppercase tracking-wider text-[#14532D]">
                Suggested calm wording (unverified)
              </div>
              <p className="font-display italic text-[17px] text-[#1C1917]">
                “{selectedAgency.suggestedWording}”
              </p>
            </div>

            <div className="flex flex-wrap items-center justify-between gap-3 pt-2 border-t border-[#D6CEBE]">
              <div className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Safety:</strong> {selectedAgency.safetyNote}
              </div>
              <button
                type="button"
                onClick={() =>
                  onNavigate('ask', {
                    query: `What legal standards apply to ${selectedAgency.name}?`,
                  })
                }
                className="text-xs font-medium text-[#14532D] hover:underline flex items-center gap-1 cursor-pointer"
              >
                <span>Ask about {selectedAgency.shortName}</span>
                <ArrowRight className="w-3.5 h-3.5" />
              </button>
            </div>
          </article>
        </div>
      ) : (
        <div className="grid md:grid-cols-2 gap-4">
          {RIGHTS_TOPICS.map((topic) => (
            <article
              key={topic.id}
              className="border border-[#D6CEBE] bg-[#FBF9F5] p-5 flex flex-col justify-between gap-4"
            >
              <div className="space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                    {topic.category}
                  </span>
                  <StatusTag
                    label={topic.reviewStatus}
                    tone={reviewStatusTone(topic.reviewStatus)}
                  />
                </div>
                <h2 className="font-display text-xl font-medium text-[#1C1917]">{topic.title}</h2>
                <p className="text-sm text-[#57534E] leading-relaxed">{topic.shortSummary}</p>
                <div className="space-y-1">
                  <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                    Key legal distinctions (§0.1 rule 8)
                  </div>
                  <ul className="list-disc list-inside text-xs text-[#1C1917] space-y-1">
                    {topic.keyDistinctions.map((d, i) => (
                      <li key={i}>{d}</li>
                    ))}
                  </ul>
                </div>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-2 pt-3 border-t border-[#D6CEBE]">
                <div className="font-mono text-[11px] text-[#78716C]">
                  {topic.researchQuestionIds.join(' · ')}
                </div>
                <button
                  type="button"
                  onClick={() => onNavigate('ask', { query: topic.commonQuestions[0] })}
                  className="text-xs font-medium text-[#14532D] hover:underline flex items-center gap-1 cursor-pointer"
                >
                  <span>Test in Ask the Law</span>
                  <ArrowRight className="w-3.5 h-3.5" />
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
};
