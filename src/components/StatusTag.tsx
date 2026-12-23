import React from 'react';

interface StatusTagProps {
  label: string;
  tone?: 'neutral' | 'forest' | 'terracotta' | 'ink';
}

export const StatusTag: React.FC<StatusTagProps> = ({ label, tone = 'neutral' }) => {
  const styles: Record<NonNullable<StatusTagProps['tone']>, string> = {
    neutral: 'border-[#D6CEBE] bg-[#EBE6DF]/70 text-[#57534E]',
    forest: 'border-[#14532D]/30 bg-[#14532D]/10 text-[#14532D]',
    terracotta: 'border-[#9A3412]/35 bg-[#9A3412]/10 text-[#9A3412]',
    ink: 'border-[#1C1917]/25 bg-[#1C1917]/8 text-[#1C1917]',
  };

  return (
    <span
      className={`inline-flex items-center border px-2 py-0.5 font-mono text-[11px] font-medium uppercase tracking-wide ${styles[tone]}`}
    >
      {label}
    </span>
  );
};

export function reviewStatusTone(status: string): StatusTagProps['tone'] {
  if (status === 'approved_for_release' || status === 'reviewed' || status === 'verified' || status === 'official') {
    return 'forest';
  }
  if (status === 'disputed' || status === 'rejected' || status === 'needs_legal_review' || status === 'not_permitted') {
    return 'terracotta';
  }
  return 'neutral';
}
