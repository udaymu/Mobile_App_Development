package com.example.myapplication.macro

import org.json.JSONArray
import org.json.JSONObject

data class TouchStep(
    val x: Float,
    val y: Float,
    val eventTimeMs: Long,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("x", x.toDouble())
        put("y", y.toDouble())
        put("t", eventTimeMs)
    }

    companion object {
        fun fromJson(json: JSONObject): TouchStep = TouchStep(
            x = json.getDouble("x").toFloat(),
            y = json.getDouble("y").toFloat(),
            eventTimeMs = json.getLong("t"),
        )
    }
}

enum class RecorderState {
    IDLE,
    RECORDING,
    PAUSED,
    REPLAYING,
}

fun List<TouchStep>.toJsonString(): String {
    val array = JSONArray()
    forEach { array.put(it.toJson()) }
    return array.toString()
}

fun parseTouchSteps(json: String): List<TouchStep> {
    if (json.isBlank()) return emptyList()
    val array = JSONArray(json)
    return buildList {
        for (index in 0 until array.length()) {
            add(TouchStep.fromJson(array.getJSONObject(index)))
        }
    }
}

fun deduplicateTouchSteps(
    steps: List<TouchStep>,
    minGapMs: Long = 250L,
    minDistancePx: Float = 40f,
): List<TouchStep> {
    if (steps.isEmpty()) return emptyList()
    val result = mutableListOf<TouchStep>()
    for (step in steps) {
        val previous = result.lastOrNull() ?: run {
            result.add(step)
            continue
        }
        val sameSpot = kotlin.math.hypot(
            (step.x - previous.x).toDouble(),
            (step.y - previous.y).toDouble(),
        ) < minDistancePx
        val tooSoon = (step.eventTimeMs - previous.eventTimeMs) < minGapMs
        if (!sameSpot || !tooSoon) {
            result.add(step)
        }
    }
    return result
}
