package com.example.data.curriculum

import com.example.data.model.AdminSyllabusChapter
import com.example.data.model.LessonVisualType
import com.example.data.model.NcertChapter
import com.example.data.model.NcertSubject
import com.example.data.model.NcertTopic
import com.example.data.model.SocialScienceDiscipline
import com.example.data.model.VideoLesson

object NcertCurriculumRepository {

    fun getMergedChapters(
        classLevel: Int,
        adminUpdates: List<AdminSyllabusChapter>
    ): List<NcertChapter> {
        val base = if (classLevel == 9) NcertClass9Data.chapters else NcertClass10Data.chapters
        val adminConverted = adminUpdates
            .filter { it.classLevel == classLevel && it.latestNcert }
            .map { admin ->
                val subj = NcertSubject.entries.firstOrNull {
                    it.displayName.equals(admin.subject, ignoreCase = true)
                } ?: NcertSubject.SCIENCE
                val disc = SocialScienceDiscipline.entries.firstOrNull {
                    it.displayName.equals(admin.subDiscipline, ignoreCase = true)
                } ?: SocialScienceDiscipline.NONE
                NcertChapter(
                    id = admin.id,
                    classLevel = admin.classLevel,
                    subject = subj,
                    discipline = disc,
                    chapterNumber = admin.chapterNumber,
                    title = admin.title,
                    introduction = admin.introduction,
                    topics = listOf(
                        NcertTopic(
                            title = "Updated NCERT Syllabus Overview",
                            subtopics = listOf("Admin Verified Edition"),
                            explanation = admin.topicsSummary.ifBlank { admin.introduction },
                            example = admin.revisionNotes
                        )
                    ),
                    importantDefinitions = admin.importantDefinitions,
                    importantFormulas = admin.importantFormulas,
                    solvedExamples = emptyList(),
                    ncertSolutions = emptyList(),
                    importantQuestions = listOf("Summarize key points from ${admin.title}."),
                    revisionNotes = admin.revisionNotes,
                    practiceQuestions = listOf("Solve practice questions on ${admin.title} with Study AI Teacher."),
                    isAdminUpdated = true
                )
            }

        val mergedMap = LinkedHashMap<String, NcertChapter>()
        base.forEach { mergedMap[it.id] = it }
        adminConverted.forEach { mergedMap[it.id] = it }
        return mergedMap.values.sortedWith(
            compareBy({ it.subject.ordinal }, { it.discipline.ordinal }, { it.chapterNumber })
        )
    }

    fun getVideoLessons(classLevel: Int): List<VideoLesson> {
        return if (classLevel == 9) class9Videos else class10Videos
    }

    private val class9Videos = listOf(
        VideoLesson(
            id = "v9_math_coord",
            chapterId = "c9_math_3",
            classLevel = 9,
            subject = NcertSubject.MATHEMATICS,
            title = "Cartesian Plane & Four Quadrants",
            durationLabel = "3m 20s",
            visualType = LessonVisualType.COORDINATE_GEOMETRY,
            keyFormula = "P(x, y): Abscissa x, Ordinate y",
            stepsEn = listOf(
                "Draw two perpendicular axes meeting at the Origin (0, 0).",
                "The horizontal X-axis measures abscissa; the vertical Y-axis measures ordinate.",
                "Quadrant I has (+, +), Quadrant II has (-, +), Quadrant III has (-, -), and Quadrant IV has (+, -).",
                "Every point on the x-axis has y = 0, and every point on the y-axis has x = 0."
            ),
            stepsHi = listOf(
                "मूल बिंदु (0, 0) पर मिलने वाली दो लंबवत अक्ष रेखाएँ खींचें।",
                "क्षैतिज X-अक्ष भुज (abscissa) और ऊर्ध्वाधर Y-अक्ष कोटि (ordinate) दर्शाता है।",
                "प्रथम चतुर्थांश (+, +), द्वितीय (-, +), तृतीय (-, -) और चतुर्थ (+, -) होता है।",
                "X-अक्ष पर हर बिंदु का y = 0 और Y-अक्ष पर हर बिंदु का x = 0 होता है।"
            )
        ),
        VideoLesson(
            id = "v9_sci_atom",
            chapterId = "c9_sci_4",
            classLevel = 9,
            subject = NcertSubject.SCIENCE,
            title = "Bohr's Atomic Shells & 2n² Rule",
            durationLabel = "4m 10s",
            visualType = LessonVisualType.ATOMIC_STRUCTURE,
            keyFormula = "Max Electrons in Shell n = 2n²",
            stepsEn = listOf(
                "At the centre lies the dense positive nucleus containing protons and neutrons.",
                "Electrons revolve in discrete energy shells labelled K (n=1), L (n=2), M (n=3).",
                "Using 2n², K holds up to 2 electrons, L holds 8, and M holds 18.",
                "Valency depends on outermost valence electrons aiming for a stable octet."
            ),
            stepsHi = listOf(
                "परमाणु के केंद्र में धनावेशित नाभिक होता है जिसमें प्रोटॉन और न्यूट्रॉन रहते हैं।",
                "इलेक्ट्रॉन निश्चित ऊर्जा कक्षाओं K (n=1), L (n=2), M (n=3) में चक्कर लगाते हैं।",
                "2n² नियम से K में अधिकतम 2, L में 8 और M में 18 इलेक्ट्रॉन आ सकते हैं।",
                "संयोजकता बाहरी कक्षा के इलेक्ट्रॉनों द्वारा अष्टक पूरा करने पर निर्भर करती है।"
            )
        ),
        VideoLesson(
            id = "v9_sst_dem",
            chapterId = "c9_sst_pol_1",
            classLevel = 9,
            subject = NcertSubject.SOCIAL_SCIENCE,
            title = "Four Pillars of True Democracy",
            durationLabel = "3m 45s",
            visualType = LessonVisualType.DEMOCRACY_TIMELINE,
            keyFormula = "Elected Leaders + Fair Elections + Equal Vote + Rule of Law",
            stepsEn = listOf(
                "First, final decision-making power must rest with leaders elected by the people.",
                "Second, elections must offer a fair choice with real possibility of losing power.",
                "Third, Universal Adult Franchise ensures one person, one vote, one value.",
                "Fourth, elected governments must govern within constitutional limits and citizen rights."
            ),
            stepsHi = listOf(
                "पहला, अंतिम निर्णय लेने की शक्ति जनता द्वारा चुने गए प्रतिनिधियों के पास होनी चाहिए।",
                "दूसरा, चुनाव स्वतंत्र और निष्पक्ष हों जहाँ सत्ताधारी दल भी हार सके।",
                "तीसरा, सार्वभौमिक वयस्क मताधिकार में एक व्यक्ति, एक वोट, एक मोल हो।",
                "चौथा, सरकार संविधान और नागरिकों के मौलिक अधिकारों के दायरे में कार्य करे।"
            )
        )
    )

    private val class10Videos = listOf(
        VideoLesson(
            id = "v10_math_quad",
            chapterId = "c10_math_4",
            classLevel = 10,
            subject = NcertSubject.MATHEMATICS,
            title = "Quadratic Parabola & Discriminant Roots",
            durationLabel = "4m 15s",
            visualType = LessonVisualType.QUADRATIC_PARABOLA,
            keyFormula = "D = b² - 4ac | x = [-b ± √D] / 2a",
            stepsEn = listOf(
                "A quadratic equation y = ax² + bx + c graphs as a smooth U-shaped parabola.",
                "Its real roots are the exact points where the curve crosses the X-axis.",
                "When Discriminant D > 0, the parabola cuts the X-axis at two distinct points.",
                "When D = 0 it touches at one point, and when D < 0 it never meets the X-axis."
            ),
            stepsHi = listOf(
                "द्विघात समीकरण y = ax² + bx + c का ग्राफ एक परवलय (Parabola) होता है।",
                "इसके वास्तविक मूल वे बिंदु हैं जहाँ वक्र X-अक्ष को काटता है।",
                "जब विविक्तकर D > 0 होता है, तो परवलय X-अक्ष को दो अलग बिंदुओं पर काटता है।",
                "जब D = 0 हो तो एक बिंदु पर स्पर्श करता है, और D < 0 पर X-अक्ष को नहीं छूता।"
            )
        ),
        VideoLesson(
            id = "v10_math_trig",
            chapterId = "c10_math_8",
            classLevel = 10,
            subject = NcertSubject.MATHEMATICS,
            title = "Right Triangle Trigonometry & Identities",
            durationLabel = "4m 30s",
            visualType = LessonVisualType.TRIGONOMETRY_TRIANGLE,
            keyFormula = "sin²θ + cos²θ = 1 | tanθ = Opposite / Adjacent",
            stepsEn = listOf(
                "In a right triangle with angle θ, identify Hypotenuse, Opposite, and Adjacent sides.",
                "sinθ is Opposite/Hypotenuse, cosθ is Adjacent/Hypotenuse, and tanθ is Opposite/Adjacent.",
                "By Pythagoras theorem, Opp² + Adj² = Hyp², dividing by Hyp² proves sin²θ + cos²θ = 1.",
                "These ratios let us find tower heights and distances without climbing them!"
            ),
            stepsHi = listOf(
                "कोण θ वाले समकोण त्रिभुज में कर्ण, लंब और आधार भुजाओं को पहचानें।",
                "sinθ = लंब/कर्ण, cosθ = आधार/कर्ण तथा tanθ = लंब/आधार होता है।",
                "पाइथागोरस प्रमेय से लंब² + आधार² = कर्ण²; दोनों ओर कर्ण² से भाग देने पर sin²θ + cos²θ = 1 सिद्ध होता है।",
                "इन अनुपातों से हम ऊँचे टावरों की ऊँचाई और दूरी आसानी से ज्ञात कर सकते हैं।"
            )
        ),
        VideoLesson(
            id = "v10_sci_light",
            chapterId = "c10_sci_9",
            classLevel = 10,
            subject = NcertSubject.SCIENCE,
            title = "Concave Mirror Ray Diagram & Focus",
            durationLabel = "3m 55s",
            visualType = LessonVisualType.LIGHT_REFLECTION,
            keyFormula = "1/f = 1/v + 1/u | m = -v/u",
            stepsEn = listOf(
                "Parallel rays hitting a concave mirror reflect and converge at Principal Focus F.",
                "A ray passing through Centre of Curvature C retraces its exact path back.",
                "Place the object beyond C to get a real, inverted, diminished image between F and C.",
                "Move the object between Pole P and F to form an enlarged virtual erect image—used by dentists!"
            ),
            stepsHi = listOf(
                "अवतल दर्पण पर मुख्य अक्ष के समानांतर आने वाली किरणें परावर्वर्तित होकर फोकस F पर मिलती हैं।",
                "वक्रता केंद्र C से गुजरने वाली किरण अपने ही मार्ग पर वापस लौट आती है।",
                "जब वस्तु C से परे हो, तो प्रतिबिंब F और C के बीच वास्तविक, उल्टा व छोटा बनता है।",
                "वस्तु को P और F के बीच रखने पर बड़ा, आभासी और सीधा प्रतिबिंब बनता है—जिसे दंत चिकित्सक उपयोग करते हैं।"
            )
        ),
        VideoLesson(
            id = "v10_sci_ohm",
            chapterId = "c10_sci_11",
            classLevel = 10,
            subject = NcertSubject.SCIENCE,
            title = "Ohm's Law & Series vs Parallel Circuits",
            durationLabel = "4m 05s",
            visualType = LessonVisualType.CIRCUIT_OHM,
            keyFormula = "V = IR | H = I²Rt",
            stepsEn = listOf(
                "At constant temperature, potential difference V is directly proportional to current I: V = IR.",
                "In a series circuit, current stays identical through every resistor and R_total = R₁ + R₂.",
                "In a parallel circuit, voltage stays identical across branches and total resistance drops!",
                "Homes use parallel wiring so every bulb and fan gets full 220V independently."
            ),
            stepsHi = listOf(
                "स्थिर ताप पर चालक के सिरों का विभवांतर V, विद्युत धारा I के समानुपाती होता है: V = IR।",
                "श्रेणीक्रम (Series) में धारा समान रहती है और कुल प्रतिरोध R = R₁ + R₂ होता है।",
                "समांतरक्रम (Parallel) में वोल्टेज समान रहता है और कुल प्रतिरोध कम हो जाता है।",
                "घरों में समांतर क्रम लगाते हैं ताकि हर उपकरण को पूरा 220V और अलग स्विच मिले।"
            )
        ),
        VideoLesson(
            id = "v10_sci_chem",
            chapterId = "c10_sci_1",
            classLevel = 10,
            subject = NcertSubject.SCIENCE,
            title = "Balancing Equations & Redox Reactions",
            durationLabel = "3m 40s",
            visualType = LessonVisualType.CHEMICAL_REACTION,
            keyFormula = "CuO + H₂ —Heat→ Cu + H₂O (Redox)",
            stepsEn = listOf(
                "Conservation of Mass requires equal numbers of each atom on both sides of the arrow.",
                "Never change subscripts like H₂O; only adjust stoichiometric coefficients in front.",
                "In CuO + H₂ → Cu + H₂O, hydrogen gains oxygen (Oxidation).",
                "At the same time, copper oxide loses oxygen (Reduction), forming a simultaneous Redox reaction."
            ),
            stepsHi = listOf(
                "द्रव्यमान संरक्षण के नियम से तीर के दोनों ओर प्रत्येक तत्व के परमाणु बराबर होने चाहिए।",
                "रासायनिक सूत्र (जैसे H₂O) कभी न बदलें; केवल आगे के गुणांक समायोजित करें।",
                "CuO + H₂ → Cu + H₂O में हाइड्रोजन ऑक्सीजन पाता है (उपचयन/ऑक्सीकरण)।",
                "साथ ही कॉपर ऑक्साइड ऑक्सीजन खोता है (अपचयन), जिससे यह रेडॉक्स अभिक्रिया बनती है।"
            )
        )
    )
}
