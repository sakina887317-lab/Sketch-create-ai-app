package com.example.data.model

import androidx.annotation.Keep
import org.json.JSONArray
import org.json.JSONObject

enum class DifficultyLevel(val key: String) {
    BEGINNER("beginner"),
    INTERMEDIATE("intermediate"),
    ADVANCED("advanced");

    companion object {
        fun fromKey(raw: String?): DifficultyLevel =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: BEGINNER
    }
}

enum class DrawingTool(val key: String) {
    PENCIL("pencil"),
    BRUSH("brush"),
    ERASER("eraser");

    companion object {
        fun fromKey(raw: String?): DrawingTool =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: PENCIL
    }
}

@Keep
data class SketchPoint(
    val x: Float = 0f,
    val y: Float = 0f
)

@Keep
data class SketchStroke(
    val points: List<SketchPoint> = emptyList(),
    val closed: Boolean = false,
    val dashed: Boolean = false,
    val strokeWidth: Float = 4f
)

@Keep
data class TutorialStep(
    val stepNumber: Int = 1,
    val titleHi: String = "",
    val titleEn: String = "",
    val instructionHi: String = "",
    val instructionEn: String = "",
    val tipHi: String = "",
    val tipEn: String = "",
    val strokes: List<SketchStroke> = emptyList()
)

@Keep
data class SketchTutorial(
    val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val category: String = "",
    val difficulty: DifficultyLevel = DifficultyLevel.BEGINNER,
    val accentHex: Long = 0xFF1565C0,
    val stepsBeginner: List<TutorialStep> = emptyList(),
    val stepsIntermediate: List<TutorialStep> = emptyList(),
    val stepsAdvanced: List<TutorialStep> = emptyList(),
    val previewImageBase64: String? = null,
    val summaryHi: String = "",
    val summaryEn: String = "",
    val fromAdmin: Boolean = false,
    val published: Boolean = true
) {
    fun stepsFor(level: DifficultyLevel): List<TutorialStep> = when (level) {
        DifficultyLevel.BEGINNER -> stepsBeginner.ifEmpty { stepsIntermediate.ifEmpty { stepsAdvanced } }
        DifficultyLevel.INTERMEDIATE -> stepsIntermediate.ifEmpty { stepsBeginner.ifEmpty { stepsAdvanced } }
        DifficultyLevel.ADVANCED -> stepsAdvanced.ifEmpty { stepsIntermediate.ifEmpty { stepsBeginner } }
    }
}

@Keep
data class CanvasStroke(
    val points: List<SketchPoint> = emptyList(),
    val colorArgb: Long = 0xFF0F1E36,
    val strokeWidth: Float = 6f,
    val tool: DrawingTool = DrawingTool.PENCIL
)

object SketchJsonCodec {
    fun encodeCanvasStrokes(strokes: List<CanvasStroke>): String {
        val arr = JSONArray()
        for (s in strokes) {
            val ptsArr = JSONArray()
            for (p in s.points) {
                ptsArr.put(JSONObject().apply {
                    put("x", p.x.toDouble())
                    put("y", p.y.toDouble())
                })
            }
            arr.put(JSONObject().apply {
                put("points", ptsArr)
                put("colorArgb", s.colorArgb)
                put("strokeWidth", s.strokeWidth.toDouble())
                put("tool", s.tool.key)
            })
        }
        return arr.toString()
    }

    fun decodeCanvasStrokes(json: String?): List<CanvasStroke> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val ptsArr = obj.optJSONArray("points") ?: JSONArray()
                val pts = (0 until ptsArr.length()).map { pIdx ->
                    val pObj = ptsArr.getJSONObject(pIdx)
                    SketchPoint(
                        x = pObj.optDouble("x", 0.0).toFloat(),
                        y = pObj.optDouble("y", 0.0).toFloat()
                    )
                }
                CanvasStroke(
                    points = pts,
                    colorArgb = obj.optLong("colorArgb", 0xFF0F1E36),
                    strokeWidth = obj.optDouble("strokeWidth", 6.0).toFloat(),
                    tool = DrawingTool.fromKey(obj.optString("tool", "pencil"))
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeTutorialSteps(steps: List<TutorialStep>): String {
        val arr = JSONArray()
        for (step in steps) {
            val strokesArr = JSONArray()
            for (stroke in step.strokes) {
                val ptsArr = JSONArray()
                for (p in stroke.points) {
                    ptsArr.put(JSONObject().apply {
                        put("x", p.x.toDouble())
                        put("y", p.y.toDouble())
                    })
                }
                strokesArr.put(JSONObject().apply {
                    put("points", ptsArr)
                    put("closed", stroke.closed)
                    put("dashed", stroke.dashed)
                    put("strokeWidth", stroke.strokeWidth.toDouble())
                })
            }
            arr.put(JSONObject().apply {
                put("stepNumber", step.stepNumber)
                put("titleHi", step.titleHi)
                put("titleEn", step.titleEn)
                put("instructionHi", step.instructionHi)
                put("instructionEn", step.instructionEn)
                put("tipHi", step.tipHi)
                put("tipEn", step.tipEn)
                put("strokes", strokesArr)
            })
        }
        return arr.toString()
    }

    fun decodeTutorialSteps(json: String?): List<TutorialStep> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val strokesArr = obj.optJSONArray("strokes") ?: JSONArray()
                val strokes = (0 until strokesArr.length()).map { sIdx ->
                    val sObj = strokesArr.getJSONObject(sIdx)
                    val ptsArr = sObj.optJSONArray("points") ?: JSONArray()
                    val pts = (0 until ptsArr.length()).map { pIdx ->
                        val pObj = ptsArr.getJSONObject(pIdx)
                        SketchPoint(
                            x = pObj.optDouble("x", 0.0).toFloat(),
                            y = pObj.optDouble("y", 0.0).toFloat()
                        )
                    }
                    SketchStroke(
                        points = pts,
                        closed = sObj.optBoolean("closed", false),
                        dashed = sObj.optBoolean("dashed", false),
                        strokeWidth = sObj.optDouble("strokeWidth", 4.0).toFloat()
                    )
                }
                TutorialStep(
                    stepNumber = obj.optInt("stepNumber", idx + 1),
                    titleHi = obj.optString("titleHi", ""),
                    titleEn = obj.optString("titleEn", ""),
                    instructionHi = obj.optString("instructionHi", ""),
                    instructionEn = obj.optString("instructionEn", ""),
                    tipHi = obj.optString("tipHi", ""),
                    tipEn = obj.optString("tipEn", ""),
                    strokes = strokes
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
