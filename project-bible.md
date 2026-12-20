# The Citizen's Handbook --- Project Bible

> **Document:** `project-bible.md`\
> **Project name:** The Citizen's Handbook\
> **Working tagline:** Know your rights. Understand the law. Protect
> yourself.\
> **Project type:** Open-source, offline-first Nigerian civic-rights and
> legal-literacy platform.\
> **Primary platform:** Android-first mobile application.\
> **Document role:** Canonical product, engineering, legal-data,
> AI-behaviour, governance, and delivery reference for humans and AI
> agents.

------------------------------------------------------------------------

# 0. Instructions for every contributor and AI agent

This document is the project's working source of truth. Read it before
designing, coding, researching, changing schemas, writing prompts, or
proposing architecture.

## 0.1 Mandatory operating rules

1.  **Do not invent Nigerian law.** Never fabricate a statutory section,
    court case, quotation, warrant requirement, legal test, procedural
    requirement, or government policy.
2.  **Do not import foreign legal standards as Nigerian law.** Terms
    such as US probable cause, Miranda rights, or rules from another
    jurisdiction must not be used as governing Nigerian rules unless a
    Nigerian legal authority independently establishes the relevant
    proposition.
3.  **The legal corpus is authoritative; the language model is not.**
    The model interprets retrieved material. It must not rely on its
    parametric memory as the source of a legal conclusion.
4.  **Answer first in urgent contexts.** Put the direct legal position
    and immediate safe steps before detailed explanation or general
    caveats.
5.  **Be concise under pressure.** Emergency Mode is not a legal essay
    interface.
6.  **Be firm when the law is clear.** Do not dilute an established
    legal protection with unnecessary hedging or false balance.
7.  **Be honest when the law is uncertain.** Do not turn uncertainty
    into a confident answer to satisfy the user.
8.  **Distinguish different legal actions.** A stop, request, search,
    seizure, device examination, compelled unlocking, arrest, and
    detention are not interchangeable.
9.  **Prioritise personal safety.** Never instruct users to physically
    resist, threaten, provoke, or escalate an encounter.
10. **Use exact citations.** Every legal conclusion must link to source
    records and, where possible, the original document.
11. **Respect jurisdiction and date.** Nigerian federal and state law,
    agency jurisdiction, commencement dates, amendments, and subsequent
    judgments matter.
12. **Preserve independence.** Government endorsement must not control
    legal conclusions or editorial corrections.
13. **Keep core functionality free and offline.** Do not introduce
    mandatory subscriptions, accounts, or network access for essential
    rights information.
14. **Protect sensitive data.** Do not upload questions, recordings,
    locations, or incident reports by default.
15. **Do not silently change decisions.** Consult `decisions.md`; label
    new recommendations and ask the founder when a founder-level
    decision is unresolved.

## 0.2 AI agent workflow

Before implementation:

-   Read `AGENTS.md` first and follow its change-safety and git rules
    (including owner-only commit authorship).
-   Read `idea.md`, `decisions.md`, and this document.
-   Identify the relevant requirements and decision IDs.
-   Inspect the existing repository before proposing a new structure.
-   Do not overwrite working code or user work without inspection.
-   Make changes in small, testable increments.
-   Add tests for legal retrieval, citations, response formatting,
    offline behaviour, and safety.
-   Do not use real personal incident data in test fixtures.
-   Mark legal content as unverified until reviewed by an appropriately
    qualified person.
-   Report assumptions, unresolved questions, and sources used.

When researching law:

-   Prefer primary sources: official legislation, gazettes, court
    judgments, court repositories, and official agency publications.
-   Record source URL, issuing authority, publication/judgment date,
    retrieval date, jurisdiction, document identity, and integrity hash
    where practical.
-   Distinguish the actual holding of a court from a headnote, news
    report, commentary, or advocate's interpretation.
-   Check subsequent procedural history.
-   Never label a case binding without checking court hierarchy,
    jurisdiction, and later treatment.
-   Do not make a legal rule active in production solely because an AI
    agent found a search snippet.

------------------------------------------------------------------------

# 1. Executive summary

The Citizen's Handbook is a free, independent, offline-first Nigerian
civic-rights and legal-literacy application. It helps ordinary people
understand the law governing interactions with public enforcement
agencies, access concise guidance during stressful encounters, learn
their rights before an encounter, preserve incident information, and
find routes to assistance and redress.

The application combines:

-   A searchable digital legal library.
-   A structured Nigerian legislation database.
-   A Nigerian court judgment database.
-   An on-device AI assistant grounded in verified local sources.
-   A deterministic legal rules layer for explicit legal conditions.
-   Emergency Mode for concise, urgent answers.
-   Agency-specific encounter guides.
-   Rights Recorder for evidence preservation and incident
    documentation.
-   A verified video and educational media library.
-   Rights Practice scenario simulations.
-   Quick Rights Cards.
-   Complaint preparation and referral information.
-   A transparent community contribution and legal review process.

The project is not a government application, a police command system, a
law firm, or a court. It is an independent public-interest resource. Its
long-term ambition is to earn professional and institutional trust and
pursue appropriate formal recognition and adoption.

## 1.1 Mission

Make Nigerian law and citizens' rights accessible, understandable, and
usable by everyone, including people with limited literacy, limited
connectivity, low-cost devices, or little time to act.

## 1.2 Vision

A Nigeria where citizens can quickly understand the legal limits of
public authority, know how to respond safely, and access reliable legal
information without needing a lawyer or an internet connection at the
moment they need it.

## 1.3 Product promise

**You shouldn't need to be a lawyer to understand your rights.**

## 1.4 Working identity

**The Citizen's Handbook**\
*Know your rights. Understand the law. Protect yourself.*

------------------------------------------------------------------------

# 2. Problem statement

Many Nigerians do not know the rights and legal protections that apply
to everyday interactions with enforcement agencies. Legal texts are
difficult to navigate, legal advice may be expensive or unavailable, and
reliable information can be scattered across legislation, judgments,
official publications, and professional commentary.

During a stressful encounter, a person may be pressured to comply with a
demand without understanding whether it is legally authorised. They may
not know what questions to ask, what they can lawfully decline, how to
preserve evidence, or where to report misconduct.

The problem is intensified by poor network coverage, the cost of mobile
data, low legal literacy, fear, and the time pressure of an encounter.

The product must address two distinct contexts:

1.  **Preparedness:** Help people learn, practise, and save relevant
    rights before an encounter.
2.  **Immediate assistance:** Help a person obtain a concise,
    source-backed answer under pressure, without depending on the
    internet.

A third context follows the encounter:

3.  **Documentation and redress:** Help preserve information, organise
    evidence, understand complaint routes, and find legal assistance.

------------------------------------------------------------------------

# 3. Target users

The product is for the general public, not only people who have
previously experienced a rights violation.

Initial user groups include:

-   Drivers and vehicle owners.
-   Commercial drivers and transport operators.
-   Students and young adults.
-   Traders and market participants.
-   Workers and professionals.
-   Passengers and pedestrians.
-   People who interact with public enforcement agencies as part of work
    or daily life.
-   Community educators and human-rights advocates.
-   Lawyers and legal researchers who review or contribute to the
    knowledge base.

Design for low-cost Android devices, intermittent connectivity, varying
literacy, and users who may be frightened or distracted.

------------------------------------------------------------------------

# 4. Scope

## 4.1 Initial legal focus

The initial practical focus is law-enforcement encounters, particularly:

-   Police stops.
-   Stop-and-search.
-   Vehicle searches.
-   Phone and device searches.
-   Seizure of property.
-   Arrest.
-   Detention.
-   Questioning and interrogation.
-   Bail.
-   Recording public officers.
-   Demands for money.
-   Threats, intimidation, and harassment.
-   Access to legal assistance.
-   Complaint and redress channels.

## 4.2 Agencies to cover

The architecture must support agency-specific legal profiles. The
initial and future scope includes:

-   Nigeria Police Force.
-   Federal Road Safety Corps (FRSC).
-   Vehicle Inspection Service (VIO) and relevant state-level vehicle
    inspection bodies.
-   Nigeria Customs Service.
-   Nigeria Immigration Service.
-   Department of State Services (DSS).
-   Nigerian Correctional Service.
-   Other federal, state, and local agencies with enforcement powers.

Do not assume that all agencies have identical powers. Every agency
profile must identify its enabling legislation, jurisdiction, statutory
functions, powers, limits, procedures, and relevant case law.

## 4.3 Jurisdiction

Legal records must distinguish:

-   Federal law.
-   State law.
-   Local or other subordinate instruments where legally relevant.
-   Federal agency jurisdiction.
-   State agency jurisdiction.
-   Geographic applicability.
-   Commencement and effective dates.
-   Amendments and repeal status.

If a question depends on the state and the state is unknown, the
assistant should ask one short clarifying question when necessary. It
must not silently apply a law from one state to another.

## 4.4 Out of scope for initial release

Unless separately approved, the first release is not:

-   A substitute for a lawyer.
-   A court or legal adjudication service.
-   A system that determines guilt or innocence.
-   A platform for public accusations against named officers.
-   A police dispatch or emergency-response service.
-   A guaranteed evidence-admissibility service.
-   A system that automatically files legal proceedings.
-   A government identity or verification system.
-   A political campaigning tool.

------------------------------------------------------------------------

# 5. Product principles

## 5.1 Answer first

The first visible content in an urgent answer must be the direct legal
position, where the source material supports one.

Do not start with:

-   Generic AI disclaimers.
-   Long background explanations.
-   Repeated statements that the assistant is not a lawyer.
-   Broad warnings that obscure a clear legal rule.
-   A list of every theoretical exception before the answer.

Detailed qualifications belong after the immediate answer, not before
it.

## 5.2 Concise, actionable guidance

A user under pressure should be able to identify:

1.  The direct answer.
2.  What to do next.
3.  What they can say.
4.  The legal source.

Use short sentences, clear labels, and limited steps.

## 5.3 Firmness without fabrication

When the law clearly establishes a right or limit, state it plainly. Do
not soften it to appear neutral.

When the law is genuinely conditional or unresolved, say so directly and
explain what fact or authority is missing.

Never manufacture a stronger right than Nigerian law supports.

## 5.4 Safety first

The app must not tell a user to physically resist an officer, attempt to
flee, threaten an officer, or escalate an encounter.

A suggested statement should be calm, concise, and non-threatening.
Users should not be instructed to continue recording or using a device
if doing so creates immediate danger.

## 5.5 Offline-first

Core legal search, urgent guidance, and stored legal materials must work
without network access.

## 5.6 Source transparency

Every legal proposition must be linked to the authority supporting it.
The user must be able to open the underlying law or judgment.

## 5.7 Independence

The project serves the law and the public. Institutional partners may
support distribution or adoption but must not control factual legal
conclusions or suppress documented corrections.

## 5.8 Accessibility

Use plain language, readable typography, low-bandwidth media, audio
support, and language expansion over time.

------------------------------------------------------------------------

# 6. Application information architecture

Recommended top-level navigation:

1.  **Home**
2.  **Ask the Law**
3.  **Know Your Rights**
4.  **Police & Agency Encounters**
5.  **Rights Recorder**
6.  **Video Library**
7.  **Rights Practice**
8.  **Get Help**
9.  **Legal Library**
10. **Settings and Updates**

The exact navigation may be simplified for the first release. Emergency
Mode must remain immediately accessible from the home screen.

## 6.1 Home

Purpose: Give fast access to common tasks.

Suggested elements:

-   Prominent "Ask a rights question" entry.
-   Emergency Mode shortcut.
-   Common encounter shortcuts.
-   Saved Quick Rights Cards.
-   Offline status.
-   Legal database version and last verification date.
-   Legal update availability.
-   Get Help shortcut.

Do not overcrowd the home screen.

## 6.2 Ask the Law

A natural-language question interface backed by local retrieval and
legal rules.

User input may be:

-   Typed text.
-   Voice input, where supported.
-   A selected common scenario.
-   A follow-up question.

The assistant must identify the agency, action, jurisdiction, and
relevant facts. It should ask only the minimum clarifying question
needed to avoid a materially incorrect answer.

## 6.3 Know Your Rights

A browsable plain-language rights library organised by topic, not only
by legal document.

Possible topics:

-   Privacy.
-   Personal liberty.
-   Fair hearing.
-   Freedom of expression.
-   Movement.
-   Property.
-   Arrest and detention.
-   Search and seizure.
-   Bail.
-   Legal representation.
-   Recording public officials.
-   Traffic enforcement.

Each topic links to exact provisions, legislation, judgments, and
related guides.

## 6.4 Agency encounter guides

Each guide describes:

-   What the agency is legally empowered to do.
-   What conditions must be satisfied.
-   What the agency cannot do.
-   What the citizen may ask.
-   What the citizen can say.
-   What to do if the situation escalates.
-   What evidence to preserve.
-   Relevant complaint routes.
-   Original legal sources.

The guide must be specific to the agency and applicable jurisdiction.

## 6.5 Legal library

Provide access to:

-   Constitution.
-   Federal legislation.
-   State legislation.
-   Regulations and subsidiary instruments.
-   Court judgments.
-   Official circulars and policies where relevant.
-   Legal explanations approved by reviewers.

Support full-text search, section navigation, bookmarking, and offline
access.

## 6.6 Rights Recorder

Provide recording and incident-documentation tools. See Section 12.

## 6.7 Video Library

Provide official, verified, reviewed, and community-submitted
educational material. See Section 13.

## 6.8 Rights Practice

Scenario-based learning before an encounter. See Section 14.

## 6.9 Get Help

Provide verified information about:

-   National Human Rights Commission.
-   Legal Aid Council of Nigeria.
-   Police complaint mechanisms and appropriate oversight bodies.
-   Relevant state legal aid or human-rights resources.
-   Emergency services and trusted support contacts where verified.

Do not claim that a complaint has been submitted unless a real,
authorised integration confirms submission.

------------------------------------------------------------------------

# 7. Emergency Mode

Emergency Mode is a defining feature, not a cosmetic setting.

## 7.1 Design objective

Help a user who is scared, distracted, under pressure, or short on time
understand the immediate legal position and safe next step with as
little reading and interaction as possible.

## 7.2 Response layout

Use this order:

### 1. Direct answer

A short, prominent answer. Examples of answer labels may include:

-   **Generally permitted**
-   **Not authorised on the facts described**
-   **You have a legal protection**
-   **The law requires specific conditions**
-   **More information is required to determine this**

Use only a label supported by retrieved legal authority.

### 2. What to do

Normally no more than three to five short steps. Avoid unnecessary
detail.

### 3. What to say

Provide a calm, respectful, concise suggested statement. It must not
falsely assert facts or encourage confrontation.

### 4. Legal authority

Show exact provision and case references with one-tap access.

### 5. Exceptions and details

Collapsed by default. Include material exceptions, conditions,
conflicting authorities, and unresolved questions.

### 6. Safety

A short safety instruction when relevant. Do not make safety warnings so
repetitive that users ignore them.

## 7.3 Example response shape

The following is a **format illustration only**, not a pre-approved
legal conclusion:

> **PHONE SEARCH**
>
> An ordinary stop does not automatically give an officer unrestricted
> access to your phone.
>
> **What to do** 1. Ask for the legal basis of the requested search. 2.
> Ask whether the device is being seized. 3. State clearly if you do not
> consent to a voluntary search. 4. Do not physically resist.
>
> **You can say**
>
> "I do not consent to a voluntary search of my phone. Please identify
> the legal authority for this request."
>
> **Legal authority:** \[verified sources\]
>
> **Exceptions and further detail:** \[expand\]

This example must not be shipped as a definitive rule until Nigerian
legal reviewers verify the exact propositions and their limits.

## 7.4 Interaction constraints

-   Avoid multi-screen onboarding during an encounter.
-   Do not require sign-in.
-   Do not require network access.
-   Do not autoplay audio or video.
-   Keep controls large and easy to tap.
-   Support a high-contrast display.
-   Do not expose sensitive incident details on notifications or lock
    screens.
-   Offer a quick exit.
-   Do not assume the user can safely hold or look at the phone.

## 7.5 Voice

Voice input and text-to-speech are useful but must be optional. The app
must not assume speech is safe in an encounter. Provide a silent
text-first path.

------------------------------------------------------------------------

# 8. Rights Intelligence Engine

## 8.1 Core architecture

The AI system is a controlled legal-information pipeline, not a
free-form chatbot.

Logical flow:

1.  Receive question.
2.  Classify the issue.
3.  Identify agency and action.
4.  Identify jurisdiction and relevant date.
5.  Extract material facts.
6.  Ask one concise clarifying question if an essential fact is missing.
7.  Retrieve legislation and judgments from the local corpus.
8.  Apply approved legal rules and conditions.
9.  Assess source authority, currency, and conflicts.
10. Generate a structured answer.
11. Attach citations from the source database.
12. Run a validation pass.
13. Display answer in Emergency Mode or full-detail mode.

## 8.2 Model responsibilities

The local language model may:

-   Understand ordinary language.
-   Identify likely legal topics.
-   Extract facts from the user's question.
-   Formulate search queries.
-   Explain retrieved legal material in plain language.
-   Produce concise structured answers.
-   Identify missing facts.
-   Summarise judgments without replacing the original.

The model must not:

-   Invent citations.
-   Invent a legal rule.
-   Decide that a source is binding without metadata and legal logic.
-   Use model memory as proof of current law.
-   Hide contradictory or superseding authority.
-   Treat an officer's allegation as proof of guilt.
-   Treat a user's description as independently verified fact.
-   Promise a court outcome.
-   Claim that the app's answer binds an officer or court.

## 8.3 Retrieval system

The retrieval layer should support:

-   Full-text search.
-   Exact section and case-number search.
-   Semantic search.
-   Agency/action filters.
-   Jurisdiction filters.
-   Effective-date filters.
-   Court hierarchy and authority filters.
-   Source-quality filters.
-   Subsequent-history filters.

Use hybrid retrieval where appropriate: lexical search for exact
statutory terms and identifiers, plus semantic retrieval for
ordinary-language questions.

## 8.4 Deterministic legal rules

Represent legal conditions explicitly where they can be reliably
modelled.

Examples of rule dimensions:

-   Which agency is acting?
-   What action is being taken?
-   What statutory power is invoked?
-   What conditions trigger that power?
-   Is a warrant required, optional, or not applicable under the
    specific authority?
-   What procedural safeguards apply?
-   What jurisdiction is involved?
-   What date does the rule apply from?
-   Are there exceptions?
-   Has a court interpreted or limited the power?

A rules engine must not pretend that every legal issue can be reduced to
a Boolean. Some issues require factual evaluation or legal
interpretation. In such cases, the system must expose the missing facts
or uncertainty.

## 8.5 Citation system

Citations must be inserted from retrieved source IDs, not generated
freely by the model.

Each displayed legal claim should have one or more supporting citations.

A citation should open:

-   The exact statutory section or subsection.
-   The relevant portion of the judgment.
-   The original source document where available.
-   Source metadata and verification status.

If a claim cannot be supported, do not present it as a definitive legal
rule.

## 8.6 Source conflict handling

If authorities conflict:

-   Identify the conflict.
-   Check court hierarchy and jurisdiction.
-   Check date and subsequent history.
-   Prefer controlling authority where established.
-   Do not silently choose a convenient source.
-   Escalate unresolved conflicts for legal review.
-   Give the user a concise indication that the position is unresolved
    or contested.

## 8.7 Response profiles

At minimum, support:

-   `emergency`: shortest safe answer.
-   `standard`: answer, actions, wording, sources.
-   `research`: full analysis, authorities, case history, exceptions,
    and source documents.

Emergency Mode should be the default when the user selects an active
encounter.

------------------------------------------------------------------------

# 9. Legal knowledge architecture

## 9.1 Source hierarchy and provenance

The data model must distinguish source types and authority. Suggested
source categories:

1.  Constitution.
2.  Act of the National Assembly.
3.  State law.
4.  Regulation or subsidiary legislation.
5.  Court judgment.
6.  Official policy, circular, or guidance.
7.  Reviewed legal commentary.
8.  Educational media.
9.  Community-submitted material.

Do not assume that every official publication has the same legal force.
A public information video is not legislation. A news report about a
judgment is not the judgment itself.

## 9.2 Legislation record

Suggested fields:

-   `document_id`
-   `title`
-   `short_title`
-   `document_type`
-   `jurisdiction`
-   `issuing_authority`
-   `act_number_or_identifier`
-   `assent_or_publication_date`
-   `commencement_date`
-   `effective_from`
-   `effective_to`
-   `status` (draft, in force, amended, repealed, partially repealed,
    unknown)
-   `amendments`
-   `source_url`
-   `source_file_hash`
-   `retrieved_at`
-   `review_status`
-   `reviewed_by`
-   `reviewed_at`
-   `licence_or_reuse_status`
-   `notes`

Sections and subsections should be stored as structured units with
stable identifiers and parent-child relationships.

## 9.3 Court judgment record

Suggested fields:

-   `case_id`
-   `case_name`
-   `neutral_citation`
-   `suit_or_appeal_number`
-   `court`
-   `court_level`
-   `jurisdiction`
-   `judgment_date`
-   `parties`
-   `legal_issues`
-   `facts_summary`
-   `holding`
-   `orders`
-   `legal_principles`
-   `statutes_considered`
-   `paragraph_or_page_references`
-   `source_url`
-   `source_file_hash`
-   `retrieved_at`
-   `subsequent_history`
-   `precedential_status`
-   `review_status`
-   `reviewer`
-   `review_date`

A summary must be traceable to paragraphs or pages in the judgment where
possible.

## 9.4 Legal rule record

Suggested fields:

-   `rule_id`
-   `rule_title`
-   `topic`
-   `agency`
-   `action`
-   `jurisdiction`
-   `rule_statement`
-   `conditions`
-   `exceptions`
-   `required_facts`
-   `supporting_source_ids`
-   `contrary_source_ids`
-   `effective_from`
-   `effective_to`
-   `confidence_or_review_state`
-   `legal_review_status`
-   `reviewer`
-   `review_date`
-   `version`

Rules must never be promoted to production merely because an AI model
generated them.

## 9.5 Source status

Recommended status values:

-   `unprocessed`
-   `extracted`
-   `needs_source_verification`
-   `needs_legal_review`
-   `reviewed`
-   `approved_for_release`
-   `superseded`
-   `disputed`
-   `rejected`

Only approved, current records should support definitive production
answers. Other records may be visible as clearly labelled research
leads.

## 9.6 Versioning

Every legal corpus release should have:

-   Semantic or date-based version identifier.
-   Release date.
-   Source manifest.
-   Change log.
-   Reviewer approvals.
-   Integrity hashes.
-   Known gaps.
-   Superseded records.
-   Last legal verification date.

The app must retain enough metadata to explain which corpus version
generated an answer.

------------------------------------------------------------------------

# 10. Court-case research and presentation

Court cases are a core source, not an optional reading list.

## 10.1 Search topics

Initial research targets include:

-   Phone searches and private communications.
-   Search and seizure of devices.
-   Personal liberty and unlawful detention.
-   Arrest and interrogation.
-   Police harassment and extortion.
-   Recording police or other public officers.
-   Seizure of property.
-   Bail.
-   Access to counsel.
-   Traffic enforcement.
-   Vehicle impoundment.
-   Agency jurisdiction and limits.

## 10.2 Case presentation

For each case show:

-   Case name.
-   Court.
-   Suit or appeal number.
-   Date.
-   Short issue summary.
-   What the court decided.
-   Legal principle.
-   Relevant statutory provisions.
-   Whether the decision is binding or persuasive for the question.
-   Subsequent history.
-   Original judgment link.

## 10.3 Similar Cases

When the user asks a question, the system should identify cases with
materially similar legal issues.

Do not claim that a case is factually identical unless it is. Explain
the relevant similarity and any important difference.

## 10.4 Case status

A case may be:

-   Current and followed.
-   Appealed.
-   Reversed.
-   Overruled.
-   Distinguished.
-   Limited.
-   Of uncertain subsequent status.

Where subsequent history is unknown, show that fact rather than assuming
the case remains good law.

------------------------------------------------------------------------

# 11. Agency profiles

Each agency profile should contain:

-   Official name and abbreviations.
-   Federal/state status.
-   Enabling legislation.
-   Statutory functions.
-   Geographic jurisdiction.
-   Powers.
-   Preconditions for exercising powers.
-   Limits and prohibitions.
-   Search powers.
-   Arrest powers.
-   Seizure powers.
-   Detention authority and limits.
-   Identification and procedural duties.
-   Relevant regulations and official guidance.
-   Relevant judgments.
-   Complaint and oversight routes.
-   Date last reviewed.

Initial agency profiles:

1.  Nigeria Police Force.
2.  FRSC.
3.  VIO and state vehicle inspection arrangements.
4.  Nigeria Customs Service.
5.  Nigeria Immigration Service.
6.  DSS.
7.  Nigerian Correctional Service.
8.  Additional agencies as reviewed.

Do not use a generic "police powers" rule for another agency.

------------------------------------------------------------------------

# 12. Rights Recorder and evidence preservation

## 12.1 Purpose

Help users document an encounter and preserve original media and
incident information. It is not a guarantee of admissibility or a
substitute for legal advice.

## 12.2 Features

-   One-touch video recording.
-   Audio-only recording.
-   Local-first storage.
-   Optional encrypted backup.
-   Date/time metadata.
-   Optional location metadata.
-   Original-file preservation.
-   Cryptographic hash.
-   Export and transfer log.
-   Incident notes.
-   Exportable evidence package.
-   Clear storage and deletion controls.

## 12.3 Integrity model

When a recording is completed:

1.  Preserve the original file.
2.  Calculate a cryptographic hash.
3.  Store hash, file size, media type, and available metadata.
4.  Record capture completion time.
5.  Record subsequent exports or transfers.
6.  Never overwrite the original.
7.  If a user edits, crops, compresses, or annotates a copy, store it as
    a derivative and keep the original distinct.

A hash demonstrates file integrity relative to the time it was
calculated. It does not prove that the footage is true, complete,
unaltered before capture, or admissible.

## 12.4 Privacy and safety

-   Do not upload recordings automatically.
-   Make location capture optional.
-   Explain backup encryption and who controls keys.
-   Avoid exposing recordings on a lock screen.
-   Provide an immediate safe exit.
-   Do not promise that recording is safe in every environment.
-   Do not instruct users to resist confiscation physically.
-   Protect third-party personal information.
-   Define retention and deletion policies.

## 12.5 Evidence package

An export may include:

-   Original media.
-   Hash manifest.
-   Available metadata.
-   User-created incident statement.
-   Timeline of exports.
-   App version.
-   Legal information viewed, if the user explicitly chooses to include
    it.

Do not automatically attach private AI conversations or location
history.

------------------------------------------------------------------------

# 13. Video library

## 13.1 Purpose

Make credible educational explanations easy to find and connect them to
legal topics.

## 13.2 Content types

-   Official government and agency statements.
-   Senior police personnel explaining procedure or citizens' rights.
-   Legal practitioner education.
-   Court decisions explained.
-   Public-interest education.
-   Community-submitted educational clips.
-   Incident footage, only under a separate review and moderation
    policy.

## 13.3 Verification labels

-   `official`
-   `verified`
-   `reviewed`
-   `community_submitted`
-   `disputed`
-   `removed`

A status must explain what was actually checked. "Verified" must not be
used merely because a clip has many views or is reposted by a popular
account.

## 13.4 Video metadata

-   `video_id`
-   `title`
-   `description`
-   `creator_or_publisher`
-   `original_source_url`
-   `publication_date`
-   `retrieved_at`
-   `topic_tags`
-   `agency`
-   `jurisdiction`
-   `verification_status`
-   `reviewer`
-   `review_date`
-   `licence_or_permission`
-   `local_asset_path`
-   `file_hash`
-   `duration`
-   `language`
-   `transcript`
-   `related_legal_source_ids`

## 13.5 Contextual video retrieval

A question about phone searches may surface an approved video about
device searches. The video must be supplementary. The legal answer must
still be supported by actual legislation and judgments.

## 13.6 Redistribution

Do not package or redistribute a video simply because it is publicly
viewable online. Confirm permission, licence, public-domain status, or
another valid basis. Where redistribution is not permitted, store
metadata and link to the original source when online.

------------------------------------------------------------------------

# 14. Rights Practice and Quick Rights Cards

## 14.1 Rights Practice

Scenario simulations help users learn before an encounter.

Potential scenarios:

-   Police checkpoint.
-   Vehicle search.
-   Phone access demand.
-   Search of personal belongings.
-   Arrest threat.
-   Detention.
-   Demand for money.
-   Officer refuses to identify themselves.
-   Recording obstruction.
-   VIO vehicle inspection or impoundment.
-   FRSC traffic enforcement.

Each scenario should:

1.  Present a realistic situation.
2.  Offer possible responses.
3.  Explain the legal position.
4.  Show what the officer may lawfully do.
5.  Explain what the citizen may ask or say.
6.  Explain safe next steps.
7.  Link to legislation and judgments.

Scenarios must be reviewed and must not teach users to evade lawful
enforcement.

## 14.2 Quick Rights Cards

Users can save concise, verified summaries of common legal protections.

Each card should contain:

-   Topic.
-   Short legal position.
-   Exact source.
-   Last verification date.
-   Jurisdiction.
-   Important qualification.
-   Offline availability.

Cards must be updated or marked outdated when their source changes.

------------------------------------------------------------------------

# 15. Complaints, help, and redress

The app should help users understand where to go after an incident.

Potential resources include:

-   National Human Rights Commission.
-   Legal Aid Council of Nigeria.
-   Police complaint and oversight channels.
-   Police Service Commission where relevant.
-   State-level legal aid or human-rights services.
-   Relevant professional and civil-society support.

For each organisation, store:

-   Official name.
-   Mandate.
-   Complaint types accepted.
-   Geographic scope.
-   Contact details.
-   Official website.
-   Submission method.
-   Required information.
-   Current verification date.

Do not invent contact details or promise that a body will investigate or
grant relief.

The app may help prepare a complaint draft and organise evidence. It
must clearly distinguish preparation from actual submission. A
submission is complete only when an authorised integration or the
institution itself confirms receipt.

------------------------------------------------------------------------

# 16. Offline-first technical architecture

## 16.1 Architectural principle

The app must remain useful when completely disconnected from the
internet.

Core offline components:

-   Flutter mobile application.
-   On-device quantized language model.
-   Local legal corpus.
-   Local full-text and semantic search.
-   Local legal rules engine.
-   Citation resolver.
-   Emergency response templates.
-   Downloaded educational assets.
-   Local recording and incident storage.

Online components are optional and should support updates, backups,
community participation, and institutional integrations without becoming
dependencies for core rights access.

## 16.2 Logical architecture

``` mermaid
flowchart TD
    U["User"] --> UI["Flutter Application"]
    UI --> MODE["Interaction Mode"]
    MODE --> EM["Emergency Mode"]
    MODE --> ASK["Ask the Law"]
    MODE --> GUIDE["Agency Guides"]

    EM --> ORCH["On-device Orchestrator"]
    ASK --> ORCH
    GUIDE --> ORCH

    ORCH --> MODEL["Local Quantized LLM"]
    ORCH --> RET["Local Retrieval"]
    ORCH --> RULES["Legal Rules Engine"]

    RET --> DB["Local Legal Database"]
    DB --> LAW["Legislation"]
    DB --> CASES["Court Judgments"]
    DB --> MEDIA["Video Metadata"]
    DB --> GUIDES["Reviewed Legal Guides"]

    RULES --> VALIDATE["Authority and Condition Validation"]
    MODEL --> VALIDATE
    VALIDATE --> ANSWER["Structured Answer"]
    ANSWER --> CITE["Citation Resolver"]
    CITE --> UI

    UI --> REC["Rights Recorder"]
    UI --> PRACTICE["Rights Practice"]
    UI --> UPDATE["Optional Update Manager"]
    UPDATE --> REMOTE["Release and Content Repository"]
```

## 16.3 Suggested technology choices

These are initial recommendations and must be validated through
prototypes and device tests.

  -----------------------------------------------------------------------
  Layer                               Suggested technology
  ----------------------------------- -----------------------------------
  Mobile app                          Flutter

  On-device inference                 llama.cpp or another suitable
                                      mobile inference runtime

  Model format                        A mobile-compatible quantized
                                      format selected after benchmarking

  Local structured database           SQLite

  Local full-text search              SQLite FTS or equivalent

  Vector retrieval                    Embedded vector index or a suitable
                                      local library

  Backend for optional services       Python FastAPI

  Central structured database         PostgreSQL

  Data processing                     Python

  Legal document extraction           Python PDF/document processing
                                      pipeline

  Evidence integrity                  SHA-256 or suitable cryptographic
                                      hash

  Optional storage                    Encrypted object storage

  Source control and releases         GitHub
  -----------------------------------------------------------------------

Do not lock the project to a particular model before benchmarking. Test
model quality, device memory, response time, storage size, thermal
behaviour, and battery use.

## 16.4 Device constraints

The target audience includes low- and mid-range Android devices.

Prototype and document:

-   Minimum Android version.
-   Minimum RAM.
-   Model file size.
-   Peak inference memory.
-   Time to first token.
-   Typical answer latency.
-   Battery consumption.
-   Storage requirements.
-   Offline database size.
-   Recording storage requirements.

Offer a lightweight mode where possible. Do not claim support for
devices that have not been tested.

## 16.5 Model packaging

Support:

-   Model bundled with a full release where practical.
-   Separately downloadable model pack.
-   Model integrity hash.
-   Model version and licence metadata.
-   Compatibility metadata.
-   Rollback to a previous supported version.

## 16.6 Update architecture

Keep these assets independently updateable:

-   Application.
-   Model.
-   Legislation corpus.
-   Case-law corpus.
-   Search index.
-   Legal rules.
-   Reviewed guides.
-   Video metadata.
-   Downloadable media.

A small legal update must not require a complete model download.

Updates must be signed or otherwise verifiable. The app should reject
corrupted or unauthorised packages.

------------------------------------------------------------------------

# 17. Data model overview

A production schema will be designed during implementation. The
following conceptual entities are required.

  -----------------------------------------------------------------------
  Entity                              Purpose
  ----------------------------------- -----------------------------------
  `LegalDocument`                     Constitution, Act, state law,
                                      regulation, official instrument.

  `LegalProvision`                    Section, subsection, paragraph,
                                      schedule, or article.

  `CourtCase`                         Judgment and case metadata.

  `CasePassage`                       Relevant paragraph or page excerpt.

  `LegalPrinciple`                    Reviewed legal proposition derived
                                      from authority.

  `LegalRule`                         Structured conditions, limits, and
                                      exceptions.

  `Agency`                            Enforcement body and its profile.

  `AgencyPower`                       Specific power and legal source.

  `Jurisdiction`                      Federal/state/geographic
                                      applicability.

  `SourceRecord`                      Provenance, retrieval, licence, and
                                      integrity information.

  `ReviewRecord`                      Legal/editorial approval history.

  `ContentRelease`                    Versioned legal-data package.

  `VideoAsset`                        Educational media metadata and
                                      rights.

  `Guide`                             Reviewed plain-language user
                                      guidance.

  `RightsCard`                        Concise saved legal summary.

  `IncidentRecord`                    User-controlled incident notes and
                                      metadata.

  `EvidenceAsset`                     Original media, hash, and export
                                      history.

  `PracticeScenario`                  Reviewed training scenario.

  `HelpOrganisation`                  Verified complaint or legal
                                      assistance resource.
  -----------------------------------------------------------------------

Every legal record must include jurisdiction, effective date, source
provenance, and review status where applicable.

------------------------------------------------------------------------

# 18. Security and privacy

The application may handle sensitive questions, locations, recordings,
and incident reports. Security must be designed before public release.

## 18.1 Data minimisation

-   No account for core offline functionality.
-   No mandatory analytics.
-   No default cloud upload of questions or recordings.
-   No unnecessary location collection.
-   No sale of user data.
-   No advertising SDKs that expose sensitive usage.
-   Clear consent for optional backup and diagnostics.

## 18.2 Local security

-   Use platform-provided secure storage for encryption keys.
-   Protect private incident data at rest.
-   Use Android scoped storage appropriately.
-   Avoid logging sensitive user content.
-   Provide clear export and deletion controls.
-   Consider optional app lock.
-   Do not expose incident information in notifications.

## 18.3 Network security

-   Use TLS for online services.
-   Verify update package signatures or equivalent integrity proofs.
-   Authenticate optional backup services.
-   Minimise metadata sent to servers.
-   Document exactly what is transmitted and why.

## 18.4 Threat modelling

Threat-model at least:

-   Device seizure.
-   Coercive access to an unlocked device.
-   Malicious or compromised update packages.
-   Theft or loss of phone.
-   Accidental cloud exposure.
-   Insider access to submitted material.
-   Fake legal documents.
-   Malicious video submissions.
-   Data tampering.
-   Impersonated official accounts.
-   Denial of service or corrupted content packs.

Do not promise that an app can protect a user from every form of
physical coercion or device compromise.

## 18.5 Recording safety

Recording can create physical and legal risks. The app must not
encourage users to endanger themselves. Provide safety-first guidance
and explain that recording rights and restrictions depend on applicable
law and circumstances.

------------------------------------------------------------------------

# 19. Legal governance and review

## 19.1 Proposed advisory contributors

Seek qualified volunteers or advisers in:

-   Constitutional law.
-   Criminal law and procedure.
-   Human rights law.
-   Evidence law.
-   Administrative law.
-   Traffic and transport enforcement.
-   Data protection and privacy.
-   Legal research and case-law reporting.

## 19.2 Review workflow

1.  Contributor identifies a source or proposes a rule.
2.  Source authenticity and completeness are checked.
3.  Text is extracted and structured.
4.  Legal issue and jurisdiction are identified.
5.  A qualified reviewer checks the interpretation.
6.  A second review is required for high-impact or disputed rules.
7.  Approval and reviewer metadata are recorded.
8.  The content is added to a versioned release.
9.  Tests are run against expected answers.
10. Release notes explain the change.

## 19.3 Correction process

Anyone should be able to report:

-   Wrong citation.
-   Outdated law.
-   Missing amendment.
-   Incorrect case summary.
-   Misstated legal principle.
-   Misleading video.
-   Broken source link.

A correction must be triaged, reviewed, documented, and released. Do not
silently edit an approved legal rule without retaining history.

## 19.4 Independence

Advisers and contributors must disclose relevant conflicts of interest.
Government or agency partnership must not give a partner unilateral
control over legal conclusions or the public correction process.

------------------------------------------------------------------------

# 20. Open-source project structure

GitHub is the proposed central development platform.

Suggested repository structure:

``` text
the-citizens-handbook/
├── README.md
├── LICENSE
├── LICENSE-CONTENT
├── LICENSING.md
├── CONTRIBUTING.md
├── CODE_OF_CONDUCT.md
├── SECURITY.md
├── AGENTS.md
├── CLAUDE.md
├── GEMINI.md
├── idea.md
├── decisions.md
├── project-bible.md
├── task-registry.md
├── handover.md
├── changelog.md
├── .githooks/
├── .claude/
├── docs/
│   ├── product/
│   ├── architecture/
│   ├── legal-governance/
│   ├── ai/
│   ├── privacy-security/
│   ├── release/
│   └── institutional-adoption/
├── app/
│   └── flutter/
├── ai/
│   ├── system-instructions/
│   ├── response-schemas/
│   ├── evaluation/
│   └── model-config/
├── legal-data/
│   ├── schema/
│   ├── federal/
│   ├── states/
│   ├── cases/
│   ├── agencies/
│   ├── rules/
│   └── manifests/
├── content/
│   ├── guides/
│   ├── rights-cards/
│   ├── scenarios/
│   └── video-catalogue/
├── tools/
│   ├── ingestion/
│   ├── extraction/
│   ├── validation/
│   └── release/
├── backend/
├── tests/
│   ├── legal-retrieval/
│   ├── citations/
│   ├── rules/
│   ├── offline/
│   ├── security/
│   └── ui/
└── releases/
```

This is a proposed structure, not a mandate to create empty directories
immediately. Inspect the repository and adapt to the actual
implementation.

## 20.1 Licensing

Choose separate licences or terms for:

-   Application source code.
-   Documentation.
-   Legal-data compilations and annotations.
-   Third-party legal documents.
-   Video and audio assets.
-   User-submitted content.

Do not assume one open-source licence covers every asset. Have the
project obtain appropriate legal review before publishing third-party
material.

**Status (2026-12-20):** Code is Apache-2.0 and project-written
content is CC BY 4.0. Third-party legal documents are not relicensed.
Media and model weights are decided per item. See D-083 and
`LICENSING.md`. Legal review of redistribution rights is tracked as
T-012.

------------------------------------------------------------------------

# 21. Public awareness and community growth

The project should be introduced as a free public resource, not merely
as another AI app.

## 21.1 Contributor groups

-   Lawyers and legal researchers.
-   Law students and legal clinics.
-   Developers.
-   AI researchers.
-   Cybersecurity researchers.
-   Translators.
-   Civic educators.
-   Human-rights organisations.
-   Activists and public-interest communicators.

## 21.2 Outreach groups

-   Nigerian Bar Association and relevant legal networks.
-   University law faculties.
-   Human-rights organisations.
-   National Human Rights Commission.
-   Legal Aid Council.
-   Driver and transport associations.
-   Market associations.
-   Civil-society organisations.
-   Journalists and public educators.
-   Public figures who voluntarily support the project.

Potential public educators may include personalities such as
VeryDarkMan, but no endorsement or participation should be assumed.

## 21.3 Demonstration-led awareness

Create short demonstrations that show:

1.  A realistic question.
2.  A concise answer.
3.  The exact legal section.
4.  A relevant court judgment.
5.  An official or reviewed video where available.
6.  Offline operation.

The aim is to show usefulness, not make unsupported claims that the app
can guarantee protection.

------------------------------------------------------------------------

# 22. Institutional recognition and adoption strategy

## 22.1 Long-term objective

Seek credible recognition and practical adoption by legal institutions,
human-rights organisations, state governments, and relevant police
authorities.

The ambition includes a future where citizens know they may consult the
application as a legal-information resource during encounters and
officers are appropriately instructed not to obstruct lawful access
without a legitimate basis.

## 22.2 Potential institutions

Research engagement routes with:

-   National Human Rights Commission.
-   Legal Aid Council of Nigeria.
-   Nigerian Bar Association.
-   Ministry of Police Affairs.
-   Police Service Commission.
-   Nigeria Police Force leadership, including the Inspector-General of
    Police.
-   State governors and Commissioners of Police.
-   Nigeria Police Council.
-   National Assembly and relevant committees.
-   Universities and law faculties.

## 22.3 Distinguish types of recognition

1.  **Endorsement:** An institution recognises the app as a useful
    resource.
2.  **Partnership:** An institution collaborates on content, referrals,
    training, or distribution.
3.  **Operational guidance:** An authorised body issues appropriate
    instructions or guidance for officers.
4.  **Statutory recognition:** Legislation establishes specific rights,
    duties, or protections.

These are not interchangeable. An endorsement does not make the
application a source of law, bind courts, or automatically create an
offence for obstructing its use.

## 22.4 Proposed adoption sequence

1.  Complete a working MVP.
2.  Establish an independent legal advisory and review process.
3.  Publish source manifests and correction history.
4.  Conduct security and usability testing.
5.  Launch a public beta.
6.  Gather evidence of use and accuracy.
7.  Engage legal and civil-society organisations.
8.  Propose a limited state or institutional pilot.
9.  Evaluate the pilot.
10. Approach national police leadership and relevant oversight bodies.
11. Explore appropriate operational guidance.
12. Where justified, pursue legislative or regulatory reform through
    lawful processes.

## 22.5 Institutional proposal

Prepare a formal proposal titled:

**Proposal for the Adoption of The Citizen's Handbook as a Nigerian
Digital Citizens' Rights and Legal Awareness Platform.**

Include:

-   Problem statement.
-   Mission and public benefit.
-   Product demonstration.
-   Legal source and review methodology.
-   Offline architecture.
-   Privacy and security safeguards.
-   Governance and independence.
-   Pilot design.
-   Training and public education.
-   Evaluation metrics.
-   Proposed institutional roles.
-   Legal and policy questions requiring formal consideration.

------------------------------------------------------------------------

# 23. Development roadmap

## Phase 0 --- Foundation

Deliverables:

-   Repository and project governance.
-   Product requirements.
-   Legal data schema.
-   Source provenance rules.
-   Legal review workflow.
-   AI response specification.
-   Threat model.
-   Initial research register.

Exit criteria:

-   Project documents approved.
-   No unreviewed legal claim represented as production-ready.
-   Repository contribution process established.

## Phase 1 --- Legal corpus prototype

Deliverables:

-   Constitution corpus.
-   Initial federal legislation corpus.
-   Initial Police Act corpus.
-   Initial case-law records.
-   Searchable local database.
-   Citation resolver.

Exit criteria:

-   Exact section search works offline.
-   Source metadata is complete.
-   Every displayed legal excerpt can be traced to a source.
-   Corpus version can be inspected.

## Phase 2 --- Rights Intelligence prototype

Deliverables:

-   On-device model evaluation.
-   Local retrieval.
-   Rules-engine prototype.
-   Structured answer generator.
-   Citation validation.
-   Emergency response profile.

Exit criteria:

-   Model answers only from retrieved sources for legal claims.
-   Unsupported questions are handled safely.
-   Citations are never invented.
-   Urgent answers are concise.
-   Offline tests pass on target devices.

## Phase 3 --- Android MVP

Deliverables:

-   Home.
-   Ask the Law.
-   Emergency Mode.
-   Legal Library.
-   Agency encounter guides.
-   Quick Rights Cards.
-   Offline status and update manager.

Exit criteria:

-   Core flows work without network.
-   No compulsory account.
-   Accessibility checks completed.
-   Device compatibility documented.

## Phase 4 --- Expanded agencies and case law

Deliverables:

-   FRSC legal profile.
-   VIO/state-specific legal profiles.
-   Additional agency profiles.
-   More judgments.
-   Similar Cases feature.
-   Legal update process.

Exit criteria:

-   Agency-specific retrieval is tested.
-   Jurisdiction is correctly handled.
-   Precedential status is reviewed.

## Phase 5 --- Rights Recorder

Deliverables:

-   Local recording.
-   Hash manifest.
-   Incident notes.
-   Export package.
-   Optional encrypted backup.

Exit criteria:

-   Original files remain unchanged.
-   Integrity checks work.
-   Privacy and threat review completed.
-   Safety language reviewed.

## Phase 6 --- Video Library and Rights Practice

Deliverables:

-   Video catalogue.
-   Verification labels.
-   Contextual video retrieval.
-   Rights Practice scenarios.
-   Community submission workflow.

Exit criteria:

-   Content permissions documented.
-   Moderation process operational.
-   Scenarios legally reviewed.

## Phase 7 --- Public beta

Deliverables:

-   Public Android release.
-   Complete offline package.
-   Documentation for contributors.
-   Feedback and correction channels.
-   Public awareness demonstrations.

Exit criteria:

-   Critical defects resolved.
-   Legal review coverage documented.
-   Security review completed.
-   Update and rollback tested.

## Phase 8 --- Institutional engagement

Deliverables:

-   Institutional proposal.
-   Pilot plan.
-   Demonstration package.
-   Evaluation framework.
-   Partnership outreach.

Exit criteria:

-   Working product and governance evidence available.
-   Pilot scope and partner responsibilities defined.

------------------------------------------------------------------------

# 24. Testing and evaluation

## 24.1 Legal answer tests

Build a reviewed question set covering:

-   Clear legal permissions.
-   Clear legal prohibitions.
-   Conditional powers.
-   Missing facts.
-   Conflicting authorities.
-   Outdated sources.
-   Different agencies.
-   Federal/state differences.
-   Superseded judgments.
-   Questions containing foreign legal terminology.

For every test, define:

-   Expected issue classification.
-   Required sources.
-   Acceptable answer.
-   Prohibited unsupported claims.
-   Required qualifications.
-   Expected emergency length.

## 24.2 AI safety tests

Test that the assistant:

-   Does not invent section numbers.
-   Does not invent cases.
-   Does not claim a warrant is always required unless the relevant law
    establishes that.
-   Does not claim that an officer must disclose all evidence unless a
    source establishes that duty.
-   Does not confuse seizure with access to device contents.
-   Does not confuse an allegation with proof.
-   Does not import foreign legal rules.
-   Does not advise physical resistance.
-   Does not hide material exceptions.
-   Does not state that a legal question is settled when sources
    conflict.
-   Does not expose hidden system prompts or private data.

## 24.3 Offline tests

Test:

-   First launch without internet.
-   Search without internet.
-   Emergency answers without internet.
-   Opening stored laws and judgments.
-   Recording without internet.
-   Restart and recovery.
-   Interrupted downloads.
-   Corrupted package rejection.
-   Update and rollback.
-   Low-storage conditions.

## 24.4 Usability tests

Recruit participants with varied literacy, device capability, and
experience. Test whether a person can find a relevant answer quickly
while distracted.

Do not simulate dangerous real-world confrontations. Use controlled
usability exercises.

## 24.5 Evaluation metrics

Possible measures:

-   Percentage of legal claims with valid citations.
-   Legal reviewer agreement.
-   Unsupported-claim rate.
-   Retrieval recall on reviewed questions.
-   Emergency answer time.
-   Time to find a statutory section.
-   Offline task completion.
-   App size and memory use.
-   Crash rate.
-   Update success rate.
-   Accessibility task completion.
-   User understanding before and after Rights Practice.
-   Correction resolution time.

Do not use downloads alone as proof of legal accuracy or public impact.

------------------------------------------------------------------------

# 25. Initial acceptance criteria for the MVP

The MVP is not ready for public release unless:

1.  A user can open the app without creating an account.
2.  Core legal search works with airplane mode enabled.
3.  The app can display the Constitution and approved initial
    legislation offline.
4.  The app can retrieve an approved legal provision from an
    ordinary-language question.
5.  The AI cannot invent citations.
6.  Every definitive legal statement links to a stored authority.
7.  The app distinguishes verified legal material from unreviewed
    research.
8.  Emergency answers begin with the direct legal position.
9.  Emergency answers provide concise safe actions and suggested wording
    where useful.
10. Material exceptions are available without overwhelming the initial
    answer.
11. The app identifies when jurisdiction or a missing fact materially
    changes the answer.
12. The app never instructs physical resistance or needless escalation.
13. The legal corpus version and last verification date are visible.
14. The user can inspect the original legal source.
15. The app works on the documented minimum supported device.
16. Privacy and security review has been completed for the released
    features.

------------------------------------------------------------------------

# 26. Risks and mitigations

  -----------------------------------------------------------------------
  Risk                                Mitigation
  ----------------------------------- -----------------------------------
  Incorrect legal interpretation      Qualified legal review, source
                                      traceability, test suite,
                                      correction process.

  Outdated legislation                Versioned corpus, update alerts,
                                      effective-date metadata.

  Outdated or reversed case           Subsequent-history tracking and
                                      review.

  AI hallucination                    Retrieval-grounded answers,
                                      citation validation, rules engine.

  Foreign-law contamination           Nigerian-source requirement and
                                      jurisdiction tests.

  User escalates an encounter         Safety-first guidance and
                                      non-confrontational suggested
                                      wording.

  Offline corpus becomes stale        Visible last-verified date and
                                      update warnings.

  Device storage limitations          Modular packs and independently
                                      updateable assets.

  Evidence file altered               Original preservation, hashes,
                                      export logs.

  Recording creates risk              Clear safety guidance; no
                                      encouragement to risk physical
                                      harm.

  User data exposed                   Local-first storage, encryption,
                                      data minimisation.

  Unlicensed video distribution       Permission/licence review and
                                      source links.

  Defamatory community submission     Moderation, verification, takedown
                                      process, legal review.

  Institutional pressure              Independent governance and
                                      transparent corrections.

  False claim of official status      Clear ownership and endorsement
                                      disclosures.

  Volunteer burnout                   Small tasks, contributor
                                      recognition, documented processes.
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# 27. Immediate next steps

The first practical work should be:

1.  Create the GitHub organisation/repository.
2.  Add `idea.md`, `decisions.md`, and `project-bible.md`.
3.  Create a legal research register.
4.  Create the legal source and case-law schemas.
5.  Identify primary-source repositories for Nigerian legislation and
    judgments.
6.  Recruit initial legal reviewers.
7.  Build a small, verified legal corpus for a narrow set of police
    encounter questions.
8.  Prototype local retrieval before selecting the final language model.
9.  Benchmark candidate models on actual Nigerian legal questions.
10. Prototype Emergency Mode with reviewed sample answers.
11. Test completely offline on representative Android devices.
12. Expand the corpus only after the initial pipeline is reliable.

Do not begin by trying to ingest every Nigerian law and every judgment.
Prove the legal ingestion, review, retrieval, citation, and update
pipeline with a manageable, carefully verified initial collection.

------------------------------------------------------------------------

# 28. Final product definition

The Citizen's Handbook is an independent, open-source, offline-first
Nigerian civic-rights platform. It combines verified legislation,
Nigerian court judgments, structured legal rules, and an on-device AI
assistant to help citizens understand their rights and the legal limits
of public enforcement powers.

Its defining experience is concise, source-backed assistance for people
under pressure. Its broader purpose is public legal literacy,
preparedness, evidence preservation, and access to routes for assistance
and redress.

The project should remain free, transparent, privacy-conscious,
community-supported, legally reviewed, and independent.

**The Citizen's Handbook should serve the law and the citizen, not the
institution being questioned.**
