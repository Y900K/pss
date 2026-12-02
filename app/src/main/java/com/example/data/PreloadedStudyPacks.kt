package com.example.data

/**
 * Complete Preloaded Detailed Reading Packs (Common Core + Uncommon Exam-Specific Chapters)
 * covering Bharat Heavy Electricals Limited Executive Trainee (HR), CWC PG, CONCOR HR,
 * and NTPC / CIL / AAI peer tracks — with plain-English intuition, everyday analogies,
 * detailed textbook notes, diagrams, tables, worked walkthroughs, flashcards, and MCQs.
 */
object PreloadedStudyPacks {

    val extendedPreloadedLessons: Map<String, VisualLesson> = mapOf(

        // ==================== COMMON CORE CHAPTERS ====================

        "labour_oshwc_2020" to VisualLesson(
            topicId = "labour_oshwc_2020",
            topicTitle = "[COMMON · ALL PSU HR] OSHWC Code 2020 — Factories, Contract Labour & Safety Committees",
            domain = "Labour Codes & Legislation",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: The Occupational Safety, Health & Working Conditions (OSHWC) Code 2020 merges 13 separate workplace safety and welfare laws into ONE rulebook governing factories, mines, contract labour, working hours, annual leave, and women's night-shift safety.",
            everydayAnalogy = "Everyday Analogy: Instead of checking 13 different traffic manuals for cars, trucks, and buses, OSHWC Code creates one unified highway safety code with clear headcount triggers for canteens, safety officers, and contract crews.",
            summary = "Consolidates 13 central Acts including Factories Act 1948, Mines Act 1952, CLRA 1970, and Inter-State Migrant Workmen Act. High-frequency exam focus across BHEL ET-HR, CONCOR, CIL, and CWC on exact worker threshold numbers.",
            detailedConceptText = "1. Revised Factory Thresholds: Increased from 10/20 (old Factories Act 1948) to 20 workers (with power) and 40 workers (without power).\n2. Contract Labour (CLRA) Shift: Threshold raised from 20 to 50 contract workers; prohibits contract labour in 'core activities' unless incidental, sudden volume spike, or normal industry practice.\n3. Welfare & Safety Officer Triggers: Canteen at ≥100 workers (earlier 250!), Welfare Officer at ≥250 workers (earlier 500!), Safety Officer at ≥500 factory workers (≥250 hazardous), Safety Committee at ≥500 workers (≥250 hazardous).\n4. Working Hours & Leave: 8 hours/day standard; 1 day earned leave per 20 days worked after completing 180 days (reduced from 240 days!), max leave accumulation 30 days.\n5. Women Night Shifts: Permitted between 7 PM and 6 AM ONLY with employee consent + mandatory employer safety, transport, and lighting safeguards.",
            diagramTitle = "OSHWC Code 2020 — Worker Headcount Trigger Ladder",
            diagramType = "PYRAMID",
            diagramNodes = listOf(
                "500+ Workers: Safety Officer & Bipartite Safety Committee mandatory (250+ for hazardous factories)",
                "250+ Workers: Qualified Welfare Officer mandatory (cut in half from old 500 threshold)",
                "100+ Workers: Canteen facility mandatory (reduced sharply from old 250 threshold)",
                "50+ Contract Workers: OSHWC Contract Labour licensing & principal employer welfare obligations",
                "20 (Power) / 40 (No Power): Establishment classified as a statutory 'Factory' under OSHWC"
            ),
            tableHeaders = listOf("Provision", "Old Factories / CLRA", "OSHWC Code 2020"),
            tableRows = listOf(
                "Factory Definition|10 (power) / 20 (no power)|20 (power) / 40 (no power)",
                "Contract Labour Trigger|≥20 contract workers|≥50 contract workers",
                "Canteen Threshold|≥250 workers|≥100 workers",
                "Welfare Officer|≥500 workers|≥250 workers",
                "Annual Leave Eligibility|240 days worked in year|180 days worked (1 day / 20 worked)"
            ),
            workedStepByStepExample = "Worked Exam Question:\nA BHEL ancillary unit runs with electric power employing 140 regular workers and 60 contract workers. Which OSHWC facilities are mandatory?\nStep 1: Regular strength 140 ≥ 20 (with power) → Covered as Factory.\nStep 2: 140 ≥ 100 → Canteen is MANDATORY under OSHWC 2020 (even though old Act needed 250!).\nStep 3: 60 contract workers ≥ 50 → Contract Labour registration & principal employer compliance applies.\nStep 4: 140 < 250 → Welfare Officer is NOT yet mandatory.",
            psuExampleTitle = "PSU Plant Canteen, Leave & Inter-State Migrant Audit",
            psuExampleBody = "At a Maharatna/Navratna regional plant with 280 employees and 70 contract technicians, HR must appoint a statutory Welfare Officer (≥250), run a subsidized canteen (≥100), issue formal appointment letters to EVERY worker (new OSHWC mandate), and provide annual journey allowance to inter-state migrant workers earning ≤₹18,000/month.",
            formulasAndMnemonics = listOf(
                "OSHWC Numbers: 20/40 (Factory) · 50 (Contract) · 100 (Canteen) · 250 (Welfare) · 500 (Safety) · 180d (Leave)",
                "Annual Leave Encashment: Earned @ 1 day per 20 days worked; carry-forward capped at 30 days"
            ),
            examTraps = listOf(
                "TRAP: OSHWC Code LOWERED the Canteen threshold (250 → 100) and Welfare Officer threshold (500 → 250), while RAISING Factory (10/20 → 20/40) and Contract Labour (20 → 50)!",
                "TRAP: Annual leave qualifying days dropped from 240 days to 180 days under OSHWC Code 2020."
            ),
            flashcards = listOf(
                StudyFlashcard("Factory definition under OSHWC Code 2020?", "20+ workers WITH power, or 40+ workers WITHOUT power (doubled from 10/20).", "STATUTE"),
                StudyFlashcard("New Canteen & Welfare Officer triggers under OSHWC 2020?", "Canteen ≥ 100 workers (was 250); Welfare Officer ≥ 250 workers (was 500).", "TRAP"),
                StudyFlashcard("Contract Labour applicability under OSHWC 2020?", "Applies to establishments/contractors with 50 or more contract workers (was 20).", "THRESHOLD"),
                StudyFlashcard("Qualifying days for annual leave with wages in OSHWC?", "180 working days in a calendar year (reduced from 240 days); 1 day per 20 worked.", "FORMULA")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the OSHWC Code 2020, a Canteen facility becomes mandatory when an establishment employs at least:",
                    options = listOf("50 workers", "100 workers", "250 workers", "500 workers"),
                    correctIndex = 1,
                    explanation = "OSHWC Code 2020 lowered the mandatory canteen threshold from 250 workers to 100 workers."
                ),
                QuickCheckItem(
                    question = "How many days must a worker work in a calendar year under OSHWC Code 2020 to qualify for annual leave with wages?",
                    options = listOf("90 days", "120 days", "180 days", "240 days"),
                    correctIndex = 2,
                    explanation = "OSHWC Code 2020 reduced the qualifying threshold from 240 days (Factories Act 1948) to 180 days."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_LABOUR
        ),

        "ir_collective_bargaining" to VisualLesson(
            topicId = "ir_collective_bargaining",
            topicTitle = "[COMMON · ALL PSU HR] Trade Unions, Collective Bargaining & Workers' Participation (WPM)",
            domain = "Industrial Relations & Disputes",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Collective Bargaining is structured negotiation between management and recognized unions on wages, shifts, and benefits, while Workers' Participation in Management (WPM) brings employees into shop-floor and plant-level decision committees.",
            everydayAnalogy = "Everyday Analogy: Collective Bargaining is like negotiating a fair apartment lease with a tenants' association, whereas WPM is inviting resident representatives onto the building maintenance committee every month.",
            summary = "Core UGC-NET Code 55 & PSU HR pillar covering Walton & McKersie's 4 bargaining types, Trade Union registration rules (10% or 100, min 7), constitutional Article 43A for WPM, and India's 2-tier Shop Council / Joint Council scheme.",
            detailedConceptText = "1. Trade Union Registration (IR Code 2020): Minimum 7 members to apply, AND membership must be at least 10% of workers or 100 workers (whichever is less), subject to an absolute minimum of 7.\n2. Walton & McKersie's 4 Sub-Processes of Collective Bargaining: (a) Distributive (win-lose pie splitting), (b) Integrative (win-win problem solving), (c) Attitudinal Structuring (building trust/rapport), (d) Intra-organizational Bargaining (aligning internal factions on each side).\n3. Constitutional Backing for WPM: Article 43A (inserted by 42nd Amendment, 1976) directs the State to secure workers' participation in management of industries.\n4. India's WPM Tiers: Works Committee (≥100 workers, statutory advisory), Joint Management Councils (1958, ≥500 workers), Shop Councils & Joint Councils (1975 scheme for ≥500 manufacturing/mining units), and Employee Directors on PSU Boards.",
            diagramTitle = "Walton & McKersie's 4 Collective Bargaining Modes",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "1. Distributive (Conjunctive) Bargaining: Fixed-pie win-lose negotiation (e.g., wage hike vs. payroll budget)",
                "2. Integrative (Cooperative) Bargaining: Expand-the-pie win-win problem solving (e.g., productivity-linked incentive + safety)",
                "3. Attitudinal Structuring: Shaping trust, hostility, and mutual respect between union and HR leadership",
                "4. Intra-Organizational Bargaining: Resolving internal disagreements inside the union or management team before signing"
            ),
            tableHeaders = listOf("WPM / Union Forum", "Threshold / Basis", "Key Exam Feature"),
            tableRows = listOf(
                "Trade Union Registration|10% or 100 workers (min 7)|Max 1/3rd or 5 office-bearers can be outsiders (unorganized: 50%)",
                "Article 43A (Directive Principle)|42nd Amendment, 1976|Constitutional foundation of WPM in India",
                "Works Committee|≥100 workers (Statutory)|Equal reps; purely ADVISORY (non-binding)",
                "Shop & Joint Councils|1975 Scheme (≥500 workers)|BHEL & SAIL flagship bipartite models; unanimous decisions"
            ),
            workedStepByStepExample = "Worked MCQ Walkthrough:\nQuestion: When HR and a union collaborate to redesign shift handovers so overtime drops while worker rest improves, which Walton & McKersie bargaining type is this?\nStep 1: Check outcome structure → Both management (lower cost) and workers (better rest) WIN.\nStep 2: Win-Win = Integrative (Cooperative) Bargaining (NOT Distributive win-lose).\nStep 3: Lock 'Integrative Bargaining'.",
            psuExampleTitle = "PSU Wage Revision & Bipartite Negotiation Cycle",
            psuExampleBody = "Central PSUs follow DPE Wage Revision cycles (e.g., 3rd PRC for executives; bipartite NJCS/JCM agreements for workmen). HR prepares productivity metrics and uses Integrative Bargaining to link attendance/safety bonuses with zero-downtime plant targets.",
            formulasAndMnemonics = listOf(
                "Walton & McKersie (DIAI): Distributive · Integrative · Attitudinal Structuring · Intra-organizational",
                "Article 43A = 42nd Amendment (1976) = Workers' Participation in Management (WPM)"
            ),
            examTraps = listOf(
                "TRAP: 'Collective Bargaining' term was coined by SYDNEY & BEATRICE WEBB (1891) — NOT Karl Marx or John Dunlop!",
                "TRAP: In organized-sector Trade Unions, outsiders cannot exceed 1/3rd of total office-bearers OR 5, whichever is LESS."
            ),
            flashcards = listOf(
                StudyFlashcard("Who coined the term 'Collective Bargaining'?", "Sydney and Beatrice Webb (1891).", "THEORIST"),
                StudyFlashcard("Which Constitutional Article mandates WPM in India?", "Article 43A (added by the 42nd Constitutional Amendment Act, 1976).", "STATUTE"),
                StudyFlashcard("Distributive vs. Integrative Bargaining?", "Distributive = Win-Lose (zero-sum wages); Integrative = Win-Win (mutual gains).", "CONCEPT"),
                StudyFlashcard("Minimum membership required to register a Trade Union?", "10% of workforce OR 100 workers (whichever is less), with minimum 7 members.", "THRESHOLD")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Who originally coined the term 'Collective Bargaining'?",
                    options = listOf("John Dunlop", "Sydney and Beatrice Webb", "Robert Hoxie", "F.W. Taylor"),
                    correctIndex = 1,
                    explanation = "British labor historians Sydney and Beatrice Webb coined 'Collective Bargaining' in 1891."
                ),
                QuickCheckItem(
                    question = "Which Article of the Constitution of India provides for Workers' Participation in Management of industries?",
                    options = listOf("Article 39A", "Article 42", "Article 43A", "Article 48A"),
                    correctIndex = 2,
                    explanation = "Article 43A was inserted via the 42nd Amendment Act (1976) as a Directive Principle for WPM."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_LABOUR
        ),

        "hrm_hrp_job_eval" to VisualLesson(
            topicId = "hrm_hrp_job_eval",
            topicTitle = "[COMMON · ALL PSU HR] HRP, Job Analysis & Job Evaluation (Point Factor, Hay, Ranking)",
            domain = "HRM & Strategic HR",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Human Resource Planning (HRP) forecasts how many people a PSU needs next year, Job Analysis maps what each role actually does, and Job Evaluation determines the relative pay worth of every job fairly—focusing on the JOB, never the person.",
            everydayAnalogy = "Everyday Analogy: Job Analysis is drawing the blueprint of a house (Job Description = rooms/duties; Job Specification = skills needed to build it). Job Evaluation is pricing each house fairly by square footage and location—not by who currently lives inside.",
            summary = "High-frequency core chapter across BHEL ET-HR, CONCOR, CWC, NTPC & AAI. Master Demand/Supply forecasting (Markov Analysis, Delphi, Ratio-Trend), Job Description vs. Specification, and Qualitative vs. Quantitative Job Evaluation methods.",
            detailedConceptText = "1. HRP Forecasting Techniques: Qualitative (Delphi Technique — anonymous iterative expert rounds; Managerial Judgment; Nominal Group) vs. Quantitative (Ratio-Trend Analysis, Regression, Work-Study) & Internal Supply (Markov Analysis transition probability matrix, Replacement Charts, Skills Inventory).\n2. Job Analysis Outputs: Job Description (task/duties/reporting — WHAT the job is) vs. Job Specification (education/KSAOs/experience — WHO can do it).\n3. Job Evaluation Golden Rule: Evaluates the RELATIVE WORTH OF THE JOB (internal equity), NOT employee performance (that's Performance Appraisal!).\n4. Four Classic Job Evaluation Methods: Non-Analytical/Qualitative = Ranking & Job Classification/Grading; Analytical/Quantitative = Point Rating (most widely used!) & Factor Comparison (Benge, 1926). Plus Hay Guide Chart-Profile Method (Know-How, Problem Solving, Accountability).",
            diagramTitle = "Job Evaluation Classification (Qualitative vs. Quantitative)",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Non-Analytical (Whole-Job Qualitative): 1. Ranking Method (simplest, small firms) · 2. Job Classification / Grading Method (predefined grades like Govt/PSU E0–E8 scales)",
                "Analytical (Factor-Based Quantitative): 3. Point Factor / Point Rating Method (most popular & objective — assigns numeric points to compensable factors) · 4. Factor Comparison (ranks key benchmark jobs on 5 factors + monetary scale)",
                "Hay Guide Chart-Profile Method (Executive/PSU Standard): Scores every managerial role on 3 universal factors — Know-How, Problem Solving, and Accountability"
            ),
            tableHeaders = listOf("Concept / Method", "Type / Basis", "Signature Exam Keyword"),
            tableRows = listOf(
                "Job Description (JD)|Job-oriented document|Duties, responsibilities, working conditions, authority",
                "Job Specification (JS)|Person-oriented document|KSAOs, MBA/PG qualification, 0–1+ yr experience",
                "Markov Analysis|Internal HR Supply model|Transition probability matrix (promotions/transfers/exits)",
                "Delphi Technique|Qualitative Demand forecast|Anonymous expert panel consensus (no face-to-face bias)",
                "Point Rating Method|Quantitative Job Evaluation|Most widely used; compensable factors × weighted points"
            ),
            workedStepByStepExample = "Worked Exam Trap:\nQuestion: Which HR process determines the relative worth of jobs to design an equitable internal wage structure?\nStep 1: Notice keywords 'relative worth of JOBS' and 'wage structure' (NOT employee merit).\nStep 2: Eliminate 'Performance Appraisal' (rates person) and 'Job Analysis' (collects facts).\nStep 3: Lock 'Job Evaluation'.",
            psuExampleTitle = "PSU Executive Grade Architecture (E0 to E9)",
            psuExampleBody = "Maharatna/Navratna CPSEs (BHEL, NTPC, CONCOR, CWC) follow DPE IDA Pay Scales structured via Job Classification + Hay-style factor evaluation (E1 Executive Trainee → E2 Officer → E3 Sr. Officer → E8 GM), ensuring internal pay equity across Engineering, Finance, and HR cadres.",
            formulasAndMnemonics = listOf(
                "Qualitative JE = RC (Ranking, Classification) | Quantitative JE = PF (Point Factor, Factor Comparison)",
                "Hay Method 3 Factors (KPA): Know-How · Problem Solving · Accountability"
            ),
            examTraps = listOf(
                "TRAP: Job Evaluation measures the JOB (for pay structure), whereas Performance Appraisal measures the JOB HOLDER (for increments/promotion)!",
                "TRAP: In the Delphi Technique, experts NEVER meet face-to-face — anonymity prevents dominant-voice groupthink."
            ),
            flashcards = listOf(
                StudyFlashcard("Job Description vs. Job Specification?", "JD = Duties & responsibilities of the JOB; JS = Minimum KSAOs & qualifications of the PERSON.", "CONCEPT"),
                StudyFlashcard("Which are the 2 Quantitative (Analytical) Job Evaluation methods?", "Point Rating (Point Factor — most popular) and Factor Comparison (Eugene Benge).", "EXAM CUE"),
                StudyFlashcard("What are the 3 factors in the Hay Job Evaluation method?", "Know-How, Problem Solving, and Accountability (KPA).", "FORMULA"),
                StudyFlashcard("What does Markov Analysis forecast in HRP?", "Internal labor supply using historical transition probabilities (stay, promote, transfer, exit).", "HRP")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which of the following is a Quantitative (Analytical) method of Job Evaluation?",
                    options = listOf("Job Ranking Method", "Job Grading / Classification Method", "Point Rating Method", "Paired Comparison Appraisal"),
                    correctIndex = 2,
                    explanation = "Point Rating (Point Factor) and Factor Comparison are Quantitative/Analytical Job Evaluation methods."
                ),
                QuickCheckItem(
                    question = "Which HR Planning technique uses anonymous, iterative questionnaires with an expert panel to avoid face-to-face dominance bias?",
                    options = listOf("Markov Analysis", "Delphi Technique", "Ratio-Trend Analysis", "Replacement Charting"),
                    correctIndex = 1,
                    explanation = "The Delphi Technique gathers independent expert forecasts anonymously across rounds until consensus converges."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
        ),

        "hrm_compensation_analytics" to VisualLesson(
            topicId = "hrm_compensation_analytics",
            topicTitle = "[COMMON · ALL PSU HR] Compensation Theories, Incentives, HRIS & HR Analytics Metrics",
            domain = "HRM & Strategic HR",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Compensation blends economic wage theories, individual/group incentive formulas (Halsey, Rowan, Taylor, Scanlon), and modern HR Analytics KPIs (attrition, compa-ratio, cost-per-hire, absenteeism) that turn raw HRIS data into executive decisions.",
            everydayAnalogy = "Everyday Analogy: Wage plans are like fuel-efficiency bonuses for drivers—finish a delivery faster than standard time and Halsey splits the saved hours 50/50, while Rowan scales your bonus proportionally to the time fraction saved.",
            summary = "Frequently tested in BHEL ET-HR (UGC-NET Code 55), CONCOR HR, and NTPC exams for wage theory authors, exact Halsey vs. Rowan incentive calculations, Scanlon/Rucker gainsharing, and HR Analytics formulas.",
            detailedConceptText = "1. Classic Wage Theories: Subsistence Theory ('Iron Law of Wages' — David Ricardo), Wage Fund Theory (Adam Smith / J.S. Mill), Residual Claimant Theory (Francis Walker), Marginal Productivity Theory (J.B. Clark), Bargaining Theory (John Davidson).\n2. Individual Incentive Plans: Taylor's Differential Piece Rate (80% below standard, 120% at/above standard — no guaranteed minimum!), Merrick's 3-Tier Plan (83%, 100%, 120%), Halsey Premium Plan (50% of time saved), Rowan Plan (Bonus = [Time Saved / Standard Time] × Time Taken × Rate — protects employer from runaway errors).\n3. Group Gainsharing & Profit Sharing: Scanlon Plan (ratio of labor cost to sales value of production), Rucker Plan (value added), Improshare (physical hours saved), ESOPs.\n4. Core HR Analytics KPIs: Compa-Ratio = Actual Salary ÷ Midpoint of Pay Grade; Attrition Rate = (Separations ÷ Avg Headcount) × 100; Bradford Factor = S² × D (penalizes frequent short absences!).",
            diagramTitle = "Incentive Plans & Wage Theory Quick Map",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "Wage Theories: Ricardo (Subsistence/Iron Law) · Adam Smith (Wage Fund) · Walker (Residual Claimant) · J.B. Clark (Marginal Productivity)",
                "Piece-Rate Plans: Taylor (2-tier 80%/120%, no base guarantee) · Merrick (3-tier 83%/100%/120%) · Gantt Task & Bonus (guarantees time wage!)",
                "Time-Saved Plans: Halsey (50% of saved time) · Rowan (Time Saved ÷ Standard Time × Time Taken × Hourly Rate)",
                "HR Analytics KPIs: Compa-Ratio (Pay ÷ Midpoint) · Bradford Factor (S² × D) · Quality of Hire · Time-to-Fill"
            ),
            tableHeaders = listOf("Incentive Plan", "Exact Formula", "Key Exam Feature"),
            tableRows = listOf(
                "Halsey Plan|T×R + 50%(S − T)×R|Guaranteed time wage; flat 50% share of saved time",
                "Rowan Plan|T×R + [(S − T)/S] × T×R|Higher bonus than Halsey when time saved < 50%",
                "Taylor Differential|80% piece (<Std) / 120% (≥Std)|No minimum day wage guarantee; penalizes slow workers",
                "Scanlon Plan|Labor Cost ÷ Sales Value|Group gainsharing + employee suggestion committees",
                "Bradford Factor|S × S × D (Spells² × Days)|Flags frequent short unplanned absences"
            ),
            workedStepByStepExample = "Worked Numerical (Halsey vs. Rowan):\nStandard Time (S) = 10 hrs, Time Taken (T) = 6 hrs, Hourly Rate (R) = ₹100.\nStep 1: Time Saved = S − T = 4 hrs (< 50% of S).\nStep 2: Halsey Earnings = (6 × 100) + 0.5 × (4 × 100) = 600 + 200 = ₹800.\nStep 3: Rowan Earnings = (6 × 100) + (4/10) × (6 × 100) = 600 + 240 = ₹840.\nNotice: Whenever Time Saved < 50% of Standard Time, Rowan pays MORE than Halsey; at exactly 50%, BOTH pay identical earnings!",
            psuExampleTitle = "PSU PRP (Performance Related Pay) & Compa-Ratio Audit",
            psuExampleBody = "In Maharatna/Navratna PSUs, Performance Related Pay (PRP) is funded from distributable profit (40% to 150% of Basic depending on E1–E9 grade and MoU rating). HR Analytics tracks Compa-Ratio (~1.00 target) and Bradford Factor across plant shifts to curb chronic Monday absenteeism.",
            formulasAndMnemonics = listOf(
                "Halsey vs. Rowan Rule: Saved < 50% → Rowan > Halsey | Saved = 50% → Equal | Saved > 50% → Halsey > Rowan",
                "Compa-Ratio = Employee Pay ÷ Pay-Grade Midpoint | Bradford Factor = S² × D"
            ),
            examTraps = listOf(
                "TRAP: At 50% time saved, Halsey and Rowan plans yield the EXACT SAME total earnings!",
                "TRAP: Residual Claimant Theory of wages was proposed by FRANCIS A. WALKER — frequently matched in UGC-NET Code 55 & BHEL HR."
            ),
            flashcards = listOf(
                StudyFlashcard("When do Halsey and Rowan plans pay the EXACT same wage?", "When Time Saved equals exactly 50% of Standard Time.", "FORMULA"),
                StudyFlashcard("Who proposed the 'Iron Law of Wages' (Subsistence Theory)?", "David Ricardo.", "THEORIST"),
                StudyFlashcard("What is the Bradford Factor formula in HR Analytics?", "S² × D (Number of absence spells squared × total days absent).", "ANALYTICS"),
                StudyFlashcard("What is the key difference between Scanlon and Rucker plans?", "Scanlon uses Labor Cost-to-Sales ratio; Rucker uses Value-Added ratio.", "CONCEPT")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "When a worker saves 30% of the standard time (i.e. less than 50%), which plan yields higher total earnings?",
                    options = listOf("Halsey Plan", "Rowan Plan", "Both yield identical earnings", "Taylor 80% piece rate"),
                    correctIndex = 1,
                    explanation = "Whenever time saved is less than 50% of standard time, the Rowan Plan pays a higher bonus than Halsey (50%)."
                ),
                QuickCheckItem(
                    question = "Who propounded the 'Residual Claimant Theory' of wages?",
                    options = listOf("Adam Smith", "David Ricardo", "Francis A. Walker", "J.B. Clark"),
                    correctIndex = 2,
                    explanation = "Francis A. Walker proposed that labor is the residual claimant receiving what remains after rent, interest, and profit."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
        ),

        "ob_leadership_conflict" to VisualLesson(
            topicId = "ob_leadership_conflict",
            topicTitle = "[COMMON · ALL PSU HR] Leadership Models, Group Dynamics (Tuckman) & Conflict Resolution",
            domain = "Organizational Behaviour & OD",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Leadership theories evolved from 'great traits' to 'styles' (Blake & Mouton Grid) to 'situational fit' (Fiedler, Hersey-Blanchard, Path-Goal), while teams mature through Tuckman's 5 stages and resolve disagreements via Thomas-Kilmann's 5 conflict styles.",
            everydayAnalogy = "Everyday Analogy: Situational Leadership is like coaching a cricket player—a rookie needs step-by-step grip instructions (Telling), while a seasoned captain just needs clear match goals and autonomy (Delegating).",
            summary = "Perennial 2–3 MCQ scoring block across BHEL, CWC, CONCOR, NTPC & AAI. Memorize exact grid coordinates, Fiedler's LPC scale, Hersey-Blanchard S1–S4 styles, Tuckman's 5 stages, and Thomas-Kilmann's 2D conflict matrix.",
            detailedConceptText = "1. Blake & Mouton Managerial Grid (1–9 Axes: Concern for People vs. Production): (1,1) Impoverished, (1,9) Country Club, (9,1) Authority-Compliance, (5,5) Middle-of-the-Road, (9,9) Team Management (ideal).\n2. Contingency / Situational Models: Fiedler's LPC Scale (assumes leadership style is FIXED—change the situation to fit the leader!), Hersey-Blanchard Situational Leadership (Telling S1 → Selling S2 → Participating S3 → Delegating S4 based on follower readiness), Robert House's Path-Goal Theory (Directive, Supportive, Participative, Achievement-Oriented).\n3. Transformational vs. Transactional Leadership (Burns & Bass): Transformational 4 I's = Idealized Influence, Inspirational Motivation, Intellectual Stimulation, Individualized Consideration.\n4. Tuckman's 5 Group Stages: Forming → Storming (highest conflict!) → Norming → Performing → Adjourning.\n5. Thomas-Kilmann Conflict Modes (Assertiveness × Cooperativeness): Competing (Win-Lose), Collaborating (Win-Win), Compromising (Split), Avoiding (Lose-Lose), Accommodating (Lose-Win).",
            diagramTitle = "Tuckman's 5-Stage Group Development Lifecycle",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Forming: Polite orientation, high uncertainty about roles and leadership",
                "2. Storming: Intra-group conflict, power struggles, resistance to constraints (critical HR coaching stage!)",
                "3. Norming: Cohesion develops, shared ground rules and mutual trust solidify",
                "4. Performing: High-output synergy focused fully on achieving plant/project KPIs",
                "5. Adjourning: Wrap-up and closure for temporary task forces and project committees"
            ),
            tableHeaders = listOf("Model / Theorist", "Core Coordinates / Stages", "High-Yield Exam Trap"),
            tableRows = listOf(
                "Blake & Mouton Grid|(9,9) Team · (1,9) Country Club · (9,1) Task|X-axis = Production; Y-axis = People",
                "Fiedler Contingency|LPC Questionnaire (Task vs. Relationship)|Leader style is FIXED; match leader to situation",
                "Hersey-Blanchard|S1 Telling → S2 Selling → S3 Participating → S4 Delegating|Matches follower Readiness/Maturity",
                "Transformational (Bass)|4 I's: Idealized, Inspirational, Intellectual, Individualized|Transactional = Contingent Reward + MBE",
                "Thomas-Kilmann|Competing · Collaborating · Compromising · Avoiding · Accommodating|Collaborating = High Assertive + High Cooperative"
            ),
            workedStepByStepExample = "Worked MCQ Walkthrough:\nQuestion: On Blake & Mouton's Managerial Grid, a supervisor scoring (1,9) exhibits which style?\nStep 1: Recall axis order → First digit = Concern for Production (1 = Low); Second digit = Concern for People (9 = High).\nStep 2: Low Production + High People = 'Country Club Management' (friendly atmosphere, low task push).\nStep 3: Do NOT confuse with (9,1) Authority-Compliance!",
            psuExampleTitle = "Leading Cross-Functional PSU Project Teams",
            psuExampleBody = "When a newly recruited BHEL or CWC Management Trainee joins a digitalization task force, the team enters 'Storming' over ERP deadlines. Using Thomas-Kilmann 'Collaborating' (Win-Win) and House's 'Participative' Path-Goal style moves the group rapidly into 'Norming' and 'Performing'.",
            formulasAndMnemonics = listOf(
                "Tuckman (FSNPA): Forming → Storming → Norming → Performing → Adjourning",
                "Grid Order = (Production, People): (9,1) Task · (1,9) Country Club · (9,9) Team"
            ),
            examTraps = listOf(
                "TRAP: Fiedler's Contingency Model assumes a leader's style (LPC score) is FIXED and cannot easily change — unlike Hersey-Blanchard or Path-Goal!",
                "TRAP: 'Groupthink' (Irving Janis) occurs in HIGHLY COHESIVE groups that suppress dissent — NOT disorganized groups."
            ),
            flashcards = listOf(
                StudyFlashcard("What does (1,9) represent on Blake & Mouton's Managerial Grid?", "Country Club Management (Low Production = 1, High People = 9).", "CONCEPT"),
                StudyFlashcard("Key assumption that distinguishes Fiedler's Contingency Model?", "Leadership style (measured via LPC) is FIXED—you change the situation to fit the leader.", "TRAP"),
                StudyFlashcard("Tuckman's 5 stages of group development in order?", "Forming → Storming → Norming → Performing → Adjourning.", "FLOW"),
                StudyFlashcard("Which Thomas-Kilmann conflict style is High Assertiveness + High Cooperativeness?", "Collaborating (Win-Win integrative solution).", "MATRIX")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "In Blake and Mouton's Managerial Grid, the coordinate (9, 1) represents which leadership style?",
                    options = listOf("Country Club Management", "Impoverished Management", "Authority-Compliance (Task) Management", "Team Management"),
                    correctIndex = 2,
                    explanation = "First coordinate = Production (9 = High), second = People (1 = Low), which defines Authority-Compliance."
                ),
                QuickCheckItem(
                    question = "Which stage in Bruce Tuckman's model is characterized by intra-group conflict and competition over roles?",
                    options = listOf("Forming", "Storming", "Norming", "Performing"),
                    correctIndex = 1,
                    explanation = "Storming is the second stage marked by conflict over leadership, task approach, and group control."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
        ),

        "hrd_audit_accounting" to VisualLesson(
            topicId = "hrd_audit_accounting",
            topicTitle = "[COMMON · ALL PSU HR] HR Audit, HR Accounting (Lev & Schwartz, Flamholtz) & Welfare Theories",
            domain = "HRD, Training & Welfare",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: HR Accounting puts a monetary balance-sheet value on employee talent (famously adopted by Indian PSUs like BHEL and Infosys using Lev & Schwartz), while Labour Welfare Theories explain WHY employers provide safety, housing, and social benefits.",
            everydayAnalogy = "Everyday Analogy: Just as a company audits its factories and values machines on its balance sheet, HR Audit checks whether HR policies actually follow labour laws, and HR Accounting values the future earning power of skilled engineers and executives.",
            summary = "High-yield UGC-NET Code 55 & PSU HR chapter. BHEL was the FIRST Indian public sector pioneer in Human Resource Accounting (1974–75) using the Lev & Schwartz model!",
            detailedConceptText = "1. Human Resource Accounting (HRA) Models:\n   • Historical Cost Model (Brummet, Flamholtz & Pyle): Capitalizes recruitment + training costs and amortizes over service life.\n   • Replacement Cost Model (Eric Flamholtz): Cost to replace an existing employee today.\n   • Opportunity Cost Model (Hekimian & Jones): Competitive internal bidding for scarce talent.\n   • Present Value of Future Earnings Model (Lev & Schwartz, 1971): Discounts future salaries until retirement — THE EXACT MODEL USED BY BHEL, SAIL, NTPC & INFOSYS!\n   • Stochastic Rewards Valuation Model (Flamholtz, 1971): Accounts for probability of career movement/exit.\n2. Seven Classic Labour Welfare Theories: Policing Theory (govt forces reluctant employers), Religious Theory (investment/atonement), Philanthropic Theory (affection for mankind), Trusteeship Theory (Mahatma Gandhi — employer holds wealth in trust), Placating Theory (appeasing militant unions), Public Relations Theory (goodwill image), Functional/Efficiency Theory (welfare boosts productivity!).\n3. HR Audit Approaches: Comparative, Outside Authority, Statistical, Compliance, and MBO approaches.",
            diagramTitle = "HR Accounting Models & Labour Welfare Theories",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Cost-Based HRA Models: Historical Cost (Brummet/Flamholtz) · Replacement Cost (Flamholtz) · Opportunity Cost (Hekimian & Jones — competitive bidding)",
                "Economic Value HRA Models: Lev & Schwartz (1971 — Present Value of Future Earnings; pioneered in India by BHEL in 1974–75!) · Flamholtz Stochastic Rewards Model · Hermanson Unpurchased Goodwill",
                "7 Labour Welfare Theories: Policing · Religious · Philanthropic · Trusteeship (Gandhi) · Placating · Public Relations · Functional (Efficiency)"
            ),
            tableHeaders = listOf("Model / Theory", "Proponent", "High-Yield Exam Cue"),
            tableRows = listOf(
                "Lev & Schwartz (1971)|Baruch Lev & Aba Schwartz|PV of future earnings; adopted by BHEL, NTPC, SAIL",
                "Opportunity Cost HRA|Hekimian & Jones|Internal competitive bidding among profit centers",
                "Stochastic Rewards HRA|Eric Flamholtz|Expected realizable value with career-state probabilities",
                "Trusteeship Welfare|Mahatma Gandhi|Industrialist acts as trustee of society & workers",
                "Policing Theory|Statutory coercion|Assumes employers exploit unless laws police them"
            ),
            workedStepByStepExample = "Worked PSU Question:\nQuestion: Which Indian Maharatna PSU pioneered Human Resource Accounting (HRA) in 1974–75, and which model did it adopt?\nStep 1: Recall India's HRA pioneer → Bharat Heavy Electricals Limited (BHEL) in FY 1974–75.\nStep 2: Recall model used → Lev & Schwartz (Present Value of Future Earnings) model.\nStep 3: Lock 'BHEL — Lev & Schwartz Model'.",
            psuExampleTitle = "BHEL's Historic Leadership in HR Accounting",
            psuExampleBody = "BHEL became the first organization in India (1974–75) to publish Human Resource Valuation in its annual report using the Lev & Schwartz model (discounting future employee earnings at a 12% cost of capital). This fact is a frequent direct 1-mark MCQ in BHEL ET-HR, NTPC, and CONCOR HR papers!",
            formulasAndMnemonics = listOf(
                "Indian HRA Pioneer: BHEL (1974–75) → Lev & Schwartz Model (PV of future earnings)",
                "7 Welfare Theories (PRPT-PPF): Policing · Religious · Philanthropic · Trusteeship · Placating · PR · Functional"
            ),
            examTraps = listOf(
                "TRAP: Lev & Schwartz ignores the probability of employee turnover/promotion BEFORE retirement — that limitation was fixed by Flamholtz's Stochastic Rewards Model!",
                "TRAP: 'Opportunity Cost' HRA (Hekimian & Jones) ONLY values SCARCE employees, not easily replaceable staff."
            ),
            flashcards = listOf(
                StudyFlashcard("Which Indian PSU pioneered HR Accounting in 1974–75 using Lev & Schwartz?", "Bharat Heavy Electricals Limited (BHEL).", "BHEL 2026"),
                StudyFlashcard("Who developed the Opportunity Cost (Competitive Bidding) HRA model?", "Hekimian and Jones (1967).", "THEORIST"),
                StudyFlashcard("Which Labour Welfare Theory is associated with Mahatma Gandhi?", "Trusteeship (Paternalistic) Theory — employers hold wealth in trust for workers & society.", "WELFARE"),
                StudyFlashcard("Main weakness of Lev & Schwartz HRA model fixed by Flamholtz?", "Lev & Schwartz assumes employees stay in the same role until retirement (ignores attrition/promotions).", "TRAP")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which Indian organization was the pioneer in adopting Human Resource Accounting (1974–75) using the Lev & Schwartz model?",
                    options = listOf("Tata Steel", "BHEL", "Infosys", "ONGC"),
                    correctIndex = 1,
                    explanation = "Bharat Heavy Electricals Limited (BHEL) introduced HRA in India in FY 1974–75 using the Lev & Schwartz model."
                ),
                QuickCheckItem(
                    question = "Which Labour Welfare Theory assumes that employers will neglect worker welfare unless compelled by strict legislation and inspection?",
                    options = listOf("Functional Theory", "Trusteeship Theory", "Policing Theory", "Placating Theory"),
                    correctIndex = 2,
                    explanation = "The Policing Theory assumes management is reluctant to provide welfare voluntarily, requiring statutory policing."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
        ),

        "quant_arithmetic_core" to VisualLesson(
            topicId = "quant_arithmetic_core",
            topicTitle = "[COMMON · ALL PSU HR] Percentages, Profit & Loss, Time & Work, SI/CI & Speed Ratios",
            domain = "Quant & Data Interpretation",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: PSU HR CBTs (BHEL, CWC, CONCOR, AAI) do NOT test Olympiad math—they test fast 30-second ratio shortcuts across 5 core arithmetic chapters: Percentages, Profit & Loss, Time & Work (LCM method), SI/CI 2-year difference, and Alligation.",
            everydayAnalogy = "Everyday Analogy: Solving Time & Work with fractions (1/12 + 1/15) is like cutting pizza into awkward 60ths; using the LCM Method turns the whole job into 60 clean bricks so you count bricks/day in your head in 8 seconds.",
            summary = "Universal arithmetic shortcut toolkit covering 70%+ of non-DI quantitative questions across BHEL ET-HR (50 Reas/Num), CONCOR HR, AAI JE-HR, and CWC MT.",
            detailedConceptText = "1. LCM Method for Time & Work: Assume Total Work = LCM of days. Efficiency = Work ÷ Days. Combined Time = Total Work ÷ Sum of Efficiencies.\n2. Profit & Loss Multiplier Chain: CP → (+Markup %) → MP → (−Discount %) → SP. Quick relation: CP / MP = (100 − Discount%) / (100 + Profit%).\n3. SI vs. CI 2-Year Shortcut: Difference (CI − SI) for 2 years = P × (R / 100)². For 3 years = P × (R/100)² × (3 + R/100).\n4. Speed, Time & Distance: Average speed for equal distances = 2xy / (x + y). Convert km/h → m/s by multiplying × 5/18.\n5. Dishonest Shopkeeper Profit % = (Error ÷ True Weight Delivered) × 100.",
            diagramTitle = "5-Formula High-Speed Arithmetic Execution Grid",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "Time & Work (LCM): Total Work = LCM(A, B) | Rate = Work ÷ Days | M₁D₁H₁/W₁ = M₂D₂H₂/W₂",
                "Profit, Loss & Discount: CP : MP = (100 − D%) : (100 + P%) | Successive Discount = a + b − (ab/100)",
                "Compound Interest (2-Yr): Effective 2-Yr CI % = 2r + r²/100 | (CI − SI)₂ = P(r/100)²",
                "Speed & Trains: km/h × (5/18) = m/s | Equal-Distance Avg Speed = 2xy ÷ (x + y)"
            ),
            tableHeaders = listOf("Topic", "Fastest CBT Formula", "Time Saved"),
            tableRows = listOf(
                "2-Yr CI − SI Diff|P × (R / 100)²|Solves in 10 sec instead of full CI expansion",
                "CP to MP Ratio|(100 − D%) : (100 + P%)|Eliminates X-variable algebra in markup Qs",
                "Equal-Dist Avg Speed|2xy / (x + y)|Avoids classic (x+y)/2 trap!",
                "Work Efficiency|M₁D₁H₁ / W₁ = M₂D₂H₂ / W₂|Direct 1-line chain proportion"
            ),
            workedStepByStepExample = "Worked 15-Second Walkthrough:\nQuestion: A trader allows 20% discount on Marked Price yet earns 20% profit. What is the ratio of CP to MP?\nStep 1: Plug into CP : MP = (100 − D) : (100 + P).\nStep 2: (100 − 20) : (100 + 20) = 80 : 120 = 2 : 3.\nStep 3: Markup % = (3 − 2)/2 × 100 = 50% above CP!",
            psuExampleTitle = "Protecting Speed & Accuracy in BHEL & CONCOR CBTs",
            psuExampleBody = "In BHEL's 240-question / 150-minute marathon (37.5 sec/question) or CONCOR's 90-minute CBT, solving 10 arithmetic questions via LCM and CP:MP shortcuts frees 8 full minutes for high-scoring HR/Labour Code caselets.",
            formulasAndMnemonics = listOf(
                "CP : MP = (100 − Discount%) : (100 + Profit%)",
                "2-Year (CI − SI) = P(R/100)² | km/h → m/s = × 5/18"
            ),
            examTraps = listOf(
                "TRAP: Average speed for equal distances is the HARMONIC mean 2xy/(x+y), NEVER the arithmetic mean (x+y)/2!",
                "TRAP: In Time & Work, if A is '20% more efficient' than B, Efficiency ratio = 6:5, so Days ratio is INVERTED = 5:6!"
            ),
            flashcards = listOf(
                StudyFlashcard("Instant formula linking Cost Price (CP) and Marked Price (MP)?", "CP / MP = (100 − Discount%) / (100 + Profit%).", "FORMULA"),
                StudyFlashcard("2-Year difference between Compound Interest and Simple Interest?", "CI − SI = P × (R / 100)².", "FORMULA"),
                StudyFlashcard("Average speed when traveling equal distances at x and y km/h?", "2xy / (x + y) — Harmonic Mean (NOT (x+y)/2!).", "TRAP"),
                StudyFlashcard("How to convert km/h to m/s quickly?", "Multiply by 5/18 (and multiply by 18/5 for m/s → km/h).", "SHORTCUT")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "What is the difference between CI and SI on ₹10,000 for 2 years at 10% per annum?",
                    options = listOf("₹50", "₹100", "₹150", "₹200"),
                    correctIndex = 1,
                    explanation = "CI − SI = P × (R/100)² = 10,000 × (10/100)² = 10,000 × 0.01 = ₹100."
                ),
                QuickCheckItem(
                    question = "A bus travels from Plant A to Plant B at 40 km/h and returns along the same route at 60 km/h. What is its average speed?",
                    options = listOf("48 km/h", "50 km/h", "52 km/h", "54 km/h"),
                    correctIndex = 0,
                    explanation = "Equal distance average speed = 2 × 40 × 60 / (40 + 60) = 4800 / 100 = 48 km/h."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_APTITUDE
        ),

        // ==================== BHEL ET (HR) 2026-27 UNCOMMON CHAPTERS ====================

        "bhel_2026_ugc_net55_shrm" to VisualLesson(
            topicId = "bhel_2026_ugc_net55_shrm",
            topicTitle = "[BHEL ET-HR · UNCOMMON] BHEL UGC-NET Code 55 Core: SHRM Models, Competency Mapping & Wage Boards",
            domain = "HRM & Strategic HR",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Unlike generic MBA exams, Bharat Heavy Electricals Limited Executive Trainee (HR) anchors 120 of its 240 CBT questions directly to the UGC-NET Code 55 (Labour Welfare / HRM) syllabus — heavily testing Strategic HRM frameworks, Dave Ulrich's HR roles, Competency Mapping, and Indian Wage Boards.",
            everydayAnalogy = "Everyday Analogy: Traditional Personnel Management was like an office record-keeper checking attendance slips; Strategic HRM (Ulrich's Business Partner model) puts HR at the boardroom cockpit aligning talent directly with BHEL's clean-energy and railway manufacturing strategy.",
            summary = "Dedicated BHEL Recruitment 2026–27 ET (HR) differentiator chapter covering Harvard/Michigan/Guest SHRM models, Dave Ulrich's 4 HR Partner roles, McClelland & Boyatzis Competency Mapping, and Indian Tripartite Wage Committees.",
            detailedConceptText = "1. Classic SHRM Models (Direct UGC-NET Code 55 Favorites):\n   • Michigan / Matching Model (Fombrun, Tichy & Devanna, 1984): 'Hard HRM' — tight fit between corporate strategy and HR cycle (Selection → Appraisal → Rewards → Development).\n   • Harvard Model (Beer et al., 1984): 'Soft HRM' — 4 C's outcome: Commitment, Competence, Congruence, Cost-Effectiveness.\n   • David Guest Model (1987): Distinguishes Personnel Management from HRM; links HR practices to Commitment, Flexibility, Quality, and Strategic Integration.\n   • Dave Ulrich's 4 HR Roles (1997): Strategic Partner, Administrative Expert, Employee Champion, Change Agent.\n2. Competency Mapping: Pioneered by David McClelland (1973 'Testing for Competence rather than Intelligence') & Richard Boyatzis; Iceberg Model (Visible = Knowledge & Skills above water; Hidden = Self-concept, Traits, Motives below water).\n3. Indian Wage Determination Committees: Fair Wages Committee (1948) defined Minimum Wage, Fair Wage (lower limit = minimum wage; upper limit = industry capacity to pay), and Living Wage (highest, Article 43). 15th Indian Labour Conference (1957) set the 5 norms for Need-Based Minimum Wage (3 consumption units, 2700 calories, 72 yards cloth, housing, 20% fuel/lighting).",
            diagramTitle = "SHRM Architecture & Dave Ulrich's 4 HR Roles",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "Harvard Model (Beer et al., 1984 — Soft HRM): Stakeholder interests + Situational factors → 4 C's (Commitment, Competence, Congruence, Cost-Effectiveness)",
                "Michigan Model (Fombrun et al., 1984 — Hard HRM): Aligns Strategy, Structure & HR Cycle (Selection, Appraisal, Rewards, Development)",
                "Dave Ulrich's 4 HR Roles (2×2 Grid): Future/Processes = Strategic Partner | Future/People = Change Agent | Day-to-Day/Processes = Admin Expert | Day-to-Day/People = Employee Champion",
                "Competency Iceberg (Spencer & Spencer): Above water (easy to train) = Knowledge & Skills | Below water (harder to change) = Self-Image, Traits & Motives"
            ),
            tableHeaders = listOf("Framework / Committee", "Author / Year", "Must-Know BHEL CBT Keyword"),
            tableRows = listOf(
                "Harvard Model|Beer et al. (1984)|4 C's: Commitment, Competence, Congruence, Cost-Effectiveness",
                "Michigan Model|Fombrun et al. (1984)|Hard HRM / Strategic Matching Cycle",
                "HR Champion Roles|Dave Ulrich (1997)|Strategic Partner · Change Agent · Admin Expert · Employee Champion",
                "Fair Wages Committee|1948 (Tripartite)|Minimum Wage < Fair Wage < Living Wage (Art. 43)",
                "15th ILC Norms|1957|Need-Based Minimum Wage (3 units, 2700 cal, 72 yds cloth)"
            ),
            workedStepByStepExample = "Worked BHEL ET-HR Code 55 Question:\nQuestion: In the Harvard Model of HRM (Beer et al.), which four 'C' outcomes measure HR effectiveness?\nStep 1: Recall Soft HRM Harvard 4 C's.\nStep 2: Commitment, Competence, Congruence, Cost-Effectiveness.\nStep 3: Watch out for distractor options swapping 'Congruence' with 'Compliance' or 'Control'!",
            psuExampleTitle = "Competency Mapping for BHEL Executive Trainees",
            psuExampleBody = "BHEL conducts Assessment & Development Centers (ADCs) for leadership pipelines across its 16 manufacturing units, mapping behavioral competencies below the Iceberg waterline (customer orientation, plant safety leadership, strategic execution) alongside technical HR knowledge.",
            formulasAndMnemonics = listOf(
                "Harvard 4 C's: Commitment · Competence · Congruence · Cost-Effectiveness",
                "Wage Ladder (Fair Wages Comm. 1948): Minimum Wage (Floor) → Fair Wage (Capacity to pay) → Living Wage (Art. 43 Ideal)"
            ),
            examTraps = listOf(
                "TRAP: Michigan Model = HARD HRM (business resource focus); Harvard Model = SOFT HRM (human commitment & stakeholder focus)!",
                "TRAP: Need-Based Minimum Wage norms (2700 calories, 3 consumption units) were set by the 15th Indian Labour Conference (1957) — NOT the Fair Wages Committee (1948)!"
            ),
            flashcards = listOf(
                StudyFlashcard("What are the 4 C's in the Harvard HRM Model (Beer et al., 1984)?", "Commitment, Competence, Congruence, and Cost-Effectiveness.", "BHEL 2026"),
                StudyFlashcard("Name Dave Ulrich's 4 HR Roles (1997).", "Strategic Partner, Change Agent, Administrative Expert, and Employee Champion.", "THEORIST"),
                StudyFlashcard("What sits BELOW the waterline in the Competency Iceberg Model?", "Self-Concept/Attitudes, Traits, and Motives (Knowledge & Skills sit above water).", "CONCEPT"),
                StudyFlashcard("Which conference defined Need-Based Minimum Wage (2700 cal, 3 units)?", "15th Indian Labour Conference (1957).", "TRAP")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which Strategic HRM model introduced the '4 C's' — Commitment, Competence, Congruence, and Cost-Effectiveness?",
                    options = listOf("Michigan Model", "Harvard Model", "Warwick Model", "Storey's Model"),
                    correctIndex = 1,
                    explanation = "Michael Beer et al. (1984) formulated the Harvard 'Soft HRM' model anchored on the 4 C's."
                ),
                QuickCheckItem(
                    question = "In the Fair Wages Committee (1948) hierarchy, which wage represents the highest ideal linked to Article 43 of the Indian Constitution?",
                    options = listOf("Subsistence Wage", "Minimum Wage", "Fair Wage", "Living Wage"),
                    correctIndex = 3,
                    explanation = "Living Wage is the highest tier covering comfort, education, health, and social insurance (Article 43)."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_BHEL
        ),

        "bhel_2026_maharatna_pi" to VisualLesson(
            topicId = "bhel_2026_maharatna_pi",
            topicTitle = "[BHEL ET-HR · UNCOMMON] BHEL Maharatna Governance, Energy Transition GK & 75:25 CBT+Interview Prep",
            domain = "English & PSU General Awareness",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Bharat Heavy Electricals Limited (BHEL) awards 75% weightage to the 240-question CBT and a decisive 25% weightage to the Personal Interview (1:7 shortlist). Knowing BHEL's Maharatna history, 16 manufacturing plants, clean-energy diversification, and DPE HR governance scores points in BOTH the 20-Q GK section and the final Interview panel.",
            everydayAnalogy = "Everyday Analogy: Cracking the CBT gets you to the stadium finals (75% of the scoreboard), while knowing BHEL's real business—Vande Bharat propulsion, supercritical thermal, green hydrogen, and plant IR—wins the 25% Interview championship.",
            summary = "Exclusive BHEL Recruitment 2026–27 ET (HR) company intelligence, Maharatna criteria, CPSE governance, and high-probability 25% Personal Interview HR panel questions for 0–1+ year experienced MBA/PG HR candidates.",
            detailedConceptText = "1. BHEL Corporate Snapshot: Established 1964 (roots in Bhopal Heavy Electricals 1956); HQ New Delhi; Maharatna CPSE (awarded 2013) under Ministry of Heavy Industries. Operates 16 manufacturing divisions (Bhopal, Trichy, Haridwar, Hyderabad, Bengaluru, Jhansi, Ranipet, etc.).\n2. BHEL 2026–27 Strategic Diversification (Top GK & Interview Theme): Beyond thermal power (over 50% of India's installed conventional capacity), BHEL is expanding rapidly into Vande Bharat semi-high-speed trainsets & propulsion, Coal Gasification, Nuclear steam generators (NPCIL partnerships), Defense naval guns/radars, and Solar/Green Hydrogen electrolyzers.\n3. Maharatna CPSE Criteria (DPE): Navratna status + Stock exchange listed + 3-yr avg annual turnover > ₹25,000 Cr + avg annual net worth > ₹15,000 Cr + avg annual net profit after tax > ₹5,000 Cr + global footprint.\n4. Selection Math (75:25): CBT (240 Marks → scaled to 75%) + Personal Interview (scaled to 25%). Shortlisting ratio = 1:7 category-wise.\n5. High-Probability BHEL HR Interview Questions for 1+ Yr Exp Candidates: (a) How would you handle a shop-floor grievance at a unionized BHEL plant? (b) Why transition from private corporate HR to a Maharatna manufacturing PSU? (c) Explain 3 major shifts in the 4 New Labour Codes affecting heavy industry.",
            diagramTitle = "BHEL ET (HR) 2026–27 Selection & Maharatna Pillars",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "Stage 1 — Online CBT (75% Weightage): 240 Qs | 240 Marks | 150 Mins | -0.25 Neg (120 HR + 50 Reas + 50 Eng + 20 GK)",
                "Stage 2 — 1:7 Merit Shortlist: Top 7 candidates per vacancy category called for Personal Interview",
                "Stage 3 — Personal Interview (25% Weightage): Tests HR fundamentals, Labour Codes, BHEL business awareness & plant adaptability",
                "Stage 4 — Final Merit & E1 Joining: 1-year Executive Trainee probation (E1 ₹50,000–1,60,000 IDA scale → E2 ₹60,000–1,80,000 on confirmation)"
            ),
            tableHeaders = listOf("BHEL Fact / Metric", "Verified Detail", "Where Tested"),
            tableRows = listOf(
                "Parent Ministry|Ministry of Heavy Industries (Govt of India)|GK + Interview",
                "Maharatna Thresholds|Turnover >₹25k Cr · Net Worth >₹15k Cr · PAT >₹5k Cr (3-yr avg)|PSU GK MCQ",
                "CBT : Interview Ratio|75% CBT + 25% Personal Interview (1:7 shortlist)|Exam Strategy",
                "Pay Scale Progression|E1 Trainee ₹50k–1.60L → E2 Engineer/Exec ₹60k–1.80L (IDA)|HR & Onboarding",
                "Key Plant Hubs|Bhopal · Trichy · Haridwar · Hyderabad · Bengaluru · Jhansi|Interview & GK"
            ),
            workedStepByStepExample = "Worked 75:25 Merit Calculation:\nSuppose Candidate A scores 184/240 in CBT (76.67%) and 72% in Interview.\nStep 1: CBT Weighted = 76.67 × 0.75 = 57.50.\nStep 2: PI Weighted = 72.00 × 0.25 = 18.00.\nStep 3: Composite Score = 75.50 / 100 — comfortably inside Safe Maharatna Merit! Every +16 extra CBT marks gives a massive +5.0 weighted lead before stepping into the interview room.",
            psuExampleTitle = "Structuring Your '1+ Yr Experience' Interview Answer for BHEL",
            psuExampleBody = "When the BHEL panel asks about your 1+ year full-time experience, use STAR (Situation-Task-Action-Result) to highlight hands-on HR operations (compliance, onboarding, payroll/employee engagement) and explicitly express readiness for pan-India plant postings (Trichy, Haridwar, Bhopal, project sites).",
            formulasAndMnemonics = listOf(
                "Maharatna 3-Yr Avg Rule (25-15-5): Turnover >₹25,000 Cr · Net Worth >₹15,000 Cr · PAT >₹5,000 Cr",
                "BHEL Merit Formula: (CBT% × 0.75) + (Interview% × 0.25) | Shortlist Ratio = 1:7"
            ),
            examTraps = listOf(
                "TRAP: BHEL operates under the Ministry of HEAVY INDUSTRIES — NOT the Ministry of Power (NTPC & PowerGrid are under Ministry of Power)!",
                "TRAP: Never confuse Maharatna PAT threshold (₹5,000 Cr avg over 3 yrs) with Turnover (₹25,000 Cr)."
            ),
            flashcards = listOf(
                StudyFlashcard("Under which Union Ministry does Bharat Heavy Electricals Limited (BHEL) function?", "Ministry of Heavy Industries (NOT Ministry of Power!).", "BHEL 2026"),
                StudyFlashcard("BHEL ET (HR) CBT vs. Personal Interview weightage & shortlist ratio?", "75% CBT + 25% Personal Interview; 1:7 category-wise shortlist.", "EXAM CUE"),
                StudyFlashcard("3-year average financial thresholds for Maharatna CPSE status?", "Turnover > ₹25,000 Cr, Net Worth > ₹15,000 Cr, Net Profit (PAT) > ₹5,000 Cr.", "FORMULA"),
                StudyFlashcard("BHEL Executive Trainee pay progression on completion of 1-year training?", "E1 (₹50,000–1,60,000 IDA) during training → absorbed as E2 (₹60,000–1,80,000 IDA).", "BHEL 2026")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Bharat Heavy Electricals Limited (BHEL) operates under the administrative control of which Union Ministry?",
                    options = listOf("Ministry of Power", "Ministry of Heavy Industries", "Ministry of Commerce & Industry", "Ministry of Coal"),
                    correctIndex = 1,
                    explanation = "BHEL is a Maharatna CPSE under the Ministry of Heavy Industries, Government of India."
                ),
                QuickCheckItem(
                    question = "What is the 3-year average annual Net Profit (PAT) threshold required for a CPSE to qualify for Maharatna status?",
                    options = listOf("₹1,000 Crore", "₹2,500 Crore", "₹5,000 Crore", "₹10,000 Crore"),
                    correctIndex = 2,
                    explanation = "Maharatna criteria require 3-year average Turnover > ₹25,000 Cr, Net Worth > ₹15,000 Cr, and Net Profit > ₹5,000 Cr."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_BHEL
        ),

        "bhel_2026_heavy_plant_safety" to VisualLesson(
            topicId = "bhel_2026_heavy_plant_safety",
            topicTitle = "[BHEL ET-HR · UNCOMMON] Heavy Manufacturing OSHWC Safety, Contract Labour (50+) & Standing Orders Traps",
            domain = "Labour Codes & Legislation",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Heavy engineering plants like BHEL Bhopal, Haridwar, and Trichy run high-voltage testing bays, boilers, cranes, and thousands of contract workers. BHEL HR exams love testing tricky statutory compliance traps around hazardous processes, principal-employer liability, and suspension subsistence allowance.",
            everydayAnalogy = "Everyday Analogy: In a heavy manufacturing plant, HR acts like an aviation safety controller—every contractor needs a valid license, hazardous shops need a bipartite Safety Committee, and suspended employees still draw statutory subsistence allowance while enquiry runs.",
            summary = "BHEL-focused heavy manufacturing statutory compliance deep-dive covering Hazardous Process safeguards (Sec 41A–41H / OSHWC), Principal Employer liability for contract wages, Subsistence Allowance during domestic enquiry, and Certified Standing Orders appeal timelines.",
            detailedConceptText = "1. Subsistence Allowance (Standing Orders / IR Code 2020 Sec 38): When a worker is suspended pending Domestic Enquiry: First 90 days = 50% of wages; After 90 days (if delay is NOT attributable to the worker) = 75% of wages! Enquiry must ordinarily complete within 90 days.\n2. Standing Orders Certification & Appeal: Employer submits draft within 6 months of applicability (≥300 workers); Certifying Officer certifies; aggrieved party may appeal within 60 days (IR Code 2020)!\n3. Principal Employer Liability (Contract Labour / OSHWC): If a contractor fails to pay wages or provide statutory amenities (drinking water, first-aid, restrooms, canteen), the Principal Employer (e.g., BHEL) MUST pay/provide them and recover the amount from contractor bills.\n4. Hazardous Process & Safety Officers: Bipartite Safety Committee mandatory at ≥250 workers in hazardous factories (≥500 general); Compulsory disclosure of hazards to workers, Chief Inspector, and local community; Right of worker to warn of imminent danger.\n5. Employees' Compensation (Social Security Code 2020): Employer liable for accident 'arising out of and in the course of employment' (Notional Extension doctrine covers approved company transport!).",
            diagramTitle = "Heavy Plant Suspension & Contract Liability Safeguards",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Misconduct Reported → Worker Suspended pending Domestic Enquiry (Target completion: ≤90 days)",
                "2. Subsistence Allowance: 50% wages for first 90 days → rises to 75% after 90 days (if worker didn't cause delay)",
                "3. Contract Workforce (≥50): Contractor defaults on wages → Principal Employer (BHEL) pays directly & deducts from contractor invoice",
                "4. Hazardous Manufacturing Shop (≥250 workers): Mandatory Safety Committee + Medical Exam + Hazard Disclosure"
            ),
            tableHeaders = listOf("Heavy-Plant Compliance Rule", "Exact Statutory Value", "BHEL Exam Trap"),
            tableRows = listOf(
                "Subsistence Allowance (0–90d)|50% of wages|Applies during suspension pending enquiry",
                "Subsistence Allowance (>90d)|75% of wages|Only if delay is NOT caused by worker",
                "Standing Orders Appeal|60 days (IR Code 2020)|Old 1946 Act was 30 days — doubled!",
                "Hazardous Safety Comm.|≥250 workers|General factory threshold is ≥500 workers",
                "Notional Extension|Employer transport / premises|Covers commuting accidents in company bus"
            ),
            workedStepByStepExample = "Worked BHEL Statutory Numerical:\nA suspended technician earning ₹40,000/month faces a Domestic Enquiry delayed to 110 days due to management's Enquiry Officer unavailability. What monthly subsistence allowance is due in Month 4?\nStep 1: Days 1–90 = 50% of ₹40,000 = ₹20,000/month.\nStep 2: Beyond Day 90 (delay NOT caused by worker) = 75% of ₹40,000 = ₹30,000/month.\nStep 3: Lock ₹30,000/month!",
            psuExampleTitle = "Principal Employer Audit at a BHEL Fabrication Unit",
            psuExampleBody = "Before releasing a fabrication contractor's monthly bill, BHEL HR verifies PF ECR challans, ESIC receipts, and bank wage credits for all 120 contract fitters. If the contractor defaults, BHEL directly disburses wages under Principal Employer liability and deducts the exact sum from the contractor's retention money.",
            formulasAndMnemonics = listOf(
                "Subsistence Rule: 50% (First 90 Days) → 75% (Beyond 90 Days if management delay)",
                "Standing Orders Timelines (IR Code 2020): ≥300 workers · 6 months draft · 60 days appeal · 90 days enquiry"
            ),
            examTraps = listOf(
                "TRAP: Under IR Code 2020, appeal time against Certified Standing Orders increased from 30 days (old 1946 Act) to 60 days!",
                "TRAP: 'Notional Extension of Employer's Premises' extends compensation liability when workers travel in EMPLOYER-PROVIDED transport, NOT public city buses."
            ),
            flashcards = listOf(
                StudyFlashcard("Subsistence allowance rates during suspension pending Domestic Enquiry?", "50% of wages for first 90 days; 75% after 90 days (if worker did not cause delay).", "BHEL 2026"),
                StudyFlashcard("Who pays if a labour contractor defaults on contract workers' wages?", "The Principal Employer (e.g., BHEL) must pay directly and recover from contractor bills.", "STATUTE"),
                StudyFlashcard("Appeal window against Certified Standing Orders under IR Code 2020?", "60 days (increased from 30 days under the 1946 Act).", "TRAP"),
                StudyFlashcard("Safety Committee threshold for Hazardous vs. General factories?", "≥250 workers in hazardous factories; ≥500 workers in general factories.", "THRESHOLD")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "If a Domestic Enquiry extends beyond 90 days due to administrative delay not attributable to the suspended worker, the statutory subsistence allowance rises to:",
                    options = listOf("50% of wages", "60% of wages", "75% of wages", "100% of wages"),
                    correctIndex = 2,
                    explanation = "Under Section 38 of IR Code 2020 (and Standing Orders Act), subsistence allowance rises from 50% to 75% after 90 days when delay is not the worker's fault."
                ),
                QuickCheckItem(
                    question = "Under the Industrial Relations Code 2020, an appeal against the order of the Certifying Officer regarding Standing Orders must be filed within:",
                    options = listOf("15 days", "30 days", "60 days", "90 days"),
                    correctIndex = 2,
                    explanation = "IR Code 2020 extended the Standing Orders appeal timeline from 30 days to 60 days."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_BHEL
        ),

        // ==================== CWC PG UNCOMMON CHAPTERS ====================

        "mkt_plc_bcg_pricing" to VisualLesson(
            topicId = "mkt_plc_bcg_pricing",
            topicTitle = "[CWC PG · UNCOMMON] Product Life Cycle, BCG Matrix, Pricing Theories, CRM & Rural Marketing",
            domain = "Marketing Management (CWC PG)",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: This CWC PG differentiator chapter covers how products age (PLC), how companies allocate capital across business units (BCG Matrix), how services are priced (Skimming vs. Penetration), and how Rural Marketing reaches Indian farmers (4 A's).",
            everydayAnalogy = "Everyday Analogy: BCG Matrix is like managing a cricket franchise—Stars are your peak match-winners needing investment, Cash Cows fund the team steadily, Question Marks are promising rookies, and Dogs need pruning or divestment.",
            summary = "High-scoring CWC Management Trainee (General) Marketing chapter frequently ignored by pure HR students. Master PLC strategies, BCG 2×2 matrix, Ansoff Growth Matrix, Pricing strategies, and Rural Marketing's 4 A's.",
            detailedConceptText = "1. Product Life Cycle (PLC): Introduction (high promo, low profit, Skimming/Penetration) → Growth (rapid sales, rising competitors) → Maturity (peak sales, fierce price competition, product modification) → Decline (harvest or divest).\n2. BCG Growth-Share Matrix (Market Growth × Relative Market Share): Star (High Growth, High Share) · Cash Cow (Low Growth, High Share — generates surplus cash!) · Question Mark / Problem Child (High Growth, Low Share) · Dog (Low Growth, Low Share).\n3. Ansoff Product-Market Matrix: Market Penetration (Existing Prod + Existing Mkt) · Market Development (Existing + New Mkt) · Product Development (New Prod + Existing Mkt) · Diversification (New + New — highest risk!).\n4. Pricing Strategies: Price Skimming (high initial price for innovators) · Penetration Pricing (low initial price to capture mass share) · Loss Leader · Psychological Pricing (₹999) · Peak-Load / Dynamic Tariff (used in CWC warehousing).\n5. Rural Marketing 4 A's (replaces 4 P's in rural India): Affordability, Availability, Awareness, Acceptability.",
            diagramTitle = "BCG Growth-Share Matrix (2×2 Portfolio Map)",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "STARS (High Growth, High Share): Market leaders needing heavy capex to defend growth (e.g., Cold-Chain & e-NWR hubs)",
                "QUESTION MARKS / PROBLEM CHILDREN (High Growth, Low Share): Cash-hungry units — build into Stars or divest",
                "CASH COWS (Low Growth, High Share): Mature profitable workhorses generating surplus cash to fund Stars & Question Marks",
                "DOGS (Low Growth, Low Share): Low-margin stagnating units — harvest cash or divest"
            ),
            tableHeaders = listOf("Strategy / Matrix", "Exact Definition", "CWC Exam Cue"),
            tableRows = listOf(
                "Price Skimming|High launch price → gradual reduction|Inelastic demand, unique innovation",
                "Penetration Pricing|Low launch price → rapid volume share|Elastic demand, economies of scale",
                "Ansoff Diversification|New Product + New Market|Highest strategic risk quadrant",
                "Rural 4 A's|Affordability · Availability · Awareness · Acceptability|Replaces 4Ps for Indian agri/rural outreach",
                "CRM CLV|Customer Lifetime Value|Retaining existing B2B depositors costs 5× less"
            ),
            workedStepByStepExample = "Worked CWC PG Question:\nQuestion: A mature agri-warehousing unit commands 60% market share in a slow-growing (2%/yr) region and generates huge steady surplus cash. Which BCG quadrant is it?\nStep 1: Relative Market Share = HIGH (60%).\nStep 2: Market Growth Rate = LOW (2%).\nStep 3: High Share + Low Growth = 'Cash Cow'!",
            psuExampleTitle = "Applying Rural 4 A's & Ansoff Growth to CWC",
            psuExampleBody = "When Central Warehousing Corporation expands e-NWR pledge-financing warehouses for Farmer Producer Organizations (FPOs) in rural districts, it applies the 4 A's (Affordable small-lot tariffs, Availability near mandis, Awareness drives, Acceptability of digital receipts) alongside Ansoff Market Development.",
            formulasAndMnemonics = listOf(
                "BCG Axes: Vertical = Market Growth Rate | Horizontal = Relative Market Share",
                "Rural Marketing 4 A's: Affordability · Availability · Awareness · Acceptability"
            ),
            examTraps = listOf(
                "TRAP: In the BCG Matrix, a 'Cash Cow' has HIGH Market Share + LOW Growth — NOT High Growth (High+High is a Star)!",
                "TRAP: 'Loss Leader Pricing' sells one popular item below cost to attract buyers who then purchase profitable high-margin items."
            ),
            flashcards = listOf(
                StudyFlashcard("BCG Matrix coordinates for 'Cash Cow' vs. 'Star'?", "Cash Cow = Low Growth, High Share; Star = High Growth, High Share.", "CWC PG"),
                StudyFlashcard("What are the 4 A's of Rural Marketing in India?", "Affordability, Availability, Awareness, and Acceptability.", "CONCEPT"),
                StudyFlashcard("Which Ansoff Matrix strategy carries the highest risk?", "Diversification (New Product into a New Market).", "MATRIX"),
                StudyFlashcard("Price Skimming vs. Penetration Pricing?", "Skimming = high initial price for early adopters; Penetration = low initial price for rapid market share.", "PRICING")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "In the BCG Growth-Share Matrix, a business unit with HIGH relative market share in a LOW-growth mature market is classified as a:",
                    options = listOf("Star", "Cash Cow", "Question Mark", "Dog"),
                    correctIndex = 1,
                    explanation = "Cash Cows hold dominant market share in low-growth markets and generate surplus cash."
                ),
                QuickCheckItem(
                    question = "Which of the following is NOT one of the '4 A's' of Rural Marketing?",
                    options = listOf("Affordability", "Availability", "Advertising", "Acceptability"),
                    correctIndex = 2,
                    explanation = "The 4 A's of Rural Marketing are Affordability, Availability, Awareness, and Acceptability (not Advertising)."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_SCM
        ),

        "reas_puzzles_computer" to VisualLesson(
            topicId = "reas_puzzles_computer",
            topicTitle = "[CWC PG · UNCOMMON] Syllogism, Seating Puzzles, Input-Output & Computer Networking/DBMS",
            domain = "Reasoning & Computer Aptitude",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: CWC Management Trainee (General) bundles IBPS-grade Reasoning Puzzles with Computer Aptitude (OSI 7 layers, DBMS keys/normalization, SQL, Cybersecurity). Mastering 4 crisp frameworks turns this 40-mark section into a reliable score booster.",
            everydayAnalogy = "Everyday Analogy: The OSI 7-Layer network model is like sending an official PSU letter: you write it (Application), encrypt/format it (Presentation), address the envelope (Network IP), hand it to the courier truck (Data Link MAC), and drive on the highway (Physical cable).",
            summary = "High-ROI CWC PG sectional toolkit covering Venn-diagram Syllogism ('Only a Few' rules), 2-case parallel Seating Puzzle solving, OSI 7-layer networking, DBMS Primary/Foreign Keys & ACID properties, and Cybersecurity terms.",
            detailedConceptText = "1. Syllogism 'Only a Few' Rule (Modern IBPS/CWC Favorite): 'Only a few A are B' ALWAYS means BOTH 'Some A are B' AND 'Some A are NOT B'! Never confuse with plain 'Some A are B'.\n2. Seating Arrangement 2-Projection Method: Draw at most 2 parallel diagrams simultaneously whenever a clue splits Left/Right; eliminate the invalid diagram immediately instead of erasing and redrawing.\n3. OSI 7 Layers (Bottom to Top): 1. Physical (Bits/Hub) → 2. Data Link (Frames/Switch/MAC) → 3. Network (Packets/Router/IP) → 4. Transport (Segments/TCP-UDP) → 5. Session → 6. Presentation (Encryption) → 7. Application (HTTP/SMTP/DNS).\n4. DBMS Essentials: Primary Key (Unique + NOT NULL), Foreign Key (links to another table's Primary Key for Referential Integrity), ACID Transactions (Atomicity, Consistency, Isolation, Durability).\n5. Shortcut & Malware Traps: Phishing (fake emails), Ransomware (encrypts files for money), Firewall (network traffic filter), Ctrl+Shift+Esc (Task Manager).",
            diagramTitle = "OSI 7-Layer Networking Stack (Top → Bottom)",
            diagramType = "PYRAMID",
            diagramNodes = listOf(
                "Layer 7 Application (HTTP, HTTPS, SMTP, DNS, FTP) & Layer 6 Presentation (SSL/TLS Encryption, JPEG)",
                "Layer 5 Session (Dialog Control) & Layer 4 Transport (TCP reliable vs. UDP fast — Segments)",
                "Layer 3 Network (IP Addressing & Routing — Packets — Router operates here!)",
                "Layer 2 Data Link (MAC Address, Frames — Switch/Bridge) & Layer 1 Physical (Raw Bits, Cables, Hub)"
            ),
            tableHeaders = listOf("Computer / Reasoning Concept", "Exact Rule / Device", "Frequent Exam Trap"),
            tableRows = listOf(
                "Router vs. Switch|Router = Layer 3 (IP) · Switch = Layer 2 (MAC)|Hub operates at Layer 1 (Physical)",
                "DBMS ACID|Atomicity · Consistency · Isolation · Durability|Atomicity = All-or-nothing transaction",
                "Primary vs. Candidate Key|1 Primary Key per table; multiple Candidate keys|Primary Key can NEVER be NULL",
                "'Only a Few A are B'|Means Some A are B + Some A are NOT B|'All A are B' is definitely FALSE!"
            ),
            workedStepByStepExample = "Worked Syllogism & OSI Quick Solve:\n1. Statement: 'Only a few warehouses are cold-chains.' Conclusion: 'All warehouses can be cold-chains.' → FALSE! Because 'Only a few' strictly locks 'Some warehouses are NOT cold-chains'.\n2. Device Match: Which OSI layer uses IP addresses to route packets across networks? → Layer 3 (Network Layer) via a Router!",
            psuExampleTitle = "CWC Sectional Timer Discipline (40 Qs in 35 Mins)",
            psuExampleBody = "In CWC's locked Reasoning & Computer section, solve all 10–12 standalone Computer Aptitude + Syllogism + Inequality questions in the first 9 minutes (near 100% accuracy!), leaving 26 calm minutes for 3 clean Seating/Floor puzzles.",
            formulasAndMnemonics = listOf(
                "OSI Bottom-to-Top Mnemonic: Please Do Not Throw Sausage Pizza Away (Physical, Data Link, Network, Transport, Session, Presentation, Application)",
                "DBMS ACID = Atomicity · Consistency · Isolation · Durability"
            ),
            examTraps = listOf(
                "TRAP: A Network ROUTER operates at OSI Layer 3 (Network), whereas a SWITCH operates at Layer 2 (Data Link) and a HUB at Layer 1!",
                "TRAP: TCP is connection-oriented and reliable (Layer 4); UDP is connectionless and faster (streaming/DNS)."
            ),
            flashcards = listOf(
                StudyFlashcard("OSI Layer for Router, Switch, and Hub?", "Router = Layer 3 (Network/IP); Switch = Layer 2 (Data Link/MAC); Hub = Layer 1 (Physical).", "CWC PG"),
                StudyFlashcard("What does 'Only a few A are B' mean in Syllogism?", "BOTH 'Some A are B' AND 'Some A are NOT B' (so 'All A are B' is impossible).", "TRAP"),
                StudyFlashcard("Expand ACID in Database Management Systems (DBMS).", "Atomicity, Consistency, Isolation, Durability.", "DBMS"),
                StudyFlashcard("OSI 7-Layer bottom-to-top mnemonic?", "Please Do Not Throw Sausage Pizza Away (Physical → Data Link → Network → Transport → Session → Presentation → Application).", "MNEMONIC")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "At which layer of the OSI model does a Network Router primarily operate using IP addresses?",
                    options = listOf("Layer 1: Physical", "Layer 2: Data Link", "Layer 3: Network", "Layer 4: Transport"),
                    correctIndex = 2,
                    explanation = "Routers route packets using IP addresses at Layer 3 (Network Layer)."
                ),
                QuickCheckItem(
                    question = "In DBMS transactions, the 'A' in ACID stands for:",
                    options = listOf("Availability", "Atomicity", "Authentication", "Aggregation"),
                    correctIndex = 1,
                    explanation = "Atomicity guarantees that a database transaction executes completely (all) or rolls back completely (nothing)."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_APTITUDE
        ),

        // ==================== CONCOR HR UNCOMMON CHAPTERS ====================

        "ir_ilo_conventions" to VisualLesson(
            topicId = "ir_ilo_conventions",
            topicTitle = "[CONCOR HR · UNCOMMON] ILO Tripartism, Core Conventions Ratified by India & IR Approaches",
            domain = "Industrial Relations & Disputes",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: The International Labour Organization (ILO, founded 1919 in Geneva) is the ONLY tripartite UN agency where Governments, Employers, and Workers vote together (2:1:1 ratio). CONCOR HR and BHEL UGC-NET Code 55 exams love testing WHICH of the 8 Fundamental ILO Conventions India has ratified — and which TWO India has NOT ratified!",
            everydayAnalogy = "Everyday Analogy: ILO's 2:1:1 voting desk is like a sports rules council with 2 referees (Government), 1 team owner (Employer), and 1 player captain (Worker) from every country.",
            summary = "High-yield CONCOR HR & UGC-NET Code 55 differentiator covering ILO's 1919 origin, 2:1:1 tripartite structure, India's 6/8 ratified Core Conventions (specifically excluding C87 & C98!), plus Dunlop's Systems Approach and Marxist/Unitary/Pluralist IR perspectives.",
            detailedConceptText = "1. ILO Structure & Milestones: Founded 1919 (Treaty of Versailles), HQ Geneva, 1969 Nobel Peace Prize, Philadelphia Declaration (1944: 'Labour is not a commodity'). India is a FOUNDING MEMBER (1919). Tripartite delegation ratio = 2 Govt : 1 Employer : 1 Worker.\n2. India's Ratification of Fundamental ILO Conventions (TOP EXAM TRAP!):\n   • RATIFIED (6 of classic 8): C29 & C105 (Forced Labour), C100 (Equal Remuneration), C111 (Discrimination), C138 (Minimum Age — ratified 2017), C182 (Worst Forms of Child Labour — ratified 2017).\n   • NOT RATIFIED BY INDIA: C87 (Freedom of Association) and C98 (Right to Organize & Collective Bargaining) — due to civil servant/defence strike restrictions!\n   • Note: In 2022, ILO added Safe & Healthy Working Environment (C155 & C187) as a 5th Fundamental category (making 10 core conventions globally).\n3. IR Theoretical Approaches: Unitary (shared goals, conflict = abnormal), Pluralist (Flanders/Fox — legitimate competing interests managed via bargaining), Marxist/Radical (class conflict), Systems Approach (John Dunlop, 1958: Actors + Context + Ideology → Web of Rules), Gandhian Trusteeship Approach.",
            diagramTitle = "ILO Tripartite Organs & India's Core Ratification Map",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "ILO 3 Main Bodies: 1. International Labour Conference (ILC — World Parliament of Labour, 2:1:1) · 2. Governing Body (Executive Council) · 3. International Labour Office (Permanent Secretariat, Geneva)",
                "Ratified by India (6 Classic Core): C29 & C105 (Forced Labour) · C100 (Equal Pay) · C111 (Anti-Discrimination) · C138 & C182 (Child Labour — ratified June 2017)",
                "NOT Ratified by India (Guaranteed MCQ!): C87 (Freedom of Association, 1948) & C98 (Collective Bargaining, 1949)",
                "John Dunlop's Systems Model (1958): R = f(A, E, I) → Web of Rules created by Actors, Environmental Context & Shared Ideology"
            ),
            tableHeaders = listOf("ILO Convention / Theory", "Status / Author", "Exam Keyword"),
            tableRows = listOf(
                "C87 & C98|NOT Ratified by India|Freedom of Association & Collective Bargaining",
                "C138 & C182|Ratified by India (2017)|Minimum Age & Worst Forms of Child Labour",
                "C100 & C111|Ratified by India|Equal Remuneration & Non-Discrimination",
                "Philadelphia Declaration|1944|'Labour is not a commodity' · 'Poverty anywhere threatens prosperity everywhere'",
                "Dunlop Systems Model|John T. Dunlop (1958)|Web of Rules = Actors + Context + Ideology"
            ),
            workedStepByStepExample = "Worked CONCOR HR MCQ:\nQuestion: Which pair of Fundamental ILO Conventions has India NOT ratified?\nStep 1: Recall India ratified Child Labour (C138/C182 in 2017), Forced Labour (C29/C105), and Equality (C100/C111).\nStep 2: Recall India's civil service restrictions block C87 & C98.\nStep 3: Lock 'Convention 87 & Convention 98'!",
            psuExampleTitle = "ILO Compliance in Indian PSU Supply Chains",
            psuExampleBody = "As an HR executive at CONCOR or BHEL handling global export/logistics partners, zero child labour (C138/C182), zero bonded labour (C29/C105), and equal pay (C100 / Code on Wages) form mandatory vendor-onboarding compliance audits.",
            formulasAndMnemonics = listOf(
                "India NOT Ratified = 87 & 98 ('87-98 wait!') | ILO Voting Ratio = 2 : 1 : 1 (Govt : Employer : Worker)",
                "Dunlop IR Formula: R = f(A, t, m, p, I) — Actors, Tech/Market/Power context, Ideology → Web of Rules"
            ),
            examTraps = listOf(
                "TRAP: India ratified C138 and C182 (Child Labour) in 2017 — older textbooks sometimes falsely list them as unratified! Only C87 & C98 remain unratified among the original 8!",
                "TRAP: 'Labour is not a commodity' comes from the 1944 Declaration of Philadelphia (NOT the 1919 Treaty of Versailles)."
            ),
            flashcards = listOf(
                StudyFlashcard("Which two classic Fundamental ILO Conventions has India NOT ratified?", "C87 (Freedom of Association) and C98 (Right to Organize & Collective Bargaining).", "CONCOR HR"),
                StudyFlashcard("What is the ILO Tripartite voting ratio per member nation?", "2 Government : 1 Employer : 1 Worker (2:1:1).", "STATUTE"),
                StudyFlashcard("Which ILO declaration stated 'Labour is not a commodity'?", "Declaration of Philadelphia (1944).", "EXAM CUE"),
                StudyFlashcard("Who authored the Systems Approach to Industrial Relations ('Web of Rules')?", "John T. Dunlop (1958).", "THEORIST")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which of the following Fundamental ILO Conventions has India NOT ratified?",
                    options = listOf("C100 — Equal Remuneration", "C138 — Minimum Age", "C87 — Freedom of Association", "C182 — Worst Forms of Child Labour"),
                    correctIndex = 2,
                    explanation = "India has ratified 6 of the 8 classic core conventions, NOT C87 (Freedom of Association) and C98 (Collective Bargaining)."
                ),
                QuickCheckItem(
                    question = "In the International Labour Conference (ILC), each member country is represented in what tripartite ratio (Govt : Employer : Worker)?",
                    options = listOf("1 : 1 : 1", "2 : 1 : 1", "2 : 2 : 1", "3 : 1 : 1"),
                    correctIndex = 1,
                    explanation = "Each member state sends 4 delegates: 2 Government, 1 Employer, and 1 Worker (2:1:1)."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_LABOUR
        ),

        "concor_icd_ir_uncommon" to VisualLesson(
            topicId = "concor_icd_ir_uncommon",
            topicTitle = "[CONCOR HR · UNCOMMON] CONCOR ICD Terminal Contract Labour, Multi-Union Strategy & 50:50 CBT Discipline",
            domain = "Industrial Relations & Disputes",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Container Corporation of India (CONCOR) runs 60+ Inland Container Depots (ICDs) and multimodal rail terminals under the Ministry of Railways. Its 100-question / 90-minute CBT splits exactly 50% Core HR/IR + 50% Aptitude with strict -0.25 negative marking, demanding surgical accuracy and terminal IR command.",
            everydayAnalogy = "Everyday Analogy: An ICD terminal works like an airport runway for cargo containers—crane operators, customs brokers, and contract loaders work in synchronized shifts, so HR's job is keeping contractor compliance and union communication seamless.",
            summary = "Dedicated CONCOR Management Trainee (HR / P&A) strategy & sector chapter covering CONCOR's Navratna institutional facts, ICD/CFS contract workforce compliance, multi-union Negotiating Council rules, and 90-minute negative-marking budgeting.",
            detailedConceptText = "1. CONCOR Institutional Profile: Incorporated March 1988 (commenced Nov 1989) under Ministry of Railways; Navratna CPSE; India's largest multimodal container rail-road operator (flagship terminals: Tughlakabad ICD, Dadri ICD, JNPT hubs).\n2. ICD Terminal HR Realities: Mixed workforce of regular CONCOR executives/supervisors + specialized reach-stacker/crane contract crews. Under OSHWC Code 2020 (≥50 contract workers), CONCOR as Principal Employer ensures statutory minimum wages, ESIC/EPF compliance, and terminal safety gear.\n3. Multi-Union Bargaining at Rail Terminals: IR Code 2020 mandates a 14-day strike notice across ALL establishments (protecting continuous rail logistics), Sole Negotiating Union at ≥51%, or Negotiating Council for ≥20% unions.\n4. CONCOR 100Q / 90m CBT Execution Formula: 54 seconds/question average! Target 42–45/50 in Core HR (in 35 mins) + 38–42/50 in Aptitude (in 55 mins) with ≤6 wrong guesses → Net Score ~78–82/100 (Safe Final Merit!).",
            diagramTitle = "CONCOR 100Q / 90-Minute Unified CBT Execution Plan",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "Minutes 0–35 (Part II Core HR — 50 Qs): Sweep Labour Codes, IR, HRM, OB & HRD first (~42 sec/Q; target 43+ net)",
                "Minutes 35–55 (English + GA — 20 Qs): Quick RC, grammar & PSU/Railway/CONCOR facts (~60 sec/Q)",
                "Minutes 55–85 (Quant & Reasoning — 30 Qs): Pick high-confidence DI/ratios/syllogisms; skip >90-sec time traps",
                "Minutes 85–90 (Negative-Leak Audit): Verify 50-50 eliminations only; NEVER blind-guess (-0.25 penalty!)"
            ),
            tableHeaders = listOf("CONCOR Exam Parameter", "Exact Spec", "Safe Merit Target"),
            tableRows = listOf(
                "CBT Structure|100 Qs | 100 Marks | 90 Mins|50 Core HR + 50 General/Aptitude",
                "Negative Marking|-0.25 per wrong answer|Keep accuracy ≥ 84% to curb leak",
                "Ministry & Status|Ministry of Railways · Navratna CPSE|Est. March 1988 (Flagship: Tughlakabad & Dadri ICD)",
                "Shortlist / Merit|CBT + GD/PI (verify cycle notice)|78+ / 100 safe final merit buffer"
            ),
            workedStepByStepExample = "Worked Negative-Marking Math:\nCompare Aspirant A (84 right, 16 wrong → 84 − 4 = 80.0) vs. Aspirant B (82 right, 4 wrong, 14 skipped → 82 − 1 = 81.0).\nTakeaway: Skipping 14 uncertain guesses beats reckless guessing and protects your shortlist rank!",
            psuExampleTitle = "Dadri ICD Terminal Contract-Crew Wage & Safety Check",
            psuExampleBody = "At CONCOR's Dadri Inland Container Depot, 85 contract crane & yard workers operate 24×7 shifts. As Management Trainee (HR/P&A), you audit contractor OSHWC licensing (≥50 threshold), double overtime pay (2× under Code on Wages), and zero-accident reflective PPE compliance.",
            formulasAndMnemonics = listOf(
                "CONCOR Split: 35m (50 Core HR) + 55m (50 Aptitude) = 90m | Target Net ≥ 78 / 100",
                "Principal Employer Duty: Verify Contractor PF ECR + ESIC + 2× Overtime + OSHWC Safety"
            ),
            examTraps = listOf(
                "TRAP: CONCOR is under the Ministry of RAILWAYS (whereas CWC is under Ministry of Consumer Affairs, Food & Public Distribution)!",
                "TRAP: 4 wrong guesses erase 1 full correct HR answer — only attempt when narrowed to 2 options."
            ),
            flashcards = listOf(
                StudyFlashcard("CONCOR operates under which Ministry & holds what CPSE status?", "Ministry of Railways; Navratna CPSE (incorporated March 1988).", "CONCOR HR"),
                StudyFlashcard("CONCOR MT (HR) CBT question split, duration, and negative marking?", "100 Qs (50 Core HR + 50 Aptitude) in 90 minutes, -0.25 negative marking.", "EXAM CUE"),
                StudyFlashcard("Optimal time split for CONCOR's 90-minute unified CBT?", "35 mins for 50 Core HR Qs + 55 mins for 50 Aptitude/English/GA Qs.", "STRATEGY")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Container Corporation of India (CONCOR) functions under which Union Ministry?",
                    options = listOf("Ministry of Ports & Shipping", "Ministry of Railways", "Ministry of Commerce", "Ministry of Road Transport"),
                    correctIndex = 1,
                    explanation = "CONCOR is a Navratna CPSE under the Ministry of Railways specializing in multimodal container rail-road logistics."
                ),
                QuickCheckItem(
                    question = "In a 100-question CONCOR CBT with -0.25 negative marking, a candidate answers 84 correctly and 12 incorrectly (4 skipped). What is the net score?",
                    options = listOf("78.0", "80.0", "81.0", "82.0"),
                    correctIndex = 2,
                    explanation = "Net Score = 84 − (12 × 0.25) = 84 − 3 = 81.0."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_SCM
        ),

        // ==================== NTPC / CIL / AAI PEER PSU UNCOMMON CHAPTERS ====================

        "ob_change_od_counseling" to VisualLesson(
            topicId = "ob_change_od_counseling",
            topicTitle = "[NTPC / CIL / AAI · UNCOMMON] Organizational Change (Lewin, Kotter), OD Interventions & Executive Counseling",
            domain = "Organizational Behaviour & OD",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Large PSUs (NTPC, AAI, BHEL, CWC) constantly modernize into digital ERP and green energy. Organizational Change models (Kurt Lewin's 3-Step & Kotter's 8-Step) show how HR overcomes employee resistance, while OD Interventions (T-Groups, Survey Feedback, Grid OD) and Counseling keep teams healthy.",
            everydayAnalogy = "Everyday Analogy: Kurt Lewin's change model is like reshaping an ice sculpture—you must melt old habits first (Unfreeze), mold the new shape carefully (Change/Move), and cool it so the new habit locks in (Refreeze).",
            summary = "High-frequency NTPC ET-HR, CWC PG & AAI JE-HR chapter testing Kurt Lewin's Force-Field & 3-Step model, John Kotter's 8-Step sequence, OD Interventions (Sensitivity Training, Process Consultation, Appreciative Inquiry), and 3 Counseling styles.",
            detailedConceptText = "1. Kurt Lewin's Change Model (1947): Unfreezing (weaken status-quo restraining forces) → Moving/Changing (implement new behaviors) → Refreezing (institutionalize via rewards/policies). Also Force-Field Analysis (Driving Forces vs. Restraining Forces).\n2. John Kotter's 8-Step Change Model (Exact Sequence Tested!): 1. Establish Urgency → 2. Form Guiding Coalition → 3. Create Vision → 4. Communicate Vision → 5. Empower Action → 6. Generate Short-Term Wins → 7. Consolidate Gains → 8. Anchor in Culture.\n3. Key OD Interventions: Sensitivity Training / T-Groups (Kurt Lewin — unstructured lab training for self-awareness), Survey Feedback, Process Consultation (Edgar Schein — helps client diagnose own process), Grid OD (Blake & Mouton — 6 phases toward 9,9), Appreciative Inquiry (4-D Cycle: Discovery, Dream, Design, Destiny — focuses on strengths!).\n4. Employee Counseling Types: Directive (counselor advises/leads), Non-Directive / Client-Centered (Carl Rogers — empathetic listening so employee finds own solution), Cooperative/Participative (mutual problem-solving — ideal for PSU HR!).",
            diagramTitle = "Kurt Lewin 3-Step vs. Kotter 8-Step Change Architecture",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "Phase 1 — UNFREEZE (Kotter Steps 1–4): Create urgency, build guiding coalition, craft & communicate vision",
                "Phase 2 — CHANGE / MOVE (Kotter Steps 5–6): Remove obstacles, empower teams, celebrate quick short-term wins",
                "Phase 3 — REFREEZE (Kotter Steps 7–8): Consolidate improvements and anchor new workflows permanently in PSU culture",
                "OD Toolkit: T-Groups (Lewin) · Process Consultation (Schein) · Appreciative Inquiry 4-D (Cooperrider) · Non-Directive Counseling (Carl Rogers)"
            ),
            tableHeaders = listOf("OD / Change Tool", "Founder / Author", "Signature Exam Keyword"),
            tableRows = listOf(
                "3-Step & Force-Field|Kurt Lewin|Unfreeze → Change → Refreeze; Driving vs. Restraining",
                "8-Step Change|John Kotter|Step 1 = Sense of Urgency; Step 6 = Short-Term Wins",
                "Process Consultation|Edgar Schein|Consultant helps client diagnose & solve own workflow",
                "Appreciative Inquiry|David Cooperrider|4-D Cycle (Discovery, Dream, Design, Destiny) — strengths!",
                "Non-Directive Counseling|Carl Rogers|Client-centered active listening (employee solves)"
            ),
            workedStepByStepExample = "Worked NTPC / AAI Question:\nQuestion: Which OD intervention specifically focuses on discovering an organization's unique strengths rather than diagnosing problems?\nStep 1: Eliminate Process Consultation & Action Research (problem-focused).\nStep 2: Recall David Cooperrider's 4-D strengths-based model.\nStep 3: Lock 'Appreciative Inquiry'!",
            psuExampleTitle = "Managing ERP & Clean-Energy Transition in NTPC & AAI",
            psuExampleBody = "When NTPC transitions thermal plant staff to solar/green-hydrogen operations or AAI upgrades digital ATC HR systems, HR reduces change resistance by communicating urgency (Kotter Step 1), celebrating early pilot wins (Step 6), and offering Cooperative Counseling to mid-career staff.",
            formulasAndMnemonics = listOf(
                "Lewin = U-C-R (Unfreeze → Change → Refreeze) | Appreciative Inquiry = 4-D (Discovery, Dream, Design, Destiny)",
                "Counseling: Directive (HR leads) · Non-Directive (Carl Rogers — Employee leads) · Cooperative (Both partner)"
            ),
            examTraps = listOf(
                "TRAP: Step 1 of Kotter's 8-Step Model is 'Establishing a Sense of URGENCY' — NOT 'Creating a Vision' (Vision is Step 3)!",
                "TRAP: Process Consultation was authored by EDGAR SCHEIN (who also authored the 3-level Organizational Culture model: Artifacts, Espoused Values, Basic Assumptions)."
            ),
            flashcards = listOf(
                StudyFlashcard("What is Step 1 vs. Step 3 of John Kotter's 8-Step Change Model?", "Step 1 = Establish Sense of Urgency; Step 3 = Create a Vision.", "TRAP"),
                StudyFlashcard("Who pioneered Process Consultation & the 3-Level Culture Model?", "Edgar Schein.", "THEORIST"),
                StudyFlashcard("What are the 4 D's of Appreciative Inquiry (Cooperrider)?", "Discovery, Dream, Design, Destiny (focuses on strengths, not problems).", "OD"),
                StudyFlashcard("Who is the founder of Non-Directive (Client-Centered) Counseling?", "Carl Rogers.", "COUNSELING")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "According to John Kotter's 8-Step Change Model, what is the very FIRST step in leading organizational change?",
                    options = listOf("Creating a clear vision", "Forming a guiding coalition", "Establishing a sense of urgency", "Generating short-term wins"),
                    correctIndex = 2,
                    explanation = "Kotter's Step 1 is establishing a sense of urgency to overcome organizational complacency."
                ),
                QuickCheckItem(
                    question = "Which OD intervention uses the 4-D cycle (Discovery, Dream, Design, Destiny) to build on organizational strengths?",
                    options = listOf("Sensitivity Training", "Appreciative Inquiry", "Grid OD", "Survey Feedback"),
                    correctIndex = 1,
                    explanation = "Appreciative Inquiry (David Cooperrider) focuses on amplifying positive strengths via the 4-D cycle."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
        ),

        "ntpc_cil_mines_zero_neg" to VisualLesson(
            topicId = "ntpc_cil_mines_zero_neg",
            topicTitle = "[NTPC / CIL / AAI · UNCOMMON] Coal India Mines/OSHWC Safety & Zero-Negative 200Q/120Q Speed Playbook",
            domain = "Labour Codes & Legislation",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Both Coal India MT (Personnel & HR — 200 Qs) and AAI Junior Executive HR (120 Qs) have ZERO NEGATIVE MARKING! Knowing how to shift gears from cautious -0.25 exams (BHEL/CWC/CONCOR) to 100%-attempt speed exams—plus Coal India's Mines safety rules—unlocks massive cross-PSU leverage.",
            everydayAnalogy = "Everyday Analogy: Taking a zero-negative exam like CIL or AAI with cautious -0.25 habits is like leaving free bonus points on the table—you MUST answer every single question (100% attempt rate) using intelligent elimination on tough items.",
            summary = "Peer Maharatna/Miniratna differentiator covering Coal India Mines & OSHWC Safety provisions, NTPC Executive HR focus, and the 100%-attempt speed playbook for CIL (200Q/180m) & AAI (120Q/120m).",
            detailedConceptText = "1. Coal India MT (P&HR) Exam Blueprint: 200 Qs | 200 Marks | 180 Mins | ZERO NEGATIVE MARKING (Paper I: 100 Qs GA/Quant/Reas/Eng + Paper II: 100 Qs Professional HR/Labour Welfare/IR).\n2. AAI Junior Executive (HR) Blueprint: 120 Qs | 120 Marks | 120 Mins | ZERO NEGATIVE MARKING (60 Core HR/OB/Labour + 60 Eng/Reas/Quant/GA). Safe Cutoff ~98/120 (82%).\n3. Mines & Hazardous OSHWC Rules (CIL Uncommon Focus): Coal Mines Provident Fund (CMPF) integrated under Social Security framework; Minimum age for employment in mines = 18 YEARS (strictly no adolescents below 18 underground!); Weekly hours max 48 hrs; Women permitted in opencast mines (day/night with safeguards) and below-ground ONLY in technical/supervisory/managerial roles where continuous presence is not required.\n4. Zero-Negative CBT Strategy: Rule 1 — Zero blank bubbles at timer expiry! Rule 2 — First pass sweeps all sure-shots in 70% of allotted time; Rule 3 — Final 20% time solves flagged numericals + educated elimination on every remaining item.",
            diagramTitle = "Zero-Negative vs. -0.25 Negative PSU Strategy Switch",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Zero-Negative PSUs (Coal India MT-HR 200Q · AAI JE-HR 120Q): Mandatory 100% attempt rate! High cutoffs (79–84%); never leave a single question blank; use fast option elimination",
                "-0.25 Negative PSUs (BHEL ET-HR 240Q · CWC PG 200Q · CONCOR HR 100Q · NTPC 120Q): Accuracy > Volume! Skip pure wild guesses; only attempt 50-50 narrowed eliminations",
                "Mines Special Provisions (OSHWC Code 2020): Minimum age = 18 yrs; Safety Committee ≥100 mine workers; Welfare Officer ≥500 mine workers (or as notified under Code)"
            ),
            tableHeaders = listOf("PSU HR Exam", "Questions / Time", "Negative Marking & Strategy"),
            tableRows = listOf(
                "Coal India MT (HR)|200 Qs / 180 Mins|ZERO Negative → 100% Attempt; Target 158+/200",
                "AAI JE (HR)|120 Qs / 120 Mins|ZERO Negative → 100% Attempt; Target 98+/120",
                "BHEL ET (HR) 2026–27|240 Qs / 150 Mins|-0.25 Neg → 37.5 sec/Q speed + accuracy; Target 178+/240",
                "NTPC ET (HR)|120 Qs / 120 Mins|-0.25 Neg → Deep UGC-NET Code 55 rigor; Target 92+/120"
            ),
            workedStepByStepExample = "Worked Expected-Value Check (Zero Negative):\nWith 16 tough questions left in the final 4 minutes of Coal India MT (HR), even eliminating 1 wrong option raises random accuracy to 33% → +5.3 FREE extra marks with ZERO downside penalty!",
            psuExampleTitle = "Leveraging One Common HR Core Across 6 PSU Exams",
            psuExampleBody = "Because 65–75% of the HR syllabus (4 Labour Codes, IR, HRM, OB, HRD) is IDENTICAL across BHEL, CWC, CONCOR, NTPC, Coal India, and AAI, mastering the 16 '[COMMON · ALL PSU HR]' chapters first lets you pivot into any exam by adding just 2–5 '[UNCOMMON]' chapters!",
            formulasAndMnemonics = listOf(
                "Mines Minimum Age (OSHWC) = 18 Years (Strict) | Zero-Negative Exams = Coal India & AAI (100% Attempt!)",
                "Cross-PSU Leverage: 16 Common Chapters (~70% marks) + Exam-Specific Uncommon Chapters (~30% rank-maker)"
            ),
            examTraps = listOf(
                "TRAP: Under OSHWC Code 2020, NO person below 18 YEARS of age is permitted to work in a mine (higher than the 14-year general child-labour floor)!",
                "TRAP: Leaving 15 questions blank in AAI or Coal India throws away ~4–6 free marks in an exam with zero negative penalty."
            ),
            flashcards = listOf(
                StudyFlashcard("Which two major PSU HR exams have ZERO negative marking?", "Coal India MT (P&HR) (200 Qs) and AAI Junior Executive (HR) (120 Qs).", "STRATEGY"),
                StudyFlashcard("Minimum age for working in a mine under OSHWC Code 2020?", "18 years strictly (no adolescents below 18 allowed in mines).", "STATUTE"),
                StudyFlashcard("Coal India MT (P&HR) Paper I vs. Paper II split?", "200 Qs total in 180 mins: 100 Paper-I (GA/Quant/Reas/Eng) + 100 Paper-II (Professional HR/IR).", "EXAM CUE")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the OSHWC Code 2020, what is the minimum age for employment in a mine?",
                    options = listOf("14 years", "15 years", "16 years", "18 years"),
                    correctIndex = 3,
                    explanation = "Section 70 of the OSHWC Code 2020 strictly prohibits employing any person below 18 years of age in a mine."
                ),
                QuickCheckItem(
                    question = "Which of the following pairs of PSU HR CBT exams carries ZERO negative marking?",
                    options = listOf("BHEL ET-HR & CONCOR HR", "Coal India MT (HR) & AAI JE (HR)", "CWC MT & NTPC ET-HR", "BHEL ET-HR & CWC MT"),
                    correctIndex = 1,
                    explanation = "Both Coal India Limited MT (P&HR) and AAI Junior Executive (HR) have zero negative marking, making 100% attempt strategy optimal."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_BHEL
        ),

        "hr_payroll_ctc_tax_2025" to VisualLesson(
            topicId = "hr_payroll_ctc_tax_2025",
            topicTitle = "[COMMON · ALL PSU HR] Payroll Formulas, CTC Architecture & Income-tax Act 2025 (Sec 392 / Form 130)",
            domain = "HRM & Strategic HR",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: Payroll turns attendance and CTC components into take-home salary, while TDS under the Income-tax Act 2025 (effective 1 April 2026) renumbered classic payroll forms and sections (Section 192 → 392, Form 16 → Form 130, Form 24Q → Form 138, Form 12BB → Form 124).",
            everydayAnalogy = "Everyday Analogy: Think of Gross Salary as the total bill on a restaurant receipt, Net Salary as what hits your bank after PF/PT/TDS, and CTC as the employer's total cost including kitchen overhead (employer PF, Admin, EDLI, ESI, Gratuity provision).",
            summary = "Bridges hands-on Indian Payroll Accounting with the Income-tax Act 2025 (effective 1 Apr 2026), LOP divisor rules (30 vs 31 vs 26 days), Off-roll/Apprentice/FTC CTC models, Worked Monthly Payslip & Full-and-Final (F&F) Settlement.",
            detailedConceptText = "1. Five Core Payroll Formulas:\n• Gross Salary = Basic + HRA + Allowances (all earnings before deductions).\n• Net Salary = Gross Salary − Employee Deductions (PF, ESI, PT, TDS, canteen/loan recoveries).\n• CTC (Cost to Company) = Gross + Employer Contributions (EPF 3.67% + EPS 8.33% + PF Admin 0.5% + EDLI 0.5% + Employer ESI 3.25% + Gratuity Provision 4.81% of Basic + Insurance).\n• Earned Salary = Standard Salary × (Paid Days − LOP) ÷ Days in Month (Arrears typically use a 30-day basis).\n• Overtime Rate = (Monthly Pay ÷ 30 ÷ 8) × 2 × Overtime Hours.\n2. LOP Divisor Impact (₹30,000 Monthly Pay in a 31-Day Month):\n• 30-day fixed divisor = ₹1,000.00/day | Actual 31-day divisor = ₹967.74/day | 26 working-day divisor = ₹1,153.85/day.\n3. Income-tax Act 2025 Renaming (Effective 1 Apr 2026):\n• TDS on Salary = Section 392 (was Sec 192) · Annual Certificate = Form 130 (was Form 16, Form 16 still applies for FY 2025-26) · Employee Tax Declaration = Form 124 (was Form 12BB) · Quarterly TDS Return = Form 138 (was Form 24Q: 31 Jul, 31 Oct, 31 Jan, 31 May) · Zero-Tax Rebate = Section 157 (was Sec 87A).\n4. New Tax Regime (Default, FY 2026-27): Standard Deduction ₹75,000 (Old: ₹50,000); Rebate makes taxable income up to ₹12L (~₹12.75L salary) tax-free; Employer NPS up to 14% of Basic+DA exempt; 4% Health & Education Cess; Professional Tax deductible under both regimes.",
            diagramTitle = "Monthly Payroll Cycle & Income-tax Act 2025 Flow",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Cut-off (~25th): Freeze attendance, LOP, overtime, joiners, leavers & Form 124 tax declarations",
                "2. Process & Validate: Compute Earned Gross, 50% Wage check, PF (₹25k cap), ESI (₹21k cap), PT & Sec 392 TDS",
                "3. Pay by 7th: Credit net salaries & issue payslips (F&F within 2 working days of exit)",
                "4. Remit Dues: TDS challan by 7th · PF ECR & ESIC by 15th · PT/LWF per state schedule",
                "5. Tax Filings: Quarterly Form 138 (31 Jul/Oct/Jan/May) & Annual Form 130 certificate by 15 June"
            ),
            tableHeaders = listOf("Income-tax Purpose", "Old Act 1961", "Income-tax Act 2025 (1 Apr 2026+)"),
            tableRows = listOf(
                "TDS on Salary|Section 192|Section 392",
                "Annual TDS Certificate|Form 16 (till FY 25-26)|Form 130 (due 15 June)",
                "Employee Tax Declaration|Form 12BB|Form 124 (regime & deductions)",
                "Quarterly Salary TDS Return|Form 24Q|Form 138 (31 Jul/Oct/Jan/May)",
                "Rebate (Tax Nil ≤ ₹12L taxable)|Section 87A (old ₹5L)|Section 157 (~₹12.75L salary nil tax)"
            ),
            workedStepByStepExample = "Worked Payroll Slip & CTC + F&F Settlement:\nA. Monthly Payslip (Gujarat): Basic ₹20,000 + HRA ₹10,000 + Special Allowance ₹10,000 = Gross ₹40,000 (50% wage rule satisfied). Deductions: Employee PF (12% × ₹20k) = ₹2,400 + Gujarat PT = ₹200 + TDS = ₹0 → Net Pay = ₹37,400. Employer Cost (CTC): ₹40,000 + Er PF ₹2,400 (EPS ₹1,666 + EPF ₹734) + Admin 0.5% (₹100) + EDLI 0.5% (₹100) + Gratuity 4.81% (₹962) = ₹43,562/month.\nB. Full & Final Settlement (Exit 20 Nov 2026, 6 yrs 4 mos service, 30d notice short): Pending Salary 20d = ₹26,667 + Leave Encashment 10d (₹20k÷30×10) = ₹6,667 + Gratuity (₹20k×15÷26×6) = ₹69,231 − Notice Recovery 30d (₹40,000) − PF 12% on ₹13,333 (₹1,600) − PT (₹200) = Net F&F ₹60,765 (payable within 2 working days).",
            psuExampleTitle = "Old vs. New Regime & HRA Exemption Formula Check",
            psuExampleBody = "On ₹18,00,000 salary under New Regime (2026-27): Taxable = ₹18,00,000 − ₹75,000 = ₹17,25,000. Slab tax = ₹20,000 (4–8L @ 5%) + ₹40,000 (8–12L @ 10%) + ₹60,000 (12–16L @ 15%) + ₹25,000 (1.25L @ 20%) = ₹1,45,000 + 4% Cess (₹5,800) = ₹1,50,800/yr (~₹12,567/mo TDS). Under Old Regime, HRA exemption = least of: Actual HRA, Rent Paid − 10%(Basic+DA), or 50% metro / 40% non-metro.",
            formulasAndMnemonics = listOf(
                "Income-tax 2025 Numbers: Sec 192→392 · Form 16→130 · Form 12BB→124 · Form 24Q→138 · Sec 87A→157",
                "Monthly Deadlines: 7th (Salary & TDS Deposit) · 15th (PF ECR & ESIC) · 25th (Attendance Cut-off)"
            ),
            examTraps = listOf(
                "TRAP: Form 16 remains valid for FY 2025-26; Form 130 applies from FY 2026-27 onwards under the Income-tax Act 2025!",
                "TRAP: Leave encashment is exempt up to ₹25 lakh on retirement/resignation for private staff; Employer NPS up to 14% of (Basic+DA) is exempt under New Regime."
            ),
            flashcards = listOf(
                StudyFlashcard("What replaced Form 16, Form 24Q & Sec 192 under Income-tax Act 2025?", "Form 16 → Form 130 · Form 24Q → Form 138 · Sec 192 → Sec 392 · Form 12BB → Form 124.", "TAX 2025"),
                StudyFlashcard("New Regime Standard Deduction & zero-tax rebate limit (2026-27)?", "₹75,000 Standard Deduction; nil tax up to ₹12L taxable income (~₹12.75L salary) u/s 157.", "THRESHOLD"),
                StudyFlashcard("Exact CTC formula vs Gross & Net Salary?", "Net = Gross − Deductions; CTC = Gross + Er PF/EPS/Admin/EDLI/ESI + Gratuity provision (4.81%).", "FORMULA")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the Income-tax Act 2025 (effective 1 April 2026), what replaced Form 16 and Section 192 for salary TDS?",
                    options = listOf("Form 124 and Section 157", "Form 130 and Section 392", "Form 138 and Section 192", "Form 130 and Section 87A"),
                    correctIndex = 1,
                    explanation = "Section 392 governs salary TDS, Form 130 is the annual TDS certificate (due 15 June), Form 124 is declaration, and Form 138 is quarterly return."
                ),
                QuickCheckItem(
                    question = "An employee resigns after 6 years 4 months with Basic ₹20,000, Gross ₹40,000, and 10 days EL. What is the Gratuity component?",
                    options = listOf("₹60,000", "₹69,231", "₹80,769", "₹1,20,000"),
                    correctIndex = 1,
                    explanation = "Completed years = 6 (4 months < 6). Gratuity = (15 ÷ 26) × 20,000 × 6 = ₹69,231."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
        ),

        "hr_statutory_forms_compliance_2026" to VisualLesson(
            topicId = "hr_statutory_forms_compliance_2026",
            topicTitle = "[COMMON · ALL PSU HR] Statutory Rates (PF ₹25k Ceiling), PT/LWF, DPDP Act 2023 & Forms Calendar",
            domain = "Labour Codes & Legislation",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: HR compliance boils down to two halves — exact contribution rates/ceilings (updated in Sep–Nov 2026!) and filing the right forms, registers, and data-privacy protections before their monthly/quarterly/annual deadlines.",
            everydayAnalogy = "Everyday Analogy: Think of monthly compliance like an airline pre-flight checklist: salary & TDS leave by the 7th, PF ECR & ESIC take off by the 15th, and quarterly Form 138 / annual Bonus keep the statutory licence clean.",
            summary = "Consolidates Nov 2026 statutory rates (PF ₹25,000 ceiling, EDLI ₹125 max, ESIC ₹21,000), Sep 2026 split calculation, PT/LWF state snapshots, DPDP Act 2023 & Rules Nov 2025 (13 May 2027 duties / ₹250 Cr fine), and the complete Compliance Forms & 7 Registers checklist.",
            detailedConceptText = "1. Updated Nov 2026 Statutory Numbers:\n• PF (20+ staff): Employee 12%, Employer 12% (EPS 8.33% + EPF 3.67%) + Admin 0.5% + EDLI 0.5% (max ₹125/mo, benefit ₹2.5L–₹7L) up to ₹25,000 wage ceiling from 17 Sep 2026 (S.O. 5109(E)); Govt adds 1.16% EPS up to ₹15k.\n• Sep 2026 Transition: 1–16 Sep on ₹15k ceiling + 17–30 Sep on ₹25k ceiling, filed in one ECR (ESIC rounds up to next ₹1; PF to nearest ₹1).\n• ESIC (10+ staff; 20 in some states): Emp 0.75% + Er 3.25% on wages ≤ ₹21,000 (₹25,000 PwD); Emp share nil if daily wage ≤ ₹176.\n• Bonus: 8.33% min to 20% max (wages ≤ ₹21k, 30+ days worked, due within 8 months / 30 Nov for March FY).\n2. Professional Tax (PT) & LWF:\n• PT capped at ₹2,500/year Constitutionally; Gujarat = Nil ≤₹12k, ₹200/mo above (₹2,400/yr); Maharashtra Men = Nil ≤₹7.5k, ₹175 (7,501–10k), ₹200/mo & ₹300 Feb (₹2,500/yr); Maharashtra Women = Nil ≤₹25k; UP = Nil PT; TN/Kerala = Half-yearly.\n• LWF: Small fixed employee + employer shares in states like MH, GJ, KA, TN, WB.\n3. DPDP Act 2023 & DPDP Rules (Nov 2025):\n• Employer = Data Fiduciary; Candidate/Employee = Data Principal; Board began 2025; Core employer duties start 13 May 2027.\n• 6 HR Duties: Plain-language Notice & Purpose, Need-based Employment Use, Security/Encryption/Access logs, Vendor DP clauses (payroll/BGV/HRMS), Breach plan, Record Deletion. Penalty up to ₹250 crore!\n4. Key Forms & 7 Mandatory Registers:\n• PF: Form 11 (decl.), ECR, Form 19 (settlement), Form 10C (EPS withdrawal), Form 13 (transfer).\n• Registers: Employee/Muster Roll, Wage, Overtime, Leave, Deductions & Advances, Accident & Safety, Contractor/Contract-worker records (Labour Codes promote electronic One Registration, One Licence, One Return).",
            diagramTitle = "Monthly, Quarterly & Annual HR Compliance Calendar",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "25th of Month: Payroll attendance, LOP, overtime & contract worker inputs freeze",
                "By 7th Next Month: Monthly Salary disbursement (Code on Wages) + TDS deposit with TAN",
                "By 15th Next Month: PF combined ECR + ESIC monthly contribution & return",
                "Month End / State Schedule: Professional Tax (≤₹2,500/yr) & Labour Welfare Fund (LWF)",
                "Quarterly (31 Jul/Oct/Jan/May): Form 138 TDS Return | Annual: Form 130 (15 Jun) & Bonus (30 Nov)"
            ),
            tableHeaders = listOf("Compliance Item", "Rates / Threshold (Nov 2026)", "Due Date / Key Rule"),
            tableRows = listOf(
                "EPF / EPS / EDLI|12% Emp + 12% Er + 0.5% Admin + 0.5% EDLI|Ceiling ₹25,000 (17 Sep 2026+); ECR due 15th",
                "ESIC|0.75% Emp + 3.25% Er (≤₹21k; ₹25k PwD)|Emp nil if daily wage ≤₹176; due 15th",
                "Professional Tax (PT)|Constitutional cap ₹2,500/yr|MH Men ₹2,500; Women Nil ≤₹25k; UP Nil",
                "DPDP Act 2023|Employer = Fiduciary; Staff = Principal|Core duties 13 May 2027; penalties ≤₹250 Cr",
                "PF Key Forms|Form 11 / ECR / 19 / 10C / 13|Plus 7 electronic registers & Shops & Est. display"
            ),
            workedStepByStepExample = "Worked Compliance Calculation (₹20,000 PF Wages & ₹18,000 ESIC Wages):\nStep 1 (PF on ₹20k wages, within ₹25k ceiling): Employee 12% = ₹2,400. Employer 12% = ₹2,400 split as EPS 8.33% (₹1,666) + EPF 3.67% (₹734). Separate Admin 0.5% = ₹100; EDLI 0.5% = ₹100. Employer Total = ₹2,600.\nStep 2 (ESIC on ₹18k): Employee 0.75% = ₹135 + Employer 3.25% = ₹585 = ₹720 total.\nStep 3 (Rounding Rule): PF rounds to nearest ₹1; ESIC rounds UP to next ₹1.",
            psuExampleTitle = "PSU Payroll Audit & DPDP Vendor Readiness",
            psuExampleBody = "During a PSU HR audit before 13 May 2027 DPDP enforcement, the HR Compliance Officer verifies: (1) BGV, payroll & HRMS vendors have signed Data Processing addenda, (2) PF ECR split for Sep 2026 correctly capped 1–16 Sep at ₹15,000 and 17–30 Sep at ₹25,000, and (3) Shops & Establishments certificates are renewed and displayed per state.",
            formulasAndMnemonics = listOf(
                "Monthly Dates Mnemonic: 7th (Pay + TDS) → 15th (PF + ESI) → Month-end (PT)",
                "Form 138 Quarters: 31 Jul · 31 Oct · 31 Jan · 31 May | Form 130: 15 June | Bonus: 30 Nov"
            ),
            examTraps = listOf(
                "TRAP: Under DPDP Act 2023, the employer is the DATA FIDUCIARY (not Processor), employees are DATA PRINCIPALS, and security failures risk penalties up to ₹250 crore!",
                "TRAP: PF rounds to NEAREST rupee, whereas ESIC rounds UP to the NEXT rupee!"
            ),
            flashcards = listOf(
                StudyFlashcard("EPF/EPS/EDLI ceiling from 17 Sep 2026 & new max EDLI premium?", "₹25,000 wage ceiling (S.O. 5109(E)); EDLI 0.5% max = ₹125/month (up from ₹75).", "NOV 2026"),
                StudyFlashcard("DPDP Act 2023 roles, core duty date & maximum penalty?", "Employer = Data Fiduciary, Employee = Data Principal; Core duties 13 May 2027; Max ₹250 Cr.", "STATUTE"),
                StudyFlashcard("Quarterly Form 138 & Annual Form 130 due dates?", "Form 138: 31 Jul, 31 Oct, 31 Jan, 31 May | Form 130: 15 June.", "DATES")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "With the ₹25,000 PF wage ceiling effective 17 Sep 2026, what is the maximum monthly employer EDLI contribution (0.5%)?",
                    options = listOf("₹75", "₹105", "₹125", "₹250"),
                    correctIndex = 2,
                    explanation = "0.5% of the ₹25,000 ceiling equals ₹125 per month (up from ₹75 at the old ₹15,000 ceiling)."
                ),
                QuickCheckItem(
                    question = "Under the Digital Personal Data Protection (DPDP) Act 2023, an employer collecting staff payroll & BGV data is legally classified as:",
                    options = listOf("Data Principal", "Data Fiduciary", "Consent Manager Only", "Appellate Authority"),
                    correctIndex = 1,
                    explanation = "Under DPDP Act 2023, the employer determining the purpose/means of processing is the Data Fiduciary; employees are Data Principals."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_LABOUR
        ),

        "hr_contract_staffing_apprenticeship" to VisualLesson(
            topicId = "hr_contract_staffing_apprenticeship",
            topicTitle = "[COMMON · ALL PSU HR] Contract Labour (OSHWC), Staffing Billing & Apprenticeship (NAPS/NATS)",
            domain = "Labour Codes & Legislation",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: PSUs and enterprises use two distinct non-regular models — Off-Roll Staffing Partners (contract workers supervised daily at the plant) and Apprentices (trainees under the Apprentices Act 1961 who earn stipends subsidized via NAPS/NATS DBT).",
            everydayAnalogy = "Everyday Analogy: Hiring via a Staffing Partner is like leasing a chauffeured fleet—you direct the daily route, the vendor pays salary/PF/ESI and invoices CTC + fee + GST, yet the law holds YOU answerable if the vendor defaults. An Apprentice is an on-site student trainee—no PF/ESI, paid a stipend.",
            summary = "Master the triangular Principal Employer–Contractor–Worker liability chain, 4 Staffing Billing Models (Cost-plus, Fixed fee, Per-day, Lump sum), Apprentices Act 1961 thresholds (2.5%–15% quota, 6m–3y), and NAPS vs. NATS government DBT rules.",
            detailedConceptText = "1. Triangular Staffing Model (Principal Employer ↔ Staffing Partner ↔ Worker):\n• Principal Employer (Client): Must hire ONLY a licensed contractor (mandatory at ≥50 contract workers under OSHWC Code), provide drinking water, toilets & canteen, and pay wages if the contractor defaults (recoverable from contractor).\n• Contractor (Staffing Partner): Holds OSHWC licence, pays state minimum wages on time, remits PF & ESI, maintains muster/wage registers, issues payslips.\n• OSHWC Restriction: Contract labour is prohibited in CORE activities unless incidental, sudden volume spike, or normal industry practice.\n2. Four Staffing Invoice & Billing Models:\n• Cost-Plus (CTC + Fee %): CTC + service fee (e.g. 4%) + 18% GST − employee recoveries (e.g., canteen).\n• Fixed Fee Per Head: Stipend/wages + insurance + fixed fee (e.g. ₹600) + 18% GST (standard for apprentices).\n• Per-Day / Per-Hour Rate: Agreed rate × shifts/hours (security, casual, housekeeping).\n• Lump Sum / Project: Fixed milestone fee.\n3. Apprentices Act 1961 & NAPS vs NATS:\n• Legal Status: Apprentice is a TRAINEE, NOT an employee (signs registered contract, 6 months–3 years, 2.5%–15% workforce band).\n• Stipend vs Salary: Receives Stipend (NO PF, NO ESI, NO Gratuity; covered by accident policy & Act leave).\n• NAPS (PM-NAPS, Min. of Skill Dev): Trade apprentices; Govt pays 25% of stipend CAPPED at ₹1,500/month via DBT directly to apprentice (employer ≥75%; DBT NEVER billed to client!).\n• NATS (Min. of Education): Graduate/Diploma apprentices; Govt shares ~50% up to category cap.",
            diagramTitle = "Triangular Staffing Responsibility & Invoice Flow",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Client (Principal Employer) ↔ Staffing Partner: Contract + Monthly Invoice (CTC + Fee + 18% GST − Recoveries)",
                "2. Client → Off-Roll Worker: Day-to-day work supervision, safety & site welfare facilities",
                "3. Staffing Partner → Worker: Legal employment, minimum wages, payslips, PF & ESIC compliance",
                "4. Principal Employer Failsafe: If contractor defaults on wages/PF, Client is legally liable first!",
                "5. Apprenticeship Track: Trainee contract (6m–3y) → Stipend (no PF/ESI) + NAPS DBT (max ₹1,500 straight to trainee)"
            ),
            tableHeaders = listOf("Parameter", "Off-Roll Contract Worker", "Apprentice (Apprentices Act 1961)"),
            tableRows = listOf(
                "Legal Status|Employed by Staffing Partner (OSHWC ≥50)|Trainee under registered contract (NOT employee)",
                "Remuneration|Salary / Wages (State Min Wage applies)|Stipend (Minimum Rules schedule)",
                "PF, ESI & Gratuity|Mandatory if within wage ceiling|NOT applicable (Accident cover + Act leave only)",
                "Workforce / Duration|Prohibited in Core Activities|2.5%–15% of total workforce; 6 months–3 years",
                "Govt Subsidy / DBT|None|NAPS: 25% capped ₹1,500 DBT | NATS: ~50% cap"
            ),
            workedStepByStepExample = "Worked Billing Checks (From Payroll Sheets):\nA. Off-Roll Invoice: Std Gross ₹17,396 → Earned Gross ₹22,615 (incl. ₹5,219 arrears) → Net Pay ₹19,062 → CTC ₹26,000. Client Invoice = CTC ₹26,000 + 4% Fee (₹1,040) = ₹27,040 + 18% GST (₹4,867.20) − Canteen Recovery (₹896) = ₹31,011.20.\nB. Apprentice Billable Sheet: Base Stipend ₹14,500 × 28 ÷ 30 = ₹13,534 + Overtime ₹1,433.50 = ₹14,967.50. Under NAPS, 25% of ₹14,500 = ₹3,625, CAPPED at ₹1,500 DBT paid directly by Govt → Employer stipend cost = ₹13,467.50 + Insurance ₹150 + Fixed Fee ₹600 + 18% GST = ₹16,776.70.",
            psuExampleTitle = "PSU Depot Contract Audit & Apprentice Compliance",
            psuExampleBody = "At a CONCOR or CWC logistics hub engaging 65 contract loaders and 18 ITI apprentices, HR audits contractor PF/ESIC challans monthly (preventing principal-employer liability under OSHWC ≥50 rules) and excludes the ₹1,500 NAPS DBT government share from vendor reimbursement invoices.",
            formulasAndMnemonics = listOf(
                "Off-Roll Invoice = (CTC + Fee) × 1.18 − Canteen Recovery | NAPS DBT = min(25% Stipend, ₹1,500/mo)",
                "Apprenticeship Band = 2.5% to 15% of workforce | Tenure = 6 months to 3 years | No PF/ESI/Gratuity"
            ),
            examTraps = listOf(
                "TRAP: Under PM-NAPS, Govt DBT is 25% of stipend CAPPED at ₹1,500/month — never calculate uncapped 25% on ₹14,500 (which would wrongly give ₹3,625) and never bill DBT to a client!",
                "TRAP: Apprentices are NOT 'employees' under PF, ESIC, or Gratuity Acts!"
            ),
            flashcards = listOf(
                StudyFlashcard("NAPS (PM-NAPS) vs. NATS Ministry & Government Share?", "NAPS (MSDE): Trade apprentices, 25% capped ₹1,500 DBT. NATS (Min. of Education): Grad/Diploma, ~50% cap.", "STAFFING"),
                StudyFlashcard("Workforce quota & statutory PF/ESI rules for Apprentices?", "2.5%–15% of total workforce (6m–3y); stipend paid, NO PF, ESI, or Gratuity.", "STATUTE"),
                StudyFlashcard("Who bears primary statutory liability if a staffing contractor defaults on wages?", "The Client (Principal Employer) must pay wages first and recover from the contractor.", "TRAP")
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the PM-NAPS apprenticeship scheme, if a trade apprentice's monthly stipend is ₹14,500, what is the maximum Government DBT share?",
                    options = listOf("₹1,500 (capped)", "₹3,625 (full 25%)", "₹7,250 (50%)", "₹0 (only NATS pays DBT)"),
                    correctIndex = 0,
                    explanation = "Under PM-NAPS, the Government pays 25% of the stipend CAPPED at ₹1,500/month directly to the apprentice via DBT."
                ),
                QuickCheckItem(
                    question = "Which statutory benefits are normally NOT applicable to an apprentice engaged under the Apprentices Act 1961?",
                    options = listOf("Stipend and weekly holidays", "EPF, ESIC, and Gratuity", "Safety & accident cover", "Registered apprenticeship contract"),
                    correctIndex = 1,
                    explanation = "An apprentice is legally a trainee rather than an employee, so EPF, ESIC, and Gratuity do not apply."
                )
            ),
            bundledImageKey = VisualMediaCatalog.KEY_LABOUR
        )
    )

    /**
     * Curated active-recall flashcards for the original preloaded lessons in CurriculumCatalog,
     * plus smart synthesis from formulas, exam traps, and matrix rows for any AI/custom lesson
     * so EVERY chapter always offers 3–4 crisp Flip-to-Reveal Flashcards.
     */
    val curatedFlashcardsByTopicId: Map<String, List<StudyFlashcard>> = mapOf(
        "labour_four_codes_map" to listOf(
            StudyFlashcard("How many central Acts merge into each of the 4 New Labour Codes?", "Wages = 4 · IR = 3 · Social Security = 9 · OSHWC = 13 (Total = 29 Acts).", "MNEMONIC"),
            StudyFlashcard("Which Labour Code absorbs the Payment of Gratuity Act?", "Code on Social Security, 2020 (NOT Code on Wages!).", "TRAP"),
            StudyFlashcard("Explain the 50% 'Wages' cap rule across the 4 Labour Codes.", "If excluded allowances (HRA, conveyance, bonus) exceed 50% of total pay, the excess is added back to 'Wages' for PF & Gratuity.", "FORMULA"),
            StudyFlashcard("New Standing Orders & Contract Labour headcount triggers?", "Standing Orders / Ch. X = 300 workers (was 100); Contract Labour = 50 workers (was 20).", "THRESHOLD")
        ),
        "labour_code_wages_2019" to listOf(
            StudyFlashcard("Full & final wage settlement deadline on resignation/dismissal?", "Within 2 working days under Section 17(2) of Code on Wages 2019.", "STATUTE"),
            StudyFlashcard("Maximum total authorized wage deductions cap?", "Flat 50% of wages (old 75% cooperative society exception removed!).", "TRAP"),
            StudyFlashcard("Statutory Bonus range & set-on/set-off period?", "Minimum 8.33% (or ₹100) to Maximum 20%; set-on/set-off for 4 accounting years.", "FORMULA"),
            StudyFlashcard("Claims limitation period under Code on Wages 2019?", "Uniform 3 years (extended from 6 months–1 year); Inspectors renamed Inspector-cum-Facilitators.", "EXAM CUE")
        ),
        "labour_ir_code_2020" to listOf(
            StudyFlashcard("Sole Negotiating Union vs. Negotiating Council percentages?", "≥51% support = Sole Negotiating Union; if none hits 51%, unions with ≥20% form Negotiating Council.", "THRESHOLD"),
            StudyFlashcard("Worker Re-skilling Fund employer contribution under IR Code 2020?", "15 days' last drawn wages per retrenched worker credited within 45 days.", "STATUTE"),
            StudyFlashcard("When is mass casual leave legally classified as a 'Strike'?", "When 50% or more workers take concerted casual leave on a given day.", "TRAP"),
            StudyFlashcard("What replaced Labour Courts under IR Code 2020?", "Two-member Industrial Tribunals (1 Judicial Member + 1 Administrative Member).", "EXAM CUE")
        ),
        "labour_social_security_2020" to listOf(
            StudyFlashcard("EPF/EPS/EDLI wage ceiling effective 17 Sep 2026 & new max EDLI charge?", "₹25,000 wage ceiling (up from ₹15,000); EDLI 0.5% max = ₹125/mo (up from ₹75). ESIC stays ₹21,000.", "NOV 2026"),
            StudyFlashcard("Exact Payment of Gratuity formula for non-seasonal staff?", "(15 ÷ 26) × Last Drawn (Basic + DA) × Completed Years (>6 months rounds up).", "FORMULA"),
            StudyFlashcard("Fixed-Term Employee (FTE) Gratuity qualifying period?", "1 year of continuous service (vs. 5 years for regular employees; 3 years for journalists).", "STATUTE"),
            StudyFlashcard("Maternity Benefit leave duration & qualifying working days?", "80 days worked in past 12 months; 26 weeks (1st & 2nd child) / 12 weeks (3rd+ or adopting); Crèche at ≥50 staff.", "THRESHOLD"),
            StudyFlashcard("Aggregator contribution to Gig & Platform Workers Fund?", "1%–2% of annual turnover, capped at 5% of total payouts to gig workers.", "NEW CODE")
        ),
        "ir_dispute_machinery" to listOf(
            StudyFlashcard("Audi Alteram Partem vs. Nemo Judex in Causa Sua?", "Audi Alteram Partem = Hear the other side; Nemo Judex = No one shall judge their own cause (no bias).", "NATURAL JUSTICE"),
            StudyFlashcard("Douglas McGregor's 4 'Hot Stove Rule' pillars?", "Advance Warning, Immediate, Consistent, and Impersonal discipline.", "THEORIST"),
            StudyFlashcard("Exact Domestic Enquiry 7-step sequence (P-C-E-A-H-S-O)?", "Preliminary Enquiry → Charge Sheet → Explanation → Appoint EO → Hearing → Show-Cause Notice → Speaking Order.", "FLOW")
        ),
        "hrm_performance_appraisal" to listOf(
            StudyFlashcard("Paired Comparison formula for N employees?", "N(N − 1) ÷ 2 (e.g., 10 employees = 45 pairs).", "FORMULA"),
            StudyFlashcard("What does BARS combine?", "Critical Incident behavioral anchors + Graphic Rating Scale (Smith & Kendall).", "CONCEPT"),
            StudyFlashcard("Halo Effect vs. Horn Effect vs. Central Tendency?", "Halo = 1 good trait inflates all; Horn = 1 bad trait lowers all; Central Tendency = everyone rated average.", "TRAP"),
            StudyFlashcard("What do Assessment Centers primarily evaluate?", "FUTURE LEADERSHIP POTENTIAL (not just past performance) via In-Basket & Leaderless GD.", "EXAM CUE")
        ),
        "ob_motivation_theories" to listOf(
            StudyFlashcard("Vroom's Expectancy Theory equation?", "Motivation Force = Expectancy (E→P) × Instrumentality (P→O) × Valence (Value).", "FORMULA"),
            StudyFlashcard("In Herzberg's theory, what is the opposite of 'Satisfaction'?", "'NO Satisfaction' (NOT Dissatisfaction — Hygiene prevents dissatisfaction; Motivators drive satisfaction).", "TRAP"),
            StudyFlashcard("Alderfer's ERG Theory unique principle?", "Frustration-Regression (blocked higher need causes regression to lower need; multiple needs act together).", "THEORIST"),
            StudyFlashcard("What risk level do McClelland's high-nAch individuals prefer?", "MODERATE (50-50 calculated) risk — neither too easy nor pure gambling.", "TRAP")
        ),
        "hrd_training_evaluation" to listOf(
            StudyFlashcard("Kirkpatrick's 4 Levels + Jack Phillips' 5th Level?", "L1 Reaction → L2 Learning → L3 Behavior (On-job transfer) → L4 Results → L5 ROI (Phillips).", "FLOW"),
            StudyFlashcard("Phillips Training ROI % formula?", "[(Monetary Benefits − Training Cost) ÷ Training Cost] × 100.", "FORMULA"),
            StudyFlashcard("McGehee & Thayer's 3-Level Training Needs Analysis (TNA)?", "Organizational Analysis · Task/Operational Analysis · Person Analysis.", "CONCEPT")
        ),
        "mkt_stp_7ps_services" to listOf(
            StudyFlashcard("Booms & Bitner's 3 extended Ps for Services Marketing?", "People, Process, and Physical Evidence (added to Product, Price, Place, Promotion).", "CWC PG"),
            StudyFlashcard("4 IHIP Characteristics of Services?", "Intangibility, Heterogeneity (Variability), Inseparability, Perishability.", "MNEMONIC"),
            StudyFlashcard("Expand SERVQUAL's 5 RATER dimensions.", "Reliability, Assurance, Tangibles, Empathy, Responsiveness (Parasuraman, Zeithaml & Berry).", "EXAM CUE")
        ),
        "scm_warehousing_eoq_abc" to listOf(
            StudyFlashcard("Economic Order Quantity (EOQ) formula & equilibrium rule?", "EOQ = √(2DS ÷ H). At EOQ, Annual Ordering Cost = Annual Holding Cost.", "FORMULA"),
            StudyFlashcard("ABC vs. VED vs. HML vs. FSN basis?", "ABC = Annual Usage Value; VED = Criticality; HML = Unit Price; FSN = Movement Speed.", "CWC PG"),
            StudyFlashcard("Reorder Point (ROP) formula & FEFO meaning?", "ROP = (Daily Demand × Lead Time) + Safety Stock; FEFO = First Expired, First Out.", "WAREHOUSING")
        ),
        "scm_tqm_bullwhip_logistics" to listOf(
            StudyFlashcard("Six Sigma defect rate & DMAIC steps?", "≤ 3.4 DPMO (99.99966%); Define → Measure → Analyze → Improve → Control.", "FORMULA"),
            StudyFlashcard("4 Causes of the Bullwhip Effect (FOPR)?", "Demand Forecast updating, Order batching, Price promotions, Rationing/shortage gaming.", "CWC PG"),
            StudyFlashcard("Kaizen vs. Business Process Reengineering (BPR)?", "Kaizen = continuous incremental improvement; BPR (Hammer & Champy) = radical clean-sheet redesign.", "TRAP")
        ),
        "quant_di_caselets" to listOf(
            StudyFlashcard("Pie Chart degree-to-percentage conversion?", "1% = 3.6° · 10% = 36° · 15% = 54° · 20% = 72° · 25% = 90°.", "SHORTCUT"),
            StudyFlashcard("Successive percentage change formula?", "Net % = a + b + (ab ÷ 100) (e.g., +20% then −20% = −4%).", "FORMULA"),
            StudyFlashcard("Fast fractions for 16.67%, 14.28%, 12.5%, 11.11%?", "1/6, 1/7, 1/8, and 1/9 respectively.", "SPEED")
        ),
        "ga_psu_governance_warehousing" to listOf(
            StudyFlashcard("POSH Act 2013 ICC threshold & inquiry timelines?", "ICC mandatory at ≥10 staff (≥50% women, senior woman Presiding Officer); Inquiry ≤90 days; Action ≤60 days.", "STATUTE"),
            StudyFlashcard("RTI Act 2005 response deadlines?", "Normal = 30 days · Life & Liberty = 48 hours · Transfer u/s 6(3) = 5 days · Third party = 40 days.", "TIMELINE"),
            StudyFlashcard("Dismissal vs. Removal under PSU CDA Rules?", "Dismissal disqualifies future Govt/PSU employment; Removal does NOT automatically bar future employment.", "TRAP")
        ),
        "bhel_2026_manufacturing_ir" to listOf(
            StudyFlashcard("BHEL's landmark bipartite IR milestone?", "BHEL Joint Committee (1973) — iconic Indian PSU Workers' Participation & Collective Bargaining model.", "BHEL 2026"),
            StudyFlashcard("Works Committee vs. Standing Orders thresholds in IR Code 2020?", "Works Committee remains ≥100 workers (advisory); Standing Orders & Ch. X rose to ≥300 workers.", "TRAP"),
            StudyFlashcard("Validity period of Negotiating Union recognition under IR Code 2020?", "3 years (extendable up to 5 years by mutual agreement).", "STATUTE")
        ),
        "bhel_2026_cbt_240q_speed" to listOf(
            StudyFlashcard("Exact Bharat Heavy Electricals Limited ET (HR) 2026–27 CBT blueprint?", "240 Qs | 240 Marks | 150 Mins | -0.25 Neg: 120 HR (UGC-NET 55) + 50 Reas/Num + 50 Eng + 20 GK.", "BHEL 2026"),
            StudyFlashcard("Average time budget per question in BHEL's 240Q / 150m CBT?", "37.5 seconds per question — sweep 120 HR + 20 GK fast to protect Aptitude time!", "SPEED"),
            StudyFlashcard("Safe Final Merit CBT score target for BHEL ET (HR)?", "~178+ / 240 (74%+) to enter the 25% Personal Interview with a strong cushion.", "TARGET")
        )
    )

    fun resolveFlashcardsFor(lesson: VisualLesson): List<StudyFlashcard> {
        if (lesson.flashcards.isNotEmpty()) return lesson.flashcards
        curatedFlashcardsByTopicId[lesson.topicId]?.let { return it }

        // Dynamic synthesis for custom or AI-generated chapters without explicit flashcards
        val generated = mutableListOf<StudyFlashcard>()
        lesson.formulasAndMnemonics.take(2).forEach { f ->
            val parts = f.split(":", limit = 2)
            if (parts.size == 2) {
                generated.add(StudyFlashcard(front = parts[0].trim() + "?", back = parts[1].trim(), tag = "FORMULA"))
            } else {
                generated.add(StudyFlashcard(front = "Key formula / mnemonic in ${lesson.topicTitle.take(40)}?", back = f, tag = "FORMULA"))
            }
        }
        lesson.examTraps.take(2).forEach { trap ->
            generated.add(
                StudyFlashcard(
                    front = "High-frequency exam trap to avoid here?",
                    back = trap.removePrefix("TRAP:").trim(),
                    tag = "EXAM TRAP"
                )
            )
        }
        if (generated.isEmpty() && lesson.tableRows.isNotEmpty()) {
            lesson.tableRows.take(3).forEach { row ->
                val cols = row.split("|")
                if (cols.size >= 2) {
                    generated.add(StudyFlashcard(front = cols[0].trim(), back = cols.drop(1).joinToString(" • ").trim(), tag = "MATRIX"))
                }
            }
        }
        return generated.take(4)
    }
}
