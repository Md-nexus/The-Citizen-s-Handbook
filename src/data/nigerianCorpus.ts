import type { CorpusRecordWrapper } from '../types/handbook';

/**
 * Unverified Nigerian statutory metadata corpus (D-086 development channel).
 *
 * Governance rules applied:
 * - Zero verbatim copyrighted compilations copied; summaries are concise paraphrases
 *   grounded in web search references retrieved 2026-12-22.
 * - All SourceRecords keep review_status: "unprocessed" and redistribution_allowed: false
 *   because official gazetted PDFs have not been downloaded or hashed yet (T-004, T-012).
 * - All LegalDocuments and LegalProvisions keep review_status: "needs_source_verification"
 *   or "needs_legal_review" — never "reviewed" or "approved_for_release".
 * - Schema-compliant with legal-data/schema/*.schema.json (Draft 2020-12, v0.1.0).
 */

const RETRIEVED_AT = '2026-12-22T00:00:00Z';

function makeSource(
  id: string,
  category: 'constitution' | 'act' | 'official_guidance',
  title: string,
  issuingAuthority: string,
  sourceUrl: string | undefined,
  notes: string
): CorpusRecordWrapper {
  const data: Record<string, unknown> = {
    schema_version: '0.1.0',
    record_type: 'source_record',
    source_id: id,
    source_category: category,
    title,
    issuing_authority: issuingAuthority,
    ...(sourceUrl ? { source_url: sourceUrl } : {}),
    retrieved_at: RETRIEVED_AT,
    licence_or_reuse_status: sourceUrl ? 'link_only' : 'unknown',
    licence_notes:
      'Reference metadata only — official text NOT bundled pending T-012 redistribution review.',
    redistribution_allowed: false,
    review_status: 'unprocessed',
    notes,
  };
  return {
    id,
    fileName: `${id}.json`,
    recordType: 'source_record',
    data,
    isFixture: false,
  };
}

function makeDoc(
  id: string,
  title: string,
  shortTitle: string,
  docType: 'constitution' | 'act',
  sourceId: string,
  opts?: {
    assentDate?: string;
    commencementDate?: string;
    actNumber?: string;
    notes?: string;
  }
): CorpusRecordWrapper {
  const data: Record<string, unknown> = {
    schema_version: '0.1.0',
    record_type: 'legal_document',
    document_id: id,
    title,
    short_title: shortTitle,
    document_type: docType,
    jurisdiction: 'NG',
    issuing_authority: 'Federal Republic of Nigeria / National Assembly',
    ...(opts?.actNumber ? { act_number_or_identifier: opts.actNumber } : {}),
    ...(opts?.assentDate ? { assent_or_publication_date: opts.assentDate } : {}),
    ...(opts?.commencementDate ? { commencement_date: opts.commencementDate } : {}),
    status: 'in_force',
    source_ids: [sourceId],
    review_status: 'needs_source_verification',
    notes:
      opts?.notes ??
      'UNVERIFIED metadata entry from secondary web references (2026-12-22). Confirm against official gazetted text before production use.',
  };
  return {
    id,
    fileName: `${id}.json`,
    recordType: 'legal_document',
    data,
    isFixture: false,
  };
}

function makeProvision(
  id: string,
  documentId: string,
  sourceId: string,
  locator: string,
  order: number,
  heading: string,
  summaryText: string,
  parentProvisionId?: string
): CorpusRecordWrapper {
  const data: Record<string, unknown> = {
    schema_version: '0.1.0',
    record_type: 'legal_provision',
    provision_id: id,
    document_id: documentId,
    ...(parentProvisionId ? { parent_provision_id: parentProvisionId } : {}),
    provision_type: parentProvisionId ? 'subsection' : 'section',
    number: locator,
    heading,
    order: Math.round(order),
    text: `[UNVERIFIED SUMMARY — NOT VERBATIM STATUTE] ${summaryText}`,
    source_ids: [sourceId],
    source_locator: locator,
    review_status: 'needs_legal_review',
  };
  return {
    id,
    fileName: `${id}.json`,
    recordType: 'legal_provision',
    data,
    isFixture: false,
  };
}

export const NIGERIAN_CORPUS_RECORDS: CorpusRecordWrapper[] = [
  // =========================================================================
  // SOURCE RECORDS (12 foundational statutes — link_only / unknown, uncopied)
  // =========================================================================
  makeSource(
    'src-cfrn-1999',
    'constitution',
    'Constitution of the Federal Republic of Nigeria 1999 (as amended) — Reference',
    'Federal Republic of Nigeria',
    'https://www.justice.gov.ng/',
    'Reference metadata for Chapter IV Fundamental Rights. Full official text not bundled pending T-004/T-012.'
  ),
  makeSource(
    'src-police-act-2020',
    'act',
    'Nigeria Police Act, 2020 — Reference',
    'National Assembly / President of the Federal Republic of Nigeria',
    'https://placng.org/',
    'Assented 16 September 2020; repealed Police Act 1943 (Cap. P19 LFN 2004). Official gazette check pending.'
  ),
  makeSource(
    'src-acja-2015',
    'act',
    'Administration of Criminal Justice Act (ACJA), 2015 — Reference',
    'National Assembly of Nigeria',
    'https://justice.gov.ng/category/administration-of-criminal-justice-act/',
    'Federal criminal procedure framework. Note: states adopt separate ACJLs with local variations.'
  ),
  makeSource(
    'src-evidence-act-2011',
    'act',
    'Evidence Act, 2011 (as amended 2023) — Reference',
    'National Assembly of Nigeria',
    undefined,
    'Electronic records and certificate requirements (s. 84 and 2023 Amendment ss. 84A–84D). Official PDF hash pending.'
  ),
  makeSource(
    'src-anti-torture-2017',
    'act',
    'Anti-Torture Act, 2017 — Reference',
    'National Assembly / President of the Federal Republic of Nigeria',
    undefined,
    'Assented 29 December 2017. Official PDF retrieval pending.'
  ),
  makeSource(
    'src-frsc-act-2007',
    'act',
    'Federal Road Safety Commission (Establishment) Act, 2007 — Reference',
    'National Assembly of Nigeria',
    undefined,
    'Repealed FRSC Act Cap. 141 LFN 1990. Enabling statute for FRSC.'
  ),
  makeSource(
    'src-customs-act-2023',
    'act',
    'Nigeria Customs Service Act, 2023 (Act No. 35 of 2023) — Reference',
    'National Assembly of Nigeria',
    undefined,
    'Repealed Customs and Excise Management Act Cap. C45 LFN 2004.'
  ),
  makeSource(
    'src-immigration-act-2015',
    'act',
    'Immigration Act, 2015 (Act No. 8 of 2015) — Reference',
    'National Assembly of Nigeria',
    undefined,
    'Repealed Immigration Act Cap. I1 LFN 2004 and Passport (Miscellaneous Provisions) Act Cap. P1 LFN 2004.'
  ),
  makeSource(
    'src-correctional-act-2019',
    'act',
    'Nigerian Correctional Service Act, 2019 — Reference',
    'National Assembly of Nigeria',
    undefined,
    'Repealed Prisons Act Cap. P29 LFN 2004.'
  ),
  makeSource(
    'src-nsa-act-1986',
    'act',
    'National Security Agencies Act (Cap. N74, LFN) — Reference',
    'Federal Republic of Nigeria',
    'https://lawsofnigeria.placng.org/',
    'Originally Decree No. 19 of 1986, commenced 5 June 1986; codified as Cap. N74 LFN.'
  ),
  makeSource(
    'src-cybercrimes-2015',
    'act',
    'Cybercrimes (Prohibition, Prevention, Etc.) Act, 2015 (as amended 2024) — Reference',
    'National Assembly of Nigeria',
    undefined,
    'Substantive cybercrime framework updated by the 2024 Amendment Act. Official consolidated text pending.'
  ),
  makeSource(
    'src-ndpa-2023',
    'act',
    'Nigeria Data Protection Act, 2023 — Reference',
    'National Assembly / President of the Federal Republic of Nigeria',
    undefined,
    'Assented 12 June 2023. Official PDF retrieval pending.'
  ),

  // =========================================================================
  // LEGAL DOCUMENTS (12 core statutes)
  // =========================================================================
  makeDoc(
    'doc-cfrn-1999',
    'Constitution of the Federal Republic of Nigeria 1999 (as amended)',
    '1999 Constitution',
    'constitution',
    'src-cfrn-1999',
    {
      notes:
        'Supreme law of Nigeria. Summaries below cover core Chapter IV Fundamental Rights (ss. 34–46). Full consolidated official text pending T-004/T-012.',
    }
  ),
  makeDoc(
    'doc-police-act-2020',
    'Nigeria Police Force (Establishment) Act, 2020',
    'Nigeria Police Act 2020',
    'act',
    'src-police-act-2020',
    {
      assentDate: '2020-09-16',
      notes:
        'Repealed the Police Act 1943 (Cap. P19 LFN 2004). Covers policing duties, stop and search, arrest safeguards, bail, and magistrate reporting.',
    }
  ),
  makeDoc(
    'doc-acja-2015',
    'Administration of Criminal Justice Act, 2015',
    'ACJA 2015',
    'act',
    'src-acja-2015',
    {
      notes:
        'Federal criminal procedure Act governing arrest, search of suspects, property inventory, recording of arrests and statements, bail, and AG reporting. Check state ACJLs for state-offence differences.',
    }
  ),
  makeDoc(
    'doc-evidence-act-2011',
    'Evidence Act, 2011 (as amended by Evidence (Amendment) Act, 2023)',
    'Evidence Act 2011 / 2023',
    'act',
    'src-evidence-act-2011',
    {
      assentDate: '2023-06-12',
      notes:
        'Date reflects the Evidence (Amendment) Act, 2023 assent. Governs admissibility of computer-generated and electronic records (s. 84, ss. 84A–84D).',
    }
  ),
  makeDoc(
    'doc-anti-torture-2017',
    'Anti-Torture Act, 2017',
    'Anti-Torture Act 2017',
    'act',
    'src-anti-torture-2017',
    {
      assentDate: '2017-12-29',
      notes: 'Penalises torture and reinforces constitutional dignity protections under s. 34. Specific sections pending official-text verification.',
    }
  ),
  makeDoc(
    'doc-frsc-act-2007',
    'Federal Road Safety Commission (Establishment) Act, 2007',
    'FRSC Act 2007',
    'act',
    'src-frsc-act-2007',
    {
      notes: 'Repealed FRSC Act Cap. 141 LFN 1990. Establishes FRSC mandate for highway traffic management, accident prevention, and driver education.',
    }
  ),
  makeDoc(
    'doc-customs-act-2023',
    'Nigeria Customs Service Act, 2023',
    'Customs Service Act 2023',
    'act',
    'src-customs-act-2023',
    {
      actNumber: 'Act No. 35 of 2023',
      notes: 'Repealed Customs and Excise Management Act Cap. C45 LFN 2004. Specific enforcement sections pending ingestion.',
    }
  ),
  makeDoc(
    'doc-immigration-act-2015',
    'Immigration Act, 2015',
    'Immigration Act 2015',
    'act',
    'src-immigration-act-2015',
    {
      actNumber: 'Act No. 8 of 2015',
      notes: 'Repealed Immigration Act Cap. I1 LFN 2004 and Passport (Miscellaneous Provisions) Act Cap. P1 LFN 2004.',
    }
  ),
  makeDoc(
    'doc-correctional-act-2019',
    'Nigerian Correctional Service Act, 2019',
    'Correctional Service Act 2019',
    'act',
    'src-correctional-act-2019',
    {
      notes: 'Repealed Prisons Act Cap. P29 LFN 2004. Provides for custodial and non-custodial correctional administration.',
    }
  ),
  makeDoc(
    'doc-nsa-act-1986',
    'National Security Agencies Act',
    'NSA Act (Cap. N74 LFN)',
    'act',
    'src-nsa-act-1986',
    {
      actNumber: 'Cap. N74 LFN (Decree No. 19 of 1986)',
      commencementDate: '1986-06-05',
      notes: 'Foundational framework governing Nigeria’s security agencies including the State Security Service (commonly called DSS).',
    }
  ),
  makeDoc(
    'doc-cybercrimes-2015',
    'Cybercrimes (Prohibition, Prevention, Etc.) Act, 2015 (as amended 2024)',
    'Cybercrimes Act 2015 / 2024',
    'act',
    'src-cybercrimes-2015',
    {
      notes: 'Covers computer-related offences, data preservation, and digital-evidence enforcement intersections. Consolidated 2024 text pending.',
    }
  ),
  makeDoc(
    'doc-ndpa-2023',
    'Nigeria Data Protection Act, 2023',
    'NDPA 2023',
    'act',
    'src-ndpa-2023',
    {
      assentDate: '2023-06-12',
      notes: 'Governs personal data processing and privacy obligations in Nigeria. Section mapping for law-enforcement exemptions pending review.',
    }
  ),

  // =========================================================================
  // CONSTITUTION — Chapter IV Fundamental Rights (ss. 34, 35, 36, 37, 39, 41, 43, 44, 46)
  // =========================================================================
  makeProvision(
    'prov-cfrn-s34',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 34',
    34,
    'Right to Dignity of Human Persons',
    'Every individual is entitled to respect for the dignity of their person. Prohibits torture, inhuman or degrading treatment, slavery, servitude, and forced or compulsory labour (subject to stated constitutional exceptions).'
  ),
  makeProvision(
    'prov-cfrn-s35',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 35',
    35,
    'Right to Personal Liberty',
    'Protects personal liberty except in accordance with a procedure permitted by law. Includes the right to remain silent until consulting a lawyer, to be brought before a court within a reasonable time, and to compensation and public apology for unlawful arrest or detention.'
  ),
  makeProvision(
    'prov-cfrn-s35-4-5',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 35(4)-(5)',
    1,
    'Reasonable Time for Court Appearance (24 / 48 hours)',
    'Defines "a reasonable time" for non-capital arrests: 1 day (24 hours) where a court of competent jurisdiction is within a 40 km radius; 2 days (48 hours) or a longer court-deemed reasonable period otherwise. Subsections also set 2-month (in custody) and 3-month (on bail) trial milestones.',
    'prov-cfrn-s35'
  ),
  makeProvision(
    'prov-cfrn-s36',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 36',
    36,
    'Right to Fair Hearing',
    'Guarantees fair hearing within a reasonable time by an independent and impartial court or tribunal, presumption of innocence, prompt notice of charges, adequate time/facilities for defence, legal representation of choice, and protection against retroactive criminal laws.'
  ),
  makeProvision(
    'prov-cfrn-s37',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 37',
    37,
    'Right to Private and Family Life',
    'Guarantees and protects the privacy of citizens, their homes, correspondence, telephone conversations, and telegraphic communications. Relevant to digital-device search analysis (pending review under RQ-001, RQ-002).'
  ),
  makeProvision(
    'prov-cfrn-s39',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 39',
    39,
    'Freedom of Expression and the Press',
    'Guarantees freedom of expression, including holding opinions and receiving/imparting ideas and information without interference, subject to constitutional restrictions (s. 45).'
  ),
  makeProvision(
    'prov-cfrn-s41',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 41',
    41,
    'Freedom of Movement',
    'Entitles citizens to move freely throughout Nigeria and reside anywhere in Nigeria, subject to lawful restrictions such as extradition or emergency measures.'
  ),
  makeProvision(
    'prov-cfrn-s43',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 43',
    43,
    'Right to Acquire and Own Immovable Property',
    'Guarantees citizens the right to acquire and own immovable property anywhere in Nigeria, subject to the Constitution.'
  ),
  makeProvision(
    'prov-cfrn-s44',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 44',
    44,
    'Compulsory Acquisition of Property',
    'Protects movable and immovable property against forcible seizure or compulsory acquisition except under a law providing prompt compensation and court access to determine interest/compensation.'
  ),
  makeProvision(
    'prov-cfrn-s46',
    'doc-cfrn-1999',
    'src-cfrn-1999',
    's. 46',
    46,
    'Special Jurisdiction of High Court and Legal Aid',
    'Allows any person alleging actual or likely contravention of Chapter IV rights to apply directly to a High Court (State or Federal depending on jurisdiction) for redress, and provides for legal-aid mechanisms.'
  ),

  // =========================================================================
  // NIGERIA POLICE ACT, 2020
  // =========================================================================
  makeProvision(
    'prov-pa2020-s4',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 4',
    4,
    'Functions of the Police',
    'Outlines primary duties including preventing and detecting crime, protecting the rights and freedom of every person in Nigeria in line with the Constitution and human-rights treaties, and maintaining public safety.'
  ),
  makeProvision(
    'prov-pa2020-s31',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 31',
    31,
    'Investigation of an Allegation',
    'Requires officers investigating allegations to comply with due process and the rule of law.'
  ),
  makeProvision(
    'prov-pa2020-s32',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 32',
    32,
    'Arrest Generally — No Arrest for Civil Wrong',
    'Regulates arrests and explicitly prohibits arresting a person merely for a civil wrong or breach of contract (such as purely civil debt disputes).'
  ),
  makeProvision(
    'prov-pa2020-s35',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 35',
    35,
    'Notification of Cause of Arrest and Rights of Suspect',
    'Requires immediately informing an arrested suspect of the reason for arrest in a language they understand, alongside rights to silence and legal representation.'
  ),
  makeProvision(
    'prov-pa2020-s38',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 38',
    38,
    'Arrest Without Warrant',
    'Sets statutory conditions under which a police officer may arrest without a warrant, such as an offence committed in the officer’s presence or reasonable suspicion of a criminal offence.'
  ),
  makeProvision(
    'prov-pa2020-s49',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 49',
    49,
    'Power to Stop and Search',
    'Authorises officers to stop and search persons or vehicles in public places where there are reasonable grounds for suspicion, subject to the safeguards in the Act.'
  ),
  makeProvision(
    'prov-pa2020-s50',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 50',
    50,
    'Action Before a Search Takes Place',
    'Sets procedural steps officers must take prior to conducting a stop-and-search. Exact checklist wording pending official gazetted text verification.'
  ),
  makeProvision(
    'prov-pa2020-s51',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 51',
    51,
    'General Conduct of the Search',
    'Governs how stop-and-search operations must be carried out respectfully and within lawful bounds. Full text verification pending.'
  ),
  makeProvision(
    'prov-pa2020-s52',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 52',
    52,
    'Search of Arrested Suspect',
    'Covers searching a person following a lawful arrest.'
  ),
  makeProvision(
    'prov-pa2020-s54',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 54',
    54,
    'Restriction on Reasonable Suspicion',
    'Prohibits founding "reasonable suspicion" on arbitrary or stereotypical personal factors such as age, colour, dress, hairstyle, or previous convictions.'
  ),
  makeProvision(
    'prov-pa2020-s62',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 62',
    62,
    'Release on Bail of Suspect Arrested Without Warrant',
    'Empowers designated officers to grant administrative bail (conditionally or unconditionally) to a suspect arrested without a warrant.'
  ),
  makeProvision(
    'prov-pa2020-s63',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 63',
    63,
    'Power to Release on Bail Before Charge is Accepted',
    'Allows police to release a detained suspect on bail before a formal charge is filed in court.'
  ),
  makeProvision(
    'prov-pa2020-s64',
    'doc-police-act-2020',
    'src-police-act-2020',
    's. 64',
    64,
    'Remedy of Suspect Detained in Custody',
    'Provides legal remedies for suspects detained past statutory limits without release or court appearance.'
  ),
  makeProvision(
    'prov-pa2020-s69-70',
    'doc-police-act-2020',
    'src-police-act-2020',
    'ss. 69-70',
    69,
    'Reporting to Supervising Magistrates',
    'Requires designated police officers to report arrest and custody records regularly to supervising magistrates to deter unlawful or secret detention.'
  ),

  // =========================================================================
  // ADMINISTRATION OF CRIMINAL JUSTICE ACT (ACJA), 2015
  // =========================================================================
  makeProvision(
    'prov-acja-s3',
    'doc-acja-2015',
    'src-acja-2015',
    's. 3',
    3,
    'General Application to Federal Offences',
    'Requires that suspects/defendants alleged to have committed offences under Acts of the National Assembly be arrested, investigated, and tried strictly under the ACJA.'
  ),
  makeProvision(
    'prov-acja-s6',
    'doc-acja-2015',
    'src-acja-2015',
    's. 6',
    6,
    'Notification of Cause of Arrest and Suspect Rights',
    'Requires informing an arrested person immediately of the reason for arrest, right to remain silent until consulting a lawyer, free legal representation where applicable, and contact with counsel/family.'
  ),
  makeProvision(
    'prov-acja-s7',
    'doc-acja-2015',
    'src-acja-2015',
    's. 7',
    7,
    'Prohibition of Arrest in Lieu',
    'Explicitly forbids arresting a relative, spouse, or friend in place of a wanted suspect.'
  ),
  makeProvision(
    'prov-acja-s8',
    'doc-acja-2015',
    'src-acja-2015',
    's. 8',
    8,
    'Humane Treatment of Arrested Suspect',
    'Mandates dignity and prohibits torture, cruel, inhuman, or degrading treatment, alongside reasonable access to legal advice and bail facilities.'
  ),
  makeProvision(
    'prov-acja-s9',
    'doc-acja-2015',
    'src-acja-2015',
    's. 9',
    9,
    'Search of Arrested Suspect (Same-Sex Rule)',
    'Allows searching an arrested suspect decently by a person of the same sex (subject to strict urgency exceptions) and safekeeping personal items.'
  ),
  makeProvision(
    'prov-acja-s10',
    'doc-acja-2015',
    'src-acja-2015',
    's. 10',
    10,
    'Inventory of Property Seized',
    'Requires an inventory of all property taken from an arrested suspect, signed by both the officer and the suspect.'
  ),
  makeProvision(
    'prov-acja-s14',
    'doc-acja-2015',
    'src-acja-2015',
    's. 14',
    14,
    'Taking Suspect Immediately to Station',
    'Requires taking an arrested suspect immediately to a police station or designated reception facility.'
  ),
  makeProvision(
    'prov-acja-s15',
    'doc-acja-2015',
    'src-acja-2015',
    's. 15',
    15,
    'Record of Arrests (48 hrs) & Electronic Confessional Statements',
    'Mandates a formal Record of Arrests within a reasonable time not exceeding 48 hours, and states confessional statements must be recorded in writing and may be recorded electronically via retrievable audio-visual means.'
  ),
  makeProvision(
    'prov-acja-s17',
    'doc-acja-2015',
    'src-acja-2015',
    's. 17',
    17,
    'Recording of Suspect Statements',
    'Governs taking formal statements from suspects, including presence of legal counsel of choice or audio/video recording safeguards to support voluntariness.'
  ),
  makeProvision(
    'prov-acja-s29',
    'doc-acja-2015',
    'src-acja-2015',
    's. 29',
    29,
    'Quarterly Arrest Reports to Attorney-General',
    'Requires the Inspector-General of Police and heads of other arresting agencies to submit quarterly reports of arrests without warrant to the Attorney-General of the Federation.'
  ),
  makeProvision(
    'prov-acja-s158-162',
    'doc-acja-2015',
    'src-acja-2015',
    'ss. 158, 161-162',
    158,
    'Bail Principles and Conditions',
    'Establishes general bail powers (s. 158) and conditions under which bail is granted or refused (ss. 161–162), directing release in non-capital cases unless specified grave circumstances apply.'
  ),

  // =========================================================================
  // EVIDENCE ACT, 2011 (AS AMENDED 2023)
  // =========================================================================
  makeProvision(
    'prov-ea-s84',
    'doc-evidence-act-2011',
    'src-evidence-act-2011',
    's. 84',
    84,
    'Admissibility of Computer-Generated / Electronic Records',
    'Sets statutory conditions (e.g., proper operation of device in ordinary course) and certificate-of-compliance requirement (s. 84(4)) for admitting computer/electronic records. Note: a SHA-256 hash alone does NOT automatically satisfy s. 84 (see D-051, RQ-008).'
  ),
  makeProvision(
    'prov-ea-s84a-d',
    'doc-evidence-act-2011',
    'src-evidence-act-2011',
    'ss. 84A-84D',
    85,
    'Electronic Records & Digital Signatures (2023 Amendment)',
    'Added by the Evidence (Amendment) Act, 2023 (assented 12 June 2023) to formally recognise electronic records, digital signatures, and authentication frameworks.'
  ),
];
