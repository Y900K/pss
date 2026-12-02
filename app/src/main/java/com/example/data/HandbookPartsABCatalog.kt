package com.example.data

/**
 * Sections 01–07 of the HR, Payroll & Labour Law Handbook (Updated 2 November 2026):
 * Part A (People & Hiring: Sec 01–03), Part B (Pay & Tax: Sec 04–05), and Part C Start (Sec 06–07).
 * Each section renders as its own dedicated readable topic page inside VisualLessonReader.
 */
internal object HandbookPartsABCatalog {

    val chapters: List<HandbookChapter> = listOf(
        HandbookChapter(
            sectionNumber = 1,
            id = "hb_01_hrm_overview",
            part = HandbookPart.PART_A_PEOPLE_HIRING,
            title = "01 · HRM Overview",
            subtitle = "7 Core Functions, HRP Steps, Org Structures, HR Metrics & Audits",
            pageRange = "pp. 2–4",
            estimatedMinutes = 5,
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_01_hrm_overview",
                topicId = "hb_01_hrm_overview",
                topicTitle = "01 · HRM Overview",
                domain = "Handbook · Part A: People & Hiring",
                difficultyTier = 1,
                plainEnglishIntro = "Human Resource Management (HRM) focuses on an organisation's most valuable asset: its people. It manages the entire hire-to-retire lifecycle and keeps employees productive, engaged, and compliant with labour laws.",
                everydayAnalogy = "If an organisation is a cricket franchise, traditional Personnel Management only manages match scorecards and player attendance; Modern HRM scouts talent, designs training plans, tracks fitness metrics, and builds team culture.",
                summary = "Covers the 9-stage Hire-to-Retire employee lifecycle, 7 core HR functions, 4 HRM objectives, Modern HRM vs. Personnel Management, 5-step Human Resource Planning, Job Description vs. Specification, 7 HR roles, 5 HR metrics, Org structures, Workforce planning, and HR Ethics & Audits.",
                detailedConceptText = "1. The 9-Stage Employee Lifecycle (Hire to Retire):\n• Flow: Attract → Recruit → Select → Onboard → Develop → Perform → Reward → Retain → Exit.\n2. HRM vs. Traditional Personnel Management:\n• Role: Administrative record-keeper (Personnel) vs. Strategic business partner (Modern HRM).\n• View of People: Cost to control vs. Asset to develop.\n• Focus & Tools: Rules + paper files vs. Performance, engagement, growth + HRIS, analytics & AI screening.\n3. Five Steps of Human Resource Planning (HRP):\n• Step 1: Forecast demand (how many people and which skills the business will need).\n• Step 2: Forecast supply (current staff, expected attrition, internal & external talent).\n• Step 3: Find the gap between demand and supply.\n• Step 4: Plan action (hire, train, redeploy, or reduce).\n• Step 5: Review results against the plan.\n• Foundation: Planning rests on Job Analysis, which outputs the Job Description (duties & reporting) and Job Specification (skills, qualifications & experience).\n4. Organisation Structure, Span of Control & Grades:\n• Span of control is the number of direct reports per manager (commonly 5–10).\n• Typical grade ladder: Trainee → Executive → Senior Executive → Assistant Manager → Manager → Senior Manager → AGM/DGM → GM → VP → CXO.\n5. Essential HR Docs, Trends, Ethics & Audits:\n• Core Docs: Offer letter, appointment letter, code of conduct, leave & attendance policy, POSH policy, employee handbook, exit checklist.\n• Ethical Pillars: Confidentiality of employee data, fairness & non-discrimination, integrity, avoiding conflicts of interest, policy transparency.\n• HR Audit: Reviews policies, records, payroll, hiring, training & legal compliance across 3 types — Compliance Audit, Function Audit, and Strategic Audit (Scope → Collect → Analyse → Report → Act & Re-check).",
                diagramTitle = "7 Core Functions & 4 Objectives of HRM",
                diagramType = "MATRIX",
                diagramNodes = listOf(
                    "7 Core HR Functions: 1. Talent Acquisition · 2. Compensation & Benefits · 3. Performance Management · 4. Learning & Development · 5. Employee Engagement · 6. Industrial / Employee Relations · 7. Compliance & Records",
                    "4 Objectives of HRM: Organisational (hire/keep right people for business goals) · Functional (run HR efficiently at right scale) · Societal (fair jobs & legal/ethical compliance) · Personal (support growth, safety, fair pay & job satisfaction)",
                    "Org Structures: Functional (HR/finance/sales; stable single-product) · Divisional (by product/region/customer) · Matrix (dual reporting: functional + project manager) · Flat (wide span, fast) vs. Tall (narrow span, tight control)"
                ),
                tableHeaders = listOf("HR Metric / Role", "Formula or Primary Responsibility", "Usage Note"),
                tableRows = listOf(
                    "Attrition Rate|Employees who left ÷ Average headcount × 100|Tracks monthly or annual workforce turnover",
                    "Absenteeism Rate|Days absent ÷ Total working days × 100|Flags unplanned shift/attendance leakage",
                    "Time-to-Hire|Days from job approval to accepted offer|Measures TA funnel speed",
                    "Cost-per-Hire|Total hiring cost ÷ Number of hires|Tracks agency, ad & onboarding spend",
                    "Training Hrs / Employee|Total training hours ÷ Headcount|Measures L&D investment per person",
                    "Workforce Planning|Required Headcount = Workload ÷ Output + buffer|Track Approved vs Filled vs Open positions monthly"
                ),
                workedStepByStepExample = "Step 1 (Headcount Budgeting): Suppose annual workload requires 45,000 service hours and each executive delivers 1,800 productive hours/year. Base headcount = 45,000 ÷ 1,800 = 25.\nStep 2 (Attrition & Leave Buffer): Adding a 12% leave/attrition buffer (+3 roles) sets Required Headcount = 28.\nStep 3 (Manpower Budget): Approved Headcount (28) × Average CTC + Hiring Cost gives the annual budget tracked monthly with Finance.",
                psuExampleTitle = "PSU HR Business Partner vs. HR Specialist Model",
                psuExampleBody = "In large multi-plant PSUs (BHEL, NTPC, CONCOR), the HRBP advises unit heads on manpower gaps and engagement, Compensation & Payroll Specialists run monthly PF/ESI/TDS compliance, ER/Compliance handles grievances & audits, and the CHRO aligns workforce plans with board MoU targets.",
                formulasAndMnemonics = listOf(
                    "4 HRM Objectives Mnemonic (OFSP): Organisational · Functional · Societal · Personal",
                    "Attrition % = (Leavers ÷ Avg Headcount) × 100 | Absenteeism % = (Days Absent ÷ Total Working Days) × 100"
                ),
                examTraps = listOf(
                    "TRAP: Job Analysis produces TWO outputs — Job Description (what the job does) and Job Specification (KSA qualifications needed to do it).",
                    "TRAP: Span of control (typically 5–10 reports) determines whether an organisation becomes Flat (wide span, fewer layers) or Tall (narrow span, more layers)."
                ),
                flashcards = listOf(
                    StudyFlashcard("What are the 4 objectives of HRM?", "Organisational, Functional, Societal, and Personal.", "HANDBOOK 01"),
                    StudyFlashcard("Formula for Attrition Rate & Cost-per-Hire?", "Attrition = (Employees left ÷ Avg headcount) × 100; Cost-per-hire = Total hiring cost ÷ Hires.", "FORMULA"),
                    StudyFlashcard("3 types of HR Audit?", "Compliance Audit, Function Audit, and Strategic Audit.", "AUDIT")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "Which document captures the minimum qualifications, skills, and experience needed to perform a job?",
                        options = listOf("Job Description", "Job Specification", "Manpower Budget", "Exit Checklist"),
                        correctIndex = 1,
                        explanation = "Job Analysis produces a Job Description (duties/reporting) and Job Specification (skills, qualifications, and experience required)."
                    ),
                    QuickCheckItem(
                        question = "A Matrix organisation structure is best suited for:",
                        options = listOf("Stable single-product startups", "Project-based work with dual reporting", "Strict military-style narrow spans", "Tiny 5-person teams"),
                        correctIndex = 1,
                        explanation = "In a Matrix structure, staff report to both a functional manager and a project manager, ideal for project-based work."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 2,
            id = "hb_02_talent_acquisition",
            part = HandbookPart.PART_A_PEOPLE_HIRING,
            title = "02 · Talent Acquisition & Recruitment",
            subtitle = "TA vs. Recruitment, Hiring Funnel, Sourcing, STAR Interviews & EVP",
            pageRange = "pp. 5–6",
            estimatedMinutes = 4,
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_02_talent_acquisition",
                topicId = "hb_02_talent_acquisition",
                topicTitle = "02 · Talent Acquisition & Recruitment",
                domain = "Handbook · Part A: People & Hiring",
                difficultyTier = 1,
                plainEnglishIntro = "Recruitment is the immediate action of attracting candidates for a specific open vacancy, whereas Talent Acquisition (TA) is the ongoing strategy that plans workforce needs, builds talent pipelines, strengthens employer brand, selects, and onboards hires.",
                everydayAnalogy = "Recruitment is going to the market to buy ingredients for tonight's dinner; Talent Acquisition is managing the entire kitchen supply chain, trusted vendors, and seasonal menu planning year-round.",
                summary = "Distinguishes Recruitment from Talent Acquisition, maps the quantitative recruitment funnel (400 → 120 → 40 → 10 → 8), compares Internal vs. External sourcing, 6-step Selection flow, Onboarding vs. Orientation, mandatory Labour Code written appointment letters, 6 interview styles (including STAR), weighted scorecards, and EVP.",
                detailedConceptText = "1. Recruitment vs. Talent Acquisition:\n• Scope: Filling an open vacancy (Recruitment) vs. Long-term workforce planning, employer branding & talent pipelines (TA).\n• Approach & Flow: Reactive/short-term vs. Proactive/strategic (Plan → Source → Screen → Interview → Select → Onboard).\n2. Six-Step Selection Flow:\n• 1. Job analysis & Job Description (JD).\n• 2. Sourcing & screening of applications.\n• 3. Interviews & skill tests (aptitude, psychometric, work samples + weighted scorecards).\n• 4. Background verification (BGV) & reference checks.\n• 5. Offer letter & negotiation.\n• 6. Written Appointment Letter (MANDATORY under Labour Codes with wage, designation & terms of service) + joining formalities.\n3. Onboarding vs. Orientation:\n• Orientation: First-day introduction (policies, working hours, team introductions, facilities tour).\n• Onboarding: Structured 30–90 day integration starting right at offer acceptance (welcome mail, paperwork, IT setup, buddy assignment, role training).\n4. Employer Branding, EVP & Candidate Experience:\n• EVP (Employee Value Proposition): What the organisation offers in return for talent — pay & benefits, career growth, culture, work-life balance, and purpose.\n• Candidate Experience: Clear job posts, prompt replies, feedback, and smooth offers — tracked via candidate satisfaction, drop-off, and offer-acceptance rate.",
                diagramTitle = "Illustrative Recruitment Funnel Conversion Rates",
                diagramType = "PYRAMID",
                diagramNodes = listOf(
                    "Stage 1 — Applications Received: 400 candidates",
                    "Stage 2 — Screened & Shortlisted: 120 candidates (30% pass)",
                    "Stage 3 — Interviewed: 40 candidates (33% pass)",
                    "Stage 4 — Offers Made: 10 candidates (25% pass)",
                    "Stage 5 — Joined: 8 employees (80% offer acceptance rate)"
                ),
                tableHeaders = listOf("Interview / Sourcing Method", "How It Works / Examples", "Best Use & Limits"),
                tableRows = listOf(
                    "Internal Hiring|Promotions, transfers, referrals, IJP|Fast, low cost, motivates staff; smaller pool & creates secondary vacancy",
                    "External Sourcing|Job portals, campus drives, agencies|Wide pool & fresh ideas; slower, costlier, higher uncertainty",
                    "Structured Interview|Same questions scored on fixed scale|Fair, unbiased side-by-side candidate comparison",
                    "Behavioural (STAR)|Situation, Task, Action, Result past stories|Best predictor of future on-the-job behaviour",
                    "Situational Interview|Hypothetical 'what would you do if…' cases|Assesses judgement and problem-solving speed",
                    "Panel / Group|Multiple interviewers or candidates together|Ideal for teamwork evaluation and senior roles"
                ),
                workedStepByStepExample = "Funnel Diagnostics Example:\nFrom 400 applications → 120 screened (30%) → 40 interviewed (33%) → 10 offered (25%) → 8 joined.\nOffer Acceptance Rate = 8 ÷ 10 = 80% (20% drop-off).\nIf Time-to-Hire stretches past 45 days or BGV lags before joining, drop-off rises — solve with prompt interview feedback and structured 30–90 day pre-boarding.",
                psuExampleTitle = "Statutory Written Appointment Letter Mandate",
                psuExampleBody = "Under the implemented Four Labour Codes (in force 21 Nov 2025), employers MUST issue a written Appointment Letter specifying designation, wages, and terms of service to every newly joined worker — eliminating informal verbal-only hiring across plant, office, and off-roll cadres.",
                formulasAndMnemonics = listOf(
                    "STAR Behavioural Method: Situation → Task → Action → Result",
                    "Orientation = Day 1 Intro | Onboarding = 30–90 Day Structured Integration from Offer Acceptance"
                ),
                examTraps = listOf(
                    "TRAP: Orientation is ONLY Day 1 logistics/welcome; Onboarding runs 30–90 days starting from OFFER ACCEPTANCE!",
                    "TRAP: Behavioural interviews probe PAST behaviour (STAR), whereas Situational interviews probe HYPOTHETICAL future cases."
                ),
                flashcards = listOf(
                    StudyFlashcard("What does STAR stand for in behavioural interviewing?", "Situation, Task, Action, Result — used to predict future behaviour from real past examples.", "TA TOOL"),
                    StudyFlashcard("Difference between Orientation and Onboarding?", "Orientation = Day-1 company intro; Onboarding = 30–90 day integration starting at offer acceptance.", "CONCEPT"),
                    StudyFlashcard("What document is legally mandatory for every worker under the Labour Codes?", "A written Appointment Letter stating wages, designation, and terms of service.", "STATUTE")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "Which interview type asks candidates to narrate a real past situation using Situation, Task, Action, and Result?",
                        options = listOf("Unstructured interview", "Behavioural (STAR) interview", "Stress interview", "Telephonic screen only"),
                        correctIndex = 1,
                        explanation = "Behavioural interviews use the STAR framework on real past actions to predict future performance."
                    ),
                    QuickCheckItem(
                        question = "If 10 job offers are released and 8 candidates join, what is the offer-acceptance rate?",
                        options = listOf("25%", "33%", "75%", "80%"),
                        correctIndex = 3,
                        explanation = "Offer-acceptance rate = 8 joined ÷ 10 offers made = 80%."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 3,
            id = "hb_03_employee_lifecycle",
            part = HandbookPart.PART_A_PEOPLE_HIRING,
            title = "03 · Employee Lifecycle, Leave & Exit",
            subtitle = "8 Employment Types, Joining Checklist, LOP Divisors (30/31/26) & Exit Rules",
            pageRange = "pp. 6–9",
            estimatedMinutes = 6,
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_03_employee_lifecycle",
                topicId = "hb_03_employee_lifecycle",
                topicTitle = "03 · Employee Lifecycle, Leave & Exit",
                domain = "Handbook · Part A: People & Hiring",
                difficultyTier = 2,
                plainEnglishIntro = "Follows one employee from signing the offer letter to their final relieving day: types of employment, the 9-item joining file, probation/promotions, leave & overtime rules, exact LOP deduction math, and the 2-working-day exit settlement checklist.",
                everydayAnalogy = "Think of an employee's tenure like an international flight: boarding check-in (joining forms & UAN/Form 124), in-flight service (probation, leave, increments), and smooth customs clearance on landing (handover, assets, F&F in 2 working days, relieving letter).",
                summary = "Complete operational guide covering 7 journey stages, 8 employment types, 9-item joining checklist (Form 124 tax decl, UAN, EPF Form 11, e-nomination, ESIC IP), leave encashment (₹25L private exemption limit), working hours (8h/48h, 12h spread-over, 2× OT), 3 LOP deduction methods, 7 exit types, and the 4-point Exit Checklist.",
                detailedConceptText = "1. Seven-Stage Employee Journey & Key Records:\n• Offer & Appointment Letter → Joining Forms (ID, UAN, EPF Form 11, Form 124, ESIC) → Probation (3–6 months; written extension if extended) → Confirmation → Increment/Promotion/Transfer → Resignation & Notice → Full & Final Settlement, Relieving Letter & Experience Letter.\n2. Nine-Item Joining Formalities Checklist:\n• Offer & appointment letter; ID/address/education proofs + PAN + Aadhaar (for BGV); Bank account details; UAN (Universal Account Number); EPF Form 11 (past PF/EPS declaration); PF e-Nomination; ESIC declaration & IP number; Tax declaration (Form 124, formerly Form 12BB); Signed policies (Code of Conduct, POSH, NDA, IT use).\n3. Leave Rules & ₹25 Lakh Encashment Limit:\n• Casual Leave (CL: 7–12 days, not carried forward/encashed); Sick Leave (SL: 7–12 days, medical cert after 2–3 days; ESIC sickness applies if insured); Earned Leave (EL/PL: 1 day per 20 days worked under OSH Code, carried forward & encashed).\n• Maternity Leave: 26 weeks paid (first 2 children), 12 weeks (3rd child, adopting or commissioning mothers); creche at 50+ staff.\n• Paternity Leave (5–15 days company policy; no central mandate), Comp-off, Loss of Pay (LWP/LOP).\n• Leave Encashment Formula: Per-day rate = (Basic + DA) ÷ 30 (some firms use 26) × Unused EL days; tax-exempt up to ₹25 lakh on retirement/resignation for private employees under Income-tax Act 2025.\n4. Working Hours, Overtime & Women's Night Shifts:\n• OSH Code: Up to 8 hrs/day, 48 hrs/week, normal spread-over ≤ 12 hours; ≥1 paid weekly off; Overtime paid at 2× normal rate with signed overtime register; women may work night shifts with consent + safety & transport arrangements.\n5. Seven Exit Types & 4-Point Exit Checklist:\n• Resignation (written acceptance), Retirement/Superannuation (58 or 60 yrs), Termination for Misconduct (charge sheet + domestic enquiry + natural justice), Termination for Performance/Redundancy (notice + retrenchment comp under IR Code), Absconding (issue notices first), End of Fixed-Term Contract (gratuity if ≥1 yr service), Death/Disablement (gratuity has NO 5-yr condition).\n• Exit Checklist: Resignation accepted & handover done → Assets/ID/IT returned + departmental clearance + exit interview → F&F paid within 2 WORKING DAYS + PF transfer/withdrawal → Relieving Letter (confirms release) & Experience Letter (states role, tenure & conduct).",
                diagramTitle = "Employee Journey (7 Stages) & Exit Clearance Flow",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "1–2. Offer, Appointment Letter & Joining Kit (PAN, Aadhaar, UAN, EPF Form 11, PF e-Nomination, Form 124, Policies)",
                    "3–4. Probation (typically 3–6 months; shorter notice) → Written Confirmation Letter after review",
                    "5. Lifecycle Growth: Yearly Increment · Promotion (higher grade) · Lateral Transfer · Demotion (requires fair process)",
                    "6. Resignation & Handover: Notice served or bought out; IT, Admin, Finance & HR clearance + Exit Interview",
                    "7. Final Closure: F&F paid within 2 working days + Relieving Letter + Experience Letter"
                ),
                tableHeaders = listOf("Employment / LOP Category", "Basis / Divisor", "Practical Rule or Example (₹30,000 Pay in 31d Month)"),
                tableRows = listOf(
                    "Permanent / Probationer|Open-ended / 3–6m trial|Full statutory rights after confirmation; written probation extension",
                    "Intern vs. Consultant|Fixed stipend / Project invoice|Intern: student, no PF/ESI by default. Consultant: TDS, not employee",
                    "Casual / Part-time / Gig|Daily / Pro-rata / Task-based|Casual gets min wages; Gig covered under SS Code welfare schemes",
                    "LOP — 30-Day Fixed|Salary ÷ 30|₹30,000 ÷ 30 = ₹1,000.00 deducted for 1 LOP day",
                    "LOP — Actual Calendar (31)|Salary ÷ Calendar Days|₹30,000 ÷ 31 = ₹967.74 deducted for 1 LOP day",
                    "LOP — 26 Working Days|Salary ÷ 26|₹30,000 ÷ 26 = ₹1,153.85 deducted for 1 LOP day"
                ),
                workedStepByStepExample = "Why LOP Divisor Policy Must Be Written:\nTake an employee earning ₹30,000/month taking 1 LOP day in July (31 days):\n• Fixed 30-day policy → ₹30,000 ÷ 30 = ₹1,000.00 cut.\n• Actual calendar-day policy → ₹30,000 ÷ 31 = ₹967.74 cut.\n• 26 working-day policy → ₹30,000 ÷ 26 = ₹1,153.85 cut.\nBest Practice: Apply calendar days consistently for current-month payroll and 30 days for arrears, and disclose the exact divisor in the Leave & Attendance Policy!",
                psuExampleTitle = "Mandatory 2-Working-Day F&F Rule & Relieving vs. Experience Letter",
                psuExampleBody = "Under Code on Wages 2019 (in force Nov 2025), earned wages on resignation, dismissal, or removal must be settled within 2 working days of the last working day. Always issue both a Relieving Letter (confirms formal release from duties) and an Experience Letter (certifies designation, dates & conduct).",
                formulasAndMnemonics = listOf(
                    "EL Encashment = [(Basic + DA) ÷ 30] × Unused EL Days (Exempt up to ₹25 Lakh on retirement/resignation)",
                    "EPF Form 11 = Past PF/EPS Joining Declaration | Tax Form 124 = Replaced Form 12BB from 1 Apr 2026"
                ),
                examTraps = listOf(
                    "TRAP: Form 12BB for employee tax declarations was renamed FORM 124 under the Income-tax Act 2025 (from 1 Apr 2026)!",
                    "TRAP: Absconding staff CANNOT be summarily deleted without first issuing written notices and following a fair termination record."
                ),
                flashcards = listOf(
                    StudyFlashcard("What replaced Form 12BB in the joining checklist from 1 Apr 2026?", "Form 124 under the Income-tax Act 2025.", "TAX 2025"),
                    StudyFlashcard("Compare 1 LOP day on ₹30,000 salary in a 31-day month (30 vs 31 vs 26 divisor).", "30-day = ₹1,000.00 · 31-day = ₹967.74 · 26-day = ₹1,153.85.", "PAYROLL"),
                    StudyFlashcard("Relieving Letter vs. Experience Letter?", "Relieving Letter confirms release from duties; Experience Letter states designation, tenure & conduct.", "EXIT")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "On a monthly salary of ₹30,000 during a 31-day month, which LOP divisor gives the LARGEST single-day deduction?",
                        options = listOf("Actual calendar days (31)", "30-day fixed basis", "26 working-day basis", "All deduct identically"),
                        correctIndex = 2,
                        explanation = "Dividing ₹30,000 by 26 working days equals ₹1,153.85/day—higher than 30-day (₹1,000) or 31-day (₹967.74)."
                    ),
                    QuickCheckItem(
                        question = "Which EPF form does a new joiner submit to declare past PF membership and EPS pension eligibility?",
                        options = listOf("Form 11", "Form 19", "Form 124", "Form 130"),
                        correctIndex = 0,
                        explanation = "EPF Form 11 is submitted at joining to declare prior UAN/PF membership and EPS eligibility."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 4,
            id = "hb_04_pay_and_payroll",
            part = HandbookPart.PART_B_PAY_TAX,
            title = "04 · Pay, Benefits & Payroll",
            subtitle = "5 Payroll Formulas, Salary Design, 5 Worker Types, 7-Step Cycle & Sheets",
            pageRange = "pp. 9–11",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("₹25k PF Check", "50% Wage Rule"),
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_04_pay_and_payroll",
                topicId = "hb_04_pay_and_payroll",
                topicTitle = "04 · Pay, Benefits & Payroll",
                domain = "Handbook · Part B: Pay & Tax",
                difficultyTier = 2,
                plainEnglishIntro = "Compensation & Benefits designs fair pay bands, allowances, and welfare perks, while Payroll turns attendance, overtime, and statutory rules into exact monthly bank payouts, tax deposits, and reconciled ledgers.",
                everydayAnalogy = "C&B is the architect who designs a house's rooms and utilities (Basic 40–50%, HRA, NPS, GMC); Payroll is the monthly facility operator checking meter readings (25th cut-off), paying bills (7th/15th), and balancing the ledger.",
                summary = "Covers Direct vs. Indirect pay, 5 core Payroll formulas, 5 worker types (On-roll, Off-roll, Apprentice, FTC, C2H), Salary Structure Design (50% Wage Rule, Compa-ratio, Job Evaluation), 7 Benefits (including 14% Employer NPS tax-free in New Regime), 7-step Monthly Payroll Cycle, and Off-roll/Apprentice sheet snapshots.",
                detailedConceptText = "1. Direct vs. Indirect Compensation, Allowances & Deductions:\n• Direct Compensation: Wage, salary, bonus, incentives, overtime.\n• Indirect Compensation: Allowances, health/accident insurance, retirement plans, paid leave, perks.\n• Core Allowances: Basic, HRA, TA (Travel), DA (Dearness), Special Allowance.\n• Deductions: Employee PF, ESI, Professional Tax, TDS, canteen & loan recoveries (Gratuity is PAID BY EMPLOYER—never deducted from employee!).\n2. Five Essential Payroll Formulas:\n• Gross Salary = All earnings before deductions (Basic + HRA + allowances).\n• Net Salary = Gross Salary − Deductions.\n• CTC = Gross Salary + Employer Contributions (PF, ESI, EDLI, Admin, Gratuity provision, Insurance).\n• Earned Salary = Standard Salary × (Paid Days − LOP) ÷ Days in Month (Arrears use 30-day basis).\n• Overtime Rate = (Monthly Pay ÷ 30 ÷ 8) per hour × 2 (Code doubles normal rate).\n3. Salary Structure Design & Benefits:\n• Basic Pay is usually 40–50% of CTC; keep Code 'Wages' ≥ 50% of total remuneration (50% Wage Rule).\n• Compa-Ratio = Actual Salary ÷ Grade Midpoint (< 1.00 = paid below market midpoint).\n• Employee Benefits: Group Medical Insurance (GMC, hospital cover above ESIC ceiling), GPA/GTL accident & life cover, Employer NPS (up to 14% of Basic+DA tax-free in New Regime!), ESOPs, Reimbursements (against bills), Loans (large interest-free loans can trigger taxable perquisite), Meal/wellness allowances.\n4. Mandatory Next-Cycle Payroll Checks (Nov 2026):\n• PF ceiling is now ₹25,000 (from 17 Sep 2026) — re-test EPS, EDLI & Admin bases!\n• ESI applies ONLY while Code wages stay ≤ ₹21,000 — test eligibility on base Wages, NOT on arrears-inflated gross!",
                diagramTitle = "7-Step Monthly Payroll Cycle (25th to Ledger Reconciliation)",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "1. Cut-off (~25th): Freeze attendance, LOP, overtime, joiners, leavers, arrears & advances",
                    "2. Process: Calculate gross earnings, 50% Wage check, PF, ESI, PT & TDS",
                    "3. Validate: Compare month-over-month variances & investigate anomalies",
                    "4. Approve: Obtain Finance and HR sign-off before banking",
                    "5. Pay (by 7th): Credit net salaries via bank transfer and publish payslips",
                    "6. Remit: TDS by 7th · PF ECR & ESIC by 15th · PT & LWF per state deadline",
                    "7. Reconcile: Match payroll register with GL & bank statement and archive"
                ),
                tableHeaders = listOf("Worker / Payroll Model", "Employer & Compliance Mechanics", "Billing / Gratuity Highlights"),
                tableRows = listOf(
                    "On-Roll Regular|Company's own payroll; appointment letter|Full statutory benefits; Gratuity after 5 yrs",
                    "Off-Roll (Staffing)|Deployed by contractor; contractor runs payroll|Client pays CTC + Fee + 18% GST; Client remains liable on default",
                    "Fixed-Term (FTC)|Direct fixed-period company contract|Pro-rata same benefits as regular; Gratuity after 1 year!",
                    "Contract-to-Hire (C2H)|Starts on contract; performance conversion|Converts to permanent on review",
                    "Off-Roll Sheet Sample|Std Gross ₹17,396 → Earned ₹22,615 (arrears)|Net ₹19,062 → CTC ₹26,000 → Invoice ₹31,011.20",
                    "Apprentice Sample|₹14,500×28÷30=₹13,534 + OT ₹1,433.50|Less DBT ₹1,500 + Ins ₹150 + Fee ₹600 + 18% GST = ₹16,776.70"
                ),
                workedStepByStepExample = "Off-Roll Waterfall (From Basic to Invoice):\nBasic ₹16,025 + HRA ₹1,371 + Arrears ₹5,219 = Earned Gross ₹22,615.\nAdd Employer Costs: PF Employer ₹764 + EPS ₹1,736 + Admin & EDLI ₹208 + ESI Employer ₹677 → CTC = ₹26,000.\nBilling: ₹26,000 + 4% Service Fee (₹1,040) = ₹27,040 + 18% GST (₹4,867.20) − Canteen Recovery (₹896) = Final Invoice ₹31,011.20.",
                psuExampleTitle = "Testing ESI Eligibility During Arrear Payout Months",
                psuExampleBody = "Notice in the Off-roll sample above: Standard Gross is ₹17,396 (eligible for ESIC ≤ ₹21,000), while Arrears pushed Earned Gross temporarily to ₹22,615. Never accidentally drop an employee mid-contribution-period solely because one-time arrears crossed ₹21,000!",
                formulasAndMnemonics = listOf(
                    "Employer NPS Exemption (New Regime): Up to 14% of (Basic + DA) tax-free!",
                    "Compa-Ratio = Salary ÷ Pay-Grade Midpoint | CTC = Gross + Employer Statutory & Gratuity Costs"
                ),
                examTraps = listOf(
                    "TRAP: Gratuity is an EMPLOYER cost added to CTC — NEVER deduct Gratuity from an employee's Gross Salary!",
                    "TRAP: In the New Tax Regime, employer NPS contribution up to 14% of (Basic + DA) remains deductible!"
                ),
                flashcards = listOf(
                    StudyFlashcard("How much Employer NPS contribution is tax-free in the New Tax Regime?", "Up to 14% of (Basic + DA).", "TAX TIP"),
                    StudyFlashcard("Should ESI eligibility be tested on arrears-inflated gross?", "No — test ESI on base Code wages (≤ ₹21,000), not one-time arrears spikes.", "PAYROLL"),
                    StudyFlashcard("Compa-ratio formula and meaning of Compa-ratio < 1.0?", "Actual Salary ÷ Grade Midpoint; < 1.0 means paid below grade midpoint.", "C&B")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "Which payroll component is strictly an EMPLOYER cost in CTC and must NEVER be deducted from an employee's Gross Salary?",
                        options = listOf("Professional Tax", "Employee PF (12%)", "Gratuity provision", "ESIC employee share (0.75%)"),
                        correctIndex = 2,
                        explanation = "Gratuity is entirely funded by the employer (added to CTC as ~4.81% of Basic) and is never deducted from employee pay."
                    ),
                    QuickCheckItem(
                        question = "In a typical monthly payroll cycle, by which date must deducted TDS be deposited and by which date must PF ECR/ESIC be filed?",
                        options = listOf("TDS 15th; PF/ESI 7th", "TDS 7th; PF/ESI 15th", "Both on 25th", "Both on last day"),
                        correctIndex = 1,
                        explanation = "Monthly salary & TDS deposit are due by the 7th of the next month; PF ECR & ESIC are due by the 15th."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 5,
            id = "hb_05_income_tax_salary",
            part = HandbookPart.PART_B_PAY_TAX,
            title = "05 · Income Tax on Salary (2025 Act)",
            subtitle = "Sec 392, Form 130/124/138, 2026-27 Slabs, ₹12L Rebate & HRA",
            pageRange = "pp. 11–12",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("Income-tax Act 2025", "Form 130 / Sec 392"),
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_05_income_tax_salary",
                topicId = "hb_05_income_tax_salary",
                topicTitle = "05 · Income Tax on Salary (2025 Act)",
                domain = "Handbook · Part B: Pay & Tax",
                difficultyTier = 2,
                plainEnglishIntro = "The Income-tax Act 2025 replaced the 1961 Act effective 1 April 2026. Employers deduct salary TDS every month under Section 392 (formerly Section 192), while the default New Regime offers a ₹75,000 standard deduction and nil tax up to ₹12 lakh taxable income (~₹12.75L salary).",
                everydayAnalogy = "The highway toll rates (2026-27 slabs and ₹75k deduction) stayed familiar, but every signboard and receipt was renumbered on 1 April 2026: Form 16 became Form 130, Form 24Q became Form 138, and Form 12BB became Form 124.",
                summary = "Complete FY 2026-27 salary TDS guide: 1961-vs-2025 Act form/section mapping, New vs. Old Regime slabs/rebates/deductions, effective tax chart (₹8L to ₹30L), step-by-step ₹10L & ₹18L computations, Old Regime 3-part HRA formula, and the 5-step annual TDS workflow.",
                detailedConceptText = "1. What Changed in Names on 1 April 2026 (Income-tax Act 2025):\n• TDS on Salary: Section 192 → Section 392.\n• Annual Salary TDS Certificate: Form 16 → Form 130 (Note: Form 16 stays valid for tax year 2025-26; Form 130 applies from 2026-27 onwards!).\n• Employee Investment/Regime Declaration: Form 12BB → Form 124.\n• Quarterly Salary TDS Return: Form 24Q → Form 138 (due 31 Jul, 31 Oct, 31 Jan, 31 May).\n• Zero-Tax Rebate (New Regime): Section 87A → Section 157.\n2. New Regime (Default) vs. Old Regime (Optional) for 2026-27:\n• New Regime Slabs: ₹0–4L Nil | 4–8L 5% | 8–12L 10% | 12–16L 15% | 16–20L 20% | 20–24L 25% | >₹24L 30% + 4% Cess.\n• New Regime Standard Deduction & Rebate: ₹75,000 Std Deduction; Tax NIL if taxable income ≤ ₹12L (~₹12.75L gross salary!). Employer NPS allowed; 80C/HRA/LTA disallowed.\n• Old Regime Slabs: ₹0–2.5L Nil | 2.5–5L 5% | 5–10L 20% | >₹10L 30% + 4% Cess; ₹50,000 Std Deduction; Rebate only ≤ ₹5L taxable; allows 80C (₹1.5L), 80D, HRA, LTA, home-loan interest.\n• Both Regimes: Professional Tax paid is deductible under BOTH regimes!\n3. Old Regime HRA Exemption = Least of 3 Amounts:\n• 1. Actual HRA received.\n• 2. Rent paid − 10% of (Basic + DA).\n• 3. 50% of (Basic + DA) for metro cities (list widened in 2026), or 40% for non-metros.\n4. Five-Step Annual Salary TDS Workflow:\n• 1. Declaration: Collect Form 124 (New Regime default if unsubmitted).\n• 2. Projection: Estimate annual taxable pay & spread TDS evenly.\n• 3. Deduct & Deposit: Deduct monthly; deposit challan by 7th of next month.\n• 4. Quarterly Return: File Form 138 by 31 Jul, 31 Oct, 31 Jan & 31 May.\n• 5. Certificate: Issue Form 130 to employees by 15 June.",
                diagramTitle = "New Regime Annual Tax Escalation (2026-27, Incl. 4% Cess)",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "₹8L · ₹10L · ₹12.75L Salary: ₹0 Tax (Section 157 rebate wipes tax up to ₹12L taxable income!)",
                    "₹15,00,000 Gross Salary: ₹97,500 Annual Tax (6.5% effective rate incl. 4% cess)",
                    "₹18,00,000 Gross Salary: ₹1,50,800 Annual Tax (8.4% effective · ~₹12,567/mo TDS)",
                    "₹24,00,000 Gross Salary: ₹2,92,500 Annual Tax (12.2% effective)",
                    "₹30,00,000 Gross Salary: ₹4,75,800 Annual Tax (15.9% effective)"
                ),
                tableHeaders = listOf("Income-tax Purpose", "Old Act 1961", "Income-tax Act 2025 (1 Apr 2026+)"),
                tableRows = listOf(
                    "Salary TDS Provision|Section 192|Section 392",
                    "Annual TDS Certificate|Form 16 (till FY 25-26)|Form 130 (issue by 15 June)",
                    "Tax Declaration Form|Form 12BB|Form 124 (regime & claims)",
                    "Quarterly TDS Return|Form 24Q|Form 138 (31 Jul/Oct/Jan/May)",
                    "Rebate Provision|Section 87A (₹5L old)|Section 157 (₹12L new regime taxable)"
                ),
                workedStepByStepExample = "Case A — Salary ₹10,00,000 (New Regime 2026-27):\nTaxable = 10,00,000 − 75,000 = ₹9,25,000. Slab tax = (4L×5% = 20,000) + (1.25L×10% = 12,500) = ₹32,500. Since taxable ≤ ₹12L, Section 157 Rebate reduces Tax to NIL!\nCase B — Salary ₹18,00,000 (New Regime 2026-27):\nTaxable = 18,00,000 − 75,000 = ₹17,25,000. Tax = 20,000 (4–8L) + 40,000 (8–12L) + 60,000 (12–16L) + 25,000 (1.25L × 20%) = ₹1,45,000. Add 4% Cess (₹5,800) = ₹1,50,800/year (~₹12,567/month TDS).",
                psuExampleTitle = "FY 2025-26 vs. FY 2026-27 Transition Rule for HR",
                psuExampleBody = "When issuing certificates in June 2026 for FY 2025-26, HR still uses Form 16. For salary TDS deducted from 1 April 2026 (FY 2026-27) onwards, switch payroll templates to Section 392, Form 124, Form 138, and Form 130.",
                formulasAndMnemonics = listOf(
                    "2025 Act Map: Sec 192→392 · Form 16→130 · Form 12BB→124 · Form 24Q→138 · Sec 87A→157",
                    "New Regime Zero-Tax Threshold: ~₹12.75L Gross Salary (₹12L Taxable + ₹75k Std Deduction)"
                ),
                examTraps = listOf(
                    "TRAP: Standard Deduction is ₹75,000 in the New Regime vs. ₹50,000 in the Old Regime!",
                    "TRAP: Professional Tax paid is deductible from salary in BOTH Old and New regimes!"
                ),
                flashcards = listOf(
                    StudyFlashcard("What is the New Regime annual tax + cess on ₹18,00,000 salary (2026-27)?", "₹1,50,800/year (~₹12,567/month TDS) after ₹75k standard deduction + 4% cess.", "NUMERICAL"),
                    StudyFlashcard("Form 16, Form 12BB, Form 24Q, Sec 192 & Sec 87A under 2025 Act?", "Form 130, Form 124, Form 138, Section 392 & Section 157 respectively.", "TAX 2025"),
                    StudyFlashcard("Three-part Old Regime HRA exemption rule?", "Least of: Actual HRA; Rent paid − 10% (Basic+DA); 50% metro / 40% non-metro of (Basic+DA).", "FORMULA")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "Which new form replaced quarterly salary TDS return Form 24Q from 1 April 2026?",
                        options = listOf("Form 124", "Form 130", "Form 138", "Form 392"),
                        correctIndex = 2,
                        explanation = "Quarterly salary TDS returns moved from Form 24Q to Form 138 (due 31 Jul, 31 Oct, 31 Jan, 31 May)."
                    ),
                    QuickCheckItem(
                        question = "On an annual salary of ₹15,00,000 under the default New Tax Regime (FY 2026-27), what is the approximate total annual tax including 4% cess?",
                        options = listOf("Nil (covered by rebate)", "₹97,500", "₹1,50,800", "₹2,92,500"),
                        correctIndex = 1,
                        explanation = "Taxable ₹14.25L → 20k + 40k + 33.75k (2.25L×15%) = ₹93,750 + 4% cess (₹3,750) = ₹97,500."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 6,
            id = "hb_06_statutory_dues",
            part = HandbookPart.PART_C_COMPLIANCE_LAW,
            title = "06 · Statutory Dues: PF, ESI, EDLI, Gratuity & PT",
            subtitle = "₹25k PF Ceiling (Sep 2026 Split), ESIC ₹21k, EDLI ₹125, Min Wages & State PT",
            pageRange = "pp. 13–14",
            estimatedMinutes = 6,
            whatIsNewTags = listOf("PF ₹25k Ceiling", "Sep 2026 Split ECR"),
            syllabusDomain = "Labour Codes & Legislation",
            lesson = VisualLesson(
                id = "hb_06_statutory_dues",
                topicId = "hb_06_statutory_dues",
                topicTitle = "06 · Statutory Dues: PF, ESI, EDLI, Gratuity & PT",
                domain = "Handbook · Part C: Compliance & Law",
                difficultyTier = 2,
                plainEnglishIntro = "Master the exact statutory rates, Nov 2026 wage ceilings, September 2026 mid-month PF transition rules, minimum wage safeguards, and state-wise Professional Tax & LWF deductions used in live Indian payroll.",
                everydayAnalogy = "Statutory compliance runs on strict speed limits: PF's highway speed limit jumped from ₹15,000 to ₹25,000 on 17 Sep 2026 (requiring a split calculation for Sep), while ESIC stayed at ₹21,000 (₹25,000 for PwD).",
                summary = "Side-by-side reference of Nov 2026 rates & ceilings for PF, ESIC, EDLI, Gratuity, Bonus, Minimum Wages, PT (Gujarat/Maharashtra/UP/TN/Kerala) & LWF — with 4 worked calculations and Sep 2026 transition/rounding rules.",
                detailedConceptText = "1. Updated Contribution Rates & Ceilings (Nov 2026):\n• PF (EPF & EPS, 20+ staff): Employee 12%, Employer 12% split into EPS 8.33% + EPF 3.67%, PLUS separate 0.5% PF Admin + 0.5% EDLI. Ceiling raised to ₹25,000 effective 17 Sep 2026 (₹15,000 before). Govt contributes 1.16% to EPS on wages up to ₹15,000.\n• ESIC (10+ staff; 20 in some states): Employee 0.75% + Employer 3.25% on wages ≤ ₹21,000 (₹25,000 for Persons with Disability). Employee share is NIL if average daily wage ≤ ₹176.\n• EDLI: Employer-funded 0.5% (max ₹125/mo at ₹25k ceiling, up from ₹75 earlier); death-in-service benefit ₹2.5 lakh to ₹7 lakh.\n• Gratuity: 15 ÷ 26 × last wages × completed years (5 yrs regular, 1 yr fixed-term FTC, 0 yrs death/disablement; tax-free up to ₹20 lakh; normally paid within 30 days).\n• Statutory Bonus: Employer pays 8.33% min (or ₹100) to 20% max on wages ≤ ₹21,000 for ≥30 days worked; payable within 8 months of year-end.\n2. September 2026 Transition & Rounding Rules:\n• For September 2026 payroll, compute PF on the ₹15,000 ceiling for 1–16 Sep and ₹25,000 for 17–30 Sep, then file ONE combined ECR!\n• Round ESIC UP to the next rupee; round PF to the NEAREST rupee.\n3. Minimum Wages & Equal Remuneration (Code on Wages):\n• Central Govt sets National Floor Wage (states cannot go below it); state min wages reflect area, skill & hazard.\n• Monthly check: Monthly min wage ≈ daily rate × 26 — never let LOP or deductions push pay below minimum wage (deductions capped at 50%; equal pay regardless of gender or transgender status).\n4. State Professional Tax (PT, Capped ₹2,500/yr) & LWF:\n• Gujarat: Nil ≤₹12,000; ₹200/mo above (₹2,400/yr).\n• Maharashtra Men: Nil ≤₹7,500; ₹175 (7,501–10k); ₹200/mo & ₹300 Feb (₹2,500/yr).\n• Maharashtra Women: Nil up to ₹25,000! ₹200/mo & ₹300 Feb above.\n• Uttar Pradesh: No PT (Nil) | Tamil Nadu & Kerala: Half-yearly via local bodies.\n• LWF (Labour Welfare Fund): Small fixed state-wise contributions (e.g. GJ, MH, KA, TN, WB).",
                diagramTitle = "Nov 2026 Statutory Wage Ceilings & Rate Ladder",
                diagramType = "COMPARE",
                diagramNodes = listOf(
                    "Before 17 Sep 2026: PF / EPS / EDLI ceiling = ₹15,000 (Max EDLI = ₹75/mo)",
                    "ESIC Unchanged: ₹21,000 wage ceiling (₹25,000 for Persons with Disability; Emp 0.75% + Er 3.25%)",
                    "From 17 Sep 2026 (S.O. 5109(E)): PF / EPS / EDLI ceiling = ₹25,000 (Max EDLI = ₹125/mo; Emp 12% + Er 12% + 0.5% Admin + 0.5% EDLI)"
                ),
                tableHeaders = listOf("Worked Statutory Case", "Step-by-Step Math", "Final Output"),
                tableRows = listOf(
                    "PF on ₹20,000 wages|Emp 12%=₹2,400 · Er EPS 8.33%=₹1,666 + EPF ₹734 · Admin ₹100 + EDLI ₹100|Emp ₹2,400 · Er ₹2,600",
                    "ESIC on ₹18,000 wages|Emp 0.75% = ₹135 · Er 3.25% = ₹585|₹720 total monthly ESIC",
                    "Gratuity (₹30,000, 8 yrs)|30,000 × 15 ÷ 26 × 8|₹1,38,462 lump sum",
                    "Bonus (₹10,000, 8.33%)|10,000 × 12 × 8.33%|₹9,996 annual bonus",
                    "PT ₹30k/mo (MH Man vs GJ)|MH Man: 200×11 + 300 Feb = ₹2,500 | GJ: 200×12 = ₹2,400|UP: Nil · MH Woman: ₹2,500 (>₹25k)"
                ),
                workedStepByStepExample = "Sep 2026 Mid-Month PF Ceiling Split:\nSuppose a staff member has Basic = ₹24,000 in September 2026 (30 days).\n• 1–16 Sep (16 days): Pro-rated on ₹15,000 ceiling (₹15,000 × 16/30 = ₹8,000 PF base).\n• 17–30 Sep (14 days): Pro-rated on ₹25,000 ceiling (₹24,000 × 14/30 = ₹11,200 PF base).\n• Combine both halves into ONE ECR filing for September 2026 (due 15 Oct 2026)!",
                psuExampleTitle = "State of Work Determines Professional Tax",
                psuExampleBody = "PT always follows the STATE WHERE THE EMPLOYEE WORKS, not where company HQ sits. A woman earning ₹24,000/month in Mumbai pays ₹0 PT (Maharashtra woman exemption ≤ ₹25,000), while a man earning ₹24,000 in Ahmedabad pays ₹200/month (₹2,400/yr).",
                formulasAndMnemonics = listOf(
                    "Rounding Rule: ESIC rounds UP to next ₹1 | PF rounds to NEAREST ₹1",
                    "Employer PF Split: 12% Total (8.33% EPS + 3.67% EPF) + Separate 0.5% Admin + Separate 0.5% EDLI"
                ),
                examTraps = listOf(
                    "TRAP: In Maharashtra, women pay NIL Professional Tax up to ₹25,000/month (men's exemption ends at ₹7,500)!",
                    "TRAP: Employer PF is 12% + 0.5% Admin + 0.5% EDLI (= 13% total outflow), NOT '13% including 1% admin'!"
                ),
                flashcards = listOf(
                    StudyFlashcard("PF rates breakdown: Employee, Employer EPS/EPF, Admin & EDLI?", "Emp 12%; Er 12% (8.33% EPS + 3.67% EPF) + separate 0.5% Admin + 0.5% EDLI (₹25k cap).", "STATUTE"),
                    StudyFlashcard("Maharashtra PT threshold for Men vs Women (2026-27)?", "Men: Nil ≤ ₹7,500 (₹2,500/yr above); Women: Nil ≤ ₹25,000/month.", "PT SLAB"),
                    StudyFlashcard("Sep 2026 PF ceiling transition filing rule?", "Calculate 1–16 Sep on ₹15,000 ceiling and 17–30 Sep on ₹25,000 ceiling; file ONE combined ECR.", "NOV 2026")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "On PF wages of ₹20,000/month under the Nov 2026 rules, what is the TOTAL employer outflow (Employer PF + Admin + EDLI)?",
                        options = listOf("₹2,400", "₹2,500", "₹2,600", "₹2,700"),
                        correctIndex = 2,
                        explanation = "Employer 12% (₹2,400) + Admin 0.5% (₹100) + EDLI 0.5% (₹100) = ₹2,600 total employer cost."
                    ),
                    QuickCheckItem(
                        question = "How are fractional rupees rounded in monthly ESIC vs. PF challans?",
                        options = listOf("Both round down", "ESIC rounds UP to next rupee; PF rounds to nearest rupee", "PF rounds up; ESIC to nearest rupee", "Neither allows rounding"),
                        correctIndex = 1,
                        explanation = "Standard compliance rule: round ESIC UP to the next rupee and PF to the nearest rupee."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_LABOUR
            )
        ),

        HandbookChapter(
            sectionNumber = 7,
            id = "hb_07_labour_codes_laws",
            part = HandbookPart.PART_C_COMPLIANCE_LAW,
            title = "07 · Labour Codes, POSH, OSH & DPDP",
            subtitle = "21 Nov 2025 Effective Timeline, 4 Codes, POSH ICC, OSH Duties & DPDP 2027",
            pageRange = "pp. 15–16",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("Codes Active", "DPDP 13 May 2027"),
            syllabusDomain = "Labour Codes & Legislation",
            lesson = VisualLesson(
                id = "hb_07_labour_codes_laws",
                topicId = "hb_07_labour_codes_laws",
                topicTitle = "07 · Labour Codes, POSH, OSH & DPDP",
                domain = "Handbook · Part C: Compliance & Law",
                difficultyTier = 2,
                plainEnglishIntro = "India replaced 29 central labour statutes with 4 Labour Codes in force since 21 November 2025 (final central rules notified 8–9 May 2026). Alongside them, HR must enforce POSH Act 2013, OSH workplace safety, LWF/Shops & Est., and the DPDP Act 2023 (core duties starting 13 May 2027).",
                everydayAnalogy = "The 4 Labour Codes form the chassis of workplace compliance; POSH guards dignity, OSH guards physical safety, and DPDP Act 2023 locks the digital vault around employee & candidate personal data (with fines up to ₹250 crore!).",
                summary = "Chronological 2025–2026 Labour Code rollout timeline, 4 Codes consolidation table, 50% Wage Rule in action, POSH Act 2013 thresholds & ₹50,000 penalty, LWF / Apprentices / Shops & Establishments overview, 6 OSH safety duties, and 6 HR tasks under the DPDP Act 2023.",
                detailedConceptText = "1. Rollout Timeline (Nov 2025 – Nov 2026):\n• 21 Nov 2025: All 4 Labour Codes (merging 29 Acts) took effect.\n• 8–9 May 2026: Final central rules notified (states such as Gujarat, AP & UP issued final state rules by Oct 2026).\n• 17 Sep 2026: PF/EPS/EDLI wage ceiling rose ₹15,000 → ₹25,000.\n• 15 Oct 2026: Split-month September PF ECR due.\n• 30 Nov 2026: FY 2025-26 Statutory Bonus payout deadline (within 8 months).\n2. POSH Act, 2013 (Prevention of Sexual Harassment):\n• Applies to EVERY workplace (public or private), whatever the headcount!\n• Internal Committee (ICC) mandatory at ≥ 10 employees; smaller units use District Local Committee (LCC).\n• Protects women from unwelcome physical contact, sexual favour demands, sexual remarks, and pornography.\n• Filing window: Within 3 months of incident (extendable by +3 months for valid reason). Penalty: Fine up to ₹50,000 (higher + licence loss for repeat offences).\n3. OSH Safety & Health Duties:\n• Safe premises/PPE, Safety Committee & Officer above worker threshold, Record & report accidents/fatalities, Drinking water/toilets/first-aid (Canteen ≥100; Creche ≥50), Free annual health checks for specified/hazardous workers, Employee duty to follow safety rules.\n4. Data Privacy — DPDP Act 2023 & Rules Nov 2025:\n• Roles: Employer = Data Fiduciary; Employee / Candidate = Data Principal. Data Protection Board launched 2025; core employer duties begin 13 May 2027.\n• 6 HR Tasks: Plain-language Notice & Purpose; Employment use only (collect minimum needed); Strict security, encryption & access logs; Vendor data-protection addenda (payroll, BGV, HRMS); Breach notification plan (Board + affected people); Retention/deletion once legal need ends. Penalties up to ₹250 crore!",
                diagramTitle = "2025–2027 HR Legal Enforcement Timeline",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "21 Nov 2025: Four Labour Codes in force (29 laws merged) + DPDP Rules 2025 notified",
                    "8–9 May 2026: Final Central Labour Code Rules notified (States issuing rules)",
                    "17 Sep 2026: PF/EPS/EDLI ceiling ₹15,000 → ₹25,000 (Sept split ECR due 15 Oct 2026)",
                    "30 Nov 2026: Statutory Bonus payout due for FY 2025-26",
                    "13 May 2027: Core DPDP Act 2023 employer compliance duties take effect (max penalty ₹250 Cr)"
                ),
                tableHeaders = listOf("Statute / Code", "Scope & Merged Acts", "Mandatory HR Trigger / Penalty"),
                tableRows = listOf(
                    "Code on Wages 2019|Replaces 4 Acts (Pay, Min Wage, Bonus, Equal Rem)|Universal floor/min wage, 50% Wage Rule, 2-day F&F",
                    "IR Code 2020|Replaces 3 Acts (TU, Standing Orders, ID Act)|GRC ≥20 · Standing Orders & Closure ≥300 · 15d re-skilling",
                    "Social Security 2020|Replaces 9 Acts (EPF, ESI, Maternity, Gratuity)|PF ₹25k · ESIC ₹21k · FTC Gratuity 1 yr · Gig Fund",
                    "OSHWC Code 2020|Replaces 13 Acts (Factories, CLRA, Migrant, Mines)|8h/48h · Leave 180d (1/20) · Creche ≥50 · Contract ≥50",
                    "POSH Act 2013|All workplaces (whatever headcount)|ICC mandatory ≥10 staff · 3m+3m complaint · ₹50,000 fine",
                    "DPDP Act 2023|Employer = Fiduciary; Staff = Principal|Core duties 13 May 2027 · Penalties up to ₹250 Crore"
                ),
                workedStepByStepExample = "DPDP Act Readiness Check for Hiring & BGV:\nStep 1 (Collect): Issue a plain-language privacy notice on the job portal stating why PAN/Aadhaar/BGV docs are collected.\nStep 2 (Process & Restrict): Encrypt payroll/personnel files and restrict HRMS access strictly by role.\nStep 3 (Vendors & Deletion): Execute Data Processing Agreements with external BGV/payroll vendors and purge rejected-candidate resumes after retention expires.",
                psuExampleTitle = "Mandatory Actions When Workforce Crosses Key Thresholds",
                psuExampleBody = "At 10 staff → POSH ICC + Gratuity/ESIC triggers apply; at 20 staff → EPF + IR Code GRC apply; at 50 staff → Maternity/OSH Creche + Contract Labour rules apply; at 100 staff → Canteen + Works Committee apply; at 300 staff → Standing Orders & Govt Closure/Retrenchment permission apply.",
                formulasAndMnemonics = listOf(
                    "Codes Effective: 21 Nov 2025 | Central Rules: 8–9 May 2026 | PF ₹25k: 17 Sep 2026 | DPDP Core: 13 May 2027",
                    "POSH Numbers: ≥10 staff (ICC) · 3+3 months (Filing) · ₹50,000 (Non-compliance fine)"
                ),
                examTraps = listOf(
                    "TRAP: Even a 5-person office is covered by POSH Act 2013 — under 10 staff complaints go to the District Local Committee instead of an internal ICC!",
                    "TRAP: Under IR Code, retrenchment requires notice + 15 days' average pay/completed year PLUS 15 days' wages to the Worker Re-skilling Fund!"
                ),
                flashcards = listOf(
                    StudyFlashcard("When did the 4 Labour Codes take effect and when were final central rules notified?", "In force since 21 Nov 2025; final central rules notified 8–9 May 2026.", "TIMELINE"),
                    StudyFlashcard("DPDP Act 2023 penalty cap and core employer compliance start date?", "Up to ₹250 crore; core employer duties begin 13 May 2027.", "DPDP"),
                    StudyFlashcard("POSH Act 2013 non-compliance fine & complaint timeline?", "Fine up to ₹50,000 (repeat risk of licence loss); complaint within 3 months (+3 months for good cause).", "POSH")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "When do core employer personal-data compliance duties under the DPDP Rules 2025 take effect?",
                        options = listOf("21 November 2025", "1 April 2026", "17 September 2026", "13 May 2027"),
                        correctIndex = 3,
                        explanation = "DPDP Rules were notified in Nov 2025 with phased rollout: Board in 2025 and core employer duties starting 13 May 2027."
                    ),
                    QuickCheckItem(
                        question = "Under the POSH Act 2013, if an office employs fewer than 10 workers, where is a sexual harassment complaint filed?",
                        options = listOf("Nowhere — act only applies ≥10 staff", "District Local Committee (LC)", "EPFO Regional Office", "Industrial Tribunal directly"),
                        correctIndex = 1,
                        explanation = "POSH applies to ALL workplaces; establishments under 10 employees route complaints to the District Local Committee."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_LABOUR
            )
        )
    )
}
