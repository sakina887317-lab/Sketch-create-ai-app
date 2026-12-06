package com.example.data.catalog

import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchStroke
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialStep

object CuratedAnimeAndMore {

    private fun makeTutorial(
        id: String,
        titleEn: String,
        titleHi: String,
        category: String,
        difficulty: DifficultyLevel,
        accentHex: Long,
        steps: List<TutorialStep>
    ): SketchTutorial {
        return SketchTutorial(
            id = id,
            titleEn = titleEn,
            titleHi = titleHi,
            category = category,
            difficulty = difficulty,
            accentHex = accentHex,
            stepsBeginner = steps.take(5).ifEmpty { steps },
            stepsIntermediate = steps.take(6).ifEmpty { steps },
            stepsAdvanced = steps,
            summaryHi = "$titleHi का कदम-दर-कदम आसान स्केच ट्यूटोरियल",
            summaryEn = "Step-by-step progressive drawing tutorial for $titleEn"
        )
    }

    val tutorials: List<SketchTutorial> by lazy {
        listOf(
            // 1. NARUTO
            makeTutorial(
                id = "naruto",
                titleEn = "Naruto Uzumaki",
                titleHi = "नारुतो उज़ुमाकी",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1565C0,
                steps = listOf(
                    TutorialStep(
                        1, "सिर का गोला व क्रॉस गाइड", "Head Circle & Cross Guides",
                        "ऊपर एक गोला और चेहरे के लिए हल्की क्रॉस गाइड लाइन बनाएं।",
                        "Draw a head circle and light vertical and horizontal guide lines.",
                        "गोला बिल्कुल हल्का खींचें।", "Keep guide circles light.",
                        listOf(
                            ovalStroke(500f, 440f, 180f, 185f, dashed = true, width = 3f),
                            stroke(500f to 220f, 500f to 690f, dashed = true, width = 2.4f),
                            stroke(300f to 455f, 700f to 455f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "चेहरे का जबड़ा और हेडबैंड", "Jawline & Ninja Headband",
                        "एनीमे स्टाइल की नुकीली ठुड्डी, कान और माथे पर निंजा हेडबैंड पट्टी बनाएं।",
                        "Draw Naruto's pointed anime chin, ears, and the forehead headband.",
                        "हेडबैंड आंखों से ठीक ऊपर रखें।", "Place the headband just above the brow line.",
                        listOf(
                            stroke(325f to 420f, 350f to 545f, 435f to 625f, 500f to 650f, 565f to 625f, 650f to 545f, 675f to 420f, width = 4.6f),
                            stroke(320f to 365f, 500f to 350f, 680f to 365f, 678f to 422f, 500f to 410f, 322f to 422f, closed = true, width = 4.6f),
                            stroke(410f to 355f, 590f to 355f, 590f to 412f, 410f to 412f, closed = true, width = 4f),
                            // Leaf spiral emblem
                            arcStroke(500f, 384f, 18f, 18f, 0f, 310f, width = 3.2f)
                        )
                    ),
                    TutorialStep(
                        3, "स्पाइकी बाल व निशान", "Spiky Hair & Cheek Whiskers",
                        "हेडबैंड के ऊपर नारुतो के नुकीले स्पाइकी बाल बनाएं।",
                        "Sketch Naruto's spiky anime hair jutting above and around the headband.",
                        "हर स्पाइक को बाहर की तरफ नुकीला रखें।", "Keep spikes bold and radiating outward.",
                        listOf(
                            stroke(318f to 370f, 255f to 325f, 325f to 290f, 290f to 220f, 385f to 245f, 410f to 160f, 485f to 225f, 535f to 145f, 575f to 230f, 655f to 180f, 648f to 265f, 735f to 255f, 675f to 325f, 730f to 365f, 680f to 382f, width = 4.8f)
                        )
                    ),
                    TutorialStep(
                        4, "बड़ी एनीमे आँखें व भौहें", "Anime Eyes & Brows",
                        "आत्मविश्वास भरी भौहें और चमकदार बड़ी एनीमे आँखें बनाएं।",
                        "Draw determined eyebrows and bright anime eyes with pupils.",
                        "ऊपरी पलक की रेखा थोड़ी मोटी रखें।", "Make the upper eyelid line slightly thicker.",
                        listOf(
                            stroke(368f to 432f, 430f to 425f, 465f to 440f, width = 4.8f),
                            stroke(535f to 440f, 570f to 425f, 632f to 432f, width = 4.8f),
                            ovalStroke(422f, 468f, 32f, 22f, width = 4.2f),
                            ovalStroke(578f, 468f, 32f, 22f, width = 4.2f),
                            ovalStroke(424f, 468f, 12f, 14f, width = 3.6f),
                            ovalStroke(576f, 468f, 12f, 14f, width = 3.6f)
                        )
                    ),
                    TutorialStep(
                        5, "मूंछ के निशान, मुस्कान व कॉलर", "Whisker Marks, Smile & Jacket",
                        "दोनों गालों पर 3-3 निशान, चौड़ी मुस्कान और नारुतो की जैकेट का कॉलर बनाएं।",
                        "Add 3 whisker marks on each cheek, a wide grin, and the ninja jacket collar.",
                        "हर गाल की 3 रेखाएं थोड़ी तिरछी रखें।", "Angle the 3 cheek whiskers slightly downward.",
                        listOf(
                            stroke(352f to 512f, 405f to 522f, width = 3.8f),
                            stroke(348f to 532f, 404f to 540f, width = 3.8f),
                            stroke(358f to 552f, 408f to 556f, width = 3.8f),
                            stroke(648f to 512f, 595f to 522f, width = 3.8f),
                            stroke(652f to 532f, 596f to 540f, width = 3.8f),
                            stroke(642f to 552f, 592f to 556f, width = 3.8f),
                            stroke(496f to 510f, 488f to 530f, 510f to 530f, width = 3.4f),
                            stroke(445f to 575f, 500f to 602f, 555f to 575f, closed = true, width = 4f),
                            stroke(420f to 645f, 360f to 740f, 500f to 785f, 640f to 740f, 580f to 645f, width = 4.6f)
                        )
                    ),
                    TutorialStep(
                        6, "फाइनल शेडिंग व डिटेल्स", "Final Shading & Details",
                        "हेडबैंड प्लेट के स्क्रू व बालों की छाया जोड़ें।",
                        "Add metal plate rivets and shading lines under the chin and hair.",
                        "हल्की हैचिंग से एनीमे स्केच निखारें।", "Use clean hatching to polish the anime finish.",
                        listOf(
                            ovalStroke(426f, 384f, 6f, 6f, width = 2.8f),
                            ovalStroke(574f, 384f, 6f, 6f, width = 2.8f),
                            stroke(440f to 650f, 480f to 705f, width = 2.8f),
                            stroke(560f to 650f, 520f to 705f, width = 2.8f)
                        )
                    )
                )
            ),

            // 2. GOKU
            makeTutorial(
                id = "goku",
                titleEn = "Goku (Dragon Ball)",
                titleHi = "गोकू (ड्रैगन बॉल)",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1E88E5,
                steps = listOf(
                    TutorialStep(
                        1, "बुनियादी सिर का घेरा", "Basic Head Circle",
                        "चेहरे के केंद्र में गोला और क्रॉस गाइड लाइन बनाएं।",
                        "Draw a central head circle with vertical and horizontal guide lines.",
                        "गोकू के बड़े बालों के लिए ऊपर जगह छोड़ें।", "Leave plenty of space at the top for Saiyan hair spikes.",
                        listOf(
                            ovalStroke(500f, 510f, 155f, 155f, dashed = true, width = 3f),
                            stroke(500f to 310f, 500f to 730f, dashed = true, width = 2.4f),
                            stroke(320f to 520f, 680f to 520f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "सैयान जबड़ा व कान", "Sharp Jawline & Ears",
                        "तीखा जबड़ा और दोनों तरफ एनीमे स्टाइल के कान बनाएं।",
                        "Draw Goku's sharp jawline and angled anime ears.",
                        "ठुड्डी मजबूत व संतुलित रखें।", "Keep the chin crisp and angular.",
                        listOf(
                            stroke(348f to 490f, 365f to 600f, 445f to 665f, 500f to 685f, 555f to 665f, 635f to 600f, 652f to 490f, width = 4.6f),
                            stroke(346f to 500f, 315f to 525f, 326f to 585f, 355f to 585f, width = 4f),
                            stroke(654f to 500f, 685f to 525f, 674f to 585f, 645f to 585f, width = 4f)
                        )
                    ),
                    TutorialStep(
                        3, "प्रसिद्ध 7-स्पाइक सैयान बाल", "Iconic 7-Spike Saiyan Hair",
                        "गोकू के बड़े बाएँ-दाएँ फैलते हुए प्रसिद्ध स्पाइकी बाल बनाएं।",
                        "Sketch Goku's iconic gravity-defying Saiyan hair spikes.",
                        "बाएँ तरफ 4 बड़े और दाएँ तरफ 3 बड़े स्पाइक बनाएं।", "Draw 4 bold spikes on the left and 3 on the right.",
                        listOf(
                            stroke(345f to 475f, 185f to 425f, 305f to 375f, 165f to 285f, 345f to 290f, 275f to 175f, 435f to 240f, 500f to 135f, 575f to 245f, 705f to 185f, 645f to 300f, 815f to 295f, 680f to 395f, 785f to 450f, 655f to 480f, width = 5f),
                            stroke(395f to 440f, 430f to 490f, 475f to 430f, 505f to 485f, 545f to 430f, 590f to 485f, 625f to 435f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        4, "गंभीर सैयान आँखें व भौहें", "Fierce Eyes & Brows",
                        "तीखी भौहें और केंद्रित आँखें बनाएं।",
                        "Draw Goku's sharp eyebrows and intense anime eyes.",
                        "भौहों को नाक की ओर झुकाएं।", "Angle the eyebrows sharply toward the nose bridge.",
                        listOf(
                            stroke(385f to 498f, 470f to 520f, width = 5.2f),
                            stroke(615f to 498f, 530f to 520f, width = 5.2f),
                            stroke(392f to 524f, 468f to 532f, 462f to 556f, 398f to 554f, closed = true, width = 4f),
                            stroke(608f to 524f, 532f to 532f, 538f to 556f, 602f to 554f, closed = true, width = 4f),
                            ovalStroke(434f, 540f, 9f, 10f, width = 3.4f),
                            ovalStroke(566f, 540f, 9f, 10f, width = 3.4f)
                        )
                    ),
                    TutorialStep(
                        5, "नाक, मुस्कान व मार्शल आर्ट गी", "Nose, Mouth & Gi Collar",
                        "छोटी त्रिकोण नाक, मुस्कान और गर्दन के साथ गी कॉलर जोड़ें।",
                        "Add the sharp nose, confident smirk, and martial arts Gi collar.",
                        "गर्दन की मांसपेशियों की रेखा जोड़ें।", "Add strong neck muscle lines for Goku's build.",
                        listOf(
                            stroke(498f to 560f, 488f to 592f, 512f to 595f, width = 3.8f),
                            stroke(458f to 628f, 500f to 624f, 545f to 632f, width = 4f),
                            stroke(422f to 675f, 412f to 765f, 290f to 830f, width = 4.6f),
                            stroke(578f to 675f, 588f to 765f, 710f to 830f, width = 4.6f),
                            stroke(412f to 765f, 500f to 855f, 588f to 765f, width = 4.6f)
                        )
                    )
                )
            ),

            // 3. VEGETA
            makeTutorial(
                id = "vegeta",
                titleEn = "Vegeta",
                titleHi = "वेजिटा",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF0D47A1,
                steps = listOf(
                    TutorialStep(
                        1, "बुनियादी आकार व केंद्र रेखा", "Basic Head & Guides",
                        "ऊँचे बालों के लिए सिर को थोड़ा नीचे रखकर अंडाकार व क्रॉस लाइन बनाएं।",
                        "Draw the head guide slightly lower to leave room for Vegeta's tall flame hair.",
                        "ऊपरी क्षेत्र को खाली छोड़ें।", "Keep top space open for tall vertical hair.",
                        listOf(
                            ovalStroke(500f, 545f, 150f, 155f, dashed = true, width = 3f),
                            stroke(500f to 160f, 500f to 740f, dashed = true, width = 2.4f),
                            stroke(330f to 555f, 670f to 555f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "तेज जबड़ा व एम-शेप हेयरलाइन", "Jawline & Widow's Peak",
                        "वेजिटा का नुकीला जबड़ा और माथे की प्रसिद्ध M-आकार हेयरलाइन बनाएं।",
                        "Draw Vegeta's sharp chin and signature M-shaped widow's peak hairline.",
                        "माथे के बीच V बिंदु सबसे नीचे रखें।", "Bring the center V peak down cleanly.",
                        listOf(
                            stroke(352f to 520f, 375f to 630f, 452f to 695f, 500f to 712f, 548f to 695f, 625f to 630f, 648f to 520f, width = 4.6f),
                            stroke(352f to 520f, 385f to 430f, 465f to 475f, 500f to 512f, 535f to 475f, 615f to 430f, 648f to 520f, width = 4.6f)
                        )
                    ),
                    TutorialStep(
                        3, "ऊँचे फ्लेम स्टाइल बाल", "Tall Flame Hair",
                        "आग की लपटों जैसे ऊपर की ओर उठते हुए लंबे बाल बनाएं।",
                        "Sketch Vegeta's tall upward flame-shaped Saiyan hair.",
                        "बालों के बाहरी किनारे हल्के अंदर की तरफ घुमाएं।", "Taper the tall flame hair smoothly toward the top.",
                        listOf(
                            stroke(348f to 510f, 315f to 360f, 355f to 250f, 435f to 170f, 500f to 125f, 565f to 170f, 645f to 250f, 685f to 360f, 652f to 510f, width = 5f),
                            stroke(430f to 260f, 465f to 360f, width = 3.2f),
                            stroke(570f to 260f, 535f to 360f, width = 3.2f)
                        )
                    ),
                    TutorialStep(
                        4, "तीखी भौहें व गंभीर आंखें", "Stern Brows & Eyes",
                        "तिरछी गुस्से वाली भौहें और तीखी आंखें बनाएं।",
                        "Draw Vegeta's fierce angled eyebrows and focused eyes.",
                        "भौहों के बीच की सिकुड़न रेखा भी जोड़ें।", "Add small frown lines between the brows.",
                        listOf(
                            stroke(382f to 525f, 478f to 552f, width = 5.2f),
                            stroke(618f to 525f, 522f to 552f, width = 5.2f),
                            stroke(394f to 555f, 468f to 562f, 462f to 586f, 398f to 582f, closed = true, width = 4f),
                            stroke(606f to 555f, 532f to 562f, 538f to 586f, 602f to 582f, closed = true, width = 4f),
                            ovalStroke(434f, 570f, 8f, 9f, width = 3.4f),
                            ovalStroke(566f, 570f, 8f, 9f, width = 3.4f)
                        )
                    ),
                    TutorialStep(
                        5, "नाक, मुस्कान व सैयान आर्मर", "Nose, Scowl & Saiyan Armor",
                        "नाक, सख्त होंठ और कंधों पर सैयान कवच (Armor) जोड़ें।",
                        "Add the nose, stern mouth, and signature Saiyan armor shoulder guards.",
                        "कवच के दोनों कंधों को नुकीला रखें।", "Keep the shoulder armor plates wide and angular.",
                        listOf(
                            stroke(498f to 585f, 488f to 620f, 512f to 622f, width = 3.8f),
                            stroke(462f to 656f, 500f to 650f, 540f to 658f, width = 4f),
                            stroke(430f to 705f, 420f to 765f, 260f to 790f, 235f to 870f, width = 4.6f),
                            stroke(570f to 705f, 580f to 765f, 740f to 790f, 765f to 870f, width = 4.6f),
                            stroke(420f to 765f, 500f to 805f, 580f to 765f, width = 4.4f)
                        )
                    )
                )
            ),

            // 4. LUFFY
            makeTutorial(
                id = "luffy",
                titleEn = "Monkey D. Luffy",
                titleHi = "मंकी डी. लफ़ी",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1565C0,
                steps = listOf(
                    TutorialStep(
                        1, "चेहरे का घेरा व स्ट्रॉ हैट गाइड", "Head & Hat Base Guide",
                        "लफ़ी के गोल चेहरे और सिर पर टोपी के लिए हल्की गाइड रेखा खींचें।",
                        "Draw a rounded face guide and an oval halo for Luffy's straw hat.",
                        "चेहरा गोल व खुशमिजाज अनुपात में रखें।", "Keep face proportions round and cheerful.",
                        listOf(
                            ovalStroke(500f, 510f, 165f, 175f, dashed = true, width = 3f),
                            stroke(500f to 260f, 500f to 720f, dashed = true, width = 2.4f),
                            stroke(320f to 500f, 680f to 500f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "प्रसिद्ध स्ट्रॉ हैट (टोपी)", "Iconic Straw Hat",
                        "लफ़ी की बड़ी गोल स्ट्रॉ हैट और बीच की रिबन पट्टी बनाएं।",
                        "Draw Luffy's wide-brimmed straw hat with its central ribbon band.",
                        "टोपी की किनारी दोनों तरफ चेहरे से बाहर निकलनी चाहिए।", "Extend the hat brim generously past both ears.",
                        listOf(
                            arcStroke(500f, 345f, 175f, 130f, 180f, 360f, width = 4.8f),
                            stroke(325f to 315f, 500f to 332f, 675f to 315f, width = 4.2f),
                            stroke(205f to 395f, 325f to 345f, 500f to 362f, 675f to 345f, 795f to 395f, 685f to 425f, 500f to 405f, 315f to 425f, closed = true, width = 5f)
                        )
                    ),
                    TutorialStep(
                        3, "चेहरा, कान व सामने के बाल", "Face Contour & Bangs",
                        "चेहरे की बाहरी रेखा, कान और टोपी के नीचे से निकलते बाल बनाएं।",
                        "Draw the cheerful face contour, ears, and scruffy hair under the hat.",
                        "बाल छोटे और नुकीले गुच्छों में बनाएं।", "Keep hair tufts scruffy and dynamic.",
                        listOf(
                            stroke(345f to 430f, 355f to 565f, 440f to 650f, 500f to 672f, 560f to 650f, 645f to 565f, 655f to 430f, width = 4.6f),
                            stroke(348f to 410f, 395f to 468f, 445f to 420f, 495f to 465f, 545f to 418f, 598f to 468f, 650f to 415f, width = 4.4f),
                            arcStroke(335f, 515f, 22f, 36f, 95f, 265f, width = 4f),
                            arcStroke(665f, 515f, 22f, 36f, -85f, 85f, width = 4f)
                        )
                    ),
                    TutorialStep(
                        4, "बड़ी गोल आँखें व आँख के नीचे निशान", "Big Eyes & Cheek Scar",
                        "लफ़ी की गोल चमकदार आँखें और बाईं आँख के नीचे सिग्नेचर निशान बनाएं।",
                        "Draw Luffy's wide round eyes and the small stitched scar under his left eye.",
                        "निशान पर दो छोटे टांके ज़रूर दिखाएं।", "Include two tiny stitch ticks on the scar.",
                        listOf(
                            ovalStroke(426f, 505f, 30f, 32f, width = 4.2f),
                            ovalStroke(574f, 505f, 30f, 32f, width = 4.2f),
                            ovalStroke(426f, 505f, 10f, 10f, width = 3.5f),
                            ovalStroke(574f, 505f, 10f, 10f, width = 3.5f),
                            stroke(555f to 548f, 598f to 556f, width = 3.6f),
                            stroke(568f to 544f, 565f to 558f, width = 2.8f),
                            stroke(584f to 547f, 581f to 561f, width = 2.8f)
                        )
                    ),
                    TutorialStep(
                        5, "बड़ी हंसी व लाल जैकेट", "Wide Grin & Vest Collar",
                        "लफ़ी की प्रसिद्ध बड़ी हंसी और गर्दन की रेखाएं जोड़ें।",
                        "Add Luffy's iconic ear-to-ear grin and open red vest collar.",
                        "मुस्कुराते समय दाँतों की बीच वाली लाइन बनाएं।", "Add the tooth-line inside the wide grin.",
                        listOf(
                            stroke(498f to 512f, 490f to 555f, 512f to 558f, width = 3.6f),
                            stroke(405f to 580f, 500f to 596f, 595f to 580f, 565f to 632f, 500f to 644f, 435f to 632f, closed = true, width = 4.4f),
                            stroke(422f to 608f, 500f to 618f, 578f to 608f, width = 3f),
                            stroke(445f to 675f, 440f to 760f, 315f to 825f, width = 4.4f),
                            stroke(555f to 675f, 560f to 760f, 685f to 825f, width = 4.4f)
                        )
                    )
                )
            ),

            // 5. ZORO
            makeTutorial(
                id = "zoro",
                titleEn = "Roronoa Zoro",
                titleHi = "रोरोनोआ ज़ोरो",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF0D47A1,
                steps = listOf(
                    TutorialStep(
                        1, "बुनियादी सिर व क्रॉस लाइन", "Head Circle & Axis",
                        "सिर का अंडाकार और आँखों-नाक की गाइड रेखाएं खींचें।",
                        "Draw the head oval and center alignment axes.",
                        "ज़ोरो का चेहरा गंभीर व लंबा रखें।", "Give the face a sharp, serious proportion.",
                        listOf(
                            ovalStroke(500f, 450f, 165f, 195f, dashed = true, width = 3f),
                            stroke(500f to 220f, 500f to 680f, dashed = true, width = 2.4f),
                            stroke(320f to 450f, 680f to 450f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "जबड़ा, कान व 3 बालियां", "Jawline & 3 Gold Earrings",
                        "तीखा जबड़ा और बाएं कान पर ज़ोरो की तीन प्रसिद्ध बालियां बनाएं।",
                        "Draw Zoro's strong jawline, ears, and three signature earrings on his left ear.",
                        "तीनों बालियां नीचे की ओर लटकती हुई बनाएं।", "Hang three slim drop earrings from his left ear.",
                        listOf(
                            stroke(338f to 420f, 355f to 555f, 445f to 635f, 500f to 656f, 555f to 635f, 645f to 555f, 662f to 420f, width = 4.6f),
                            arcStroke(326f, 475f, 20f, 34f, 95f, 265f, width = 4f),
                            stroke(318f to 512f, 314f to 540f, width = 3.2f),
                            stroke(328f to 512f, 326f to 542f, width = 3.2f),
                            stroke(338f to 510f, 338f to 538f, width = 3.2f)
                        )
                    ),
                    TutorialStep(
                        3, "ज़ोरो के स्पाइकी बाल", "Swept Spiky Hair",
                        "ऊपर और पीछे की ओर नुकीले स्पाइकी बाल बनाएं।",
                        "Sketch Zoro's short, spiky moss-green hair.",
                        "माथे पर हल्के छोटे स्पाइक आगे गिराएं।", "Drop a few sharp bangs over the forehead.",
                        listOf(
                            stroke(335f to 410f, 315f to 310f, 365f to 235f, 445f to 185f, 505f to 170f, 575f to 190f, 650f to 245f, 685f to 325f, 665f to 415f, width = 4.8f),
                            stroke(352f to 365f, 395f to 405f, 445f to 345f, 495f to 395f, 545f to 345f, 598f to 400f, 645f to 360f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        4, "तीखी आंखें व बाईं आंख का निशान", "Intense Eyes & Eye Scar",
                        "दाईं खुली तेज आंख और बाईं बंद आंख के ऊपर कट का निशान बनाएं।",
                        "Draw his sharp right eye and the vertical scar across his closed left eye.",
                        "निशान को भौंह के ऊपर से गाल तक ले जाएं।", "Extend the scar cleanly from brow to upper cheek.",
                        listOf(
                            stroke(378f to 426f, 468f to 442f, width = 5f),
                            stroke(390f to 450f, 464f to 456f, 456f to 476f, 396f to 474f, closed = true, width = 4f),
                            ovalStroke(428f, 462f, 8f, 8f, width = 3.4f),
                            // Left eye closed + scar
                            stroke(532f to 442f, 622f to 426f, width = 4.8f),
                            stroke(535f to 464f, 615f to 460f, width = 4.2f),
                            stroke(585f to 405f, 565f to 522f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        5, "नाक, मुस्कान व कटाना तलवार", "Nose, Smirk & Katana",
                        "सख्त मुस्कान, कॉलर और कंधे के पीछे कटाना तलवार का हैंडल बनाएं।",
                        "Add the nose, fearless smirk, collar, and katana hilt behind his shoulder.",
                        "तलवार का हैंडल तिरछा दिखाएं।", "Angle the katana hilt cleanly behind his shoulder.",
                        listOf(
                            stroke(498f to 455f, 490f to 525f, 512f to 528f, width = 3.8f),
                            stroke(452f to 575f, 505f to 570f, 555f to 560f, width = 4.2f),
                            stroke(424f to 650f, 412f to 755f, 285f to 825f, width = 4.6f),
                            stroke(576f to 650f, 588f to 755f, 715f to 825f, width = 4.6f),
                            // Katana hilt
                            stroke(665f to 665f, 765f to 565f, 792f to 592f, 692f to 692f, closed = true, width = 4.2f),
                            stroke(650f to 645f, 710f to 705f, width = 5f)
                        )
                    )
                )
            ),

            // 6. DORAEMON
            makeTutorial(
                id = "doraemon",
                titleEn = "Doraemon",
                titleHi = "डोरेमोन",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1E88E5,
                steps = listOf(
                    TutorialStep(
                        1, "बड़ा गोल सिर व शरीर गाइड", "Round Head & Body Guide",
                        "डोरेमोन के लिए ऊपर एक बड़ा गोला और नीचे छोटा अंडाकार बनाएं।",
                        "Draw a large circle for Doraemon's head and a smaller rounded body guide below.",
                        "सिर शरीर से थोड़ा बड़ा होना चाहिए।", "Make the head slightly larger than the torso.",
                        listOf(
                            ovalStroke(500f, 380f, 225f, 210f, dashed = true, width = 3.4f),
                            ovalStroke(500f, 695f, 165f, 145f, dashed = true, width = 3f)
                        )
                    ),
                    TutorialStep(
                        2, "चेहरे का बाहरी घेरा व अंदरूनी कर्व", "Head Outline & Face Mask",
                        "बाहरी सिर का गोला पक्का करें और अंदर दिल जैसा गोल फेस कर्व बनाएं।",
                        "Outline the outer head and draw the inner white face contour.",
                        "अंदर की रेखा आंखों के ठीक पास से घुमाएं।", "Curve the inner face mask smoothly around the eyes.",
                        listOf(
                            arcStroke(500f, 380f, 225f, 210f, -225f, 45f, segments = 24, width = 5f),
                            arcStroke(500f, 412f, 188f, 168f, -225f, 45f, segments = 22, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        3, "अंडाकार आंखें व गोल नाक", "Oval Eyes & Round Nose",
                        "दो पास-पास अंडाकार आंखें, पुतलियां और बीच में प्यारी गोल नाक बनाएं।",
                        "Draw two touching oval eyes with pupils and the round button nose below.",
                        "नाक से मुंह तक एक सीधी खड़ी लाइन खींचें।", "Draw a vertical line straight down from the nose.",
                        listOf(
                            ovalStroke(452f, 285f, 46f, 56f, width = 4.4f),
                            ovalStroke(548f, 285f, 46f, 56f, width = 4.4f),
                            ovalStroke(470f, 290f, 12f, 15f, width = 4f),
                            ovalStroke(530f, 290f, 12f, 15f, width = 4f),
                            ovalStroke(500f, 362f, 26f, 26f, width = 4.6f),
                            stroke(500f to 388f, 500f to 485f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        4, "बड़ी मुस्कान व दोनों तरफ मूंछें", "Big Smile & 6 Whiskers",
                        "खुशमिजाज बड़ी मुस्कान और दोनों गालों पर 3-3 मूंछें बनाएं।",
                        "Draw Doraemon's wide happy smile and 3 whiskers on each cheek.",
                        "मूंछें थोड़ा बाहर की तरफ फैलती हुई रखें।", "Fan out the whiskers cleanly on both cheeks.",
                        listOf(
                            arcStroke(500f, 410f, 145f, 110f, 20f, 160f, width = 4.6f),
                            stroke(340f to 385f, 425f to 405f, width = 3.8f),
                            stroke(330f to 425f, 425f to 425f, width = 3.8f),
                            stroke(340f to 465f, 425f to 445f, width = 3.8f),
                            stroke(660f to 385f, 575f to 405f, width = 3.8f),
                            stroke(670f to 425f, 575f to 425f, width = 3.8f),
                            stroke(660f to 465f, 575f to 445f, width = 3.8f)
                        )
                    ),
                    TutorialStep(
                        5, "घंटी वाला कॉलर व 4D पॉकेट", "Bell Collar & 4D Pocket",
                        "गले की पट्टी, सुनहरी घंटी, हाथ, पैर और पेट पर 4D पॉकेट बनाएं।",
                        "Add the neck collar, bell, arms, feet, and front 4D pocket.",
                        "पॉकेट को आधे गोले के रूप में बनाएं।", "Shape the 4D pocket as a clean semicircle.",
                        listOf(
                            stroke(352f to 570f, 648f to 570f, 648f to 596f, 352f to 596f, closed = true, width = 4.6f),
                            ovalStroke(500f, 618f, 26f, 26f, width = 4.4f),
                            stroke(476f to 618f, 524f to 618f, width = 3.2f),
                            // Torso & arms
                            stroke(355f to 596f, 275f to 680f, 355f to 710f, width = 4.4f),
                            ovalStroke(268f, 696f, 28f, 28f, width = 4.2f),
                            stroke(645f to 596f, 725f to 680f, 645f to 710f, width = 4.4f),
                            ovalStroke(732f, 696f, 28f, 28f, width = 4.2f),
                            stroke(355f to 596f, 345f to 790f, 480f to 790f, 500f to 765f, 520f to 790f, 655f to 790f, 645f to 596f, width = 4.6f),
                            // Belly & 4D pocket
                            arcStroke(500f, 675f, 125f, 105f, -155f, -25f, width = 4f),
                            stroke(400f to 675f, 600f to 675f, width = 4f),
                            arcStroke(500f, 675f, 95f, 80f, 0f, 180f, width = 4.2f),
                            ovalStroke(412f, 815f, 58f, 24f, width = 4.4f),
                            ovalStroke(588f, 815f, 58f, 24f, width = 4.4f)
                        )
                    )
                )
            ),

            // 7. SHINCHAN
            makeTutorial(
                id = "shinchan",
                titleEn = "Shinchan Nohara",
                titleHi = "शिनचैन नोहारा",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1565C0,
                steps = listOf(
                    TutorialStep(
                        1, "आलू जैसा गोल चेहरा गाइड", "Potato-Shaped Head Guide",
                        "शिनचैन के गोल फूले गालों के लिए हल्का अंडाकार गाइड बनाएं।",
                        "Draw a rounded guide oval with extra cheek width on the left.",
                        "शिनचैन का बायाँ गाल थोड़ा बाहर उभरा होता है।", "Shinchan's iconic cheek bulges outward on the side.",
                        listOf(
                            ovalStroke(490f, 460f, 195f, 185f, dashed = true, width = 3f),
                            stroke(510f to 240f, 510f to 670f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "गालों का उभार व चेहरा", "Iconic Cheek Outline & Ear",
                        "प्रसिद्ध उभरे हुए गाल वाली बाहरी रेखा और दाहिना कान बनाएं।",
                        "Draw Shinchan's famous chubby cheek silhouette and rounded ear.",
                        "गाल का कर्व स्मूथ और मज़ेदार रखें।", "Keep the cheek curve smooth and playful.",
                        listOf(
                            stroke(375f to 310f, 345f to 425f, 255f to 505f, 290f to 615f, 430f to 648f, 595f to 625f, 650f to 545f, 645f to 395f, 595f to 290f, width = 4.8f),
                            arcStroke(665f, 465f, 36f, 48f, -85f, 95f, width = 4.4f)
                        )
                    ),
                    TutorialStep(
                        3, "छोटे काले बाल व हेयरलाइन", "Cropped Hairline",
                        "सिर के ऊपर छोटे गोल बालों का हिस्सा अलग करें।",
                        "Draw Shinchan's short cropped hair cap and sideburn.",
                        "कान के सामने छोटा साइडबर्न जोड़ें।", "Add the small triangle sideburn near the ear.",
                        listOf(
                            stroke(375f to 310f, 445f to 260f, 555f to 262f, 608f to 310f, 645f to 395f, width = 4.8f),
                            stroke(365f to 355f, 465f to 332f, 565f to 338f, 622f to 392f, 635f to 440f, 645f to 395f, width = 4.4f)
                        )
                    ),
                    TutorialStep(
                        4, "मोटी भौहें व बड़ी गोल आँखें", "Thick Brows & Round Eyes",
                        "शिनचैन की मोटी कैटरपिलर जैसी भौहें और बड़ी गोल आंखें बनाएं।",
                        "Draw Shinchan's signature thick caterpillar eyebrows and big round eyes.",
                        "भौहों को काफी मोटा व घुमावदार रखें।", "Make the eyebrows extra thick and expressive.",
                        listOf(
                            ovalStroke(420f, 385f, 42f, 18f, width = 8f),
                            ovalStroke(552f, 385f, 42f, 18f, width = 8f),
                            ovalStroke(420f, 452f, 38f, 34f, width = 4.4f),
                            ovalStroke(552f, 452f, 38f, 34f, width = 4.4f),
                            ovalStroke(422f, 452f, 15f, 15f, width = 4.2f),
                            ovalStroke(550f, 452f, 15f, 15f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        5, "मुंह व टी-शर्ट कॉलर", "Oval Mouth & T-Shirt",
                        "नीचे छोटा अंडाकार मुंह और लाल टी-शर्ट की कॉलर रेखा जोड़ें।",
                        "Add the cute oval mouth on the cheek and simple T-shirt collar.",
                        "मुंह हल्का साइड में रखें।", "Offset the mouth slightly to match the cheek angle.",
                        listOf(
                            ovalStroke(445f, 578f, 26f, 34f, width = 4.4f),
                            stroke(432f to 645f, 415f to 725f, 325f to 775f, 305f to 860f, width = 4.6f),
                            stroke(575f to 632f, 590f to 725f, 680f to 775f, 700f to 860f, width = 4.6f),
                            arcStroke(502f, 725f, 88f, 36f, 0f, 180f, width = 4.2f)
                        )
                    )
                )
            ),

            // 8. PIKACHU
            makeTutorial(
                id = "pikachu",
                titleEn = "Pikachu",
                titleHi = "पिकाचु",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1E88E5,
                steps = listOf(
                    TutorialStep(
                        1, "सिर व शरीर के दो गोल", "Head & Chubby Body Circles",
                        "पिकाचु के गोल चेहरे और नीचे गोलमटोल शरीर के लिए दो गाइड गोले बनाएं।",
                        "Draw two overlapping circles for Pikachu's head and chubby body.",
                        "शरीर को थोड़ा नाशपाती जैसा गोल रखें।", "Keep the body slightly pear-shaped.",
                        listOf(
                            ovalStroke(500f, 435f, 165f, 150f, dashed = true, width = 3f),
                            ovalStroke(500f, 675f, 145f, 155f, dashed = true, width = 3f)
                        )
                    ),
                    TutorialStep(
                        2, "लंबे नुकीले कान व शरीर", "Long Pointy Ears & Outline",
                        "दोनों ओर लंबे नुकीले कान और कानों के सिरे की रेखा बनाएं।",
                        "Draw Pikachu's tall pointy ears with tip lines and smooth cheek-to-body outline.",
                        "दोनों कान अलग-अलग कोण पर सुंदर दिखते हैं।", "Tilt one ear slightly for playful energy.",
                        listOf(
                            stroke(385f to 335f, 255f to 160f, 325f to 150f, 435f to 295f, width = 4.8f),
                            stroke(278f to 215f, 355f to 198f, width = 4f),
                            stroke(565f to 295f, 685f to 145f, 745f to 175f, 625f to 345f, width = 4.8f),
                            stroke(648f to 200f, 715f to 228f, width = 4f),
                            stroke(365f to 340f, 330f to 445f, 345f to 530f, 385f to 565f, 355f to 745f, 425f to 825f, 575f to 825f, 645f to 745f, 615f to 565f, 655f to 530f, 670f to 445f, 635f to 340f, width = 4.6f)
                        )
                    ),
                    TutorialStep(
                        3, "चमकदार आँखें, नाक व लाल गाल", "Eyes, Nose & Electric Cheeks",
                        "गोल आँखें, छोटी त्रिकोण नाक, ':3' आकार का मुंह और दोनों इलेक्ट्रिक गाल बनाएं।",
                        "Add bright round eyes, tiny nose, 'w' smile, and round cheek circles.",
                        "आँखों में सफेद चमक के लिए छोटा अंदरूनी गोला छोड़ें।", "Leave a small inner circle in each eye for sparkle.",
                        listOf(
                            ovalStroke(426f, 430f, 26f, 28f, width = 4.4f),
                            ovalStroke(574f, 430f, 26f, 28f, width = 4.4f),
                            ovalStroke(432f, 422f, 8f, 8f, width = 3f),
                            ovalStroke(568f, 422f, 8f, 8f, width = 3f),
                            stroke(492f to 468f, 508f to 468f, 500f to 478f, closed = true, width = 3.8f),
                            stroke(468f to 500f, 488f to 512f, 500f to 500f, 512f to 512f, 532f to 500f, width = 4f),
                            ovalStroke(378f, 495f, 30f, 30f, width = 4f),
                            ovalStroke(622f, 495f, 30f, 30f, width = 4f)
                        )
                    ),
                    TutorialStep(
                        4, "हाथ, पैर व बिजली की पूंछ", "Paws & Lightning Bolt Tail",
                        "सामने छोटे हाथ, नीचे पैर और दाईं तरफ बिजली (Zigzag) जैसी पूंछ बनाएं।",
                        "Draw the small front paws, feet, and iconic lightning bolt tail.",
                        "पूंछ को बाहर की ओर चौड़ा रखते जाएं।", "Widen the lightning tail as it extends outward.",
                        listOf(
                            stroke(385f to 595f, 445f to 645f, 415f to 685f, 365f to 645f, width = 4.2f),
                            stroke(615f to 595f, 555f to 645f, 585f to 685f, 635f to 645f, width = 4.2f),
                            ovalStroke(415f, 835f, 36f, 18f, width = 4.2f),
                            ovalStroke(585f, 835f, 36f, 18f, width = 4.2f),
                            stroke(635f to 735f, 705f to 675f, 675f to 630f, 765f to 545f, 725f to 495f, 875f to 365f, 895f to 475f, 795f to 560f, 825f to 615f, 735f to 695f, 755f to 735f, 645f to 765f, width = 4.6f)
                        )
                    ),
                    TutorialStep(
                        5, "पूंछ व कान की हल्की शेडिंग", "Final Shading",
                        "कानों के सिरों और पूंछ के बेस पर हल्की शेडिंग जोड़ें।",
                        "Shade the ear tips and tail base to complete Pikachu.",
                        "स्केच पूरा करने के लिए आउटलाइन पक्की करें।", "Darken key outlines for a clean cartoon look.",
                        listOf(
                            stroke(285f to 175f, 320f to 195f, width = 3.2f),
                            stroke(675f to 175f, 710f to 205f, width = 3.2f),
                            stroke(655f to 745f, 685f to 725f, width = 3f)
                        )
                    )
                )
            ),

            // 9. CHHOTA BHEEM
            makeTutorial(
                id = "chhota_bheem",
                titleEn = "Chhota Bheem",
                titleHi = "छोटा भीम",
                category = "Anime & Cartoon",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1565C0,
                steps = listOf(
                    TutorialStep(
                        1, "गोल चेहरा व गाइड लाइन", "Round Face Guide",
                        "भीम के गोल चेहरे और सेंटर लाइन के लिए हल्का गोला बनाएं।",
                        "Draw a round circle for Bheem's face with vertical and horizontal guides.",
                        "गोल आकार संतुलित रखें।", "Keep the face circle balanced and friendly.",
                        listOf(
                            ovalStroke(500f, 460f, 175f, 170f, dashed = true, width = 3f),
                            stroke(500f to 250f, 500f to 680f, dashed = true, width = 2.4f),
                            stroke(300f to 465f, 700f to 465f, dashed = true, width = 2.4f)
                        )
                    ),
                    TutorialStep(
                        2, "चेहरे की रूपरेखा व कान", "Cheeks & Ears",
                        "गोल गाल और दोनों तरफ प्यारे गोल कान बनाएं।",
                        "Outline Bheem's rounded cheeks and both ears.",
                        "कान आंखों के स्तर पर रखें।", "Align the ears with the horizontal eye guide.",
                        listOf(
                            stroke(330f to 430f, 340f to 545f, 430f to 620f, 500f to 635f, 570f to 620f, 660f to 545f, 670f to 430f, width = 4.6f),
                            arcStroke(322f, 475f, 24f, 34f, 95f, 265f, width = 4.2f),
                            arcStroke(678f, 475f, 24f, 34f, -85f, 85f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        3, "घुंघराले बाल व माथे का तिलक", "Curly Hair & Golden Tilak",
                        "सिर के ऊपर घुंघराले बाल और माथे पर गोल तिलक बनाएं।",
                        "Draw Bheem's curly hair tufts and circular forehead tilak.",
                        "माथे के बीच छोटे गोल बिंदु जैसा तिलक रखें।", "Center the small tilak neatly above the brows.",
                        listOf(
                            arcStroke(375f, 360f, 45f, 34f, 150f, 350f, width = 4.4f),
                            arcStroke(455f, 325f, 52f, 36f, 180f, 360f, width = 4.4f),
                            arcStroke(545f, 325f, 52f, 36f, 180f, 360f, width = 4.4f),
                            arcStroke(625f, 360f, 45f, 34f, 190f, 390f, width = 4.4f),
                            ovalStroke(500f, 392f, 12f, 14f, width = 3.8f)
                        )
                    ),
                    TutorialStep(
                        4, "बड़ी आँखें, नाक व मुस्कान", "Big Eyes, Nose & Smile",
                        "खुशमिजाज बड़ी आँखें, गोल नाक और प्यारी मुस्कान बनाएं।",
                        "Draw big joyful eyes, a rounded nose, and a wide friendly smile.",
                        "आँखों के ऊपर हल्की भौहें बनाएं।", "Keep eyebrows arched happily.",
                        listOf(
                            stroke(388f to 425f, 430f to 412f, 468f to 425f, width = 4.4f),
                            stroke(532f to 425f, 570f to 412f, 612f to 425f, width = 4.4f),
                            ovalStroke(428f, 462f, 30f, 28f, width = 4.2f),
                            ovalStroke(572f, 462f, 30f, 28f, width = 4.2f),
                            ovalStroke(428f, 462f, 11f, 11f, width = 3.6f),
                            ovalStroke(572f, 462f, 11f, 11f, width = 3.6f),
                            arcStroke(500f, 515f, 16f, 12f, 180f, 360f, width = 3.8f),
                            stroke(435f to 552f, 500f to 592f, 565f to 552f, closed = true, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        5, "गर्दन, मज़बूत कंधे व कड़ा", "Shoulders & Dhoti Collar",
                        "मज़बूत कंधे और कंधों की रेखाएं जोड़कर स्केच पूरा करें।",
                        "Add Bheem's neck, strong shoulders, and simple chest lines.",
                        "आउटलाइन साफ रखें।", "Keep final outlines bold and clean.",
                        listOf(
                            stroke(442f to 630f, 435f to 705f, 290f to 765f, 265f to 855f, width = 4.6f),
                            stroke(558f to 630f, 565f to 705f, 710f to 765f, 735f to 855f, width = 4.6f),
                            stroke(435f to 705f, 500f to 735f, 565f to 705f, width = 4f)
                        )
                    )
                )
            ),

            // 10. ANIMALS - MAJESTIC LION
            makeTutorial(
                id = "majestic_lion",
                titleEn = "Majestic Lion",
                titleHi = "गर्जना करता शेर",
                category = "Animals",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1565C0,
                steps = listOf(
                    TutorialStep(
                        1, "सिर व अयाल (Mane) के गोले", "Head & Mane Circles",
                        "बीच में चेहरे के लिए छोटा गोला और चारों ओर अयाल के लिए बड़ा गोला बनाएं।",
                        "Draw an inner circle for the lion's face and a larger outer guide for the mane.",
                        "दोनों गोले एक ही केंद्र पर रखें।", "Keep both guide circles concentric.",
                        listOf(
                            ovalStroke(500f, 480f, 155f, 160f, dashed = true, width = 3f),
                            ovalStroke(500f, 480f, 295f, 305f, dashed = true, width = 2.8f)
                        )
                    ),
                    TutorialStep(
                        2, "कान व चौड़ा थूथन (Muzzle)", "Ears & Lion Muzzle",
                        "ऊपर दो गोल कान और चेहरे के निचले हिस्से में चौड़ा थूथन बनाएं।",
                        "Add two rounded ears at the top and a strong broad muzzle at the bottom.",
                        "थूथन को थोड़ा आगे उभरा दिखाएं।", "Shape the muzzle wide and powerful.",
                        listOf(
                            arcStroke(368f, 345f, 42f, 42f, 140f, 330f, width = 4.6f),
                            arcStroke(632f, 345f, 42f, 42f, 210f, 400f, width = 4.6f),
                            stroke(385f to 420f, 368f to 520f, 420f to 620f, 500f to 650f, 580f to 620f, 632f to 520f, 615f to 420f, width = 4.4f)
                        )
                    ),
                    TutorialStep(
                        3, "तेज आंखें, त्रिकोण नाक व मूंछें", "Fierce Eyes, Nose & Whiskers",
                        "शेर की तेज आंखें, बड़ी त्रिकोण नाक और मूंछें जोड़ें।",
                        "Draw intense feline eyes, a broad triangular nose, and whisker lines.",
                        "नाक से दोनों होंठों तक कर्व खींचें।", "Curve the mouth smoothly downward from the nose.",
                        listOf(
                            stroke(405f to 432f, 462f to 448f, 428f to 468f, 398f to 452f, closed = true, width = 4.2f),
                            stroke(595f to 432f, 538f to 448f, 572f to 468f, 602f to 452f, closed = true, width = 4.2f),
                            stroke(458f to 520f, 542f to 520f, 500f to 562f, closed = true, width = 4.6f),
                            stroke(500f to 562f, 500f to 592f, width = 4f),
                            stroke(448f to 606f, 500f to 592f, 552f to 606f, width = 4.2f),
                            stroke(360f to 555f, 445f to 568f, width = 3f),
                            stroke(350f to 580f, 442f to 580f, width = 3f),
                            stroke(640f to 555f, 555f to 568f, width = 3f),
                            stroke(650f to 580f, 558f to 580f, width = 3f)
                        )
                    ),
                    TutorialStep(
                        4, "भव्य अयाल (Mane) के नुकीले गुच्छे", "Royal Lion Mane",
                        "चेहरे के चारों तरफ बड़े नुकीले और लहरदार अयाल की लटें बनाएं।",
                        "Sketch bold radiating mane spikes all around the lion's head.",
                        "हर गुच्छे का आकार थोड़ा अलग रखें ताकि प्राकृतिक दिखे।", "Vary spike lengths slightly for a natural wild mane.",
                        listOf(
                            stroke(245f to 475f, 190f to 395f, 265f to 345f, 235f to 255f, 330f to 245f, 365f to 165f, 450f to 205f, 500f to 140f, 550f to 205f, 635f to 165f, 670f to 245f, 765f to 255f, 735f to 345f, 810f to 395f, 755f to 475f, 805f to 575f, 725f to 635f, 735f to 735f, 635f to 745f, 575f to 825f, 500f to 775f, 425f to 825f, 365f to 745f, 265f to 735f, 275f to 635f, 195f to 575f, closed = true, width = 4.8f)
                        )
                    ),
                    TutorialStep(
                        5, "अयाल में फर स्ट्रोक व शेडिंग", "Mane Texture & Shading",
                        "अयाल के अंदर बालों की दिशा में लंबे छाया स्ट्रोक जोड़ें।",
                        "Add directional fur strokes inside the mane for texture and depth.",
                        "स्ट्रोक बाहर की तरफ खींचें।", "Pull fur strokes outward from the face.",
                        listOf(
                            stroke(330f to 310f, 285f to 275f, width = 3f),
                            stroke(670f to 310f, 715f to 275f, width = 3f),
                            stroke(325f to 580f, 265f to 635f, width = 3f),
                            stroke(675f to 580f, 735f to 635f, width = 3f),
                            stroke(500f to 680f, 500f to 755f, width = 3f)
                        )
                    )
                )
            ),

            // 11. NATURE - BLOOMING ROSE
            makeTutorial(
                id = "blooming_rose",
                titleEn = "Blooming Rose",
                titleHi = "खिलता गुलाब",
                category = "Nature",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1E88E5,
                steps = listOf(
                    TutorialStep(
                        1, "गुलाब की कली व डंठल गाइड", "Bud Oval & Stem Guide",
                        "ऊपर एक अंडाकार कली और नीचे हल्की मुड़ी हुई डंठल रेखा बनाएं।",
                        "Draw a central bud oval and a gentle curved stem guide.",
                        "डंठल को हल्का 'S' आकार दें।", "Give the stem a graceful slight S-curve.",
                        listOf(
                            ovalStroke(500f, 345f, 165f, 155f, dashed = true, width = 3f),
                            stroke(500f to 500f, 485f to 680f, 515f to 860f, dashed = true, width = 2.8f)
                        )
                    ),
                    TutorialStep(
                        2, "बीच का स्पाइरल केंद्र", "Inner Spiral Core",
                        "गुलाब के बीच में घुमावदार स्पाइरल (Spiral) और पहली छोटी पंखुड़ी बनाएं।",
                        "Draw the tightly curled spiral center and innermost rose petals.",
                        "स्पाइरल को घड़ी की दिशा में घुमाएं।", "Keep the inner swirl tight and smooth.",
                        listOf(
                            arcStroke(500f, 305f, 42f, 28f, 0f, 320f, width = 4.2f),
                            stroke(455f to 315f, 450f to 385f, 505f to 405f, 555f to 375f, 545f to 308f, width = 4.4f)
                        )
                    ),
                    TutorialStep(
                        3, "मध्य पंखुड़ियाँ", "Middle Overlapping Petals",
                        "केंद्र के चारों ओर दिल के आकार की ओवरलैप होती हुई पंखुड़ियाँ बनाएं।",
                        "Wrap heart-like overlapping petals around the inner spiral.",
                        "पंखुड़ियों के ऊपरी किनारे हल्के बाहर मोड़ें।", "Curl the top edges of petals gently outward.",
                        listOf(
                            stroke(420f to 290f, 375f to 375f, 445f to 455f, 555f to 455f, 625f to 375f, 580f to 285f, width = 4.6f),
                            stroke(405f to 285f, 470f to 245f, 540f to 255f, 595f to 290f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        4, "बाहरी खुली पंखुड़ियाँ", "Outer Blooming Petals",
                        "नीचे और किनारों पर बड़ी खुली पंखुड़ियाँ व कटोरी जैसा बेस बनाएं।",
                        "Draw large sweeping outer petals framing the flower bloom.",
                        "पंखुड़ियों में लहराती रेखाएं रखें।", "Add gentle wave curves to the outer petal rims.",
                        listOf(
                            stroke(355f to 310f, 315f to 415f, 405f to 505f, 595f to 505f, 685f to 415f, 645f to 310f, width = 4.8f),
                            stroke(415f to 505f, 455f to 540f, 500f to 522f, 545f to 540f, 585f to 505f, width = 4.2f)
                        )
                    ),
                    TutorialStep(
                        5, "डंठल, कांटे व पत्तियाँ", "Stem, Thorns & Leaves",
                        "नीचे डंठल, दो छोटे कांटे और नसों वाली दो सुंदर पत्तियाँ जोड़ें।",
                        "Finish with the stem, small thorns, and two veined rose leaves.",
                        "पत्तियों के किनारे हल्के दांतेदार बनाएं।", "Add light leaf veins from the center rib.",
                        listOf(
                            stroke(490f to 532f, 478f to 680f, 505f to 860f, width = 4.6f),
                            stroke(510f to 532f, 498f to 680f, 525f to 860f, width = 4.6f),
                            stroke(482f to 670f, 355f to 610f, 315f to 665f, 415f to 705f, 480f to 680f, width = 4.4f),
                            stroke(365f to 648f, 468f to 678f, width = 2.8f),
                            stroke(505f to 725f, 635f to 675f, 675f to 730f, 585f to 765f, 512f to 738f, width = 4.4f),
                            stroke(522f to 732f, 628f to 712f, width = 2.8f)
                        )
                    )
                )
            ),

            // 12. NATURE - MOUNTAIN SUNSET
            makeTutorial(
                id = "mountain_sunset",
                titleEn = "Mountain Sunset",
                titleHi = "पहाड़ों का सूर्योदय",
                category = "Nature",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF0D47A1,
                steps = listOf(
                    TutorialStep(
                        1, "क्षितिज रेखा व फ्रेम", "Horizon & Frame Guide",
                        "कैनवास के बीच में एक क्षितिज (Horizon) रेखा और बाहरी फ्रेम बनाएं।",
                        "Draw a clean frame and horizontal horizon line across the middle.",
                        "क्षितिज रेखा बिल्कुल सीधी रखें।", "Keep the horizon line steady.",
                        listOf(
                            stroke(150f to 160f, 850f to 160f, 850f to 840f, 150f to 840f, closed = true, width = 3.2f),
                            stroke(150f to 560f, 850f to 560f, dashed = true, width = 2.8f)
                        )
                    ),
                    TutorialStep(
                        2, "बड़ी पहाड़ी चोटियाँ", "Layered Mountain Peaks",
                        "दो बड़ी त्रिकोण पर्वत चोटियाँ और पीछे एक छोटी पहाड़ी बनाएं।",
                        "Sketch two tall mountain peaks with a smaller ridge behind them.",
                        "चोटियों को हल्का असमान रखें ताकि प्राकृतिक दिखे।", "Vary peak heights for a natural landscape.",
                        listOf(
                            stroke(150f to 560f, 345f to 290f, 520f to 520f, width = 4.8f),
                            stroke(425f to 440f, 635f to 245f, 850f to 560f, width = 4.8f),
                            stroke(345f to 290f, 365f to 425f, 330f to 560f, width = 3.4f),
                            stroke(635f to 245f, 610f to 405f, 665f to 560f, width = 3.4f)
                        )
                    ),
                    TutorialStep(
                        3, "उगता सूरज व बादल", "Rising Sun & Clouds",
                        "दोनों पहाड़ों के बीच उगता गोल सूरज और आसमान में हल्के बादल बनाएं।",
                        "Draw the rising sun arc between the peaks and soft clouds above.",
                        "सूरज के चारों ओर हल्की किरणें दिखाएं।", "Keep cloud bases flat and tops puffy.",
                        listOf(
                            arcStroke(495f, 445f, 85f, 85f, 195f, 345f, width = 4.4f),
                            stroke(210f to 265f, 255f to 245f, 295f to 265f, 325f to 255f, 355f to 275f, 210f to 275f, closed = true, width = 3.6f),
                            stroke(680f to 215f, 725f to 195f, 775f to 215f, 810f to 228f, 680f to 228f, closed = true, width = 3.6f)
                        )
                    ),
                    TutorialStep(
                        4, "बहती नदी व किनारे", "Winding River",
                        "पहाड़ों के नीचे से आगे की तरफ चौड़ी होती हुई एक बहती नदी बनाएं।",
                        "Draw an S-shaped river widening as it comes toward the foreground.",
                        "दूर नदी पतली और पास चौड़ी बनाएं।", "Narrow the river near the horizon and widen it toward the bottom.",
                        listOf(
                            stroke(470f to 560f, 420f to 645f, 515f to 730f, 385f to 840f, width = 4.4f),
                            stroke(525f to 560f, 505f to 645f, 640f to 730f, 590f to 840f, width = 4.4f)
                        )
                    ),
                    TutorialStep(
                        5, "पाइन के पेड़ व पानी की लहरें", "Pine Trees & Ripples",
                        "किनारों पर देवदार (Pine) के पेड़ और नदी में पानी की हल्की लहरें जोड़ें।",
                        "Add silhouette pine trees on the banks and gentle water ripples.",
                        "पेड़ों को त्रिकोणीय परतों में बनाएं।", "Stack triangular pine branches down each trunk.",
                        listOf(
                            stroke(230f to 680f, 230f to 780f, width = 4f),
                            stroke(185f to 740f, 230f to 650f, 275f to 740f, closed = true, width = 3.8f),
                            stroke(195f to 695f, 230f to 615f, 265f to 695f, closed = true, width = 3.8f),
                            stroke(755f to 670f, 755f to 790f, width = 4f),
                            stroke(710f to 745f, 755f to 645f, 800f to 745f, closed = true, width = 3.8f),
                            stroke(465f to 685f, 535f to 685f, width = 2.8f),
                            stroke(485f to 765f, 575f to 765f, width = 2.8f)
                        )
                    )
                )
            ),

            // 13. OBJECTS - SPORTS CAR
            makeTutorial(
                id = "sports_car",
                titleEn = "Super Sports Car",
                titleHi = "सुपर स्पोर्ट्स कार",
                category = "Objects",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1565C0,
                steps = listOf(
                    TutorialStep(
                        1, "बुनियादी लंबा बॉक्स व पहिये गाइड", "Base Body & Wheel Guides",
                        "कार की लंबाई के लिए निचली बेस लाइन और दो पहियों के गाइड गोले बनाएं।",
                        "Draw the horizontal ground guide and two wheel placement circles.",
                        "दोनों पहिये बराबर ऊँचाई पर रखें।", "Keep both wheel circles aligned along the ground line.",
                        listOf(
                            stroke(140f to 635f, 860f to 635f, dashed = true, width = 2.8f),
                            ovalStroke(300f, 595f, 72f, 72f, dashed = true, width = 3f),
                            ovalStroke(700f, 595f, 72f, 72f, dashed = true, width = 3f)
                        )
                    ),
                    TutorialStep(
                        2, "एयरोडायनामिक कार बॉडी", "Aerodynamic Silhouette",
                        "आगे से झुकी हुई और पीछे ऊँची उठती स्पोर्ट्स कार की मुख्य बॉडी बनाएं।",
                        "Draw the sleek low-slung sports car hood, roof curve, and rear deck.",
                        "आगे का बोनट लंबा और छत स्पोर्टी रखें।", "Slope the windshield smoothly back into the roofline.",
                        listOf(
                            stroke(140f to 585f, 155f to 520f, 345f to 475f, 475f to 390f, 645f to 395f, 795f to 475f, 855f to 510f, 845f to 595f, 778f to 595f, width = 5f),
                            stroke(222f to 595f, 140f to 585f, width = 4.6f),
                            stroke(378f to 595f, 622f to 595f, width = 4.6f)
                        )
                    ),
                    TutorialStep(
                        3, "खिड़की, दरवाज़ा व हेडलाइट", "Cabin Windows & Headlights",
                        "साइड विंडो, स्पोर्टी दरवाज़े की लाइन और नुकीली हेडलाइट बनाएं।",
                        "Add the side cabin glass, aerodynamic door line, and sharp headlight.",
                        "खिड़की को आगे से पीछे की ओर पतला करें।", "Taper the side window toward the rear.",
                        listOf(
                            stroke(395f to 475f, 485f to 412f, 632f to 415f, 710f to 475f, closed = true, width = 4f),
                            stroke(545f to 414f, 545f to 475f, width = 3.4f),
                            stroke(170f to 522f, 245f to 505f, 225f to 538f, closed = true, width = 4f),
                            stroke(405f to 530f, 605f to 515f, 635f to 565f, width = 3.6f)
                        )
                    ),
                    TutorialStep(
                        4, "पहिये व स्पोर्टी अलॉय रिम", "Wheels & Alloy Rims",
                        "दोनों पहिये, अंदर के रिम और स्पोर्टी स्पोक (Spokes) बनाएं।",
                        "Outline both tires, inner alloy rims, and star-like wheel spokes.",
                        "बीच का हब सेंटर में रखें।", "Center the hub cap neatly inside each wheel.",
                        listOf(
                            ovalStroke(300f, 595f, 74f, 74f, width = 5f),
                            ovalStroke(300f, 595f, 46f, 46f, width = 3.8f),
                            ovalStroke(700f, 595f, 74f, 74f, width = 5f),
                            ovalStroke(700f, 595f, 46f, 46f, width = 3.8f),
                            stroke(300f to 550f, 300f to 640f, width = 3f),
                            stroke(255f to 595f, 345f to 595f, width = 3f),
                            stroke(700f to 550f, 700f to 640f, width = 3f),
                            stroke(655f to 595f, 745f to 595f, width = 3f)
                        )
                    ),
                    TutorialStep(
                        5, "रियर स्पॉइलर व गति रेखाएं", "Rear Spoiler & Speed Lines",
                        "पीछे स्पोर्टी स्पॉइलर, जमीन की छाया और गति रेखाएं जोड़ें।",
                        "Add the rear wing spoiler, under-car shadow, and speed lines.",
                        "स्पीड लाइन्स से कार तेज़ चलती हुई दिखेगी।", "Horizontal speed lines give motion energy.",
                        listOf(
                            stroke(795f to 475f, 835f to 435f, 875f to 438f, width = 4.4f),
                            stroke(155f to 670f, 845f to 670f, width = 3.2f),
                            stroke(745f to 360f, 895f to 360f, width = 2.8f),
                            stroke(785f to 390f, 920f to 390f, width = 2.8f)
                        )
                    )
                )
            )
        )
    }
}

object CuratedCatalog {
    val allTutorials: List<SketchTutorial> by lazy {
        CuratedSportsAndBollywood.tutorials + CuratedAnimeAndMore.tutorials
    }

    val defaultCategories: List<String> = listOf(
        "All",
        "Indian Cricket",
        "Football",
        "Bollywood",
        "Anime & Cartoon",
        "Animals",
        "Nature",
        "Objects"
    )
}
