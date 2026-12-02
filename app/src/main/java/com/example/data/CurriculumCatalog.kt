package com.example.data

data class SeedTopicDef(
    val id: String,
    val domain: String,
    val title: String,
    val examTag: String, // BOTH, CONCOR, CWC
    val weightageTag: String // HIGH, CORE, MEDIUM
)

object CurriculumCatalog {

    val allDomains: List<String> = listOf(
        "Labour Codes & Legislation",
        "Industrial Relations & Disputes",
        "HRM & Strategic HR",
        "Organizational Behaviour & OD",
        "HRD, Training & Welfare",
        "Marketing Management (CWC PG)",
        "Supply Chain & Warehousing (CWC PG)",
        "Quant & Data Interpretation",
        "Reasoning & Computer Aptitude",
        "English & PSU General Awareness"
    )

    val seedTopics: List<SeedTopicDef> = listOf(
        // 1. Labour Codes & Legislation (Common Core across ALL PSU HR Exams)
        SeedTopicDef("labour_four_codes_map", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] 4 New Labour Codes Consolidation Map (29 Acts → 4 Codes)", "BOTH", "HIGH"),
        SeedTopicDef("labour_code_wages_2019", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] Code on Wages 2019 — Floor Wage, Bonus & Overtime Rules", "BOTH", "HIGH"),
        SeedTopicDef("labour_ir_code_2020", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] Industrial Relations Code 2020 — Standing Orders, Layoff & Retrenchment", "BOTH", "HIGH"),
        SeedTopicDef("labour_social_security_2020", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] Social Security Code 2020 — EPF, ESI, Gratuity & Maternity Benefit", "BOTH", "HIGH"),
        SeedTopicDef("labour_oshwc_2020", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] OSHWC Code 2020 — Factories, Contract Labour & Safety Committees", "BOTH", "CORE"),

        // 2. Industrial Relations & Disputes (Common Core + Exam-Specific Uncommon)
        SeedTopicDef("ir_dispute_machinery", "Industrial Relations & Disputes", "[COMMON · ALL PSU HR] Industrial Disputes Settlement Ladder & Domestic Enquiry", "BOTH", "HIGH"),
        SeedTopicDef("ir_collective_bargaining", "Industrial Relations & Disputes", "[COMMON · ALL PSU HR] Trade Unions, Collective Bargaining & Workers' Participation (WPM)", "BOTH", "CORE"),
        SeedTopicDef("ir_ilo_conventions", "Industrial Relations & Disputes", "[CONCOR HR · UNCOMMON] ILO Tripartism, Core Conventions Ratified by India & IR Approaches", "CONCOR", "MEDIUM"),
        SeedTopicDef("concor_icd_ir_uncommon", "Industrial Relations & Disputes", "[CONCOR HR · UNCOMMON] CONCOR ICD Terminal Contract Labour, Multi-Union Strategy & 50:50 CBT Discipline", "CONCOR", "HIGH"),

        // 3. HRM & Strategic HR (Common Core)
        SeedTopicDef("hrm_hrp_job_eval", "HRM & Strategic HR", "[COMMON · ALL PSU HR] HRP, Job Analysis & Job Evaluation (Point Factor, Hay, Ranking)", "BOTH", "HIGH"),
        SeedTopicDef("hrm_performance_appraisal", "HRM & Strategic HR", "[COMMON · ALL PSU HR] Performance Appraisal (BARS, MBO, 360°, Assessment Center) & Errors", "BOTH", "HIGH"),
        SeedTopicDef("hrm_compensation_analytics", "HRM & Strategic HR", "[COMMON · ALL PSU HR] Compensation Theories, Incentives, HRIS & HR Analytics Metrics", "BOTH", "CORE"),
        SeedTopicDef("hr_payroll_ctc_tax_2025", "HRM & Strategic HR", "[COMMON · ALL PSU HR] Payroll Formulas, CTC Architecture & Income-tax Act 2025 (Sec 392 / Form 130)", "BOTH", "HIGH"),
        SeedTopicDef("hr_statutory_forms_compliance_2026", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] Statutory Rates (PF ₹25k Ceiling), PT/LWF, DPDP Act 2023 & Forms Calendar", "BOTH", "HIGH"),
        SeedTopicDef("hr_contract_staffing_apprenticeship", "Labour Codes & Legislation", "[COMMON · ALL PSU HR] Contract Labour (OSHWC), Staffing Billing & Apprenticeship (NAPS/NATS)", "BOTH", "CORE"),

        // 4. Organizational Behaviour & OD (Common Core + Peer PSU Uncommon)
        SeedTopicDef("ob_motivation_theories", "Organizational Behaviour & OD", "[COMMON · ALL PSU HR] Motivation Theories (Maslow, Herzberg, Vroom, Equity, ERG, McClelland)", "BOTH", "HIGH"),
        SeedTopicDef("ob_leadership_conflict", "Organizational Behaviour & OD", "[COMMON · ALL PSU HR] Leadership Models, Group Dynamics (Tuckman) & Conflict Resolution", "BOTH", "CORE"),
        SeedTopicDef("ob_change_od_counseling", "Organizational Behaviour & OD", "[NTPC / CIL / AAI · UNCOMMON] Organizational Change (Lewin, Kotter), OD Interventions & Executive Counseling", "NTPC_CIL_AAI", "HIGH"),

        // 5. HRD, Training & Welfare (Common Core)
        SeedTopicDef("hrd_training_evaluation", "HRD, Training & Welfare", "[COMMON · ALL PSU HR] Training Needs Analysis, ADDIE, Kirkpatrick 4 Levels & Phillips ROI", "BOTH", "HIGH"),
        SeedTopicDef("hrd_audit_accounting", "HRD, Training & Welfare", "[COMMON · ALL PSU HR] HR Audit, HR Accounting (Lev & Schwartz, Flamholtz) & Welfare Theories", "BOTH", "CORE"),

        // 6. Marketing Management (CWC PG Uncommon Differentiators)
        SeedTopicDef("mkt_stp_7ps_services", "Marketing Management (CWC PG)", "[CWC PG · UNCOMMON] STP Framework, 7Ps of Services Marketing & Consumer Behaviour", "CWC", "HIGH"),
        SeedTopicDef("mkt_plc_bcg_pricing", "Marketing Management (CWC PG)", "[CWC PG · UNCOMMON] Product Life Cycle, BCG Matrix, Pricing Theories, CRM & Rural Marketing", "CWC", "HIGH"),

        // 7. Supply Chain & Warehousing (CWC PG Uncommon Differentiators)
        SeedTopicDef("scm_warehousing_eoq_abc", "Supply Chain & Warehousing (CWC PG)", "[CWC PG · UNCOMMON] Warehousing Operations, EOQ, ABC/VED Inventory & Cold-Chain Storage", "CWC", "HIGH"),
        SeedTopicDef("scm_tqm_bullwhip_logistics", "Supply Chain & Warehousing (CWC PG)", "[CWC PG · UNCOMMON] Bullwhip Effect, Multimodal Logistics, TQM, Six Sigma & BPR", "CWC", "HIGH"),

        // 8. Quant & Data Interpretation
        SeedTopicDef("quant_di_caselets", "Quant & Data Interpretation", "[CWC PG · UNCOMMON] CWC Data Interpretation (Tables, Bar/Pie, Caselets) & Speed Ratios", "CWC", "HIGH"),
        SeedTopicDef("quant_arithmetic_core", "Quant & Data Interpretation", "[COMMON · ALL PSU HR] Percentages, Profit & Loss, Time & Work, SI/CI & Speed Ratios", "BOTH", "CORE"),

        // 9. Reasoning & Computer Aptitude
        SeedTopicDef("reas_puzzles_computer", "Reasoning & Computer Aptitude", "[CWC PG · UNCOMMON] Syllogism, Seating Puzzles, Input-Output & Computer Networking/DBMS", "CWC", "HIGH"),

        // 10. English & PSU General Awareness
        SeedTopicDef("ga_psu_governance_warehousing", "English & PSU General Awareness", "[COMMON · ALL PSU HR] PSU CDA Rules, POSH/RTI, CWC/CONCOR/BHEL Sector & Reading Comp", "BOTH", "CORE"),
        SeedTopicDef("ntpc_cil_mines_zero_neg", "Labour Codes & Legislation", "[NTPC / CIL / AAI · UNCOMMON] Coal India Mines/OSHWC Safety & Zero-Negative 200Q/120Q Speed Playbook", "NTPC_CIL_AAI", "HIGH"),

        // 11. Bharat Heavy Electricals Limited (BHEL) Recruitment 2026–27 Executive Trainee (HR) Dedicated Uncommon Tracks
        SeedTopicDef("bhel_2026_manufacturing_ir", "Industrial Relations & Disputes", "[BHEL ET-HR · UNCOMMON] BHEL Heavy Manufacturing IR, Joint Councils (JCM) & Standing Orders (300+ Rule)", "BHEL_ET_HR_2026", "HIGH"),
        SeedTopicDef("bhel_2026_ugc_net55_shrm", "HRM & Strategic HR", "[BHEL ET-HR · UNCOMMON] BHEL UGC-NET Code 55 Core: SHRM Models, Competency Mapping & Wage Boards", "BHEL_ET_HR_2026", "HIGH"),
        SeedTopicDef("bhel_2026_cbt_240q_speed", "Reasoning & Computer Aptitude", "[BHEL ET-HR · UNCOMMON] BHEL 240Q/150m CBT Speed Playbook (120 HR + 50 Reas + 50 Eng + 20 GK)", "BHEL_ET_HR_2026", "HIGH"),
        SeedTopicDef("bhel_2026_maharatna_pi", "English & PSU General Awareness", "[BHEL ET-HR · UNCOMMON] BHEL Maharatna Governance, Energy Transition GK & 75:25 CBT+Interview Prep", "BHEL_ET_HR_2026", "CORE"),
        SeedTopicDef("bhel_2026_heavy_plant_safety", "Labour Codes & Legislation", "[BHEL ET-HR · UNCOMMON] Heavy Manufacturing OSHWC Safety, Contract Labour (50+) & Standing Orders Traps", "BHEL_ET_HR_2026", "HIGH")
    )

    private val seedTopicById: Map<String, SeedTopicDef> = seedTopics.associateBy { it.id }

    private val corePreloadedLessons: Map<String, VisualLesson> = mapOf(
        "labour_four_codes_map" to VisualLesson(
            topicId = "labour_four_codes_map",
            topicTitle = "[COMMON · ALL PSU HR] 4 New Labour Codes Consolidation Map (29 Acts → 4 Codes)",
            domain = "Labour Codes & Legislation",
            summary = "India consolidated 29 central labour statutes into 4 uniform Codes—in force since 21 November 2025 (final central rules notified 8–9 May 2026)—standardizing the definition of 'Wages' (50% rule), recognizing gig/platform workers, and updating PF ceiling (₹25,000 from 17 Sep 2026).",
            diagramTitle = "29 Central Acts → 4 Consolidated Labour Codes",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "1. Code on Wages (2019) — Merges 4 Acts: Payment of Wages, Minimum Wages, Payment of Bonus, Equal Remuneration",
                "2. Industrial Relations Code (2020) — Merges 3 Acts: Trade Unions Act 1926, Standing Orders Act 1946, Industrial Disputes Act 1947",
                "3. Code on Social Security (2020) — Merges 9 Acts: EPF, ESI, Gratuity, Maternity Benefit, Employees' Compensation, Cine/BOCW, Unorganised Workers",
                "4. OSHWC Code (2020) — Merges 13 Acts: Factories Act 1948, Mines Act, Contract Labour (CLRA), Inter-State Migrant Workmen, Working Journalists, Motor Transport"
            ),
            tableHeaders = listOf("Labour Code", "Acts Merged", "Headline Threshold / Change"),
            tableRows = listOf(
                "Code on Wages 2019|4 Acts|Universal minimum wage + Statutory Floor Wage + 50% Basic/DA wage cap",
                "IR Code 2020|3 Acts|Standing Orders & Layoff/Retrenchment approval raised from 100 → 300 workers",
                "Social Security 2020|9 Acts|Fixed-term employees get Gratuity after 1 yr; Gig/Platform workers defined",
                "OSHWC Code 2020|13 Acts|Factory threshold 20 (power) / 40 (no power); Contract Labour threshold 20 → 50"
            ),
            psuExampleTitle = "CONCOR & CWC HR Compliance Scenario",
            psuExampleBody = "At a CONCOR Inland Container Depot (ICD) employing 310 regular staff plus 65 contract crane operators, HR must: (1) certify Standing Orders under IR Code 2020 (since strength ≥ 300), (2) ensure CLRA/OSHWC registration for the 65 contract workers (threshold ≥ 50), and (3) structure executive CTC so Basic + DA + Retaining Allowance is at least 50% of total remuneration under Code on Wages.",
            formulasAndMnemonics = listOf(
                "Acts Count Mnemonic: W-4, IR-3, SS-9, OSH-13 → Total = 29 Acts",
                "50% Wage Rule: If exclusions (HRA, conveyance, overtime, bonus) exceed 50% of total pay, excess is added back to 'Wages' for PF & Gratuity"
            ),
            examTraps = listOf(
                "TRAP: Payment of Gratuity Act is merged into Social Security Code 2020 — NOT Code on Wages!",
                "TRAP: Contract Labour threshold under OSHWC Code increased from 20 to 50 workers (frequently confused with old CLRA 1970)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which Labour Code consolidates the highest number of central labour acts (13 Acts)?",
                    options = listOf("Code on Wages, 2019", "Industrial Relations Code, 2020", "Code on Social Security, 2020", "OSHWC Code, 2020"),
                    correctIndex = 3,
                    explanation = "The Occupational Safety, Health and Working Conditions (OSHWC) Code, 2020 merges 13 central Acts including Factories Act, Mines Act, and CLRA."
                ),
                QuickCheckItem(
                    question = "Under the Code on Wages 2019, what percentage of total remuneration must excluded allowances NOT exceed before excess is added back to 'Wages'?",
                    options = listOf("30%", "40%", "50%", "60%"),
                    correctIndex = 2,
                    explanation = "If specified exclusions exceed 50% of total remuneration, the excess amount is deemed part of 'Wages'."
                )
            )
        ),

        "labour_code_wages_2019" to VisualLesson(
            topicId = "labour_code_wages_2019",
            topicTitle = "Code on Wages 2019 — Floor Wage, Bonus & Overtime Rules",
            domain = "Labour Codes & Legislation",
            summary = "Universalizes minimum wage and timely wage payment across ALL organized and unorganized employees (removing the legacy ₹24,000 Payment of Wages ceiling and 'scheduled employment' limitation). Introduces the Central Government's statutory National Floor Wage.",
            diagramTitle = "Wage Determination & Payment Lifecycle",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Central Govt fixes National Floor Wage (based on minimum living standards across regions)",
                "2. State / Central Appropriate Govt fixes Minimum Wages (MUST be ≥ Floor Wage, revised every ≤ 5 yrs)",
                "3. Monthly Wages paid BEFORE 7th of succeeding month (even for establishments with ≥1000 workers)",
                "4. Resignation / Dismissal Settlement: Full & final wages paid within 2 WORKING DAYS",
                "5. Authorized Deductions capped at 50% of wages (even for cooperative societies)"
            ),
            tableHeaders = listOf("Parameter", "Legacy Acts", "Code on Wages 2019"),
            tableRows = listOf(
                "Wage Ceiling (Timely Pay)|₹24,000/month|Removed — Applies to ALL employees",
                "Overtime Rate|Double normal rate|Minimum 2× normal rate of wages",
                "Bonus Eligibility|20+ staff; Min 8.33%–Max 20%|20+ staff; Min 8.33%–Max 20% (30 days worked)",
                "Final Settlement on Exit|7–10 days / next pay cycle|Within 2 working days of exit",
                "Limitation Period for Claims|6 months to 1 year|Uniform 3 years"
            ),
            psuExampleTitle = "CWC Warehouse Payroll & Bonus Audit",
            psuExampleBody = "A CWC regional warehouse has 45 employees on payroll. When a Junior Warehouse Assistant resigns on Friday, HR must disburse full and final earned wages within 2 working days under Code on Wages 2019. If a worker clocks 3 hours of extra loading shift, overtime MUST be paid at ≥ 2× normal wage rate. Maximum deductions (including canteen, damage, and loan recovery) cannot cross 50% of monthly wages.",
            formulasAndMnemonics = listOf(
                "Bonus Range: Minimum 8.33% (or ₹100) | Maximum 20% | Set-on & Set-off: 4 succeeding accounting years",
                "Pay Deadlines: Daily = end of shift | Weekly = last working day | Monthly = before 7th | Exit = 2 working days"
            ),
            examTraps = listOf(
                "TRAP: Maximum deduction cap under Code on Wages 2019 is flat 50% (removed the old 75% exception for cooperative societies!).",
                "TRAP: Claims limitation period was extended to 3 YEARS, and Inspectors are now renamed 'Inspector-cum-Facilitators'."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Within how many working days must wages be paid upon resignation or dismissal under the Code on Wages, 2019?",
                    options = listOf("2 working days", "7 working days", "15 working days", "30 working days"),
                    correctIndex = 0,
                    explanation = "Section 17(2) mandates wage payment within 2 working days of removal, dismissal, retrenchment, or resignation."
                ),
                QuickCheckItem(
                    question = "What is the maximum limit for total authorized deductions from an employee's wages in a wage period under the Code on Wages, 2019?",
                    options = listOf("25%", "50%", "65%", "75%"),
                    correctIndex = 1,
                    explanation = "Total deductions in any wage period cannot exceed 50% of the employee's wages."
                )
            )
        ),

        "labour_ir_code_2020" to VisualLesson(
            topicId = "labour_ir_code_2020",
            topicTitle = "Industrial Relations Code 2020 — Standing Orders, Layoff & Retrenchment",
            domain = "Labour Codes & Legislation",
            summary = "Consolidates Trade Unions Act 1926, Standing Orders Act 1946, and Industrial Disputes Act 1947. Introduces Sole Negotiating Union (51% rule), Worker Re-skilling Fund (15 days' wages), mandatory 14-day strike notice across ALL establishments, and raises the Chapter V-B approval threshold to 300 workers.",
            diagramTitle = "IR Code 2020 — Negotiating Union & Dispute Architecture",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Single Registered Union: Recognized as Negotiating Union (subject to prescribed criteria)",
                "Multiple Unions (≥51% Support): Union with ≥51% workers on muster roll becomes Sole Negotiating Union",
                "Multiple Unions (<51% Each): Negotiating Council formed with representatives of unions having ≥20% support",
                "Grievance Redressal Committee (GRC): Mandatory for ≥20 workers (max 10 members, equal employer/worker ratio, proportionate women representation)"
            ),
            tableHeaders = listOf("Provision", "Old ID / SO Acts", "IR Code 2020"),
            tableRows = listOf(
                "Standing Orders Threshold|100 workers|300 workers",
                "Govt Permission (Layoff/Retrench/Close)|100 workers (Ch. V-B)|300 workers (Ch. X)",
                "Strike / Lockout Notice|14 days (Public Utility only)|14 days mandatory for ALL establishments (valid 60 days)",
                "Worker Re-skilling Fund|Did not exist|Employer contributes 15 days' last drawn wages within 45 days",
                "Fixed-Term Employment (FTE)|Not uniform|Same wages/benefits as permanent; pro-rata Gratuity after 1 yr"
            ),
            psuExampleTitle = "CONCOR Terminal Trade Union Recognition Case",
            psuExampleBody = "At a CONCOR multimodal logistics hub with 420 unionized staff, three registered unions hold 42%, 34%, and 18% membership respectively. Because no union reaches 51%, HR must constitute a Negotiating Council comprising representatives from the 42% and 34% unions (threshold ≥20%), excluding the 18% union. Furthermore, any union planning a strike MUST serve a 14-day advance notice.",
            formulasAndMnemonics = listOf(
                "IR Numbers: 20 (GRC) · 51% (Sole Union) · 20% (Council seat) · 300 (Standing Orders & Ch. X) · 14d (Strike notice) · 15d (Re-skilling Fund)",
                "Industrial Tribunal Composition: 2 Members — 1 Judicial Member + 1 Administrative Member (replaces Labour Court!)"
            ),
            examTraps = listOf(
                "TRAP: Under IR Code 2020, 'Labour Courts' are abolished and merged into two-member Industrial Tribunals!",
                "TRAP: Mass casual leave by 50% or more workers on a given day is explicitly defined as a 'Strike' under IR Code 2020."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "What percentage of workers on the muster roll must support a trade union for it to be recognized as the Sole Negotiating Union where multiple unions exist?",
                    options = listOf("20%", "33%", "51%", "66%"),
                    correctIndex = 2,
                    explanation = "Under Section 14 of IR Code 2020, a union with at least 51% worker support becomes the sole negotiating union."
                ),
                QuickCheckItem(
                    question = "Under IR Code 2020, concerted casual leave by what percentage of workers on a given day is classified as a 'Strike'?",
                    options = listOf("25% or more", "33% or more", "50% or more", "75% or more"),
                    correctIndex = 2,
                    explanation = "Section 2(zk) includes concerted casual leave on a given day by 50% or more workers within the definition of Strike."
                )
            )
        ),

        "labour_social_security_2020" to VisualLesson(
            topicId = "labour_social_security_2020",
            topicTitle = "Social Security Code 2020 — EPF (₹25k Ceiling), ESI, Gratuity & Maternity Benefit",
            domain = "Labour Codes & Legislation",
            summary = "Brings EPF, ESI, Payment of Gratuity, Maternity Benefit, Employees' Compensation, and Gig/Platform worker welfare under one umbrella. Updated Nov 2026: EPF/EPS/EDLI wage ceiling rose from ₹15,000 to ₹25,000 effective 17 Sep 2026 (S.O. 5109(E)), while ESIC stays ₹21,000.",
            diagramTitle = "Social Security Benefits Eligibility & Nov 2026 Ceilings",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "EPF / EPS / EDLI (Updated 17 Sep 2026): Mandatory for ≥20 employees; Employee 12% + Employer 12% (EPS 8.33% + EPF 3.67%) + separate Admin 0.5% + EDLI 0.5% (max ₹125/mo; benefit ₹2.5L–₹7L) up to ₹25,000 wage ceiling (Govt adds 1.16% EPS up to ₹15,000)",
                "ESIC (Health Insurance): Mandatory for ≥10 employees (20 in some states); Employee 0.75% + Employer 3.25% on wages up to ₹21,000/month (₹25,000 for Persons with Disability; employee share nil if daily wage ≤ ₹176)",
                "Gratuity: Mandatory for ≥10 employees; 5 yrs continuous service (1 yr for Fixed-Term FTC; 3 yrs for Working Journalists; 0 yrs on death/disablement)",
                "Maternity Benefit: ≥10 employees; 80 days worked in past 12 months; 26 weeks (up to 2 children) / 12 weeks (3rd+ child or adopting/commissioning mother); Crèche at ≥50 employees"
            ),
            tableHeaders = listOf("Benefit", "Applicability / Ceiling (Nov 2026)", "Key Formula / Quantum"),
            tableRows = listOf(
                "PF (EPF + EPS)|≥20 staff; ₹25,000 ceiling (17 Sep 2026)|Emp 12%; Er 12% (EPS 8.33% + EPF 3.67%) + 0.5% Admin",
                "EDLI Insurance|≥20 staff; ₹25,000 ceiling|Er 0.5% (max ₹125/mo, ₹75 earlier); Benefit ₹2.5L–₹7L",
                "ESIC Medical|≥10 staff; ₹21,000 (₹25k PwD)|Emp 0.75% + Er 3.25% (Emp Nil if daily wage ≤ ₹176)",
                "Gratuity (Regular / FTC)|≥10 staff; 5 yrs (1 yr FTC)|(15 / 26) × Last Drawn (Basic+DA) × Years; ₹20L tax-free cap",
                "Maternity Leave|≥10 staff; 80 days worked|26 wks (max 8 wks pre-delivery) for 1st–2nd child; 12 wks after",
                "Aggregator Gig Fund|Platform aggregators|1%–2% of annual turnover (capped at 5% of gig payouts)"
            ),
            psuExampleTitle = "PSU HR Sep 2026 PF Split & Gratuity Calculation",
            psuExampleBody = "For September 2026 payroll after S.O. 5109(E), PF ceiling split mid-month: 1–16 Sep calculated on ₹15,000 ceiling and 17–30 Sep on ₹25,000 ceiling inside one combined ECR. For Gratuity: an HR Executive leaving after 7 yrs 8 mos with Basic+DA = ₹78,000 gets (15/26) × 78,000 × 8 = ₹3,60,000; an FTC employee completing 2 yrs qualifies for pro-rata gratuity (1-year threshold).",
            formulasAndMnemonics = listOf(
                "PF Ceiling Split: ₹15,000 (until 16 Sep 2026) → ₹25,000 (from 17 Sep 2026); ESIC remains ₹21,000",
                "Gratuity Formula: (15 ÷ 26) × Last Drawn (Basic + DA) × Completed Years (>6 months = +1 year)"
            ),
            examTraps = listOf(
                "TRAP: Employer PF is 12% (EPS 8.33% + EPF 3.67%) — Admin 0.5% and EDLI 0.5% are SEPARATE charges (max EDLI ₹125/mo at ₹25k ceiling, up from ₹75)!",
                "TRAP: Gratuity denominator is 26 working days (NOT 30), and Fixed-Term Employees qualify after just 1 year!"
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the Code on Social Security 2020, how many days must a woman have worked in the preceding 12 months to claim Maternity Benefit?",
                    options = listOf("60 days", "80 days", "120 days", "240 days"),
                    correctIndex = 1,
                    explanation = "A woman must have actually worked for not less than 80 days in the 12 months immediately preceding her expected delivery date."
                ),
                QuickCheckItem(
                    question = "An employee completes 6 years and 7 months of service. How many completed years are used in the Payment of Gratuity formula?",
                    options = listOf("6 years", "6.5 years", "7 years", "8 years"),
                    correctIndex = 2,
                    explanation = "Service in excess of 6 months is rounded up to the next full year (6 yrs 7 mos → 7 years)."
                )
            )
        ),

        "ir_dispute_machinery" to VisualLesson(
            topicId = "ir_dispute_machinery",
            topicTitle = "Industrial Disputes Settlement Ladder & Domestic Enquiry",
            domain = "Industrial Relations & Disputes",
            summary = "PSU HR officers routinely manage discipline, grievance redressal, and statutory conciliation. Master both the statutory dispute settlement hierarchy and the step-by-step Domestic Enquiry protocol rooted in Principles of Natural Justice.",
            diagramTitle = "Escalation Ladder: Prevention → Settlement → Adjudication",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "Level 1 — Preventive Bipartite: Works Committee (≥100 workers) & Grievance Redressal Committee (≥20 workers)",
                "Level 2 — Conciliation: Conciliation Officer (report within 14 days / 45 days under IR Code) & Board of Conciliation",
                "Level 3 — Voluntary Arbitration: Mutually agreed Arbitrator (Section 10A ID Act / Sec 42 IR Code)",
                "Level 4 — Adjudication: Industrial Tribunal (2-member) & National Industrial Tribunal (matters of national importance / multi-state PSUs)"
            ),
            tableHeaders = listOf("Natural Justice Principle", "Latin Maxim", "Domestic Enquiry Application"),
            tableRows = listOf(
                "Right to Fair Hearing|Audi Alteram Partem|Issue clear Charge Sheet, allow cross-examination & defense representative",
                "Rule Against Bias|Nemo Judex in Causa Sua|Enquiry Officer MUST be impartial and distinct from complainant/disciplinary authority",
                "Reasoned Decision|Speaking Order|Final punishment order must state factual reasoning proportionate to misconduct"
            ),
            psuExampleTitle = "CONCOR / CWC Domestic Enquiry Sequence",
            psuExampleBody = "When a warehouse clerk is accused of falsifying gate-pass inventory records, HR cannot dismiss him on the spot. Valid sequence: (1) Preliminary fact-finding enquiry → (2) Issue Charge Sheet → (3) Consider Written Explanation → (4) Appoint impartial Enquiry Officer & Presenting Officer → (5) Conduct Domestic Enquiry recording witnesses → (6) Furnish Enquiry Report & Show-Cause Notice → (7) Disciplinary Authority issues Speaking Order.",
            formulasAndMnemonics = listOf(
                "Domestic Enquiry Sequence: P-C-E-A-H-S-O (Preliminary → Charge Sheet → Explanation → Appoint EO → Hearing → Show-Cause → Order)",
                "Hot Stove Rule (Douglas McGregor): Discipline must be Immediate, With Warning, Consistent, and Impersonal"
            ),
            examTraps = listOf(
                "TRAP: Works Committee decisions are ADVISORY (not legally binding) and require ≥100 workers.",
                "TRAP: 'Audi Alteram Partem' means 'Hear the other side' — a favorite 1-mark MCQ in CONCOR & CIL HR exams."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which legal maxim represents the rule that 'no person shall be a judge in their own cause' during a Domestic Enquiry?",
                    options = listOf("Audi Alteram Partem", "Nemo Judex in Causa Sua", "Respondeat Superior", "Volenti Non Fit Injuria"),
                    correctIndex = 1,
                    explanation = "Nemo Judex in Causa Sua enforces impartiality so the complainant or biased manager cannot act as the Enquiry Officer."
                ),
                QuickCheckItem(
                    question = "Douglas McGregor's 'Hot Stove Rule' of discipline emphasizes which four qualities?",
                    options = listOf("Harsh, Public, Delayed, Personal", "Warning, Immediate, Consistent, Impersonal", "Flexible, Negotiable, Private, Delayed", "Written, Arbitrated, Unionized, Strict"),
                    correctIndex = 1,
                    explanation = "Like touching a hot stove, sound discipline gives advance warning, acts immediately, applies consistently, and stays impersonal."
                )
            )
        ),

        "hrm_performance_appraisal" to VisualLesson(
            topicId = "hrm_performance_appraisal",
            topicTitle = "Performance Appraisal (BARS, MBO, 360°, Assessment Center) & Errors",
            domain = "HRM & Strategic HR",
            summary = "High-frequency topic across CONCOR HR, CWC MT, and UGC-NET Code 55. Questions distinguish Traditional vs. Modern appraisal techniques and test psychometric rater biases (Halo, Horn, Central Tendency, Recency, Contrast).",
            diagramTitle = "Traditional vs. Modern Appraisal Methods",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Traditional (Past-Oriented): Graphic Rating Scale, Ranking, Paired Comparison [N(N-1)/2], Forced Distribution (Bell Curve), Critical Incident, Essay",
                "Modern (Future/Development-Oriented): MBO (Peter Drucker, 1954), BARS (Smith & Kendall), OKR, 9-Box Grid (Performance × Potential), 360-Degree Feedback, Assessment Centers (In-Basket, Leaderless GD)"
            ),
            tableHeaders = listOf("Rater Error / Bias", "What Happens", "Exam Cue / Example"),
            tableRows = listOf(
                "Halo Effect|One positive trait inflates ALL ratings|Punctual employee rated 5/5 on analytics too",
                "Horn Effect|One negative trait drags ALL ratings down|Single late report lowers teamwork & leadership scores",
                "Central Tendency|Rating everyone average (3 out of 5)|Avoids extremes; kills pay-for-performance differentiation",
                "Recency Error|Over-weighting last 2–4 weeks of the year|Ignoring 10 months of strong Q1–Q3 results",
                "Spillover Effect|Past year's rating biases current year|Last year's 'Outstanding' automatically repeated"
            ),
            psuExampleTitle = "PSU Bell Curve & MBO Appraisal Practice",
            psuExampleBody = "Maharatna & Navratna PSUs use a Forced Distribution Bell Curve (e.g., max 15% Outstanding) aligned with SMART KRA/MBO targets (Specific, Measurable, Achievable, Relevant, Time-bound — note 'R' stands for Relevant, NOT 'Reliable'). For selecting Deputy Managers to Senior Manager roles, PSUs use Assessment Centers featuring In-Basket exercises and 9-Box succession grids.",
            formulasAndMnemonics = listOf(
                "SMART Goal Acronym: Specific · Measurable · Achievable · RELEVANT (not Reliable!) · Time-bound",
                "Paired Comparison Formula: Total Comparisons = N(N − 1) ÷ 2 (e.g., for 10 employees = 45 pairs)"
            ),
            examTraps = listOf(
                "TRAP: Assessment Centers primarily measure FUTURE POTENTIAL (for promotion/leadership), NOT just past performance.",
                "TRAP: MBO (Management by Objectives) was popularized by Peter Drucker in 'The Practice of Management' (1954)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "If a manager uses the Paired Comparison method to appraise 8 employees, how many total pair comparisons must be made?",
                    options = listOf("16", "28", "32", "56"),
                    correctIndex = 1,
                    explanation = "N(N - 1) / 2 = 8 × 7 / 2 = 28 pair comparisons."
                ),
                QuickCheckItem(
                    question = "Which appraisal method combines the benefits of Critical Incident narratives with quantified Graphic Rating Scales?",
                    options = listOf("Forced Distribution", "MBO", "BARS", "Field Review"),
                    correctIndex = 2,
                    explanation = "Behaviorally Anchored Rating Scales (BARS) anchor numerical rating points to specific observable workplace behaviors."
                )
            )
        ),

        "ob_motivation_theories" to VisualLesson(
            topicId = "ob_motivation_theories",
            topicTitle = "Motivation Theories (Maslow, Herzberg, Vroom, Equity, ERG, McClelland)",
            domain = "Organizational Behaviour & OD",
            summary = "Guaranteed 2–4 questions in every PSU HR and CWC PG exam! Master the distinction between Content (Needs) theories and Process (Cognitive) theories, plus exact theorist names and core equations.",
            diagramTitle = "Content vs. Process Motivation Map",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Content Theories (WHAT motivates): Maslow (5-tier Hierarchy), Alderfer ERG (Existence-Relatedness-Growth + Frustration-Regression), Herzberg Two-Factor (Hygiene vs. Motivators), McClelland (nAch, nPow, nAff)",
                "Process Theories (HOW motivation works): Vroom Expectancy (M = V × I × E), Adams Equity Theory (Outcome/Input ratio), Locke Goal-Setting (SMART), Porter-Lawler Model, Skinner Reinforcement"
            ),
            tableHeaders = listOf("Theorist", "Core Concept", "High-Yield Exam Keyword"),
            tableRows = listOf(
                "Herzberg (1959)|Hygiene prevents dissatisfaction; Motivators create satisfaction|Salary & policy = Hygiene; Recognition & Growth = Motivator",
                "Alderfer ERG|3 needs can act simultaneously|Frustration-Regression principle",
                "Vroom (1964)|Force = Valence × Instrumentality × Expectancy|Multiplicative (if any term = 0, motivation = 0)",
                "McClelland|Learned needs (TAT test)|High nAch prefers MODERATE (50-50) calculated risk",
                "Stacy Adams|Social comparison of O/I ratios|Under-reward → anger; Over-reward → guilt"
            ),
            psuExampleTitle = "CWC Warehouse Shift Supervisor Motivation Case",
            psuExampleBody = "After CWC raises shift allowances and upgrades canteen facilities (Herzberg Hygiene factors), employee complaints stop, yet productivity stays flat. According to Herzberg, removing dissatisfaction only brings staff to 'neutral'. True motivation requires Job Enrichment—giving supervisors autonomy over cold-chain dispatch schedules and recognition (Motivators).",
            formulasAndMnemonics = listOf(
                "Vroom Equation: Motivation = Expectancy (E→P) × Instrumentality (P→O) × Valence (Value of O)",
                "Herzberg Split: Hygiene = 'Context' (Job environment) | Motivators = 'Content' (Job itself)"
            ),
            examTraps = listOf(
                "TRAP: Under Herzberg's Two-Factor Theory, the opposite of 'Satisfaction' is 'NO Satisfaction' (NOT Dissatisfaction!).",
                "TRAP: McClelland's high-nAch individuals prefer MODERATE risk, NOT extremely high risk."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which motivation theory explicitly introduces the 'Frustration-Regression' principle when a higher-order need is blocked?",
                    options = listOf("Maslow's Hierarchy", "Alderfer's ERG Theory", "Vroom's Expectancy Theory", "Locke's Goal Setting"),
                    correctIndex = 1,
                    explanation = "Clayton Alderfer's ERG theory states that if a higher need (e.g., Growth) is frustrated, an employee regresses to a lower need (e.g., Relatedness)."
                ),
                QuickCheckItem(
                    question = "In Herzberg's Two-Factor Theory, which of the following is classified as a 'Hygiene' factor rather than a 'Motivator'?",
                    options = listOf("Achievement", "Advancement", "Company Policy & Salary", "Responsibility"),
                    correctIndex = 2,
                    explanation = "Company policy, supervision, working conditions, and salary are extrinsic Hygiene factors."
                )
            )
        ),

        "hrd_training_evaluation" to VisualLesson(
            topicId = "hrd_training_evaluation",
            topicTitle = "Training Needs Analysis, ADDIE, Kirkpatrick 4 Levels & Phillips ROI",
            domain = "HRD, Training & Welfare",
            summary = "Training & Development appears heavily in both CONCOR HR and CWC HR modules. Focus on McGehee & Thayer's 3-level TNA, the ADDIE instructional cycle, and Donald Kirkpatrick's 4-level evaluation model (plus Jack Phillips' 5th ROI level).",
            diagramTitle = "Kirkpatrick + Phillips 5-Level Evaluation Ladder",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "Level 1 — Reaction: Did trainees like the program? (Feedback sheets / 'Smile sheets')",
                "Level 2 — Learning: Did knowledge, skills, or attitudes improve? (Pre-test vs. Post-test)",
                "Level 3 — Behavior (Transfer): Are trainees applying new skills back on the job? (30–90 day supervisor observation)",
                "Level 4 — Results: Did organizational KPIs improve? (Lower accidents, higher warehouse throughput, lower attrition)",
                "Level 5 — ROI (Jack Phillips): Monetary Net Benefits ÷ Training Cost × 100%"
            ),
            tableHeaders = listOf("TNA Level (McGehee & Thayer)", "Focus Question", "PSU Example"),
            tableRows = listOf(
                "Organizational Analysis|Where is training needed & does it fit strategy?|CWC digitizing e-Warehousing ERP across depots",
                "Task / Operational Analysis|What KSAOs does the job require?|Operating automated barcode inventory scanners",
                "Person Analysis|Who specifically lacks those KSAOs?|Supervisors scoring <60% in ERP readiness audit"
            ),
            psuExampleTitle = "Calculating Training ROI for a PSU Safety Workshop",
            psuExampleBody = "CONCOR invests ₹4,00,000 in forklift safety training across 5 ICD depots. Over the next year, cargo-damage claims drop by ₹10,00,000. Net Program Benefit = ₹10,00,000 − ₹4,00,000 = ₹6,00,000. Phillips ROI = (6,00,000 ÷ 4,00,000) × 100 = 150%.",
            formulasAndMnemonics = listOf(
                "ADDIE: Analyze → Design → Develop → Implement → Evaluate",
                "Phillips ROI % = [(Monetary Benefits − Training Cost) ÷ Training Cost] × 100"
            ),
            examTraps = listOf(
                "TRAP: Level 3 (Behavior) measures ON-THE-JOB transfer, whereas Level 2 (Learning) measures classroom/post-test mastery!",
                "TRAP: Vestibule Training is an OFF-the-job method using simulated equipment (NOT on-the-job)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Measuring whether an HR trainee actually applies new negotiation skills back at the workplace 60 days after a workshop corresponds to which Kirkpatrick level?",
                    options = listOf("Level 1: Reaction", "Level 2: Learning", "Level 3: Behavior", "Level 4: Results"),
                    correctIndex = 2,
                    explanation = "Level 3 (Behavior) evaluates transfer of training to actual workplace job behavior."
                ),
                QuickCheckItem(
                    question = "Who added Level 5 (Return on Investment — ROI) to Donald Kirkpatrick's 4-level training evaluation model?",
                    options = listOf("Robert Brinkerhoff", "Jack Phillips", "Malcolm Knowles", "David Kolb"),
                    correctIndex = 1,
                    explanation = "Jack Phillips extended Kirkpatrick's model by adding Level 5: Monetary Return on Investment (ROI)."
                )
            )
        ),

        "mkt_stp_7ps_services" to VisualLesson(
            topicId = "mkt_stp_7ps_services",
            topicTitle = "STP Framework, 7Ps of Services Marketing & Consumer Behaviour",
            domain = "Marketing Management (CWC PG)",
            summary = "CRITICAL CWC PG-LEVEL DIFFERENTIATOR! While HR aspirants score well in HR/IR, Marketing Management in CWC MT (General) decides the final merit rank. Master STP, Booms & Bitner's 7Ps of Services Marketing, IHIP service traits, and Consumer Buying Roles.",
            diagramTitle = "Services Marketing 7Ps & IHIP Architecture",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "Core 4Ps (McCarthy): Product · Price · Place · Promotion",
                "Extended 3Ps for Services (Booms & Bitner): People (service staff) · Process (SOP/booking flow) · Physical Evidence (warehouse cleanliness, receipts, portal UI)",
                "IHIP Service Traits: Intangibility · Heterogeneity (Variability) · Inseparability · Perishability",
                "STP Flow: Segmentation (Demographic/Geo/Psychographic/Behavioral) → Targeting (Undifferentiated/Differentiated/Concentrated) → Positioning (USP / Perceptual Map)"
            ),
            tableHeaders = listOf("Service Trait (IHIP)", "Marketing Challenge", "CWC Warehousing Solution"),
            tableRows = listOf(
                "Intangibility|Cannot touch storage quality before booking|Show ISO certifications, NWR receipts & live CCTV (Physical Evidence)",
                "Perishability|Empty warehouse bay tonight is lost forever|Off-season dynamic tariff discounts & advance reservation slots",
                "Inseparability|Service produced & consumed simultaneously|Train CWC depot officers (People) in farmer/exporter onboarding",
                "Variability|Quality differs across depots|Standardize computerized entry/weighbridge SOPs (Process)"
            ),
            psuExampleTitle = "Applying 7Ps & STP to CWC Custom Bonded Warehouses",
            psuExampleBody = "Central Warehousing Corporation offers B2B logistics and agricultural warehousing (pure services!). Using Differentiated Targeting, CWC tailors Negotiable Warehouse Receipts (NWR) for FPOs/farmers while offering Container Freight Station (CFS) bonded storage to exporters. Because unused storage space is Perishable, CWC uses seasonal pricing tiers and builds Physical Evidence through moisture-controlled godowns and digital weighbridge slips.",
            formulasAndMnemonics = listOf(
                "Services 7Ps = 4Ps + 3Ps (People, Process, Physical Evidence — Booms & Bitner, 1981)",
                "IHIP = Intangibility, Heterogeneity, Inseparability, Perishability"
            ),
            examTraps = listOf(
                "TRAP: SERVQUAL (Parasuraman, Zeithaml & Berry) has 5 dimensions: RATER — Reliability, Assurance, Tangibles, Empathy, Responsiveness!",
                "TRAP: Cognitive Dissonance occurs during POST-PURCHASE behavior (Stage 5 of Consumer Buying Process)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Which three additional 'Ps' did Booms & Bitner add to the traditional 4Ps to create the 7Ps of Services Marketing?",
                    options = listOf("Packaging, Positioning, Profit", "People, Process, Physical Evidence", "Planning, Performance, Publicity", "Policy, Platform, Partnerships"),
                    correctIndex = 1,
                    explanation = "Services Marketing extends McCarthy's 4Ps with People, Process, and Physical Evidence."
                ),
                QuickCheckItem(
                    question = "In the SERVQUAL model (RATER), what does the 'A' stand for?",
                    options = listOf("Availability", "Accuracy", "Assurance", "Accessibility"),
                    correctIndex = 2,
                    explanation = "RATER stands for Reliability, Assurance, Tangibles, Empathy, and Responsiveness."
                )
            )
        ),

        "scm_warehousing_eoq_abc" to VisualLesson(
            topicId = "scm_warehousing_eoq_abc",
            topicTitle = "Warehousing Operations, EOQ, ABC/VED Inventory & Cold-Chain Storage",
            domain = "Supply Chain & Warehousing (CWC PG)",
            summary = "THE #1 HIGH-YIELD CWC DOMAIN! Central Warehousing Corporation explicitly tests Warehousing Operations, Inventory Control Models (EOQ, Reorder Point, ABC, VED, FSN), Warehouse Types (Public, Private, Bonded, Cold-Chain), and Cross-Docking.",
            diagramTitle = "Warehouse Inbound-to-Outbound Flow & Inventory Matrix",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Receiving & Weighbridge QC → 2. Put-Away & Slotting (FIFO / FEFO for agri-perishables)",
                "3. Storage & Preservation (Fumigation, Moisture Control, Cold Chain, Custom Bonded Bays)",
                "4. Order Picking & Cross-Docking (direct inbound-to-outbound transfer minimizing storage time)",
                "5. Packing, Dispatch & Negotiable Warehouse Receipt (e-NWR) Settlement"
            ),
            tableHeaders = listOf("Classification", "Basis of Grouping", "Typical Control Rule"),
            tableRows = listOf(
                "ABC (Pareto 80/20)|Annual Consumption Value|A: ~10% items = 70% value (tight control); C: ~70% items = 10% value",
                "VED Analysis|Criticality to operations|Vital · Essential · Desirable (used for spare parts & cold-chain compressors)",
                "FSN Analysis|Movement / Consumption speed|Fast-moving · Slow-moving · Non-moving (obsolescence prevention)",
                "HML Analysis|Unit Price of item|High · Medium · Low unit cost",
                "FEFO vs FIFO|Shelf-life expiry vs arrival|FEFO (First Expired, First Out) is mandatory for foodgrains & pharma"
            ),
            psuExampleTitle = "EOQ Calculation at a CWC Regional Supply Hub",
            psuExampleBody = "Suppose a CWC packaging depot requires Annual Demand (D) = 10,000 gunny bales, Ordering Cost (S) = ₹500 per order, and Annual Holding Cost (H) = ₹4 per bale. EOQ = √(2 × 10,000 × 500 ÷ 4) = √(25,00,000) = 1,581 bales per order. At EOQ, Annual Ordering Cost EXACTLY EQUALS Annual Carrying/Holding Cost!",
            formulasAndMnemonics = listOf(
                "EOQ Formula: √(2 × D × S ÷ H) — At EOQ, Ordering Cost = Holding Cost (minimum total cost)",
                "Reorder Point (ROP) = (Daily Demand × Lead Time in days) + Safety Stock",
                "Cross-Docking = Unloading inbound trucks directly onto outbound trucks (<24h, near-zero storage)"
            ),
            examTraps = listOf(
                "TRAP: ABC classification is based on ANNUAL USAGE VALUE (Price × Annual Quantity) — NOT just Unit Price (that's HML!).",
                "TRAP: Bonded Warehouses store imported goods BEFORE customs duty is paid (licensed under Customs Act)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "At the Economic Order Quantity (EOQ) point, what is the mathematical relationship between Annual Ordering Cost and Annual Holding Cost?",
                    options = listOf("Ordering Cost is double Holding Cost", "Ordering Cost equals Holding Cost", "Holding Cost is zero", "Ordering Cost is minimized to zero"),
                    correctIndex = 1,
                    explanation = "EOQ is the exact order size where Annual Ordering Cost equals Annual Carrying/Holding Cost, minimizing total inventory cost."
                ),
                QuickCheckItem(
                    question = "ABC inventory analysis classifies stock items primarily on the basis of:",
                    options = listOf("Unit price alone", "Criticality of machine downtime", "Annual consumption value (Usage × Unit Cost)", "Physical weight and volume"),
                    correctIndex = 2,
                    explanation = "ABC follows Pareto's 80/20 rule based on Annual Consumption Value; unit price alone is HML and criticality is VED."
                )
            )
        ),

        "scm_tqm_bullwhip_logistics" to VisualLesson(
            topicId = "scm_tqm_bullwhip_logistics",
            topicTitle = "Bullwhip Effect, Multimodal Logistics, TQM, Six Sigma & BPR",
            domain = "Supply Chain & Warehousing (CWC PG)",
            summary = "Bridges CWC Supply Chain/Operations with CONCOR's Multimodal Container Logistics. Master the Bullwhip Effect (4 causes), Six Sigma DMAIC (3.4 DPMO), Kaizen vs. BPR, Poka-Yoke, and 3PL/4PL logistics tiers.",
            diagramTitle = "TQM, Six Sigma & Supply Chain Improvement Map",
            diagramType = "COMPARE",
            diagramNodes = listOf(
                "Kaizen (Continuous Incremental Improvement) vs. BPR (Hammer & Champy — Radical, Clean-Sheet Process Redesign)",
                "Six Sigma DMAIC: Define → Measure → Analyze → Improve → Control (Target: ≤ 3.4 Defects Per Million Opportunities = 99.99966%)",
                "Bullwhip Effect (Forrester Effect): Small retail demand fluctuation amplifies exponentially upstream (Retailer → Wholesaler → Distributor → Factory)",
                "Logistics Tiers: 3PL (Outsourced transport/warehousing like CONCOR/CWC) vs. 4PL (Lead Logistics Integrator managing the entire supply chain network)"
            ),
            tableHeaders = listOf("Quality / SCM Tool", "Originator / Core Idea", "Practical PSU Use"),
            tableRows = listOf(
                "Poka-Yoke|Shigeo Shingo — Mistake-proofing|Barcode mismatch lock prevents wrong container loading",
                "Fishbone / Ishikawa|Kaoru Ishikawa — Cause-and-Effect (6Ms)|Root-cause analysis of warehouse moisture spoilage",
                "PDCA Cycle|Deming / Shewhart — Plan-Do-Check-Act|Quarterly safety & dispatch turnaround improvement",
                "Kanban|Toyota JIT — Pull-based visual signal card|Replenishing packing pallets only when consumed"
            ),
            psuExampleTitle = "Preventing the Bullwhip Effect Across CWC & CONCOR Chains",
            psuExampleBody = "During festival procurement, minor 5% retail demand spikes can trigger 40% over-ordering upstream (Bullwhip Effect) due to four causes: (1) Demand Forecast Updating, (2) Order Batching, (3) Price Fluctuations/Promotions, and (4) Rationing & Shortage Gaming. Sharing real-time POS/e-NWR inventory data (Vendor Managed Inventory — VMI) eliminates this distortion.",
            formulasAndMnemonics = listOf(
                "Six Sigma Target: 3.4 DPMO (Defects Per Million Opportunities) | DMAIC = Define, Measure, Analyze, Improve, Control",
                "Bullwhip 4 Causes (FOPR): Forecast updating · Order batching · Price promos · Rationing/shortage gaming"
            ),
            examTraps = listOf(
                "TRAP: BPR (Business Process Reengineering by Hammer & Champy) is RADICAL redesign, whereas Kaizen is gradual continuous improvement!",
                "TRAP: Six Sigma equals 3.4 defects per MILLION opportunities (NOT per thousand or hundred thousand)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "A process operating at a Six Sigma quality level achieves no more than how many Defects Per Million Opportunities (DPMO)?",
                    options = listOf("0.34 DPMO", "3.4 DPMO", "34 DPMO", "340 DPMO"),
                    correctIndex = 1,
                    explanation = "Six Sigma corresponds to 3.4 DPMO (99.99966% defect-free accuracy, accounting for a 1.5 sigma shift)."
                ),
                QuickCheckItem(
                    question = "Which supply chain phenomenon describes small consumer demand variations getting amplified as orders move upstream to manufacturers?",
                    options = listOf("Pareto Effect", "Bullwhip Effect", "Hawthorne Effect", "Ripple Effect"),
                    correctIndex = 1,
                    explanation = "The Bullwhip (Forrester) Effect describes upstream amplification of demand variability across supply chain tiers."
                )
            )
        ),

        "quant_di_caselets" to VisualLesson(
            topicId = "quant_di_caselets",
            topicTitle = "CWC Data Interpretation (Tables, Bar/Pie, Caselets) & Speed Ratios",
            domain = "Quant & Data Interpretation",
            summary = "In CWC MT (General), Data Analysis & Quant carries a massive 55 Marks (45 Mins)! Speed in percentage-to-fraction conversion, weighted averages, and 2-step ratio elimination separates top scorers from time-out casualties.",
            diagramTitle = "45-Minute CWC DI & Quant Solving Protocol",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "Step 1 (First 2 mins): Scan all 40 Qs — mark 2 clean DI sets + Simplification/Quadratic equations first",
                "Step 2 (Speed Ratios): Convert percentages to fractions (12.5% = 1/8, 16.67% = 1/6, 37.5% = 3/8) before multiplying",
                "Step 3 (Option Elimination): Use unit-digit & approximation bounds when options differ by >5%",
                "Step 4 (-0.25 Guard): Skip lengthy multi-variable caselets if setup exceeds 90 seconds"
            ),
            tableHeaders = listOf("Percentage", "Exact Fraction", "Fast Mental Use"),
            tableRows = listOf(
                "16.67% / 33.33%|1/6  /  1/3|Quickly divide warehouse capacity by 6 or 3",
                "12.5% / 37.5% / 62.5%|1/8  /  3/8  /  5/8|Instant growth/decline multipliers",
                "14.28% / 28.57%|1/7  /  2/7|Common in CWC tabular DI ratios",
                "11.11% / 9.09%|1/9  /  1/11|Recurring in pie-chart degree splits (360°)"
            ),
            psuExampleTitle = "Pie-Chart Degree to Value Shortcut",
            psuExampleBody = "In a CWC warehousing DI pie chart showing 7,200 MT grain stored across 5 regions, if North Zone covers 72°, don't convert to percentage first! Directly compute (72° ÷ 360°) = 1/5 → 7,200 ÷ 5 = 1,440 MT in 4 seconds.",
            formulasAndMnemonics = listOf(
                "Successive % Change: a + b + (ab ÷ 100) | Pie Chart: 1% = 3.6° | 10% = 36°",
                "Alligation Rule: (Dearer − Mean) : (Mean − Cheaper) = Quantity of Cheaper : Quantity of Dearer"
            ),
            examTraps = listOf(
                "TRAP: 'A is what % MORE than B' divides by B [(A−B)/B × 100], whereas 'A is what % OF B' divides by B [A/B × 100]. Read the last 3 words carefully!",
                "TRAP: Never guess blindly in CWC/CONCOR — every 4 wrong guesses wipe out 1 full correct answer (-0.25 each)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "In a Pie Chart representing 100% of warehouse revenue, a sector measuring 54° represents what percentage?",
                    options = listOf("12%", "15%", "18%", "20%"),
                    correctIndex = 1,
                    explanation = "Since 3.6° = 1%, 54° ÷ 3.6° = 15%."
                ),
                QuickCheckItem(
                    question = "If warehouse occupancy rises by 20% in Q1 and falls by 20% in Q2, what is the net percentage change?",
                    options = listOf("0% (No change)", "+4% increase", "-4% decrease", "-2% decrease"),
                    correctIndex = 2,
                    explanation = "Successive change = +20 - 20 + (20 × -20)/100 = -4% decrease."
                )
            )
        ),

        "ga_psu_governance_warehousing" to VisualLesson(
            topicId = "ga_psu_governance_warehousing",
            topicTitle = "PSU CDA Rules, Reservation/RTI, CWC/CONCOR Sector & Reading Comp",
            domain = "English & PSU General Awareness",
            summary = "Bridges General Awareness with PSU HR governance (Conduct, Discipline & Appeal Rules, RTI Act 2005 timelines, CPSE Maharatna/Navratna status, CONCOR & CWC institutional facts) — high-scoring both in CBT and Personal Interviews!",
            diagramTitle = "PSU Governance & Institutional Facts Snapshot",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "CONCOR (Container Corporation of India): Navratna CPSE under Ministry of Railways (est. 1988); operates Inland Container Depots (ICDs) & multimodal rail-road freight",
                "CWC (Central Warehousing Corporation): Navratna CPSE under Ministry of Consumer Affairs, Food & Public Distribution (est. 1957 under Warehousing Corporations Act 1962)",
                "RTI Act 2005 Deadlines: Standard reply = 30 days | Life & Liberty = 48 hours | Transfer u/s 6(3) = 5 days | First Appeal = 30 days",
                "PSU Disciplinary Framework: DPE Model CDA Rules — Minor Penalties (Censure, Withholding increments) vs. Major Penalties (Reduction in rank, Compulsory retirement, Removal, Dismissal)"
            ),
            tableHeaders = listOf("Act / Rule", "Key Statutory Timeline / Fact", "HR Officer Relevance"),
            tableRows = listOf(
                "POSH Act 2013|ICC mandatory for ≥10 staff; Inquiry ≤90 days|50% women members + 1 external NGO/legal member; ₹50k fine",
                "DPDP Act 2023 & Rules|Rules Nov 2025; Core duties 13 May 2027|Employer = Data Fiduciary; Staff = Data Principal; up to ₹250 Cr fine",
                "RTI Act 2005|30 days normal; 48 hrs life/liberty; ₹10 fee|HR acts as APIO/CPIO for recruitment & roster queries",
                "CWC Statutory Base|Warehousing Corporations Act, 1962|Navratna PSU; regulates agri, cold-chain & bonded storage",
                "CONCOR Base|Incorporated March 1988 (Ministry of Railways)|Largest ICD & container rail operator in India"
            ),
            psuExampleTitle = "POSH ICC Compliance & RTI Timeline Scenario",
            psuExampleBody = "As an experienced HR Executive (1+ yr exp), you may be asked in both CBT and GD/PI: 'A complaint is filed under POSH Act 2013 at a regional office with 35 staff.' Under POSH Act 2013, an Internal Complaints Committee (ICC) headed by a senior woman Presiding Officer must exist (mandatory at ≥10 employees), complete inquiry within 90 days, and submit its report to the employer within 10 days thereafter for action within 60 days.",
            formulasAndMnemonics = listOf(
                "POSH Timelines: Complaint ≤3 months (+3m ext) · Inquiry ≤90 days · Report ≤10 days · Employer Action ≤60 days",
                "RTI Timelines: Transfer 5d · Life/Liberty 48h · Normal 30d · Third-Party 40d"
            ),
            examTraps = listOf(
                "TRAP: Under POSH Act 2013, the Presiding Officer of ICC MUST be a woman employed at a senior level, and at least 50% of ICC members must be women!",
                "TRAP: 'Dismissal' disqualifies future government/PSU employment, whereas 'Removal' does NOT automatically bar future employment."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the POSH Act 2013, within how many days must the Internal Complaints Committee (ICC) complete its inquiry?",
                    options = listOf("30 days", "60 days", "90 days", "120 days"),
                    correctIndex = 2,
                    explanation = "Section 11(4) mandates that the ICC complete its inquiry within 90 days."
                ),
                QuickCheckItem(
                    question = "Central Warehousing Corporation (CWC) functions under which Union Ministry?",
                    options = listOf("Ministry of Railways", "Ministry of Commerce & Industry", "Ministry of Consumer Affairs, Food & Public Distribution", "Ministry of Agriculture & Farmers Welfare"),
                    correctIndex = 2,
                    explanation = "CWC operates under the Department of Food & Public Distribution, Ministry of Consumer Affairs, Food & Public Distribution."
                )
            )
        ),

        "bhel_2026_manufacturing_ir" to VisualLesson(
            topicId = "bhel_2026_manufacturing_ir",
            topicTitle = "BHEL Heavy Manufacturing IR, Joint Councils (JCM) & Standing Orders (300+ Rule)",
            domain = "Industrial Relations & Disputes",
            difficultyTier = 2,
            plainEnglishIntro = "Start Simple: BHEL runs massive heavy-engineering plants (Bhopal, Trichy, Haridwar, Hyderabad) with thousands of unionized technicians and contract staff. BHEL ET-HR exams heavily test how HR keeps manufacturing plants running smoothly using bipartite Joint Committees, Standing Orders, and the IR Code 2020.",
            everydayAnalogy = "Everyday Analogy: Think of a BHEL turbine plant like a Formula-1 pit crew of 4,000 specialists. Standing Orders are the exact garage rulebook, the Joint Committee is the regular team huddle between engineers and management, and the 14-day strike notice prevents sudden mid-race halts.",
            summary = "BHEL Recruitment 2026–27 (Executive Trainee HR) devotes 120 of 240 questions to UGC-NET Code 55 HR/IR. Heavy manufacturing IR — BHEL's historic Joint Committee (1973), Workers' Participation in Management (WPM), IR Code 2020's 300-worker Standing Orders & Chapter X approval threshold, and OSHWC Safety Committees — is a top scoring pillar.",
            detailedConceptText = "1. BHEL Pioneered Bipartite IR: BHEL's Joint Committee (formed in 1973) is cited in Indian IR textbooks as a flagship model of collective bargaining and Workers' Participation in Management (WPM) across central PSUs.\n2. IR Code 2020 Shift for Large Plants: Every industrial establishment with ≥300 workers (earlier 100) MUST certify Standing Orders and seek prior Government permission before Layoff, Retrenchment, or Closure (Chapter X).\n3. Union Recognition: Where multiple unions operate in a plant, the union commanding ≥51% of workers on the muster roll becomes the Sole Negotiating Union; otherwise a Negotiating Council is formed from unions with ≥20% support.\n4. OSHWC Safety & Contract Labour: Manufacturing plants with ≥500 workers (or ≥250 hazardous) constitute bipartite Safety Committees, and contract labour regulations apply at ≥50 contract workers.",
            diagramTitle = "BHEL Plant-Floor IR Governance & Escalation Flow",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Shop-Floor Prevention: BHEL Shop Councils & Joint Councils (WPM) + Grievance Redressal Committee (≥20 workers, max 10 members)",
                "2. Certified Standing Orders (IR Code 2020): Mandatory at ≥300 workers — defines shift timing, misconduct, suspension & termination rules",
                "3. Collective Bargaining: Sole Negotiating Union (≥51%) or Negotiating Council (unions ≥20% each) — valid for 3 years (extendable to 5)",
                "4. Mandatory 14-Day Strike Notice: Required across ALL establishments under IR Code 2020 (valid for 60 days; bans flash strikes)",
                "5. Conciliation → Voluntary Arbitration → 2-Member Industrial Tribunal (Judicial + Administrative Member)"
            ),
            tableHeaders = listOf("IR Mechanism", "Statutory Threshold", "BHEL 2026–27 CBT Cue"),
            tableRows = listOf(
                "Standing Orders & Ch. X|≥300 workers (IR Code 2020)|Raised from legacy 100-worker limit",
                "Grievance Redressal (GRC)|≥20 workers (max 10 members)|Equal employer-worker ratio + women representation",
                "Works Committee|≥100 workers|Advisory body only (NOT legally binding)",
                "Safety Committee (OSHWC)|≥500 factory / ≥250 hazardous|Equal worker-management safety audit reps",
                "Worker Re-skilling Fund|Retrenched workers|15 days' last drawn wages credited within 45 days"
            ),
            workedStepByStepExample = "Worked BHEL Caselet:\nQuestion: A BHEL heavy electrical unit has 1,200 regular workers and 3 registered unions with 46%, 32%, and 15% membership. Which recognition structure applies under IR Code 2020?\nStep 1: Check 51% Sole Negotiating Union rule → Highest union is 46% (<51%), so NO sole union.\nStep 2: Apply 20% Negotiating Council threshold → Unions with 46% and 32% qualify (≥20%); the 15% union is excluded.\nStep 3: Lock Answer → 'Negotiating Council comprising the 46% and 32% unions only.'",
            psuExampleTitle = "BHEL Plant Restructuring & Fixed-Term Staff Compliance",
            psuExampleBody = "During a BHEL renewable-energy project expansion, HR hires Fixed-Term Engineers/Technicians for 18 months alongside 80 contract welders. Under the new Labour Codes: (a) Fixed-Term staff receive equal wages/benefits as regular staff PLUS pro-rata Gratuity after 1 year, and (b) since contract labour ≥50, OSHWC licensing and principal-employer welfare obligations apply.",
            formulasAndMnemonics = listOf(
                "BHEL IR Numbers: 20 (GRC) · 50 (Contract Labour) · 100 (Works Comm) · 300 (Standing Orders/Ch.X) · 51% (Sole Union) · 14d (Strike Notice)",
                "BHEL Joint Committee (1973): Landmark Indian PSU bipartite collective bargaining forum"
            ),
            examTraps = listOf(
                "TRAP: Under IR Code 2020, 'Works Committee' threshold remains 100 workers, whereas Standing Orders & Layoff/Retrenchment approval rose to 300 workers!",
                "TRAP: Negotiating Union recognition is valid for 3 years (extendable up to 5 years by mutual consent) — often tested in UGC-NET Code 55 & BHEL HR."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "Under the Industrial Relations Code 2020, Standing Orders and prior Government approval for retrenchment apply to industrial establishments employing at least:",
                    options = listOf("50 workers", "100 workers", "250 workers", "300 workers"),
                    correctIndex = 3,
                    explanation = "IR Code 2020 increased both the Standing Orders and Chapter X (Layoff/Retrenchment/Closure) threshold from 100 to 300 workers."
                ),
                QuickCheckItem(
                    question = "Within how many days must an employer credit 15 days' wages to the Worker Re-skilling Fund after retrenching a worker under IR Code 2020?",
                    options = listOf("15 days", "30 days", "45 days", "60 days"),
                    correctIndex = 2,
                    explanation = "Section 83 of IR Code 2020 mandates crediting 15 days' last drawn wages to the Worker Re-skilling Fund within 45 days of retrenchment."
                )
            )
        ),

        "bhel_2026_cbt_240q_speed" to VisualLesson(
            topicId = "bhel_2026_cbt_240q_speed",
            topicTitle = "BHEL 240Q/150m CBT Speed Playbook (120 HR + 50 Reas + 50 Eng + 20 GK)",
            domain = "Reasoning & Computer Aptitude",
            difficultyTier = 1,
            plainEnglishIntro = "Start Simple: BHEL Executive Trainee (HR) is a high-speed endurance test — 240 MCQs in 150 minutes means just 37.5 seconds per question! Knowing the exact section split and a strict time-pacing budget lets you beat candidates who know more theory but run out of time.",
            everydayAnalogy = "Everyday Analogy: Treat the 150-minute BHEL CBT like a T20 cricket innings with 4 planned overs blocks — score rapid boundaries in your 120-mark HR core first, avoid dot-balls (lengthy puzzles) that drain time, and protect wickets against -0.25 negative marking.",
            summary = "Official BHEL ET (HR) CBT Blueprint: 240 Objective Questions | 240 Marks | 150 Minutes | +1 Correct / -0.25 Wrong. Final selection weightage is 75% CBT + 25% Personal Interview (typically ~1:7 shortlisting ratio per category). Mastering speed pacing across 120 HR + 50 Reasoning/Numerical + 50 English + 20 GK is decisive.",
            detailedConceptText = "1. Exact BHEL ET (HR) Exam Architecture:\n   • Section I — Subject Knowledge (HR / UGC-NET Code 55): 120 Qs | 120 Marks (50% of entire paper!)\n   • Section II — Reasoning & Numerical Ability: 50 Qs | 50 Marks\n   • Section III — General English: 50 Qs | 50 Marks\n   • Section IV — General Knowledge & Current Affairs: 20 Qs | 20 Marks\n2. Optimal 150-Minute Time Budget:\n   • HR Core (120 Qs): 60 mins (30 sec/Q — crisp factual & code recall)\n   • General Knowledge (20 Qs): 8 mins (24 sec/Q — zero overthinking)\n   • General English (50 Qs): 32 mins (38 sec/Q — vocab/grammar first, RC last)\n   • Reasoning & Numerical (50 Qs): 45 mins (54 sec/Q — bank quick syllogisms/series before seating puzzles)\n   • Final Review Buffer: 5 mins (revisit marked-for-review only)\n3. Selection Merit Math: 75% CBT Score + 25% Personal Interview. Scoring 180+ / 240 in CBT builds an almost unassailable cushion before the Interview panel.",
            diagramTitle = "BHEL ET-HR 240Q / 150-Minute Optimal Pacing Ladder",
            diagramType = "MATRIX",
            diagramNodes = listOf(
                "Block 1 (0–60 min) — HR Subject Knowledge (120 Qs): Target 96+ net marks (≥85% accuracy on Labour Codes, IR, OB, SHRM)",
                "Block 2 (60–68 min) — General Knowledge (20 Qs): Target 12+ net marks (PSU/Maharatna, economy, polity — skip unknowns immediately)",
                "Block 3 (68–100 min) — General English (50 Qs): Target 38+ net marks (Error spotting, idioms, cloze first; RC with keyword scan)",
                "Block 4 (100–145 min) — Reasoning & Numerical (50 Qs): Target 34+ net marks (Coding, blood relations, ratios first; skip 3-min traps)"
            ),
            tableHeaders = listOf("BHEL ET-HR Section", "Qs & Marks", "Recommended Time & Target"),
            tableRows = listOf(
                "HR Domain (UGC-NET 55)|120 Qs / 120 M|60 mins • Target 94–100 net",
                "Reasoning & Numerical|50 Qs / 50 M|45 mins • Target 34–38 net",
                "General English|50 Qs / 50 M|32 mins • Target 37–42 net",
                "General Knowledge|20 Qs / 20 M|8 mins • Target 11–14 net",
                "Total CBT + PI Merit|240 Qs / 150m|Safe CBT ≥178/240 (75% CBT + 25% PI)"
            ),
            workedStepByStepExample = "Worked Negative-Marking Math (-0.25 Guard):\nSuppose you know 185 questions cleanly (90% accuracy → 166.5 correct, 18.5 wrong) and blindly guess 20 unknown GK questions (getting 4 right, 16 wrong):\nStep 1: Blind guesses net = +4 − (16 × 0.25) = 0.0 net gain (and high risk of -3.0 loss!).\nStep 2: Eliminating 2 options first raises accuracy to ≥50% (+10 − 2.5 = +7.5 net gain).\nStep 3: Rule for BHEL 240Q — Never guess blindly when all 4 options look unfamiliar; attempt ONLY when you can eliminate at least 2 distractors.",
            psuExampleTitle = "Converting BHEL CBT Lead into Final Merit Selection",
            psuExampleBody = "Because CBT holds 75% weightage and Personal Interview holds 25%, a candidate scoring 186/240 (77.5% × 75 = 58.13 weighted) starts 5.6 full merit points ahead of a candidate at 168/240 (52.50 weighted) — an advantage equivalent to scoring 22% higher in the Personal Interview!",
            formulasAndMnemonics = listOf(
                "BHEL Blueprint: 120 HR + 50 Reas/Num + 50 Eng + 20 GK = 240 Qs in 150 Mins (37.5 sec/Q)",
                "Final Merit Weightage = 0.75 × (CBT %) + 0.25 × (Interview %) | Shortlist ~1:7 ratio"
            ),
            examTraps = listOf(
                "TRAP: Spending 55+ minutes on Reasoning puzzles leaves you rushing through 50 easy General English questions at the end — lock strict section time limits!",
                "TRAP: BHEL ET (HR) carries -0.25 negative marking per wrong answer (unlike Coal India/AAI which have zero negative marking)."
            ),
            quickChecks = listOf(
                QuickCheckItem(
                    question = "In the BHEL Executive Trainee (HR) recruitment selection process, what is the weightage split between CBT and Personal Interview?",
                    options = listOf("50% CBT + 50% PI", "75% CBT + 25% PI", "85% CBT + 15% PI", "100% CBT only"),
                    correctIndex = 1,
                    explanation = "BHEL Executive Trainee selection computes final merit using 75% weightage for CBT score and 25% weightage for Personal Interview."
                ),
                QuickCheckItem(
                    question = "How many Subject Knowledge (HR) questions appear out of 240 total questions in the BHEL ET (HR) CBT?",
                    options = listOf("60 questions", "100 questions", "120 questions", "150 questions"),
                    correctIndex = 2,
                    explanation = "BHEL ET (HR) features 120 HR Subject Knowledge questions (50% of the 240-question paper), alongside 50 Reasoning/Numerical, 50 English, and 20 GK."
                )
            )
        )
    )

    val preloadedVisualLessons: Map<String, VisualLesson> = (corePreloadedLessons + PreloadedStudyPacks.extendedPreloadedLessons)
        .mapValues { (id, lesson) ->
            val seed = seedTopicById[id]
            val resolvedTitle = seed?.title ?: lesson.topicTitle
            val examTag = seed?.examTag.orEmpty()
            val media = VisualMediaCatalog.resolveMedia(
                topicId = id,
                domain = lesson.domain,
                examTag = examTag,
                explicitUrl = lesson.publicImageUrl,
                explicitKey = lesson.bundledImageKey,
                explicitCaption = lesson.imageCaption
            )
            lesson.copy(
                id = id,
                topicTitle = resolvedTitle,
                publicImageUrl = media.publicImageUrl,
                bundledImageKey = media.bundledImageKey,
                imageCaption = media.caption,
                flashcards = PreloadedStudyPacks.resolveFlashcardsFor(lesson.copy(topicTitle = resolvedTitle))
            )
        }

    fun fallbackVisualLessonFor(topic: SyllabusTopic): VisualLesson {
        val preloaded = preloadedVisualLessons[topic.id]
        if (preloaded != null) return preloaded

        val media = VisualMediaCatalog.resolveMedia(
            topicId = topic.id,
            domain = topic.domain,
            examTag = topic.examTag
        )
        val base = VisualLesson(
            id = topic.id,
            topicId = topic.id,
            topicTitle = topic.title,
            domain = topic.domain,
            difficultyTier = 1,
            plainEnglishIntro = "Easy Start: '${topic.title}' is a key building block under ${topic.domain}. Start with the core concept roadmap below, then tap 'Generate / Upgrade Visual Lesson' to unlock custom diagrams, everyday analogies, worked examples, and adaptive checks tuned to your exact accuracy.",
            everydayAnalogy = "Think of this chapter as an HR officer's quick-reference playbook — learn the 3 core rules first, then spot how PSU examiners twist numbers in -0.25 CBT options.",
            summary = "High-yield ${topic.examTag} chapter under ${topic.domain}. Tap 'Generate / Upgrade Visual Lesson' below to build custom diagrams, detailed concept notes, comparison tables, worked examples, and mastery MCQs tailored to your locked PSU exam.",
            detailedConceptText = "1. Master the core definitions and statutory/theoretical foundations of ${topic.title}.\n2. Compare key thresholds, models, and exceptions side-by-side.\n3. Practice eliminating -0.25 CBT distractors using real PSU workplace caselets.",
            diagramTitle = "Chapter Study Blueprint — ${topic.domain}",
            diagramType = "FLOW",
            diagramNodes = listOf(
                "1. Easy-Start Intuition & Core Framework",
                "2. Statutory Thresholds / Models / Formulas",
                "3. Bharat Heavy Electricals Limited (BHEL), CWC & CONCOR Real-World Application Case",
                "4. High-Frequency PSU CBT Exam Traps & 2-Q Check"
            ),
            tableHeaders = listOf("Study Focus", "BHEL / CONCOR HR Relevance", "CWC PG Relevance"),
            tableRows = listOf(
                "Concept Mastery|120-Q HR Core (BHEL) / 50-Q (CONCOR)|65-Mark Prof. Knowledge / Aptitude",
                "Negative Marking|-0.25 per wrong (Speed + Accuracy)|-0.25 per wrong (Sectional Timer)"
            ),
            workedStepByStepExample = "Step 1: Read the question stem for the specific threshold, model, or Act name.\nStep 2: Match it against the quick-scan matrix above.\nStep 3: Eliminate extreme or outdated legacy-Act distractors before confirming your answer.",
            psuExampleTitle = "Tap Dual-AI Visual Lesson Builder for Custom PSU Examples",
            psuExampleBody = "Gemini (with automatic NVIDIA NIM fallback) will synthesize real workplace examples tailored to your locked PSU exam and cache this visual card locally on your device.",
            formulasAndMnemonics = listOf("Use 'Generate / Upgrade Visual Lesson' to unlock tailored formulas & mnemonics."),
            examTraps = listOf("Verify exact thresholds, exceptions, and negative-marking eliminations before marking Covered."),
            publicImageUrl = media.publicImageUrl,
            bundledImageKey = media.bundledImageKey,
            imageCaption = media.caption,
            quickChecks = emptyList()
        )
        return base.copy(flashcards = PreloadedStudyPacks.resolveFlashcardsFor(base))
    }

    val defaultJobAlerts: List<JobOpeningAlert> = OpportunityEligibilityFilter.verifiedUpTo1YrOpportunities
}
