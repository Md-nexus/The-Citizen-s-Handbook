package com.example.data

object HandbookSeed {
    val AGENCY_PROFILES: List<AgencyProfile> = listOf(
        AgencyProfile(
            id = "npf",
            name = "Nigeria Police Force",
            shortName = "Police (NPF)",
            level = "federal",
            jurisdictionScope = "Nigeria (NG) — Federal agency operating nationwide",
            enablingLawStatus = "Nigeria Police Act, 2020 (assented 16 Sep 2020); ACJA 2015; 1999 Constitution Ch. IV — unverified summaries loaded in Legal Library.",
            summary = "Primary domestic policing agency. Encounter guides must separate ordinary stops, searches, device examinations, seizures, arrests, and detention — they do not share one blanket power.",
            distinctPowersNote = "Do not treat a stop as automatic authority to search a phone, seize property, or detain a person. Exact preconditions require verified statutory text and case law.",
            researchQuestionIds = listOf("RQ-001", "RQ-002", "RQ-003", "RQ-004", "RQ-007"),
            reviewStatus = "needs_source_verification",
            whatYouCanCheck = listOf(
                "Ask clearly what action is taking place (request, stop, search, seizure, or arrest).",
                "Ask for the officer’s identification and the stated legal basis for the action.",
                "Note time, location, vehicle number, or other calm observations once safe to do so."
            ),
            suggestedWording = "Good day, officer. I want to stay calm and cooperate safely. Please can you clarify what legal action you are taking and the authority for it?",
            safetyNote = "Never physically resist, threaten, or try to flee. Immediate physical safety comes first.",
            complaintRoutes = listOf("Police Service Commission (PSC)", "NPF Complaint Response Unit", "NHRC", "Legal Aid Council")
        ),
        AgencyProfile(
            id = "frsc",
            name = "Federal Road Safety Corps",
            shortName = "FRSC",
            level = "federal",
            jurisdictionScope = "Nigeria (NG) — Federal road traffic enforcement",
            enablingLawStatus = "Federal Road Safety Commission (Establishment) Act, 2007 — unverified metadata loaded in Legal Library.",
            summary = "Federal body responsible for road safety and traffic compliance. Powers are distinct from general criminal policing powers.",
            distinctPowersNote = "Never apply a generic police rule to FRSC encounters. Road-traffic document checks, vehicle impoundment, and fines depend on FRSC’s specific enabling law.",
            researchQuestionIds = listOf("RQ-003", "RQ-004"),
            reviewStatus = "needs_source_verification",
            whatYouCanCheck = listOf(
                "Ask which specific traffic infraction or compliance check is being cited.",
                "Distinguish an official notice/citation from an informal demand for cash.",
                "Check agency scope — do not assume identical powers to NPF or state VIO bodies."
            ),
            suggestedWording = "Good day, officer. Please let me know the specific traffic regulation or document issue you are checking.",
            safetyNote = "Pull over safely off active lanes before interacting or checking the app.",
            complaintRoutes = listOf("NHRC", "Legal Aid Council of Nigeria")
        ),
        AgencyProfile(
            id = "vio",
            name = "Vehicle Inspection Service (VIO) & State Bodies",
            shortName = "VIO / State",
            level = "state",
            jurisdictionScope = "State-specific (NG-XX) — Laws differ across Nigerian states and FCT",
            enablingLawStatus = "Unverified — state-by-state legal mapping pending (RQ-009)",
            summary = "Vehicle inspection and roadworthiness bodies operate under state laws or FCT arrangements. Rules in one state must never be assumed to apply in another.",
            distinctPowersNote = "If your state is not specified, this platform cannot apply another state’s vehicle-inspection rule silently (project-bible.md §4.3).",
            researchQuestionIds = listOf("RQ-003", "RQ-009"),
            reviewStatus = "unprocessed",
            whatYouCanCheck = listOf(
                "Confirm which state or territory (e.g. NG-LA, NG-FC) you are currently in.",
                "Ask which state road-traffic or inspection law is being relied upon.",
                "Request written details if a vehicle impoundment or fine is proposed."
            ),
            suggestedWording = "Good day. Could you please state the specific state inspection requirement or notice for this stop?",
            safetyNote = "Keep calm and record factual details afterwards if it is unsafe to hold your phone during the stop.",
            complaintRoutes = listOf("Relevant state Ministry of Transport / Justice", "NHRC", "Legal Aid Council")
        ),
        AgencyProfile(
            id = "customs",
            name = "Nigeria Customs Service",
            shortName = "Customs",
            level = "federal",
            jurisdictionScope = "Nigeria (NG) — Federal border, import, and excise enforcement",
            enablingLawStatus = "Nigeria Customs Service Act, 2023 (Act No. 35 of 2023) — unverified metadata loaded in Legal Library.",
            summary = "Federal service enforcing customs, border, import/export, and excise laws. Its statutory powers differ from road-traffic or general policing powers.",
            distinctPowersNote = "Customs stop, inspection, and seizure authorities depend on its specific statute and location context — never copy generic police rules.",
            researchQuestionIds = listOf("RQ-002", "RQ-003"),
            reviewStatus = "unprocessed",
            whatYouCanCheck = listOf(
                "Ask for official identification and whether the inspection concerns customs/excise goods.",
                "Ask for an itemized receipt or seizure notice if goods are detained.",
                "Preserve purchase/import documentation safely without altering originals."
            ),
            suggestedWording = "Good day, officer. Could you clarify the customs inspection basis and provide official documentation if any item is detained?",
            safetyNote = "Follow lawful safety instructions at borders and checkpoints; never escalate physically.",
            complaintRoutes = listOf("NHRC", "Legal Aid Council of Nigeria")
        ),
        AgencyProfile(
            id = "immigration",
            name = "Nigeria Immigration Service",
            shortName = "Immigration",
            level = "federal",
            jurisdictionScope = "Nigeria (NG) — Federal passport, visa, and border control",
            enablingLawStatus = "Immigration Act, 2015 (Act No. 8 of 2015) — unverified metadata loaded in Legal Library.",
            summary = "Federal agency covering travel documents, entry/exit control, residency, and related immigration functions.",
            distinctPowersNote = "Document-verification powers must be traced to immigration legislation rather than generic policing summaries.",
            researchQuestionIds = listOf("RQ-003", "RQ-004"),
            reviewStatus = "unprocessed",
            whatYouCanCheck = listOf(
                "Ask which specific immigration document or condition is being verified.",
                "Keep backup copies of travel documents securely stored separately.",
                "Request written confirmation before handing over original documents permanently."
            ),
            suggestedWording = "Good day, officer. Please let me know which document requirement you are verifying.",
            safetyNote = "Never fabricate documents or make false statements during border or residency checks.",
            complaintRoutes = listOf("NHRC", "Legal Aid Council of Nigeria")
        ),
        AgencyProfile(
            id = "dss",
            name = "Department of State Services (DSS)",
            shortName = "DSS",
            level = "federal",
            jurisdictionScope = "Nigeria (NG) — Federal internal security & intelligence",
            enablingLawStatus = "National Security Agencies Act (Cap. N74 LFN; Decree No. 19 of 1986) — unverified metadata loaded in Legal Library.",
            summary = "Internal security service whose statutory mandate, search, arrest, and detention safeguards require separate verified analysis.",
            distinctPowersNote = "Do not conflate intelligence functions with ordinary street-stop authority. Legal limits and oversight routes must be cited strictly from Nigerian law.",
            researchQuestionIds = listOf("RQ-001", "RQ-002", "RQ-003", "RQ-004"),
            reviewStatus = "unprocessed",
            whatYouCanCheck = listOf(
                "Note the agency clearly and request confirmation of any legal notice or warrant when safe.",
                "Prioritise personal safety and seek a qualified Nigerian lawyer promptly after an invitation or detention.",
                "Inform a trusted family member or lawyer where safe and lawful to do so."
            ),
            suggestedWording = "Good day. Please confirm the basis for this inquiry and whether I am free to leave or speak with my lawyer.",
            safetyNote = "Do not resist or endanger yourself. Recording may carry heightened risk in sensitive environments.",
            complaintRoutes = listOf("NHRC", "Legal Aid Council of Nigeria", "Nigerian Bar Association (referral)")
        ),
        AgencyProfile(
            id = "correctional",
            name = "Nigerian Correctional Service",
            shortName = "Correctional",
            level = "federal",
            jurisdictionScope = "Nigeria (NG) — Federal custodial & non-custodial services",
            enablingLawStatus = "Nigerian Correctional Service Act, 2019 — unverified metadata loaded in Legal Library.",
            summary = "Manages custodial centres, detainee rights, visitation rules, and correctional procedures distinct from street enforcement.",
            distinctPowersNote = "Visitation, bail processing, and custody-transfer questions depend on correctional legislation and court orders.",
            researchQuestionIds = listOf("RQ-003"),
            reviewStatus = "unprocessed",
            whatYouCanCheck = listOf(
                "Confirm the facility name, custody reference, and visiting procedures directly.",
                "Consult a qualified lawyer regarding bail conditions or remand status."
            ),
            suggestedWording = "Good day. I am inquiring about the official procedure for custody verification or visitation.",
            safetyNote = "Follow posted facility safety protocols; never attempt to bring prohibited items.",
            complaintRoutes = listOf("NHRC", "Legal Aid Council of Nigeria")
        )
    )

    val RIGHTS_TOPICS: List<RightsTopic> = listOf(
        RightsTopic(
            id = "phone-device-search",
            title = "Phone & Digital Device Searches",
            category = "digital",
            shortSummary = "Distinguishes a request to inspect a device, physical seizure of a device, examination of contents, and compelled unlocking.",
            relatedAgencies = listOf("npf", "dss", "customs"),
            researchQuestionIds = listOf("RQ-001", "RQ-002"),
            reviewStatus = "needs_legal_review",
            keyDistinctions = listOf(
                "Voluntary request vs. statutory search power",
                "Physical seizure of a phone vs. authority to read private contents",
                "Compelled unlocking (PIN/biometrics) vs. device confiscation"
            ),
            commonQuestions = listOf(
                "Can an officer search my phone at a normal stop?",
                "Do I have to unlock my phone during a checkpoint?",
                "Can my phone be seized without telling me why?"
            )
        ),
        RightsTopic(
            id = "stop-and-search",
            title = "Stops & Physical / Vehicle Searches",
            category = "encounters",
            shortSummary = "Covers roadside stops, bags, personal belongings, and vehicle searches — noting that different agencies have different powers.",
            relatedAgencies = listOf("npf", "frsc", "vio", "customs"),
            researchQuestionIds = listOf("RQ-003", "RQ-004", "RQ-009"),
            reviewStatus = "needs_source_verification",
            keyDistinctions = listOf(
                "Casual question vs. formal stop",
                "Stop vs. search of person or vehicle",
                "Federal law vs. state-specific road-inspection rules"
            ),
            commonQuestions = listOf(
                "What must an officer disclose during a stop or search?",
                "Can VIO stop and impound my car in my state?"
            )
        ),
        RightsTopic(
            id = "arrest-detention",
            title = "Arrest, Detention & Bail",
            category = "liberty",
            shortSummary = "Prepares citizens to understand the distinction between an inquiry, being asked to follow an officer, arrest, and detention.",
            relatedAgencies = listOf("npf", "dss", "correctional"),
            researchQuestionIds = listOf("RQ-003", "RQ-004"),
            reviewStatus = "unprocessed",
            keyDistinctions = listOf(
                "Invitation vs. arrest",
                "Arrest vs. ongoing detention",
                "Access to counsel and bail procedures (pending verified citations)"
            ),
            commonQuestions = listOf(
                "Am I being detained or am I free to leave?",
                "What happens when someone is arrested or invited to a station?"
            )
        ),
        RightsTopic(
            id = "recording-officers",
            title = "Recording Public Officers",
            category = "digital",
            shortSummary = "Tracks Nigerian legal rules on filming/recording public encounters and the evidence-law rules for digital recordings.",
            relatedAgencies = listOf("npf", "frsc", "vio"),
            researchQuestionIds = listOf("RQ-007", "RQ-008"),
            reviewStatus = "unprocessed",
            keyDistinctions = listOf(
                "Physical safety comes before recording",
                "Recording conduct vs. obstructing lawful operations",
                "File hash integrity vs. legal admissibility of digital evidence"
            ),
            commonQuestions = listOf(
                "Can I record a police officer during a public stop?",
                "Does a SHA-256 hash make my video automatically admissible in court?"
            )
        ),
        RightsTopic(
            id = "property-seizure",
            title = "Seizure of Property & Demands for Money",
            category = "encounters",
            shortSummary = "Separates lawful temporary detention of evidence/contraband under written authority from informal demands for money.",
            relatedAgencies = listOf("npf", "customs", "frsc", "vio"),
            researchQuestionIds = listOf("RQ-002", "RQ-003"),
            reviewStatus = "unprocessed",
            keyDistinctions = listOf(
                "Official notice/receipt vs. unreceipted taking",
                "Statutory fine vs. informal cash demand"
            ),
            commonQuestions = listOf(
                "What should I do if an officer demands money at a checkpoint?",
                "Should I ask for a receipt if property is taken?"
            )
        ),
        RightsTopic(
            id = "privacy-fair-hearing",
            title = "Privacy, Expression & Access to Counsel",
            category = "liberty",
            shortSummary = "Placeholder hub for constitutional and statutory protections linked to verified primary texts once ingested.",
            relatedAgencies = listOf("npf", "dss", "immigration", "correctional"),
            researchQuestionIds = listOf("RQ-001", "RQ-004", "RQ-010"),
            reviewStatus = "unprocessed",
            keyDistinctions = listOf(
                "Constitutional provisions work alongside enabling legislation and case law",
                "Summaries never substitute for the original judgment or statute"
            ),
            commonQuestions = listOf(
                "Where do verified complaint and legal-aid referrals live?"
            )
        )
    )

    val EMERGENCY_TEMPLATES: List<EmergencyTemplate> = listOf(
        EmergencyTemplate(
            id = "em-phone-search",
            actionKey = "phone_search",
            title = "Phone Search & Unlock Request",
            shortLabel = "Phone Search",
            directAnswerLabel = "The law requires specific conditions",
            directAnswer = "FORMAT ILLUSTRATION (UNVERIFIED): An ordinary stop does not automatically give an officer unrestricted access to your phone. Exact Nigerian statutory rules and compelled-unlocking limits are pending qualified legal review (RQ-001, RQ-002).",
            isFormatIllustration = true,
            steps = listOf(
                "Ask calmly for the legal basis of the requested search.",
                "Ask whether the device is formally being seized.",
                "State clearly if you do not consent to a voluntary search.",
                "Do not physically resist."
            ),
            whatToSay = "I do not consent to a voluntary search of my phone. Please identify the legal authority for this request.",
            authorityStatus = "UNVERIFIED REFERENCES IN LIBRARY: 1999 Constitution s. 37 (privacy); Nigeria Police Act 2020 ss. 49–51, 54 (stop & search safeguards); ACJA 2015 ss. 9–10 (search/inventory after arrest). Compelled unlocking rules remain unresearched (RQ-001, RQ-002).",
            researchRefs = listOf("RQ-001", "RQ-002"),
            exceptions = listOf(
                "This is a development-channel format illustration only — not a verified legal conclusion.",
                "A stop, a request, physical seizure, examining device contents, and compelled unlocking may carry different legal bases in Nigerian law.",
                "Exact warrant requirements and statutory exceptions are still marked unresearched in RESEARCH_REGISTER.md."
            ),
            safetyInstruction = "Do not physically resist or risk injury over a device. If you feel unsafe, prioritise your physical safety and document facts afterwards.",
            reviewStatus = "needs_legal_review",
            jurisdiction = "NG"
        ),
        EmergencyTemplate(
            id = "em-stop-search",
            actionKey = "stop_and_search",
            title = "Roadside Stop or Vehicle Search",
            shortLabel = "Stop & Search",
            directAnswerLabel = "More information is required to determine this",
            directAnswer = "UNVERIFIED DEVELOPMENT TEMPLATE: Applicable powers depend on which agency stopped you (Police, FRSC, VIO, or Customs) and which state you are in. Do not assume one agency holds another’s powers.",
            isFormatIllustration = true,
            steps = listOf(
                "Stay calm and pull over safely where visible.",
                "Ask which agency is acting and what action is taking place.",
                "Ask clearly for the specific legal basis if a search is requested.",
                "Note details safely afterwards (agency, time, location)."
            ),
            whatToSay = "Good day, officer. Please clarify which agency you represent and the specific basis for this stop or search.",
            authorityStatus = "UNVERIFIED REFERENCES IN LIBRARY: Nigeria Police Act 2020 ss. 49–51, 54 (reasonable suspicion restrictions); FRSC Act 2007; Customs Service Act 2023. State VIO laws still pending (RQ-009).",
            researchRefs = listOf("RQ-003", "RQ-004", "RQ-009"),
            exceptions = listOf(
                "VIO and state vehicle-inspection rules vary by Nigerian state (NG-XX).",
                "Federal agencies such as NPF, FRSC, and Customs each operate under separate enabling statutes.",
                "No verified rules are shipped in this development build."
            ),
            safetyInstruction = "Avoid confrontation or fleeing. Keep hands visible and switch to silent mode if speaking feels unsafe.",
            reviewStatus = "needs_source_verification",
            jurisdiction = "NG"
        ),
        EmergencyTemplate(
            id = "em-arrest",
            actionKey = "arrest_detention",
            title = "Arrest Threat or Detention",
            shortLabel = "Arrest / Detention",
            directAnswerLabel = "More information is required to determine this",
            directAnswer = "UNVERIFIED DEVELOPMENT TEMPLATE: Ask calmly whether you are free to leave or are formally under arrest, and seek access to a qualified Nigerian lawyer as soon as safe.",
            isFormatIllustration = true,
            steps = listOf(
                "Ask clearly whether you are under arrest or free to go.",
                "If detained, ask to know the reason and the station location.",
                "Notify a trusted person or lawyer as soon as you can do so safely.",
                "Do not physically resist or flee."
            ),
            whatToSay = "Am I free to leave, or am I being placed under arrest? If I am being detained, please state the reason and allow me to contact my lawyer.",
            authorityStatus = "UNVERIFIED REFERENCES IN LIBRARY: 1999 Constitution ss. 34, 35 (incl. 24/48 hr rule in s. 35(4)-(5)), 36; Police Act 2020 ss. 32, 35, 38, 62–64, 69–70; ACJA 2015 ss. 6–8, 14–15, 17, 158–162; Anti-Torture Act 2017.",
            researchRefs = listOf("RQ-003", "RQ-004"),
            exceptions = listOf(
                "Do not import foreign phrases (such as \"Miranda rights\") as Nigerian law.",
                "Exact disclosure duties, bail thresholds, and detention time limits are pending qualified Nigerian legal review."
            ),
            safetyInstruction = "Physical safety comes first. Remember names, times, and location details to share with a lawyer or oversight body later.",
            reviewStatus = "unprocessed",
            jurisdiction = "NG"
        ),
        EmergencyTemplate(
            id = "em-recording",
            actionKey = "recording",
            title = "Recording an Encounter",
            shortLabel = "Recording",
            directAnswerLabel = "More information is required to determine this",
            directAnswer = "UNVERIFIED DEVELOPMENT TEMPLATE: Recording rules and restrictions in Nigeria depend on verified law and circumstances (RQ-007). Never endanger yourself to keep recording.",
            isFormatIllustration = true,
            steps = listOf(
                "Check immediately whether holding your phone creates physical danger.",
                "If unsafe, lower or put away the device immediately.",
                "Do not obstruct an officer’s lawful movement or operation.",
                "If you record, keep the original file unmodified in Rights Recorder."
            ),
            whatToSay = "I am stepping back to avoid interfering and prioritising safety.",
            authorityStatus = "UNVERIFIED REFERENCES IN LIBRARY: Evidence Act 2011 (as amended 2023) s. 84 & ss. 84A–84D (electronic records). Rules on recording public officers remain unresearched (RQ-007, RQ-008).",
            researchRefs = listOf("RQ-007", "RQ-008"),
            exceptions = listOf(
                "A cryptographic hash (SHA-256) only proves the file was not altered after hashing — it does not prove truth or guarantee court admissibility.",
                "Sensitive security environments may carry additional statutory or physical risks."
            ),
            safetyInstruction = "Never physically resist confiscation of a recording device. Your life and safety outweigh any recording.",
            reviewStatus = "unprocessed",
            jurisdiction = "NG"
        ),
        EmergencyTemplate(
            id = "em-payment",
            actionKey = "payment_demand",
            title = "Informal Demand for Money",
            shortLabel = "Demand for Money",
            directAnswerLabel = "More information is required to determine this",
            directAnswer = "UNVERIFIED DEVELOPMENT TEMPLATE: Ask calmly for an official written notice or receipt identifying any claimed fee or fine rather than arguing roadside.",
            isFormatIllustration = true,
            steps = listOf(
                "Stay calm and polite — do not threaten or accuse on the spot.",
                "Ask whether the payment is an official fine with a receipt or ticket.",
                "Write down time, location, agency, and observations once safely away.",
                "Review official complaint channels in Get Help afterwards."
            ),
            whatToSay = "Please provide an official ticket or written payment notice so I can address any required fee through the proper channel.",
            authorityStatus = "Pending verified Nigerian statutory fine procedures and oversight guidance (T-006).",
            researchRefs = listOf("RQ-003", "RQ-004"),
            exceptions = listOf(
                "Official statutory fines and payment portals differ by agency and state.",
                "Never offer a bribe; keep factual notes separated from speculation."
            ),
            safetyInstruction = "Avoid escalation during an isolated stop. Seek help from trusted contacts and document details after leaving safely.",
            reviewStatus = "unprocessed",
            jurisdiction = "NG"
        )
    )

    val RESEARCH_REGISTER: List<ResearchEntry> = listOf(
        ResearchEntry("RQ-001", "Compelled unlocking of a phone", "What exact Nigerian legal rules govern compelled unlocking of a phone?", "Digital devices; all enforcement agencies; Nigeria (federal and state).", "unresearched", "none", "none", "none", "Needs primary sources first (T-004, T-006)."),
        ResearchEntry("RQ-002", "Seizure and search of devices", "Under what circumstances can an officer seize a device, search its contents, or compel access?", "Digital devices, search and seizure; all enforcement agencies; Nigeria.", "unresearched", "none", "none", "none", "Closely linked to RQ-001; research together."),
        ResearchEntry("RQ-003", "Agency powers of search, arrest, detention, and seizure", "What legal standards apply to each agency’s search, arrest, detention, and seizure powers?", "Police and other agencies; Nigeria. Needs an agency list first.", "unresearched", "none", "none", "none", "Agency and AgencyPower schemas are not yet modelled in legal-data/schema/."),
        ResearchEntry("RQ-004", "What an officer must disclose", "What must an officer disclose to a person during a stop, search, arrest, or investigation?", "Police encounters; Nigeria.", "unresearched", "none", "none", "none", "Awaiting primary source ingestion and qualified legal review."),
        ResearchEntry("RQ-005", "Reliable sources of complete judgments", "Which official and primary sources can provide reliable, complete judgments?", "Case law; Nigeria.", "unresearched", "none", "Survey in docs/legal-governance/primary-sources.md (T-004, not a legal finding).", "none", "Visit unvisited leads in a real browser; resolve reuse rights (T-012)."),
        ResearchEntry("RQ-006", "Status and history of proposed cases", "What is the current legal status and subsequent history of every proposed case?", "Case law; Nigeria.", "unresearched", "none", "none", "none", "No cases proposed yet; applies once T-006 selects candidate judgments."),
        ResearchEntry("RQ-007", "Recording public officers", "What legal requirements apply to recording public officers in different circumstances?", "Recording; all public officers; Nigeria.", "unresearched", "none", "none", "none", "Needs primary Nigerian legislation and judgments."),
        ResearchEntry("RQ-008", "Digital recordings as evidence", "What evidence-law requirements apply to digital recordings and exported evidence packages?", "Evidence law; Nigeria.", "unresearched", "none", "none", "none", "Research alongside Rights Recorder evidence-package design."),
        ResearchEntry("RQ-009", "State differences for VIO and other state bodies", "What state-by-state differences apply to VIO and other state enforcement bodies?", "State enforcement bodies; Nigerian states.", "unresearched", "none", "none", "none", "Depends on pilot state decision (decisions.md §12)."),
        ResearchEntry("RQ-010", "Disclaimers, professional boundaries, and liability", "What disclaimers, professional boundaries, and liability arrangements should the project adopt?", "Project governance; Nigeria.", "unresearched", "none", "none", "none", "Needs a qualified Nigerian lawyer; overlaps with T-012.")
    )

    val PRIMARY_SOURCES_SURVEY: List<PrimarySourceSurvey> = listOf(
        PrimarySourceSurvey(
            id = "survey-nigerialii",
            publisher = "Nigeria Legal Information Institute (AfricanLII / Laws.Africa)",
            name = "NigeriaLII",
            urls = listOf("https://nigerialii.org/", "https://nigerialii.org/terms-of-use/", "https://nigerialii.org/judgments/NGSC/"),
            coverage = "Judgments, legislation, guidelines, speeches, gazettes (stored copy showed NGSC listing up to 2017; later coverage unknown).",
            formatAndAccess = "Web pages; terms mention APIs (API docs not visited). Scraping and bulk download strictly prohibited.",
            reuseStatus = "link_only",
            reuseNotes = "Terms dated 8 Oct 2025 specify CC BY-NC 4.0 — incompatible with project CC BY 4.0 redistribution until clarified in T-012.",
            biggestCaveat = "NonCommercial restriction; scraping prohibited; OCR errors possible.",
            retrievedDate = "2026-12-20",
            verificationState = "Verified via terms page; stored home copy of unknown date"
        ),
        PrimarySourceSurvey(
            id = "survey-plac",
            publisher = "Policy and Legal Advocacy Centre (PLAC)",
            name = "PLAC — Laws of Nigeria (LFN 2004)",
            urls = listOf("https://lawsofnigeria.placng.org/", "https://lawsofnigeria.placng.org/faq.php"),
            coverage = "16-volume LFN 2004 federal statutes \"as at 31 December 2002\". FAQ states it has not been revised or updated.",
            formatAndAccess = "Searchable web list and per-Act PDFs.",
            reuseStatus = "unknown",
            reuseNotes = "Footer reads \"© Copyright Policy and Legal Advocacy Centre 2026\". No licence/terms page found.",
            biggestCaveat = "Out of date by its own description; missing many post-2002 Acts and amendments.",
            retrievedDate = "2026-12-20",
            verificationState = "Verified live FAQ page; post-2002 pages not visited"
        ),
        PrimarySourceSurvey(
            id = "survey-fmoj",
            publisher = "Federal Ministry of Justice",
            name = "Federal Ministry of Justice",
            urls = listOf("https://www.justice.gov.ng/law-reporting/", "https://justice.gov.ng/category/administration-of-criminal-justice-act/"),
            coverage = "Law Reporting (All Nigeria Law Report), menu links to Constitution and ACJA 2015 category (actual downloads not yet opened).",
            formatAndAccess = "Web pages and linked downloads (unopened).",
            reuseStatus = "unknown",
            reuseNotes = "Footer reads \"Copyright © 2023 - Federal Ministry of Justice. All Rights Reserved\". Written confirmation required before copying.",
            biggestCaveat = "All Rights Reserved footer; target Act/Constitution PDFs not yet inspected.",
            retrievedDate = "2026-12-20",
            verificationState = "Partially verified (stored copy for ACJA category dated 2026-12-01)"
        ),
        PrimarySourceSurvey(
            id = "survey-scn",
            publisher = "Supreme Court of Nigeria",
            name = "Supreme Court of Nigeria",
            urls = listOf("https://supremecourt.gov.ng/judgment/passed"),
            coverage = "Official site metadata lists judgments, cause lists, and court rules; full dynamic page could not be parsed without JS.",
            formatAndAccess = "JavaScript web application (needs manual browser inspection).",
            reuseStatus = "unknown",
            reuseNotes = "Terms not seen; must be checked manually in a real browser.",
            biggestCaveat = "Page content and terms could not be read automatically.",
            retrievedDate = "2026-12-20",
            verificationState = "Metadata only; terms unknown"
        )
    )

    val KEY_DECISIONS: List<DecisionItem> = listOf(
        DecisionItem("D-001", "Working product name: The Citizen’s Handbook", "DECIDED", "§1 Identity", "Practical open-source public-interest Nigerian civic-rights resource."),
        DecisionItem("D-006", "Urgent answer must come first", "DECIDED", "§2 UX", "Direct legal position and safe steps appear before qualifications."),
        DecisionItem("D-010", "Never invent Nigerian law", "DECIDED", "§2 UX", "No fabricated sections, cases, warrants, duties, or legal tests."),
        DecisionItem("D-011", "No foreign legal standards as Nigerian law", "DECIDED", "§2 UX", "Reject terms like US probable cause or Miranda as governing Nigerian rules."),
        DecisionItem("D-014", "Never encourage physical resistance or escalation", "DECIDED", "§2 UX", "Calm, concise wording; immediate personal safety comes first."),
        DecisionItem("D-018", "No compulsory registration or network access", "DECIDED", "§2 UX", "Essential rights tools stay free and offline-first."),
        DecisionItem("D-047–051", "Rights Recorder preserves originals + SHA-256 limits", "DECIDED", "§6 Evidence", "Never modify originals; do not claim a hash guarantees truth or admissibility."),
        DecisionItem("D-083", "Apache-2.0 for code, CC BY 4.0 for project content", "DECIDED", "§14 Governance", "Third-party legal texts are not relicensed; redistribution review is T-012."),
        DecisionItem("D-085", "Target mobile framework: Flutter (Dart)", "DECIDED", "§11 Tech", "Owner target for mobile app; this build is a native Android APK port preserving all features offline."),
        DecisionItem("D-086", "Development vs production release channels", "DECIDED", "§14 Governance", "Development may hold unverified content (labelled); production requires qualified human approval for every record."),
        DecisionItem("D-087", "JSON Schema (Draft 2020-12) legal-data contracts", "PROPOSED", "§14 Governance", "Schema files live in legal-data/schema/; Dart validator in tools/legal_data_validator/.")
    )

    val TASK_REGISTRY: List<TaskItem> = listOf(
        TaskItem("T-000", "Agent governance setup (AGENTS.md, hooks, logs)", "In Review", "Owner review pending", "D-079–D-082 recorded."),
        TaskItem("T-002", "Create the legal research register", "In Review", "Claude", "RQ-001 to RQ-010 seeded, all unresearched."),
        TaskItem("T-003", "Design legal source and case-law schemas", "In Review", "Claude", "9 Draft 2020-12 schemas + 10 valid / 10 invalid fixtures."),
        TaskItem("T-004", "Survey primary-source repositories", "In Review", "Claude", "4 sources surveyed; reuse rights feed T-012."),
        TaskItem("T-005", "Recruit initial legal reviewers", "Backlog", "Owner", "Human task."),
        TaskItem("T-006", "Build small verified police-encounter corpus", "Backlog", "Unassigned", "Depends on T-003, T-004, T-005."),
        TaskItem("T-007", "Prototype local retrieval before LLM selection", "Backlog", "Unassigned", "Lexical retrieval prototype implemented locally in app."),
        TaskItem("T-009", "Prototype Emergency Mode", "Backlog", "Unassigned", "Format-illustration prototype ready; awaits legally reviewed content."),
        TaskItem("T-011", "Prepare public repository & CI", "In Review", "Owner review pending", "Licence added (D-083); CI passes."),
        TaskItem("T-012", "Legal review of licensing & redistribution rights", "Backlog", "Owner", "Must precede redistributing third-party statutes/judgments/media.")
    )

    val INITIAL_QUICK_CARDS: List<QuickRightsCard> = listOf(
        QuickRightsCard(
            id = "card-distinguish-actions",
            topic = "Distinguish Legal Actions",
            shortPosition = "A request, stop, physical search, seizure, examining phone contents, compelled unlocking, arrest, and detention are distinct actions — do not assume one automatically authorises another.",
            sourceLabel = "Principle D-012 / project-bible.md §0.1",
            jurisdiction = "NG",
            lastVerified = "Unverified (Dev build)",
            qualification = "This is a navigation principle, not a substitute for reviewed Nigerian statutory sections.",
            saved = true,
            reviewStatus = "needs_legal_review"
        ),
        QuickRightsCard(
            id = "card-agency-limits",
            topic = "Agencies Have Different Powers",
            shortPosition = "Never assume Police, FRSC, VIO, Customs, Immigration, DSS, and Correctional Service share identical powers or state rules.",
            sourceLabel = "Principle D-024 / D-027 / project-bible.md §11",
            jurisdiction = "NG",
            lastVerified = "Unverified (Dev build)",
            qualification = "State-level rules (e.g. VIO) must be checked specifically for your state code (NG-XX).",
            saved = true,
            reviewStatus = "needs_source_verification"
        ),
        QuickRightsCard(
            id = "card-hash-limits",
            topic = "What a File Hash Proves",
            shortPosition = "A SHA-256 hash shows whether a recording file changed after hashing. It does NOT guarantee truth, completeness, or automatic court admissibility.",
            sourceLabel = "Decision D-051 / project-bible.md §12.3",
            jurisdiction = "NG",
            lastVerified = "Unverified (Dev build)",
            qualification = "Evidence-law admissibility requirements remain tracked under RQ-008.",
            saved = true,
            reviewStatus = "needs_legal_review"
        ),
        QuickRightsCard(
            id = "card-safety-first",
            topic = "Safety Before Asserting Rights",
            shortPosition = "Calm, concise communication reduces risk. Never physically resist, threaten, or endanger yourself to keep recording.",
            sourceLabel = "Decision D-014 / D-052 / project-bible.md §5.4",
            jurisdiction = "NG",
            lastVerified = "Project safety rule (non-legal)",
            qualification = "General personal-safety guidance; seek qualified legal advice after any incident.",
            saved = false,
            reviewStatus = "reviewed"
        )
    )

    val PRACTICE_SCENARIOS: List<PracticeScenario> = listOf(
        PracticeScenario(
            id = "scen-phone-stop",
            title = "Phone Access Request at a Checkpoint",
            agencyId = "npf",
            situation = "During a routine evening stop, an officer asks you to hand over your unlocked phone to check your messages and gallery.",
            prompt = "Which response best aligns with calm, non-escalatory rights literacy? (Development simulation — unverified legal content.)",
            choices = listOf(
                PracticeChoice("c1", "Shout that you know your Miranda rights and refuse to move.", "unsafe", "Avoid this. First, \"Miranda rights\" is a US legal concept — never import foreign law into Nigeria (D-011). Second, shouting escalates tension and raises safety risk (D-014)."),
                PracticeChoice("c2", "Ask calmly for the legal basis, clarify if the device is being seized, and state you do not consent to a voluntary search.", "recommended", "Calmly separates a voluntary request from statutory search or seizure power without escalating physically. Exact Nigerian legal rules remain pending qualified review (RQ-001, RQ-002).", "I do not consent to a voluntary search of my phone. Please identify the legal authority for this request."),
                PracticeChoice("c3", "Grab your phone away and attempt to walk off quickly.", "unsafe", "Physical resistance or attempting to flee puts your immediate safety at risk. Project guidance never advises physical resistance.")
            ),
            legalPositionNote = "FORMAT ILLUSTRATION ONLY (project-bible.md §7.3). Specific Nigerian rules on compelled unlocking and device seizure are tracked in RQ-001 and RQ-002 (unresearched).",
            safeNextSteps = listOf("Prioritise personal safety over arguing roadside.", "Document time, location, and factual notes afterwards in Rights Recorder.", "Review verified referral bodies in Get Help if needed."),
            researchRefs = listOf("RQ-001", "RQ-002", "RQ-004"),
            reviewStatus = "needs_legal_review"
        ),
        PracticeScenario(
            id = "scen-vio-state",
            title = "Vehicle Inspection in an Unspecified State",
            agencyId = "vio",
            situation = "A vehicle inspection officer stops your car and cites an inspection rule you previously heard about in a different Nigerian state.",
            prompt = "How should you evaluate what rule applies?",
            choices = listOf(
                PracticeChoice("c1", "Assume rules from another Nigerian state automatically apply nationwide.", "caution", "Not reliable. State vehicle-inspection bodies operate under state-level laws (NG-XX). Rules differ across states (D-027, RQ-009)."),
                PracticeChoice("c2", "Ask politely which specific state regulation or notice applies and record details safely later.", "recommended", "Jurisdiction matters. Asking for the exact state rule or written notice keeps the interaction calm and gives a lawyer accurate facts to check.", "Good day. Could you please let me know the specific state inspection requirement or written notice for this stop?")
            ),
            legalPositionNote = "Unverified simulation. State-by-state VIO differences are tracked under RQ-009.",
            safeNextSteps = listOf("Pull over safely clear of moving traffic.", "Ask for official documentation for any claimed violation."),
            researchRefs = listOf("RQ-003", "RQ-009"),
            reviewStatus = "unprocessed"
        ),
        PracticeScenario(
            id = "scen-recording-tense",
            title = "Tensions Rise While Recording",
            agencyId = "npf",
            situation = "You start recording an encounter in public, and the situation suddenly becomes tense and unsafe around you.",
            prompt = "What takes priority?",
            choices = listOf(
                PracticeChoice("c1", "Keep holding the phone up closer to capture a better angle.", "unsafe", "Do not risk physical harm to capture footage (D-052). Personal safety always comes before recording."),
                PracticeChoice("c2", "Lower or stow the phone, step back if safe, and write factual notes afterwards.", "recommended", "Personal safety is the highest priority. You can create a separate factual incident note in Rights Recorder once safe.", "I am stepping back to keep everyone safe.")
            ),
            legalPositionNote = "Safety principle (D-052). Specific Nigerian law on recording public officers and digital admissibility is tracked in RQ-007 and RQ-008.",
            safeNextSteps = listOf("Leave the scene calmly when free to do so.", "Preserve any captured clip unmodified so its SHA-256 hash stays valid."),
            researchRefs = listOf("RQ-007", "RQ-008"),
            reviewStatus = "unprocessed"
        )
    )

    val INITIAL_VIDEO_CATALOG: List<VideoCatalogItem> = listOf(
        VideoCatalogItem(
            id = "vid-placeholder-rights-check",
            title = "Placeholder Slot — Official Agency Procedure Explanation",
            description = "Reserved catalogue entry showing how an official statement is labelled once source, attribution, and redistribution rights are verified (T-012). No media file bundled.",
            creator = "Pending verified source",
            sourceUrl = "",
            agencyTag = "Police (NPF)",
            topicTags = listOf("procedure", "stops"),
            jurisdiction = "NG",
            verificationStatus = "community_submitted",
            whatWasChecked = "Nothing yet — awaiting T-004/T-012 source clearance and qualified review.",
            licenceStatus = "unknown",
            contentType = "official_statement",
            addedAt = "2026-12-20"
        ),
        VideoCatalogItem(
            id = "vid-placeholder-device-literacy",
            title = "Placeholder Slot — Digital Device & Privacy Education",
            description = "Demonstrates link-only / rights-cleared metadata structure for educational videos. Publicly viewable online does NOT grant redistribution rights (§13.6).",
            creator = "Pending verified legal educator",
            sourceUrl = "",
            agencyTag = "Multi-agency",
            topicTags = listOf("phone search", "privacy"),
            jurisdiction = "NG",
            verificationStatus = "community_submitted",
            whatWasChecked = "Metadata schema slot only. Legal accuracy not checked.",
            licenceStatus = "link_only",
            contentType = "educational",
            addedAt = "2026-12-20"
        ),
        VideoCatalogItem(
            id = "vid-placeholder-disputed",
            title = "Placeholder Slot — Disputed Example Entry",
            description = "Illustrates how content flagged for outdated law or misleading commentary is visibly marked disputed so users never confuse it with verified authority (§13.3).",
            creator = "Schema demonstration slot",
            sourceUrl = "",
            agencyTag = "Multi-agency",
            topicTags = listOf("corrections", "moderation"),
            jurisdiction = "NG",
            verificationStatus = "disputed",
            whatWasChecked = "Marked disputed as an illustration of the moderation state machine.",
            licenceStatus = "not_permitted",
            contentType = "educational",
            addedAt = "2026-12-20"
        )
    )

    val HELP_ORGANISATIONS: List<HelpOrganisation> = listOf(
        HelpOrganisation(
            id = "org-nhrc",
            name = "National Human Rights Commission",
            abbreviation = "NHRC",
            mandate = "Human-rights promotion, monitoring, and complaints handling in Nigeria (named in project-bible.md §15).",
            scope = "Federal / Nigeria (NG)",
            complaintTypes = listOf("Human-rights violations", "Unlawful detention concerns", "Misconduct referrals"),
            contactStatus = "Pending verification — no phone/email/address entered until confirmed from official source (T-006).",
            officialWebsiteNote = "Confirm official website manually before submitting sensitive data.",
            requiredInfo = listOf("Date and approximate time", "State and location", "Agency involved", "Factual narrative", "Optional evidence hash manifest"),
            lastVerified = "Unverified (Dev build)"
        ),
        HelpOrganisation(
            id = "org-lac",
            name = "Legal Aid Council of Nigeria",
            abbreviation = "LACoN",
            mandate = "Public legal aid and representation referrals in Nigeria (named in project-bible.md §15).",
            scope = "Federal / Nigeria (NG)",
            complaintTypes = listOf("Legal assistance enquiries", "Indigent criminal/civil representation eligibility"),
            contactStatus = "Pending verification — official hotline and office locations to be verified before production release.",
            officialWebsiteNote = "Verify current office addresses directly through official channels.",
            requiredInfo = listOf("Nature of legal issue", "Custody/station details if urgent", "Date of arrest/incident", "Contact person details"),
            lastVerified = "Unverified (Dev build)"
        ),
        HelpOrganisation(
            id = "org-psc",
            name = "Police Service Commission",
            abbreviation = "PSC",
            mandate = "Oversight and disciplinary body relevant to Nigeria Police Force matters (named in project-bible.md §15).",
            scope = "Federal / Nigeria (NG)",
            complaintTypes = listOf("Police misconduct complaints", "Oversight referrals"),
            contactStatus = "Pending verification — contact details not hardcoded to avoid outdated or invented info.",
            officialWebsiteNote = "Verify current complaint submission method directly.",
            requiredInfo = listOf("Date, time, and location", "Factual account of incident", "Officer/unit identifiers if known", "Supporting evidence metadata"),
            lastVerified = "Unverified (Dev build)"
        ),
        HelpOrganisation(
            id = "org-npf-cru",
            name = "Police Complaint & Oversight Channels",
            abbreviation = "NPF CRU",
            mandate = "Internal police complaint channels listed for tracking in project-bible.md §15.",
            scope = "Federal / State commands",
            complaintTypes = listOf("Misconduct reports", "Extortion allegations", "Procedural complaints"),
            contactStatus = "Pending verification — active hotlines/handles must be checked and dated prior to publication.",
            officialWebsiteNote = "Always double-check official verification badges and portals before sharing personal records.",
            requiredInfo = listOf("Command / location", "Time and date", "Plain factual summary"),
            lastVerified = "Unverified (Dev build)"
        ),
        HelpOrganisation(
            id = "org-nba",
            name = "Nigerian Bar Association",
            abbreviation = "NBA",
            mandate = "Professional body of Nigerian lawyers; potential route for legal-practitioner referrals (project-bible.md §22.2).",
            scope = "National & local branches",
            complaintTypes = listOf("Lawyer referral guidance", "Human-rights branch outreach"),
            contactStatus = "Pending verification — branch contacts vary by state/city.",
            officialWebsiteNote = "Verify your local branch directory directly.",
            requiredInfo = listOf("City/state", "Summary of legal issue (no unnecessary sensitive secrets initially)"),
            lastVerified = "Unverified (Dev build)"
        )
    )
}
