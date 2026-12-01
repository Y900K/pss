package com.example.data

/**
 * Verified 50-question Professional Knowledge section (Q.1 – Q.50) from the authentic
 * CONCOR HR / Management Trainee CBT exam paper, plus 14 high-yield CONCOR PYQ flashcards.
 * Every answer key and explanation has been independently verified against statutory texts,
 * standard HRM/OB/OD frameworks, and accounting principles.
 */
object ConcorPyqProfessionalBank {

    val professionalKnowledgeQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            question = "A dispute arises regarding the liability of an employer, the amount of compensation, or the duration of an employee's disablement. Which authority is ordinarily empowered under Section 19 of the Employees' Compensation Act, 1923 to decide such questions?",
            options = listOf(
                "The employer's internal grievance committee alone",
                "The Commissioner for Employees' Compensation",
                "The local police station",
                "The District Consumer Commission"
            ),
            correctIndex = 1,
            explanation = "Under Section 19 of the Employees' Compensation Act, 1923, any question regarding employer liability, compensation amount, or duration of disablement must be settled by the Commissioner for Employees' Compensation; civil courts are barred from jurisdiction.",
            referenceTag = "CONCOR PYQ · Q.1",
            subTopic = "Employees' Compensation Act, 1923"
        ),
        QuizQuestion(
            question = "If you want to undo your last action in MS Word, which of the following icons below the menu bar should you use?",
            options = listOf(
                "The curved arrow pointing right",
                "The curved arrow pointing left",
                "The scissors icon",
                "The floppy disk icon"
            ),
            correctIndex = 1,
            explanation = "In MS Word's Quick Access Toolbar, the curved arrow pointing left performs Undo (Ctrl+Z), while the curved arrow pointing right performs Redo (Ctrl+Y).",
            referenceTag = "CONCOR PYQ · Q.2",
            subTopic = "Basic Computer Literacy"
        ),
        QuizQuestion(
            question = "During salary negotiations, management proposes ₹55,000 while employees demand ₹70,000. Neither party explores the interests underlying these positions. Which negotiation approach is illustrated?",
            options = listOf(
                "Distributive bargaining",
                "Integrative bargaining",
                "Principled negotiation",
                "Collaborative problem-solving"
            ),
            correctIndex = 0,
            explanation = "Distributive (win-lose / fixed-pie) bargaining focuses strictly on competing fixed positions over a single variable without exploring underlying mutual interests.",
            referenceTag = "CONCOR PYQ · Q.3",
            subTopic = "Negotiation & Collective Bargaining"
        ),
        QuizQuestion(
            question = "Which organizational design groups jobs by similar activities such as marketing, finance, and human resources?",
            options = listOf(
                "Matrix structure",
                "Network structure",
                "Functional structure",
                "Divisional structure"
            ),
            correctIndex = 2,
            explanation = "A functional structure departmentalizes roles by specialized occupational functions (HR, Finance, Marketing, Operations).",
            referenceTag = "CONCOR PYQ · Q.4",
            subTopic = "Organizational Structure"
        ),
        QuizQuestion(
            question = "A retail organisation experiences declining sales because customers increasingly prefer online shopping, while competitors introduce faster digital services. Management decides to redesign its distribution system. Which force for change is illustrated?",
            options = listOf(
                "Changing departmental responsibilities and internal performance evaluation procedures",
                "Changing managerial attitudes and established reporting relationships within the organisation",
                "Changing customer preferences and competitive pressure in the external environment",
                "Changing employee expectations and informal relationships within the organisation"
            ),
            correctIndex = 2,
            explanation = "Shifting consumer buying habits (online shopping) and faster digital competitors are classic external environmental forces driving planned organizational change.",
            referenceTag = "CONCOR PYQ · Q.5",
            subTopic = "Change Management"
        ),
        QuizQuestion(
            question = "A manufacturing firm incurs heavy carriage charges to transport a newly purchased raw material processing machine to its factory site. How should this carriage inward expenditure be treated during the preparation of financial statements?",
            options = listOf(
                "It must be debited directly to the Trading Account as a direct manufacturing expense.",
                "It must be debited directly to the Profit and Loss Account as an administrative expense.",
                "It must be deferred and written off over a period of five years as a revenue expense.",
                "It must be capitalized by adding it to the cost of the asset on the Balance Sheet."
            ),
            correctIndex = 3,
            explanation = "Under AS 10 / Ind AS 16 (Property, Plant & Equipment), all directly attributable costs necessary to bring a fixed asset to its working location and condition (including freight/carriage and installation) are capitalized into the asset's cost.",
            referenceTag = "CONCOR PYQ · Q.6",
            subTopic = "Financial Accounting Basics"
        ),
        QuizQuestion(
            question = "If the Container Corporation of India (CONCOR) aims to foster 'Personal Mastery' among its logistics managers, which of the following practices should it prioritize?",
            options = listOf(
                "Focusing exclusively on short-term technical skills training for immediate tasks.",
                "Establishing rigid operational protocols to minimize individual decision-making.",
                "Implementing top-down performance metrics to enforce absolute compliance.",
                "Encouraging managers to continually clarify and deepen their personal vision."
            ),
            correctIndex = 3,
            explanation = "In Peter Senge's 'The Fifth Discipline' (Learning Organization), Personal Mastery is the discipline of continually clarifying and deepening personal vision, focusing energy, and seeing reality objectively.",
            referenceTag = "CONCOR PYQ · Q.7",
            subTopic = "Learning Organization (Peter Senge)"
        ),
        QuizQuestion(
            question = "In the context of group dynamics, which statement identifies the function of maintenance roles in a logistics planning group?",
            options = listOf(
                "They focus on evaluating the technical feasibility of proposed container routes.",
                "They focus on directing the group toward completing specific operational tasks.",
                "They focus on establishing formal authority and reporting structures in the team.",
                "They focus on keeping the group unified and managing interpersonal relationships."
            ),
            correctIndex = 3,
            explanation = "In Benne & Sheats' group role taxonomy, Task roles drive goal completion, whereas Maintenance (socio-emotional) roles sustain group cohesion, harmony, and interpersonal relationships.",
            referenceTag = "CONCOR PYQ · Q.8",
            subTopic = "Group Dynamics"
        ),
        QuizQuestion(
            question = "A retail chain's regional managers are failing to meet sales targets. The HR director wants to use process consultation to address this issue. What is the correct next step for the process consultant?",
            options = listOf(
                "Benchmark regional sales data and set new performance quotas for each store.",
                "Work with the managers to help them diagnose their own performance barriers.",
                "Deliver a standardized sales training program to upgrade the managers' skills.",
                "Implement a commission-based incentive structure to boost employee motivation."
            ),
            correctIndex = 1,
            explanation = "In Edgar Schein's Process Consultation (OD intervention), the consultant does NOT prescribe solutions; instead, they collaborate with clients so managers learn to perceive, understand, and diagnose their own process barriers.",
            referenceTag = "CONCOR PYQ · Q.9",
            subTopic = "OD Interventions (Process Consultation)"
        ),
        QuizQuestion(
            question = "Under Section 3 of the Payment of Wages Act, 1936, who bears the statutory responsibility for payment of wages to persons employed by an employer?",
            options = listOf(
                "The trade union representing the employees.",
                "The accountant who prepares the wage register.",
                "The employer, subject to the specific statutory provisions concerning designated responsible persons.",
                "The employee's immediate supervisor in every case."
            ),
            correctIndex = 2,
            explanation = "Section 3 of the Payment of Wages Act, 1936 mandates that every employer is responsible for payment of all wages required under the Act, alongside designated responsible persons (factory manager, supervisor in railways/industrial establishments, or contractor with employer fallback).",
            referenceTag = "CONCOR PYQ · Q.10",
            subTopic = "Payment of Wages Act, 1936"
        ),
        QuizQuestion(
            question = "Which system integration represents the core functionality of a modern Human Resource Information System (HRIS) in a logistics enterprise like CONCOR?",
            options = listOf(
                "Merging warehouse inventory with supplier invoicing details.",
                "Linking payroll processing with employee attendance tracking.",
                "Combining marketing campaigns with external public relations.",
                "Connecting customer feedback with railway freight schedules."
            ),
            correctIndex = 1,
            explanation = "Core HRIS integration connects workforce data modules such as time/attendance tracking, leave records, and automated payroll computation.",
            referenceTag = "CONCOR PYQ · Q.11",
            subTopic = "HRIS & People Analytics"
        ),
        QuizQuestion(
            question = "Under the Accounting Standards Framework, which statement is an error regarding the applicability of accounting standards?",
            options = listOf(
                "They are mandatory only for banks and not for other entities.",
                "They are required for government entities as specified.",
                "They are applicable to general purpose financial statements.",
                "They apply to both public and private companies."
            ),
            correctIndex = 0,
            explanation = "Accounting Standards apply broadly to general-purpose financial statements across companies and specified entities—not exclusively to banks.",
            referenceTag = "CONCOR PYQ · Q.12",
            subTopic = "Financial Accounting Basics"
        ),
        QuizQuestion(
            question = "A highly cohesive project team consistently rejects external suggestions despite evidence of operational deficiencies. Which group phenomenon is illustrated?",
            options = listOf(
                "Social facilitation",
                "Groupthink",
                "Role ambiguity",
                "Social loafing"
            ),
            correctIndex = 1,
            explanation = "Irving Janis's Groupthink occurs when high group cohesion suppresses dissent and causes teams to ignore external warnings or realistic alternative appraisals.",
            referenceTag = "CONCOR PYQ · Q.13",
            subTopic = "Group Dynamics (Groupthink)"
        ),
        QuizQuestion(
            question = "An organisation announces a major digital transformation. Employees understand the need for change and support its objectives, but the organisation lacks trained personnel, suitable software, and implementation funds. Which aspect of readiness requires attention?",
            options = listOf(
                "The employees' general willingness to accept the proposed change",
                "The organisation's communication of the intended benefits of change",
                "The organisation's practical capacity and resources to implement the change",
                "The employees' perception that the proposed change is necessary"
            ),
            correctIndex = 2,
            explanation = "Organizational readiness for change requires both change commitment (willingness) and change efficacy/capacity (skills, technology, and financial resources). Here willingness exists, but practical implementation capacity is missing.",
            referenceTag = "CONCOR PYQ · Q.14",
            subTopic = "Change Management"
        ),
        QuizQuestion(
            question = "A company's strategic plan emphasizes customer responsiveness, but its performance appraisal system rewards employees primarily for reducing operating costs. Which intervention would align execution with strategic priorities?",
            options = listOf(
                "Introduce customer-response indicators alongside relevant cost and productivity measures",
                "Increase financial incentives without revising the criteria used to evaluate employee performance",
                "Increase the frequency of cost-control reviews across all operating departments",
                "Allow individual departments to define performance indicators independently of corporate objectives"
            ),
            correctIndex = 0,
            explanation = "Strategic Performance Management (and Balanced Scorecard alignment) requires linking KPIs directly to strategic priorities—here adding customer-responsiveness metrics alongside cost efficiency.",
            referenceTag = "CONCOR PYQ · Q.15",
            subTopic = "Strategic Performance Management"
        ),
        QuizQuestion(
            question = "Employees hesitate to report errors because earlier disclosures resulted in public criticism. Which managerial intervention would encourage trust?",
            options = listOf(
                "Restricting error reporting to senior managers",
                "Increasing disciplinary scrutiny of operational mistakes",
                "Introducing non-punitive reporting for honest errors",
                "Expanding formal surveillance of employee activities"
            ),
            correctIndex = 2,
            explanation = "Psychological safety (Amy Edmondson) is built through non-punitive reporting systems for honest mistakes, encouraging transparency and organizational learning.",
            referenceTag = "CONCOR PYQ · Q.16",
            subTopic = "Organizational Behaviour & Trust"
        ),
        QuizQuestion(
            question = "A regional terminal expects a 25% increase in container throughput. The regional manager proposes increasing the workforce by exactly 25%, assuming that workload and staffing will rise proportionately. What is the limitation of this proposal?",
            options = listOf(
                "It gives excessive weight to employee training requirements",
                "It assumes that future demand cannot be estimated",
                "It treats employee turnover as the only staffing variable",
                "It assumes a linear relationship between workload and staffing"
            ),
            correctIndex = 3,
            explanation = "Simple ratio-trend HR demand forecasting assumes a strict 1:1 linear relationship between volume and headcount, ignoring economies of scale, automation, learning curves, and fixed supervisory staffing.",
            referenceTag = "CONCOR PYQ · Q.17",
            subTopic = "HR Planning & Demand Forecasting"
        ),
        QuizQuestion(
            question = "How does the point-factor method of job evaluation differ from the job classification method?",
            options = listOf(
                "Point-factor is based on external market surveys while classification is based on internal rankings.",
                "Point-factor is qualitative and non-analytical while classification is quantitative and analytical.",
                "Point-factor is focused on individual worker output while classification is focused on job inputs.",
                "Point-factor is quantitative and analytical while classification is qualitative and non-analytical."
            ),
            correctIndex = 3,
            explanation = "Job Evaluation methods split into Non-Analytical/Qualitative (Ranking, Job Classification/Grading) and Analytical/Quantitative (Point-Factor, Factor Comparison).",
            referenceTag = "CONCOR PYQ · Q.18",
            subTopic = "Job Evaluation & Compensation"
        ),
        QuizQuestion(
            question = "What is the primary role of 'HR Enablers' within the Human Resource Scorecard?",
            options = listOf(
                "To calculate the financial return on human capital investments.",
                "To reinforce the core HR deliverables that drive strategy execution.",
                "To automate the administrative processes of the HR department.",
                "To evaluate the competitive positioning of external labor markets."
            ),
            correctIndex = 1,
            explanation = "In Becker, Huselid & Ulrich's HR Scorecard, HR Deliverables are the strategic workforce outcomes (e.g., employee stability, capability), while HR Enablers reinforce those deliverables so strategy executes effectively.",
            referenceTag = "CONCOR PYQ · Q.19",
            subTopic = "HR Scorecard & SHRM"
        ),
        QuizQuestion(
            question = "Which of the following best explains why computer security is important in today's digital world?",
            options = listOf(
                "It allows unrestricted sharing of files between users.",
                "It prevents hardware failure caused by system errors.",
                "It protects sensitive information from unauthorized access.",
                "It ensures only fast internet connections are used."
            ),
            correctIndex = 2,
            explanation = "Information/computer security safeguards confidentiality, integrity, and availability (CIA triad)—primarily protecting sensitive data from unauthorized access or tampering.",
            referenceTag = "CONCOR PYQ · Q.20",
            subTopic = "Basic Computer Literacy"
        ),
        QuizQuestion(
            question = "A multinational sends experienced home-country managers to overseas subsidiaries to transfer organisational practices and maintain headquarters control. Which staffing orientation is illustrated?",
            options = listOf(
                "Geocentric staffing",
                "Ethnocentric staffing",
                "Regiocentric staffing",
                "Polycentric staffing"
            ),
            correctIndex = 1,
            explanation = "In Perlmutter's EPRG framework (IHRM), Ethnocentric staffing fills key subsidiary posts with Parent-Country Nationals (PCNs) to transfer HQ culture and maintain tight control. Polycentric uses Host-Country Nationals; Geocentric hires the best talent globally.",
            referenceTag = "CONCOR PYQ · Q.21",
            subTopic = "International HRM (EPRG)"
        ),
        QuizQuestion(
            question = "Which process defines the reintegration of an employee back into the parent organization after completing a foreign assignment?",
            options = listOf(
                "Inpatriation management",
                "Pre-departure training",
                "Repatriation management",
                "Expatriation management"
            ),
            correctIndex = 2,
            explanation = "Repatriation is the final phase of the international assignment cycle: reintegrating returning expatriates into the home organization and preventing reverse culture shock or post-return attrition.",
            referenceTag = "CONCOR PYQ · Q.22",
            subTopic = "International HRM"
        ),
        QuizQuestion(
            question = "The Indian Labour Conference was established in 1942 to institutionalise consultation on labour matters. Which institutional arrangement characterises its composition?",
            options = listOf(
                "Government and public sector representatives",
                "Government and judicial representatives",
                "Employers and workers' representatives",
                "Government, employers and workers' representatives"
            ),
            correctIndex = 3,
            explanation = "Modelled on the ILO, the Indian Labour Conference (ILC, est. 1942) is India's apex tripartite consultative body comprising Government (Centre & States), Employers, and Workers' representatives.",
            referenceTag = "CONCOR PYQ · Q.23",
            subTopic = "Industrial Relations & Tripartism"
        ),
        QuizQuestion(
            question = "CONCOR divides its operations across geographical regions, with a head office in New Delhi. If one region experiences a decline in operational performance, which arrangement supports identifying and addressing the problem?",
            options = listOf(
                "Centralized control of all regional operating decisions",
                "Regional accountability with centralized coordination",
                "Functional specialization without regional responsibility",
                "Independent regional policies without common reporting"
            ),
            correctIndex = 1,
            explanation = "Geographic divisionalization works best when regional heads carry clear accountability for regional results while headquarters provides standardized coordination and performance oversight.",
            referenceTag = "CONCOR PYQ · Q.24",
            subTopic = "Organizational Design"
        ),
        QuizQuestion(
            question = "In designing a new safety protocol training for its dry port staff, CONCOR establishes that 'participants must be able to safely operate reach stackers within a standard time of three minutes under supervision.' Which element of Training Design does this statement represent?",
            options = listOf(
                "Allocation of training budget",
                "Evaluation of training transfer",
                "Selection of instructional media",
                "Formulation of learning objectives"
            ),
            correctIndex = 3,
            explanation = "Following Robert Mager's framework, a well-formulated Learning Objective specifies three elements: Performance ('safely operate reach stackers'), Condition ('under supervision'), and Criterion/Standard ('within three minutes').",
            referenceTag = "CONCOR PYQ · Q.25",
            subTopic = "Training & Development Design"
        ),
        QuizQuestion(
            question = "Which of the following represents the correct sequence of the three basic stages of an open systems diagnostic model?",
            options = listOf(
                "Strategy, structure, and performance",
                "Diagnosis, intervention, and feedback",
                "Planning, implementation, and review",
                "Inputs, transformations, and outputs"
            ),
            correctIndex = 3,
            explanation = "In Cummings & Worley's Open Systems Diagnostic Model (OD), organizations are analyzed as open systems converting Inputs through Transformation processes into Outputs (with environmental feedback).",
            referenceTag = "CONCOR PYQ · Q.26",
            subTopic = "OD Diagnostic Models"
        ),
        QuizQuestion(
            question = "An organisation experiences recurring conflicts between its sales and operations teams. An external consultant collects information about communication patterns, decision-making procedures, and interdepartmental dependencies before proposing an intervention. Which stage of organisation development is illustrated?",
            options = listOf(
                "Institutionalisation of a successful intervention through revised work procedures",
                "Diagnosis of organisational functioning before selecting an intervention",
                "Implementation of a predetermined intervention before examining organisational problems",
                "Evaluation of organisational outcomes after completing an intervention"
            ),
            correctIndex = 1,
            explanation = "Data collection on communication, decision-making, and intergroup dependencies prior to designing remedies is the Diagnosis stage of the OD planned-change cycle.",
            referenceTag = "CONCOR PYQ · Q.27",
            subTopic = "Organization Development Cycle"
        ),
        QuizQuestion(
            question = "Which of the following conditions is critical for maintaining the dual-reporting system in a balanced matrix structure?",
            options = listOf(
                "Restricting horizontal communication to formal project reviews.",
                "Segregating financial reporting systems for each department.",
                "Establishing shared accountability and joint evaluation systems.",
                "Granting unilateral decision authority to functional directors."
            ),
            correctIndex = 2,
            explanation = "A balanced matrix splits authority equally between functional and project managers; without shared accountability and joint performance appraisal, employees suffer role conflict.",
            referenceTag = "CONCOR PYQ · Q.28",
            subTopic = "Organizational Structure (Matrix)"
        ),
        QuizQuestion(
            question = "CONCOR introduces a system in which major operational policies, resource-allocation decisions, and strategic priorities are determined at the corporate headquarters, while regional units implement the approved directives. Which organizational principle is demonstrated?",
            options = listOf(
                "Centralisation of authority",
                "Delegation of accountability",
                "Departmental specialization",
                "Decentralisation of authority"
            ),
            correctIndex = 0,
            explanation = "When top-level policy, strategic, and resource-allocation decision-making authority is retained at corporate headquarters, it exemplifies Centralisation of authority.",
            referenceTag = "CONCOR PYQ · Q.29",
            subTopic = "Principles of Management"
        ),
        QuizQuestion(
            question = "Which scenario represents a threat to internal equity within an organization's compensation structure?",
            options = listOf(
                "Paying employees lower salaries than competitors in the same geographic region for identical roles.",
                "Paying employees different salaries based on their individual annual performance rating outcomes.",
                "Paying employees higher overtime rates during peak production seasons than standard off-peak rates.",
                "Paying newly hired employees higher salaries than experienced existing employees in identical roles."
            ),
            correctIndex = 3,
            explanation = "Internal equity measures perceived pay fairness across jobs/employees INSIDE the same organization (paying new hires more than experienced peers in the same role causes pay compression/inversion). Paying less than competitors is an EXTERNAL equity issue.",
            referenceTag = "CONCOR PYQ · Q.30",
            subTopic = "Compensation & Pay Equity"
        ),
        QuizQuestion(
            question = "An organisation develops a selection test using tasks identified through systematic job analysis. Experts evaluate whether the test adequately represents the job's requirements. Which validity is being examined?",
            options = listOf(
                "Predictive validity",
                "Content validity",
                "Concurrent validity",
                "Convergent validity"
            ),
            correctIndex = 1,
            explanation = "Content validity checks whether a selection test's items form a fair, representative sample of actual job tasks identified via job analysis (judged by subject-matter experts).",
            referenceTag = "CONCOR PYQ · Q.31",
            subTopic = "Selection Testing & Validity"
        ),
        QuizQuestion(
            question = "Which of the following best describes the main function of system software in a computer system?",
            options = listOf(
                "It manages hardware resources and provides a platform for application software to run",
                "It allows users to connect to the internet directly",
                "It is responsible for protecting the computer from viruses",
                "It is used for creating and editing documents for users"
            ),
            correctIndex = 0,
            explanation = "System software (such as the Operating System and device drivers) manages computer hardware resources and provides the runtime platform for application software.",
            referenceTag = "CONCOR PYQ · Q.32",
            subTopic = "Basic Computer Literacy"
        ),
        QuizQuestion(
            question = "Which component of SWOT analysis represents favourable conditions identified through external environmental scanning?",
            options = listOf(
                "Weaknesses",
                "Capabilities",
                "Strengths",
                "Opportunities"
            ),
            correctIndex = 3,
            explanation = "In SWOT, Strengths & Weaknesses are internal factors, whereas Opportunities (favourable) & Threats (unfavourable) are external environmental factors.",
            referenceTag = "CONCOR PYQ · Q.33",
            subTopic = "Strategic Management (SWOT)"
        ),
        QuizQuestion(
            question = "A multinational wants to develop managers capable of leading culturally diverse teams across several countries. Which development intervention addresses this objective?",
            options = listOf(
                "Standardised technical certification",
                "Home-country managerial mentoring",
                "Domestic functional specialisation",
                "Cross-border developmental assignments"
            ),
            correctIndex = 3,
            explanation = "Cross-border / international developmental assignments directly immerse managers in multicultural leadership environments and build global mindset.",
            referenceTag = "CONCOR PYQ · Q.34",
            subTopic = "International HRM"
        ),
        QuizQuestion(
            question = "A business strategy depends on rapid innovation, but management invests only in current technical skills and ignores employees' capacity to learn emerging technologies. Which strategic risk does this create?",
            options = listOf(
                "The workforce may achieve stronger alignment by limiting investment to established competencies",
                "The workforce may reduce recruitment costs without affecting its capacity to execute future strategy",
                "The workforce may meet current requirements but lack capabilities for future strategic demands",
                "The workforce may develop excessive flexibility at the expense of present operational requirements"
            ),
            correctIndex = 2,
            explanation = "Investing solely in present skills creates skill obsolescence—the workforce handles today's tasks but cannot execute future innovation-driven strategy.",
            referenceTag = "CONCOR PYQ · Q.35",
            subTopic = "Strategic HRM"
        ),
        QuizQuestion(
            question = "CONCOR's human resource philosophy promotes employee empowerment and accountability. A terminal manager assigns operational responsibilities to employees but retains approval authority over routine decisions. Which policy change would strengthen employee empowerment?",
            options = listOf(
                "Increasing supervisory review frequency",
                "Expanding employee reporting obligations",
                "Granting defined decision-making authority",
                "Introducing additional managerial checkpoints"
            ),
            correctIndex = 2,
            explanation = "True empowerment requires matching responsibility with commensurate authority (parity of authority and responsibility) by delegating clearly defined routine decision-making powers.",
            referenceTag = "CONCOR PYQ · Q.36",
            subTopic = "Delegation & Empowerment"
        ),
        QuizQuestion(
            question = "A company sets an ambitious sales target but does not assess market demand, employee capacity, or financial resources before deciding its expansion strategy. Which limitation of its planning process is evident?",
            options = listOf(
                "Inadequate delegation of operational responsibilities after setting organisational objectives",
                "Insufficient evaluation of planning premises before setting organisational objectives",
                "Insufficient measurement of employee performance after implementing organisational objectives",
                "Inadequate coordination of departmental activities after allocating organisational resources"
            ),
            correctIndex = 1,
            explanation = "Planning premises are the baseline forecasts and assumptions about external market conditions and internal capacity/resources that must be evaluated before finalizing targets.",
            referenceTag = "CONCOR PYQ · Q.37",
            subTopic = "Principles of Management (Planning)"
        ),
        QuizQuestion(
            question = "For a major PSU like CONCOR, which of the following explains why collective bargaining is considered the cornerstone of the pluralist perspective?",
            options = listOf(
                "It guarantees the complete elimination of industrial conflict through statutory government decrees.",
                "It ensures that trade unions are integrated into the executive board to share corporate ownership.",
                "It establishes a mechanism to enforce unilateral management decisions without worker dissent.",
                "It provides a structured framework to negotiate and compromise between competing interest groups."
            ),
            correctIndex = 3,
            explanation = "Fox's Pluralist perspective views the enterprise as a coalition of legitimate competing interest groups (management & workers) and treats Collective Bargaining as the structured institutional method to reconcile differences.",
            referenceTag = "CONCOR PYQ · Q.38",
            subTopic = "IR Perspectives (Pluralism)"
        ),
        QuizQuestion(
            question = "Which of the following is NOT one of the forms in which minimum rates of wages may be fixed under Section 3(2) of the Minimum Wages Act, 1948?",
            options = listOf(
                "Guaranteed time rate",
                "Minimum time rate",
                "Minimum piece rate",
                "Minimum annual profit-sharing rate"
            ),
            correctIndex = 3,
            explanation = "Section 3(2) of the Minimum Wages Act, 1948 authorizes 4 rates: (a) minimum time rate, (b) minimum piece rate, (c) guaranteed time rate, and (d) overtime rate. Profit-sharing is NOT a minimum wage form.",
            referenceTag = "CONCOR PYQ · Q.39",
            subTopic = "Minimum Wages Act, 1948"
        ),
        QuizQuestion(
            question = "An employee's employment is terminated by the employer. Under Section 5(2) of the Payment of Wages Act, 1936, within what period must the wages earned by the employee ordinarily be paid?",
            options = listOf(
                "Before the expiry of the tenth day following termination.",
                "Within seven calendar days of termination.",
                "Before the expiry of the second working day from the day of termination.",
                "Within 24 hours of termination."
            ),
            correctIndex = 2,
            explanation = "Section 5(2) of the Payment of Wages Act, 1936 (and mirrored in Section 17(2) of the Code on Wages, 2019!) requires wages upon termination/removal/dismissal to be paid BEFORE the expiry of the second working day from the day employment is terminated.",
            referenceTag = "CONCOR PYQ · Q.40",
            subTopic = "Payment of Wages Act, 1936"
        ),
        QuizQuestion(
            question = "In cross-cultural business communication, what does a high-context culture primarily rely on to convey a message?",
            options = listOf(
                "Explicit written agreements and contracts",
                "Implicit situational cues and relationships",
                "Quantitative performance metrics and data",
                "Standardized operational manuals and codes"
            ),
            correctIndex = 1,
            explanation = "In Edward T. Hall's cultural model, high-context cultures (e.g., India, Japan, China) rely heavily on implicit cues, shared history, status, and relationships; low-context cultures rely on explicit verbal/written wording.",
            referenceTag = "CONCOR PYQ · Q.41",
            subTopic = "Cross-Cultural Communication"
        ),
        QuizQuestion(
            question = "Which three parties constitute a classic tripartite body in the industrial relations system?",
            options = listOf(
                "Government representatives, employer organizations, and trade unions.",
                "Judicial authorities, consumer forums, and management boards.",
                "Public sector undertakings, private investors, and legal advisors.",
                "Financial institutions, human resource managers, and local councils."
            ),
            correctIndex = 0,
            explanation = "Tripartism in IR (ILO, Indian Labour Conference, Standing Labour Committee) brings together three actors: Government, Employers' Organizations, and Trade Unions (Workers).",
            referenceTag = "CONCOR PYQ · Q.42",
            subTopic = "Industrial Relations"
        ),
        QuizQuestion(
            question = "In a logistics giant like CONCOR, how does the staffing function directly support operational efficiency in terminal management?",
            options = listOf(
                "By allocating skilled terminal managers to synchronize freight handling schedules.",
                "By negotiating long-term pricing contracts with international shipping lines.",
                "By procuring advanced cargo handling machinery to automate terminal operations.",
                "By designing physical layouts for inland container depots to maximize storage."
            ),
            correctIndex = 0,
            explanation = "Staffing is the managerial function of recruiting, selecting, placing, and developing qualified people into organizational roles—such as placing skilled terminal managers.",
            referenceTag = "CONCOR PYQ · Q.43",
            subTopic = "Principles of Management (Staffing)"
        ),
        QuizQuestion(
            question = "At CONCOR, a regional manager directly supervises six terminal managers, each of whom independently supervises their own operational staff. For calculating the regional manager's span of control, which number should be considered?",
            options = listOf(
                "Six terminal managers",
                "All terminal managers and staff",
                "Number of operational units",
                "All regional employees"
            ),
            correctIndex = 0,
            explanation = "Span of Control (Span of Management) strictly counts ONLY the number of subordinates who report DIRECTLY to a manager—here, the 6 terminal managers (excluding indirect skip-level staff).",
            referenceTag = "CONCOR PYQ · Q.44",
            subTopic = "Span of Control"
        ),
        QuizQuestion(
            question = "During a performance discussion, a manager interprets an employee's silence as agreement. The employee later disputes the decision. Which communication deficiency is illustrated?",
            options = listOf(
                "Excessive reliance on written feedback",
                "Inadequate formal communication frequency",
                "Insufficient downward information transmission",
                "Misinterpretation of nonverbal communication"
            ),
            correctIndex = 3,
            explanation = "Silence is an ambiguous nonverbal cue (could indicate discomfort, hesitation, or disagreement); assuming it means consent is a misinterpretation of nonverbal communication.",
            referenceTag = "CONCOR PYQ · Q.45",
            subTopic = "Organizational Communication"
        ),
        QuizQuestion(
            question = "Consider the following statements regarding SWOT analysis:\nStatement I: Opportunities and threats represent external factors arising from market and environmental dynamics that an organization cannot directly control.\nStatement II: Linking SWOT findings to strategic options involves systematically matching internal capabilities with external conditions to formulate strategies.\nWhich of the following combinations is correct?",
            options = listOf(
                "Statement I is incorrect but Statement II is correct.",
                "Statement I is correct but Statement II is incorrect.",
                "Both Statement I and Statement II are incorrect.",
                "Both Statement I and Statement II are correct."
            ),
            correctIndex = 3,
            explanation = "Both statements are correct: O & T are external uncontrollable factors (Statement I), and TOWS/SWOT strategic formulation matches internal Strengths/Weaknesses against external Opportunities/Threats (Statement II).",
            referenceTag = "CONCOR PYQ · Q.46",
            subTopic = "Strategic Management (SWOT/TOWS)"
        ),
        QuizQuestion(
            question = "An enterprise purchases an IT asset whose efficiency and economic benefits decline over its useful life. If the firm applies the Written Down Value (WDV) method of depreciation, what normally will be the impact on the total annual asset-related cost (depreciation plus repairs) over the asset's life?",
            options = listOf(
                "It will positively decrease sharply as both depreciation and repair expenses drop annually.",
                "It fluctuates unpredictably as depreciation changes independently of repair expenses.",
                "It invariably increases sharply as both depreciation and incremental repair expenses rise annually.",
                "It may remain relatively stable as decreasing depreciation may offset increasing repair costs."
            ),
            correctIndex = 3,
            explanation = "A classic advantage of WDV (Diminishing Balance) depreciation is uniform total annual charge on P&L: in early years depreciation is high and repairs are low; in later years depreciation falls while repairs rise, keeping combined cost relatively stable.",
            referenceTag = "CONCOR PYQ · Q.47",
            subTopic = "Financial Accounting (WDV Depreciation)"
        ),
        QuizQuestion(
            question = "What is the main focus of a competency assessment when evaluating a candidate for a managerial position?",
            options = listOf(
                "Evaluating the academic reputation of the candidate's university.",
                "Estimating the personal financial assets and liabilities of the individual.",
                "Tracking the daily attendance and punctuality records of the applicant.",
                "Measuring the specific skills, behaviors, and knowledge required for the role."
            ),
            correctIndex = 3,
            explanation = "Competency assessment evaluates demonstrable KSAs and behavioral competencies (Knowledge, Skills, Abilities, and observable behaviors) linked to superior job performance.",
            referenceTag = "CONCOR PYQ · Q.48",
            subTopic = "Competency Mapping"
        ),
        QuizQuestion(
            question = "Which of the following is a valid formula in MS Excel?",
            options = listOf(
                "A1 plus B1",
                "=A1+B1",
                "+Total(A1,B1)",
                "!Sum(A1,B1)"
            ),
            correctIndex = 1,
            explanation = "Every standard MS Excel formula begins with an equals sign (=), such as =A1+B1.",
            referenceTag = "CONCOR PYQ · Q.49",
            subTopic = "Basic Computer Literacy"
        ),
        QuizQuestion(
            question = "A company purchased a machine on 1st April 2020 for ₹5,00,000 and depreciates it at 20% p.a. under the Written Down Value (WDV) method. On 1st October 2022, a part of the machine originally purchased on 1st April 2020 for ₹1,00,000 was sold for ₹40,000. What is the loss on disposal of this part?",
            options = listOf(
                "₹20,800",
                "₹11,200",
                "₹24,000",
                "₹17,600"
            ),
            correctIndex = 3,
            explanation = "Track the ₹1,00,000 part under 20% WDV:\n• 31 Mar 2021: 1,00,000 − 20,000 = ₹80,000\n• 31 Mar 2022: 80,000 − 16,000 = ₹64,000\n• 1 Apr–1 Oct 2022 (6 months): 64,000 × 20% × 6/12 = ₹6,400 → WDV = 64,000 − 6,400 = ₹57,600\n• Sale proceeds = ₹40,000 → Loss = 57,600 − 40,000 = ₹17,600.",
            referenceTag = "CONCOR PYQ · Q.50",
            subTopic = "Financial Accounting (WDV Disposal)"
        )
    )

    /**
     * 14 high-yield Core HR, OD, Labour Law & Accounting flashcards extracted directly from the
     * authentic CONCOR 2026 HR paper (especially covering commonly missed CONCOR traps).
     */
    val pyqFlashcards: List<CoreHrFlashcardItem> = listOf(
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_1",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Labour Codes & Legislation",
            front = "Under Sec 5(2) of Payment of Wages Act, 1936 (and Code on Wages Sec 17), within how many days must wages be paid upon employee termination?",
            back = "Before the expiry of the SECOND working day from the day on which employment is terminated (NOT 7 calendar days or 10 days!).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_2",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Labour Codes & Legislation",
            front = "Under Sec 19 of Employees' Compensation Act, 1923, which authority decides disputes on employer liability, compensation amount, or duration of disablement?",
            back = "The Commissioner for Employees' Compensation (Civil Courts have no jurisdiction).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_3",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Labour Codes & Legislation",
            front = "What are the 4 valid forms of minimum wage fixation under Section 3(2) of Minimum Wages Act, 1948?",
            back = "1. Minimum Time Rate\n2. Minimum Piece Rate\n3. Guaranteed Time Rate\n4. Overtime Rate\n(Profit-sharing rate is NOT included!)",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_4",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Organizational Behaviour & OD",
            front = "In Peter Senge's Learning Organization, what is the core practice of 'Personal Mastery'?",
            back = "Continually clarifying and deepening one's personal vision, focusing energies, developing patience, and seeing reality objectively (NOT short-term task training or rigid rules).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_5",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Organizational Behaviour & OD",
            front = "What is the consultant's primary role in Edgar Schein's 'Process Consultation' (OD)?",
            back = "Work WITH managers to help them perceive, understand, and diagnose their OWN performance barriers—rather than handing down pre-built quotas or training.",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_6",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Organizational Behaviour & OD",
            front = "What are the 3 basic sequential stages of Cummings & Worley's Open Systems Diagnostic Model?",
            back = "Inputs → Transformations → Outputs (with environmental feedback loops).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_7",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Organizational Behaviour & OD",
            front = "Group Dynamics: How do 'Maintenance Roles' differ from 'Task Roles'?",
            back = "Maintenance roles keep the group unified and manage interpersonal relationships/harmony; Task roles drive technical problem-solving and operational goal completion.",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_8",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "Organizational Behaviour & OD",
            front = "What phenomenon occurs when a highly cohesive team suppresses dissent and rejects external warnings despite operational flaws?",
            back = "Groupthink (coined by Irving Janis).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_9",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "HRM & Strategic HR",
            front = "Compensation Equity Trap: Paying new hires MORE than experienced existing staff in the same role violates which equity?",
            back = "Internal Equity (Salary Compression/Inversion). Paying less than market competitors violates External Equity.",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_10",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "HRM & Strategic HR",
            front = "Selection Validity: When a test is built directly from job analysis tasks and SMEs verify it represents job requirements, which validity is tested?",
            back = "Content Validity (Predictive = correlates with future job performance; Concurrent = correlates with current employees' performance).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_11",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "HRM & Strategic HR",
            front = "In Becker, Huselid & Ulrich's HR Scorecard, what is the primary role of 'HR Enablers'?",
            back = "To reinforce the core HR Deliverables (workforce capabilities & behaviors) that directly drive business strategy execution.",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_12",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "HRM & Strategic HR",
            front = "Perlmutter's IHRM Staffing: Sending home-country managers to foreign subsidiaries to maintain HQ control is which orientation?",
            back = "Ethnocentric Staffing (PCNs in key roles). Reintegrating them back into the parent firm afterward is Repatriation Management.",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_13",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "HRM & Strategic HR",
            front = "Span of Control Trap: A regional manager directly supervises 6 terminal managers, who each supervise 20 staff. What is the regional manager's Span of Control?",
            back = "6 (count ONLY direct reports—never include indirect skip-level staff!).",
            tag = "CONCOR PYQ"
        ),
        CoreHrFlashcardItem(
            cardId = "concor_pyq_2026::card_14",
            topicId = "concor_pyq_2026",
            topicTitle = "CONCOR 2026 Real PYQ Traps",
            domain = "HRD, Training & Welfare",
            front = "CONCOR Accounting Surprise: How is freight/carriage on a new machine treated, and why does WDV depreciation stabilize annual asset cost?",
            back = "1. Carriage on new machinery is CAPITALIZED into the asset's Balance Sheet cost.\n2. Under WDV, falling annual depreciation offsets rising repair costs over time, keeping total annual asset cost relatively stable.",
            tag = "CONCOR PYQ"
        )
    )
}
