package com.example.data

object QuizQuestions {
    val questions = listOf(
        // Sequences Questions (all streams except literary have advanced, literary has simpler)
        QuizQuestion(
            id = "q_seq_1",
            unitId = "sequences",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "لتكن المتتالية (u_n) المعرفة بـ u_0 = 3 ومن أجل كل عدد طبيعي n: u_(n+1) = u_n + 4. عبارة حدها العام هي:",
            options = listOf(
                "u_n = 3 * 4^n",
                "u_n = 3 + 4n",
                "u_n = 4 + 3n",
                "u_n = (3 + 4)^n"
            ),
            correctOptionIndex = 1,
            explanation = "المتتالية حسابية لأنها تكتب من الشكل u_(n+1) = u_n + r حيث الأساس r = 4 والحد الأول u_0 = 3. القانون يقول: u_n = u_0 + n*r، إذن u_n = 3 + 4n."
        ),
        QuizQuestion(
            id = "q_seq_2",
            unitId = "sequences",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "إذا كانت المتتالية الهندسية (v_n) أساسها q = 1/2 وحدها الأول v_0 = 8. فإن نهاية v_n عند +∞ هي:",
            options = listOf(
                "النهاية هي +∞",
                "النهاية هي 8",
                "النهاية هي 0",
                "النهاية غير موجودة"
            ),
            correctOptionIndex = 2,
            explanation = "من أجل أي متتالية هندسية v_n = v_0 * q^n، إذا كان الأساس q محصوراً بين -1 و 1 (-1 < q < 1)، فإن نهاية q^n عند اللانهاية هي صفر. وبالتالي lim v_n = 8 * 0 = 0."
        ),
        QuizQuestion(
            id = "q_seq_3",
            unitId = "sequences",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "في متتالية حسابية (u_n)، لدينا u_1 + u_3 = 20. قيمة الحد u_2 تساوي:",
            options = listOf(
                "5",
                "10",
                "15",
                "20"
            ),
            correctOptionIndex = 1,
            explanation = "باستخدام قانون الوسط الحسابي لثلاثة حدود متعاقبة (u_1, u_2, u_3): لدينا u_1 + u_3 = 2 * u_2. وبما أن المجموع المعطى هو 20، فإن 2 * u_2 = 20، ومنه u_2 = 10."
        ),

        // Functions Questions
        QuizQuestion(
            id = "q_func_1",
            unitId = "functions",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "الدالة f(x) = (2x - 3) / (x - 1) معرفة على R - {1}. ما هي معادلة المستقيم المقارب الأفقي لمنحنيها بجوار اللانهاية؟",
            options = listOf(
                "x = 1",
                "y = 1",
                "y = 2",
                "y = -3"
            ),
            correctOptionIndex = 2,
            explanation = "المستقيم المقارب الأفقي نبحث عنه بحساب نهاية f(x) عند اللانهاية: نهاية دالة ناطقة هي نهاية الحد الأعلى درجة في البسط على الحد الأعلى درجة في المقام: lim (2x/x) = 2. إذن y = 2 هو المستقيم المقارب الأفقي."
        ),
        QuizQuestion(
            id = "q_func_2",
            unitId = "functions",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "إذا كانت مشتقة دالة f'(x) < 0 على مجال I، فإن الدالة f تكون على هذا المجال:",
            options = listOf(
                "متزايدة تماماً",
                "متناقصة تماماً",
                "ثابتة",
                "موجبة تماماً"
            ),
            correctOptionIndex = 1,
            explanation = "إشارة المشتقة تحدد اتجاه تغير الدالة: إذا كانت المشتقة سالبة تماماً f'(x) < 0 على مجال، فإن الدالة f متناقصة تماماً على هذا المجال."
        ),

        // Exp and Ln Questions
        QuizQuestion(
            id = "q_expln_1",
            unitId = "exp_ln",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "حل المعادلة e^(x - 1) = 1 في R هو:",
            options = listOf(
                "x = 0",
                "x = 1",
                "x = e",
                "المعادلة ليس لها حل"
            ),
            correctOptionIndex = 1,
            explanation = "نعلم أن e^0 = 1. إذن المعادلة تصبح: e^(x-1) = e^0 ، بمساواة الأسس: x - 1 = 0 ، ومنه x = 1."
        ),
        QuizQuestion(
            id = "q_expln_2",
            unitId = "exp_ln",
            streamIds = listOf("sc", "m", "mt", "ge"),
            text = "قيمة المقدار ln(e^3) - ln(√e) تساوي:",
            options = listOf(
                "2.5",
                "3.5",
                "2",
                "3 / √e"
            ),
            correctOptionIndex = 0,
            explanation = "نعلم من خواص الدالة اللوغاريتمية أن ln(e^x) = x ، إذن ln(e^3) = 3. وكذلك ln(√e) = ln(e^(1/2)) = 1/2. بعملية الطرح: 3 - 0.5 = 2.5."
        ),

        // Complex numbers Questions
        QuizQuestion(
            id = "q_complex_1",
            unitId = "complex",
            streamIds = listOf("sc", "m", "mt"),
            text = "طويلة العدد المركب z = 1 + i√3 تساوي:",
            options = listOf(
                "1",
                "2",
                "4",
                "√2"
            ),
            correctOptionIndex = 1,
            explanation = "قانون الطويلة: |z| = √(x^2 + y^2). بتعويض الأرقام: |z| = √(1^2 + (√3)^2) = √(1 + 3) = √4 = 2."
        ),
        QuizQuestion(
            id = "q_complex_2",
            unitId = "complex",
            streamIds = listOf("sc", "m", "mt"),
            text = "التحويل النقطي الذي يرفق بكل نقطة M(z) النقطة M'(z') حيث: z' = i * z. هو عبارة عن:",
            options = listOf(
                "انسحاب شعاعه i",
                "دوران مركزه المبدأ وزاويته π/2",
                "تحاكٍ نسبته i",
                "دوران مركزه المبدأ وزاويته π"
            ),
            correctOptionIndex = 1,
            explanation = "العبارة هي من الشكل z' = a*z + b حيث a = i و b = 0. بما أن |a| = |i| = 1، فالتحويل هو دوران مركزه Ω لحقته b/(1-a) = 0 (المبدأ O). زاويته θ = arg(a) = arg(i) = π/2."
        ),

        // Arithmetic questions (only math and technical math)
        QuizQuestion(
            id = "q_arith_1",
            unitId = "arithmetic",
            streamIds = listOf("m", "mt"),
            text = "إذا كان a ≡ 3 [7] و b ≡ 5 [7]. فإن باقي قسمة العدد (a * b) على 7 هو:",
            options = listOf(
                "1",
                "15",
                "2",
                "8"
            ),
            correctOptionIndex = 0,
            explanation = "من خواص الموافقات: التلاؤم مع عملية الضرب. إذن a * b ≡ 3 * 5 [7] أي a * b ≡ 15 [7]. وبما أن 15 = 2 * 7 + 1، فإن 15 ≡ 1 [7]. إذن الباقي هو 1."
        ),
        QuizQuestion(
            id = "q_arith_2",
            unitId = "arithmetic",
            streamIds = listOf("m", "mt"),
            text = "ثنائية الأعداد (a, b) تحقق مبرهنة بيزو: a*u + b*v = 1. هذا يدل على أن الأعداد a و b:",
            options = listOf(
                "مضاعفان لبعضهما",
                "أوليان فيما بينهما (PGCD = 1)",
                "أعداد زوجية دائماً",
                "يقبلان القسمة على u و v"
            ),
            correctOptionIndex = 1,
            explanation = "تنص مبرهنة بيزو الشهيرة على أنه يوجد عددان صحيحان u و v يحققان au + bv = 1 إذا وفقط إذا كان العددان a و b أوليين فيما بينهما، أي قاسمها المشترك الأكبر PGCD(a,b) = 1."
        ),

        // Literary congruences specifically
        QuizQuestion(
            id = "q_lit_1",
            unitId = "congruences_literary",
            streamIds = listOf("lf"),
            text = "باقي قسمة العدد -2 على الترديد 5 هو:",
            options = listOf(
                "-2",
                "2",
                "3",
                "5"
            ),
            correctOptionIndex = 2,
            explanation = "الباقي الإقليدي يجب أن يكون موجباً تماماً وأصغر من الترديد. لإصلاح الباقي السالب، نضيف الترديد بترديد 5: -2 + 5 = 3. إذن -2 يوافق 3 بترديد 5."
        ),
        QuizQuestion(
            id = "q_lit_2",
            unitId = "congruences_literary",
            streamIds = listOf("lf"),
            text = "إذا كان a يوافق 1 بترديد 4. فإن العدد a^2026 يوافق بترديد 4 العدد:",
            options = listOf(
                "2026",
                "1",
                "0",
                "4"
            ),
            correctOptionIndex = 1,
            explanation = "باستخدام خاصية ملاءمة الأسس في الموافقات: إذا كان a ≡ 1 [4] فإن a^k ≡ 1^k [4]. وبما أن 1 أس أي عدد هو 1، فإن a^2026 ≡ 1^2026 ≡ 1 [4]. الباقي هو 1."
        )
    )
}
