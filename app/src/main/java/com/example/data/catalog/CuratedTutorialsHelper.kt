package com.example.data.catalog

import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchPoint
import com.example.data.model.SketchStroke
import com.example.data.model.SketchTutorial
import com.example.data.model.TutorialStep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun pt(x: Float, y: Float) = SketchPoint(x, y)

internal fun stroke(
    vararg coords: Pair<Float, Float>,
    closed: Boolean = false,
    dashed: Boolean = false,
    width: Float = 4.2f
): SketchStroke = SketchStroke(
    points = coords.map { SketchPoint(it.first, it.second) },
    closed = closed,
    dashed = dashed,
    strokeWidth = width
)

internal fun ovalStroke(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    segments: Int = 20,
    dashed: Boolean = false,
    width: Float = 4f
): SketchStroke {
    val pts = (0 until segments).map { i ->
        val angle = (2.0 * PI * i) / segments
        SketchPoint(
            x = cx + (rx * cos(angle)).toFloat(),
            y = cy + (ry * sin(angle)).toFloat()
        )
    }
    return SketchStroke(points = pts, closed = true, dashed = dashed, strokeWidth = width)
}

internal fun arcStroke(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    startDeg: Float,
    endDeg: Float,
    segments: Int = 10,
    width: Float = 4f
): SketchStroke {
    val pts = (0..segments).map { i ->
        val t = i.toFloat() / segments
        val deg = startDeg + (endDeg - startDeg) * t
        val rad = deg * (PI / 180.0)
        SketchPoint(
            x = cx + (rx * cos(rad)).toFloat(),
            y = cy + (ry * sin(rad)).toFloat()
        )
    }
    return SketchStroke(points = pts, closed = false, dashed = false, strokeWidth = width)
}

internal fun buildPortraitTutorial(
    id: String,
    titleEn: String,
    titleHi: String,
    category: String,
    difficulty: DifficultyLevel,
    accentHex: Long,
    jawWidth: Float = 175f,
    jawY: Float = 540f,
    hairStrokes: List<SketchStroke>,
    headgearStrokes: List<SketchStroke> = emptyList(),
    browStrokes: List<SketchStroke>,
    eyeStrokes: List<SketchStroke>,
    noseMouthStrokes: List<SketchStroke>,
    beardOrDetailStrokes: List<SketchStroke> = emptyList(),
    collarStrokes: List<SketchStroke>,
    shadingStrokes: List<SketchStroke>,
    hairDescHi: String,
    hairDescEn: String,
    featureDescHi: String,
    featureDescEn: String,
    finalDescHi: String,
    finalDescEn: String
): SketchTutorial {
    val s1 = TutorialStep(
        stepNumber = 1,
        titleHi = "बुनियादी सिर व अक्ष रेखाएं",
        titleEn = "Basic Head & Axis Guides",
        instructionHi = "$titleHi के लिए बीच में एक अंडाकार (Oval) बनाएं और आँखों व नाक के स्तर के लिए हल्की क्रॉस रेखाएं खींचें।",
        instructionEn = "Draw a central oval for $titleEn's head and add light vertical and horizontal guide lines.",
        tipHi = "पेंसिल हल्की रखें ताकि बाद में गाइड लाइन मिटाना आसान रहे।",
        tipEn = "Keep guide lines light so they are easy to refine later.",
        strokes = listOf(
            ovalStroke(500f, 430f, 185f, 225f, dashed = true, width = 3.2f),
            stroke(500f to 180f, 500f to 700f, dashed = true, width = 2.6f),
            stroke(295f to 430f, 705f to 430f, dashed = true, width = 2.6f),
            stroke(340f to 520f, 660f to 520f, dashed = true, width = 2.2f)
        )
    )

    val s2 = TutorialStep(
        stepNumber = 2,
        titleHi = "चेहरे की बाहरी रूपरेखा व गर्दन",
        titleEn = "Jawline, Ears & Neck Outline",
        instructionHi = "ठुड्डी और गालों की मुख्य रेखा खींचें, दोनों तरफ कान और नीचे गर्दन व कंधों की रेखा जोड़ें।",
        instructionEn = "Shape the jawline and cheekbones, then add both ears, neck, and shoulder lines.",
        tipHi = "चेहरे के दोनों तरफ समरूपता (Symmetry) पर ध्यान दें।",
        tipEn = "Keep both sides of the jaw balanced around the center axis.",
        strokes = listOf(
            stroke(
                (500f - jawWidth) to 390f,
                (500f - jawWidth + 12f) to jawY,
                445f to 632f,
                500f to 658f,
                555f to 632f,
                (500f + jawWidth - 12f) to jawY,
                (500f + jawWidth) to 390f,
                width = 4.6f
            ),
            arcStroke(500f - jawWidth - 6f, 455f, 22f, 42f, 95f, 265f, width = 4f),
            arcStroke(500f + jawWidth + 6f, 455f, 22f, 42f, -85f, 85f, width = 4f),
            stroke(430f to 635f, 422f to 735f, width = 4.2f),
            stroke(570f to 635f, 578f to 735f, width = 4.2f)
        ) + collarStrokes
    )

    val s3 = TutorialStep(
        stepNumber = 3,
        titleHi = "बाल व हेडगियर का आकार",
        titleEn = "Hair & Signature Headgear",
        instructionHi = hairDescHi,
        instructionEn = hairDescEn,
        tipHi = "बालों को एक-एक लाइन की बजाय बड़े ब्लॉक के रूप में बनाएं।",
        tipEn = "Block in the main hair volume before adding individual strands.",
        strokes = hairStrokes + headgearStrokes
    )

    val s4 = TutorialStep(
        stepNumber = 4,
        titleHi = "भौहें और आँखें",
        titleEn = "Eyebrows & Expressive Eyes",
        instructionHi = "हॉरिजॉन्टल गाइड लाइन पर दोनों आँखों का आकार, पुतलियां और ऊपर आत्मविश्वास भरी भौहें बनाएं।",
        instructionEn = "Draw the almond eye contours, irises, and expressive eyebrows along the horizontal guide.",
        tipHi = "दोनों आँखों के बीच लगभग एक आँख जितनी दूरी रखें।",
        tipEn = "Leave roughly one eye's width of space between both eyes.",
        strokes = browStrokes + eyeStrokes
    )

    val s5 = TutorialStep(
        stepNumber = 5,
        titleHi = "नाक, होंठ व चेहरे की पहचान",
        titleEn = "Nose, Lips & Facial Features",
        instructionHi = featureDescHi,
        instructionEn = featureDescEn,
        tipHi = "नाक की छाया से चेहरे में गहराई आती है।",
        tipEn = "Keep nose lines subtle and anchor the mouth along the center axis.",
        strokes = noseMouthStrokes + beardOrDetailStrokes
    )

    val s6 = TutorialStep(
        stepNumber = 6,
        titleHi = "शेडिंग व अंतिम विवरण",
        titleEn = "Shading & Final Touches",
        instructionHi = finalDescHi,
        instructionEn = finalDescEn,
        tipHi = "एक दिशा में हल्की हैचिंग (Hatching) करके 3D प्रभाव लाएं।",
        tipEn = "Use consistent diagonal hatching lines for realistic depth.",
        strokes = shadingStrokes
    )

    val beginnerSteps = listOf(s1, s2, s3, s4, s5)
    val intermediateSteps = listOf(s1, s2, s3, s4, s5, s6)
    val advancedSteps = listOf(
        s1,
        s2,
        s3,
        s4,
        TutorialStep(
            stepNumber = 5,
            titleHi = "नाक और मुस्कान की संरचना",
            titleEn = "Nose & Mouth Structure",
            instructionHi = featureDescHi,
            instructionEn = featureDescEn,
            tipHi = "ऊपरी होंठ को हल्का गहरा और निचले होंठ पर हल्की रोशनी छोड़ें।",
            tipEn = "Accent the upper lip slightly darker than the lower lip.",
            strokes = noseMouthStrokes
        ),
        TutorialStep(
            stepNumber = 6,
            titleHi = "दाढ़ी, बाल और विशेष विवरण",
            titleEn = "Facial Hair & Signature Details",
            instructionHi = "चेहरे की खास बनावट, हेयर टेक्सचर और जर्सी/कॉलर के बारीक विवरण जोड़ें।",
            instructionEn = "Add signature facial hair texture, hair flow, and collar details.",
            tipHi = "बारीक स्ट्रोक छोटे और नियंत्रित रखें।",
            tipEn = "Use short, controlled strokes for hair and beard texture.",
            strokes = beardOrDetailStrokes.ifEmpty { hairStrokes.takeLast(2) }
        ),
        TutorialStep(
            stepNumber = 7,
            titleHi = "मास्टर शेडिंग व कंट्रास्ट",
            titleEn = "Master Shading & Depth",
            instructionHi = finalDescHi,
            instructionEn = finalDescEn,
            tipHi = "गालों, गर्दन और हेयरलाइन के नीचे गहरी छाया बनाएं।",
            tipEn = "Deepen shadows under the jawline, nose, and cheekbones.",
            strokes = shadingStrokes
        )
    )

    return SketchTutorial(
        id = id,
        titleEn = titleEn,
        titleHi = titleHi,
        category = category,
        difficulty = difficulty,
        accentHex = accentHex,
        stepsBeginner = beginnerSteps,
        stepsIntermediate = intermediateSteps,
        stepsAdvanced = advancedSteps,
        summaryHi = "$titleHi का कदम-दर-कदम पोर्ट्रेट स्केच",
        summaryEn = "Progressive step-by-step portrait sketch of $titleEn"
    )
}
