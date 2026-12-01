package com.example.data

enum class ConcorPyqSection(
    val code: String,
    val label: String,
    val shortLabel: String,
    val domainName: String,
    val durationMinutes: Int
) {
    FULL_PAPER(
        code = "CONCOR_PYQ_FULL",
        label = "CONCOR 2026 Real Paper (Full 100 Qs)",
        shortLabel = "Full 100Q",
        domainName = "HRM & Strategic HR",
        durationMinutes = 90
    ),
    PROFESSIONAL_KNOWLEDGE(
        code = "CONCOR_PYQ_PROF",
        label = "CONCOR 2026 · Prof. Knowledge (50 Qs)",
        shortLabel = "Prof. 50Q",
        domainName = "HRM & Strategic HR",
        durationMinutes = 45
    ),
    GENERAL_KNOWLEDGE(
        code = "CONCOR_PYQ_GK",
        label = "CONCOR 2026 · General Knowledge (15 Qs)",
        shortLabel = "GK 15Q",
        domainName = "English & PSU General Awareness",
        durationMinutes = 15
    ),
    QUANTITATIVE_APTITUDE(
        code = "CONCOR_PYQ_QUANT",
        label = "CONCOR 2026 · Quant Aptitude (15 Qs)",
        shortLabel = "Quant 15Q",
        domainName = "Quant & Data Interpretation",
        durationMinutes = 18
    ),
    ENGLISH_LANGUAGE(
        code = "CONCOR_PYQ_ENG",
        label = "CONCOR 2026 · English Language (10 Qs)",
        shortLabel = "English 10Q",
        domainName = "English & PSU General Awareness",
        durationMinutes = 10
    ),
    REASONING(
        code = "CONCOR_PYQ_REAS",
        label = "CONCOR 2026 · Reasoning (10 Qs)",
        shortLabel = "Reason 10Q",
        domainName = "Reasoning & Computer Aptitude",
        durationMinutes = 12
    )
}

/**
 * Verified Non-Technical sections (Q.51 – Q.100: GK, Quant, English, Reasoning) from the authentic
 * CONCOR HR 2026 CBT exam paper, plus unified facade [ConcorPyqCatalog].
 */
object ConcorPyqAptitudeBank {

    val generalKnowledgeQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            question = "In which geographical region do rivers re-emerge after disappearing into the highly porous Bhabar belt along the foothills of the Shiwalik Range in northern India?",
            options = listOf("The Terai region", "The Deccan Plateau", "The Great Indian Desert", "The Western Coastal Plains"),
            correctIndex = 0,
            explanation = "Streams sink beneath coarse pebbles in the Bhabar belt and re-emerge on the surface in the marshy Terai belt immediately south of it.",
            referenceTag = "CONCOR PYQ · Q.51",
            subTopic = "Indian Geography"
        ),
        QuizQuestion(
            question = "What was the official theme of SEMICON India 2026, inaugurated by Prime Minister Narendra Modi in September 2026 at Yashobhoomi, New Delhi?",
            options = listOf(
                "Innovation to Infrastructure: Transforming Manufacturing",
                "Silicon to Systems: Building the Ecosystem",
                "Silicon to Services: Expanding the Digital Economy",
                "Technology to Industry: Strengthening Global Trade"
            ),
            correctIndex = 1,
            explanation = "SEMICON India 2026 at Yashobhoomi, New Delhi carried the official theme 'Silicon to Systems: Building the Ecosystem'.",
            referenceTag = "CONCOR PYQ · Q.52",
            subTopic = "Current Affairs 2026"
        ),
        QuizQuestion(
            question = "Why was Mirza Fakhrul Islam Alamgir (मिर्ज़ा फखरुल इस्लाम आलमगीर) in the news in August 2026?",
            options = listOf(
                "He became Chief of Army Staff of Bangladesh",
                "He was sworn in as the President of Bangladesh",
                "He became Chief Justice of Bangladesh",
                "He was sworn in as the Prime Minister of Bangladesh"
            ),
            correctIndex = 1,
            explanation = "Veteran BNP leader Mirza Fakhrul Islam Alamgir was sworn in as the 23rd President of Bangladesh in August 2026.",
            referenceTag = "CONCOR PYQ · Q.53",
            subTopic = "International Current Affairs"
        ),
        QuizQuestion(
            question = "Which Constitutional Amendment inserted Part IVA introducing Fundamental Duties of citizens into the Constitution of India?",
            options = listOf(
                "42nd Constitutional Amendment Act, 1976",
                "52nd Constitutional Amendment Act, 1985",
                "44th Constitutional Amendment Act, 1978",
                "86th Constitutional Amendment Act, 2002"
            ),
            correctIndex = 0,
            explanation = "Based on the Swaran Singh Committee recommendations, the 42nd Amendment Act (1976) inserted Part IVA (Article 51A) containing Fundamental Duties.",
            referenceTag = "CONCOR PYQ · Q.54",
            subTopic = "Indian Polity"
        ),
        QuizQuestion(
            question = "In a pedigree chart, a trait skips generations and affects males and females equally. Which mode of inheritance best explains this pattern?",
            options = listOf(
                "X-linked dominant inheritance",
                "X-linked recessive inheritance",
                "Autosomal dominant inheritance",
                "Autosomal recessive inheritance"
            ),
            correctIndex = 3,
            explanation = "Skipping generations indicates a recessive trait (carried silently by heterozygotes), and equal incidence across sexes indicates autosomal (non-sex-linked) inheritance.",
            referenceTag = "CONCOR PYQ · Q.55",
            subTopic = "General Science (Biology)"
        ),
        QuizQuestion(
            question = "In which athletics event did Vithya Ramraj win a bronze medal at the Asian Games, equalling/breaking PT Usha's long-standing national record?",
            options = listOf("Women's 100m hurdles", "Women's 400m hurdles", "Women's 400m sprint", "Women's 800m race"),
            correctIndex = 1,
            explanation = "Vithya Ramraj won bronze in the Women's 400m hurdles at the Asian Games, matching and surpassing PT Usha's iconic 1984 national mark.",
            referenceTag = "CONCOR PYQ · Q.56",
            subTopic = "Sports Current Affairs"
        ),
        QuizQuestion(
            question = "In Dr. Jaya Thakur vs. Union of India & Ors. (2026), the Supreme Court held that the right to menstrual health is part of the Right to Life under which Article of the Indian Constitution? (मासिक धर्म स्वास्थ्य का अधिकार किस अनुच्छेद के अंतर्गत आता है?)",
            options = listOf("Article 21", "Article 14", "Article 32", "Article 19"),
            correctIndex = 0,
            explanation = "The Right to Life and Personal Liberty (including dignity and health) is guaranteed under Article 21 of the Constitution of India.",
            referenceTag = "CONCOR PYQ · Q.57",
            subTopic = "Indian Polity & Judgments"
        ),
        QuizQuestion(
            question = "Which Act of the British Parliament introduced 'Dyarchy' (द्वैध शासन) in the provinces of British India?",
            options = listOf(
                "Indian Councils Act, 1892",
                "Government of India Act, 1909",
                "Government of India Act, 1935",
                "Government of India Act, 1919"
            ),
            correctIndex = 3,
            explanation = "The Government of India Act, 1919 (Montagu-Chelmsford Reforms) introduced Dyarchy (Reserved & Transferred subjects) in the provinces; the 1935 Act abolished provincial dyarchy and proposed it at the Centre.",
            referenceTag = "CONCOR PYQ · Q.58",
            subTopic = "Modern Indian History"
        ),
        QuizQuestion(
            question = "What are the key physical characteristics of the Tarai region?",
            options = listOf(
                "Rocky and dry",
                "Elevated and hilly",
                "Covered with desert sand",
                "Marshy and swampy with re-emerging streams"
            ),
            correctIndex = 3,
            explanation = "The Tarai belt south of Bhabar is flat, damp, marshy, and swampy due to underground Himalayan streams resurfacing.",
            referenceTag = "CONCOR PYQ · Q.59",
            subTopic = "Indian Geography"
        ),
        QuizQuestion(
            question = "Under AMRUT 2.0, which intervention most directly supports the goal of creating water-secure cities through the circular economy of water?",
            options = listOf(
                "Diverting untreated sewage into nearby water bodies",
                "Replacing urban water supply with private tankers",
                "Expanding groundwater extraction without recharge",
                "Reusing treated wastewater for suitable purposes"
            ),
            correctIndex = 3,
            explanation = "AMRUT 2.0 promotes a circular water economy by recycling and reusing treated used water (targeting at least 20% of urban water demand) and rejuvenating urban water bodies.",
            referenceTag = "CONCOR PYQ · Q.60",
            subTopic = "Government Schemes"
        ),
        QuizQuestion(
            question = "Which of the following statements is NOT a characteristic property of bases?",
            options = listOf(
                "They feel soapy to touch",
                "They neutralise acids to form salt and water",
                "They are bitter to taste",
                "They turn blue litmus red"
            ),
            correctIndex = 3,
            explanation = "Acids turn blue litmus red; Bases turn RED litmus BLUE. Bases are bitter, soapy to touch, and neutralize acids into salt + water.",
            referenceTag = "CONCOR PYQ · Q.61",
            subTopic = "General Science (Chemistry)"
        ),
        QuizQuestion(
            question = "Which administrative official, serving under the governor, was primarily responsible for maintaining law and order in the districts (shiqs) of the Delhi Sultanate?",
            options = listOf("Shiqdar", "Amir", "Diwan", "Qazi"),
            correctIndex = 0,
            explanation = "In the Delhi Sultanate provincial hierarchy, a province (Iqta) was subdivided into Shiqs headed by a Shiqdar responsible for district law and order.",
            referenceTag = "CONCOR PYQ · Q.62",
            subTopic = "Medieval Indian History"
        ),
        QuizQuestion(
            question = "Under Article 105(1) of the Constitution of India, which statement correctly describes the scope of freedom of speech in Parliament?",
            options = listOf(
                "Members enjoy freedom of speech in Parliament, subject to constitutional provisions and House rules.",
                "Members enjoy immunity from prosecution for all offences committed during parliamentary sessions.",
                "Members enjoy unrestricted freedom to disregard parliamentary rules while expressing views.",
                "Members enjoy freedom from judicial scrutiny for all decisions taken during parliamentary debates."
            ),
            correctIndex = 0,
            explanation = "Article 105(1) explicitly states: 'Subject to the provisions of this Constitution and to the rules and standing orders regulating the procedure of Parliament, there shall be freedom of speech in Parliament.'",
            referenceTag = "CONCOR PYQ · Q.63",
            subTopic = "Indian Polity"
        ),
        QuizQuestion(
            question = "What significant conservation milestone was achieved in Rajasthan in October 2026 through the release of captive-bred Great Indian Bustards into the wild?",
            options = listOf(
                "The transition from conservation breeding to reintroduction into their natural habitat.",
                "The initiation of a nationwide programme for monitoring migratory bird populations.",
                "The relocation of endangered bird species to protected wetlands.",
                "The establishment of a new captive-breeding centre for migratory birds."
            ),
            correctIndex = 0,
            explanation = "Releasing captive-bred Great Indian Bustards (critically endangered grassland birds) in Rajasthan marked the pivotal milestone transitioning from ex-situ conservation breeding to wild habitat reintroduction.",
            referenceTag = "CONCOR PYQ · Q.64",
            subTopic = "Environment Current Affairs"
        ),
        QuizQuestion(
            question = "What is the full form of the acronym SAMPADA approved by the CCEA in 2017 (later renamed PM Kisan SAMPADA Yojana)?",
            options = listOf(
                "Scheme for Agro-Marine Processing and Development of Agro-Processing Clusters",
                "Scheme for Agro-Marine Production and Development of Agricultural Supply Chains",
                "Scheme for Agricultural Processing and Modernization of Rural Infrastructure",
                "Scheme for Agricultural Marketing and Development of Agro-Processing Clusters"
            ),
            correctIndex = 0,
            explanation = "SAMPADA stands for 'Scheme for Agro-Marine Processing and Development of Agro-Processing Clusters' under the Ministry of Food Processing Industries.",
            referenceTag = "CONCOR PYQ · Q.65",
            subTopic = "Government Schemes"
        )
    )

    val quantitativeAptitudeQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            question = "The ratio of the cost prices of articles X and Y is 7 : 9. A man earns a profit of 43% by selling X and loses 9% by selling Y. What is his overall gain or loss percentage?",
            options = listOf("Loss, 13.75%", "Gain, 13.75%", "Loss, 15.25%", "Gain, 13.25%"),
            correctIndex = 1,
            explanation = "Let CP of X = 700, Y = 900 (Total CP = 1600).\nProfit on X = 43% of 700 = +301.\nLoss on Y = 9% of 900 = −81.\nNet Gain = 301 − 81 = +220.\nGain % = (220 / 1600) × 100 = 13.75% Gain.",
            referenceTag = "CONCOR PYQ · Q.66",
            subTopic = "Profit & Loss"
        ),
        QuizQuestion(
            question = "The average age of 67 students of a class is 18 years. If the age of the teacher is also included, the average age of the whole group becomes 19 years. Find the teacher's age (in years).",
            options = listOf("85", "81", "86", "87"),
            correctIndex = 2,
            explanation = "Shortcut: Teacher brings the new average (19) plus +1 year extra for all 67 students → 19 + 67 = 86 years (or 68×19 − 67×18 = 1292 − 1206 = 86).",
            referenceTag = "CONCOR PYQ · Q.67",
            subTopic = "Averages"
        ),
        QuizQuestion(
            question = "The sum of the present ages of a grandmother and her granddaughter is 84 years. Twelve years ago, the grandmother was five times as old as her granddaughter. Find their present ages.",
            options = listOf("64 years and 20 years", "62 years and 22 years", "60 years and 24 years", "66 years and 18 years"),
            correctIndex = 1,
            explanation = "12 years ago, sum of ages = 84 − 24 = 60 years in ratio 5 : 1 (6 parts = 60 → 1 part = 10).\nSo 12 years ago they were 50 and 10 → Present ages = 62 years and 22 years.",
            referenceTag = "CONCOR PYQ · Q.68",
            subTopic = "Problems on Ages"
        ),
        QuizQuestion(
            question = "Two friends Nikhit and Vinit started a business with initial capitals of ₹8,000 and ₹52,000. At year-end, the profit was ₹52,140. Find Vinit's share of the profit (in ₹).",
            options = listOf("45138", "45238", "45288", "45188"),
            correctIndex = 3,
            explanation = "Capital ratio Nikhit : Vinit = 8,000 : 52,000 = 2 : 13 (total 15 parts).\nVinit's share = (13 / 15) × 52,140 = 13 × 3,476 = ₹45,188.",
            referenceTag = "CONCOR PYQ · Q.69",
            subTopic = "Partnership"
        ),
        QuizQuestion(
            question = "An amount of ₹20,000 is split into two parts lent at 6% p.a. and 10% p.a. simple interest respectively. If total interest earned after 3 years is ₹5,040, find the two parts.",
            options = listOf("₹9,000 and ₹11,000", "₹8,000 and ₹12,000", "₹7,500 and ₹12,500", "₹8,500 and ₹11,500"),
            correctIndex = 1,
            explanation = "Annual interest = 5040 / 3 = ₹1,680 → Effective rate = (1680 / 20000)×100 = 8.4%.\nBy Alligation: (10 − 8.4) : (8.4 − 6) = 1.6 : 2.4 = 2 : 3.\nParts = (2/5)×20,000 = ₹8,000 and ₹12,000.",
            referenceTag = "CONCOR PYQ · Q.70",
            subTopic = "Simple Interest & Alligation"
        ),
        QuizQuestion(
            question = "The difference between compound interest on a sum for 1 year at 15% p.a. compounded half-yearly and compounded annually is ₹180. Find the principal sum.",
            options = listOf("₹30,000", "₹32,000", "₹38,000", "₹35,000"),
            correctIndex = 1,
            explanation = "For 1 year, half-yearly vs annual CI difference = P × (r / 200)².\nP × (15 / 200)² = P × (3 / 40)² = P × (9 / 1600) = 180 → P = (180 × 1600) / 9 = ₹32,000.",
            referenceTag = "CONCOR PYQ · Q.71",
            subTopic = "Compound Interest"
        ),
        QuizQuestion(
            question = "If 12% of x = 108, then x is equal to:",
            options = listOf("1900", "1800", "1000", "900"),
            correctIndex = 3,
            explanation = "0.12x = 108 → x = (108 × 100) / 12 = 9 × 100 = 900.",
            referenceTag = "CONCOR PYQ · Q.72",
            subTopic = "Percentages"
        ),
        QuizQuestion(
            question = "A spherical balloon is inflated so that its radius increases from 7 cm to 14 cm. What is the exact increase in its surface area in sq cm? (Take π = 22/7)",
            options = listOf("1848 sq cm", "3080 sq cm", "1232 sq cm", "2464 sq cm"),
            correctIndex = 0,
            explanation = "Increase in sphere surface area = 4π(R² − r²) = 4 × (22/7) × (14² − 7²) = (88/7) × (196 − 49) = (88/7) × 147 = 88 × 21 = 1848 sq cm.",
            referenceTag = "CONCOR PYQ · Q.73",
            subTopic = "Mensuration"
        ),
        QuizQuestion(
            question = "A can complete a piece of work in 76 days. B is 50% less efficient than A. C is 90% more efficient than B. B and C work together for 40 days. A alone will complete the remaining work in:",
            options = listOf("18 days", "17 days", "16 days", "22 days"),
            correctIndex = 0,
            explanation = "Let A = 20 units/day → Total Work = 76 × 20 = 1520 units.\nB = 50% of 20 = 10 units/day; C = 1.9 × 10 = 19 units/day.\nIn 40 days, B + C finish (10 + 19) × 40 = 1160 units.\nRemaining = 1520 − 1160 = 360 units → A takes 360 / 20 = 18 days.",
            referenceTag = "CONCOR PYQ · Q.74",
            subTopic = "Time & Work"
        ),
        QuizQuestion(
            question = "A retailer marks an article 25% above its cost price and allows a discount of 10% on the marked price. If he makes a profit of ₹375, what is the marked price?",
            options = listOf("₹3,000", "₹3,600", "₹3,750", "₹3,500"),
            correctIndex = 2,
            explanation = "Let CP = 100 → MP = 125 → SP after 10% discount = 125 × 0.9 = 112.5.\nProfit = 12.5 units = ₹375 → 1 unit = ₹30.\nMP = 125 × 30 = ₹3,750.",
            referenceTag = "CONCOR PYQ · Q.75",
            subTopic = "Marked Price & Discount"
        ),
        QuizQuestion(
            question = "The LCM of (2³ × 8² × 12), (2² × 12² × 16), and (8³ × 12² × 16²) is:",
            options = listOf("2²⁰ × 3²", "2²² × 3²", "2²¹ × 3²", "2²¹ × 3³"),
            correctIndex = 2,
            explanation = "Express in prime powers of 2 and 3:\n• Term 1: 2³ × 2⁶ × (2² × 3) = 2¹¹ × 3¹\n• Term 2: 2² × (2⁴ × 3²) × 2⁴ = 2¹⁰ × 3²\n• Term 3: 2⁹ × (2⁴ × 3²) × 2⁸ = 2²¹ × 3²\nTake highest exponent of each prime → LCM = 2²¹ × 3².",
            referenceTag = "CONCOR PYQ · Q.76",
            subTopic = "LCM & Exponents"
        ),
        QuizQuestion(
            question = "A certain sum is invested at simple interest. Interest accumulated in 6 years is ₹4,800 more than interest in 2 years. If the total amount after 6 years is ₹19,200, what is the annual interest rate?",
            options = listOf("8%", "12%", "15%", "10%"),
            correctIndex = 3,
            explanation = "SI for (6 − 2) = 4 years = ₹4,800 → SI per year = ₹1,200 → SI for 6 years = ₹7,200.\nPrincipal = Amount − SI = 19,200 − 7,200 = ₹12,000.\nRate = (1,200 / 12,000) × 100 = 10% p.a.",
            referenceTag = "CONCOR PYQ · Q.77",
            subTopic = "Simple Interest"
        ),
        QuizQuestion(
            question = "An article is sold at a profit of 28%. If cost price is increased by ₹50 and selling price is reduced by ₹68, the profit becomes 23.2%. Find the original cost price (in ₹).",
            options = listOf("2600", "2500", "2800", "2700"),
            correctIndex = 3,
            explanation = "Let CP = x, SP = 1.28x.\nNew equation: 1.28x − 68 = 1.232(x + 50) = 1.232x + 61.6.\n0.048x = 129.6 → x = 129.6 / 0.048 = ₹2,700.",
            referenceTag = "CONCOR PYQ · Q.78",
            subTopic = "Profit & Loss"
        ),
        QuizQuestion(
            question = "In a 200 m race, A beats B by 20 m, and B beats C by 30 m. If C gets a 100 m head start in a 600 m race against A, who wins and by how many meters?",
            options = listOf("A wins by 41 m", "C wins by 41 m", "C wins by 47 m", "A wins by 47 m"),
            correctIndex = 0,
            explanation = "Speed ratios: A:B = 200:180 = 10:9; B:C = 200:170 = 20:17 → A:B:C = 200:180:153.\nIn a 600 m race, when A finishes 600 m, C runs (153/200) × 600 = 459 m.\nWith a 100 m head start, C reaches 100 + 459 = 559 m → A wins by 600 − 559 = 41 m.",
            referenceTag = "CONCOR PYQ · Q.79",
            subTopic = "Races & Relative Speed"
        ),
        QuizQuestion(
            question = "20% of a number is more than 20% of 630 by 220. The number is:",
            options = listOf("1730", "1780", "1580", "1830"),
            correctIndex = 0,
            explanation = "0.20x − 0.20(630) = 220 → 0.20(x − 630) = 220 → x − 630 = 1100 → x = 1730.",
            referenceTag = "CONCOR PYQ · Q.80",
            subTopic = "Percentages"
        )
    )

    private const val RC_PASSAGE_BRIEF =
        "[Passage Summary: Transformative ideas rarely arise by totally rejecting tradition; instead, productive scholarship occupies a balanced middle ground between unquestioning preservation and reflexive disruption, critically reinterpreting inherited frameworks to create durable innovation.]"

    val englishLanguageQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            question = "Replace the idiom with the option conveying a similar meaning:\n\"The young entrepreneur gradually understood that Rome wasn't built in a day.\"",
            options = listOf(
                "ambitious goals require time and effort",
                "you must act immediately to succeed",
                "it is difficult to visit ancient monuments quickly",
                "large cities take a long time to construct"
            ),
            correctIndex = 0,
            explanation = "'Rome wasn't built in a day' means great achievements or ambitious goals require patience, sustained effort, and time.",
            referenceTag = "CONCOR PYQ · Q.81",
            subTopic = "Idioms & Phrases"
        ),
        QuizQuestion(
            question = "Fill in the blank with the most appropriate conjunction:\n\"You cannot enter the laboratory ______ you wear protective equipment.\"",
            options = listOf("because", "although", "until", "unless"),
            correctIndex = 3,
            explanation = "'Unless' means 'except on the condition that' and fits conditional restrictions ('cannot enter unless you wear...').",
            referenceTag = "CONCOR PYQ · Q.82",
            subTopic = "Grammar & Conjunctions"
        ),
        QuizQuestion(
            question = "Choose the word whose meaning is most OPPOSITE to the word 'interesting' in:\n\"The lecture was so interesting that no one left the hall.\"",
            options = listOf("Boring", "Engaging", "Intriguing", "Informative"),
            correctIndex = 0,
            explanation = "Watch out for the word 'OPPOSITE' (antonym)! 'Engaging' and 'Intriguing' are synonyms; 'Boring' is the antonym of 'interesting'.",
            referenceTag = "CONCOR PYQ · Q.83",
            subTopic = "Antonyms (Careful Reading Trap)"
        ),
        QuizQuestion(
            question = "Select the correct one-word substitute for the phrase 'person who designs and builds bridges and other large structures':",
            options = listOf("mason", "engineer", "surveyor", "blacksmith"),
            correctIndex = 1,
            explanation = "A civil/structural engineer designs and builds bridges, roads, and large infrastructure structures.",
            referenceTag = "CONCOR PYQ · Q.84",
            subTopic = "One-Word Substitution"
        ),
        QuizQuestion(
            question = "Rearrange segments P, Q, R, S after fixed segment (1) to form a coherent sentence:\n1. If an opinion\nP: that is a sign that you are subconsciously aware of\nQ: makes you angry\nR: having no good reason for thinking as you do\nS: contrary to your own",
            options = listOf("SQRP", "SRQP", "PRSQ", "SQPR"),
            correctIndex = 3,
            explanation = "Bertrand Russell's famous line: 'If an opinion [S: contrary to your own] [Q: makes you angry], [P: that is a sign that you are subconsciously aware of] [R: having no good reason for thinking as you do].' → SQPR.",
            referenceTag = "CONCOR PYQ · Q.85",
            subTopic = "Para-Jumbles"
        ),
        QuizQuestion(
            question = "Choose the most suitable option to complete the sentence:\n\"___ you call me, I will send you the documents.\"",
            options = listOf("Because", "If", "Though", "Whereas"),
            correctIndex = 1,
            explanation = "Type-1 conditional structure: 'If + simple present (you call me), will + base verb (I will send...)'.",
            referenceTag = "CONCOR PYQ · Q.86",
            subTopic = "Conditionals"
        ),
        QuizQuestion(
            question = "Choose the one-word substitute for 'a person who studies ancient cultures through their physical remains':",
            options = listOf("archaeologist", "geologist", "historian", "anthropologist"),
            correctIndex = 0,
            explanation = "An archaeologist studies past human societies and ancient cultures by excavating and analyzing physical remains and artifacts.",
            referenceTag = "CONCOR PYQ · Q.87",
            subTopic = "One-Word Substitution"
        ),
        QuizQuestion(
            question = "$RC_PASSAGE_BRIEF\n\nWhich inference is most strongly supported by the passage on innovation and tradition?",
            options = listOf(
                "Original ideas emerge only after established traditions are completely discarded.",
                "Respect for tradition inevitably suppresses intellectual creativity.",
                "Profound innovation is more likely when existing knowledge is critically reinterpreted.",
                "Institutional support alone guarantees sustained scholarly innovation."
            ),
            correctIndex = 2,
            explanation = "The passage argues that transformative ideas stem from sophisticated, critical reinterpretation of inherited knowledge rather than wholesale abandonment or passive acceptance.",
            referenceTag = "CONCOR PYQ · Q.88",
            subTopic = "Reading Comprehension"
        ),
        QuizQuestion(
            question = "$RC_PASSAGE_BRIEF\n\nThe tone of the passage on innovation and tradition is best described as:",
            options = listOf(
                "Analytical and thoughtful",
                "Humorous and satirical",
                "Emotional and nostalgic",
                "Persuasive and promotional"
            ),
            correctIndex = 0,
            explanation = "The author weighs both extremes (excessive reverence vs. impulsive novelty) in a measured, scholarly, analytical, and thoughtful tone.",
            referenceTag = "CONCOR PYQ · Q.89",
            subTopic = "Reading Comprehension (Tone)"
        ),
        QuizQuestion(
            question = "$RC_PASSAGE_BRIEF\n\nWhich of the following is the most appropriate title for the passage?",
            options = listOf(
                "Innovation Through the Critical Reinterpretation of Tradition",
                "Why Originality Requires the Rejection of All Preceding Ideas",
                "The Decline of Traditional Knowledge in Modern Scholarship",
                "The Superiority of Novel Thinking over Historical Understanding"
            ),
            correctIndex = 0,
            explanation = "The central thesis is that durable innovation arises through balanced, critical reinterpretation of existing tradition.",
            referenceTag = "CONCOR PYQ · Q.90",
            subTopic = "Reading Comprehension (Title)"
        )
    )

    val reasoningQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            question = "Which numbers should replace the two '?' marks to complete the series?\n13, 17, 14, 37, 18, 77, 27, ?, ?",
            options = listOf("153; 43", "156; 41", "160; 41", "157; 43"),
            correctIndex = 3,
            explanation = "Two alternating series:\n• Even positions: 17 → 37 (+20) → 77 (+40) → 77 + 80 = 157.\n• Odd positions: 13 → 14 (+1²) → 18 (+2²) → 27 (+3²) → 27 + 4² = 43.\nAnswer: 157; 43.",
            referenceTag = "CONCOR PYQ · Q.91",
            subTopic = "Number Series"
        ),
        QuizQuestion(
            question = "Row 1 (E, F, G, H) faces South; Row 2 (J, K, L, M) faces North, each facing one person across. F sits third to the left of E. The one facing E neighbours K. The one facing J neighbours F. G sits to the immediate left of the person facing M. Who sit at the extreme ends of Row 1?",
            options = listOf("F, G", "E, F", "E, H", "H, G"),
            correctIndex = 1,
            explanation = "With only 4 seats in Row 1 (facing South, so their left is our right), 'F sits 3rd to the left of E' immediately locks E at seat 1 and F at seat 4 (extreme ends: E, F). Full arrangement: Row 1 [E, G, H, F] facing Row 2 [M, K, J, L].",
            referenceTag = "CONCOR PYQ · Q.92",
            subTopic = "Parallel Row Seating"
        ),
        QuizQuestion(
            question = "Find '?' if '×' and '+' are interchanged and '−' and '÷' are interchanged:\n48 × 54 − 9 + 19 ÷ 17 + 12 − 6 = ?",
            options = listOf("124", "125", "128", "127"),
            correctIndex = 2,
            explanation = "After swapping operators: 48 + 54 ÷ 9 × 19 − 17 × 12 ÷ 6.\nApply BODMAS: 48 + (6 × 19) − (17 × 2) = 48 + 114 − 34 = 128.",
            referenceTag = "CONCOR PYQ · Q.93",
            subTopic = "Mathematical Operations"
        ),
        QuizQuestion(
            question = "Series: (Left) G C & A 9 T % 7 D 4 @ 6 K & 2 R Y # 3 U 5 E * S (Right)\nIf all prime numbers and vowels are dropped, which element will be 7th from the right?",
            options = listOf("4", "&", "K", "T"),
            correctIndex = 2,
            explanation = "Drop primes (2, 3, 5, 7) and vowels (A, E, U). From the right end, surviving elements are: 1:S, 2:*, 3:#, 4:Y, 5:R, 6:&, 7:K → Answer is K.",
            referenceTag = "CONCOR PYQ · Q.94",
            subTopic = "Alphanumeric Series"
        ),
        QuizQuestion(
            question = "P, M, R, S, T, U, V have matches Mon–Sun. P is on Thursday. One person is between P and U. R is immediately before U, but NOT on Monday. Two people are between R and T. V is before S and after M. How many people have a match before T?",
            options = listOf("One", "Three", "Two", "None"),
            correctIndex = 0,
            explanation = "P=Thu. U must be Tue or Sat; if U=Tue then R=Mon (forbidden!), so U=Sat and R=Fri. Two people between R(Fri) and T → T=Tue. Order: Mon=M, Tue=T, Wed=V, Thu=P, Fri=R, Sat=U, Sun=S. People before T = One (M).",
            referenceTag = "CONCOR PYQ · Q.95",
            subTopic = "Day-Based Scheduling Puzzle"
        ),
        QuizQuestion(
            question = "Given five 3-digit numbers: 135, 745, 715, 153, 483.\nWhat is the remainder when the cube of the 3rd digit of the highest number is divided by the 3rd digit of the second lowest number?",
            options = listOf("3", "4", "0", "2"),
            correctIndex = 3,
            explanation = "Highest number = 745 → 3rd digit = 5 → 5³ = 125.\nSorted ascending: 135, 153, 483, 715, 745 → Second lowest = 153 → 3rd digit = 3.\n125 ÷ 3 = 41 remainder 2.",
            referenceTag = "CONCOR PYQ · Q.96",
            subTopic = "Number Operations"
        ),
        QuizQuestion(
            question = "Code table: 7=Z, @=F, 9=A, €=C, 3=J, $=L, &=E, 5=K, %=Q, #=D, 2=P, +=R, 4=B, 8=U, 6=S.\nRules: (i) 1st symbol & last number → swap their codes; (ii) 1st even number & last its factor → code both as ©; (iii) 2nd & 3rd both perfect squares → 3rd takes 2nd's code.\nFind the code for: 4 @ € 8 + 2",
            options = listOf("BCFURP", "©FCUR©", "BFCURP", "©FCURP"),
            correctIndex = 1,
            explanation = "First element = 4 (even) and last element = 2 (a factor of 4) → Condition (ii) applies, coding both 4 and 2 as ©. Middle codes: @=F, €=C, 8=U, +=R → ©FCUR©.",
            referenceTag = "CONCOR PYQ · Q.97",
            subTopic = "Conditional Coding"
        ),
        QuizQuestion(
            question = "CF 12 is related to JM 22, and HK 15 is related to OR 28. Following the same logic, DG 14 is related to:",
            options = listOf("KN 26", "MN 32", "KM 28", "LN 32"),
            correctIndex = 0,
            explanation = "Letters shift +7 each: C(+7)=J, F(+7)=M; H(+7)=O, K(+7)=R → D(+7)=K, G(+7)=N.\nNumber rule: (n × 2) − 2 → 12×2−2=22; 15×2−2=28 → 14×2−2 = 26 → KN 26.",
            referenceTag = "CONCOR PYQ · Q.98",
            subTopic = "Letter-Number Analogy"
        ),
        QuizQuestion(
            question = "If A+B = A is husband of B; A−B = A is father of B; A÷B = A is mother of B; A×B = A is wife of B; A#B = A is sister of B.\nHow is K related to T in 'K × M − L + F ÷ Q # T'?",
            options = listOf("Mother's mother", "Father's sister", "Mother's sister", "Father's mother"),
            correctIndex = 3,
            explanation = "K is wife of M; M is father of L → K is mother of L. L is husband of F; F is mother of Q; Q is sister of T → L is T's father. Therefore, K is T's Father's mother.",
            referenceTag = "CONCOR PYQ · Q.99",
            subTopic = "Coded Blood Relations"
        ),
        QuizQuestion(
            question = "11 is related to 143, and 19 is related to 399 (whole-number operations only). Following the same logic, 24 is related to:",
            options = listOf("604", "628", "614", "624"),
            correctIndex = 3,
            explanation = "Pattern is n × (n + 2): 11 × 13 = 143; 19 × 21 = 399 → 24 × 26 = 624.",
            referenceTag = "CONCOR PYQ · Q.100",
            subTopic = "Number Analogy"
        )
    )
}

object ConcorPyqCatalog {

    val all100Questions: List<QuizQuestion> by lazy {
        ConcorPyqProfessionalBank.professionalKnowledgeQuestions +
            ConcorPyqAptitudeBank.generalKnowledgeQuestions +
            ConcorPyqAptitudeBank.quantitativeAptitudeQuestions +
            ConcorPyqAptitudeBank.englishLanguageQuestions +
            ConcorPyqAptitudeBank.reasoningQuestions
    }

    val pyqFlashcards: List<CoreHrFlashcardItem>
        get() = ConcorPyqProfessionalBank.pyqFlashcards

    fun questionsForSection(section: ConcorPyqSection): List<QuizQuestion> = when (section) {
        ConcorPyqSection.FULL_PAPER -> all100Questions
        ConcorPyqSection.PROFESSIONAL_KNOWLEDGE -> ConcorPyqProfessionalBank.professionalKnowledgeQuestions
        ConcorPyqSection.GENERAL_KNOWLEDGE -> ConcorPyqAptitudeBank.generalKnowledgeQuestions
        ConcorPyqSection.QUANTITATIVE_APTITUDE -> ConcorPyqAptitudeBank.quantitativeAptitudeQuestions
        ConcorPyqSection.ENGLISH_LANGUAGE -> ConcorPyqAptitudeBank.englishLanguageQuestions
        ConcorPyqSection.REASONING -> ConcorPyqAptitudeBank.reasoningQuestions
    }
}
