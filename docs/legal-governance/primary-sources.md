# Primary sources for Nigerian legislation and judgments

> **Task:** T-004. **Status:** first survey, not exhaustive.
> **Nothing here is legal advice, and nothing here is legal content.** This is a map of where Nigerian legal texts might be obtained, and on what terms. It is the input to the licensing review (T-012) and to the `SourceRecord` entries that T-006 will create.

## How to read this document

- **Verified** means a project contributor opened the page on the retrieval date shown and the statement below is taken from it. The retrieval tool sometimes returns a stored copy of a page, and where it said so, the entry says so. A stored copy may be older than its retrieval date.
- **Unknown** means not verified. Do not treat `unknown` as permission. Under [`LICENSING.md`](../../LICENSING.md), an unknown reuse status means link only; do not copy or redistribute.
- No bulk downloading or scraping was done for this survey. Pages were read one at a time.
- A source being free to read is not a licence to copy it (`project-bible.md` §13.6 and §20.1).
- Entries use the vocabulary of the [`SourceRecord`](../../legal-data/README.md) schema: reuse status is one of `public_domain`, `open_licence`, `permission_granted`, `link_only`, `not_permitted`, `unknown`.

Retrieval date for every entry: **2026-12-20**, unless stated.

## Summary

| # | Source | Covers | Reuse status (proposed) | Biggest caveat |
| --- | --- | --- | --- | --- |
| 1 | [NigeriaLII](#1-nigerialii) | Judgments, legislation, gazettes | `link_only` until T-012 (terms say CC BY-NC 4.0) | NonCommercial term; scraping and bulk download prohibited |
| 2 | [PLAC, Laws of Nigeria](#2-plac-laws-of-nigeria-lfn-2004) | Federal laws as at 31 Dec 2002 | `unknown` | Out of date by its own description; no licence seen |
| 3 | [Federal Ministry of Justice](#3-federal-ministry-of-justice) | Constitution, ACJA 2015, law reports (published by the ministry) | `unknown` | "All Rights Reserved" footer; the texts themselves were not opened |
| 4 | [Supreme Court of Nigeria](#4-supreme-court-of-nigeria) | Judgments, cause lists, court rules | `unknown` | Page content could not be read; terms not seen |

## 1. NigeriaLII

- **Publisher:** Nigeria Legal Information Institute, part of the AfricanLII network, with Laws.Africa listed as a partner.
- **URLs:** <https://nigerialii.org/> (home), <https://nigerialii.org/terms-of-use/> (terms), <https://nigerialii.org/judgments/NGSC/> (Supreme Court judgments).
- **Coverage (verified, stored copy of unknown date):** the home page says it publishes the law of Nigeria for free access. The menu has Judgments, Legislation, Documents and Guidelines, Speeches and Gazettes. The Supreme Court of Nigeria listing showed 1,432 judgments, with year filters from 1909 to 2017, and subject labels on some judgments. The copy I saw showed no recent legislation. **Coverage after 2017 and the amount of legislation are unknown**; the copy may be old, and the live site may hold more.
- **Format and access:** web pages. The terms say you may access the service through the website or through its APIs. No API documentation was visited.
- **Reuse terms (verified, terms page with notice dated 8 October 2025):**
  - Primary and secondary law content may be used and reused under Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0), with credit to NigeriaLII and no commercial gain. Specific collections may carry more permissive licences, shown on each collection's landing page. Courts, government bodies and publishers may set extra conditions, and users must check.
  - "Scraping and bulk downloading from this website is strictly prohibited." For bulk access, the terms say to email them (`info@africanlii.org`).
  - The terms restrict search-engine-style indexing and require obeying `/robots.txt`.
  - Content is "not necessarily comprehensive, complete, accurate or up-to-date". Text is OCR-converted from scans and may contain errors. Judgments are de-identified automatically, with no guarantee that all sensitive material is removed.
  - It is not professional or legal advice.
- **Reuse status (proposed):** `link_only` for now. Not `open_licence` for our purposes, because of the NonCommercial term.
- **Why it matters:**
  - CC BY-NC is not compatible with redistributing the text inside this project's CC BY content, and it would block commercial reuse by others. Whether an app that is free of charge counts as non-commercial, and whether an NGO or grant-funded project qualifies, are legal questions for T-012.
  - The ban on scraping means the corpus cannot be built by crawling this site. Options are the bulk-access route in the terms (ask), or per-document links.
  - OCR errors mean any text taken from here must be checked against the court's or publisher's original before it is relied on.
- **Questions to settle:** Will NigeriaLII grant bulk access, and on what licence? Which collections are more permissive? What is the real coverage after 2017?

## 2. PLAC, Laws of Nigeria (LFN 2004)

- **Publisher:** Policy and Legal Advocacy Centre (PLAC), a non-profit based in Abuja.
- **URLs:** <https://lawsofnigeria.placng.org/> (searchable compendium), <https://lawsofnigeria.placng.org/faq.php>.
- **Coverage (verified, live page):** the FAQ says the Laws of the Federation of Nigeria (LFN) 2004 has 16 volumes, was prepared under the Revised Edition (Laws of the Federation of Nigeria) Act 2004, and holds statutes "as at 31 December 2002". The FAQ itself says the LFN 2004 "has not been revised or updated", so many federal laws enacted after that date are missing. It points to <https://placng.org/i/acts/> and a bills-tracking site for later laws. **Those two pages were not visited.**
- **Format and access:** a searchable list of Acts on the web, and PDF files per Act (a PDF file on `placng.org` appeared in search results, but only a snippet was read).
- **Reuse terms:** the footer reads "© Copyright Policy and Legal Advocacy Centre 2026". **No licence or terms-of-use page was found.** Reuse status: `unknown`.
- **Why it matters:** this is a **compilation**, and it is old. The text of a statute may be public law, but PLAC's compilation, formatting and any added material may carry rights. Many relevant statutes are later enactments or amendments that are not in the 2004 edition. A current-law check against another source is always needed.
- **Questions to settle:** Does PLAC publish terms? Is the text a faithful copy of the official LFN? What is the status of the post-2002 pages?

## 3. Federal Ministry of Justice

- **Publisher:** Federal Ministry of Justice (government).
- **URLs:** <https://www.justice.gov.ng/law-reporting/> (Law Reporting department), <https://justice.gov.ng/category/administration-of-criminal-justice-act/> (Administration of Criminal Justice Act 2015 category).
- **Coverage (verified, live page for the first; the second was a stored copy dated 2026-12-01):**
  - The Law Reporting page describes the All Nigeria Law Report as the ministry's official law report, begun in 1961, interrupted from 1990, and revived in 2005. It says volumes from 1961 to 1990 are available in CD-ROM and "on the internet for registered users". The same page says the future volumes would be quarterly and eventually weekly. Whether that happened is **unknown**.
  - The site menu links to a Nigerian Constitution page, an ACJA 2015 category with one post (dated 3 September 2020, with a "Download" link), and presidential executive orders. **None of these pages or downloads was opened**, so their format, completeness and currency are `unknown`.
- **Reuse terms:** footer reads "Copyright © 2023 - Federal Ministry of Justice. All Rights Reserved". No open licence was seen. Reuse status: `unknown`.
- **Why it matters:** it is a government publisher of the Constitution and the ACJA 2015, which are central to police-encounter rights. If the ministry's copy is the official text, it is a strong candidate for the base text, but we need written terms or permission before copying.
- **Questions to settle:** Are the Constitution and ACJA files the current, authoritative versions, and are they amended or consolidated? Will the ministry confirm permitted reuse?

## 4. Supreme Court of Nigeria

- **Publisher:** the Supreme Court of Nigeria (its official site, by its own description).
- **URL:** <https://supremecourt.gov.ng/judgment/passed>.
- **Coverage (verified in part):** the page's metadata describes it as the official website, with judgments, cause lists, court rules, news and public enquiries. Search results showed older judgments (with dates in the 2000s) and cause-list entries dated 2024. **The page needs JavaScript, and my reading tool returned only the shell** (stored copy dated 2026-12-19), so I could not confirm current coverage, formats, or any terms.
- **Reuse terms:** not seen. Reuse status: `unknown`.
- **Why it matters:** the Supreme Court is the best possible original source for its own judgments, which avoids the OCR and de-identification issues in aggregators.
- **Questions to settle:** What formats are offered (PDF, HTML)? Are there terms of use? Are the judgments complete and current? Is a person needed to browse it with a real browser to check?

## Leads not yet visited

These were named by a page I read, or are well-known candidates, but I **did not open them**. Their coverage and terms are `unknown`.

- PLAC's page for laws passed after 2002: <https://placng.org/i/acts/>.
- Court of Appeal, Federal High Court, and state High Court websites (judgments of the lower courts).
- The National Assembly, for Acts and bills.
- Official gazettes and the Federal Government Printer.
- The Police Act 2020 and agency websites for guidance and policies.
- State laws and state Ministries of Justice, for the state-by-state questions (see RQ-009 in [`RESEARCH_REGISTER.md`](../../RESEARCH_REGISTER.md)).
- The Nigerian Institute of Advanced Legal Studies and the Nigerian Law Reform Commission, both linked from the Ministry of Justice page.
- Commercial services such as vLex advertise Nigerian collections; they are paid and are unlikely to allow redistribution. Not evaluated.

## Findings that need the owner or a lawyer (feed T-012)

1. **NigeriaLII's licence is NonCommercial.** It does not fit the project's CC BY content licence (D-083) for redistribution. The project can link to it, and it can ask NigeriaLII for bulk access and a licence. Until then, do not copy its text into the repository.
2. **No source surveyed has an open licence that I could confirm.** The public repository therefore should not hold any third-party legal text yet. Statutes and judgments may be public law, but the copyright position of Nigerian official texts and of compilations has not been checked, and that is a lawyer's question.
3. **Currency is a real risk.** The PLAC compilation stops at 2002. NigeriaLII's Supreme Court listing in the copy I saw stops at 2017. Any answer built on these sources would need a check against current law and subsequent history (`project-bible.md` §10).
4. **Authenticity.** Aggregator text can differ from the official text (OCR errors, de-identification). Prefer official publishers for the base text and confirm against them.

## Suggested next steps

- Owner or a volunteer lawyer: decide the approach to reuse (link-only, ask for permission, or rely on a legal opinion about public law texts) through T-012.
- Email NigeriaLII about bulk access and licensing for the specific collections the project needs.
- Visit the leads above with a real browser, and add entries to this file only for pages actually read.
- When T-006 starts, create `SourceRecord` entries for the specific documents used, with the retrieval date and file hash. This file is a survey only; it is not a source record.
