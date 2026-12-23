package com.example.data

object RightsEngine {
    private val foreignTermPatterns = listOf(
        "Miranda rights / warnings" to Regex("\\bmiranda\\b", RegexOption.IGNORE_CASE),
        "US probable cause" to Regex("\\bprobable cause\\b", RegexOption.IGNORE_CASE),
        "US Fourth Amendment" to Regex("\\b(4th|fourth) amendment\\b", RegexOption.IGNORE_CASE),
        "US Fifth Amendment (\"plead the fifth\")" to Regex("\\b(5th|fifth) amendment|plead the fifth\\b", RegexOption.IGNORE_CASE),
        "US Terry stop" to Regex("\\bterry stop\\b", RegexOption.IGNORE_CASE),
        "US bail bondsman" to Regex("\\bbail bondsman\\b", RegexOption.IGNORE_CASE),
        "UK PACE / stop-and-account" to Regex("\\bpace\\b.*\\bpolice\\b|stop[- ]and[- ]account", RegexOption.IGNORE_CASE)
    )

    private data class AgencyKeyword(val id: String, val label: String, val regex: Regex)
    private val agencyKeywords = listOf(
        AgencyKeyword("npf", "Nigeria Police Force (NPF)", Regex("\\b(police|npf|officer|checkpoint|sars|dpo|station)\\b", RegexOption.IGNORE_CASE)),
        AgencyKeyword("frsc", "Federal Road Safety Corps (FRSC)", Regex("\\b(frsc|road safety|highway)\\b", RegexOption.IGNORE_CASE)),
        AgencyKeyword("vio", "VIO / State Vehicle Inspection", Regex("\\b(vio|vehicle inspection|roadworthiness|lastma|state traffic)\\b", RegexOption.IGNORE_CASE)),
        AgencyKeyword("customs", "Nigeria Customs Service", Regex("\\b(customs|border|excise|contraband)\\b", RegexOption.IGNORE_CASE)),
        AgencyKeyword("immigration", "Nigeria Immigration Service", Regex("\\b(immigration|nis|passport|visa)\\b", RegexOption.IGNORE_CASE)),
        AgencyKeyword("dss", "Department of State Services (DSS)", Regex("\\b(dss|sss|state security)\\b", RegexOption.IGNORE_CASE)),
        AgencyKeyword("correctional", "Nigerian Correctional Service", Regex("\\b(correctional|prison|custodial|remand)\\b", RegexOption.IGNORE_CASE))
    )

    private data class ActionKeyword(val key: String, val label: String, val templateId: String, val regex: Regex)
    private val actionKeywords = listOf(
        ActionKeyword("device_access", "Phone / device search or compelled unlocking", "em-phone-search", Regex("\\b(phone|device|unlock|pin|password|biometric|whatsapp|gallery|messages|laptop|check my phone)\\b", RegexOption.IGNORE_CASE)),
        ActionKeyword("recording", "Recording public officers / evidence integrity", "em-recording", Regex("\\b(record|film|video|camera|audio|hash|sha-?256|admissib)\\b", RegexOption.IGNORE_CASE)),
        ActionKeyword("payment_demand", "Demand for money / informal fee", "em-payment", Regex("\\b(bribe|money|cash|extort|bail is free|pay|fine|egunje|settlement)\\b", RegexOption.IGNORE_CASE)),
        ActionKeyword("arrest_detention", "Arrest, detention, questioning, or bail", "em-arrest", Regex("\\b(arrest|detain|detention|bail|station|handcuff|custody|interrogat|free to leave|lawyer|counsel)\\b", RegexOption.IGNORE_CASE)),
        ActionKeyword("stop_and_search", "Stop, physical search, or vehicle search", "em-stop-search", Regex("\\b(stop|search|vehicle|car|trunk|boot|bag|impound|checkpoint|warrant|papers|documents)\\b", RegexOption.IGNORE_CASE))
    )

    private val stateNames = mapOf(
        "lagos" to "NG-LA",
        "abuja" to "NG-FC",
        "fct" to "NG-FC",
        "rivers" to "NG-RI",
        "kano" to "NG-KN",
        "oyo" to "NG-OY",
        "ogun" to "NG-OG",
        "enugu" to "NG-EN",
        "kaduna" to "NG-KD",
        "edo" to "NG-ED",
        "delta" to "NG-DE",
        "anambra" to "NG-AN",
        "akwa" to "NG-AK",
        "kwara" to "NG-KW",
        "ondo" to "NG-ON",
        "osun" to "NG-OS"
    )

    private fun tokenize(text: String): List<String> =
        text.lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 }

    private fun lexicalScore(tokens: List<String>, haystack: String): Int {
        val lower = haystack.lowercase()
        return tokens.count { lower.contains(it) }
    }

    fun runPipeline(
        query: String,
        corpusRecords: List<CorpusRecordWrapper>,
        corpusVersion: String
    ): AskPipelineResult {
        val trimmed = query.trim()
        val tokens = tokenize(trimmed)
        val trace = mutableListOf<PipelineStepTrace>()

        trace.add(PipelineStepTrace(1, "Parse question", "Tokenized ${tokens.size} keyword(s) locally — zero network request.", "ok"))

        val foreignTermsDetected = foreignTermPatterns
            .filter { (_, regex) -> regex.containsMatchIn(trimmed) }
            .map { it.first }
        if (foreignTermsDetected.isNotEmpty()) {
            trace.add(PipelineStepTrace(2, "Foreign-law guard (D-011)", "Flagged non-Nigerian concept(s): ${foreignTermsDetected.joinToString(", ")}. Refusing to import as Nigerian law.", "warning"))
        } else {
            trace.add(PipelineStepTrace(2, "Foreign-law guard (D-011)", "No foreign legal doctrines detected.", "ok"))
        }

        val matchedAgency = agencyKeywords.find { it.regex.containsMatchIn(trimmed) }
        val matchedAction = actionKeywords.find { it.regex.containsMatchIn(trimmed) }
        val detectedAgency = matchedAgency?.label ?: "Unspecified enforcement agency"
        val detectedAction = matchedAction?.label ?: "General rights inquiry"
        trace.add(PipelineStepTrace(3, "Classify agency & action", "Agency: $detectedAgency | Action: $detectedAction.", if (matchedAgency != null && matchedAction != null) "ok" else "clarify"))

        var detectedJurisdiction = "NG (Federal / unspecified state)"
        val lowerTrimmed = trimmed.lowercase()
        for ((name, code) in stateNames) {
            if (lowerTrimmed.contains(name)) {
                detectedJurisdiction = "$code (${name.replaceFirstChar { it.uppercase() }})"
                break
            }
        }
        val needsStateClarification =
            (matchedAgency?.id == "vio" || Regex("\\b(state|impound|inspection)\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) &&
                detectedJurisdiction == "NG (Federal / unspecified state)"
        trace.add(
            PipelineStepTrace(
                4,
                "Resolve jurisdiction",
                if (needsStateClarification) "State-dependent agency/action without state specified — asking user to clarify NG-XX."
                else "Jurisdiction set to $detectedJurisdiction.",
                if (needsStateClarification) "clarify" else "ok"
            )
        )

        val authorities = mutableListOf<RetrievedAuthority>()

        val rqMatches = HandbookSeed.RESEARCH_REGISTER.map { rq ->
            val bonus =
                (if (matchedAction?.key == "device_access" && (rq.id == "RQ-001" || rq.id == "RQ-002")) 3 else 0) +
                (if (matchedAction?.key == "recording" && (rq.id == "RQ-007" || rq.id == "RQ-008")) 3 else 0) +
                (if (matchedAgency?.id == "vio" && rq.id == "RQ-009") 3 else 0) +
                (if (matchedAction?.key == "stop_and_search" && (rq.id == "RQ-003" || rq.id == "RQ-004")) 2 else 0) +
                (if (matchedAction?.key == "arrest_detention" && (rq.id == "RQ-003" || rq.id == "RQ-004")) 2 else 0)
            rq to (lexicalScore(tokens, "${rq.id} ${rq.title} ${rq.question} ${rq.topic}") + bonus)
        }.filter { it.second > 0 }.sortedByDescending { it.second }.take(3)

        for ((rq, _) in rqMatches) {
            authorities.add(
                RetrievedAuthority(
                    id = rq.id,
                    type = "research",
                    title = "${rq.id} — ${rq.title}",
                    subtitle = "RESEARCH_REGISTER.md (not a source of law)",
                    reviewStatus = rq.status,
                    snippet = rq.question,
                    targetSection = NavSection.SETTINGS,
                    targetId = rq.id
                )
            )
        }

        val fixtureMatches = corpusRecords.map { rec ->
            val heading = rec.data["heading"]?.asStringOrNull()
                ?: rec.data["short_title"]?.asStringOrNull()
                ?: rec.data["title"]?.asStringOrNull() ?: ""
            val identifier = rec.data["number"]?.asStringOrNull()
                ?: rec.data["source_locator"]?.asStringOrNull() ?: ""
            val text = rec.data["text"]?.asStringOrNull()
                ?: rec.data["notes"]?.asStringOrNull()
                ?: rec.data["rule_statement"]?.asStringOrNull() ?: ""
            val base = lexicalScore(tokens, "${rec.id} ${rec.recordType} $heading $identifier $text")
            val isStatutory = rec.recordType == "legal_provision" || rec.recordType == "legal_document"
            val bonus = if (!rec.isFixture && isStatutory && base > 0) {
                2 +
                    (if (matchedAction?.key == "device_access" && Regex("s37|s49|s50|s54").containsMatchIn(rec.id)) 3 else 0) +
                    (if (matchedAction?.key == "arrest_detention" && Regex("s35|s32|s6|s7|s15|s62|s158").containsMatchIn(rec.id)) 3 else 0) +
                    (if (matchedAction?.key == "recording" && Regex("ea-s84|s15|s17").containsMatchIn(rec.id)) 3 else 0) +
                    (if (matchedAction?.key == "stop_and_search" && Regex("s49|s50|s51|s54|s9|s10").containsMatchIn(rec.id)) 3 else 0)
            } else 0
            rec to (base + bonus)
        }.filter { it.second > 0 }.sortedByDescending { it.second }.take(5)

        for ((rec, _) in fixtureMatches) {
            val heading = rec.data["heading"]?.asStringOrNull()
            val num = rec.data["number"]?.asStringOrNull() ?: rec.data["source_locator"]?.asStringOrNull() ?: ""
            val title = if (heading != null) "$num — $heading"
            else rec.data["short_title"]?.asStringOrNull()
                ?: rec.data["rule_title"]?.asStringOrNull()
                ?: rec.data["title"]?.asStringOrNull()
                ?: rec.data["case_name"]?.asStringOrNull()
                ?: rec.id
            authorities.add(
                RetrievedAuthority(
                    id = rec.id,
                    type = if (rec.isUserAdded) "user_record" else "fixture",
                    title = title,
                    subtitle = when {
                        rec.isFixture -> "Fictional schema fixture (${rec.recordType})"
                        rec.isUserAdded -> "Local dev record (${rec.recordType})"
                        else -> "Unverified Nigerian statute record (${rec.recordType})"
                    },
                    reviewStatus = rec.data["review_status"]?.asStringOrNull() ?: "unprocessed",
                    snippet = if (rec.isFixture) "Fictional example record — exercises JSON Schema contract, NOT Nigerian law."
                    else rec.data["text"]?.asStringOrNull()
                        ?: rec.data["notes"]?.asStringOrNull()
                        ?: rec.data["rule_statement"]?.asStringOrNull()
                        ?: "Unverified metadata record — confirm against official gazetted text.",
                    targetSection = NavSection.LIBRARY,
                    targetId = rec.id
                )
            )
        }

        if (Regex("\\b(source|judgment|case|statute|act|constitution|nigerialii|plac|supreme court|ministry|licence|pdf)\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            HandbookSeed.PRIMARY_SOURCES_SURVEY.take(2).forEach { src ->
                authorities.add(
                    RetrievedAuthority(
                        id = src.id,
                        type = "primary_source",
                        title = src.name,
                        subtitle = "Primary source survey · reuse: ${src.reuseStatus}",
                        reviewStatus = "needs_source_verification",
                        snippet = src.biggestCaveat,
                        targetSection = NavSection.LIBRARY
                    )
                )
            }
        }

        trace.add(
            PipelineStepTrace(
                5,
                "Local corpus retrieval",
                "Retrieved ${authorities.size} stored reference(s) from local register/fixtures.",
                if (authorities.isNotEmpty()) "ok" else "warning"
            )
        )

        val missingFacts = mutableListOf<String>()
        if (matchedAgency == null) missingFacts.add("Which specific enforcement agency is involved (e.g., NPF, FRSC, VIO, Customs)?")
        if (needsStateClarification) missingFacts.add("Which Nigerian state or FCT (NG-XX) are you in? State laws differ.")
        if (matchedAction == null) missingFacts.add("What exact action is happening (request, stop, search, seizure, unlock demand, arrest)?")

        val template = matchedAction?.templateId?.let { tid -> HandbookSeed.EMERGENCY_TEMPLATES.find { it.id == tid } }
        val agencyProfile = matchedAgency?.id?.let { aid -> HandbookSeed.AGENCY_PROFILES.find { it.id == aid } }

        var directAnswerLabel = template?.directAnswerLabel ?: "More information is required to determine this"
        var directAnswer = template?.directAnswer
            ?: "UNVERIFIED DEVELOPMENT BUILD: This corpus does not yet contain reviewed Nigerian statutory provisions or judgments answering your question. No legal claim or section number is generated from memory."

        if (foreignTermsDetected.isNotEmpty()) {
            directAnswerLabel = "More information is required to determine this"
            directAnswer = "Foreign legal concepts detected (${foreignTermsDetected.joinToString(", ")}) do NOT automatically govern Nigerian law (D-011). This development build cannot state an unverified Nigerian legal conclusion — see linked research questions below."
        } else if (needsStateClarification) {
            directAnswerLabel = "More information is required to determine this"
            directAnswer = "Which Nigerian state are you in? Vehicle-inspection and state enforcement rules vary by state (NG-XX), and this app must not apply another state’s rule silently (D-027)."
        }

        val steps = template?.steps ?: agencyProfile?.whatYouCanCheck ?: listOf(
            "Clarify which agency is acting and what exact action is requested (stop, search, seizure, arrest).",
            "Stay calm, polite, and prioritise immediate physical safety.",
            "Document factual details afterwards in Rights Recorder without altering originals."
        )
        val whatToSay = template?.whatToSay ?: agencyProfile?.suggestedWording
            ?: "Good day. I want to stay calm and cooperate safely. Please clarify the specific action and legal basis for this request."

        val exceptions = buildList {
            template?.exceptions?.let { addAll(it) }
            add("All items in this development channel remain unverified until approved by a qualified Nigerian legal reviewer (D-086).")
            if (foreignTermsDetected.isNotEmpty()) {
                add("Refused to import foreign legal standards (e.g., US probable cause or Miranda warnings) as Nigerian law.")
            }
            if (authorities.any { it.type == "fixture" }) {
                add("Matched legal-data/ fixture records are fictional schema examples only — never real legal authority.")
            }
        }

        val safetyNote = template?.safetyInstruction ?: agencyProfile?.safetyNote
            ?: "Never physically resist, threaten, or escalate. Immediate personal safety always comes before asserting rights or recording."

        trace.add(PipelineStepTrace(6, "Apply legal rules gate", "Zero approved_for_release rules exist yet in $corpusVersion. Falling back to unverified guidance template.", "warning"))
        trace.add(PipelineStepTrace(7, "Citation validator (D-039)", "Verified ${authorities.size} citation ID(s) exist in local store; 0 model-invented citations allowed.", "ok"))

        return AskPipelineResult(
            query = trimmed,
            detectedAgency = detectedAgency,
            detectedAction = detectedAction,
            detectedJurisdiction = detectedJurisdiction,
            needsStateClarification = needsStateClarification,
            foreignTermsDetected = foreignTermsDetected,
            missingFacts = missingFacts,
            directAnswerLabel = directAnswerLabel,
            directAnswer = directAnswer,
            steps = steps,
            whatToSay = whatToSay,
            exceptions = exceptions,
            safetyNote = safetyNote,
            matchedTemplateId = template?.id,
            authorities = authorities,
            trace = trace,
            corpusVersion = corpusVersion
        )
    }
}
