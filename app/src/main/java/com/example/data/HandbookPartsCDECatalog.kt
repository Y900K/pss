package com.example.data

/**
 * Sections 08–16 of the HR, Payroll & Labour Law Handbook (Updated 2 November 2026):
 * Part C End (Sec 08–10), Part D (Performance & Relations: Sec 11–14), and Part E (Reference & Revision: Sec 15–16).
 */
internal object HandbookPartsCDECatalog {

    val chapters: List<HandbookChapter> = listOf(
        HandbookChapter(
            sectionNumber = 8,
            id = "hb_08_forms_due_dates",
            part = HandbookPart.PART_C_COMPLIANCE_LAW,
            title = "08 · Forms, Registers & Due Dates",
            subtitle = "Monthly/Quarterly/Annual Compliance Calendar, Statutory Forms & 7 Registers",
            pageRange = "pp. 16–17",
            estimatedMinutes = 4,
            whatIsNewTags = listOf("Form 130 / 138", "E-Registers"),
            syllabusDomain = "Labour Codes & Legislation",
            lesson = VisualLesson(
                id = "hb_08_forms_due_dates",
                topicId = "hb_08_forms_due_dates",
                topicTitle = "08 · Forms, Registers & Due Dates",
                domain = "Handbook · Part C: Compliance & Law",
                difficultyTier = 2,
                plainEnglishIntro = "Compliance is mostly about filing the right statutory return on the exact due date and keeping up-to-date electronic registers ready for inspection.",
                everydayAnalogy = "Think of this chapter as an HR officer's recurring desk calendar: 25th cut-off, 7th salary & TDS, 15th PF ECR & ESIC, quarter-ends Form 138, 15 June Form 130, and 30 November Bonus.",
                summary = "Complete operational calendar of monthly, quarterly, and annual statutory filings, subject-wise PF/ESIC/Gratuity/Tax/Bonus forms, the 7 mandatory HR registers, electronic One-Registration-One-Licence-One-Return simplification, and state Shops & Establishments compliance.",
                detailedConceptText = "1. Monthly, Quarterly & Annual Compliance Rhythm:\n• ~25th Monthly: Attendance & payroll inputs cut-off.\n• 1st–7th: Salary disbursement (Code on Wages; deductions ≤50%) & Salary TDS Challan deposit (using TAN).\n• 15th: PF combined ECR & payment (interest + damages if late) + ESIC monthly contribution & online return.\n• Month End / State Schedule: Professional Tax & Labour Welfare Fund.\n• Quarterly Form 138 (Salary TDS Return): 31 July, 31 October, 31 January, 31 May.\n• Annual Deadlines: Form 130 TDS Certificates issued by 15 June; Statutory Bonus paid within 8 months of FY-end (30 November for March year-end); Gratuity paid within 30 days of becoming payable (interest if delayed).\n2. Key Forms by Subject:\n• PF: Form 11 (joining declaration), PF e-Nomination, ECR (monthly return), Form 19 (final settlement), Form 10C (EPS pension withdrawal), Form 13 (PF transfer).\n• ESIC: Family declaration, IP number, monthly contribution file, accident injury report.\n• Gratuity: Nomination form, employee claim application, payment notice + proof.\n• Tax (2025 Act): Form 124 (declaration), Form 130 (certificate), Form 138 (quarterly return).\n• Bonus: Computation/payment register & prescribed annual return.\n3. Simplification & Shops & Establishments:\n• The Labour Codes promote ONE registration, ONE licence, and ONE online return per establishment, allowing ALL 7 registers to be maintained electronically.\n• Shops & Establishments Act (State Law): Register within state deadline after opening, renew on time, and display the certificate on premises.",
                diagramTitle = "Monthly, Quarterly & Annual Compliance Clock",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "Monthly 1st–7th: Credit Salaries (Code on Wages) & Deposit Salary TDS Challan (by 7th)",
                    "Monthly 15th: File & Pay Combined PF ECR + Monthly ESIC Contribution",
                    "Monthly ~25th & Month-End: Freeze Next Payroll Inputs + Remit State PT & LWF",
                    "Quarterly (31 Jul · 31 Oct · 31 Jan · 31 May): File Form 138 Salary TDS Return",
                    "Annual: Issue Form 130 (by 15 June) · Pay Statutory Bonus (by 30 November) · Gratuity within 30 days of exit"
                ),
                tableHeaders = listOf("7 Mandatory Registers", "Core Contents Recorded", "Audit Tip"),
                tableRows = listOf(
                    "Employee / Muster Roll|Names, designation, joining & exit dates, daily attendance|Keep electronically synced with biometrics",
                    "Wage Register|Monthly earnings, authorized deductions & net pay|Cross-verify deductions stay ≤ 50% of wages",
                    "Overtime Register|Extra hours worked & 2× overtime paid|Keep employee & supervisor sign-off",
                    "Leave Register|Opening balance, leave availed, encashment & closing|Track 1-in-20 OSH EL accrual & ₹25L exit cap",
                    "Deductions & Advances|Fines, loans, advances & recoveries|Written employee consent required",
                    "Accident & Safety Register|Workplace injuries, near-misses & corrective action|Mandatory ESIC accident report if insured",
                    "Contractor & Contract Staff|Contractor licence, agreement, headcount & PF/ESI proofs|Protects Principal Employer during audits"
                ),
                workedStepByStepExample = "Annual Calendar Audit Check (For a March 31 FY):\n1. Q4 Form 138 TDS Return → due 31 May.\n2. Form 130 Certificates to every employee → due 15 June.\n3. Q1 Form 138 (31 July), Q2 (31 Oct), Q3 (31 Jan).\n4. Annual Statutory Bonus for FY 2025-26 → payable on or before 30 November 2026!",
                psuExampleTitle = "Electronic Registers Under the Labour Codes",
                psuExampleBody = "Instead of bulky physical ledgers at every depot or branch, Labour Codes legally authorize electronic maintenance of muster rolls, wage registers, and overtime/leave logs — backed by unified 'One Registration, One Licence, One Return' digital portals.",
                formulasAndMnemonics = listOf(
                    "PF Exit Forms: Form 19 = PF Final Settlement · Form 10C = Pension Withdrawal · Form 13 = Account Transfer",
                    "Gratuity Payout Deadline: Within 30 days of becoming payable (F&F Wages: within 2 working days!)"
                ),
                examTraps = listOf(
                    "TRAP: F&F earned wages must be paid within 2 WORKING DAYS of exit, whereas Gratuity carries a 30-DAY statutory settlement window before interest applies!",
                    "TRAP: Shops & Establishments registration is a STATE law whose registration, fees & renewal deadlines vary by state!"
                ),
                flashcards = listOf(
                    StudyFlashcard("Distinguish PF Forms 11, 13, 19, 10C and ECR.", "Form 11: Joining decl · ECR: Monthly return · Form 13: Transfer · Form 19: Final PF settlement · Form 10C: EPS withdrawal.", "FORMS"),
                    StudyFlashcard("Statutory Bonus payout deadline for a March 31 financial year?", "Within 8 months of year-end — i.e., by 30 November.", "DEADLINE"),
                    StudyFlashcard("Gratuity statutory payment window before interest triggers?", "Within 30 days of becoming payable.", "DEADLINE")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "For a company closing its books on 31 March, what is the statutory deadline to pay annual Statutory Bonus under the Code on Wages?",
                        options = listOf("15 June", "31 July", "30 September", "30 November (within 8 months)"),
                        correctIndex = 3,
                        explanation = "Statutory bonus is payable within 8 months from the close of the accounting year — 30 November for a March year-end."
                    ),
                    QuickCheckItem(
                        question = "Which EPF form is used by a departing employee to claim final Provident Fund withdrawal (not pension)?",
                        options = listOf("Form 10C", "Form 11", "Form 13", "Form 19"),
                        correctIndex = 3,
                        explanation = "Form 19 settles the EPF corpus; Form 10C withdraws EPS pension; Form 13 transfers to a new employer; Form 11 is at joining."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_LABOUR
            )
        ),

        HandbookChapter(
            sectionNumber = 9,
            id = "hb_09_staffing_apprentices",
            part = HandbookPart.PART_C_COMPLIANCE_LAW,
            title = "09 · Contract Labour, Staffing & NAPS/NATS",
            subtitle = "Triangular Liability, 4 Billing Models, Apprentices Act & ₹1,500 DBT Cap",
            pageRange = "pp. 18–19",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("50+ OSHWC Rule", "NAPS ₹1,500 Cap"),
            syllabusDomain = "Labour Codes & Legislation",
            lesson = VisualLesson(
                id = "hb_09_staffing_apprentices",
                topicId = "hb_09_staffing_apprentices",
                topicTitle = "09 · Contract Labour, Staffing & NAPS/NATS",
                domain = "Handbook · Part C: Compliance & Law",
                difficultyTier = 2,
                plainEnglishIntro = "Your off-roll and apprentice operations rest on two legal rails: a third-party Staffing Partner deploying contract workers at a client site, and the Apprentices Act 1961 trainee route supported by government DBT schemes (NAPS / NATS).",
                everydayAnalogy = "In off-roll staffing, the Staffing Partner holds the payroll steering wheel while the Principal Employer sits beside them in the passenger seat — if the partner runs a compliance red light (unpaid wages/PF), the traffic ticket hits the Principal Employer first.",
                summary = "Maps the Principal Employer ↔ Staffing Partner ↔ Worker responsibility chain, 50+ worker OSHWC licensing & core-activity bans, 4 Staffing Billing Models (Cost-plus, Fixed fee, Per-day, Lump sum), ₹31,011.20 worked invoice, Apprentices Act 1961 rules, and PM-NAPS vs. NATS government DBT schemes.",
                detailedConceptText = "1. Triangular Staffing Model Responsibilities:\n• Client (Principal Employer): Engage ONLY a licensed contractor (mandatory at ≥50 contract workers under OSHWC Code); provide drinking water, toilets & canteen where triggered; step in to pay wages if contractor defaults (and recover from contractor).\n• Contractor (Staffing Partner): Hold valid OSHWC licence, pay at least state minimum wages on time, remit PF & ESI, maintain registers, and issue payslips.\n• Contract Worker: Supervised daily by client but legally employed & paid by contractor.\n• Watch-Outs: OSHWC restricts contract labour in CORE activities (with statutory exceptions); audit contractor licence, agreement, PF/ESI & GST registrations regularly.\n2. Apprentices Act 1961 Rules:\n• Status & Tenure: Apprentice is a TRAINEE (not an employee) under a registered contract for 6 months to 3 years; total quota roughly 2.5% to 15% of workforce.\n• Categories: Trade (school/ITI), Graduate, Technician (Diploma), Technician (Vocational).\n• Stipend & Benefits: Paid a statutory minimum stipend (not salary); NO PF, NO ESI, NO Gratuity; Act leave/holidays + accident policy cover; no mandatory hiring after completion.\n3. NAPS (PM-NAPS) vs. NATS Schemes:\n• NAPS (Ministry of Skill Development & Entrepreneurship): Mostly trade apprentices — Government pays 25% of stipend CAPPED at ₹1,500/month directly to apprentice via DBT; employer pays ≥75%.\n• NATS (Ministry of Education): Graduate & diploma apprentices — Government shares ~50% up to category monthly cap.\n• Billing Rule: Because Government transfers the ₹1,500 DBT straight to the apprentice, NEVER bill that DBT portion to the client!",
                diagramTitle = "Money, Supervision & Statutory Chain in Staffing",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "Client (Principal Employer) ↔ Staffing Partner: Service Agreement + Monthly Invoice (CTC + Fee + 18% GST)",
                    "Client → Off-Roll Worker: Day-to-day task supervision, safety & basic site amenities",
                    "Staffing Partner → Off-Roll Worker: Legal employer — pays ≥ Min Wages, remits PF & ESIC, issues payslips",
                    "Liability Failsafe: If Staffing Partner defaults on wages, Principal Employer must pay & recover",
                    "Apprentice Track: Registered Contract (6m–3y) → Stipend (no PF/ESI) + PM-NAPS DBT (max ₹1,500 direct to trainee)"
                ),
                tableHeaders = listOf("Billing / Scheme Model", "Exact Formula / Coverage", "Practical Application"),
                tableRows = listOf(
                    "Cost-Plus (CTC + Fee %)|CTC + 4% Fee + 18% GST − Recoveries|Off-roll invoice: ₹26k + ₹1,040 + ₹4,867.20 − ₹896 = ₹31,011.20",
                    "Fixed Fee Per Head|Stipend + Insurance + ₹600 Fee + 18% GST|Apprentice invoice: ₹13,467.50 + ₹150 + ₹600 + GST = ₹16,776.70",
                    "Per-Day / Per-Hour|Agreed Rate × Shifts or Hours Worked|Casual, security, housekeeping deployments",
                    "Lump Sum / Project|One fixed price for defined scope|Short milestone engagements",
                    "PM-NAPS vs. NATS|NAPS: 25% ≤₹1,500 (MSDE) · NATS: ~50% (MoE)|DBT goes straight to apprentice — exclude from client bill"
                ),
                workedStepByStepExample = "Why ₹14,500 Apprentice Stipend Gets Only ₹1,500 DBT (Not ₹3,625):\nStep 1: Compute 25% of ₹14,500 stipend = ₹3,625.\nStep 2: Apply PM-NAPS scheme cap = min(₹3,625, ₹1,500) = ₹1,500 DBT paid directly by Govt.\nStep 3: Employer net stipend share on 28/30 attendance + ₹1,433.50 OT = ₹14,967.50 − ₹1,500 = ₹13,467.50 (+ ₹150 insurance + ₹600 fee + 18% GST = ₹16,776.70 billable).",
                psuExampleTitle = "Auditing Vendor GST & Statutory Compliance",
                psuExampleBody = "Confirm with your CA how GST applies to statutory reimbursements on staffing invoices, and verify contractor UAN/IP challans before releasing monthly vendor payments — protecting the PSU from joint liability claims.",
                formulasAndMnemonics = listOf(
                    "Off-Roll Cost-Plus Invoice = (CTC + Service Fee) × 1.18 − Canteen/Employee Recovery",
                    "Apprentices Quota: 2.5%–15% workforce | Tenure: 6m–3y | NAPS Cap: ₹1,500/month DBT"
                ),
                examTraps = listOf(
                    "TRAP: Even if 25% of a trade apprentice's stipend exceeds ₹1,500, PM-NAPS strictly caps Government DBT at ₹1,500/month!",
                    "TRAP: Under OSHWC Code 2020, contract labour licensing triggers at 50+ contract workers and is banned in Core Activities unless covered by statutory exceptions."
                ),
                flashcards = listOf(
                    StudyFlashcard("Workforce percentage band & duration under Apprentices Act 1961?", "2.5% to 15% of total workforce; 6 months to 3 years contract duration.", "STATUTE"),
                    StudyFlashcard("Max PM-NAPS DBT on a ₹14,500 stipend?", "₹1,500/month (25% share is capped at ₹1,500, paid straight to apprentice).", "NAPS"),
                    StudyFlashcard("How is an Off-Roll Cost-Plus monthly invoice calculated?", "(CTC + Service Fee %) + 18% GST − employee recoveries (e.g., canteen).", "BILLING")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "Which Ministry administers the National Apprenticeship Training Scheme (NATS) for graduate and diploma apprentices?",
                        options = listOf("Ministry of Labour & Employment", "Ministry of Education", "Ministry of Skill Development (MSDE)", "Ministry of Corporate Affairs"),
                        correctIndex = 1,
                        explanation = "NATS (graduate/diploma) is run by the Ministry of Education (~50% capped share), while PM-NAPS (trade) is run by MSDE (25% up to ₹1,500)."
                    ),
                    QuickCheckItem(
                        question = "For an off-roll worker with CTC ₹26,000, 4% service fee (₹1,040), 18% GST on ₹27,040 (₹4,867.20), and ₹896 canteen recovery, what is the net invoice?",
                        options = listOf("₹27,040.00", "₹31,011.20", "₹31,907.20", "₹26,144.00"),
                        correctIndex = 1,
                        explanation = "₹26,000 + ₹1,040 + ₹4,867.20 − ₹896 = ₹31,011.20."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_LABOUR
            )
        ),

        HandbookChapter(
            sectionNumber = 10,
            id = "hb_10_worked_examples",
            part = HandbookPart.PART_C_COMPLIANCE_LAW,
            title = "10 · Worked Payroll, OT, Leave & F&F",
            subtitle = "Complete ₹40k Slip/CTC, ₹8k EL, ₹1,666.67 OT & ₹60,765 Net F&F Walkthroughs",
            pageRange = "pp. 19–20",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("₹25k PF Verified", "F&F ₹60,765"),
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_10_worked_examples",
                topicId = "hb_10_worked_examples",
                topicTitle = "10 · Worked Payroll, OT, Leave & F&F",
                domain = "Handbook · Part C: Compliance & Law",
                difficultyTier = 2,
                plainEnglishIntro = "Four complete end-to-end numerical walkthroughs linking every payroll formula in this handbook: (A) On-roll Monthly Payslip & Employer CTC, (B) Leave Encashment, (C) Overtime Pay, and (D) Full & Final (F&F) Settlement paid within 2 working days.",
                everydayAnalogy = "Consider this section your solved arithmetic lab manual — walk through the numbers once line by line and any CBT payroll calculation or HR practical test becomes effortless.",
                summary = "Step-by-step calculations for a ₹40,000 Gujarat on-roll salary (Net ₹37,400, CTC ₹43,562), 12-day EL encashment (₹8,000), 10-hour Overtime (₹1,666.67), and a complete Nov 2026 F&F Settlement (₹60,765 net payout) showing gratuity, 30-day notice recovery, pending PF & PT.",
                detailedConceptText = "1. Example A — On-Roll Monthly Salary Slip (Gujarat, Nov 2026):\n• Assumptions: Gross ₹40,000 (Basic ₹20,000 + HRA ₹10,000 + Special Allowance ₹10,000). Basic = 50% of Gross (50% Wage Rule satisfied!). PF on ₹20,000 Basic (within ₹25,000 ceiling). ESIC N/A (Gross > ₹21k). TDS Nil (within ₹12L New Regime rebate).\n• Deductions: Employee PF 12% × ₹20,000 = ₹2,400 + Gujarat PT = ₹200 + TDS = ₹0 → Total Deductions = ₹2,600 → Net Take-Home Pay = ₹37,400.\n• Monthly Employer Cost (CTC): Gross ₹40,000 + Employer PF ₹2,400 (EPS ₹1,666 + EPF ₹734) + Admin 0.5% (₹100) + EDLI 0.5% (₹100) + Gratuity Provision 4.81% of Basic (₹962) = CTC ₹43,562.\n2. Example B — Leave Encashment:\n• Basic = ₹20,000; Unused Earned Leave = 12 days.\n• Per-day rate = ₹20,000 ÷ 30 = ₹666.67 → Encashment = ₹666.67 × 12 = ₹8,000.\n3. Example C — Overtime Pay:\n• Basic = ₹20,000; 10 Overtime hours (30-day basis).\n• Normal hourly rate = ₹20,000 ÷ 30 ÷ 8 = ₹83.33/hr → Double OT rate = ₹83.33 × 2 = ₹166.67/hr × 10 hrs = ₹1,666.67.\n4. Example D — Full & Final (F&F) Settlement:\n• Assumptions: Resigns 20 Nov 2026 (30-day month); Service 6 yrs 4 mos (6 completed yrs); Basic ₹20,000, Gross ₹40,000; Notice 60 days (30 days short recovered); 10 EL days; Gujarat PT.\n• Payouts (+): Pending 20 days salary (40k×20÷30 = ₹26,667) + EL 10 days (20k÷30×10 = ₹6,667) + Gratuity (20k×15÷26×6 = ₹69,231) = ₹1,02,565.\n• Recoveries (−): 30-day notice shortfall (40k×30÷30 = −₹40,000) + Employee PF 12% on pending basic ₹13,333 (−₹1,600) + PT (−₹200) = −₹41,800.\n• Net F&F Payable (within 2 working days) = ₹60,765 (Zero TDS since Gratuity & EL sit inside ₹20L & ₹25L exemptions!).",
                diagramTitle = "Worked F&F Settlement Bridge (₹1,02,565 Credits → ₹60,765 Net Payout)",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "+₹26,667 Pending Salary (20 days of ₹40,000 Gross)",
                    "+₹6,667 Leave Encashment (10 EL days on ₹20,000 Basic ÷ 30)",
                    "+₹69,231 Gratuity (20,000 × 15 ÷ 26 × 6 completed yrs)",
                    "−₹40,000 Notice Recovery (30 shortfall days on Gross) − ₹1,600 PF − ₹200 PT",
                    "= ₹60,765 Net F&F Payable within 2 Working Days (Tax-free within ₹20L/₹25L caps)"
                ),
                tableHeaders = listOf("Worked Calculation Component", "Exact Arithmetic", "Amount (₹)"),
                tableRows = listOf(
                    "Monthly Net Pay|Gross ₹40,000 − (PF ₹2,400 + PT ₹200)|₹37,400",
                    "Monthly Employer CTC|Gross ₹40,000 + Er PF ₹2,400 + Admin/EDLI ₹200 + Grat ₹962|₹43,562",
                    "Leave Encashment (12d)|₹20,000 ÷ 30 × 12|₹8,000",
                    "Overtime Pay (10 hrs)|₹20,000 ÷ 30 ÷ 8 × 2 × 10|₹1,666.67",
                    "Gratuity (6 yrs 4 mos)|₹20,000 × 15 ÷ 26 × 6 (round down <6 mos)|₹69,231",
                    "Net F&F Settlement|Credits ₹1,02,565 − Recoveries ₹41,800|₹60,765"
                ),
                workedStepByStepExample = "Why PF on Pending F&F Salary Equals ₹1,600 (Not ₹2,400):\nPending basic for 20 days = ₹20,000 × (20 ÷ 30) = ₹13,333. Employee PF 12% applies ONLY to earned basic ₹13,333 = ₹1,600. Gratuity & Leave Encashment do NOT attract PF or PT!",
                psuExampleTitle = "Standard 4.81% Gratuity Provision in CTC Design",
                psuExampleBody = "Why is Gratuity budgeted at 4.81% of Basic inside CTC? Because (15 ÷ 26 ÷ 12) = 15 ÷ 312 = 4.8077% ≈ 4.81%! On Basic ₹20,000, monthly Gratuity accrual = ₹20,000 × 4.81% = ₹962.",
                formulasAndMnemonics = listOf(
                    "Why 4.81% Gratuity in CTC? 15 ÷ (26 × 12) = 4.8077% ≈ 4.81% of Basic!",
                    "Pending Basic for F&F PF = Basic × (Worked Days ÷ Month Days); Never deduct PF on Gratuity/EL!"
                ),
                examTraps = listOf(
                    "TRAP: Service of 6 years 4 months rounds DOWN to 6 completed years for Gratuity (only >6 months rounds UP to 7)!",
                    "TRAP: Employer PF ₹2,400 on ₹20,000 splits as EPS 8.33% = ₹1,666 + EPF 3.67% = ₹734 — plus Admin ₹100 + EDLI ₹100!"
                ),
                flashcards = listOf(
                    StudyFlashcard("Why is monthly Gratuity provision 4.81% of Basic in CTC?", "(15 ÷ 26) months' wages per year ÷ 12 months = 15 ÷ 312 = 4.81%.", "FORMULA"),
                    StudyFlashcard("On ₹20,000 Basic, what is 10 hours of overtime pay (30-day basis)?", "(20,000 ÷ 30 ÷ 8) × 2 × 10 = ₹83.33 × 2 × 10 = ₹1,666.67.", "NUMERICAL"),
                    StudyFlashcard("Does Employee PF deduct on Leave Encashment or Gratuity in F&F?", "No — PF deducts only on earned basic wages for the days worked.", "PAYROLL")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "On a monthly Basic of ₹20,000, what is the standard monthly Employer Gratuity Provision included in CTC at 4.81%?",
                        options = listOf("₹667", "₹769", "₹962", "₹1,666"),
                        correctIndex = 2,
                        explanation = "4.81% of ₹20,000 = ₹962/month (since 15 ÷ 26 ÷ 12 = 4.8077%)."
                    ),
                    QuickCheckItem(
                        question = "An employee with ₹20,000 Basic works 10 overtime hours in a 30-day month. What is the statutory 2× Overtime pay?",
                        options = listOf("₹833.33", "₹1,250.00", "₹1,666.67", "₹2,000.00"),
                        correctIndex = 2,
                        explanation = "Hourly normal rate = 20,000 ÷ 30 ÷ 8 = ₹83.33; Double OT = ₹166.67/hr × 10 hrs = ₹1,666.67."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 11,
            id = "hb_11_performance_talent",
            part = HandbookPart.PART_D_PERFORMANCE_IR,
            title = "11 · Performance & Talent Succession",
            subtitle = "SMART (Relevant!), OKR vs. MBO, 9-Box Grid, KRA/KSA/KPI, PIP & Career Paths",
            pageRange = "pp. 21–22",
            estimatedMinutes = 4,
            whatIsNewTags = listOf("SMART Fixed: Relevant", "9-Box Grid"),
            syllabusDomain = "HRM & Strategic HR",
            lesson = VisualLesson(
                id = "hb_11_performance_talent",
                topicId = "hb_11_performance_talent",
                topicTitle = "11 · Performance & Talent Succession",
                domain = "Handbook · Part D: Performance & IR",
                difficultyTier = 2,
                plainEnglishIntro = "Performance Management aligns daily individual output with organisational goals using SMART targets, structured appraisals (MBO, 360°, OKR, 9-Box Grid), ongoing coaching, and proactive Succession Planning.",
                everydayAnalogy = "Annual Appraisal is looking in the rear-view mirror to grade last year's drive; Performance Coaching looks through the front windshield every week, and Succession Planning keeps backup drivers ready for critical routes.",
                summary = "Explains SMART goals (explicitly correcting 'Reliable' → Relevant), 5 Appraisal methods + all 9 cells of the Performance-vs-Potential Grid, KRA vs. KSA vs. KPI, Coaching vs. Appraisal & PIP, 5-stage Talent Management Cycle, 4-step Succession Planning, and Vertical/Lateral/Dual-Ladder career paths.",
                detailedConceptText = "1. SMART Goals Checklist:\n• S = Specific (clear & precise) · M = Measurable (countable/ratable) · A = Achievable (realistic with resources) · R = Relevant (supports org goals — standard term is Relevant, NOT 'Reliable'!) · T = Time-bound (deadline set).\n2. Five Core Appraisal Methods:\n• Graphic Rating Scale (1–5 trait ratings — quick standard reviews).\n• MBO — Management by Objectives (agreed goals reviewed at period end — result-driven roles).\n• 360° Feedback (manager, peers, subordinates, self & customers — leadership/behaviour).\n• OKR — Objectives & Key Results (reviewed quarterly — fast-moving teams).\n• 9-Box Grid (plots Performance × Potential for talent & succession).\n3. Coaching, Rewards & PIP:\n• Coaching is ongoing & future-oriented (appraisals look backward); backed by financial (increments, bonus, incentives) and non-financial rewards (recognition, promotion, stretch role); sustained gaps trigger a structured Performance Improvement Plan (PIP).\n4. Talent Management & Succession Planning:\n• Cycle: Plan → Attract → Develop → Deploy → Retain.\n• 4-Step Succession Plan: 1. Identify critical roles → 2. Assess bench readiness (Ready now / 1–2 yrs / 3+ yrs) → 3. Build stretch tasks/mentoring/training → 4. Review yearly with leadership.\n5. Three Career Paths: Vertical (up same ladder), Lateral (cross-functional breadth), Dual Ladder (separate technical vs. managerial tracks with equal pay prospects).",
                diagramTitle = "9-Box Grid (Performance X-Axis × Potential Y-Axis)",
                diagramType = "MATRIX",
                diagramNodes = listOf(
                    "High Potential Row (Low→High Performance): Rough Diamond (High Pot, Low Perf) · Future Star (Mod Perf) · Star (Top Box — High Perf + High Pot!)",
                    "Moderate Potential Row: Inconsistent Player (Low Perf) · Core Player (Mod Perf) · High Performer (High Perf)",
                    "Low Potential Row: Risk (Low Perf, Low Pot) · Effective (Mod Perf) · Trusted Professional (High Perf, Low Pot — specialist backbone)"
                ),
                tableHeaders = listOf("Term / Career Concept", "Clear Definition", "Concrete HR Example"),
                tableRows = listOf(
                    "KRA (Key Result Area)|Where to focus to hit mission|Timely, quality hiring",
                    "KSA (Knowledge, Skills, Abilities)|Capabilities listed in JD needed for job|Sourcing, interviewing, negotiation",
                    "KPI (Key Performance Indicator)|Numeric gauge measuring KRA success|Time-to-fill ≤ 30 days; offer acceptance ≥ 85%",
                    "Dual Career Ladder|Separate specialist & manager tracks|Principal Engineer earns equal band to GM without forcing management"
                ),
                workedStepByStepExample = "9-Box Action Decision:\nA lead safety specialist consistently scores Exceeds Expectations on audits (High Performance) and prefers deep technical mastery over people management (Lower Leadership Potential).\nThey sit in the bottom-right box: 'Trusted Professional' — reward via Dual Career Ladder pay progression rather than forcing a managerial promotion!",
                psuExampleTitle = "PSU Technical vs. Managerial Dual Track Retention",
                psuExampleBody = "Heavy-engineering and R&D PSUs prevent losing top specialist engineers by using Dual Ladder grades (Equal E6/E7 pay prospects as R&D Fellows vs. Department Heads) alongside 9-box succession planning for critical plant roles.",
                formulasAndMnemonics = listOf(
                    "SMART 'R' = RELEVANT (supports organisational goals — NOT 'Reliable'!)",
                    "Talent Cycle: Plan → Attract → Develop → Deploy → Retain | Bench Tiers: Ready Now · 1–2 Yrs · 3+ Yrs"
                ),
                examTraps = listOf(
                    "TRAP: In SMART goals, 'R' stands for RELEVANT (never 'Reliable'!).",
                    "TRAP: Do not confuse KRA (broad priority area) with KPI (specific numeric metric like Time-to-fill ≤ 30 days)!"
                ),
                flashcards = listOf(
                    StudyFlashcard("In SMART goals, what does the letter 'R' stand for?", "Relevant (supports organisational goals — NOT 'Reliable').", "CORRECTION"),
                    StudyFlashcard("Top-right vs bottom-right cell of the 9-Box Talent Grid?", "Top-right (High Perf + High Pot) = Star; Bottom-right (High Perf + Low Pot) = Trusted Professional.", "9-BOX"),
                    StudyFlashcard("Difference between KRA, KSA, and KPI?", "KRA = Result area to focus; KSA = Skills/abilities needed; KPI = Quantitative measure of KRA.", "CONCEPT")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "On the 9-Box Talent Grid, an employee with High Performance and High Potential is placed in which box?",
                        options = listOf("Core Player", "Trusted Professional", "Rough Diamond", "Star"),
                        correctIndex = 3,
                        explanation = "High Performance + High Potential sits in the top-right 'Star' box (while High Perf + Lower Pot is 'Trusted Professional')."
                    ),
                    QuickCheckItem(
                        question = "'Time-to-fill ≤ 30 days' and 'Offer acceptance ≥ 85%' are concrete examples of:",
                        options = listOf("KSA", "KPI", "KRA", "Dual Ladder"),
                        correctIndex = 1,
                        explanation = "Numeric metrics used to measure success inside a Key Result Area (KRA) are Key Performance Indicators (KPIs)."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 12,
            id = "hb_12_engagement_dei",
            part = HandbookPart.PART_D_PERFORMANCE_IR,
            title = "12 · Engagement, Retention & DEI",
            subtitle = "eNPS Formula, 5-Step Survey Cycle, Stay vs. Exit, DEI + Belonging & Wellbeing",
            pageRange = "pp. 22–23",
            estimatedMinutes = 4,
            syllabusDomain = "Organizational Behaviour & OD",
            lesson = VisualLesson(
                id = "hb_12_engagement_dei",
                topicId = "hb_12_engagement_dei",
                topicTitle = "12 · Engagement, Retention & DEI",
                domain = "Handbook · Part D: Performance & IR",
                difficultyTier = 2,
                plainEnglishIntro = "Employee Engagement goes beyond passive job satisfaction — it measures emotional commitment and discretionary effort. Combined with Stay interviews, eNPS tracking, Diversity/Equity/Inclusion/Belonging, and 4-pillar Wellbeing, it drives retention.",
                everydayAnalogy = "Satisfaction is staying at a hotel without complaining; Motivation is checking out the gym; Engagement is enthusiastically recommending the hotel to friends (eNPS Promoters!).",
                summary = "6 engagement activity categories, 5-step Survey Cycle (every 6–12m), Satisfaction vs. Motivation vs. Engagement (3 engagement tiers), Maslow & Herzberg in practice, Stay vs. Exit interviews, exact eNPS formula, DEI + Belonging definitions, and 4 Wellbeing dimensions + PwD ESIC ceiling.",
                detailedConceptText = "1. Satisfaction vs. Motivation vs. Engagement & Three Engagement Levels:\n• Satisfaction: How content staff feel with pay, conditions & work. Motivation: Inner drive to exert effort. Engagement: Emotional commitment & discretionary effort.\n• Three Levels: Engaged (enthusiastic, goes extra mile) · Not Engaged (bare minimum, open to leaving) · Actively Disengaged (unhappy, spreads negativity).\n• Biggest Drivers: Good manager, clear purpose, recognition, and a visible growth path.\n2. Six Engagement Activity Categories:\n• Recognition & Rewards (feeling valued), Wellness (health & energy), L&D (growth), Team Building (trust), Communication (town halls/open door — transparency), Flexibility (hybrid/flexible hours — work-life balance).\n3. Measuring & Acting on Retention:\n• Stay Interviews ask CURRENT staff why they stay and what could push them out; Exit Interviews diagnose WHY someone resigned.\n• 5-Step Survey Cycle (Repeat every 6–12 months): 1. Survey (pulse/annual) → 2. Analyse (by team/theme) → 3. Plan (agree actions) → 4. Act (fix & recognise) → 5. Follow up (re-measure). Remember: Surveys WITHOUT action destroy trust!\n• eNPS Formula: % Promoters (scores 9–10) − % Detractors (scores 0–6); Passives (7–8) are ignored.\n4. DEI, Belonging & 4-Pillar Wellbeing:\n• Diversity (varied differences) · Equity (fair access adjusted for needs, pay-equity) · Inclusion (respected & heard) · Belonging (accepted as one is).\n• 4 Sides of Wellbeing: Physical (health checks/ergonomics), Mental (counselling/EAP), Financial (fair pay/advances/literacy), Social (belonging/team events) — plus women's safety & higher ₹25k ESIC ceiling for PwD staff.",
                diagramTitle = "5-Step Engagement Survey Cycle (Every 6–12 Months)",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "1. Survey: Run annual or quick pulse survey across workforce",
                    "2. Analyse: Slice results by team, plant, tenure & theme",
                    "3. Plan: Agree concrete action owners with line managers",
                    "4. Act: Fix broken processes, pay/growth gaps & recognise wins",
                    "5. Follow Up: Re-measure in 6–12 months (Surveys without action lower trust!)"
                ),
                tableHeaders = listOf("DEI / Retention Term", "Operational Meaning", "Actionable HR Measure"),
                tableRows = listOf(
                    "eNPS Formula|% Promoters (9–10) − % Detractors (0–6)|Passives scoring 7–8 are excluded from subtraction",
                    "Stay vs. Exit Interview|Current staff vs. Resigned staff|Fix attrition before resignation instead of post-mortem only",
                    "Maslow & Herzberg Use|Meet survival/hygiene first, then growth|Unpaid overtime/unsafe plant kills motivator perks",
                    "Diversity vs. Equity|Varied talent pool vs. Needs-adjusted fairness|Pay-equity review & equal remuneration audits",
                    "Inclusion vs. Belonging|Every voice heard vs. Accepted authentically|Inclusive meetings, mentoring & open feedback"
                ),
                workedStepByStepExample = "Computing eNPS from a 100-Person Pulse Survey:\nSuppose 55 staff score 9–10 (Promoters = 55%), 25 score 7–8 (Passives — ignored), and 20 score 0–6 (Detractors = 20%).\neNPS = 55% − 20% = +35.",
                psuExampleTitle = "Herzberg Hygiene-First Rule in Plant Retention",
                psuExampleBody = "Launching flashy team-building games while shift canteens, overtime pay, or grievance timelines stay broken fails because Herzberg's Hygiene factors must be fixed BEFORE Motivators can drive real engagement.",
                formulasAndMnemonics = listOf(
                    "eNPS = % Promoters (9–10) − % Detractors (0–6) [Passives 7–8 excluded]",
                    "DEI + B = Diversity · Equity · Inclusion · Belonging | 4 Wellbeing Pillars = Physical · Mental · Financial · Social"
                ),
                examTraps = listOf(
                    "TRAP: In eNPS, only scores 9–10 count as Promoters and 0–6 as Detractors — scores 7–8 are Passives and NOT subtracted!",
                    "TRAP: Equity is NOT identical to Equality — Equity adjusts support and access for different needs (e.g. accessibility/pay-equity corrections)."
                ),
                flashcards = listOf(
                    StudyFlashcard("Exact Employee Net Promoter Score (eNPS) formula?", "% Promoters (9–10) − % Detractors (0–6); Passives (7–8) are ignored.", "METRIC"),
                    StudyFlashcard("Stay Interview vs. Exit Interview?", "Stay interview asks current staff why they stay/might leave; Exit interview captures reasons after resignation.", "RETENTION"),
                    StudyFlashcard("Name the 4 sides of Employee Wellbeing.", "Physical, Mental, Financial, and Social wellbeing.", "DEI")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "In an employee pulse survey, 60% score 9–10, 25% score 7–8, and 15% score 0–6. What is the eNPS?",
                        options = listOf("+20", "+35", "+45", "+60"),
                        correctIndex = 2,
                        explanation = "eNPS = % Promoters (60%) − % Detractors (15%) = +45 (the 25% Passives scoring 7–8 are ignored)."
                    ),
                    QuickCheckItem(
                        question = "Which concept specifically means 'fair access and pay, adjusted for different employee needs'?",
                        options = listOf("Diversity", "Equity", "Inclusion", "Passivity"),
                        correctIndex = 1,
                        explanation = "Equity ensures fair access and pay adjusted for different needs (e.g., pay-equity reviews & workplace accommodations)."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 13,
            id = "hb_13_training_development",
            part = HandbookPart.PART_D_PERFORMANCE_IR,
            title = "13 · Training & Development (L&D)",
            subtitle = "70-20-10 Model, 5-Step Training Cycle, Kirkpatrick, Development Tools & ROI",
            pageRange = "pp. 24–25",
            estimatedMinutes = 4,
            syllabusDomain = "HRD, Training & Welfare",
            lesson = VisualLesson(
                id = "hb_13_training_development",
                topicId = "hb_13_training_development",
                topicTitle = "13 · Training & Development (L&D)",
                domain = "Handbook · Part D: Performance & IR",
                difficultyTier = 2,
                plainEnglishIntro = "Training equips employees with specific skills for their CURRENT job in the short term; Development grows people holistically for FUTURE roles and long-term careers through coaching, mentoring, stretch projects, and IDPs.",
                everydayAnalogy = "Under the 70-20-10 rule, learning a job is like learning to drive: 70% comes from real road practice (OJT/stretch tasks), 20% from feedback by co-drivers (coaching/mentoring), and 10% from classroom traffic theory (LMS/workshops).",
                summary = "Contrasts short-term Training vs. long-term Development, explains OJT, 70-20-10 model & LMS, details the 5-step Training Cycle (TNA → Kirkpatrick L1–L4 → Transfer), 5 Development tools (Coaching, Mentoring, Job Rotation, IDP, Succession), apprentice stipend DBT cross-link, and Training ROI %.",
                detailedConceptText = "1. Training vs. Development:\n• Training: Short-term, targets specific KSAOs for current role (formal courses, OJT, workshops).\n• Development: Long-term, prepares for future leadership & breadth (mentoring, seminars, higher education).\n2. Modern Delivery & 70-20-10 Rule:\n• 70% Experience (real tasks, projects, job rotation, OJT) · 20% Social (coaching, mentoring, peer feedback) · 10% Formal (classroom, e-learning, LMS).\n• Common L&D Tracks: Induction, OJT, off-the-job, technical, soft skills, compliance & safety (POSH awareness, workplace safety, DPDP data privacy), leadership.\n3. Five-Step Training Cycle:\n• 1. Analyse Needs (TNA): Compare required job skills vs. current employee skills.\n• 2. Design: Set learning objectives, content, delivery method & duration.\n• 3. Deliver: Run session online (LMS) or in person.\n• 4. Evaluate (Kirkpatrick's 4 Levels): Reaction → Learning → Behaviour → Results.\n• 5. Apply & Follow Up: Verify on-the-job skill transfer after training!\n4. Five Development Tools & Apprentice / ROI Link:\n• Tools: Coaching (short-term specific skill), Mentoring (long-term senior career guidance), Job Rotation & Stretch Assignments, Individual Development Plan (IDP), Succession Planning.\n• Apprentice Note: Stipend under Apprentices Act 1961 includes Government DBT share (verify current NAPS ₹1,500 / NATS limits).\n• Training ROI (%) = [(Benefits from Training − Training Cost) ÷ Training Cost] × 100.",
                diagramTitle = "70-20-10 Learning Architecture & 5-Step Training Cycle",
                diagramType = "MATRIX",
                diagramNodes = listOf(
                    "70% Experiential Learning: On-the-Job Training (OJT), stretch projects, job rotation & apprenticeships",
                    "20% Social Learning: Manager coaching, senior mentoring, peer feedback & communities of practice",
                    "10% Formal Learning: Classroom workshops, compliance modules (POSH/Safety/DPDP) & LMS courses",
                    "5-Step Cycle: 1. TNA → 2. Design → 3. Deliver → 4. Evaluate (Kirkpatrick 4 Levels) → 5. Apply & Follow Up"
                ),
                tableHeaders = listOf("L&D Tool / Level", "Primary Purpose", "Timeframe / Owner"),
                tableRows = listOf(
                    "Coaching|Short-term performance boost on specific skill|Manager / Coach (Weeks–Months)",
                    "Mentoring|Long-term holistic career guidance|Senior Leader (Multi-Year)",
                    "IDP (Indiv. Dev. Plan)|Written plan of skills, actions & timelines|Employee + Manager jointly",
                    "Kirkpatrick L1–L4|L1 Reaction · L2 Learning · L3 Behaviour · L4 Results|Add Phillips Training ROI % as L5"
                ),
                workedStepByStepExample = "Training ROI Calculation:\nSuppose safety & DPDP compliance training costs ₹2,50,000 across a warehouse network and prevents ₹6,00,000 in errors/claim losses.\nNet Benefit = ₹6,00,000 − ₹2,50,000 = ₹3,50,000.\nTraining ROI % = (3,50,000 ÷ 2,50,000) × 100 = 140%.",
                psuExampleTitle = "Mandatory Annual Compliance L&D Bundle",
                psuExampleBody = "Ahead of May 2027 DPDP enforcement, pair technical L&D with three annual compliance modules in the LMS: POSH Awareness (ICC rights/reporting), OSH Safety Drills, and Data Privacy Hygiene (Fiduciary/Principal handling).",
                formulasAndMnemonics = listOf(
                    "70-20-10 Learning Split: 70% Experience · 20% Social · 10% Formal",
                    "Training ROI % = [(Benefits − Training Cost) ÷ Training Cost] × 100"
                ),
                examTraps = listOf(
                    "TRAP: Coaching is short-term and task/skill-focused, whereas Mentoring is long-term and career/growth-focused!",
                    "TRAP: Classroom workshops account for ONLY 10% under Lombardo & Eichinger's 70-20-10 framework!"
                ),
                flashcards = listOf(
                    StudyFlashcard("What does the 70-20-10 L&D model stand for?", "70% Experiential (on-job tasks), 20% Social (coaching/mentoring), 10% Formal (classroom/LMS).", "L&D"),
                    StudyFlashcard("Coaching vs. Mentoring?", "Coaching = short-term performance-focused skill help; Mentoring = long-term senior career guidance.", "CONCEPT"),
                    StudyFlashcard("Training ROI (%) formula?", "(Benefits from training − Training cost) ÷ Training cost × 100.", "FORMULA")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "In the 70-20-10 learning model, which share comes from real on-the-job tasks, job rotation, and projects?",
                        options = listOf("10%", "20%", "50%", "70%"),
                        correctIndex = 3,
                        explanation = "70% comes from experiential learning on real tasks/projects, 20% from social/coaching, and 10% from formal training."
                    ),
                    QuickCheckItem(
                        question = "A written action plan of skills to build and target timelines agreed between an employee and manager is called:",
                        options = listOf("ECR", "IDP (Individual Development Plan)", "eNPS", "Standing Order"),
                        correctIndex = 1,
                        explanation = "An Individual Development Plan (IDP) documents targeted skill gaps, actions, and review timelines."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_HRM_OB
            )
        ),

        HandbookChapter(
            sectionNumber = 14,
            id = "hb_14_industrial_relations",
            part = HandbookPart.PART_D_PERFORMANCE_IR,
            title = "14 · Industrial Relations & Conflict",
            subtitle = "5 Conflict Styles (Accommodating!), 4-Step Dispute Ladder, Discipline & 9 Policies",
            pageRange = "pp. 25–26",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("5 Conflict Styles", "IR Code 300+ Rule"),
            syllabusDomain = "Industrial Relations & Disputes",
            lesson = VisualLesson(
                id = "hb_14_industrial_relations",
                topicId = "hb_14_industrial_relations",
                topicTitle = "14 · Industrial Relations & Conflict",
                domain = "Handbook · Part D: Performance & IR",
                difficultyTier = 2,
                plainEnglishIntro = "Healthy Industrial Relations balance fairness, swift grievance redressal, natural justice in discipline, and clear IR Code procedures — keeping production steady, attrition low, and unions cooperative.",
                everydayAnalogy = "Dispute resolution works like a building's safety stairs: try the first landing (manager / 20+ GRC) or second landing (Mediation) before climbing to binding Arbitration or costly Industrial Tribunal Adjudication.",
                summary = "Complete 5 Conflict-Handling Styles (including Accommodating), 4-step Dispute Resolution Ladder, Collective Bargaining & Parties to IR, Principles of Natural Justice + 5-step Progressive Discipline, key IR Code 2020 terms (Standing Orders/Closure ≥300, Retrenchment 15d+15d), and the 9 essential HR Policies.",
                detailedConceptText = "1. Five Conflict-Handling Styles:\n• Avoiding: Issue is trivial or tempers need time to cool.\n• Competing: Quick decisive action is needed (safety or emergency).\n• Accommodating: Preserving the relationship matters more than winning the issue (completes the 5 styles!).\n• Compromising: Each side gives a little for a quick middle ground.\n• Collaborating: Best for teamwork — both sides work together for a Win-Win outcome.\n2. Four-Step Dispute Resolution Ladder (Time, Cost & Formality Rise Upwards):\n• Step 1: Grievance Handling — Manager or Grievance Redressal Committee (GRC mandatory at 20+ workers).\n• Step 2: Mediation or Conciliation — Neutral person helps both sides agree voluntarily.\n• Step 3: Arbitration — Neutral arbitrator decides and the award BINDS both sides.\n• Step 4: Adjudication — Industrial Tribunal rules if still unresolved.\n3. Discipline & Principles of Natural Justice:\n• Natural Justice mandates: Employee is informed of exact charge, given a fair hearing to reply, and judged without bias.\n• 5-Step Progressive Path: 1. Verbal warning/counselling → 2. Written warning → 3. Show-cause notice & reply → 4. Charge sheet & domestic enquiry → 5. Decision (suspension, demotion or termination).\n4. Key Industrial Relations Code Terms:\n• Standing Orders: Written service rules on hours, leave, discipline & termination; mandatory at ≥300 workers.\n• Strike & Lockout: Strike = collective worker stoppage; Lockout = employer closing workplace; both require prior statutory notice.\n• Lay-off: Temporary inability to give work (partial compensation).\n• Retrenchment: Non-disciplinary exit requiring notice + 15 days' average pay/completed year + 15 days' wages to Re-skilling Fund.\n• Closure: Permanent shutdown; Government permission needed above 300 workers.\n5. Nine Essential HR Policies (Written, Communicated, Acknowledged, Consistent):\n• Code of Conduct · Grievance Policy · Whistleblower Policy · POSH Policy · Disciplinary Policy · Social Media & IT Use · Anti-Bribery & Conflict of Interest · Attendance & Leave · Anti-Discrimination / Equal Opportunity.",
                diagramTitle = "4-Step Dispute Resolution Ladder (Rising Cost & Formality)",
                diagramType = "FLOW",
                diagramNodes = listOf(
                    "Step 1 — Grievance Handling: Immediate manager or bipartite GRC (units with 20+ workers)",
                    "Step 2 — Mediation / Conciliation: Neutral conciliator helps union & management reach mutual settlement",
                    "Step 3 — Arbitration: Voluntary neutral arbitrator issues a legally BINDING award",
                    "Step 4 — Adjudication: Industrial Tribunal decides unresolved statutory disputes"
                ),
                tableHeaders = listOf("Conflict Style / IR Term", "When It Fits / Statutory Threshold", "Practical HR Rule"),
                tableRows = listOf(
                    "Accommodating|Relationship matters more than issue|Unassertive + Cooperative (Lose-Win harmony)",
                    "Collaborating|Complex joint problem-solving|Assertive + Cooperative (Win-Win teamwork)",
                    "Standing Orders & Closure|≥ 300 workers under IR Code 2020|Raised from old 100-worker limit",
                    "Retrenchment Package|Notice + 15d pay/yr + 15d Re-skilling Fund|Applies to non-punishment termination",
                    "Grievance Committee (GRC)|≥ 20 workers|Settles shop-floor issues before escalation"
                ),
                workedStepByStepExample = "Handling Chronic Lateness Without Violating Natural Justice:\nStep 1: Verify biometric attendance data & hold a supportive private check-in (verbal counselling).\nStep 2: If lateness continues, issue a Written Warning citing dates and policy.\nStep 3: Escalate to Show-Cause Notice → Charge Sheet & Domestic Enquiry before imposing suspension/termination.",
                psuExampleTitle = "Why 9 Written Policies Must Be Acknowledged at Joining",
                psuExampleBody = "Policies only protect a PSU or company in Tribunal proceedings if they are written, communicated, signed/acknowledged by employees at joining (Checklist item #9), and applied identically across grades.",
                formulasAndMnemonics = listOf(
                    "5 Conflict Styles (ACCCC): Avoiding · Competing · Accommodating · Compromising · Collaborating",
                    "Progressive Discipline: Verbal → Written → Show-Cause → Charge Sheet & Enquiry → Decision"
                ),
                examTraps = listOf(
                    "TRAP: Don't list only 4 conflict styles — ACCOMMODATING completes the 5 Thomas-Kilmann styles!",
                    "TRAP: Conciliators help parties AGREE mutually (Step 2), whereas Arbitrators decide and BIND parties (Step 3)!"
                ),
                flashcards = listOf(
                    StudyFlashcard("Which style completes the 5 Conflict-Handling Styles?", "Accommodating (keeping the relationship matters more than winning the issue).", "IR"),
                    StudyFlashcard("Worker thresholds under IR Code 2020 for GRC vs Standing Orders/Closure?", "GRC = 20+ workers; Certified Standing Orders & Closure permission = 300+ workers.", "THRESHOLD"),
                    StudyFlashcard("What compensation is owed on Retrenchment under IR Code 2020?", "Notice + 15 days' average pay per completed year + 15 days' wages to Worker Re-skilling Fund.", "STATUTE")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "On the 4-step Dispute Resolution Ladder, at which stage does a neutral third party issue a BINDING decision without going to an Industrial Tribunal?",
                        options = listOf("Grievance Committee", "Mediation / Conciliation", "Arbitration", "Adjudication"),
                        correctIndex = 2,
                        explanation = "In Arbitration (Step 3), a neutral arbitrator hears both sides and issues a binding decision; Step 4 is Tribunal Adjudication."
                    ),
                    QuickCheckItem(
                        question = "Which conflict-handling style fits best when an issue is trivial or tempers need time to cool down?",
                        options = listOf("Competing", "Avoiding", "Collaborating", "Adjudicating"),
                        correctIndex = 1,
                        explanation = "Avoiding fits trivial disputes or situations where tempers must cool before productive dialogue."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_LABOUR
            )
        ),

        HandbookChapter(
            sectionNumber = 15,
            id = "hb_15_glossary_review",
            part = HandbookPart.PART_E_REFERENCE_REVISION,
            title = "15 · Glossary, Abbreviations & 2026 Review Notes",
            subtitle = "Blue/Gray/White Collar, 17 HR Terms, 28 Acronyms & 10 Corrected Nov 2026 Rules",
            pageRange = "pp. 27–28",
            estimatedMinutes = 5,
            whatIsNewTags = listOf("10 Corrections Audit", "Gazette S.O. 5109(E)"),
            syllabusDomain = "English & PSU General Awareness",
            lesson = VisualLesson(
                id = "hb_15_glossary_review",
                topicId = "hb_15_glossary_review",
                topicTitle = "15 · Glossary, Abbreviations & 2026 Review Notes",
                domain = "Handbook · Part E: Reference & Revision",
                difficultyTier = 1,
                plainEnglishIntro = "Your rapid dictionary and errata sheet: clarifies Blue/Gray/White collar roles, 17 workforce & payroll terms, 28 high-frequency HR abbreviations, and the exact 10 legal updates corrected in this November 2026 edition.",
                everydayAnalogy = "Treat Section 15 as the handbook's 'patch notes' — read the 10-item Review Notes table once to ensure outdated rules like ₹15k PF ceiling or Form 16 never cost you an exam mark!",
                summary = "Job classification collar spectrum (Blue/Gray/White), 8 workforce terms (FTE, FTC, PTE, C2H, WFH, Hybrid, IC, SME), 9 payroll/HRIS terms (CTC, LOP, Arrear, F&F, DBT, ECR, HRIS, ATS, Attrition), 28 abbreviations, the 10-item 'What Was Corrected or Added' table, and Nov 2026 official sources (S.O. 5109(E)).",
                detailedConceptText = "1. Job Classification Collar Spectrum:\n• Blue Collar: Manual & skilled trade work in factories/sites (electricians, mechanics, plumbers; often hourly).\n• Gray Collar: Physical + intellectual work bridging blue & white (technicians, nurses, field engineers).\n• White Collar: Mental & administrative office work (managers, accountants, lawyers, marketers; salaried).\n2. Workforce Terms (8 Key Definitions):\n• FTE (Full-Time Equivalent): One full-time ~40h/wk capacity (or part-timers adding up to 1.0).\n• FTC (Fixed-Term Contract): Fixed end-date contract (1-yr gratuity under Codes!).\n• PTE (Part-Time Equivalent), C2H (Contract-to-Hire), WFH (Remote), Hybrid, IC (Individual Contributor — no direct reports), SME (Subject Matter Expert).\n3. HR & Payroll Operational Terms:\n• CTC (Gross + employer statutory costs) · LOP (unpaid absence cut) · Arrear (prior-period back pay paid later) · F&F (exit settlement) · DBT (Direct Benefit Transfer of govt apprentice share) · ECR (Electronic Challan-cum-Return for monthly PF) · HRIS/HRMS · ATS (Applicant Tracking System) · Attrition.\n4. Official Nov 2026 Sources Referenced:\n• Ministry of Labour & Employment Notification S.O. 5109(E) (17 Sep 2026), EPFO Sept 2026 wage ceiling FAQs, Income-tax Act 2025 & Rules 2026 summaries, DPDP Rules 2025 timeline, NAPS guidelines & state PT schedules.",
                diagramTitle = "Job Classification Spectrum (Physical ↔ Mental Work)",
                diagramType = "COMPARE",
                diagramNodes = listOf(
                    "Blue Collar (Manual & Skilled Trades): Electricians, mechanics, plumbers, construction crew — site/factory floors",
                    "Gray Collar (Physical + Intellectual Hybrid): Technicians, nurses, field engineers — technical diagnostics + hands-on execution",
                    "White Collar (Mental & Administrative): Managers, accountants, lawyers, HR & marketers — salaried office governance"
                ),
                tableHeaders = listOf("Old Note / Myth", "Corrected Nov 2026 Position", "High-Yield Reason"),
                tableRows = listOf(
                    "PF ceiling ≤ ₹15,000|Now ₹25,000 from 17 Sep 2026 (S.O. 5109(E))|Biggest 2026 payroll threshold update",
                    "Employer PF 13% incl. 1% admin|Employer PF is 12% (EPF 3.67% + EPS 8.33%); Admin 0.5% + EDLI 0.5% separate|Prevents double-counting EPS/EPF",
                    "EDLI ₹75/month|₹125/month max at ₹25k ceiling (Benefit stays ₹7L max)|0.5% × ₹25,000 = ₹125",
                    "SMART: 'Reliable'|Standard term is RELEVANT|Frequent MCQ distractor",
                    "Gratuity only after 5 yrs|Fixed-Term (FTC) staff qualify after 1 YEAR|Social Security Code rule",
                    "Only 4 conflict styles|Added ACCOMMODATING to complete 5 styles|Completes Thomas-Kilmann matrix",
                    "Labour Codes as 'proposals'|In force since 21 Nov 2025; central rules 8–9 May 2026|No longer pending drafts",
                    "Form 16 & Section 192|From 1 Apr 2026: Form 130, Form 138, Form 124 & Sec 392|Income-tax Act 2025 shift",
                    "Apprentice DBT fixed amount|PM-NAPS pays 25% of stipend CAPPED at ₹1,500 DBT|Not flat ₹1,500 regardless of stipend"
                ),
                workedStepByStepExample = "Rapid Acronym Drill (All 28 Handbook Abbreviations):\nHR/Hiring: HRM, HRBP, JD, BGV, ATS, HRIS, EVP, DEI, FTE, FTC, PTE, C2H, IC, SME.\nPayroll/Tax: CTC, LOP, F&F, DA, HRA, TDS, TAN, UAN, ECR, IP Number, EPF, EPS, EDLI, ESIC, LWF, PT, DBT.\nLaw/L&D: POSH, ICC, OSH, DPDP, NAPS, NATS, MBO, OKR, KRA, KPI, KSA, eNPS, OJT, LMS, TNA, IDP.",
                psuExampleTitle = "Always Check State Gazette Schedules Before Payroll Runs",
                psuExampleBody = "Because states issue their own Professional Tax (PT), Labour Welfare Fund (LWF), Minimum Wage, and Labour Code Rules (with Gujarat, AP & UP updating through Oct 2026), verify employee work-state notifications monthly.",
                formulasAndMnemonics = listOf(
                    "Gray Collar = Physical + Intellectual (Technicians, Nurses, Field Engineers — NOT White or Blue alone!)",
                    "IC = Individual Contributor (no managers under them) | ECR = Electronic Challan-cum-Return"
                ),
                examTraps = listOf(
                    "TRAP: Don't say '13% Employer PF including 1% admin' — Employer PF is 12% (8.33% EPS + 3.67% EPF), while Admin (0.5%) and EDLI (0.5%) are separate charges!",
                    "TRAP: ESIC wage ceiling stayed at ₹21,000 (₹25,000 PwD) — ONLY PF/EPS/EDLI rose to ₹25,000 on 17 Sep 2026!"
                ),
                flashcards = listOf(
                    StudyFlashcard("What is a 'Gray Collar' worker with examples?", "Blends physical and intellectual work — e.g., technicians, nurses, and field engineers.", "GLOSSARY"),
                    StudyFlashcard("Expand ECR, UAN, IP Number, DBT, and TAN.", "ECR: Electronic Challan-cum-Return · UAN: Universal Account Number · IP: Insured Person · DBT: Direct Benefit Transfer · TAN: Tax Account Number.", "ACRONYMS"),
                    StudyFlashcard("Gazette notification that raised PF ceiling to ₹25,000 on 17 Sep 2026?", "Ministry of Labour & Employment Notification S.O. 5109(E).", "NOV 2026")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "A field maintenance engineer who performs hands-on plant diagnostics as well as technical reporting falls into which collar category?",
                        options = listOf("Blue collar", "Gray collar", "White collar", "Gig-only collar"),
                        correctIndex = 1,
                        explanation = "Gray-collar roles blend physical and intellectual work (e.g. field engineers, technicians, nurses)."
                    ),
                    QuickCheckItem(
                        question = "Which employer statutory contribution remained UNCHANGED at ₹21,000/month when PF moved to ₹25,000 in Sep 2026?",
                        options = listOf("EDLI", "EPS Pension", "ESIC Medical Scheme", "EPF"),
                        correctIndex = 2,
                        explanation = "ESIC remained at ₹21,000/month (₹25,000 for Persons with Disability) while PF, EPS, and EDLI moved to ₹25,000."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_APTITUDE
            )
        ),

        HandbookChapter(
            sectionNumber = 16,
            id = "hb_16_revision_toolkit",
            part = HandbookPart.PART_E_REFERENCE_REVISION,
            title = "16 · Revision Toolkit: 23 Formulas & 12 Interview Q&As",
            subtitle = "Master Exam Cheat Sheet + Word-for-Word PSU & HR Interview Answers",
            pageRange = "pp. 29–30",
            estimatedMinutes = 6,
            whatIsNewTags = listOf("23 Formulas", "12 HR Q&As"),
            syllabusDomain = "English & PSU General Awareness",
            lesson = VisualLesson(
                id = "hb_16_revision_toolkit",
                topicId = "hb_16_revision_toolkit",
                topicTitle = "16 · Revision Toolkit: 23 Formulas & 12 Interview Q&As",
                domain = "Handbook · Part E: Reference & Revision",
                difficultyTier = 2,
                plainEnglishIntro = "Your one-stop final revision deck before a PSU CBT or Personal Interview: packs all 23 Payroll/HR/Statutory formulas plus all 12 common HR Interview Questions with crisp, interview-ready model answers.",
                everydayAnalogy = "If Sections 01–15 are full textbook chapters, Section 16 is the laminated pocket card you skim outside the exam hall and interview boardroom.",
                summary = "Master Formula Cheat Sheet (all 23 payroll, tax, statutory & HR metrics formulas) paired with 12 HR Interview Questions covering HRM role, TA vs Recruitment, Payroll cycle, CTC vs Gross vs Net, PF vs ESI, Conflict handling, Chronic lateness, POSH complaint, Labour Code changes, Attrition reduction, HR Metrics, and 'Why hire you?'.",
                detailedConceptText = "1. Top 12 HR Interview Questions & Model Answers (Part 1: Foundations & Payroll):\n• Q1 — What does HR do in a company?\nAnswer: HR manages the employee life cycle (hiring, onboarding, pay, performance, training, relations & compliance) so the business has the right people who are engaged and treated fairly.\n• Q2 — Recruitment vs. Talent Acquisition?\nAnswer: Recruitment fills a vacancy. Talent acquisition is a long-term strategy that builds pipelines, employer brand, and workforce plans.\n• Q3 — How is monthly salary processed?\nAnswer: Collect attendance and inputs at cut-off (~25th), calculate earnings and deductions, check variances, get Finance/HR approval, pay by bank transfer (by 7th), then deposit TDS (7th), PF ECR and ESI (15th) on time.\n• Q4 — CTC vs. Gross vs. Net?\nAnswer: Gross is total pay before deductions, Net is take-home after deductions, and CTC adds the employer's contributions (PF, Admin, EDLI, ESI, Gratuity provision) to Gross.\n• Q5 — Explain PF and ESI.\nAnswer: PF is retirement saving with 12% from both sides on wages up to the ₹25,000 ceiling. ESI provides medical and sickness cover up to ₹21,000 wages: employee pays 0.75% and employer pays 3.25%.\n• Q6 — How do you handle two employees in conflict?\nAnswer: Hear each side privately, find the facts, bring them together to agree on a solution, document it, and follow up. Escalate if company policy has been breached.\n2. Top 12 HR Interview Questions & Model Answers (Part 2: Discipline, Law & Strategy):\n• Q7 — An employee is often late. What do you do?\nAnswer: Check attendance data, talk privately to understand the root cause, issue a clear warning and support if needed, and follow the written progressive disciplinary process if it continues.\n• Q8 — How do you handle a harassment complaint?\nAnswer: Take it seriously, refer it immediately to the Internal Committee (ICC), protect confidentiality and the complainant, complete the inquiry within statutory timelines (≤90 days), and act on findings.\n• Q9 — What changed with the Labour Codes?\nAnswer: Four Codes replaced 29 central laws (in force 21 Nov 2025). Key changes include the 50% Wage Rule, Gratuity for Fixed-Term staff after 1 year, F&F settlement within 2 working days, and wider social security.\n• Q10 — How do you reduce attrition?\nAnswer: Diagnose drivers via Exit & Stay interviews, fix pay and career growth gaps, train line managers, recognise good work, and offer practical flexibility.\n• Q11 — Which HR metrics do you track?\nAnswer: Attrition rate, time-to-hire, cost-per-hire, absenteeism, offer-acceptance rate, training hours per employee, and eNPS/engagement score.\n• Q12 — Why should we hire you?\nAnswer: I understand HR fundamentals and Nov 2026 payroll/Labour Code compliance, can compute salary and statutory dues accurately, and communicate clearly with both employees and managers.",
                diagramTitle = "4-Quadrant Exam & Interview Readiness Map",
                diagramType = "MATRIX",
                diagramNodes = listOf(
                    "Payroll Math (6 Formulas): Gross · Net · CTC · Earned Salary · Per-Day & LOP · Double Overtime",
                    "Statutory & Tax (9 Formulas): PF 12%/12%+0.5%+0.5% (₹25k) · ESI 0.75%/3.25% (₹21k) · Gratuity (15÷26) · Bonus (8.33–20%) · EL · HRA · Std Ded ₹75k/₹50k · PT ₹2,500",
                    "Exit & Billing (2 Formulas): Notice Recovery (Gross÷30×Days) · Off-Roll Invoice ((CTC+Fee)×1.18 − Canteen)",
                    "HR Analytics (5 Formulas): Attrition % · Absenteeism % · Cost-per-Hire · eNPS · Training ROI %"
                ),
                tableHeaders = listOf("Master Formula Item", "Exact Formula / Rule (Nov 2026)"),
                tableRows = listOf(
                    "Gross / Net / CTC|Gross = Basic+HRA+Allowances | Net = Gross−Ded | CTC = Gross+Er PF/Admin/EDLI/ESI+Gratuity",
                    "Earned Salary & LOP|Std × Paid Days ÷ Month Days | Per-day = Pay ÷ 30 (or actual/26) × LOP days",
                    "Overtime & Notice Recovery|OT = (Wages ÷ days ÷ 8) × 2 × hrs | Notice Recovery = Gross ÷ 30 × shortfall days",
                    "PF & EDLI (₹25k Cap)|Emp 12% | Er: EPS 8.33% + EPF 3.67% + Admin 0.5% + EDLI 0.5% (max ₹125)",
                    "ESIC (₹21k Cap)|Employee 0.75% + Employer 3.25% (₹25k PwD; nil emp if ≤₹176/day)",
                    "Gratuity & Bonus|Gratuity = 15 ÷ 26 × Last Wages × Yrs (1y FTC) | Bonus = Wages × 12 × 8.33%–20%",
                    "Leave Encashment & HRA|EL = (Basic+DA)÷30 × days (₹25L exempt) | HRA = min(Rec, Rent−10% Basic, 50%/40%)",
                    "Tax & PT Caps|Std Ded: ₹75,000 (New) / ₹50,000 (Old) | PT Constitutional Cap: ₹2,500/year",
                    "Off-Roll & HR Analytics|Invoice = (CTC+Fee)×1.18−Canteen | Attrition% · Absent% · Cost/Hire · eNPS · Training ROI%"
                ),
                workedStepByStepExample = "60-Second Rapid Oral Drill Before Exam/Interview:\n1. Can you explain Gross vs. Net vs. CTC in 1 sentence? → Done (Q4).\n2. State exact PF ceiling & Employer split? → ₹25,000 (17 Sep 2026); 8.33% EPS + 3.67% EPF + 0.5% Admin + 0.5% EDLI.\n3. State Form numbers under Income-tax Act 2025? → Form 130 (was 16), Form 124 (was 12BB), Form 138 (was 24Q), Sec 392 (was 192).",
                psuExampleTitle = "Linking Payroll Formulas to BHEL 25% Personal Interview",
                psuExampleBody = "With a 1+ year HR experience background, PSU interview panels love testing practical CTC/Gratuity/POSH/Natural Justice scenarios. Rehearse Q4 (CTC vs Net), Q5 (PF/ESI ceilings), Q8 (POSH ICC), and Q9 (4 Labour Codes) out loud!",
                formulasAndMnemonics = listOf(
                    "Notice Recovery = Gross ÷ 30 × Shortfall Days | Training ROI % = (Benefits − Cost) ÷ Cost × 100",
                    "Interview Golden Flow: Fact-Check → Private Hearing → Written Policy/Statute → Follow-Up"
                ),
                examTraps = listOf(
                    "TRAP: Never skip mentioning 'Fixed-Term Gratuity after 1 year' and 'F&F within 2 working days' when asked what changed under the 4 Labour Codes!",
                    "TRAP: Standard deduction is ₹75,000 (New) vs ₹50,000 (Old); PT max cap across any state is ₹2,500/year!"
                ),
                flashcards = listOf(
                    StudyFlashcard("Notice period shortfall recovery formula?", "Gross Salary ÷ 30 × Shortfall Days.", "FORMULA"),
                    StudyFlashcard("Quick 3-point interview answer to 'What changed with the 4 Labour Codes?'", "Replaced 29 laws; 50% Wage Rule, Fixed-Term gratuity after 1 year, F&F within 2 working days, wider social security.", "INTERVIEW"),
                    StudyFlashcard("Quick answer to 'How do you handle a POSH harassment complaint?'", "Take seriously, refer to ICC immediately, protect confidentiality & complainant, finish inquiry ≤90 days, act on report.", "INTERVIEW")
                ),
                quickChecks = listOf(
                    QuickCheckItem(
                        question = "Which formula correctly calculates Notice Period Recovery in Full & Final Settlement?",
                        options = listOf("(Basic ÷ 26) × Shortfall days", "(Gross ÷ 30) × Shortfall days", "(CTC ÷ 31) × Shortfall days", "(Net Pay × 2) ÷ 30"),
                        correctIndex = 1,
                        explanation = "As used in Worked Example D (Gross ₹40,000, 30 shortfall days → ₹40,000), Notice Recovery = Gross ÷ 30 × shortfall days."
                    ),
                    QuickCheckItem(
                        question = "What is the constitutional annual maximum limit on state Professional Tax (PT)?",
                        options = listOf("₹1,500/year", "₹2,400/year", "₹2,500/year", "₹5,000/year"),
                        correctIndex = 2,
                        explanation = "Under Article 276 of the Constitution, state Professional Tax cannot exceed ₹2,500 per person per year."
                    )
                ),
                bundledImageKey = VisualMediaCatalog.KEY_APTITUDE
            )
        )
    )
}
