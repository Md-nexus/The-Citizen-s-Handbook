import React, { useState } from 'react';
import {
  AlertTriangle,
  ArrowRight,
  BookOpen,
  Bookmark,
  HelpCircle,
  Mic,
  Scale,
  Search,
  Shield,
} from 'lucide-react';
import type {
  CorpusPackMeta,
  NavSection,
  QuickRightsCard,
} from '../types/handbook';
import { EMERGENCY_TEMPLATES } from '../data/handbookSeed';
import { StatusTag } from './StatusTag';

interface HomeViewProps {
  onNavigate: (section: NavSection, payload?: { query?: string; templateId?: string }) => void;
  quickCards: QuickRightsCard[];
  corpusMeta: CorpusPackMeta;
  validFixtureCount: number;
  userRecordCount: number;
  statuteCount: number;
  provisionCount: number;
  recordingCount: number;
}

export const HomeView: React.FC<HomeViewProps> = ({
  onNavigate,
  quickCards,
  corpusMeta,
  validFixtureCount,
  userRecordCount,
  statuteCount,
  provisionCount,
  recordingCount,
}) => {
  const [question, setQuestion] = useState('');
  const savedCards = quickCards.filter((c) => c.saved).slice(0, 3);

  const handleAsk = (e: React.FormEvent) => {
    e.preventDefault();
    if (!question.trim()) {
      onNavigate('ask');
      return;
    }
    onNavigate('ask', { query: question.trim() });
  };

  return (
    <div className="space-y-8">
      {/* Hero section */}
      <section className="border-b border-[#D6CEBE] pb-8">
        <div className="flex flex-wrap items-center gap-2 mb-4">
          <StatusTag label={`Corpus ${corpusMeta.version}`} tone="forest" />
          <StatusTag label={`Channel: ${corpusMeta.channel}`} tone="terracotta" />
          <StatusTag label="Offline-first · No account" tone="neutral" />
        </div>

        <div className="grid gap-8 lg:grid-cols-12 lg:items-end">
          <div className="lg:col-span-7 space-y-3">
            <h1 className="font-display text-3xl sm:text-4xl font-semibold tracking-tight text-[#1C1917] leading-[1.12]">
              Know your rights. Understand the law. Protect yourself.
            </h1>
            <p className="text-[15px] text-[#57534E] leading-relaxed max-w-2xl">
              An independent, offline-first Nigerian civic-rights handbook. Every answer in this{' '}
              <span className="font-medium text-[#9A3412]">development build</span> stays clearly
              labelled unverified until reviewed by qualified Nigerian legal practitioners.
            </p>
          </div>

          <div className="lg:col-span-5 flex flex-col sm:flex-row lg:flex-col gap-2.5">
            <button
              type="button"
              onClick={() => onNavigate('emergency')}
              className="w-full flex items-center justify-between gap-3 bg-[#9A3412] hover:bg-[#7C2D12] text-[#F7F4EE] px-5 py-4 text-left transition-colors cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <AlertTriangle className="w-5 h-5 shrink-0" />
                <div>
                  <div className="font-semibold text-[15px] leading-tight">Emergency Mode</div>
                  <div className="text-xs text-[#F7F4EE]/85 mt-0.5">
                    Large text · Calm wording · One-screen layout
                  </div>
                </div>
              </div>
              <ArrowRight className="w-4 h-4 shrink-0" />
            </button>

            <button
              type="button"
              onClick={() => onNavigate('recorder')}
              className="w-full flex items-center justify-between gap-3 border border-[#1C1917]/20 bg-[#EBE6DF]/60 hover:bg-[#EBE6DF] text-[#1C1917] px-5 py-3 text-left transition-colors cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <Mic className="w-4 h-4 text-[#14532D] shrink-0" />
                <span className="text-sm font-medium">
                  Rights Recorder ({recordingCount} local)
                </span>
              </div>
              <span className="font-mono text-[11px] text-[#57534E]">SHA-256</span>
            </button>
          </div>
        </div>

        {/* Prominent Ask the Law entry */}
        <form onSubmit={handleAsk} className="mt-6">
          <label htmlFor="home-ask" className="block text-xs font-medium uppercase tracking-wider text-[#57534E] mb-2">
            Ask a rights question (local pipeline — nothing leaves your device)
          </label>
          <div className="flex flex-col sm:flex-row border border-[#1C1917]/25 bg-white focus-within:border-[#14532D]">
            <div className="flex items-center flex-1 px-4">
              <Search className="w-4 h-4 text-[#78716C] shrink-0 mr-3" />
              <input
                id="home-ask"
                type="text"
                value={question}
                onChange={(e) => setQuestion(e.target.value)}
                placeholder="e.g., Can an officer search my phone at a police stop?"
                className="w-full py-3.5 text-[15px] bg-transparent text-[#1C1917] placeholder:text-[#78716C] focus:outline-none"
              />
            </div>
            <button
              type="submit"
              className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-6 py-3.5 text-sm font-medium flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              <span>Ask the Law</span>
              <ArrowRight className="w-4 h-4" />
            </button>
          </div>
        </form>
      </section>

      {/* Common Encounter Shortcuts */}
      <section className="space-y-3">
        <div className="flex items-baseline justify-between border-b border-[#D6CEBE] pb-2">
          <h2 className="font-display text-xl font-medium text-[#1C1917]">
            Common Encounter Shortcuts
          </h2>
          <span className="font-mono text-[11px] uppercase tracking-wider text-[#9A3412]">
            Unverified templates
          </span>
        </div>

        <div className="grid sm:grid-cols-2 lg:grid-cols-5 gap-3">
          {EMERGENCY_TEMPLATES.map((tpl) => (
            <button
              key={tpl.id}
              type="button"
              onClick={() => onNavigate('emergency', { templateId: tpl.id })}
              className="group border border-[#D6CEBE] bg-[#FBF9F5] hover:border-[#14532D] p-4 text-left transition-colors flex flex-col justify-between gap-3 cursor-pointer"
            >
              <div className="space-y-1.5">
                <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                  {tpl.jurisdiction}
                </div>
                <div className="font-medium text-[15px] text-[#1C1917] group-hover:text-[#14532D] leading-snug">
                  {tpl.shortLabel}
                </div>
              </div>
              <div className="flex items-center gap-1 text-xs font-medium text-[#14532D]">
                <span>Open view</span>
                <ArrowRight className="w-3.5 h-3.5 transition-transform group-hover:translate-x-0.5" />
              </div>
            </button>
          ))}
        </div>
      </section>

      {/* Two-column lower section: Saved Quick Rights Cards + Workspace modules */}
      <section className="grid lg:grid-cols-12 gap-8">
        <div className="lg:col-span-7 space-y-3">
          <div className="flex items-baseline justify-between border-b border-[#D6CEBE] pb-2">
            <h2 className="font-display text-xl font-medium text-[#1C1917] flex items-center gap-2">
              <Bookmark className="w-4 h-4 text-[#14532D]" />
              Saved Quick Rights Cards
            </h2>
            <button
              type="button"
              onClick={() => onNavigate('practice')}
              className="text-xs font-medium text-[#14532D] hover:underline cursor-pointer"
            >
              Manage deck →
            </button>
          </div>
          <div className="divide-y divide-[#D6CEBE] border border-[#D6CEBE] bg-[#FBF9F5]">
            {savedCards.length === 0 ? (
              <p className="p-4 text-sm text-[#57534E]">
                No cards saved yet. Bookmark cards in Rights Practice for offline recall.
              </p>
            ) : (
              savedCards.map((card) => (
                <div key={card.id} className="p-4 space-y-1.5">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <h3 className="font-medium text-[15px] text-[#1C1917]">{card.topic}</h3>
                    <span className="font-mono text-[10px] uppercase text-[#78716C]">
                      {card.jurisdiction} · {card.lastVerified}
                    </span>
                  </div>
                  <p className="text-sm text-[#57534E] leading-relaxed">{card.shortPosition}</p>
                  <div className="font-mono text-[11px] text-[#78716C]">{card.sourceLabel}</div>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="lg:col-span-5 space-y-3">
          <div className="flex items-baseline justify-between border-b border-[#D6CEBE] pb-2">
            <h2 className="font-display text-xl font-medium text-[#1C1917]">
              Handbook Modules
            </h2>
          </div>

          <div className="divide-y divide-[#D6CEBE] border border-[#D6CEBE] bg-[#FBF9F5]">
            <button
              type="button"
              onClick={() => onNavigate('rights')}
              className="w-full p-3.5 text-left hover:bg-[#EBE6DF]/50 transition-colors flex items-center justify-between gap-3 cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <Shield className="w-4 h-4 text-[#14532D] shrink-0" />
                <div>
                  <div className="text-sm font-medium text-[#1C1917]">Know Your Rights &amp; Agencies</div>
                  <div className="text-xs text-[#57534E]">7 separate Nigerian enforcement agency profiles</div>
                </div>
              </div>
              <ArrowRight className="w-4 h-4 text-[#78716C] shrink-0" />
            </button>

            <button
              type="button"
              onClick={() => onNavigate('library')}
              className="w-full p-3.5 text-left hover:bg-[#EBE6DF]/50 transition-colors flex items-center justify-between gap-3 cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <BookOpen className="w-4 h-4 text-[#14532D] shrink-0" />
                <div>
                  <div className="text-sm font-medium text-[#1C1917]">Legal Library &amp; Schema Validator</div>
                  <div className="text-xs text-[#57534E]">
                    {statuteCount} statutes · {provisionCount} provisions (unverified) · {validFixtureCount + userRecordCount} fixtures/drafts
                  </div>
                </div>
              </div>
              <ArrowRight className="w-4 h-4 text-[#78716C] shrink-0" />
            </button>

            <button
              type="button"
              onClick={() => onNavigate('practice')}
              className="w-full p-3.5 text-left hover:bg-[#EBE6DF]/50 transition-colors flex items-center justify-between gap-3 cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <Scale className="w-4 h-4 text-[#14532D] shrink-0" />
                <div>
                  <div className="text-sm font-medium text-[#1C1917]">Rights Practice Simulations</div>
                  <div className="text-xs text-[#57534E]">Prepare calmly before an encounter happens</div>
                </div>
              </div>
              <ArrowRight className="w-4 h-4 text-[#78716C] shrink-0" />
            </button>

            <button
              type="button"
              onClick={() => onNavigate('help')}
              className="w-full p-3.5 text-left hover:bg-[#EBE6DF]/50 transition-colors flex items-center justify-between gap-3 cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <HelpCircle className="w-4 h-4 text-[#9A3412] shrink-0" />
                <div>
                  <div className="text-sm font-medium text-[#1C1917]">Get Help &amp; Complaint Drafts</div>
                  <div className="text-xs text-[#57534E]">NHRC, Legal Aid Council, PSC &amp; draft builder</div>
                </div>
              </div>
              <ArrowRight className="w-4 h-4 text-[#78716C] shrink-0" />
            </button>
          </div>

          <div className="border border-[#D6CEBE] bg-[#EBE6DF]/50 p-3.5 text-xs text-[#57534E] leading-relaxed">
            <span className="font-semibold text-[#1C1917]">Verification status:</span>{' '}
            {corpusMeta.lastVerificationDate ?? 'No records approved for production yet.'} All
            legal content in this build stays <code className="font-mono">unverified</code> per
            decision D-086. Not legal advice.
          </div>
        </div>
      </section>
    </div>
  );
};
