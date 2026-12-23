import React, { useState } from 'react';
import {
  AlertTriangle,
  ChevronDown,
  ChevronUp,
  LogOut,
  ShieldAlert,
  Volume2,
  VolumeX,
} from 'lucide-react';
import { EMERGENCY_TEMPLATES } from '../data/handbookSeed';

interface EmergencyModeViewProps {
  initialTemplateId?: string;
  onExit: () => void;
  onOpenResearch: () => void;
}

/**
 * Dedicated high-contrast, large-text, silent-first Emergency Mode (project-bible.md §7).
 * Strict order: 1. Direct answer -> 2. What to do -> 3. What to say ->
 * 4. Legal authority -> 5. Exceptions & details (collapsed) -> 6. Safety.
 */
export const EmergencyModeView: React.FC<EmergencyModeViewProps> = ({
  initialTemplateId,
  onExit,
  onOpenResearch,
}) => {
  const [activeId, setActiveId] = useState<string>(
    initialTemplateId && EMERGENCY_TEMPLATES.some((t) => t.id === initialTemplateId)
      ? initialTemplateId
      : EMERGENCY_TEMPLATES[0].id
  );
  const [showExceptions, setShowExceptions] = useState(false);
  const [speaking, setSpeaking] = useState(false);

  const template =
    EMERGENCY_TEMPLATES.find((t) => t.id === activeId) ?? EMERGENCY_TEMPLATES[0];

  const handleToggleSpeech = () => {
    if (!('speechSynthesis' in window)) return;
    if (speaking) {
      window.speechSynthesis.cancel();
      setSpeaking(false);
      return;
    }
    const text = `${template.title}. ${template.directAnswer}. What to do: ${template.steps.join('. ')}. You can say: ${template.whatToSay}. Safety: ${template.safetyInstruction}`;
    const utter = new SpeechSynthesisUtterance(text);
    utter.rate = 0.95;
    utter.onend = () => setSpeaking(false);
    utter.onerror = () => setSpeaking(false);
    window.speechSynthesis.cancel();
    setSpeaking(true);
    window.speechSynthesis.speak(utter);
  };

  return (
    <div className="min-h-screen bg-[#0D1410] text-[#F7F4EE] flex flex-col">
      {/* Top emergency bar — silent-first, quick exit */}
      <header className="border-b border-[#2D3E34] bg-[#0A100C] px-4 py-3 sm:px-6 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <AlertTriangle className="w-5 h-5 text-[#FCD34D] shrink-0" />
          <span className="font-semibold tracking-tight text-base">Emergency Mode</span>
          <span className="border border-[#FCD34D]/50 bg-[#FCD34D]/10 px-2 py-0.5 font-mono text-[10px] uppercase tracking-wider text-[#FCD34D]">
            Dev / Unverified
          </span>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={handleToggleSpeech}
            className="flex items-center gap-1.5 border border-[#3B5244] hover:border-[#86EFAC] px-3 py-2 text-xs font-medium text-[#F7F4EE] transition-colors cursor-pointer"
            title="Optional audio read-aloud (silent by default)"
          >
            {speaking ? (
              <>
                <VolumeX className="w-4 h-4 text-[#FCD34D]" />
                <span>Stop audio</span>
              </>
            ) : (
              <>
                <Volume2 className="w-4 h-4 text-[#86EFAC]" />
                <span>Read aloud</span>
              </>
            )}
          </button>

          <button
            type="button"
            onClick={() => {
              if ('speechSynthesis' in window) window.speechSynthesis.cancel();
              onExit();
            }}
            className="flex items-center gap-1.5 bg-[#F7F4EE] hover:bg-white text-[#0D1410] px-3.5 py-2 text-xs font-semibold transition-colors cursor-pointer"
          >
            <LogOut className="w-4 h-4" />
            <span>Quick Exit</span>
          </button>
        </div>
      </header>

      {/* Scenario switcher */}
      <nav
        aria-label="Encounter scenarios"
        className="border-b border-[#2D3E34] bg-[#111A15] px-4 py-2.5 sm:px-6 overflow-x-auto"
      >
        <div className="flex gap-2 min-w-max max-w-4xl mx-auto">
          {EMERGENCY_TEMPLATES.map((tpl) => {
            const active = tpl.id === template.id;
            return (
              <button
                key={tpl.id}
                type="button"
                onClick={() => {
                  setActiveId(tpl.id);
                  setShowExceptions(false);
                  if ('speechSynthesis' in window) {
                    window.speechSynthesis.cancel();
                    setSpeaking(false);
                  }
                }}
                className={`px-3.5 py-2 text-sm font-medium transition-colors cursor-pointer border ${
                  active
                    ? 'bg-[#86EFAC] text-[#0D1410] border-[#86EFAC]'
                    : 'bg-transparent text-[#D1DDD5] border-[#2D3E34] hover:border-[#86EFAC]/60'
                }`}
              >
                {tpl.shortLabel}
              </button>
            );
          })}
        </div>
      </nav>

      {/* One-screen structured answer layout (§7.2) */}
      <main className="flex-1 px-4 py-6 sm:px-6 max-w-3xl w-full mx-auto space-y-6">
        {/* 1. Direct Answer */}
        <section className="space-y-2.5 border-l-4 border-[#86EFAC] pl-4 sm:pl-5">
          <div className="font-mono text-xs uppercase tracking-widest text-[#86EFAC]">
            1 · {template.directAnswerLabel}
          </div>
          <h1 className="font-display text-2xl sm:text-3xl font-semibold text-white leading-tight">
            {template.title}
          </h1>
          <p className="text-lg sm:text-xl text-[#ECF3EE] leading-snug font-medium">
            {template.directAnswer}
          </p>
        </section>

        {/* 2. What to do */}
        <section className="border border-[#2D3E34] bg-[#131D17] p-4 sm:p-5 space-y-3">
          <h2 className="font-mono text-xs uppercase tracking-widest text-[#86EFAC]">
            2 · What to do
          </h2>
          <ol className="space-y-2.5">
            {template.steps.map((step, i) => (
              <li key={i} className="flex items-start gap-3 text-base sm:text-lg text-[#F7F4EE]">
                <span className="font-mono text-sm font-semibold text-[#0D1410] bg-[#86EFAC] w-6 h-6 shrink-0 flex items-center justify-center mt-0.5">
                  {i + 1}
                </span>
                <span className="leading-snug">{step}</span>
              </li>
            ))}
          </ol>
        </section>

        {/* 3. What to say */}
        <section className="border border-[#86EFAC]/50 bg-[#17281E] p-4 sm:p-5 space-y-2">
          <h2 className="font-mono text-xs uppercase tracking-widest text-[#86EFAC]">
            3 · You can say
          </h2>
          <blockquote className="font-display text-xl sm:text-2xl text-white leading-snug italic">
            “{template.whatToSay}”
          </blockquote>
        </section>

        {/* 4. Legal authority */}
        <section className="border border-[#2D3E34] bg-[#111A15] p-4 space-y-2">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h2 className="font-mono text-xs uppercase tracking-widest text-[#D1DDD5]">
              4 · Legal authority
            </h2>
            <button
              type="button"
              onClick={onOpenResearch}
              className="font-mono text-xs text-[#86EFAC] underline cursor-pointer"
            >
              Inspect {template.researchRefs.join(', ')} →
            </button>
          </div>
          <p className="text-sm text-[#D1DDD5] leading-relaxed">{template.authorityStatus}</p>
        </section>

        {/* 5. Exceptions & details (collapsed by default) */}
        <section className="border border-[#2D3E34] bg-[#111A15]">
          <button
            type="button"
            onClick={() => setShowExceptions((v) => !v)}
            className="w-full px-4 py-3.5 flex items-center justify-between text-left text-sm font-medium text-[#F7F4EE] hover:bg-[#19261E] transition-colors cursor-pointer"
            aria-expanded={showExceptions}
          >
            <span className="font-mono text-xs uppercase tracking-widest">
              5 · Exceptions and further detail ({template.exceptions.length})
            </span>
            {showExceptions ? (
              <ChevronUp className="w-4 h-4 text-[#86EFAC]" />
            ) : (
              <ChevronDown className="w-4 h-4 text-[#86EFAC]" />
            )}
          </button>
          {showExceptions && (
            <ul className="px-4 pb-4 space-y-2 text-sm text-[#D1DDD5] border-t border-[#2D3E34] pt-3 list-disc list-inside">
              {template.exceptions.map((item, idx) => (
                <li key={idx} className="leading-relaxed">
                  {item}
                </li>
              ))}
            </ul>
          )}
        </section>

        {/* 6. Safety */}
        <section className="border border-[#FCD34D]/45 bg-[#2A220F]/60 p-4 flex items-start gap-3">
          <ShieldAlert className="w-5 h-5 text-[#FCD34D] shrink-0 mt-0.5" />
          <div className="space-y-1">
            <div className="font-mono text-xs uppercase tracking-widest text-[#FCD34D]">
              6 · Safety first
            </div>
            <p className="text-sm sm:text-base text-[#FEF3C7] leading-snug">
              {template.safetyInstruction}
            </p>
          </div>
        </section>
      </main>
    </div>
  );
};
