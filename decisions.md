# The Citizen's Handbook --- Decision Register

> **Document:** `decisions.md`\
> **Purpose:** Record product, legal, technical, governance, and
> distribution decisions made during project ideation.\
> **Audience:** Founder, contributors, reviewers, maintainers, and AI
> agents.\
> **Status convention:** `DECIDED` means an explicit product direction
> was selected; `PROPOSED` means a recommended direction that still
> requires founder confirmation or implementation research; `OPEN` means
> unresolved.

## 1. Product identity and mission

  -----------------------------------------------------------------------
  ID                Decision          Status            Rationale
  ----------------- ----------------- ----------------- -----------------
  D-001             Use **The         DECIDED           Preferred over
                    Citizen's                           Civic Shield and
                    Handbook** as the                   My Rights;
                    working product                     communicates a
                    name.                               practical public
                                                        resource.

  D-002             Use the working   PROPOSED          Summarises the
                    tagline **Know                      product promise.
                    your rights.                        
                    Understand the                      
                    law. Protect                        
                    yourself.**                         

  D-003             Position the      DECIDED           The founder
                    project as an                       prefers a
                    open-source                         public-interest
                    Nigerian                            project rather
                    civic-rights and                    than a
                    legal-literacy                      conventional
                    resource.                           commercial app.

  D-004             Keep the project  DECIDED           Independence is
                    independent of                      necessary for
                    government and                      credibility and
                    political                           the ability to
                    parties, even if                    explain the law
                    institutions                        accurately.
                    later partner                       
                    with it.                            

  D-005             The central       DECIDED           This captures the
                    promise is that                     product's
                    people should not                   purpose.
                    need to be                          
                    lawyers to                          
                    understand their                    
                    rights.                             
  -----------------------------------------------------------------------

## 2. User experience and AI response behaviour

  ------------------------------------------------------------------------
  ID                Decision          Status            Rationale
  ----------------- ----------------- ----------------- ------------------
  D-006             The urgent answer DECIDED           A person under
                    must come first.                    pressure cannot be
                                                        expected to read a
                                                        long disclaimer
                                                        before receiving
                                                        useful
                                                        information.

  D-007             Use a concise,    DECIDED           The user needs an
                    actionable                          immediate legal
                    emergency                           position and
                    response format.                    practical next
                                                        steps.

  D-008             Put detailed      DECIDED           Preserves legal
                    qualifications,                     accuracy without
                    exceptions, and                     overwhelming the
                    extended                            urgent interface.
                    explanations                        
                    after the                           
                    immediate answer,                   
                    expandable by the                   
                    user.                               

  D-009             Do not dilute a   DECIDED           The assistant
                    clear legal                         should state what
                    protection with                     verified law
                    unnecessary                         establishes
                    neutrality or                       plainly.
                    generic hedging.                    

  D-010             Never invent a    DECIDED           Accuracy is more
                    legal protection,                   important than
                    prohibition,                        appearing
                    legal test,                         forceful.
                    warrant                             
                    requirement,                        
                    disclosure duty,                    
                    statutory                           
                    section, or                         
                    judgment.                           

  D-011             Do not import     DECIDED           The applicable
                    foreign legal                       Nigerian legal
                    concepts such as                    test must be
                    US probable cause                   identified from
                    as if they                          Nigerian
                    automatically                       authority.
                    govern Nigerian                     
                    law.                                

  D-012             Distinguish a     DECIDED           These acts can
                    request, stop,                      have different
                    search, seizure,                    legal bases and
                    examination of                      safeguards.
                    contents,                           
                    compelled                           
                    unlocking,                          
                    arrest, and                         
                    detention.                          

  D-013             Provide suggested DECIDED           Gives the user
                    wording the user                    concise, practical
                    can say to an                       language.
                    officer.                            

  D-014             Never encourage   DECIDED           Immediate personal
                    physical                            safety remains
                    resistance,                         important.
                    threats,                            
                    provocation, or                     
                    avoidable                           
                    escalation.                         

  D-015             The AI is an      DECIDED           Legal authority
                    information and                     must remain
                    guidance tool,                      traceable to
                    not a lawyer,                       actual sources.
                    court, or source                    
                    of law.                             

  D-016             Introduce a       DECIDED           Optimises the
                    dedicated                           product for tense,
                    Emergency Mode.                     time-constrained
                                                        encounters.

  D-017             Emergency Mode    DECIDED           Accessibility and
                    should use large                    speed are core
                    text, minimal                       requirements.
                    scrolling, voice                    
                    features where                      
                    available, and                      
                    one-screen                          
                    answers where                       
                    possible.                           

  D-018             No compulsory     DECIDED           Users must be able
                    registration or                     to access
                    network                             essential
                    connection for                      information
                    core rights                         immediately.
                    information.                        
  ------------------------------------------------------------------------

## 3. Legal knowledge and coverage

  --------------------------------------------------------------------------
  ID                Decision             Status            Rationale
  ----------------- -------------------- ----------------- -----------------
  D-019             The Constitution is  DECIDED           Agency powers and
                    foundational but not                   procedures are
                    the only legal                         often established
                    source.                                by other
                                                           legislation and
                                                           case law.

  D-020             Include federal      DECIDED           Answers must
                    legislation,                           reflect the law
                    applicable state                       applicable to the
                    legislation,                           specific agency
                    regulations, rules,                    and location.
                    and relevant                           
                    official                               
                    instruments.                           

  D-021             Include actual       DECIDED           Statutory text
                    Nigerian court                         alone may not
                    judgments as a core                    resolve how a
                    knowledge source.                      provision has
                                                           been interpreted
                                                           or applied.

  D-022             Distinguish binding  DECIDED           Court hierarchy,
                    precedent from                         jurisdiction, and
                    persuasive                             subsequent case
                    decisions.                             history matter.

  D-023             Track whether        DECIDED           Prevents reliance
                    judgments have been                    on outdated or
                    appealed,                              altered legal
                    overturned,                            authority.
                    distinguished,                         
                    followed, or                           
                    otherwise treated                      
                    later.                                 

  D-024             Organise legal       DECIDED           Users ask
                    knowledge by agency,                   practical
                    power, action, legal                   questions about
                    authority, and                         actions and
                    jurisdiction---not                     institutions.
                    just by                                
                    constitutional                         
                    chapter.                               

  D-025             Begin practical      DECIDED           Focused initial
                    coverage with police                   scope without
                    encounters while                       limiting future
                    designing the data                     expansion.
                    model for multiple                     
                    enforcement                            
                    agencies.                              

  D-026             Include Nigeria      DECIDED           The problem
                    Police Force, FRSC,                    extends beyond
                    VIO/state vehicle                      police
                    inspection bodies,                     interactions.
                    Customs,                               
                    Immigration, DSS,                      
                    Correctional                           
                    Service, and other                     
                    relevant enforcement                   
                    bodies over time.                      

  D-027             Treat federal and    DECIDED           Some powers and
                    state jurisdiction                     procedures differ
                    as explicit data.                      by state.

  D-028             Every definitive     DECIDED           Users and
                    legal claim must be                    reviewers must be
                    traceable to source                    able to verify
                    material.                              the answer.

  D-029             If the source        DECIDED           Uncertainty must
                    material cannot                        not be concealed
                    establish an answer,                   or replaced with
                    the system must say                    invention.
                    what is unknown or                     
                    unresolved.                            
  --------------------------------------------------------------------------

## 4. Court-case system

  -----------------------------------------------------------------------
  ID                Decision          Status            Rationale
  ----------------- ----------------- ----------------- -----------------
  D-030             Build a           DECIDED           Court decisions
                    structured                          are a first-class
                    Nigerian case-law                   source.
                    database.                           

  D-031             Store case name,  DECIDED           Enables reliable
                    court,                              retrieval and
                    suit/appeal                         legal review.
                    number, date,                       
                    issues, decision,                   
                    legal principle,                    
                    relevant                            
                    statutes, source,                   
                    and subsequent                      
                    history.                            

  D-032             Add a Similar     DECIDED           Users should see
                    Cases feature.                      judgments
                                                        relating to their
                                                        scenario.

  D-033             Show a simplified DECIDED           Makes case law
                    explanation                         accessible
                    alongside the                       without hiding
                    original                            the primary
                    judgment.                           source.

  D-034             Do not treat a    DECIDED           The original
                    case summary as a                   decision remains
                    substitute for                      the authoritative
                    the judgment.                       record.
  -----------------------------------------------------------------------

## 5. Offline architecture and distribution

  -----------------------------------------------------------------------------
  ID                Decision               Status            Rationale
  ----------------- ---------------------- ----------------- ------------------
  D-035             Offline-first          DECIDED           Encounters may
                    operation is a core                      happen without
                    requirement, not a                       network coverage;
                    premium feature.                         access should not
                                                             depend on data or
                                                             recurring AI fees.

  D-036             Package a quantized    DECIDED           Enables on-device
                    local language model                     question
                    with the application                     understanding and
                    or a downloadable                        explanation.
                    model pack.                              

  D-037             The legal corpus, not  DECIDED           Prevents
                    the model's training                     unsupported model
                    memory, is the                           recollection from
                    authority.                               becoming legal
                                                             advice.

  D-038             Use local              DECIDED           Combines
                    retrieval/search and a                   natural-language
                    deterministic legal                      access with
                    rules layer where                        explicit, testable
                    appropriate.                             legal conditions.

  D-039             Do not allow the model DECIDED           Citations must be
                    to invent citations.                     selected from
                                                             stored source
                                                             records.

  D-040             Keep the model, legal  DECIDED           Avoids
                    corpus, index, and                       redownloading
                    media independently                      large packages for
                    updateable.                              small updates.

  D-041             Show legal corpus      DECIDED           Users need to know
                    version and                              whether their
                    last-verified/update                     offline
                    date.                                    information may be
                                                             stale.

  D-042             Support a complete     DECIDED           Accommodates
                    offline package and                      different device
                    optional modular                         storage and
                    knowledge packs.                         bandwidth
                                                             constraints.

  D-043             Support public         DECIDED           The project should
                    downloadable releases,                   be usable by
                    including a standard                     people who do not
                    Android app and                          use developer
                    complete offline                         platforms.
                    distribution.                            

  D-044             Core rights            DECIDED           Basic legal
                    information must                         literacy is a
                    remain free and must                     public-interest
                    not require AI credits                   function.
                    or a subscription.                       

  D-045             Android-first is the   PROPOSED          The initial target
                    initial platform                         is practical
                    direction.                               mobile access in
                                                             Nigeria; other
                                                             platforms can
                                                             follow.
  -----------------------------------------------------------------------------

## 6. Recording and evidence

  -----------------------------------------------------------------------
  ID                Decision          Status            Rationale
  ----------------- ----------------- ----------------- -----------------
  D-046             Build a Rights    DECIDED           Recording and
                    Recorder feature.                   documenting
                                                        encounters can
                                                        help preserve
                                                        information and
                                                        potential
                                                        evidence.

  D-047             Preserve original DECIDED           Protects
                    recordings and do                   evidentiary
                    not modify them.                    integrity.

  D-048             Generate          DECIDED           Helps demonstrate
                    cryptographic                       whether a file
                    hashes and                          changed after
                    maintain an                         hashing.
                    export/transfer                     
                    history.                            

  D-049             Use date/time     DECIDED           Supports incident
                    metadata and                        documentation
                    optional location                   while respecting
                    metadata with                       privacy.
                    clear controls.                     

  D-050             Support local     DECIDED           The feature must
                    preservation and                    work offline and
                    optional secure                     must not require
                    backup.                             cloud upload.

  D-051             Do not claim that DECIDED           A hash has a
                    a hash proves                       narrower
                    truth,                              technical
                    authenticity at                     meaning.
                    capture,                            
                    completeness, or                    
                    automatic court                     
                    admissibility.                      

  D-052             Do not encourage  DECIDED           Recording is
                    users to risk                       secondary to
                    their safety to                     immediate safety.
                    record.                             

  D-053             Generate a        DECIDED           Keeps user
                    separate incident                   narrative
                    report rather                       separate from
                    than altering the                   original
                    original media.                     evidence.
  -----------------------------------------------------------------------

## 7. Video library and community content

  ----------------------------------------------------------------------------
  ID                Decision               Status            Rationale
  ----------------- ---------------------- ----------------- -----------------
  D-054             Build a video          DECIDED           Official
                    education library.                       explanations and
                                                             accessible
                                                             educational
                                                             material can
                                                             reinforce legal
                                                             information.

  D-055             Surface relevant       DECIDED           A question about
                    videos contextually in                   a topic can show
                    answers.                                 a related
                                                             official or
                                                             reviewed
                                                             explanation.

  D-056             Permit community       DECIDED           Community
                    submissions subject to                   participation can
                    moderation and                           expand the
                    verification.                            library.

  D-057             Distinguish official,  DECIDED           Prevents
                    verified, reviewed,                      unverified
                    community-submitted,                     material from
                    and disputed content.                    appearing
                                                             authoritative.

  D-058             Treat incident footage DECIDED           Incident footage
                    differently from                         raises additional
                    educational clips.                       privacy, safety,
                                                             defamation, and
                                                             evidence
                                                             concerns.

  D-059             Verify source,         DECIDED           Public
                    context, attribution,                    accessibility
                    permissions, and                         does not
                    redistribution rights                    automatically
                    before publication.                      grant
                                                             redistribution
                                                             rights.
  ----------------------------------------------------------------------------

## 8. Learning and preparation

  -------------------------------------------------------------------------
  ID                Decision            Status            Rationale
  ----------------- ------------------- ----------------- -----------------
  D-060             Add Rights Practice DECIDED           Users can learn
                    scenario                              before an
                    simulations.                          encounter occurs.

  D-061             Add Quick Rights    DECIDED           Helps users
                    Cards for saved                       prepare and
                    provisions and                        recall common
                    short explanations.                   legal
                                                          protections.

  D-062             Support             DECIDED           The product
                    pre-encounter,                        should support
                    during-encounter,                     the complete user
                    and post-encounter                    journey.
                    workflows.                            
  -------------------------------------------------------------------------

## 9. Community, governance, and open source

  -----------------------------------------------------------------------
  ID                Decision          Status            Rationale
  ----------------- ----------------- ----------------- -----------------
  D-063             Use GitHub as the PROPOSED          Familiar
                    proposed central                    collaboration,
                    code and                            issue tracking,
                    contribution                        version control,
                    platform.                           and public
                                                        releases.

  D-064             Invite volunteer  DECIDED           The project
                    lawyers,                            benefits from
                    researchers,                        multiple
                    developers, AI                      disciplines.
                    specialists,                        
                    security                            
                    researchers,                        
                    translators,                        
                    activists, and                      
                    civic educators.                    

  D-065             Require qualified DECIDED           Open contribution
                    legal review for                    does not mean
                    legal conclusions                   unreviewed legal
                    and important                       claims can be
                    legal updates.                      published.

  D-066             Maintain a        DECIDED           Supports
                    transparent legal                   accountability
                    correction and                      and traceability.
                    approval process.                   

  D-067             Version legal     DECIDED           Allows
                    data and preserve                   contributors and
                    review history.                     users to audit
                                                        changes.

  D-068             Check             DECIDED           Different
                    redistribution                      materials can
                    rights separately                   have different
                    for code, legal                     licences and
                    documents, and                      restrictions.
                    videos.                             

  D-069             Do not let AI     DECIDED           Legal
                    output or                           interpretation
                    community votes                     requires
                    independently                       source-based and
                    determine the                       appropriately
                    law.                                qualified review.
  -----------------------------------------------------------------------

## 10. Public awareness and institutional adoption

  ---------------------------------------------------------------------------
  ID                Decision              Status            Rationale
  ----------------- --------------------- ----------------- -----------------
  D-070             Prioritise organic    DECIDED           Trusted educators
                    public-interest                         and practical
                    distribution over                       demonstrations
                    paid advertising as                     can build
                    the core awareness                      credibility.
                    strategy.                               

  D-071             Approach legal        DECIDED           These groups can
                    professionals,                          contribute
                    activists, public                       expertise and
                    educators,                              reach relevant
                    universities, driver                    users.
                    groups, and community                   
                    organisations.                          

  D-072             Invite public figures DECIDED           Aligns outreach
                    to distribute a                         with the
                    public resource                         project's
                    rather than treating                    public-interest
                    them merely as                          identity.
                    advertisers.                            

  D-073             Seek institutional    DECIDED           A functioning,
                    recognition after a                     independently
                    working product and                     reviewed product
                    legal review process                    is a stronger
                    exist.                                  basis for
                                                            adoption.

  D-074             Consider NHRC, Legal  DECIDED           These
                    Aid Council, NBA,                       institutions may
                    Ministry of Police                      provide review,
                    Affairs, Police                         partnership,
                    Service Commission,                     adoption, or
                    Nigeria Police                          policy routes.
                    leadership, state                       
                    governments, and                        
                    relevant legislative                    
                    bodies.                                 

  D-075             Pursue a staged       PROPOSED          A measured pilot
                    pilot, potentially                      can produce
                    beginning at state                      evidence of
                    level, before seeking                   usefulness and
                    nationwide adoption.                    operational
                                                            feasibility.

  D-076             Distinguish           DECIDED           They have
                    endorsement,                            different legal
                    operational                             effects.
                    guidance/directive,                     
                    and legislation.                        

  D-077             Do not claim that an  DECIDED           Legal protections
                    endorsement makes the                   require a valid
                    app a source of law                     legal basis.
                    or automatically                        
                    creates an offence                      
                    for obstructing its                     
                    use.                                    

  D-078             Explore appropriate   PROPOSED          Matches the
                    formal guidance that                    founder's
                    permits citizens to                     adoption ambition
                    consult legal                           while recognising
                    information during                      lawful
                    encounters, subject                     constraints.
                    to legitimate safety                    
                    and operational                         
                    limits.                                 
  ---------------------------------------------------------------------------

## 11. Recommended initial technical direction

These are working technology preferences, not irreversible commitments.

  -----------------------------------------------------------------------
  Area                    Working direction       Status
  ----------------------- ----------------------- -----------------------
  Mobile                  Flutter                 DECIDED (D-085)

  Backend for optional    Python / FastAPI        PROPOSED
  online services                                 

  Structured data         PostgreSQL              PROPOSED

  Local retrieval         Full-text search plus   PROPOSED
                          vector retrieval where  
                          useful                  

  On-device model         Quantized small         OPEN
                          language model,         
                          selected after device   
                          benchmarking            

  Local database          SQLite or another       PROPOSED
                          embedded database       
                          suitable for mobile     

  Authentication          Not required for core   DECIDED
                          offline features;       
                          optional for            
                          sync/community          
                          functions               

  Evidence storage        Private local storage,  DECIDED
                          optional encrypted      
                          remote backup           

  Video delivery          Downloadable,           DECIDED
                          rights-cleared media;   
                          online streaming        
                          optional                

  Legal integrity         Versioned source        DECIDED
                          records, hashes,        
                          provenance, review      
                          metadata                
  -----------------------------------------------------------------------

## 12. Open decisions and research questions

These are intentionally unresolved. AI agents must not silently convert
them into decisions.

### Legal research

-   What exact Nigerian legal rules govern compelled unlocking of a
    phone?
-   Under what circumstances can an officer seize a device, search its
    contents, or compel access?
-   What legal standards apply to each agency's search, arrest,
    detention, and seizure powers?
-   What must an officer disclose to a person during a stop, search,
    arrest, or investigation?
-   Which official and primary sources can provide reliable, complete
    judgments?
-   What is the current legal status and subsequent history of every
    proposed case?
-   What legal requirements apply to recording public officers in
    different circumstances?
-   What evidence-law requirements apply to digital recordings and
    exported evidence packages?
-   What state-by-state differences apply to VIO and other state
    enforcement bodies?
-   What disclaimers, professional boundaries, and liability
    arrangements should the project adopt?

### Technical research

-   Which local model offers acceptable Nigerian legal question
    performance on typical Android devices?
-   What is the minimum supported RAM, storage, and Android version?
-   Should the model ship in the initial installer or be a separately
    downloadable pack?
-   Which embedding model and retrieval method work offline?
-   How should the rules engine represent legal conditions, exceptions,
    jurisdiction, and effective dates?
-   How should source documents be updated and cryptographically
    verified?
-   What encrypted backup architecture is appropriate?
-   How should emergency recording behave across Android versions and
    device restrictions?
-   How can a complete offline package be shared safely between devices?

### Governance and public adoption

-   Which legal entity or stewardship structure should hold the project?
-   Which open-source licence should apply to the code? *Decided:
    Apache-2.0 (D-083).*
-   Which data and content licences are suitable for the legal corpus
    and media? *Partly decided (D-083): CC BY 4.0 for project-written
    content, and third-party legal documents are not relicensed. Whether
    and how legal data and media may be redistributed is still open
    (T-012).*
-   Who can approve legal database releases?
-   What volunteer verification and conflict-of-interest rules are
    required?
-   Which state is suitable for a pilot, based on partners and
    implementation feasibility?
-   What formal institutional instrument would be appropriate for police
    recognition?
-   What public-interest funding or grant opportunities are available?

## 13. Change-control rule

When a new decision is made:

1.  Give it a new decision ID.
2.  Record the date and decision owner.
3.  State the decision and rationale.
4.  Identify affected documents and components.
5.  Mark any superseded decision as superseded; do not silently delete
    it.
6.  Update `project-bible.md` and relevant specifications.
7.  Keep legal facts distinct from product preferences.

An AI agent must ask before making a founder-level product decision
where the documents show `OPEN` or `PROPOSED`, unless it is making a
clearly labelled, reversible implementation recommendation.

## 14. Repository and agent governance

Recorded 2026-12-20. Decision owner: founder. Affected documents: `AGENTS.md`, `Master prompt.md` (§21–22), `project-bible.md` (§0.2, §20), `.githooks/`, `.claude/settings.json`, `LICENSING.md`, `LICENSE`, `LICENSE-CONTENT`.

  ------------------------------------------------------------------------------
  ID                Decision                Status            Rationale
  ----------------- ----------------------- ----------------- ------------------
  D-079             Every AI agent and      DECIDED           Lets any model
                    contributor starts from                   work from the same
                    `AGENTS.md`. Tool-                        rules without
                    specific files (such as                   relying on chat
                    `CLAUDE.md`,                              history, and
                    `GEMINI.md`) only point                   avoids rules
                    to it.                                    drifting between
                                                              files.

  D-080             All commits and pushes  DECIDED           The founder wants
                    are made under the                        the repository's
                    project owner's                           history to show
                    identity. No model or                     the owner as the
                    agent is credited as                      author. Enforced
                    co-author, and no                         by `commit-msg`
                    "generated by"                            and `pre-push`
                    attribution is added to                   hooks and by
                    commits, pull requests,                   Claude Code
                    or other repository                       settings.
                    text.

  D-081             Agents work on task     DECIDED           Keeps `main`
                    branches                                  protected and
                    (`task/<ID>-<slug>`),                     keeps the owner in
                    push only when the                        control of
                    owner explicitly asks,                    publication.
                    never force-push, and                     Requires founder
                    do not merge their own                    confirmation.
                    work.                                     

  D-082             Keep the existing        PROPOSED          Matches the
                    lowercase naming for                      existing files.
                    project documents                         `Master prompt.md`
                    (`project-bible.md`,                      suggests
                    `decisions.md`,                           UPPER_SNAKE names;
                    `task-registry.md`,                       the founder
                    `handover.md`,                            should confirm
                    `changelog.md`). Use                      which convention
                    conventional uppercase                    to keep.
                    only for well-known                       
                    root files such as                        
                    `AGENTS.md`.                              

  D-083             Licence the project     DECIDED           The owner asked
                    openly: source code                       for an open-source
                    under Apache-2.0                          licence on
                    (`LICENSE`);                              2026-12-20. The
                    project-written                           agent selected
                    documentation and                         these licences
                    content under CC BY 4.0                   under that
                    (`LICENSE-CONTENT`).                      instruction, so
                    Third-party legal                         the owner may
                    documents are not                         change them.
                    relicensed. Media and                     Apache-2.0 adds a
                    model weights are                         patent grant; CC
                    decided per item.                         BY 4.0 allows wide
                    Details in                                reuse with credit.
                    `LICENSING.md`.                           A lawyer should
                                                              review the scheme
                                                              and redistribution
                                                              rights (T-012).

  D-084             Standing approval:      DECIDED           Owner instruction,
                    agents may commit to                      2026-12-20. Keeps
                    `main` and push to                        the public
                    `origin/main` once work                   repository
                    is complete and                           accurate without a
                    verified, then confirm                    request for every
                    CI. Agents keep                           push, and keeps
                    GitHub-facing documents                   destructive
                    (`README.md`,                             actions off
                    `CONTRIBUTING.md`,                        limits. See
                    `CODE_OF_CONDUCT.md`,                     `AGENTS.md` §5.2
                    `SECURITY.md`,                            and §5.3.
                    `LICENSING.md`,
                    `.github/`) current.
                    Force-pushes and
                    changes to settings,
                    tags, or other branches
                    stay forbidden.
                    Replaces the branch and
                    push-on-request parts
                    of D-081.

  D-085             The mobile app is built DECIDED           Owner instruction,
                    in Flutter (Dart).                        2026-12-20. One
                    Project tooling that                      toolchain for
                    runs beside the app,                      contributors.
                    such as data                              Supersedes the
                    validators, should also                   Flutter row's
                    be written in Dart                        `PROPOSED` status
                    where practical.                          in §11. Other §11
                                                              rows are
                                                              unchanged.

  D-086             Development proceeds    DECIDED           Owner instruction,
                    before legal review.                      2026-12-20: build
                    All legal content stays                   first; the public
                    `unverified` and                          repository invites
                    labelled as such until                    contributors and
                    a qualified reviewer                      reviewers. Keeps
                    approves it. Content                      the bible's rule
                    releases have two                         that no unreviewed
                    channels: `development`                   legal claim is
                    (may contain unverified                   production-ready.
                    content, never
                    presented as reliable)
                    and `production` (every
                    item reviewed and
                    approved). No
                    production release
                    without reviewer
                    approval.

  D-087             Legal-data contracts    PROPOSED          Language-neutral,
                    are JSON Schema (draft                    so it does not
                    2020-12) files in                         bind the storage
                    `legal-data/schema/`,                     or backend choice,
                    validated by a Dart                       and the Flutter
                    tool in                                   app can consume
                    `tools/legal_data_validator/`.                   it. Reversible.
                    Records carry                             The owner should
                    `schema_version` and                      confirm.
                    `record_type`. Storage
                    (for example SQLite) is
                    not decided by this.
  ------------------------------------------------------------------------------

**Owner confirmations, 2026-12-20.** The founder confirmed the licence choice in D-083 (Apache-2.0 for code, CC BY 4.0 for content) and the legal-review step (T-012). The founder approved D-081. Where D-081 and D-084 differ (task branches and pushing only on request), D-084 prevails, as it states. D-082 (file naming) is still `PROPOSED`.
