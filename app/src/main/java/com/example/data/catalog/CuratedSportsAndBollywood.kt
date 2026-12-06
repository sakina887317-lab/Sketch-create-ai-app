package com.example.data.catalog

import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchTutorial

object CuratedSportsAndBollywood {

    val tutorials: List<SketchTutorial> by lazy {
        listOf(
            // --- INDIAN CRICKET ---
            buildPortraitTutorial(
                id = "ms_dhoni",
                titleEn = "MS Dhoni",
                titleHi = "एमएस धोनी",
                category = "Indian Cricket",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1565C0,
                jawWidth = 178f,
                hairStrokes = listOf(
                    stroke(330f to 360f, 345f to 260f, 430f to 205f, 520f to 202f, 620f to 230f, 675f to 315f, 672f to 385f),
                    stroke(365f to 290f, 455f to 255f, 575f to 265f, 645f to 310f)
                ),
                headgearStrokes = listOf(
                    // Iconic Captain Cool Cricket Cap visor
                    stroke(325f to 315f, 420f to 265f, 580f to 265f, 675f to 315f, width = 5f),
                    stroke(335f to 322f, 500f to 348f, 678f to 318f, width = 5.5f),
                    stroke(470f to 230f, 530f to 230f, 522f to 262f, 478f to 262f, closed = true, width = 3.2f)
                ),
                browStrokes = listOf(
                    stroke(375f to 398f, 432f to 392f, 468f to 402f, width = 5f),
                    stroke(532f to 402f, 570f to 392f, 625f to 398f, width = 5f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(422f, 425f, 34f, 15f, width = 4f),
                    ovalStroke(578f, 425f, 34f, 15f, width = 4f),
                    ovalStroke(424f, 425f, 10f, 10f, width = 3.5f),
                    ovalStroke(576f, 425f, 10f, 10f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 422f, 492f to 500f, 475f to 516f, 500f to 522f, 524f to 516f, 508f to 500f),
                    stroke(442f to 566f, 500f to 562f, 558f to 566f, width = 4.2f),
                    stroke(455f to 574f, 500f to 588f, 545f to 574f, width = 3.5f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(332f to 480f, 365f to 575f, 445f to 625f, 500f to 636f, 555f to 625f, 635f to 575f, 668f to 480f, width = 4f),
                    stroke(430f to 545f, 500f to 538f, 570f to 545f, width = 3.6f),
                    stroke(468f to 598f, 500f to 612f, 532f to 598f, width = 3.2f)
                ),
                collarStrokes = listOf(
                    stroke(422f to 735f, 310f to 780f, 250f to 870f, width = 4.6f),
                    stroke(578f to 735f, 690f to 780f, 750f to 870f, width = 4.6f),
                    stroke(418f to 725f, 465f to 778f, 500f to 762f, 535f to 778f, 582f to 725f, width = 4.4f)
                ),
                shadingStrokes = listOf(
                    stroke(352f to 495f, 378f to 530f, width = 2.6f),
                    stroke(364f to 520f, 392f to 552f, width = 2.6f),
                    stroke(648f to 495f, 622f to 530f, width = 2.6f),
                    stroke(636f to 520f, 608f to 552f, width = 2.6f),
                    stroke(445f to 665f, 480f to 710f, width = 2.8f),
                    stroke(555f to 665f, 520f to 710f, width = 2.8f)
                ),
                hairDescHi = "एमएस धोनी की सिग्नेचर क्रिकेट कैप, वाइज़र व साइड के बाल बनाएं।",
                hairDescEn = "Sketch MS Dhoni's iconic cricket cap, curved visor, and side hair.",
                featureDescHi = "संतुलित नाक, शांत मुस्कान और हल्की दाढ़ी-मूंछ का आकार जोड़ें।",
                featureDescEn = "Draw the structured nose, calm smile, and Dhoni's neat beard and mustache.",
                finalDescHi = "कैप के नीचे, गालों और गर्दन पर हल्की पेंसिल शेडिंग जोड़ें।",
                finalDescEn = "Add light pencil shading beneath the cap brim, cheekbones, and neck."
            ),

            buildPortraitTutorial(
                id = "virat_kohli",
                titleEn = "Virat Kohli",
                titleHi = "विराट कोहली",
                category = "Indian Cricket",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1E88E5,
                jawWidth = 166f,
                hairStrokes = listOf(
                    stroke(340f to 360f, 355f to 250f, 435f to 180f, 515f to 170f, 600f to 190f, 658f to 260f, 662f to 360f, width = 4.8f),
                    stroke(372f to 312f, 438f to 265f, 515f to 255f, 595f to 268f, 642f to 318f, width = 4.2f),
                    stroke(440f to 205f, 475f to 252f, width = 3.2f),
                    stroke(515f to 190f, 542f to 248f, width = 3.2f)
                ),
                browStrokes = listOf(
                    stroke(376f to 398f, 435f to 386f, 472f to 400f, width = 5.4f),
                    stroke(528f to 400f, 565f to 386f, 624f to 398f, width = 5.4f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(574f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(428f, 424f, 9f, 9f, width = 3.6f),
                    ovalStroke(572f, 424f, 9f, 9f, width = 3.6f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 420f, 494f to 498f, 478f to 514f, 500f to 522f, 522f to 514f, 506f to 498f),
                    stroke(446f to 564f, 500f to 558f, 554f to 564f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    // Kohli's signature sculpted full beard
                    stroke(335f to 468f, 355f to 570f, 430f to 645f, 500f to 676f, 570f to 645f, 645f to 570f, 665f to 468f, width = 5f),
                    stroke(372f to 518f, 428f to 548f, 462f to 544f, 500f to 536f, 538f to 544f, 572f to 548f, 628f to 518f, width = 4.2f),
                    stroke(462f to 596f, 500f to 656f, 538f to 596f, width = 3.4f)
                ),
                collarStrokes = listOf(
                    stroke(422f to 735f, 290f to 785f, 245f to 870f, width = 4.6f),
                    stroke(578f to 735f, 710f to 785f, 755f to 870f, width = 4.6f),
                    stroke(424f to 735f, 500f to 795f, 576f to 735f, width = 4.4f)
                ),
                shadingStrokes = listOf(
                    stroke(385f to 605f, 405f to 635f, width = 3f),
                    stroke(418f to 620f, 435f to 650f, width = 3f),
                    stroke(615f to 605f, 595f to 635f, width = 3f),
                    stroke(582f to 620f, 565f to 650f, width = 3f),
                    stroke(455f to 690f, 490f to 730f, width = 2.8f)
                ),
                hairDescHi = "विराट कोहली के ऊपर उठे हुए स्टाइलिश बाल और शार्प फेड हेयरलाइन बनाएं।",
                hairDescEn = "Draw Virat Kohli's styled quiff hair and crisp side fade.",
                featureDescHi = "सीधी नाक और विराट कोहली की घनी, सुडौल दाढ़ी व मूंछ बनाएं।",
                featureDescEn = "Add the nose bridge and Kohli's signature sculpted full beard and mustache.",
                finalDescHi = "दाढ़ी के बालों में छोटे स्ट्रोक और गर्दन के नीचे शेडिंग करें।",
                finalDescEn = "Add fine beard texture strokes and clean neck shading."
            ),

            buildPortraitTutorial(
                id = "rohit_sharma",
                titleEn = "Rohit Sharma",
                titleHi = "रोहित शर्मा",
                category = "Indian Cricket",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF0D47A1,
                jawWidth = 186f,
                hairStrokes = listOf(
                    stroke(325f to 365f, 340f to 255f, 425f to 200f, 505f to 192f, 590f to 205f, 662f to 265f, 675f to 365f, width = 4.6f),
                    stroke(358f to 305f, 450f to 275f, 565f to 280f, 645f to 312f, width = 4f)
                ),
                browStrokes = listOf(
                    stroke(378f to 398f, 432f to 390f, 468f to 400f, width = 4.8f),
                    stroke(532f to 400f, 568f to 390f, 622f to 398f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 428f, 32f, 15f, width = 4f),
                    ovalStroke(574f, 428f, 32f, 15f, width = 4f),
                    ovalStroke(426f, 428f, 9f, 9f, width = 3.4f),
                    ovalStroke(574f, 428f, 9f, 9f, width = 3.4f)
                ),
                noseMouthStrokes = listOf(
                    stroke(496f to 424f, 488f to 500f, 472f to 516f, 500f to 524f, 528f to 516f, 512f to 500f),
                    stroke(444f to 562f, 500f to 574f, 556f to 562f, width = 4.2f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(328f to 480f, 355f to 585f, 435f to 644f, 500f to 662f, 565f to 644f, 645f to 585f, 672f to 480f, width = 4.6f),
                    stroke(432f to 544f, 500f to 538f, 568f to 544f, width = 4f)
                ),
                collarStrokes = listOf(
                    stroke(415f to 735f, 295f to 785f, 245f to 870f, width = 4.5f),
                    stroke(585f to 735f, 705f to 785f, 755f to 870f, width = 4.5f),
                    stroke(420f to 730f, 500f to 785f, 580f to 730f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(352f to 510f, 376f to 545f, width = 2.8f),
                    stroke(648f to 510f, 624f to 545f, width = 2.8f),
                    stroke(445f to 675f, 485f to 718f, width = 2.8f),
                    stroke(555f to 675f, 515f to 718f, width = 2.8f)
                ),
                hairDescHi = "रोहित शर्मा के प्राकृतिक छोटे बालों की गोल आउटलाइन बनाएं।",
                hairDescEn = "Draw Rohit Sharma's neat rounded hair outline.",
                featureDescHi = "मुस्कान, नाक और रोहित की सुडौल दाढ़ी जोड़ें।",
                featureDescEn = "Add Rohit's warm smile, nose contours, and full rounded beard.",
                finalDescHi = "दाढ़ी व कॉलर के पास हल्की छाया और जर्सी की रेखाएं पूरा करें।",
                finalDescEn = "Finish with soft beard shading and Indian jersey collar lines."
            ),

            buildPortraitTutorial(
                id = "sachin_tendulkar",
                titleEn = "Sachin Tendulkar",
                titleHi = "सचिन तेंदुलकर",
                category = "Indian Cricket",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1976D2,
                jawWidth = 176f,
                hairStrokes = listOf(
                    // Curly iconic hair waves
                    stroke(320f to 365f, 315f to 275f, 360f to 220f, 430f to 190f, 505f to 185f, 585f to 195f, 650f to 235f, 682f to 295f, 678f to 370f, width = 4.6f),
                    arcStroke(385f, 280f, 45f, 28f, 180f, 360f, width = 3.8f),
                    arcStroke(475f, 265f, 50f, 26f, 180f, 360f, width = 3.8f),
                    arcStroke(575f, 275f, 48f, 28f, 180f, 360f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(380f to 396f, 434f to 390f, 470f to 398f, width = 4.6f),
                    stroke(530f to 398f, 566f to 390f, 620f to 396f, width = 4.6f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 426f, 32f, 15f, width = 4f),
                    ovalStroke(574f, 426f, 32f, 15f, width = 4f),
                    ovalStroke(426f, 426f, 9f, 9f, width = 3.4f),
                    ovalStroke(574f, 426f, 9f, 9f, width = 3.4f)
                ),
                noseMouthStrokes = listOf(
                    stroke(495f to 424f, 488f to 498f, 470f to 514f, 500f to 522f, 530f to 514f, 512f to 498f),
                    stroke(438f to 560f, 470f to 580f, 500f to 584f, 530f to 580f, 562f to 560f, width = 4.2f),
                    stroke(452f to 568f, 500f to 574f, 548f to 568f, width = 3.2f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(365f to 530f, 388f to 565f, width = 2.6f),
                    stroke(635f to 530f, 612f to 565f, width = 2.6f)
                ),
                collarStrokes = listOf(
                    stroke(422f to 735f, 295f to 785f, 250f to 870f, width = 4.5f),
                    stroke(578f to 735f, 705f to 785f, 750f to 870f, width = 4.5f),
                    stroke(426f to 732f, 470f to 788f, 500f to 768f, 530f to 788f, 574f to 732f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(345f to 270f, 368f to 315f, width = 2.6f),
                    stroke(645f to 270f, 622f to 315f, width = 2.6f),
                    stroke(455f to 675f, 495f to 722f, width = 2.8f)
                ),
                hairDescHi = "सचिन तेंदुलकर के प्रसिद्ध घुंघराले बालों की लहरदार आउटलाइन बनाएं।",
                hairDescEn = "Draw Sachin Tendulkar's iconic wavy curly hair.",
                featureDescHi = "उनकी सौम्य मुस्कान, गालों की रेखाएं और नाक जोड़ें।",
                featureDescEn = "Add Sachin's warm smile, gentle cheek contours, and nose.",
                finalDescHi = "घुंघराले बालों में छाया व कॉलर के विवरण पूरा करें।",
                finalDescEn = "Finish with curly hair shading and jersey collar details."
            ),

            buildPortraitTutorial(
                id = "hardik_pandya",
                titleEn = "Hardik Pandya",
                titleHi = "हार्दिक पांड्या",
                category = "Indian Cricket",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF0288D1,
                jawWidth = 158f,
                hairStrokes = listOf(
                    // Sharp spiky fade haircut
                    stroke(348f to 360f, 355f to 275f, 395f to 210f, 445f to 168f, 495f to 205f, 535f to 162f, 580f to 202f, 625f to 175f, 652f to 265f, 652f to 360f, width = 4.6f),
                    stroke(385f to 305f, 445f to 258f, 555f to 258f, 615f to 305f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(378f to 395f, 435f to 384f, 472f to 396f, width = 4.8f),
                    stroke(528f to 396f, 565f to 384f, 622f to 395f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    // Stylish sunglasses option + eyes
                    stroke(365f to 412f, 468f to 412f, 460f to 452f, 378f to 452f, closed = true, width = 4.2f),
                    stroke(532f to 412f, 635f to 412f, 622f to 452f, 540f to 452f, closed = true, width = 4.2f),
                    stroke(468f to 422f, 532f to 422f, width = 4f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 432f, 492f to 502f, 476f to 516f, 500f to 522f, 524f to 516f, 508f to 502f),
                    stroke(452f to 562f, 500f to 568f, 548f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(350f to 492f, 385f to 580f, 455f to 635f, 500f to 654f, 545f to 635f, 615f to 580f, 650f to 492f, width = 4.2f),
                    ovalStroke(334f, 495f, 9f, 9f, width = 3.4f) // Stud earring
                ),
                collarStrokes = listOf(
                    stroke(426f to 735f, 305f to 785f, 255f to 870f, width = 4.5f),
                    stroke(574f to 735f, 695f to 785f, 745f to 870f, width = 4.5f),
                    stroke(426f to 735f, 500f to 785f, 574f to 735f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(385f to 422f, 410f to 444f, width = 2.6f),
                    stroke(552f to 422f, 577f to 444f, width = 2.6f),
                    stroke(465f to 675f, 500f to 718f, width = 2.8f)
                ),
                hairDescHi = "हार्दिक पांड्या के स्पाइकी स्टाइलिश बाल और साइड फेड बनाएं।",
                hairDescEn = "Sketch Hardik Pandya's spiky hair and sharp side fade.",
                featureDescHi = "तीखी नाक, हल्की चिन दाढ़ी और कान की बाली जोड़ें।",
                featureDescEn = "Draw the sharp nose, trimmed jawline beard, and ear stud.",
                finalDescHi = "चश्मे पर हल्की चमक की रेखाएं और गर्दन पर शेडिंग जोड़ें।",
                finalDescEn = "Add light lens reflections on the shades and neck shading."
            ),

            buildPortraitTutorial(
                id = "jasprit_bumrah",
                titleEn = "Jasprit Bumrah",
                titleHi = "जसप्रीत बुमराह",
                category = "Indian Cricket",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1565C0,
                jawWidth = 168f,
                hairStrokes = listOf(
                    stroke(335f to 365f, 345f to 260f, 430f to 205f, 500f to 198f, 570f to 205f, 655f to 260f, 665f to 365f, width = 4.6f),
                    stroke(375f to 292f, 500f to 272f, 625f to 292f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(378f to 392f, 432f to 384f, 470f to 396f, width = 4.8f),
                    stroke(530f to 396f, 568f to 384f, 622f to 392f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 32f, 15f, width = 4f),
                    ovalStroke(574f, 424f, 32f, 15f, width = 4f),
                    ovalStroke(426f, 424f, 9f, 9f, width = 3.4f),
                    ovalStroke(574f, 424f, 9f, 9f, width = 3.4f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 422f, 492f to 500f, 474f to 516f, 500f to 524f, 526f to 516f, 508f to 500f),
                    stroke(448f to 562f, 500f to 574f, 552f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(342f to 480f, 368f to 575f, 445f to 638f, 500f to 656f, 555f to 638f, 632f to 575f, 658f to 480f, width = 4.4f),
                    stroke(438f to 544f, 500f to 538f, 562f to 544f, width = 3.8f)
                ),
                collarStrokes = listOf(
                    stroke(422f to 735f, 300f to 785f, 250f to 870f, width = 4.5f),
                    stroke(578f to 735f, 700f to 785f, 750f to 870f, width = 4.5f),
                    stroke(422f to 735f, 500f to 788f, 578f to 735f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(365f to 520f, 385f to 555f, width = 2.6f),
                    stroke(635f to 520f, 615f to 555f, width = 2.6f),
                    stroke(462f to 680f, 495f to 725f, width = 2.8f)
                ),
                hairDescHi = "जसप्रीत बुमराह के छोटे संवरे हुए बाल बनाएं।",
                hairDescEn = "Draw Jasprit Bumrah's neat short hair contour.",
                featureDescHi = "एकाग्र मुस्कान और साफ सुडौल दाढ़ी की रेखाएं जोड़ें।",
                featureDescEn = "Add Bumrah's focused expression, nose, and neatly trimmed beard.",
                finalDescHi = "गालों व दाढ़ी पर हल्की शेडिंग देकर स्केच पूरा करें।",
                finalDescEn = "Complete with light cheek and beard shading."
            ),

            // --- FOOTBALL ---
            buildPortraitTutorial(
                id = "cristiano_ronaldo",
                titleEn = "Cristiano Ronaldo",
                titleHi = "क्रिस्टियानो रोनाल्डो",
                category = "Football",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1565C0,
                jawWidth = 160f,
                hairStrokes = listOf(
                    // Iconic chiseled quiff
                    stroke(345f to 360f, 355f to 255f, 425f to 178f, 515f to 165f, 608f to 188f, 658f to 258f, 655f to 360f, width = 4.8f),
                    stroke(365f to 305f, 430f to 255f, 515f to 260f, 585f to 252f, 640f to 308f, width = 4.2f),
                    stroke(445f to 195f, 490f to 245f, width = 3.2f),
                    stroke(535f to 188f, 568f to 242f, width = 3.2f)
                ),
                browStrokes = listOf(
                    stroke(376f to 396f, 434f to 382f, 474f to 398f, width = 5f),
                    stroke(526f to 398f, 566f to 382f, 624f to 396f, width = 5f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 422f, 32f, 14f, width = 4f),
                    ovalStroke(574f, 422f, 32f, 14f, width = 4f),
                    ovalStroke(426f, 422f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 422f, 9f, 9f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 418f, 490f to 498f, 476f to 514f, 500f to 522f, 524f to 514f, 510f to 498f),
                    stroke(445f to 562f, 500f to 570f, 555f to 562f, width = 4.2f)
                ),
                beardOrDetailStrokes = listOf(
                    // Sharp cheekbone structure lines
                    stroke(362f to 468f, 405f to 522f, width = 2.8f),
                    stroke(638f to 468f, 595f to 522f, width = 2.8f)
                ),
                collarStrokes = listOf(
                    stroke(424f to 735f, 290f to 785f, 240f to 870f, width = 4.6f),
                    stroke(576f to 735f, 710f to 785f, 760f to 870f, width = 4.6f),
                    stroke(424f to 735f, 500f to 795f, 576f to 735f, width = 4.4f)
                ),
                shadingStrokes = listOf(
                    stroke(352f to 495f, 392f to 555f, width = 2.8f),
                    stroke(648f to 495f, 608f to 555f, width = 2.8f),
                    stroke(450f to 675f, 488f to 725f, width = 2.8f),
                    stroke(550f to 675f, 512f to 725f, width = 2.8f)
                ),
                hairDescHi = "रोनाल्डो के प्रसिद्ध उठे हुए फ्रंट क्विफ़ बाल बनाएं।",
                hairDescEn = "Draw Cristiano Ronaldo's iconic sculpted quiff hairstyle.",
                featureDescHi = "तेज नाक, आत्मविश्वासी मुस्कान और शार्प चीकबोन रेखाएं जोड़ें।",
                featureDescEn = "Add the sharp nose, confident smile, and chiseled cheekbone lines.",
                finalDescHi = "गालों के किनारों और गर्दन पर गहराई के लिए शेडिंग करें।",
                finalDescEn = "Shade the cheekbones, jawline, and neck for a 3D finish."
            ),

            buildPortraitTutorial(
                id = "lionel_messi",
                titleEn = "Lionel Messi",
                titleHi = "लियोनेल मेस्सी",
                category = "Football",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF0288D1,
                jawWidth = 164f,
                hairStrokes = listOf(
                    stroke(342f to 362f, 355f to 248f, 435f to 192f, 515f to 188f, 605f to 202f, 656f to 265f, 658f to 362f, width = 4.6f),
                    stroke(372f to 315f, 465f to 275f, 575f to 265f, 638f to 305f, width = 4f)
                ),
                browStrokes = listOf(
                    stroke(376f to 398f, 432f to 390f, 468f to 398f, width = 4.8f),
                    stroke(532f to 398f, 568f to 390f, 624f to 398f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 426f, 32f, 15f, width = 4f),
                    ovalStroke(574f, 426f, 32f, 15f, width = 4f),
                    ovalStroke(426f, 426f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 426f, 9f, 9f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 424f, 492f to 500f, 476f to 516f, 500f to 522f, 524f to 516f, 508f to 500f),
                    stroke(452f to 562f, 500f to 566f, 548f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(340f to 475f, 365f to 575f, 438f to 638f, 500f to 660f, 562f to 638f, 635f to 575f, 660f to 475f, width = 4.8f),
                    stroke(435f to 544f, 500f to 538f, 565f to 544f, width = 4f)
                ),
                collarStrokes = listOf(
                    stroke(424f to 735f, 295f to 785f, 250f to 870f, width = 4.5f),
                    stroke(576f to 735f, 705f to 785f, 750f to 870f, width = 4.5f),
                    // Argentina stripes
                    stroke(395f to 755f, 395f to 870f, width = 3.2f),
                    stroke(605f to 755f, 605f to 870f, width = 3.2f)
                ),
                shadingStrokes = listOf(
                    stroke(375f to 580f, 400f to 620f, width = 2.8f),
                    stroke(625f to 580f, 600f to 620f, width = 2.8f),
                    stroke(455f to 678f, 492f to 722f, width = 2.8f)
                ),
                hairDescHi = "मेस्सी के साइड-स्वेप्ट बालों की सहज आउटलाइन बनाएं।",
                hairDescEn = "Draw Lionel Messi's side-swept hair contour.",
                featureDescHi = "शांत मुस्कान और लियोनेल मेस्सी की घनी दाढ़ी बनाएं।",
                featureDescEn = "Add Messi's calm expression and neat full beard.",
                finalDescHi = "दाढ़ी का टेक्सचर और धारीदार फुटबॉल जर्सी कॉलर पूरा करें।",
                finalDescEn = "Finish beard texture and striped football jersey lines."
            ),

            buildPortraitTutorial(
                id = "neymar_jr",
                titleEn = "Neymar Jr",
                titleHi = "नेमार जूनियर",
                category = "Football",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1E88E5,
                jawWidth = 156f,
                hairStrokes = listOf(
                    stroke(345f to 360f, 340f to 260f, 405f to 190f, 500f to 175f, 595f to 190f, 655f to 260f, 655f to 360f, width = 4.6f),
                    arcStroke(420f, 255f, 40f, 24f, 180f, 360f, width = 3.6f),
                    arcStroke(505f, 245f, 44f, 24f, 180f, 360f, width = 3.6f),
                    arcStroke(585f, 260f, 38f, 22f, 180f, 360f, width = 3.6f)
                ),
                browStrokes = listOf(
                    stroke(380f to 396f, 435f to 388f, 470f to 398f, width = 4.6f),
                    stroke(530f to 398f, 565f to 388f, 620f to 396f, width = 4.6f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(574f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(426f, 424f, 9f, 9f, width = 3.4f),
                    ovalStroke(574f, 424f, 9f, 9f, width = 3.4f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 422f, 492f to 498f, 476f to 514f, 500f to 522f, 524f to 514f, 508f to 498f),
                    stroke(450f to 562f, 500f to 568f, 550f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(435f to 544f, 500f to 538f, 565f to 544f, width = 3.6f),
                    stroke(452f to 612f, 500f to 654f, 548f to 612f, width = 3.8f)
                ),
                collarStrokes = listOf(
                    stroke(426f to 735f, 305f to 785f, 255f to 870f, width = 4.5f),
                    stroke(574f to 735f, 695f to 785f, 745f to 870f, width = 4.5f),
                    stroke(426f to 735f, 500f to 785f, 574f to 735f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(360f to 500f, 392f to 550f, width = 2.6f),
                    stroke(640f to 500f, 608f to 550f, width = 2.6f)
                ),
                hairDescHi = "नेमार जूनियर के ऊपरी घुंघराले व फेड बाल बनाएं।",
                hairDescEn = "Draw Neymar Jr's textured curly top hair and faded sides.",
                featureDescHi = "आकर्षक नाक, मुस्कान और हल्की गोटी दाढ़ी जोड़ें।",
                featureDescEn = "Add the nose, smile, and Neymar's light goatee.",
                finalDescHi = "बालों व गालों पर शेडिंग जोड़कर स्केच पूरा करें।",
                finalDescEn = "Complete with hair texture shading and collar lines."
            ),

            buildPortraitTutorial(
                id = "kylian_mbappe",
                titleEn = "Kylian Mbappe",
                titleHi = "किलियन एम्बाप्पे",
                category = "Football",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF0D47A1,
                jawWidth = 172f,
                hairStrokes = listOf(
                    stroke(332f to 360f, 345f to 260f, 430f to 210f, 500f to 204f, 570f to 210f, 655f to 260f, 668f to 360f, width = 4.6f),
                    stroke(365f to 305f, 500f to 285f, 635f to 305f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(378f to 394f, 432f to 386f, 470f to 396f, width = 4.8f),
                    stroke(530f to 396f, 568f to 386f, 622f to 394f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 32f, 15f, width = 4f),
                    ovalStroke(574f, 424f, 32f, 15f, width = 4f),
                    ovalStroke(426f, 424f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 424f, 9f, 9f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(496f to 424f, 486f to 498f, 468f to 516f, 500f to 524f, 532f to 516f, 514f to 498f),
                    stroke(442f to 562f, 475f to 578f, 500f to 582f, 525f to 578f, 558f to 562f, width = 4.4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(452f to 624f, 500f to 644f, 548f to 624f, width = 3.2f)
                ),
                collarStrokes = listOf(
                    stroke(422f to 735f, 295f to 785f, 250f to 870f, width = 4.5f),
                    stroke(578f to 735f, 705f to 785f, 750f to 870f, width = 4.5f),
                    stroke(422f to 735f, 500f to 785f, 578f to 735f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(365f to 260f, 395f to 285f, width = 2.6f),
                    stroke(635f to 260f, 605f to 285f, width = 2.6f),
                    stroke(460f to 680f, 495f to 725f, width = 2.8f)
                ),
                hairDescHi = "एम्बाप्पे का साफ छोटा बज़-कट हेयरस्टाइल बनाएं।",
                hairDescEn = "Draw Kylian Mbappe's clean, short buzz-cut hairline.",
                featureDescHi = "चौड़ी मुस्कान और नाक की संतुलित रेखाएं बनाएं।",
                featureDescEn = "Add Mbappe's energetic smile and balanced nose contours.",
                finalDescHi = "हल्की शेडिंग से चेहरे व जर्सी में गहराई जोड़ें।",
                finalDescEn = "Finish with clean tonal shading along the hair and neck."
            ),

            // --- BOLLYWOOD ---
            buildPortraitTutorial(
                id = "shah_rukh_khan",
                titleEn = "Shah Rukh Khan",
                titleHi = "शाहरुख खान",
                category = "Bollywood",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1565C0,
                jawWidth = 160f,
                hairStrokes = listOf(
                    // SRK's iconic swept bangs
                    stroke(335f to 360f, 338f to 245f, 425f to 175f, 515f to 170f, 610f to 195f, 668f to 275f, 662f to 365f, width = 4.8f),
                    stroke(365f to 300f, 420f to 335f, 495f to 265f, 555f to 325f, 635f to 285f, width = 4.2f),
                    stroke(445f to 190f, 475f to 255f, width = 3.2f)
                ),
                browStrokes = listOf(
                    stroke(376f to 396f, 434f to 384f, 472f to 398f, width = 4.8f),
                    stroke(528f to 398f, 566f to 384f, 624f to 396f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 33f, 15f, width = 4f),
                    ovalStroke(574f, 424f, 33f, 15f, width = 4f),
                    ovalStroke(426f, 424f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 424f, 9f, 9f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 420f, 492f to 502f, 478f to 516f, 500f to 522f, 522f to 516f, 508f to 502f),
                    stroke(442f to 562f, 475f to 578f, 500f to 580f, 525f to 578f, 558f to 562f, width = 4.2f)
                ),
                beardOrDetailStrokes = listOf(
                    // Iconic dimples
                    arcStroke(408f, 558f, 14f, 22f, 120f, 240f, width = 3f),
                    arcStroke(592f, 558f, 14f, 22f, -60f, 60f, width = 3f)
                ),
                collarStrokes = listOf(
                    stroke(424f to 735f, 290f to 785f, 240f to 870f, width = 4.5f),
                    stroke(576f to 735f, 710f to 785f, 760f to 870f, width = 4.5f),
                    stroke(424f to 725f, 468f to 810f, 500f to 855f, 532f to 810f, 576f to 725f, width = 4.4f)
                ),
                shadingStrokes = listOf(
                    stroke(360f to 480f, 395f to 540f, width = 2.6f),
                    stroke(640f to 480f, 605f to 540f, width = 2.6f),
                    stroke(452f to 675f, 488f to 725f, width = 2.8f)
                ),
                hairDescHi = "शाहरुख खान के घने और माथे पर गिरते सिग्नेचर बाल बनाएं।",
                hairDescEn = "Draw Shah Rukh Khan's voluminous swept hair and signature bangs.",
                featureDescHi = "आकर्षक मुस्कान और दोनों गालों पर डिंपल (Dimples) की रेखाएं जोड़ें।",
                featureDescEn = "Add SRK's charming smile and signature cheek dimples.",
                finalDescHi = "बालों की परतों व खुले शर्ट कॉलर में हल्की शेडिंग जोड़ें।",
                finalDescEn = "Finish with layered hair shading and open shirt collar lines."
            ),

            buildPortraitTutorial(
                id = "salman_khan",
                titleEn = "Salman Khan",
                titleHi = "सलमान खान",
                category = "Bollywood",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1976D2,
                jawWidth = 184f,
                hairStrokes = listOf(
                    stroke(326f to 362f, 336f to 250f, 425f to 190f, 505f to 186f, 595f to 198f, 666f to 262f, 674f to 362f, width = 4.8f),
                    stroke(365f to 292f, 470f to 265f, 580f to 272f, 642f to 308f, width = 4f)
                ),
                browStrokes = listOf(
                    stroke(376f to 396f, 434f to 386f, 472f to 398f, width = 5.2f),
                    stroke(528f to 398f, 566f to 386f, 624f to 396f, width = 5.2f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 426f, 33f, 15f, width = 4f),
                    ovalStroke(574f, 426f, 33f, 15f, width = 4f),
                    ovalStroke(426f, 426f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 426f, 9f, 9f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 424f, 490f to 500f, 474f to 516f, 500f to 524f, 526f to 516f, 510f to 500f),
                    stroke(448f to 562f, 500f to 570f, 552f to 562f, width = 4.2f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(340f to 505f, 378f to 592f, 452f to 644f, 500f to 656f, 548f to 644f, 622f to 592f, 660f to 505f, width = 3.8f)
                ),
                collarStrokes = listOf(
                    stroke(416f to 735f, 285f to 785f, 235f to 870f, width = 4.8f),
                    stroke(584f to 735f, 715f to 785f, 765f to 870f, width = 4.8f),
                    stroke(422f to 732f, 500f to 785f, 578f to 732f, width = 4.5f)
                ),
                shadingStrokes = listOf(
                    stroke(352f to 500f, 385f to 555f, width = 2.8f),
                    stroke(648f to 500f, 615f to 555f, width = 2.8f),
                    stroke(450f to 680f, 490f to 725f, width = 2.8f)
                ),
                hairDescHi = "सलमान खान के संवरे हुए घने बाल और चौड़ा माथा बनाएं।",
                hairDescEn = "Draw Salman Khan's thick styled hair and strong forehead.",
                featureDescHi = "मजबूत जबड़े के साथ शांत भाव, नाक और हल्की दाढ़ी जोड़ें।",
                featureDescEn = "Add his strong jawline, calm smile, and light stubble.",
                finalDescHi = "चौड़े कंधों और गर्दन की शेडिंग के साथ स्केच पूरा करें।",
                finalDescEn = "Finish with broad shoulder contours and neck shading."
            ),

            buildPortraitTutorial(
                id = "aamir_khan",
                titleEn = "Aamir Khan",
                titleHi = "आमिर खान",
                category = "Bollywood",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF0288D1,
                jawWidth = 166f,
                hairStrokes = listOf(
                    stroke(340f to 362f, 352f to 252f, 435f to 196f, 505f to 190f, 590f to 200f, 655f to 260f, 660f to 362f, width = 4.6f),
                    stroke(375f to 298f, 470f to 272f, 580f to 275f, 632f to 305f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(378f to 396f, 432f to 388f, 468f to 398f, width = 4.8f),
                    stroke(532f to 398f, 568f to 388f, 622f to 396f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 426f, 33f, 15f, width = 4f),
                    ovalStroke(574f, 426f, 33f, 15f, width = 4f),
                    ovalStroke(426f, 426f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 426f, 9f, 9f, width = 3.5f),
                    // Signature round glasses
                    ovalStroke(426f, 426f, 44f, 34f, width = 3.2f),
                    ovalStroke(574f, 426f, 44f, 34f, width = 3.2f),
                    stroke(470f to 424f, 530f to 424f, width = 3.2f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 424f, 492f to 500f, 476f to 516f, 500f to 522f, 524f to 516f, 508f to 500f),
                    stroke(452f to 562f, 500f to 570f, 548f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(442f to 544f, 500f to 538f, 558f to 544f, width = 3.8f)
                ),
                collarStrokes = listOf(
                    stroke(424f to 735f, 305f to 785f, 255f to 870f, width = 4.5f),
                    stroke(576f to 735f, 695f to 785f, 745f to 870f, width = 4.5f),
                    stroke(426f to 732f, 500f to 785f, 574f to 732f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(365f to 485f, 395f to 535f, width = 2.6f),
                    stroke(635f to 485f, 605f to 535f, width = 2.6f)
                ),
                hairDescHi = "आमिर खान के छोटे बाल और गोल चश्मे का फ्रेम बनाएं।",
                hairDescEn = "Draw Aamir Khan's neat hair and classic round glasses frame.",
                featureDescHi = "भावपूर्ण आंखें, नाक और हल्की मूंछ जोड़ें।",
                featureDescEn = "Add expressive eyes, nose, and subtle mustache.",
                finalDescHi = "चश्मे व गर्दन के पास हल्की शेडिंग करें।",
                finalDescEn = "Add soft shading around the glasses and neck."
            ),

            buildPortraitTutorial(
                id = "akshay_kumar",
                titleEn = "Akshay Kumar",
                titleHi = "अक्षय कुमार",
                category = "Bollywood",
                difficulty = DifficultyLevel.INTERMEDIATE,
                accentHex = 0xFF1565C0,
                jawWidth = 166f,
                hairStrokes = listOf(
                    stroke(340f to 360f, 355f to 248f, 435f to 188f, 515f to 185f, 595f to 200f, 655f to 260f, 660f to 360f, width = 4.6f),
                    stroke(375f to 292f, 470f to 262f, 575f to 266f, 635f to 300f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(376f to 396f, 434f to 386f, 472f to 398f, width = 4.8f),
                    stroke(528f to 398f, 566f to 386f, 624f to 396f, width = 4.8f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(574f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(426f, 424f, 9f, 9f, width = 3.4f),
                    ovalStroke(574f, 424f, 9f, 9f, width = 3.4f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 422f, 492f to 498f, 476f to 514f, 500f to 522f, 524f to 514f, 508f to 498f),
                    stroke(448f to 562f, 500f to 570f, 552f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(428f to 544f, 500f to 535f, 572f to 544f, width = 4.4f),
                    stroke(352f to 495f, 385f to 580f, 455f to 638f, 500f to 654f, 545f to 638f, 615f to 580f, 648f to 495f, width = 3.8f)
                ),
                collarStrokes = listOf(
                    stroke(424f to 735f, 295f to 785f, 250f to 870f, width = 4.5f),
                    stroke(576f to 735f, 705f to 785f, 750f to 870f, width = 4.5f),
                    stroke(424f to 735f, 500f to 788f, 576f to 735f, width = 4.2f)
                ),
                shadingStrokes = listOf(
                    stroke(375f to 220f, 405f to 260f, width = 2.6f),
                    stroke(625f to 220f, 595f to 260f, width = 2.6f),
                    stroke(462f to 680f, 495f to 725f, width = 2.8f)
                ),
                hairDescHi = "अक्षय कुमार के स्लीक बैक कॉम्ब बाल बनाएं।",
                hairDescEn = "Draw Akshay Kumar's sleek swept-back hair.",
                featureDescHi = "तीखी मूंछ, सॉल्ट-एंड-पेपर दाढ़ी और मुस्कान जोड़ें।",
                featureDescEn = "Add his sharp mustache, salt-and-pepper beard, and confident smile.",
                finalDescHi = "बालों में सिल्वर स्ट्रोक व कॉलर की शेडिंग पूरा करें।",
                finalDescEn = "Finish with crisp hair shading and collar details."
            ),

            buildPortraitTutorial(
                id = "hrithik_roshan",
                titleEn = "Hrithik Roshan",
                titleHi = "ऋतिक रोशन",
                category = "Bollywood",
                difficulty = DifficultyLevel.ADVANCED,
                accentHex = 0xFF0D47A1,
                jawWidth = 158f,
                hairStrokes = listOf(
                    stroke(340f to 360f, 338f to 245f, 420f to 172f, 515f to 165f, 608f to 188f, 662f to 265f, 660f to 360f, width = 4.6f),
                    arcStroke(420f, 255f, 45f, 24f, 180f, 360f, width = 3.8f),
                    arcStroke(535f, 250f, 52f, 26f, 180f, 360f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(374f to 394f, 434f to 382f, 474f to 396f, width = 5f),
                    stroke(526f to 396f, 566f to 382f, 626f to 394f, width = 5f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(574f, 424f, 32f, 14f, width = 4f),
                    ovalStroke(426f, 424f, 9f, 9f, width = 3.5f),
                    ovalStroke(574f, 424f, 9f, 9f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 418f, 492f to 500f, 478f to 514f, 500f to 522f, 522f to 514f, 508f to 500f),
                    stroke(452f to 562f, 500f to 566f, 548f to 562f, width = 4f)
                ),
                beardOrDetailStrokes = listOf(
                    stroke(352f to 480f, 382f to 572f, 452f to 632f, 500f to 654f, 548f to 632f, 618f to 572f, 648f to 480f, width = 4.2f)
                ),
                collarStrokes = listOf(
                    stroke(424f to 735f, 290f to 785f, 240f to 870f, width = 4.6f),
                    stroke(576f to 735f, 710f to 785f, 760f to 870f, width = 4.6f),
                    stroke(424f to 735f, 500f to 790f, 576f to 735f, width = 4.4f)
                ),
                shadingStrokes = listOf(
                    stroke(358f to 468f, 396f to 524f, width = 2.8f),
                    stroke(642f to 468f, 604f to 524f, width = 2.8f),
                    stroke(452f to 675f, 492f to 725f, width = 2.8f)
                ),
                hairDescHi = "ऋतिक रोशन के लहराते बाल और चौकोर जबड़े की आकृति बनाएं।",
                hairDescEn = "Draw Hrithik Roshan's wavy hair and chiseled jaw structure.",
                featureDescHi = "तीखी नाक और हल्की दाढ़ी के साथ ग्रीक-गॉड लुक जोड़ें।",
                featureDescEn = "Add the sharp nose bridge and clean sculpted beard.",
                finalDescHi = "गालों के नीचे व जबड़े पर कंट्रास्ट शेडिंग पूरा करें।",
                finalDescEn = "Complete with crisp cheekbone and jawline shading."
            ),

            buildPortraitTutorial(
                id = "alia_bhatt",
                titleEn = "Alia Bhatt",
                titleHi = "आलिया भट्ट",
                category = "Bollywood",
                difficulty = DifficultyLevel.BEGINNER,
                accentHex = 0xFF1E88E5,
                jawWidth = 152f,
                hairStrokes = listOf(
                    // Long wavy flowing hair
                    stroke(345f to 360f, 330f to 250f, 420f to 180f, 500f to 175f, 580f to 180f, 670f to 250f, 655f to 360f, width = 4.6f),
                    stroke(330f to 275f, 285f to 460f, 275f to 665f, 335f to 770f, width = 4.2f),
                    stroke(670f to 275f, 715f to 460f, 725f to 665f, 665f to 770f, width = 4.2f),
                    stroke(375f to 285f, 490f to 220f, 625f to 285f, width = 3.8f)
                ),
                browStrokes = listOf(
                    stroke(380f to 396f, 434f to 384f, 470f to 396f, width = 4f),
                    stroke(530f to 396f, 566f to 384f, 620f to 396f, width = 4f)
                ),
                eyeStrokes = listOf(
                    ovalStroke(426f, 426f, 34f, 16f, width = 4f),
                    ovalStroke(574f, 426f, 34f, 16f, width = 4f),
                    ovalStroke(426f, 426f, 10f, 10f, width = 3.5f),
                    ovalStroke(574f, 426f, 10f, 10f, width = 3.5f)
                ),
                noseMouthStrokes = listOf(
                    stroke(498f to 424f, 494f to 495f, 480f to 510f, 500f to 516f, 520f to 510f),
                    stroke(448f to 556f, 478f to 574f, 500f to 578f, 522f to 574f, 552f to 556f, width = 4f),
                    stroke(462f to 556f, 500f to 550f, 538f to 556f, width = 3.2f)
                ),
                beardOrDetailStrokes = listOf(
                    arcStroke(405f, 550f, 12f, 18f, 120f, 240f, width = 2.8f),
                    arcStroke(595f, 550f, 12f, 18f, -60f, 60f, width = 2.8f)
                ),
                collarStrokes = listOf(
                    stroke(432f to 735f, 325f to 785f, 290f to 870f, width = 4.2f),
                    stroke(568f to 735f, 675f to 785f, 710f to 870f, width = 4.2f),
                    arcStroke(500f, 738f, 72f, 42f, 0f, 180f, width = 3.8f)
                ),
                shadingStrokes = listOf(
                    stroke(305f to 470f, 315f to 590f, width = 2.6f),
                    stroke(695f to 470f, 685f to 590f, width = 2.6f)
                ),
                hairDescHi = "आलिया भट्ट के लंबे लहराते बाल और मध्य मांग की रेखा बनाएं।",
                hairDescEn = "Draw Alia Bhatt's long wavy hair framing both sides of her face.",
                featureDescHi = "सौम्य नाक, प्यारी मुस्कान और गालों के डिंपल जोड़ें।",
                featureDescEn = "Add her soft nose, warm smile, and gentle cheek dimples.",
                finalDescHi = "लहराते बालों में गहराई के लिए हल्की छाया जोड़ें।",
                finalDescEn = "Finish with smooth flowing hair shading lines."
            )
        )
    }
}
