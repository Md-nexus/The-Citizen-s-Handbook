import React, { useEffect, useState } from 'react';
import {
  AlertTriangle,
  ArrowRight,
  ChevronDown,
  ChevronUp,
  Cpu,
  ExternalLink,
  Search,
  ShieldAlert,
} from 'lucide-react';
import type {
  AskPipelineResult,
  CorpusRecordWrapper,
  NavSection,
  ResponseProfile,
} from '../types/handbook';
import { runRightsPipeline } from '../lib/rightsEngine';
import { StatusTag, reviewStatusTone } from './StatusTag';

interface AskTheLawViewProps {
  initialQuery?: string;
  corpusRecords: CorpusRecordWrapper[];
  corpusVersion: string;
  onNavigate: (section: NavSection, payload?: { templateId?: string }) => void;
}

const SAMPLE_QUESTIONS = [
  'Can an officer search or unlock my phone at a police stop?',
  'Can VIO impound my vehicle in my state?',
  'Do Miranda rights and probable cause apply in Nigeria?',
  'Can I record a police officer and does SHA-256 prove admissibility?',
  'What happens if I am asked for money at a checkpoint?',
  'Which primary sources hold Nigerian judgments and what are NigeriaLII terms?',
];

export const AskTheLawView: React.FC<AskTheLawViewProps> = ({
  initialQuery,
  corpusRecords,
  corpusVersion,
  onNavigate,
}) => {
  const [query, setQuery] = useState(initialQuery ?? '');
  const [profile, setProfile] = useState<ResponseProfile>('standard');
  const [result, setResult] = useState<AskPipelineResult | null>(() =>
    initialQuery?.trim() ? runRightsPipeline(initialQuery, corpusRecords, corpusVersion) : null
  );
  const [showExceptions, setShowExceptions] = useState(false);

  useEffect(() => {
    if (initialQuery && initialQuery.trim()) {
      setQuery(initialQuery);
      setResult(runRightsPipeline(initialQuery, corpusRecords, corpusVersion));
      setShowExceptions(false);
    }
  }, [initialQuery, corpusRecords, corpusVersion]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!query.trim()) return;
    setResult(runRightsPipeline(query, corpusRecords, corpusVersion));
    setShowExceptions(false);
  };

  const runSample = (sample: string) => {
    setQuery(sample);
    setResult(runRightsPipeline(sample, corpusRecords, corpusVersion));
    setShowExceptions(false);
  };

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="Local Deterministic Pipeline (§8.1)" tone="forest" />
          <StatusTag label="Zero LLM hallucination" tone="ink" />
          <StatusTag label="Unverified dev corpus" tone="terracotta" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">Ask the Law</h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Enter a plain-language question. The offline pipeline classifies agency, action, and
          jurisdiction, blocks foreign legal doctrines (D-011), retrieves only stored local records,
          and attaches zero invented citations (D-039).
        </p>
      </header>

      {/* Query input */}
      <form onSubmit={handleSubmit} className="space-y-3">
        <div className="flex flex-col sm:flex-row border border-[#1C1917]/25 bg-white focus-within:border-[#14532D]">
          <div className="flex items-center flex-1 px-4">
            <Search className="w-4 h-4 text-[#78716C] shrink-0 mr-3" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Ask about a police stop, phone search, VIO check, recording, or source licence…"
              className="w-full py-3.5 text-[15px] bg-transparent text-[#1C1917] placeholder:text-[#78716C] focus:outline-none"
            />
          </div>
          <button
            type="submit"
            className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-6 py-3.5 text-sm font-medium flex items-center justify-center gap-2 transition-colors cursor-pointer"
          >
            <span>Run pipeline</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex flex-wrap items-center gap-1.5">
            <span className="font-mono text-[11px] uppercase tracking-wider text-[#78716C] mr-1">
              Response profile:
            </span>
            {(['emergency', 'standard', 'research'] as ResponseProfile[]).map((p) => (
              <button
                key={p}
                type="button"
                onClick={() => setProfile(p)}
                className={`border px-2.5 py-1 font-mono text-xs capitalize transition-colors cursor-pointer ${
                  profile === p
                    ? 'border-[#14532D] bg-[#14532D] text-[#F7F4EE]'
                    : 'border-[#D6CEBE] bg-[#FBF9F5] text-[#57534E] hover:border-[#1C1917]/40'
                }`}
              >
                {p}
              </button>
            ))}
          </div>
        </div>
      </form>

      {/* Sample prompts */}
      <section className="space-y-2">
        <div className="font-mono text-[11px] uppercase tracking-wider text-[#78716C]">
          Test the guardrails with a sample question
        </div>
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-2">
          {SAMPLE_QUESTIONS.map((q) => (
            <button
              key={q}
              type="button"
              onClick={() => runSample(q)}
              className="border border-[#D6CEBE] bg-[#FBF9F5] hover:border-[#14532D] hover:bg-white p-3 text-left text-xs text-[#1C1917] leading-relaxed transition-colors cursor-pointer"
            >
              {q}
            </button>
          ))}
        </div>
      </section>

      {/* Result area */}
      {result && (
        <div className="grid lg:grid-cols-12 gap-6 items-start">
          {/* Answer column */}
          <div className="lg:col-span-8 space-y-4">
            {/* Foreign law warning */}
            {result.foreignTermsDetected.length > 0 && (
              <div className="border border-[#9A3412]/40 bg-[#9A3412]/8 p-4 flex items-start gap-3">
                <AlertTriangle className="w-5 h-5 text-[#9A3412] shrink-0 mt-0.5" />
                <div className="space-y-1 text-sm">
                  <div className="font-semibold text-[#9A3412]">
                    Foreign legal standard blocked (D-011)
                  </div>
                  <p className="text-[#1C1917] leading-relaxed">
                    Detected: <span className="font-mono text-xs">{result.foreignTermsDetected.join(', ')}</span>.
                    Foreign rules are never presented as Nigerian law unless independently established by a verified Nigerian authority.
                  </p>
                </div>
              </div>
            )}

            {/* Answer first card */}
            <article className="border border-[#1C1917]/20 bg-white p-5 sm:p-6 space-y-5">
              <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#D6CEBE] pb-3">
                <div className="flex flex-wrap items-center gap-2">
                  <StatusTag label={result.directAnswerLabel} tone="terracotta" />
                  <StatusTag label={`Corpus ${result.corpusVersion}`} tone="neutral" />
                </div>
                {result.matchedTemplateId && (
                  <button
                    type="button"
                    onClick={() =>
                      onNavigate('emergency', { templateId: result.matchedTemplateId })
                    }
                    className="font-mono text-xs text-[#9A3412] hover:underline flex items-center gap-1 cursor-pointer"
                  >
                    <span>Open in Emergency Mode</span>
                    <ExternalLink className="w-3 h-3" />
                  </button>
                )}
              </div>

              <p
                className={`text-[#1C1917] leading-relaxed font-medium ${
                  profile === 'emergency' ? 'text-lg sm:text-xl' : 'text-base'
                }`}
              >
                {result.directAnswer}
              </p>

              {/* Classification bar */}
              <div className="grid sm:grid-cols-3 gap-3 border-y border-[#D6CEBE] py-3 text-xs">
                <div>
                  <span className="block font-mono uppercase text-[10px] text-[#78716C]">Agency</span>
                  <span className="font-medium text-[#1C1917]">{result.detectedAgency}</span>
                </div>
                <div>
                  <span className="block font-mono uppercase text-[10px] text-[#78716C]">Action</span>
                  <span className="font-medium text-[#1C1917]">{result.detectedAction}</span>
                </div>
                <div>
                  <span className="block font-mono uppercase text-[10px] text-[#78716C]">Jurisdiction</span>
                  <span className="font-medium text-[#1C1917]">{result.detectedJurisdiction}</span>
                </div>
              </div>

              {/* Steps */}
              <div className="space-y-2">
                <h3 className="font-mono text-xs uppercase tracking-wider text-[#14532D]">
                  What to do
                </h3>
                <ol className="space-y-2">
                  {result.steps.map((s, i) => (
                    <li key={i} className="flex items-start gap-2.5 text-sm text-[#1C1917]">
                      <span className="font-mono text-xs font-semibold bg-[#14532D]/10 text-[#14532D] w-5 h-5 flex items-center justify-center shrink-0 mt-0.5">
                        {i + 1}
                      </span>
                      <span>{s}</span>
                    </li>
                  ))}
                </ol>
              </div>

              {/* Suggested wording */}
              <div className="border-l-2 border-[#14532D] bg-[#14532D]/5 pl-4 pr-3 py-3 space-y-1">
                <div className="font-mono text-[11px] uppercase tracking-wider text-[#14532D]">
                  Suggested calm wording
                </div>
                <p className="font-display italic text-[17px] text-[#1C1917] leading-snug">
                  “{result.whatToSay}”
                </p>
              </div>

              {/* Clarifying questions */}
              {result.missingFacts.length > 0 && profile !== 'emergency' && (
                <div className="border border-[#D6CEBE] bg-[#EBE6DF]/50 p-3.5 space-y-1.5">
                  <div className="font-mono text-[11px] uppercase tracking-wider text-[#57534E]">
                    Missing facts to clarify
                  </div>
                  <ul className="list-disc list-inside text-xs text-[#1C1917] space-y-1">
                    {result.missingFacts.map((m, i) => (
                      <li key={i}>{m}</li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Stored authorities */}
              <div className="space-y-2">
                <h3 className="font-mono text-xs uppercase tracking-wider text-[#57534E]">
                  Stored References Matched ({result.authorities.length})
                </h3>
                {result.authorities.length === 0 ? (
                  <p className="text-xs text-[#57534E] border border-[#D6CEBE] p-3 bg-[#FBF9F5]">
                    No matching records in local store. Per D-039, no citations are invented.
                  </p>
                ) : (
                  <div className="divide-y divide-[#D6CEBE] border border-[#D6CEBE]">
                    {result.authorities.map((auth) => (
                      <div key={auth.id} className="p-3 bg-[#FBF9F5] flex flex-col gap-1">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <span className="text-sm font-medium text-[#1C1917]">{auth.title}</span>
                          <StatusTag label={auth.reviewStatus} tone={reviewStatusTone(auth.reviewStatus)} />
                        </div>
                        <div className="font-mono text-[11px] text-[#78716C]">{auth.subtitle}</div>
                        <p className="text-xs text-[#57534E]">{auth.snippet}</p>
                        <button
                          type="button"
                          onClick={() => onNavigate(auth.targetSection)}
                          className="self-start text-xs font-medium text-[#14532D] hover:underline mt-0.5 cursor-pointer"
                        >
                          Open source view →
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Exceptions */}
              <div className="border border-[#D6CEBE]">
                <button
                  type="button"
                  onClick={() => setShowExceptions((v) => !v)}
                  className="w-full px-3.5 py-2.5 flex items-center justify-between text-xs font-mono uppercase tracking-wider text-[#57534E] hover:bg-[#EBE6DF]/50 cursor-pointer"
                >
                  <span>Exceptions &amp; Qualifications ({result.exceptions.length})</span>
                  {showExceptions ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
                </button>
                {(showExceptions || profile === 'research') && (
                  <ul className="px-4 pb-3 pt-2 border-t border-[#D6CEBE] text-xs text-[#57534E] space-y-1.5 list-disc list-inside">
                    {result.exceptions.map((ex, i) => (
                      <li key={i} className="leading-relaxed">
                        {ex}
                      </li>
                    ))}
                  </ul>
                )}
              </div>

              {/* Safety */}
              <div className="flex items-start gap-2.5 text-xs text-[#9A3412] bg-[#9A3412]/8 border border-[#9A3412]/25 p-3">
                <ShieldAlert className="w-4 h-4 shrink-0 mt-0.5" />
                <span>
                  <strong className="font-semibold">Safety:</strong> {result.safetyNote}
                </span>
              </div>
            </article>
          </div>

          {/* Pipeline trace column */}
          <aside className="lg:col-span-4 border border-[#D6CEBE] bg-[#FBF9F5] p-4 space-y-3">
            <div className="flex items-center gap-2 border-b border-[#D6CEBE] pb-2">
              <Cpu className="w-4 h-4 text-[#14532D]" />
              <h2 className="font-mono text-xs font-medium uppercase tracking-wider text-[#1C1917]">
                Pipeline Execution Trace
              </h2>
            </div>
            <ol className="space-y-3">
              {result.trace.map((step) => (
                <li key={step.step} className="flex items-start gap-2.5 text-xs">
                  <span
                    className={`font-mono text-[10px] w-5 h-5 flex items-center justify-center shrink-0 mt-0.5 border ${
                      step.status === 'ok'
                        ? 'border-[#14532D]/40 bg-[#14532D]/10 text-[#14532D]'
                        : step.status === 'warning'
                          ? 'border-[#9A3412]/40 bg-[#9A3412]/10 text-[#9A3412]'
                          : 'border-[#57534E]/40 bg-[#EBE6DF] text-[#1C1917]'
                    }`}
                  >
                    {step.step}
                  </span>
                  <div className="space-y-0.5">
                    <div className="font-medium text-[#1C1917]">{step.name}</div>
                    <p className="text-[#57534E] leading-relaxed">{step.summary}</p>
                  </div>
                </li>
              ))}
            </ol>
            <div className="pt-2 border-t border-[#D6CEBE] text-[11px] text-[#78716C] leading-relaxed">
              This prototype implements local lexical retrieval and guardrails (T-007). No remote AI
              model is called, and no question leaves your device.
            </div>
          </aside>
        </div>
      )}
    </div>
  );
};
