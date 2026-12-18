package com.example.data.curriculum

import com.example.data.model.NcertChapter
import com.example.data.model.NcertExerciseQa
import com.example.data.model.NcertSubject
import com.example.data.model.NcertTopic
import com.example.data.model.SocialScienceDiscipline

object NcertClass10Data {

    private fun quickChapter(
        id: String,
        subject: NcertSubject,
        discipline: SocialScienceDiscipline = SocialScienceDiscipline.NONE,
        num: Int,
        title: String,
        intro: String,
        topicTitle: String,
        subtopics: List<String>,
        explanation: String,
        example: String,
        definitions: List<String>,
        formulas: List<String>,
        ncertQ: String,
        ncertSol: String,
        importantQs: List<String>,
        revision: String,
        practiceQs: List<String>
    ) = NcertChapter(
        id = id,
        classLevel = 10,
        subject = subject,
        discipline = discipline,
        chapterNumber = num,
        title = title,
        introduction = intro,
        topics = listOf(
            NcertTopic(
                title = topicTitle,
                subtopics = subtopics,
                explanation = explanation,
                example = example
            )
        ),
        importantDefinitions = definitions,
        importantFormulas = formulas,
        solvedExamples = listOf(NcertExerciseQa(ncertQ, ncertSol)),
        ncertSolutions = listOf(NcertExerciseQa(ncertQ, ncertSol)),
        importantQuestions = importantQs,
        revisionNotes = revision,
        practiceQuestions = practiceQs
    )

    val chapters: List<NcertChapter> = listOf(
        // ==================== MATHEMATICS (CLASS 10 - 14 LATEST RATIONALIZED CHAPTERS) ====================
        NcertChapter(
            id = "c10_math_1",
            classLevel = 10,
            subject = NcertSubject.MATHEMATICS,
            chapterNumber = 1,
            title = "Real Numbers",
            introduction = "Focuses on the Fundamental Theorem of Arithmetic (unique prime factorisation) and proving irrationality of √2, √3, √5 (Euclid's division lemma is rationalized).",
            topics = listOf(
                NcertTopic(
                    title = "Fundamental Theorem of Arithmetic",
                    subtopics = listOf("Unique prime factorisation", "HCF & LCM via prime factors", "Checking if 6^n ends with 0"),
                    explanation = "Every composite number can be expressed uniquely as a product of primes apart from the order of factors. For any two positive integers a and b, HCF(a,b) × LCM(a,b) = a × b.",
                    example = "HCF(26, 91) = 13; LCM(26, 91) = (26 × 91) / 13 = 182."
                ),
                NcertTopic(
                    title = "Revisiting Irrational Numbers",
                    subtopics = listOf("Theorem: p divides a² ⇒ p divides a", "Proof by contradiction for √2, √3, √5"),
                    explanation = "Assume √p = a/b with coprime a, b. Squaring shows p divides a and b, contradicting coprimality.",
                    example = "Prove 3 + 2√5 is irrational: if it equals r (rational), then √5 = (r - 3)/2 would be rational, contradiction."
                )
            ),
            importantDefinitions = listOf(
                "Fundamental Theorem of Arithmetic: Every composite number factors uniquely into primes.",
                "Coprime Numbers: Two integers whose HCF is 1."
            ),
            importantFormulas = listOf(
                "HCF(a, b) × LCM(a, b) = a × b (valid for 2 integers)",
                "If prime p divides a², then p divides a"
            ),
            solvedExamples = listOf(
                NcertExerciseQa(
                    "Find HCF and LCM of 6, 72 and 120 using prime factorisation.",
                    "6 = 2¹ × 3¹\n72 = 2³ × 3²\n120 = 2³ × 3¹ × 5¹\nHCF = 2¹ × 3¹ = 6\nLCM = 2³ × 3² × 5¹ = 360."
                )
            ),
            ncertSolutions = listOf(
                NcertExerciseQa(
                    "Ex 1.1 Q5: Check whether 6^n can end with the digit 0 for any natural number n.",
                    "For 6^n to end with 0, it must be divisible by 5 (prime factors 2 and 5). Since 6^n = (2 × 3)^n contains only primes 2 and 3, by uniqueness of FTA it never contains 5, so it cannot end with 0."
                ),
                NcertExerciseQa(
                    "Ex 1.2 Q1: Prove that √5 is irrational.",
                    "Suppose √5 = a/b (coprime, b ≠ 0). Then 5b² = a², so 5 divides a² ⇒ 5 divides a. Let a = 5c ⇒ 5b² = 25c² ⇒ b² = 5c², so 5 divides b. Thus a and b share factor 5, contradicting coprimality. Hence √5 is irrational."
                )
            ),
            importantQuestions = listOf(
                "Prove that 5 - √3 is irrational.",
                "Given HCF(306, 657) = 9, find LCM(306, 657)."
            ),
            revisionNotes = "Note that HCF(a,b,c) × LCM(a,b,c) ≠ a × b × c for three numbers.",
            practiceQuestions = listOf(
                "Explain why 7 × 11 × 13 + 13 is a composite number.",
                "Find the largest number that divides 70 and 125 leaving remainders 5 and 8."
            )
        ),
        NcertChapter(
            id = "c10_math_2",
            classLevel = 10,
            subject = NcertSubject.MATHEMATICS,
            chapterNumber = 2,
            title = "Polynomials",
            introduction = "Relates zeroes of a polynomial to its graph (x-intercepts) and establishes sum & product of zeroes for quadratic polynomials.",
            topics = listOf(
                NcertTopic(
                    title = "Zeroes & Coefficients Relationship",
                    subtopics = listOf("Geometrical meaning of zeroes", "Sum α + β = -b/a", "Product αβ = c/a"),
                    explanation = "For quadratic p(x) = ax² + bx + c (a ≠ 0) with zeroes α and β, α + β = -b/a and αβ = c/a. Polynomial is k[x² - (α+β)x + αβ].",
                    example = "If α + β = 1/4 and αβ = -1, polynomial is 4x² - x - 4."
                )
            ),
            importantDefinitions = listOf("Zeroes: x-coordinates where the graph y = p(x) intersects the x-axis."),
            importantFormulas = listOf(
                "α + β = -b/a",
                "αβ = c/a",
                "p(x) = k[x² - (Sum)x + Product]"
            ),
            solvedExamples = listOf(
                NcertExerciseQa(
                    "Find zeroes of x² - 2x - 8 and verify relationship with coefficients.",
                    "x² - 4x + 2x - 8 = (x - 4)(x + 2) ⇒ zeroes are 4 and -2.\nSum = 4 + (-2) = 2 = -(-2)/1.\nProduct = 4 × (-2) = -8 = -8/1."
                )
            ),
            ncertSolutions = listOf(
                NcertExerciseQa(
                    "Ex 2.2 Q1(v): Find zeroes of t² - 15 and verify.",
                    "t² - 15 = (t - √15)(t + √15) ⇒ t = √15, -√15.\nSum = 0 = -0/1; Product = -15 = -15/1."
                )
            ),
            importantQuestions = listOf("If α, β are zeroes of 2x² + 5x + k with α² + β² + αβ = 21/4, find k."),
            revisionNotes = "Division algorithm for polynomials is rationalized; focus on quadratic zeroes & graphs.",
            practiceQuestions = listOf("Find a quadratic polynomial whose zeroes are 3 + √2 and 3 - √2.")
        ),
        quickChapter("c10_math_3", NcertSubject.MATHEMATICS, num = 3, title = "Pair of Linear Equations in Two Variables",
            intro = "Solves pairs of linear equations graphically and algebraically (Substitution & Elimination) and analyses consistency.",
            topicTitle = "Graphical & Algebraic Methods", subtopics = listOf("Intersecting/Parallel/Coincident lines", "Substitution", "Elimination"),
            explanation = "a₁/a₂ ≠ b₁/b₂ → unique solution; a₁/a₂ = b₁/b₂ ≠ c₁/c₂ → parallel (no solution); a₁/a₂ = b₁/b₂ = c₁/c₂ → infinitely many solutions.",
            example = "Solve x + y = 14 and x - y = 4: adding gives 2x = 18 ⇒ x = 9, y = 5.",
            definitions = listOf("Consistent Pair: Has at least one solution.", "Inconsistent Pair: Parallel lines, zero solutions."),
            formulas = listOf("Unique: a₁/a₂ ≠ b₁/b₂", "Parallel: a₁/a₂ = b₁/b₂ ≠ c₁/c₂", "Coincident: a₁/a₂ = b₁/b₂ = c₁/c₂"),
            ncertQ = "Five years ago, Nuri was thrice as old as Sonu. Ten years later, Nuri will be twice as old as Sonu. Find their present ages.",
            ncertSol = "Let Nuri = x, Sonu = y.\nx - 5 = 3(y - 5) ⇒ x - 3y = -10.\nx + 10 = 2(y + 10) ⇒ x - 2y = 10.\nSubtracting: y = 20, so x = 50. Nuri is 50, Sonu is 20.",
            importantQs = listOf("For what value of k does kx + 3y - (k - 3) = 0 and 12x + ky - k = 0 have infinite solutions?"),
            revision = "Cross-multiplication method has been rationalized from NCERT; master Substitution & Elimination.",
            practiceQs = listOf("Solve 2x + 3y = 11 and 2x - 4y = -24, hence find m for y = mx + 3.")
        ),
        NcertChapter(
            id = "c10_math_4",
            classLevel = 10,
            subject = NcertSubject.MATHEMATICS,
            chapterNumber = 4,
            title = "Quadratic Equations",
            introduction = "Solves ax² + bx + c = 0 by factorisation and quadratic formula, and analyses nature of roots via Discriminant D = b² - 4ac.",
            topics = listOf(
                NcertTopic(
                    title = "Quadratic Formula & Nature of Roots",
                    subtopics = listOf("Factorisation", "Quadratic Formula", "Discriminant D = b² - 4ac"),
                    explanation = "D > 0 gives two distinct real roots; D = 0 gives two equal real roots; D < 0 gives no real roots.",
                    example = "For 2x² - 4x + 3 = 0: D = (-4)² - 4(2)(3) = 16 - 24 = -8 < 0 ⇒ No real roots."
                )
            ),
            importantDefinitions = listOf("Discriminant (D): b² - 4ac determines the nature of roots."),
            importantFormulas = listOf(
                "x = [-b ± √(b² - 4ac)] / 2a",
                "D = b² - 4ac",
                "D > 0: 2 distinct real roots | D = 0: 2 equal real roots | D < 0: No real roots"
            ),
            solvedExamples = listOf(
                NcertExerciseQa(
                    "Find k so that 2x² + kx + 3 = 0 has two equal real roots.",
                    "For equal roots, D = 0 ⇒ k² - 4(2)(3) = 0 ⇒ k² = 24 ⇒ k = ±2√6."
                )
            ),
            ncertSolutions = listOf(
                NcertExerciseQa(
                    "Ex 4.3 Q3: Is it possible to design a rectangular mango grove whose length is twice its breadth and area is 800 m²?",
                    "Let breadth = x, length = 2x.\n2x² = 800 ⇒ x² = 400 ⇒ x = 20 m (positive).\nYes! Breadth = 20 m, Length = 40 m."
                )
            ),
            importantQuestions = listOf("A train travels 360 km at uniform speed. If speed had been 5 km/h more, it takes 1 hour less. Find speed."),
            revisionNotes = "Completing the square method is rationalized; use Factorisation and Quadratic Formula.",
            practiceQuestions = listOf("Find two consecutive odd positive integers, sum of whose squares is 290.")
        ),
        quickChapter("c10_math_5", NcertSubject.MATHEMATICS, num = 5, title = "Arithmetic Progressions",
            intro = "Studies sequences with constant common difference d, nth term a_n, and sum of first n terms S_n.",
            topicTitle = "nth Term & Sum of n Terms", subtopics = listOf("Common difference d", "a_n = a + (n-1)d", "S_n formula"),
            explanation = "In an AP a, a+d, a+2d,..., each term differs from its predecessor by fixed number d.",
            example = "In AP 2, 7, 12,..., a=2, d=5, so 10th term a₁₀ = 2 + 9(5) = 47.",
            definitions = listOf("Common Difference (d): a_(k+1) - a_k (can be +, -, or 0)."),
            formulas = listOf("a_n = a + (n - 1)d", "S_n = (n/2)[2a + (n - 1)d]", "S_n = (n/2)(a + l)", "a_n = S_n - S_(n-1)"),
            ncertQ = "How many three-digit numbers are divisible by 7?",
            ncertSol = "First 3-digit multiple of 7 = 105; Last = 994; d = 7.\n994 = 105 + (n - 1)7 ⇒ 889 = 7(n - 1) ⇒ n - 1 = 127 ⇒ n = 128.",
            importantQs = listOf("Find sum of first 40 positive integers divisible by 6."),
            revision = "Three numbers in AP are best chosen as (a - d), a, (a + d).",
            practiceQs = listOf("Which term of AP 3, 15, 27, 39,... will be 132 more than its 54th term?")
        ),
        quickChapter("c10_math_6", NcertSubject.MATHEMATICS, num = 6, title = "Triangles",
            intro = "Covers similarity of triangles, Basic Proportionality Theorem (Thales Theorem), and AAA/SAS/SSS similarity criteria.",
            topicTitle = "Thales Theorem & Similarity", subtopics = listOf("BPT (Thales Theorem)", "Converse of BPT", "AA/SAS/SSS Similarity"),
            explanation = "If a line is drawn parallel to one side of a triangle intersecting the other two sides, it divides them in the same ratio (AD/DB = AE/EC).",
            example = "If DE || BC in ΔABC with AD=1.5, DB=3, AE=1, then EC = 2 cm.",
            definitions = listOf("Similar Triangles: Corresponding angles are equal and corresponding sides are in the same ratio."),
            formulas = listOf("BPT: AD/DB = AE/EC"),
            ncertQ = "State and prove Basic Proportionality Theorem (Thales Theorem).",
            ncertSol = "Join BE, CD and draw DM⊥AC, EN⊥AB. Compare areas of ΔADE/ΔBDE and ΔADE/ΔCDE. Since ΔBDE and ΔCDE lie on same base DE between parallels DE||BC, their areas are equal, yielding AD/DB = AE/EC.",
            importantQs = listOf("A vertical pole of length 6 m casts a shadow 4 m long, while a tower casts 28 m shadow. Find tower height."),
            revision = "Note: Areas of Similar Triangles and Pythagoras Theorem proofs are rationalized in latest NCERT; focus on BPT and similarity problems.",
            practiceQs = listOf("Diagonals of trapezium ABCD (AB||DC) intersect at O. Show OA/OC = OB/OD.")
        ),
        quickChapter("c10_math_7", NcertSubject.MATHEMATICS, num = 7, title = "Coordinate Geometry",
            intro = "Covers Distance Formula, Section Formula, and Mid-point Formula in the Cartesian plane (Area of triangle is rationalized).",
            topicTitle = "Distance & Section Formulae", subtopics = listOf("Distance between two points", "Internal division in ratio m₁:m₂", "Mid-point"),
            explanation = "Distance between (x₁,y₁) and (x₂,y₂) is √[(x₂-x₁)² + (y₂-y₁)²]. Section formula gives coordinates dividing a segment in ratio m₁:m₂.",
            example = "Mid-point of (2, 4) and (6, 8) is ((2+6)/2, (4+8)/2) = (4, 6).",
            definitions = listOf("Collinear Points: Three points lying on the same straight line (AB + BC = AC)."),
            formulas = listOf("d = √[(x₂-x₁)² + (y₂-y₁)²]", "Section: ((m₁x₂+m₂x₁)/(m₁+m₂), (m₁y₂+m₂y₁)/(m₁+m₂))", "Mid-point: ((x₁+x₂)/2, (y₁+y₂)/2)"),
            ncertQ = "Find a point on the x-axis which is equidistant from (2, -5) and (-2, 9).",
            ncertSol = "Let point be P(x, 0). (x - 2)² + 25 = (x + 2)² + 81 ⇒ -4x + 29 = 4x + 85 ⇒ -8x = 56 ⇒ x = -7. Point is (-7, 0).",
            importantQs = listOf("Find the ratio in which y-axis divides the segment joining (5, -6) and (-1, -4)."),
            revision = "For centroid of triangle: ((x₁+x₂+x₃)/3, (y₁+y₂+y₃)/3).",
            practiceQs = listOf("Check if (5,-2), (6,4), (7,-2) are vertices of an isosceles triangle.")
        ),
        NcertChapter(
            id = "c10_math_8",
            classLevel = 10,
            subject = NcertSubject.MATHEMATICS,
            chapterNumber = 8,
            title = "Introduction to Trigonometry",
            introduction = "Defines the six trigonometric ratios in a right triangle, standard values at 0°, 30°, 45°, 60°, 90°, and the three fundamental trigonometric identities.",
            topics = listOf(
                NcertTopic(
                    title = "Trigonometric Ratios & Identities",
                    subtopics = listOf("sin, cos, tan, cosec, sec, cot", "Standard angles 0°–90°", "Fundamental identities"),
                    explanation = "sinθ = Opposite/Hypotenuse, cosθ = Adjacent/Hypotenuse, tanθ = Opposite/Adjacent. The three identities are sin²θ + cos²θ = 1, 1 + tan²θ = sec²θ, and 1 + cot²θ = cosec²θ.",
                    example = "sin 60° cos 30° + sin 30° cos 60° = (√3/2)(√3/2) + (½)(½) = 3/4 + 1/4 = 1."
                )
            ),
            importantDefinitions = listOf("Trigonometric Identity: Equation involving trig ratios true for all valid angles."),
            importantFormulas = listOf(
                "sin²θ + cos²θ = 1",
                "sec²θ - tan²θ = 1",
                "cosec²θ - cot²θ = 1",
                "tanθ = sinθ / cosθ"
            ),
            solvedExamples = listOf(
                NcertExerciseQa(
                    "If sin(A - B) = ½ and cos(A + B) = ½ (0° < A+B ≤ 90°, A > B), find A and B.",
                    "sin(A - B) = sin 30° ⇒ A - B = 30°.\ncos(A + B) = cos 60° ⇒ A + B = 60°.\nAdding: 2A = 90° ⇒ A = 45°, B = 15°."
                )
            ),
            ncertSolutions = listOf(
                NcertExerciseQa(
                    "Ex 8.3 Q4(i): Prove (cosecθ - cotθ)² = (1 - cosθ)/(1 + cosθ).",
                    "LHS = (1/sinθ - cosθ/sinθ)² = (1 - cosθ)² / sin²θ = (1 - cosθ)² / (1 - cos²θ) = (1 - cosθ)² / [(1 - cosθ)(1 + cosθ)] = (1 - cosθ)/(1 + cosθ) = RHS."
                )
            ),
            importantQuestions = listOf("Prove √[(1 + sinA)/(1 - sinA)] = secA + tanA."),
            revisionNotes = "Complementary angle identities (90° - θ) are rationalized; focus on standard table & three main identities.",
            practiceQuestions = listOf("Evaluate (2 tan² 45° + cos² 30° - sin² 60°).")
        ),
        quickChapter("c10_math_9", NcertSubject.MATHEMATICS, num = 9, title = "Some Applications of Trigonometry",
            intro = "Applies trigonometric ratios to compute heights and distances using Angle of Elevation and Angle of Depression.",
            topicTitle = "Heights and Distances", subtopics = listOf("Line of sight", "Angle of Elevation", "Angle of Depression"),
            explanation = "Draw a neat right-triangle diagram first, identify known horizontal/vertical side, and apply tanθ, sinθ, or cosθ.",
            example = "Shadow length equals height of tower when sun's altitude is 45° (tan 45° = 1).",
            definitions = listOf("Angle of Elevation: Angle above horizontal line of sight looking up."),
            formulas = listOf("tan 30° = 1/√3", "tan 45° = 1", "tan 60° = √3"),
            ncertQ = "A tree breaks due to storm and the broken part bends so the top touches ground making 30° angle at 8 m from foot. Find original height.",
            ncertSol = "Base = 8 m. Standing part h₁ = 8 tan 30° = 8/√3 m. Broken slant part h₂ = 8 / cos 30° = 16/√3 m.\nTotal height = 24/√3 = 8√3 m.",
            importantQs = listOf("From top of 7 m building, angle of elevation of cable tower top is 60° and depression of foot is 45°. Find tower height."),
            revision = "Angle of depression from A to B equals angle of elevation from B to A (alternate interior angles).",
            practiceQs = listOf("Angle of elevation of top of tower from 30 m away is 30°. Find tower height.")
        ),
        quickChapter("c10_math_10", NcertSubject.MATHEMATICS, num = 10, title = "Circles",
            intro = "Proves the two key tangent theorems: tangent ⊥ radius at point of contact, and equal lengths of tangents from an external point.",
            topicTitle = "Tangents to a Circle", subtopics = listOf("Theorem 10.1: Tangent ⊥ Radius", "Theorem 10.2: Equal Tangents"),
            explanation = "From an external point, exactly two tangents can be drawn to a circle and their lengths are equal.",
            example = "If two tangents PA, PB from P incline at 80° to each other, ∠POA = 50°.",
            definitions = listOf("Tangent: Line intersecting circle at exactly one point (point of contact)."),
            formulas = listOf("OT ⊥ PT", "PA = PB"),
            ncertQ = "Prove that the lengths of tangents drawn from an external point to a circle are equal.",
            ncertSol = "In right ΔOAP and ΔOBP: OA = OB (radii), OP = OP (common), ∠OAP = ∠OBP = 90°. By RHS, ΔOAP ≅ ΔOBP ⇒ PA = PB.",
            importantQs = listOf("Prove that a parallelogram circumscribing a circle is a rhombus."),
            revision = "Always construct radius to the point of contact to get a 90° angle.",
            practiceQs = listOf("From point Q, length of tangent to circle is 24 cm and distance from centre is 25 cm. Find radius.")
        ),
        quickChapter("c10_math_11", NcertSubject.MATHEMATICS, num = 11, title = "Areas Related to Circles",
            intro = "Calculates area of a sector, length of an arc, and area of a segment of a circle.",
            topicTitle = "Sectors and Segments", subtopics = listOf("Minor & Major Sector", "Arc Length", "Segment Area"),
            explanation = "Sector Area = (θ/360°) × πr². Minor Segment Area = Sector Area - Triangle Area (½r² sinθ).",
            example = "For r = 6 cm, θ = 60°, Sector Area = (60/360) × (22/7) × 36 = 132/7 cm².",
            definitions = listOf("Sector: Region bounded by two radii and an arc.", "Segment: Region between a chord and an arc."),
            formulas = listOf("Arc Length = (θ/360) × 2πr", "Sector Area = (θ/360) × πr²", "Segment Area = Sector Area - Δ Area"),
            ncertQ = "Find area of sector swept by a 14 cm minute hand in 5 minutes.",
            ncertSol = "Angle in 5 min = (5/60) × 360° = 30°.\nArea = (30/360) × (22/7) × 14 × 14 = 154/3 cm².",
            importantQs = listOf("A chord of circle radius 10 cm subtends a right angle at centre. Find minor segment area (π = 3.14)."),
            revision = "Major sector area = πr² - Minor sector area.",
            practiceQs = listOf("A horse is tied to a peg at corner of square grass field with 5 m rope. Find grazing area.")
        ),
        quickChapter("c10_math_12", NcertSubject.MATHEMATICS, num = 12, title = "Surface Areas and Volumes",
            intro = "Computes surface areas and volumes of combinations of solids (cylinder + hemisphere, cone + hemisphere, etc.).",
            topicTitle = "Combinations of Solids", subtopics = listOf("Combined Surface Area", "Combined Volume"),
            explanation = "For TSA of a combined solid, add only the visible outer curved/flat surfaces—never add hidden internal bases. Total volume equals sum of individual volumes.",
            example = "A toy (cone on hemisphere) has TSA = CSA(cone) + CSA(hemisphere) = πrl + 2πr².",
            definitions = listOf("Combined Solid: 3D object formed by joining/carving cones, cylinders, hemispheres, cuboids."),
            formulas = listOf("Cylinder CSA=2πrh, Vol=πr²h", "Cone CSA=πrl, Vol=⅓πr²h", "Hemisphere CSA=2πr², Vol=(2/3)πr³"),
            ncertQ = "A medicine capsule is a cylinder with two hemispheres stuck to each of its ends. Length = 14 mm, diameter = 5 mm. Find surface area.",
            ncertSol = "r = 2.5 mm. Cylinder height h = 14 - 5 = 9 mm.\nSA = 2πrh + 2(2πr²) = 2πr(h + 2r) = 2 × (22/7) × 2.5 × 14 = 220 mm².",
            importantQs = listOf("From a solid cylinder (h=2.4cm, d=1.4cm), a conical cavity of same height & diameter is hollowed out. Find TSA."),
            revision = "Frustum of a cone is rationalized from latest NCERT; focus on combined solids.",
            practiceQs = listOf("A solid is a cone standing on a hemisphere both radius 1 cm, cone height = radius. Find volume in terms of π.")
        ),
        quickChapter("c10_math_13", NcertSubject.MATHEMATICS, num = 13, title = "Statistics",
            intro = "Computes Mean (Direct, Assumed Mean, Step-Deviation), Mode, and Median of grouped frequency data.",
            topicTitle = "Mean, Mode & Median (Grouped)", subtopics = listOf("Mean methods", "Modal class & Mode", "Median & Cumulative Frequency"),
            explanation = "Empirical relationship: 3 Median = Mode + 2 Mean. Always ensure class intervals are continuous before finding Mode or Median.",
            example = "If Mean = 25 and Median = 26, Mode = 3(26) - 2(25) = 28.",
            definitions = listOf("Modal Class: Class interval with highest frequency.", "Median Class: Class whose cumulative frequency ≥ N/2."),
            formulas = listOf(
                "Mean (Assumed) = a + (Σf_i d_i / Σf_i)",
                "Mode = l + [(f₁ - f₀)/(2f₁ - f₀ - f₂)] × h",
                "Median = l + [(N/2 - cf)/f] × h"
            ),
            ncertQ = "Find the mode of classes 10-20(f=5), 20-30(f=12), 30-40(f=8).",
            ncertSol = "Modal class = 20-30 (l=20, h=10, f₁=12, f₀=5, f₂=8).\nMode = 20 + [(12-5)/(24-5-8)] × 10 = 20 + 70/11 = 26.36.",
            importantQs = listOf("Find missing frequencies x and y if Median = 28.5 and N = 60."),
            revision = "Ogives (cumulative frequency curves) are rationalized; focus on Mean, Mode, Median.",
            practiceQs = listOf("Write the empirical relationship between Mean, Median, and Mode.")
        ),
        quickChapter("c10_math_14", NcertSubject.MATHEMATICS, num = 14, title = "Probability",
            intro = "Calculates theoretical probability P(E), complementary events, coins, dice, and standard 52-card decks.",
            topicTitle = "Theoretical Probability", subtopics = listOf("P(E) + P(not E) = 1", "Sure & Impossible events", "Cards & Dice"),
            explanation = "P(E) = (Number of favourable outcomes) / (Total equally likely outcomes). Always lies in [0, 1].",
            example = "Probability of getting a sum of 7 on two dice = 6/36 = 1/6.",
            definitions = listOf("Elementary Event: Event having only one outcome.", "Complementary Event: Not-E, P(Ē) = 1 - P(E)."),
            formulas = listOf("0 ≤ P(E) ≤ 1", "P(E) + P(Ē) = 1"),
            ncertQ = "One card is drawn from a well-shuffled deck of 52 cards. Find probability of getting (i) a king of red colour (ii) a face card.",
            ncertSol = "(i) Red kings = 2 ⇒ P = 2/52 = 1/26.\n(ii) Face cards (J,Q,K × 4) = 12 ⇒ P = 12/52 = 3/13.",
            importantQs = listOf("Two dice are thrown simultaneously. Find probability that sum is a prime number."),
            revision = "52-card deck: 26 Red (13 Hearts, 13 Diamonds), 26 Black (13 Spades, 13 Clubs).",
            practiceQs = listOf("If P(E) = 0.05, what is the probability of 'not E'?")
        ),

        // ==================== SCIENCE (CLASS 10 - 13 LATEST RATIONALIZED CHAPTERS) ====================
        NcertChapter(
            id = "c10_sci_1",
            classLevel = 10,
            subject = NcertSubject.SCIENCE,
            chapterNumber = 1,
            title = "Chemical Reactions and Equations",
            introduction = "Covers balancing chemical equations, types of reactions (combination, decomposition, displacement, double displacement, redox), corrosion, and rancidity.",
            topics = listOf(
                NcertTopic(
                    title = "Types of Chemical Reactions & Redox",
                    subtopics = listOf("Balanced equations", "Thermal/Electro/Photodecomposition", "Oxidation & Reduction"),
                    explanation = "Oxidation is gain of oxygen or loss of hydrogen; Reduction is loss of oxygen or gain of hydrogen. Both happen simultaneously in redox reactions.",
                    example = "CuO + H₂ → Cu + H₂O: CuO is reduced to Cu; H₂ is oxidised to H₂O."
                )
            ),
            importantDefinitions = listOf(
                "Exothermic Reaction: Releases heat (e.g., respiration, CaO + H₂O).",
                "Precipitation Reaction: Produces an insoluble salt (e.g., BaSO₄ white ppt).",
                "Rancidity: Oxidation of fats/oils spoiling taste & smell."
            ),
            importantFormulas = listOf(
                "2Mg + O₂ → 2MgO",
                "CaCO₃(s) —Δ→ CaO(s) + CO₂(g)",
                "2AgCl(s) —sunlight→ 2Ag(s) + Cl₂(g)",
                "Na₂SO₄ + BaCl₂ → BaSO₄↓ + 2NaCl"
            ),
            solvedExamples = listOf(
                NcertExerciseQa(
                    "Why is respiration considered an exothermic reaction?",
                    "During digestion, carbohydrates break down into glucose, which combines with oxygen in cells to release energy: C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + Energy."
                )
            ),
            ncertSolutions = listOf(
                NcertExerciseQa(
                    "Ex Q10: Why are decomposition reactions called the opposite of combination reactions?",
                    "In combination, two or more reactants form a single product (2H₂ + O₂ → 2H₂O). In decomposition, a single reactant breaks down into simpler products (2H₂O → 2H₂ + O₂)."
                )
            ),
            importantQuestions = listOf("Identify substance oxidised and reduced in MnO₂ + 4HCl → MnCl₂ + 2H₂O + Cl₂."),
            revisionNotes = "Chips bags are flushed with Nitrogen gas to prevent rancidity.",
            practiceQuestions = listOf("Balance: Fe + H₂O → Fe₃O₄ + H₂.")
        ),
        quickChapter("c10_sci_2", NcertSubject.SCIENCE, num = 2, title = "Acids, Bases and Salts",
            intro = "Studies chemical properties of acids/bases, pH scale (0–14), chlor-alkali process, and important salts (Bleaching powder, Baking soda, Washing soda, Plaster of Paris).",
            topicTitle = "pH Scale & Important Salts", subtopics = listOf("Indicators & Olfactory", "pH in daily life", "NaOH, CaOCl₂, NaHCO₃, Na₂CO₃·10H₂O, CaSO₄·½H₂O"),
            explanation = "Acids produce H⁺(aq) ions (pH < 7); bases produce OH⁻(aq) ions (pH > 7). Tooth decay starts below pH 5.5.",
            example = "Neutralisation: NaOH(aq) + HCl(aq) → NaCl(aq) + H₂O(l).",
            definitions = listOf("Water of Crystallisation: Fixed water molecules in one formula unit of salt (e.g., CuSO₄·5H₂O)."),
            formulas = listOf(
                "Bleaching Powder: CaOCl₂",
                "Baking Soda: NaHCO₃",
                "Washing Soda: Na₂CO₃·10H₂O",
                "Plaster of Paris: CaSO₄·½H₂O"
            ),
            ncertQ = "Why does dry HCl gas not change the colour of dry litmus paper?",
            ncertSol = "Because HCl releases H⁺ ions only in aqueous solution (presence of water); dry HCl lacks free H⁺ ions.",
            importantQs = listOf("Write equation for Plaster of Paris reacting with water."),
            revision = "Always add acid slowly to water with constant stirring—never water to concentrated acid.",
            practiceQs = listOf("A milkman adds a little baking soda to fresh milk. Why does it take longer to set as curd?")
        ),
        quickChapter("c10_sci_3", NcertSubject.SCIENCE, num = 3, title = "Metals and Non-metals",
            intro = "Covers physical/chemical properties, Reactivity Series, ionic bonding, metallurgy (roasting/calcination/refining), and corrosion prevention.",
            topicTitle = "Reactivity Series & Metallurgy", subtopics = listOf("Amphoteric oxides", "Ionic compounds", "Extraction of low/mid/high reactivity metals"),
            explanation = "Metals of medium reactivity (Zn, Fe) as sulphides undergo Roasting (heating in excess air) and as carbonates undergo Calcination (limited air).",
            example = "Thermit reaction: Fe₂O₃ + 2Al → 2Fe(l) + Al₂O₃ + Heat (joins railway tracks).",
            definitions = listOf("Amphoteric Oxides: Metal oxides reacting with both acids and bases (Al₂O₃, ZnO).", "Alloys: Homogeneous mixture of metals/non-metals (Brass = Cu + Zn)."),
            formulas = listOf("K > Na > Ca > Mg > Al > Zn > Fe > Pb > H > Cu > Hg > Ag > Au"),
            ncertQ = "Why is sodium kept immersed in kerosene oil?",
            ncertSol = "Sodium is highly reactive and reacts vigorously with oxygen and moisture in air, catching fire immediately.",
            importantQs = listOf("Show formation of MgCl₂ by electron transfer."),
            revision = "Galvanisation coats iron with zinc, protecting even if scratched.",
            practiceQs = listOf("Distinguish between roasting and calcination with equations.")
        ),
        quickChapter("c10_sci_4", NcertSubject.SCIENCE, num = 4, title = "Carbon and its Compounds",
            intro = "Explains covalent bonding, catenation, homologous series, functional groups, IUPAC naming, Ethanol, Ethanoic acid, and soaps/detergents.",
            topicTitle = "Versatile Carbon & Functional Groups", subtopics = listOf("Catenation & Tetravalency", "Saturated vs Unsaturated", "Esterification & Saponification"),
            explanation = "Carbon forms strong covalent bonds due to small size and tetravalency. Functional groups (-OH, -CHO, -CO-, -COOH) determine chemical properties.",
            example = "Esterification: CH₃COOH + C₂H₅OH —H₂SO₄→ CH₃COOC₂H₅ (sweet-smelling ester) + H₂O.",
            definitions = listOf("Homologous Series: Family with same functional group differing by -CH₂- (14 u).", "Micelle: Soap cluster trapping oily dirt."),
            formulas = listOf("Alkanes: C_nH_(2n+2)", "Alkenes: C_nH_(2n)", "Alkynes: C_nH_(2n-2)"),
            ncertQ = "Why are carbon and its compounds used as fuels for most applications?",
            ncertSol = "Because they burn cleanly in air releasing a large amount of heat and light energy.",
            importantQs = listOf("Draw electron dot structure of Ethanoic acid / Ethene."),
            revision = "Detergents work in hard water (Ca²⁺/Mg²⁺) because they do not form insoluble scum.",
            practiceQs = listOf("How would you distinguish experimentally between an alcohol and a carboxylic acid?")
        ),
        quickChapter("c10_sci_5", NcertSubject.SCIENCE, num = 5, title = "Life Processes",
            intro = "Covers Nutrition (autotrophic/human digestive), Respiration (aerobic/anaerobic), Transportation (heart/xylem/phloem), and Excretion (nephron).",
            topicTitle = "Nutrition, Respiration, Circulation & Excretion", subtopics = listOf("Photosynthesis", "Human Heart Double Circulation", "Nephron filtration"),
            explanation = "In humans, blood passes through the heart twice in one complete cycle (Double Circulation) separating oxygenated and deoxygenated blood.",
            example = "Anaerobic respiration in muscle cells during intense exercise produces Lactic acid causing cramps.",
            definitions = listOf("Peristalsis: Rhythmic muscular contraction pushing food through gut.", "Nephron: Functional filtration unit of kidney."),
            formulas = listOf("6CO₂ + 12H₂O —Chlorophyll/Light→ C₆H₁₂O₆ + 6O₂ + 6H₂O"),
            ncertQ = "Why is it necessary to separate oxygenated and deoxygenated blood in mammals and birds?",
            ncertSol = "Warm-blooded animals need high energy continuously to maintain constant body temperature, requiring efficient oxygen supply.",
            importantQs = listOf("Describe the structure and functioning of nephrons."),
            revision = "Villi in small intestine maximise surface area for nutrient absorption.",
            practiceQs = listOf("What are the differences between aerobic and anaerobic respiration?")
        ),
        quickChapter("c10_sci_6", NcertSubject.SCIENCE, num = 6, title = "Control and Coordination",
            intro = "Studies nervous system (neurons, reflex arc, human brain), plant tropic movements & phytohormones, and human endocrine hormones.",
            topicTitle = "Nervous System & Hormones", subtopics = listOf("Neuron & Synapse", "Reflex Arc", "Auxin, Gibberellin, Cytokinin, ABA", "Endocrine Glands"),
            explanation = "Reflex arcs form in the spinal cord for rapid involuntary protection before brain processing. Auxin promotes phototropism by elongating shaded-side cells.",
            example = "Iodine is essential for thyroid gland to make thyroxin, regulating metabolism.",
            definitions = listOf("Synapse: Microscopic gap between axon of one neuron and dendrite of next.", "Phototropism: Growth movement toward light."),
            formulas = listOf("Stimulus → Receptor → Sensory Neuron → Spinal Cord → Motor Neuron → Effector"),
            ncertQ = "How does phototropism occur in plants?",
            ncertSol = "When light falls from one side, auxin diffuses toward the shady side of the shoot, stimulating faster cell elongation there and bending the shoot toward light.",
            importantQs = listOf("Name the hormone secreted by pancreas and its deficiency disease."),
            revision = "Cerebellum maintains posture & balance; Medulla controls involuntary actions like BP & vomiting.",
            practiceQs = listOf("How does adrenaline prepare our body for 'fight or flight'?")
        ),
        quickChapter("c10_sci_7", NcertSubject.SCIENCE, num = 7, title = "How do Organisms Reproduce?",
            intro = "Explores asexual modes (fission, fragmentation, regeneration, budding, vegetative propagation), flowering plant reproduction, and human reproduction.",
            topicTitle = "Asexual & Sexual Reproduction", subtopics = listOf("DNA copying & variation", "Flower parts & Double Fertilisation", "Reproductive Health"),
            explanation = "DNA copying ensures continuity while minor variations aid species survival over changing environments. Sexual reproduction combines two gametes restoring chromosome number.",
            example = "Bryophyllum leaves bear buds along notches that grow into new plants (vegetative propagation).",
            definitions = listOf("Pollination: Transfer of pollen from anther to stigma.", "Placenta: Disc-like tissue nourishing embryo from mother's blood."),
            formulas = listOf("Asexual = 1 parent, fast | Sexual = 2 gametes, high variation"),
            ncertQ = "What are the advantages of vegetative propagation?",
            ncertSol = "Plants bear flowers/fruits earlier, seedless plants (banana, rose) can be grown, and genetically identical desirable traits are preserved.",
            importantQs = listOf("Differentiate between self-pollination and cross-pollination."),
            revision = "Barrier, hormonal, IUCD (Copper-T), and surgical methods help family planning & STD prevention.",
            practiceQs = listOf("What happens in the human female reproductive system if the egg is not fertilised?")
        ),
        quickChapter("c10_sci_8", NcertSubject.SCIENCE, num = 8, title = "Heredity",
            intro = "Explains Mendel's monohybrid & dihybrid crosses, dominant vs recessive traits, and sex determination in humans (Evolution is rationalized).",
            topicTitle = "Mendel's Laws & Sex Determination", subtopics = listOf("F₁ & F₂ Ratios (3:1, 9:3:3:1)", "Independent Assortment", "XX vs XY Chromosomes"),
            explanation = "In humans, mother always contributes an X chromosome while father contributes either X (girl, XX) or Y (boy, XY), so father's chromosome determines child's sex.",
            example = "Monohybrid cross TT × tt gives all tall (Tt) in F₁ and 3 Tall : 1 Dwarf in F₂.",
            definitions = listOf("Gene: Segment of DNA coding for a specific protein/trait.", "Allele: Alternative forms of a gene."),
            formulas = listOf("Monohybrid Phenotypic = 3:1 | Genotypic = 1:2:1", "Dihybrid = 9:3:3:1"),
            ncertQ = "How do Mendel's experiments show that traits are inherited independently?",
            ncertSol = "In a dihybrid cross (Round Yellow × Wrinkled Green), F₂ produced new recombinant combinations (Round Green & Wrinkled Yellow) in 9:3:3:1 ratio.",
            importantQs = listOf("How is the sex of a child determined in human beings?"),
            revision = "Only Heredity remains in Class 10 latest NCERT (Evolution section was removed).",
            practiceQs = listOf("Why are traits acquired during one's lifetime not inherited?")
        ),
        quickChapter("c10_sci_9", NcertSubject.SCIENCE, num = 9, title = "Light – Reflection and Refraction",
            intro = "Covers spherical mirrors (concave/convex), ray diagrams, mirror formula, Snell's law, refractive index, lenses, and power of a lens.",
            topicTitle = "Mirrors, Lenses & Sign Convention", subtopics = listOf("Mirror Formula", "Refractive Index", "Lens Formula & Power"),
            explanation = "By New Cartesian Sign Convention, object distance u is always negative. Concave mirror & convex lens have converging action; convex mirror & concave lens diverge.",
            example = "A convex lens of focal length +50 cm (0.5 m) has Power P = 1/0.5 = +2 D.",
            definitions = listOf("1 Dioptre: Power of a lens of focal length 1 metre."),
            formulas = listOf(
                "Mirror: 1/f = 1/v + 1/u | m = -v/u",
                "Lens: 1/f = 1/v - 1/u | m = v/u",
                "Snell's Law: n = sin i / sin r = c / v",
                "Power P = 1 / f(in metres)"
            ),
            ncertQ = "An object 5 cm high is placed 20 cm in front of a convex mirror of radius of curvature 30 cm. Find position, nature, and size of image.",
            ncertSol = "u = -20 cm, R = +30 cm ⇒ f = +15 cm.\n1/v = 1/15 - 1/(-20) = 7/60 ⇒ v = +8.57 cm (virtual, erect behind mirror).\nm = -v/u = +0.428 ⇒ h' = 2.14 cm.",
            importantQs = listOf("Draw ray diagram when object is between F and C of a concave mirror."),
            revision = "Convex mirror is used as rear-view mirror (always erect & wider field of view).",
            practiceQs = listOf("Refractive index of diamond is 2.42. What does this statement mean?")
        ),
        quickChapter("c10_sci_10", NcertSubject.SCIENCE, num = 10, title = "The Human Eye and the Colourful World",
            intro = "Explains eye accommodation, defects of vision (Myopia, Hypermetropia, Presbyopia), prism dispersion, rainbow, atmospheric refraction, and Tyndall scattering.",
            topicTitle = "Defects of Vision & Atmospheric Optics", subtopics = listOf("Myopia (Concave lens)", "Hypermetropia (Convex lens)", "Twinkling stars & Blue sky"),
            explanation = "Stars twinkle due to continuous atmospheric refraction of point-source starlight; planets don't twinkle because they appear as extended sources.",
            example = "Clear sky appears blue because fine atmospheric particles scatter shorter blue wavelengths more strongly than red.",
            definitions = listOf("Power of Accommodation: Eye lens's ability to adjust focal length (Near point = 25 cm, Far point = ∞)."),
            formulas = listOf("Myopia → Concave (-) lens | Hypermetropia → Convex (+) lens"),
            ncertQ = "Why are danger signal lights red in colour?",
            ncertSol = "Red light has the longest wavelength in the visible spectrum, so it is scattered the least by fog or smoke and can be seen clearly from afar.",
            importantQs = listOf("Explain why the Sun appears reddish early in the morning."),
            revision = "Prism splits white light into VIBGYOR because violet bends most and red bends least.",
            practiceQs = listOf("A person needs -5.5 D lens for distant vision. Find focal length of the lens.")
        ),
        NcertChapter(
            id = "c10_sci_11",
            classLevel = 10,
            subject = NcertSubject.SCIENCE,
            chapterNumber = 11,
            title = "Electricity",
            introduction = "Defines electric current, potential difference, Ohm's law, resistance & resistivity, series/parallel circuits, Joule's heating, and electric power.",
            topics = listOf(
                NcertTopic(
                    title = "Ohm's Law, Circuits & Heating Effect",
                    subtopics = listOf("V = IR", "R = ρl/A", "Series vs Parallel", "H = I²Rt"),
                    explanation = "In series, current I is same and R_eq = R₁ + R₂ + ...; in parallel, voltage V is same and 1/R_eq = 1/R₁ + 1/R₂ + ...",
                    example = "A 6 V battery across 2 Ω & 4 Ω in series gives I = 6/6 = 1 A."
                )
            ),
            importantDefinitions = listOf("1 Volt: 1 Joule work done moving 1 Coulomb charge.", "1 kWh: 3.6 × 10⁶ Joules (1 commercial unit)."),
            importantFormulas = listOf(
                "I = Q / t",
                "V = W / Q",
                "V = IR",
                "R = ρ(l / A)",
                "H = I²Rt",
                "P = VI = I²R = V²/R"
            ),
            solvedExamples = listOf(
                NcertExerciseQa(
                    "An electric heater of resistance 8 Ω draws 15 A from service mains for 2 hours. Calculate rate at which heat is developed.",
                    "Rate of heat = Power P = I²R = 15² × 8 = 225 × 8 = 1800 W (1800 J/s)."
                )
            ),
            ncertSolutions = listOf(
                NcertExerciseQa(
                    "Ex 11.4 Q4: How can three resistors of resistances 2 Ω, 3 Ω, and 6 Ω be connected to give total resistance of (a) 4 Ω (b) 1 Ω?",
                    "(a) Connect 3 Ω and 6 Ω in parallel: 1/Rp = 1/3 + 1/6 = 1/2 ⇒ Rp = 2 Ω. Now connect 2 Ω in series: R = 2 + 2 = 4 Ω.\n(b) Connect all three in parallel: 1/R = 1/2 + 1/3 + 1/6 = 1 ⇒ R = 1 Ω."
                )
            ),
            importantQuestions = listOf("Why are coils of electric toasters made of an alloy rather than a pure metal?"),
            revisionNotes = "Domestic appliances are connected in parallel so each gets full 220V and independent switching.",
            practiceQuestions = listOf("An electric refrigerator rated 400 W operates 8 hours/day. Find cost for 30 days at ₹3 per kWh.")
        ),
        quickChapter("c10_sci_12", NcertSubject.SCIENCE, num = 12, title = "Magnetic Effects of Electric Current",
            intro = "Studies magnetic field lines, right-hand thumb rule, solenoid, Fleming's left-hand rule, and domestic electric circuits (live, neutral, earth, fuse).",
            topicTitle = "Electromagnetism & Domestic Circuits", subtopics = listOf("Magnetic field lines", "Solenoid", "Fleming's Left-Hand Rule", "Fuse & Earthing"),
            explanation = "Magnetic field inside a long straight current-carrying solenoid is uniform and parallel. Fleming's Left-Hand Rule gives direction of force on a current-carrying conductor in a magnetic field.",
            example = "In India, domestic AC supply is 220 V, 50 Hz (Live = red/brown, Neutral = black/blue, Earth = green).",
            definitions = listOf("Overloading: Drawing excessive current beyond circuit limit.", "Short Circuit: Direct contact of live and neutral wires."),
            formulas = listOf("Right-Hand Thumb Rule → Field direction", "Fleming Left-Hand: FBI (Force, Field B, Current I)"),
            ncertQ = "State two properties of magnetic field lines.",
            ncertSol = "1) They emerge from North pole and merge at South pole outside the magnet (closed curves). 2) No two magnetic field lines ever intersect each other.",
            importantQs = listOf("What is the function of an earth wire? Why is it necessary to earth metallic appliances?"),
            revision = "Electric Motor and Electromagnetic Induction/Generator were rationalized from latest NCERT; focus on rules, solenoid & domestic safety.",
            practiceQs = listOf("How does a fuse wire protect electrical appliances?")
        ),
        quickChapter("c10_sci_13", NcertSubject.SCIENCE, num = 13, title = "Our Environment",
            intro = "Examines ecosystems, food chains & webs, 10% Energy Law, biological magnification, ozone layer depletion, and waste management.",
            topicTitle = "Food Chains, 10% Law & Ozone", subtopics = listOf("Trophic levels", "10% Law", "Biomagnification", "CFCs & Ozone"),
            explanation = "Only 10% of energy is transferred from one trophic level to the next, limiting food chains to 3–4 steps. Non-biodegradable pesticides accumulate at top trophic levels (biomagnification).",
            example = "If producers capture 10,000 J solar energy, primary consumers get 1000 J, secondary get 100 J, tertiary get 10 J.",
            definitions = listOf("Ozone (O₃): Shields Earth from harmful UV radiation (damaged by CFCs).", "Biomagnification: Progressive toxin buildup up a food chain."),
            formulas = listOf("O₂ —UV→ O + O; O + O₂ → O₃", "10% Energy Transfer Rule"),
            ncertQ = "What will happen if we kill all the organisms in one trophic level?",
            ncertSol = "Organisms in the lower trophic level will increase unchecked while higher trophic levels will starve, disrupting the entire ecosystem balance.",
            importantQs = listOf("Differentiate between biodegradable and non-biodegradable wastes."),
            revision = "Energy flow in an ecosystem is always unidirectional.",
            practiceQs = listOf("Why is damage to the ozone layer a cause for concern? What steps were taken to limit it?")
        ),

        // ==================== SOCIAL SCIENCE (CLASS 10 - HISTORY, GEO, POLSCI, ECO) ====================
        quickChapter("c10_sst_hist_1", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.HISTORY, 1, "The Rise of Nationalism in Europe",
            intro = "Traces nationalism from French Revolution and Napoleonic Code to the unification of Germany (Bismarck) and Italy (Mazzini, Cavour, Garibaldi).",
            topicTitle = "Unification of Germany & Italy", subtopics = listOf("Napoleonic Code 1804", "Vienna Congress 1815", "Unification of Germany & Italy", "Balkans"),
            explanation = "Otto von Bismarck unified Germany via 'blood and iron' across three wars (1871 Kaiser William I). Cavour and Garibaldi unified Italy (1861 Victor Emmanuel II).",
            example = "Allegories like Marianne (France) and Germania (Germany) personified the nation.",
            definitions = listOf("Zollverein: German customs union formed in 1834 abolishing tariff barriers."),
            formulas = listOf("1861 Italy Unified | 1871 Germany Unified"),
            ncertQ = "Briefly trace the process of German unification.",
            ncertSol = "After 1848 liberal failure, Prussia led unification under Chief Minister Otto von Bismarck. Three wars over 7 years against Austria, Denmark, and France ended in Prussian victory, proclaiming William I Emperor at Versailles in 1871.",
            importantQs = listOf("What steps did French revolutionaries take to create a sense of collective identity?"),
            revision = "Balkan nationalist tensions became a major trigger for WWI in 1914.",
            practiceQs = listOf("Explain the role of Giuseppe Mazzini in Italian nationalism.")
        ),
        quickChapter("c10_sst_hist_2", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.HISTORY, 2, "Nationalism in India",
            intro = "Covers Gandhi's Satyagraha, Rowlatt Act & Jallianwala Bagh, Non-Cooperation Movement (1920), Civil Disobedience & Dandi March (1930), and Poona Pact.",
            topicTitle = "Non-Cooperation & Civil Disobedience", subtopics = listOf("Champaran, Kheda, Ahmedabad", "Khilafat & NCM", "Salt March 1930", "Collective Belonging"),
            explanation = "NCM (1921) involved surrendering titles and boycotting foreign goods; called off after Chauri Chaura (1922). CDM (1930) broke colonial laws starting with Salt Satyagraha.",
            example = "Abanindranath Tagore painted Bharat Mata and Bankim Chandra Chattopadhyay wrote Vande Mataram inspiring unity.",
            definitions = listOf("Satyagraha: Non-violent insistence on truth.", "Poona Pact (1932): Reserved seats for Depressed Classes within general electorate."),
            formulas = listOf("1919 Jallianwala → 1920 NCM → 1929 Purna Swaraj → 1930 Dandi March"),
            ncertQ = "Why did Gandhiji choose salt as a powerful symbol to unite the nation?",
            ncertSol = "Salt was consumed by rich and poor alike, making the British salt monopoly and tax universally hated and relatable across all classes.",
            importantQs = listOf("Compare Non-Cooperation and Civil Disobedience Movements."),
            revision = "Lahore Congress (Dec 1929) under Jawaharlal Nehru declared Purna Swaraj (26 Jan 1930).",
            practiceQs = listOf("Why did political leaders differ sharply over the question of separate electorates?")
        ),
        quickChapter("c10_sst_hist_3", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.HISTORY, 3, "The Making of a Global World",
            intro = "Examines pre-modern Silk Routes, food travels, conquest/disease (smallpox in Americas), and global trade links.",
            topicTitle = "Pre-modern Globalisation & Silk Routes", subtopics = listOf("Silk Routes", "Food travels (potatoes, maize)", "Conquest & Disease"),
            explanation = "Long before modern era, Silk Routes linked Asia, Europe, and North Africa for silk, spices, pottery, gold, and cultural/religious exchange.",
            example = "Potatoes, chillies, and tomatoes arrived in Europe/Asia from the Americas after Columbus.",
            definitions = listOf("Silk Routes: Ancient overland and maritime trade networks linking China to the Mediterranean."),
            formulas = listOf("Pre-modern Trade = Goods + Culture + Ideas + Crops"),
            ncertQ = "Explain how the global transfer of disease in the pre-modern world helped in the colonisation of the Americas.",
            ncertSol = "Native Americans had no immunity against European smallpox; it decimated entire communities ahead of Spanish armies, easing conquest.",
            importantQs = listOf("Give two examples of different types of global exchanges before the 17th century."),
            revision = "Note: For Board exams, CBSE assesses pre-modern world sections (1 to 1.3).",
            practiceQs = listOf("How did Silk Routes link the world culturally?")
        ),
        quickChapter("c10_sst_hist_4", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.HISTORY, 4, "The Age of Industrialisation",
            intro = "Explores proto-industrialisation, Steam & Spinning Jenny, Indian weavers under East India Company, and early Indian factories.",
            topicTitle = "Industrial Growth in Britain & India", subtopics = listOf("Proto-industrialisation", "Gomasthas", "Manchester in India", "Swadeshi advertisements"),
            explanation = "Before factories, merchants organised rural production (proto-industrialisation). In India, Gomasthas supervised weavers while Manchester imports hurt local textiles.",
            example = "Dwarkanath Tagore, Dinshaw Petit, and Jamsetjee Tata pioneered Indian industrial enterprises.",
            definitions = listOf("Proto-industrialisation: Pre-factory large-scale rural production for international markets."),
            formulas = listOf("First Cotton Mill in Bombay: 1854 | First Jute Mill in Bengal: 1855"),
            ncertQ = "Why did some industrialists in 19th-century Europe prefer hand labour over machines?",
            ncertSol = "Labour was cheap and abundant, industries had seasonal demand, and intricate/unique luxury designs could only be made by hand.",
            importantQs = listOf("Who were jobbers and what were their functions?"),
            revision = "Indian nationalists used images of gods/goddesses and 'Made in India' labels to promote Swadeshi goods.",
            practiceQs = listOf("How did WWI boost Indian industrial production?")
        ),
        quickChapter("c10_sst_hist_5", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.HISTORY, 5, "Print Culture and the Modern World",
            intro = "Traces printing from China & Gutenberg's press to Reformation, print revolution in India, and women/reformers.",
            topicTitle = "Gutenberg to Indian Print Culture", subtopics = listOf("Woodblock printing", "Gutenberg 1448", "Print & Social Reform in India", "Vernacular Press Act 1878"),
            explanation = "Gutenberg's movable metal type press revolutionised Europe, spreading Renaissance & Reformation ideas. In India, print enabled debates on sati, caste, and women's education.",
            example = "Rashsundari Debi secretly learned to read and wrote 'Amar Jiban' (1876), the first full-length Bengali autobiography.",
            definitions = listOf("Vernacular Press Act (1878): Colonial law empowering government to censor Indian-language newspapers."),
            formulas = listOf("Woodblock (China) → Gutenberg Press (Europe) → Serampore & Indian Press"),
            ncertQ = "What did the spread of print culture in 19th-century India mean to women?",
            ncertSol = "Women's schools opened, journals published women's writings, and authors like Tarabai Shinde and Pandita Ramabai challenged patriarchal injustice.",
            importantQs = listOf("Why did Martin Luther say 'Printing is the ultimate gift of God'?"),
            revision = "Jyotiba Phule wrote 'Gulamgiri' (1871) against the caste system.",
            practiceQs = listOf("Explain how print culture assisted the growth of nationalism in India.")
        ),

        // Geography Class 10
        quickChapter("c10_sst_geo_1", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 1, "Resources and Development",
            intro = "Covers sustainable development, Rio Earth Summit (Agenda 21), resource planning, land degradation, and India's 6 major soil types.",
            topicTitle = "Resource Planning & Soils of India", subtopics = listOf("Alluvial, Black, Red & Yellow, Laterite, Arid, Forest soils", "Soil conservation"),
            explanation = "Alluvial soil is most fertile (Northern Plains); Black (Regur) soil retains moisture ideal for cotton; Laterite forms under heavy tropical rain leaching.",
            example = "Contour ploughing, terrace farming, shelter belts, and strip cropping prevent soil erosion.",
            definitions = listOf("Sustainable Development: Development without harming environment or compromising future needs."),
            formulas = listOf("3 Steps of Planning: Survey/Map → Tech/Skill/Institution → Align with National Plan"),
            ncertQ = "Name three states having black soil and the crop mainly grown in it.",
            ncertSol = "Maharashtra, Madhya Pradesh, and Gujarat. The crop mainly grown is Cotton.",
            importantQs = listOf("Distinguish between Khadar and Bhangar alluvial soils."),
            revision = "Agenda 21 was adopted at the 1992 Rio de Janeiro Earth Summit.",
            practiceQs = listOf("Suggest three measures to solve the problem of land degradation in India.")
        ),
        quickChapter("c10_sst_geo_2", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 2, "Forest and Wildlife Resources",
            intro = "Examines biodiversity conservation, Wildlife Protection Act 1972, Project Tiger, Reserved/Protected/Unclassed forests, and community movements.",
            topicTitle = "Conservation & Community Role", subtopics = listOf("Reserved vs Protected Forests", "Joint Forest Management (JFM)", "Chipko & Beej Bachao"),
            explanation = "Communities like Bishnois of Rajasthan, Chipko activists in Himalayas, and JFM in Odisha play a vital role alongside government sanctuaries.",
            example = "Sacred Groves preserve virgin forest patches protected by local tribal beliefs.",
            definitions = listOf("Joint Forest Management (1988): Partnership between local village institutions and Forest Department."),
            formulas = listOf("Reserved + Protected = Permanent Forest Estates"),
            ncertQ = "Describe how communities have conserved and protected forests and wildlife in India.",
            ncertSol = "Sariska villagers fought mining via Wildlife Act; Bhairodev Dakav 'Sonchuri' in Alwar banned hunting; Chipko movement stopped tree felling.",
            importantQs = listOf("Distinguish between Reserved, Protected, and Unclassed forests."),
            revision = "Project Tiger was launched in 1973 to save dwindling tiger populations.",
            practiceQs = listOf("Why do we need to conserve our forests and wildlife?")
        ),
        quickChapter("c10_sst_geo_3", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 3, "Water Resources",
            intro = "Analyses water scarcity, Multi-purpose River Valley Projects (dams), pros & cons, and traditional rainwater harvesting.",
            topicTitle = "Dams & Rainwater Harvesting", subtopics = listOf("Causes of water scarcity", "Bhakra Nangal & Hirakud", "Tankas, Khadins, Bamboo Drip"),
            explanation = "Dams integrate irrigation, hydroelectricity, and flood control, yet face criticism over displacement and aquatic disruption. Rooftop rainwater harvesting is mandatory in Tamil Nadu.",
            example = "In Meghalaya, a 200-year-old bamboo drip irrigation system taps hill springs efficiently.",
            definitions = listOf("Tankas: Underground rainwater storage tanks in arid Rajasthan (Bikaner, Phalodi)."),
            formulas = listOf("Jal Jeevan Mission → Piped potable water to every rural household"),
            ncertQ = "Compare the advantages and disadvantages of multi-purpose river projects.",
            ncertSol = "Advantages: Irrigation, electricity, flood control, navigation. Disadvantages: Submergence of forests/villages, displacement, sedimentation, interstate water disputes.",
            importantQs = listOf("How is rainwater harvesting carried out in semi-arid regions of Rajasthan?"),
            revision = "Jawaharlal Nehru called dams the 'Temples of Modern India'.",
            practiceQs = listOf("Explain how over-exploitation causes water scarcity even in areas with ample water.")
        ),
        quickChapter("c10_sst_geo_4", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 4, "Agriculture",
            intro = "Covers farming types (Primitive, Intensive, Commercial), three cropping seasons (Rabi, Kharif, Zaid), major food/non-food crops, and reforms.",
            topicTitle = "Cropping Seasons & Major Crops", subtopics = listOf("Rabi, Kharif, Zaid", "Rice, Wheat, Millets, Cotton, Tea, Sugarcane", "Institutional Reforms"),
            explanation = "Rice (Kharif) needs >25°C and >100 cm rain; Wheat (Rabi) needs cool growing season and bright sunshine at ripening.",
            example = "Pulses (tur, urad, moong) are leguminous crops that fix atmospheric nitrogen to restore soil fertility.",
            definitions = listOf("Zaid Season: Short summer season between Rabi and Kharif (watermelon, cucumber, fodder)."),
            formulas = listOf("Kharif (June-Oct) | Rabi (Oct-Apr) | Zaid (Mar-Jun)"),
            ncertQ = "Suggest the initiative taken by the government to ensure increase in agricultural production.",
            ncertSol = "Land consolidation, abolition of zamindari, Green & White Revolutions, Crop Insurance, Kissan Credit Card (KCC), and Minimum Support Price (MSP).",
            importantQs = listOf("Describe geographical conditions required for growth of Rice and Tea."),
            revision = "Millets (Jowar, Bajra, Ragi) are coarse grains with very high nutritional value.",
            practiceQs = listOf("Distinguish between primitive subsistence farming and commercial farming.")
        ),
        quickChapter("c10_sst_geo_5", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 5, "Minerals and Energy Resources",
            intro = "Studies modes of mineral occurrence, ferrous/non-ferrous minerals (Iron ore, Manganese, Bauxite, Copper), coal, petroleum, and renewable energy.",
            topicTitle = "Minerals & Renewable Energy", subtopics = listOf("Iron ore belts", "Conventional vs Non-conventional energy", "Conservation of minerals"),
            explanation = "Minerals are finite and non-renewable. Solar, wind, biogas, tidal, and geothermal energy offer clean sustainable alternatives.",
            example = "Odisha is the largest Bauxite (aluminium ore) producing state (Panchpatmali deposits).",
            definitions = listOf("Rat-hole Mining: Narrow tunnel coal mining in Meghalaya (banned by NGT)."),
            formulas = listOf("Conventional: Coal, Petroleum, Natural Gas | Non-conventional: Solar, Wind, Biogas"),
            ncertQ = "Why do we need to conserve mineral resources?",
            ncertSol = "Geological mineral formation takes millions of years while consumption is rapid; continued extraction increases costs and lowers ore grade.",
            importantQs = listOf("Why do you think solar energy has a bright future in India?"),
            revision = "Mumbai High, Gujarat, and Assam are India's key petroleum-producing regions.",
            practiceQs = listOf("Differentiate between ferrous and non-ferrous minerals with examples.")
        ),
        quickChapter("c10_sst_geo_6", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 6, "Manufacturing Industries",
            intro = "Explains importance of manufacturing, industrial location, agro-based (textiles, sugar) & mineral-based (iron-steel, IT/electronics) industries, and pollution control.",
            topicTitle = "Industrial Classification & Pollution", subtopics = listOf("Agro vs Mineral-based", "Chhotanagpur Iron & Steel belt", "NTPC environmental practices"),
            explanation = "Manufacturing adds value to raw materials, modernises agriculture, and creates non-farm jobs. Chhotanagpur plateau concentrates iron & steel due to nearby coal, iron ore, and cheap labour.",
            example = "Bengaluru is known as the electronic capital of India.",
            definitions = listOf("Agglomeration Economies: Industries clustering near urban centres to share infrastructure & services."),
            formulas = listOf("4 Pollution Types: Air, Water, Land, Noise"),
            ncertQ = "How do industries pollute the environment and how can environmental degradation be reduced?",
            ncertSol = "They emit toxic gases, discharge chemical effluents, and create noise. Control measures include treating effluents in 3 stages, recycling water, electrostatic precipitators, and acoustic silencers.",
            importantQs = listOf("Why is the cotton textile industry concentrated in Maharashtra and Gujarat?"),
            revision = "Agriculture and industry move hand in hand, not exclusive of each other.",
            practiceQs = listOf("Explain why Chhotanagpur plateau has maximum concentration of iron and steel industries.")
        ),
        quickChapter("c10_sst_geo_7", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.GEOGRAPHY, 7, "Lifelines of National Economy",
            intro = "Covers roadways, railways, pipelines, waterways, airways, communication, and international trade & tourism (map-work integrated in CBSE curriculum).",
            topicTitle = "Transport & Trade Networks", subtopics = listOf("Golden Quadrilateral", "Railways & Pipelines", "Major Seaports"),
            explanation = "Roadways provide door-to-door service and link hilly terrain; waterways are the cheapest and most fuel-efficient mode for bulky goods.",
            example = "HVJ (Hazira-Vijaipur-Jagdishpur) pipeline connects Mumbai High/Bassein gas fields to northern fertilizer & power plants.",
            definitions = listOf("Balance of Trade: Difference between a country's exports and imports."),
            formulas = listOf("Road + Rail + Pipeline + Water + Air = Economic Lifelines"),
            ncertQ = "Why is road transport more useful than rail transport in India?",
            ncertSol = "Lower construction cost, ability to traverse dissected/hilly terrain, economical for short distances & small loads, and door-to-door connectivity.",
            importantQs = listOf("Name the major ports on the East and West coasts of India."),
            revision = "Note: For CBSE Class 10 board exams, map-work from Lifelines (Major Ports & International Airports) is assessed.",
            practiceQs = listOf("Why is air travel preferred in north-eastern states?")
        ),

        // Political Science Class 10
        quickChapter("c10_sst_pol_1", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.POLITICAL_SCIENCE, 1, "Power-sharing",
            intro = "Compares Belgium's accommodating power-sharing with Sri Lanka's majoritarianism, and outlines horizontal, vertical, social, and coalition power-sharing.",
            topicTitle = "Belgium vs Sri Lanka & Forms", subtopics = listOf("Majoritarianism in Sri Lanka", "Belgian Model", "Horizontal & Vertical sharing"),
            explanation = "Power-sharing is desirable for both prudential (reduces conflict, ensures stability) and moral (true spirit of democracy) reasons.",
            example = "Horizontal sharing: Legislature, Executive, Judiciary check and balance each other.",
            definitions = listOf("Checks and Balances: System where each organ of government checks the others."),
            formulas = listOf("Horizontal (Organs) | Vertical (Federal Levels) | Social Groups | Political Parties"),
            ncertQ = "State one prudential reason and one moral reason for power-sharing with an example.",
            ncertSol = "Prudential: Prevents social conflict and civil war (e.g., Belgium's equal Dutch/French representation). Moral: Citizens have a right to be consulted on how they are governed (e.g., Panchayati Raj).",
            importantQs = listOf("How did Sri Lankan Tamils feel alienated after the 1956 Act?"),
            revision = "Brussels has a separate government with equal representation for French and Dutch speakers.",
            practiceQs = listOf("Distinguish between horizontal and vertical power sharing.")
        ),
        quickChapter("c10_sst_pol_2", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.POLITICAL_SCIENCE, 2, "Federalism",
            intro = "Explains Coming Together vs Holding Together federations, Three Lists (Union, State, Concurrent), linguistic states, and 1992 Panchayati Raj decentralisation.",
            topicTitle = "Indian Federalism & Decentralisation", subtopics = listOf("Union, State, Concurrent Lists", "Linguistic States & Language Policy", "1992 Constitutional Amendment"),
            explanation = "India is a 'Holding Together' federation. The 1992 amendment mandated regular local elections, 1/3rd seats reserved for women, and State Election Commissions.",
            example = "Defence & Banking are in Union List; Police & Agriculture in State List; Education & Forests in Concurrent List.",
            definitions = listOf("Residuary Subjects: New subjects like IT/cyber law handled by Union Parliament."),
            formulas = listOf("3 Tiers: Union Govt + State Govt + Local Govt (Panchayats/Municipalities)"),
            ncertQ = "State any three steps taken in 1992 to make the third-tier of democracy more powerful and effective.",
            ncertSol = "1) Mandatory regular elections to local bodies. 2) Reservation for SC, ST, OBC and at least 1/3rd seats for women. 3) Independent State Election Commission & state revenue sharing.",
            importantQs = listOf("Distinguish between 'Coming Together' and 'Holding Together' federations."),
            revision = "Hindi is an official language (alongside 22 Scheduled Languages), NOT a forced single national language.",
            practiceQs = listOf("What makes India a federal country?")
        ),
        quickChapter("c10_sst_pol_3", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.POLITICAL_SCIENCE, 3, "Gender, Religion and Caste",
            intro = "Analyses feminist movements, secularism vs communalism, and caste inequalities & politics in India.",
            topicTitle = "Secularism, Gender & Caste in Politics", subtopics = listOf("Sexual division of labour", "Nari Shakti Vandan Adhiniyam", "Secular State provisions", "Caste in politics vs Politics in caste"),
            explanation = "India is a secular state with no official religion; the Constitution prohibits religious discrimination and guarantees freedom of religion.",
            example = "Panchayati Raj reserves one-third of seats for women, increasing grassroots female leadership.",
            definitions = listOf("Feminist: Person believing in equal rights and opportunities for women and men."),
            formulas = listOf("Equal Remuneration Act 1976: Equal wages for equal work."),
            ncertQ = "State different forms of communal politics with one example each.",
            ncertSol = "1) Everyday religious prejudices/stereotypes. 2) Quest for majoritarian political dominance. 3) Political mobilisation using sacred symbols. 4) Communal riots/violence.",
            importantQs = listOf("Mention three constitutional provisions that make India a secular state."),
            revision = "Caste alone cannot win elections because no constituency has a single-caste majority.",
            practiceQs = listOf("Explain any three factors showing caste inequalities still persist in India.")
        ),
        quickChapter("c10_sst_pol_4", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.POLITICAL_SCIENCE, 4, "Political Parties",
            intro = "Covers functions & necessity of political parties, party systems, National vs State parties, challenges, and party reforms.",
            topicTitle = "Party Systems, Challenges & Reforms", subtopics = listOf("7 Functions of Parties", "National vs State party criteria", "4 Challenges", "Anti-defection & Reforms"),
            explanation = "Parties contest elections, form policies, make laws, run governments, and act as opposition. Key challenges: lack of internal democracy, dynastic succession, money/muscle power, lack of meaningful choice.",
            example = "A party winning 6% Lok Sabha votes (or assembly votes in 4 states) + 4 Lok Sabha seats becomes a National Party.",
            definitions = listOf("Partisan: Strongly committed to a party or faction.", "Defection: Changing party allegiance after winning election."),
            formulas = listOf("3 Components: Leaders + Active Members + Followers"),
            ncertQ = "Suggest some reforms to strengthen parties so that they perform their functions well.",
            ncertSol = "Anti-defection law, mandatory income-tax & affidavit filings on assets/criminal cases, internal organisational elections, and state funding of elections.",
            importantQs = listOf("What are the various challenges faced by political parties?"),
            revision = "India follows a Multi-Party System reflecting its vast social and regional diversity.",
            practiceQs = listOf("State the criteria for a party to be recognised as a State Party.")
        ),
        quickChapter("c10_sst_pol_5", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.POLITICAL_SCIENCE, 5, "Outcomes of Democracy",
            intro = "Evaluates democracy on accountability, economic growth & inequality reduction, social diversity accommodation, and citizen dignity.",
            topicTitle = "Accountability, Equality & Dignity", subtopics = listOf("Accountable, Responsive & Legitimate", "Dignity of women & disadvantaged", "Transparency (RTI)"),
            explanation = "Though democracies take slightly more time due to deliberation, decisions are more acceptable and transparent (Right to Information).",
            example = "Democracy's continuous public complaints actually prove its success—citizens become aware and expect accountability.",
            definitions = listOf("Legitimate Government: People's own elected government."),
            formulas = listOf("Democratic Outcome = Legitimacy + Dignity + Peaceful Diversity"),
            ncertQ = "How does democracy produce an accountable, responsive and legitimate government?",
            ncertSol = "Regular free elections, parliamentary debate, RTI transparency, and public accountability force rulers to respond to citizens' needs.",
            importantQs = listOf("What are the conditions under which democracies accommodate social diversities?"),
            revision = "Democracy ensures political equality (1 vote each) even when economic inequality remains a challenge.",
            practiceQs = listOf("Why is democracy better than dictatorship despite slower decision-making?")
        ),

        // Economics Class 10
        quickChapter("c10_sst_eco_1", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.ECONOMICS, 1, "Development",
            intro = "Explores diverse development goals, Per Capita Income vs Human Development Index (HDI), public facilities, and sustainability.",
            topicTitle = "Income, HDI & Sustainability", subtopics = listOf("Conflicting goals", "World Bank PCI vs UNDP HDI", "BMI & Infant Mortality Rate"),
            explanation = "Money cannot buy pollution-free environment or infection protection. Kerala has lower per capita income than Haryana yet higher literacy and lower IMR due to strong public facilities.",
            example = "UNDP HDI compares countries using Per Capita Income, Life Expectancy, and Literacy/Schooling.",
            definitions = listOf("Infant Mortality Rate (IMR): Deaths of children under age 1 per 1000 live births.", "BMI: Weight(kg) / Height(m)²."),
            formulas = listOf("Per Capita Income = Total National Income / Total Population"),
            ncertQ = "Why is the issue of sustainability important for development?",
            ncertSol = "Overuse of groundwater and fossil fuels exhausts resources needed by future generations and causes environmental degradation.",
            importantQs = listOf("Why do different people have different developmental goals?"),
            revision = "Public facilities (schools, PDS, hospitals) are cheaper and better when provided collectively.",
            practiceQs = listOf("Differentiate between World Bank and UNDP criteria for measuring development.")
        ),
        quickChapter("c10_sst_eco_2", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.ECONOMICS, 2, "Sectors of the Indian Economy",
            intro = "Compares Primary, Secondary, and Tertiary sectors, GDP calculation, Organised vs Unorganised sectors, and Public vs Private sectors.",
            topicTitle = "GDP, Tertiary Growth & Employment", subtopics = listOf("Final goods vs Intermediate goods", "Underemployment", "Organised vs Unorganised protection"),
            explanation = "Only final goods and services are counted in GDP to avoid double counting. Over 50% workers remain in Primary sector despite its smaller GDP share, showing disguised unemployment.",
            example = "Flour sold to a biscuit factory is intermediate; biscuits sold to a consumer are final goods.",
            definitions = listOf("GDP: Value of all final goods & services produced within a country in a year."),
            formulas = listOf("GDP = Primary + Secondary + Tertiary (Final Value)"),
            ncertQ = "Explain the objective of implementing MGNREGA 2005.",
            ncertSol = "To guarantee 100 days of wage employment per year in rural areas (or unemployment allowance if work isn't provided within 15 days), reducing rural underemployment.",
            importantQs = listOf("Why is the Tertiary sector becoming so important in India?"),
            revision = "Workers in unorganised sector need minimum wage enforcement, safety, and affordable credit.",
            practiceQs = listOf("Distinguish between Public and Private sectors with examples.")
        ),
        quickChapter("c10_sst_eco_3", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.ECONOMICS, 3, "Money and Credit",
            intro = "Covers barter & double coincidence of wants, modern money, RBI supervision, formal vs informal credit, collateral, and Self-Help Groups (SHGs).",
            topicTitle = "RBI, Formal/Informal Credit & SHGs", subtopics = listOf("Demand Deposits & Cheques", "Terms of Credit", "Formal vs Informal Lenders", "Self-Help Groups"),
            explanation = "RBI supervises formal banks, sets cash reserves, and ensures loans reach small farmers/businesses—not just rich borrowers. SHGs pool member savings to offer collateral-free loans.",
            example = "Grameen Bank in Bangladesh (founded by Prof. Muhammad Yunus) pioneered micro-credit for poor rural women.",
            definitions = listOf("Collateral: Asset borrower owns and uses as guarantee to lender.", "Double Coincidence of Wants: Both parties agree to buy & sell each other's goods."),
            formulas = listOf("Terms of Credit = Interest Rate + Collateral + Documentation + Repayment Mode"),
            ncertQ = "Why should formal sector credit expand in India, especially in rural areas?",
            ncertSol = "Informal lenders charge exorbitant interest pushing poor borrowers into a debt trap. Cheap and affordable formal credit raises incomes and encourages enterprise.",
            importantQs = listOf("How do Self-Help Groups (SHGs) help rural poor borrowers?"),
            revision = "Cheap and affordable credit is crucial for the country's development.",
            practiceQs = listOf("How does the Reserve Bank of India supervise the functioning of banks?")
        ),
        quickChapter("c10_sst_eco_4", NcertSubject.SOCIAL_SCIENCE, SocialScienceDiscipline.ECONOMICS, 4, "Globalisation and the Indian Economy",
            intro = "Explains MNC production networks, foreign trade & investment, factors enabling globalisation (technology & liberalisation), and WTO.",
            topicTitle = "MNCs, Technology & Liberalisation", subtopics = listOf("MNC strategies", "IT & Transport Revolution", "1991 Liberalisation & Trade Barriers"),
            explanation = "Globalisation is rapid integration between countries driven by MNCs, fast transport/IT, and removal of trade barriers (liberalisation since 1991).",
            example = "An MNC designs products in the US, manufactures components in China, assembles in Mexico/Eastern Europe, and runs customer care in India.",
            definitions = listOf("Liberalisation: Removing government-imposed trade barriers or restrictions.", "Trade Barrier: Tax on imports (like customs duty) regulating foreign trade."),
            formulas = listOf("Globalisation Drivers = MNCs + IT/Transport Tech + Liberalisation"),
            ncertQ = "What is the role of IT and communication technology in stimulating globalisation?",
            ncertSol = "Telecommunication, internet, and satellite links allow instant global data transfer, remote service delivery (BPOs/software), and e-banking at negligible cost.",
            importantQs = listOf("How did India's 1991 liberalisation policy change Indian markets?"),
            revision = "Note: For Class 10 CBSE board exams, 'What is Globalisation?' and 'Factors that have enabled Globalisation' are the core focus.",
            practiceQs = listOf("Why did the Indian government put barriers to foreign trade after Independence, and why remove them in 1991?")
        ),

        // ==================== ENGLISH (CLASS 10 - FIRST FLIGHT & FOOTPRINTS) ====================
        quickChapter("c10_eng_1", NcertSubject.ENGLISH, num = 1, title = "First Flight: A Letter to God & Nelson Mandela",
            intro = "G.L. Fuentes's poignant story of Lencho's unshakeable faith, paired with Nelson Mandela's historic account of overcoming apartheid.",
            topicTitle = "Faith, Irony & True Freedom", subtopics = listOf("Postmaster's kindness & Irony", "Mandela's Twin Obligations", "Courage as triumph over fear"),
            explanation = "Lencho ironically calls the kind postal employees 'a bunch of crooks' when he receives 70 pesos instead of 100. Mandela explains both oppressor and oppressed need liberation.",
            example = "Mandela defines courage not as absence of fear, but the triumph over it.",
            definitions = listOf("Situational Irony: Outcome is opposite to expectation (helpers suspected as thieves).", "Apartheid: Racial segregation system."),
            formulas = listOf("Twin Obligations: Family + Country/Community"),
            ncertQ = "What did Mandela mean by 'the oppressor must be liberated just as surely as the oppressed'?",
            ncertSol = "An oppressor is imprisoned by hatred, prejudice, and narrow-mindedness; both sides lose their humanity under tyranny.",
            importantQs = listOf("Why did the postmaster send money to Lencho and sign it 'God'?"),
            revision = "Paired poems: Dust of Snow & Fire and Ice (Robert Frost), A Tiger in the Zoo.",
            practiceQs = listOf("Explain the central symbolism of 'Fire' and 'Ice' in Frost's poem.")
        ),
        quickChapter("c10_eng_2", NcertSubject.ENGLISH, num = 2, title = "First Flight: From the Diary of Anne Frank & Madam Rides the Bus",
            intro = "Anne Frank's honest teenage reflections in hiding and Valliammai's curious, independent first bus journey to town.",
            topicTitle = "Inner Voice & Coming of Age", subtopics = listOf("'Paper has more patience than people'", "Mr. Keesing's essay", "Valli's maturity facing death"),
            explanation = "Anne turns Mr. Keesing's punishment essay into humorous verse proving talking is a student's trait. Valli learns life's fragile reality seeing the dead cow on her return trip.",
            example = "Valli refuses the conductor's free cold drink, showing self-respect and dignity.",
            definitions = listOf("Diary Entry: First-person confessional record of thoughts and events."),
            formulas = listOf("Theme: Innocence → Experience → Self-Discovery"),
            ncertQ = "Why did Anne say 'Paper has more patience than people'?",
            ncertSol = "Because she had no close confidante to share her deepest feelings without judgement, and paper listens silently without getting bored.",
            importantQs = listOf("How did Valli plan and save for her bus ride?"),
            revision = "Also review 'Two Stories about Flying', 'Glimpses of India', 'The Sermon at Benares', and 'The Proposal'.",
            practiceQs = listOf("What lesson did Kisa Gotami learn from the Buddha in 'The Sermon at Benares'?")
        ),
        quickChapter("c10_eng_3", NcertSubject.ENGLISH, num = 3, title = "Footprints Without Feet: Triumph of Surgery, Necklace & Bholi",
            intro = "Essential supplementary reader stories covering Tricki's recovery, Matilda Loisel's vanity, and Sulekha's (Bholi's) empowering education.",
            topicTitle = "Character Transformations", subtopics = listOf("Dr. Herriot's common-sense cure", "Matilda's irony of 10 years", "Bholi's transformation via her teacher"),
            explanation = "Education gives Bholi the courage to reject greedy Bishamber's dowry demand and choose to serve her parents as a teacher.",
            example = "Matilda suffers 10 years of poverty to replace a diamond necklace that turned out to be worth only 500 francs.",
            definitions = listOf("Satire & Irony: Exposing vanity and social greed through unexpected twists."),
            formulas = listOf("Bholi's Arc: Stammering neglected child → Confident educated woman"),
            ncertQ = "How did Bholi's teacher play an important role in changing the course of her life?",
            ncertSol = "Unlike others who mocked her, the teacher spoke kindly, encouraged her to overcome her stammer, and instilled self-confidence and courage to fight injustice.",
            importantQs = listOf("Why was it a 'triumph of surgery' for Mrs. Pumphrey, though no operation was done?"),
            revision = "Also revise 'The Thief's Story' (Hari Singh & Anil) and 'The Making of a Scientist' (Richard Ebright).",
            practiceQs = listOf("What qualities made Richard Ebright a successful scientist?")
        ),

        // ==================== HINDI (CLASS 10 - KSHITIJ-2 & KRITIKA-2) ====================
        quickChapter("c10_hin_1", NcertSubject.HINDI, num = 1, title = "क्षितिज-2 काव्य: सूरदास के पद, राम-लक्ष्मण-परशुराम संवाद, उत्साह",
            intro = "सूरदास के भ्रमरगीत पद, तुलसीदास का रामचरितमानस प्रसंग और निराला की क्रांतिकारी कविता 'उत्साह'।",
            topicTitle = "भक्ति, वीर-हास्य संवाद और नवचेतना", subtopics = listOf("गोपियों का वाक्चातुर्य व व्यंग्य", "लक्ष्मण-परशुराम संवाद", "बादल क्रांति का प्रतीक"),
            explanation = "सूरदास के पदों में गोपियाँ उद्धव के योग संदेश की तुलना कड़वी ककड़ी से करती हैं। निराला 'उत्साह' में बादलों का आह्वान नवनिर्माण व क्रांति के लिए करते हैं।",
            example = "'हरि हैं राजनीति पढ़ि आए' में गोपियों का श्रीकृष्ण पर व्यंग्य सगुण प्रेम की विजय दर्शाता है।",
            definitions = listOf("व्यंग्य: कटाक्षपूर्ण कथन।", "अतिशयोक्ति: बात को बढ़ा-चढ़ाकर कहना।"),
            formulas = listOf("ब्रजभाषा (सूरदास) | अवधी (तुलसीदास) | खड़ी बोली (निराला)"),
            ncertQ = "गोपियों ने उद्धव से योग की शिक्षा कैसे लोगों को देने की बात कही है?",
            ncertSol = "जिनके मन चंचल हैं और चकरी की तरह भटकते रहते हैं, उन्हें योग की आवश्यकता है; गोपियों का मन तो श्रीकृष्ण के अनन्य प्रेम में स्थिर है।",
            importantQs = listOf("परशुराम के क्रोध करने पर लक्ष्मण ने धनुष के टूट जाने के लिए कौन-कौन से तर्क दिए?"),
            revision = "कवि जयशंकर प्रसाद (आत्मकथ्य), नागार्जुन (यह दंतुरित मुसकान) व मंगलेश डबराल (संगतकार) का भी अभ्यास करें।",
            practiceQs = listOf("संगतकार की भूमिका मुख्य गायक के लिए क्यों महत्वपूर्ण होती है?")
        ),
        quickChapter("c10_hin_2", NcertSubject.HINDI, num = 2, title = "क्षितिज-2 गद्य: नेताजी का चश्मा, बालगोबिन भगत, लखनवी अंदाज़",
            intro = "स्वयं प्रकाश की देशभक्ति कहानी, रामवृक्ष बेनीपुरी का रेखाचित्र 'बालगोबिन भगत' और यशपाल का व्यंग्य 'लखनवी अंदाज़'।",
            topicTitle = "सच्ची देशभक्ति एवं मानवीय पाखंड पर प्रहार", subtopics = listOf("कैप्टन चश्मेवाला व सरकंडे का चश्मा", "भगत जी की रूढ़ि-विरोधी जीवनशैली", "नवाब साहब का दिखावा"),
            explanation = "बच्चों द्वारा नेताजी की मूर्ति पर सरकंडे का चश्मा लगाना सिद्ध करता है कि नई पीढ़ी में भी देशभक्ति जीवित है। बालगोबिन भगत ने पुत्रवधू के पुनर्विवाह द्वारा सामाजिक रूढ़ियाँ तोड़ीं।",
            example = "नवाब साहब का खीरा सूँघकर खिड़की से बाहर फेंक देना बिना तथ्य के कहानी लिखने की नई परंपरा पर व्यंग्य है।",
            definitions = listOf("रेखाचित्र: शब्दों द्वारा किसी व्यक्ति के व्यक्तित्व का सजीव चित्रण।"),
            formulas = listOf("संदेश: आडंबर नहीं, कर्म और संवेदना ही महान बनाते हैं।"),
            ncertQ = "सेनानी न होते हुए भी चश्मेवाले को लोग कैप्टन क्यों कहते थे?",
            ncertSol = "उसके हृदय में देशभक्तों और नेताजी के प्रति अपार सम्मान व त्याग की भावना थी; वह बिना चश्मे की मूर्ति को देखकर आहत होता था।",
            importantQs = listOf("बालगोबिन भगत की कबीर के प्रति श्रद्धा किन रूपों में प्रकट हुई है?"),
            revision = "मन्नू भंडारी (एक कहानी यह भी), यतींद्र मिश्र (नौबतखाने में इबादत) और भदंत आनंद कौसल्यायन (संस्कृति) भी पाठ्यक्रम में हैं।",
            practiceQs = listOf("लेखक के अनुसार 'सभ्यता' और 'संस्कृति' में क्या अंतर है?")
        ),
        quickChapter("c10_hin_3", NcertSubject.HINDI, num = 3, title = "कृतिका-2: माता का अँचल, साना-साना हाथ जोड़ि, मैं क्यों लिखता हूँ",
            intro = "शिवपूजन सहाय का ग्रामीण बाल-संस्मरण, मधु कांकरिया का सिक्किम यात्रा-वृत्तांत और अज्ञेय का रचनात्मक निबंध।",
            topicTitle = "मातृ-स्नेह, प्रकृति एवं लेखन की अंतःप्रेरणा", subtopics = listOf("भोलानाथ का बचपन", "गंगटोक-युमथांग और श्रमजीवी पहाड़ी स्त्रियाँ", "आंतरिक विवशता"),
            explanation = "संकट के समय भोलानाथ पिता के प्यार के बावजूद माँ के आँचल में ही परम सुरक्षा पाता है। सिक्किम की यात्रा में लेखिका को प्रकृति के सौंदर्य के साथ पहाड़ी श्रमिकों का कठिन संघर्ष भी झकझोरता है।",
            example = "हिरोशिमा के अणु बम विस्फोट के अनुभूतिजन्य अनुभव ने अज्ञेय को कविता लिखने को विवश किया।",
            definitions = listOf("प्रत्यक्ष अनुभव बनाम अनुभूति: आँखों देखा दृश्य बनाम हृदय में गहराई से महसूस किया गया सत्य।"),
            formulas = listOf("मुख्य भाव: वात्सल्य, पर्यावरण संवेदनशीलता और कला की ईमानदारी।"),
            ncertQ = "बच्चे माता-पिता के प्रति अपने प्रेम को कैसे अभिव्यक्त करते हैं?",
            ncertSol = "बच्चे माता-पिता के साथ खेलकर, उनकी गोद में छिपकर, रूठकर-मनाकर और संकट में उनके पास दौड़कर अपना निश्छल प्रेम प्रकट करते हैं।",
            importantQs = listOf("मेहनतकश बादशाहों का शहर किस शहर को कहा गया है और क्यों?"),
            revision = "कृतिका-2 के सभी पाठों से 4 अंकों के मूल्यपरक प्रश्न बोर्ड परीक्षा में पूछे जाते हैं।",
            practiceQs = listOf("लेखक के अनुसार प्रत्यक्ष अनुभव की अपेक्षा अनुभूति लेखन में कैसे अधिक मदद करती है?")
        )
    )
}
