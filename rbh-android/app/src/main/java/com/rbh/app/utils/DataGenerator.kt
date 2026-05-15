package com.rbh.app.utils

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class SoilReading(
    val moisture: Int,
    val temperature: Int,
    val npkN: Int,
    val npkP: Int,
    val npkK: Int
)

enum class SowingAction { GO, WAIT, CAUTION }

enum class DayAction { SOW, FERTILIZE, IRRIGATE, MONITOR, REST, RAIN }

data class WeatherDay(
    val dayLabel: String,
    val temp: Int,
    val moisture: Int,
    val action: DayAction,
    val actionColor: SowingAction,
    val rainChance: Int,
    val description: String
)

fun generateMoisture(): Int = (10 + Random.nextInt(30))
fun generateTemperature(): Int = (18 + Random.nextInt(18))
fun generateNpkN(): Int = (60 + Random.nextInt(120))
fun generateNpkP(): Int = (20 + Random.nextInt(80))
fun generateNpkK(): Int = (30 + Random.nextInt(90))

fun generateSoilReading() = SoilReading(
    moisture = generateMoisture(),
    temperature = generateTemperature(),
    npkN = generateNpkN(),
    npkP = generateNpkP(),
    npkK = generateNpkK()
)

fun calculateSowingIndex(reading: SoilReading, thresholds: CropThresholds): Int {
    var score = 100
    if (reading.moisture < thresholds.moistureMin)
        score -= (thresholds.moistureMin - reading.moisture) * 2
    else if (reading.moisture > thresholds.moistureMax)
        score -= (reading.moisture - thresholds.moistureMax) * 2
    if (reading.temperature < thresholds.tempMin)
        score -= (thresholds.tempMin - reading.temperature) * 2
    else if (reading.temperature > thresholds.tempMax)
        score -= (reading.temperature - thresholds.tempMax) * 2
    if (reading.npkN < thresholds.npkMinN) score -= 10
    if (reading.npkP < thresholds.npkMinP) score -= 5
    if (reading.npkK < thresholds.npkMinK) score -= 5
    return max(0, min(100, score))
}

fun getActionFromIndex(index: Int): SowingAction = when {
    index >= 70 -> SowingAction.GO
    index >= 40 -> SowingAction.CAUTION
    else -> SowingAction.WAIT
}

private val dayNamesEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val dayNamesKn = listOf("ಭಾನು", "ಸೋಮ", "ಮಂಗಳ", "ಬುಧ", "ಗುರು", "ಶುಕ್ರ", "ಶನಿ")

fun generateKrishiCalendar(lang: String, thresholds: CropThresholds): List<WeatherDay> {
    val days = mutableListOf<WeatherDay>()
    val today = java.util.Calendar.getInstance()
    val names = if (lang == "kn") dayNamesKn else dayNamesEn

    for (i in 0 until 7) {
        val cal = today.clone() as java.util.Calendar
        cal.add(java.util.Calendar.DAY_OF_YEAR, i)
        val moisture = generateMoisture()
        val temp = generateTemperature()
        val rainChance = Random.nextInt(80)
        val dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1
        val dayLabel = if (i == 0) (if (lang == "kn") "ಇಂದು" else "Today") else names[dayOfWeek]

        val dummyReading = SoilReading(moisture, temp, 100, 50, 60)
        val index = calculateSowingIndex(dummyReading, thresholds)
        val actionColor = getActionFromIndex(index)
        val dayAction = deriveAction(actionColor, moisture, rainChance, thresholds, i)
        val desc = buildDayDescription(dayAction, moisture, lang)

        days.add(WeatherDay(dayLabel, temp, moisture, dayAction, actionColor, rainChance, desc))
    }
    return days
}

private fun deriveAction(
    actionColor: SowingAction,
    moisture: Int,
    rainChance: Int,
    thresholds: CropThresholds,
    index: Int
): DayAction = when (actionColor) {
    SowingAction.WAIT -> when {
        rainChance > 55 -> DayAction.RAIN
        moisture > thresholds.moistureMax -> DayAction.REST
        moisture < thresholds.moistureMin -> DayAction.IRRIGATE
        else -> DayAction.REST
    }
    SowingAction.CAUTION -> when {
        moisture < thresholds.moistureMin + 3 -> DayAction.IRRIGATE
        index % 2 == 0 -> DayAction.FERTILIZE
        else -> DayAction.MONITOR
    }
    SowingAction.GO -> if (index % 3 == 1) DayAction.FERTILIZE else DayAction.SOW
}

private fun buildDayDescription(action: DayAction, moisture: Int, lang: String): String {
    val en = mapOf(
        DayAction.SOW to "Good conditions for sowing",
        DayAction.FERTILIZE to "Apply NPK fertilizer before evening",
        DayAction.IRRIGATE to "Low moisture — irrigate fields",
        DayAction.MONITOR to "Monitor crop health closely",
        DayAction.REST to "Field rest recommended",
        DayAction.RAIN to if (moisture > 30) "Heavy rain predicted — delay activity" else "Light rain expected"
    )
    val kn = mapOf(
        DayAction.SOW to "ಬಿತ್ತನೆಗೆ ಉತ್ತಮ ಪರಿಸ್ಥಿತಿ",
        DayAction.FERTILIZE to "ಸಂಜೆ ಮೊದಲು NPK ಗೊಬ್ಬರ ಹಾಕಿ",
        DayAction.IRRIGATE to "ತೇವಾಂಶ ಕಡಿಮೆ — ಹೊಲಕ್ಕೆ ನೀರುಣಿಸಿ",
        DayAction.MONITOR to "ಬೆಳೆ ಆರೋಗ್ಯ ಸೂಕ್ಷ್ಮವಾಗಿ ಗಮನಿಸಿ",
        DayAction.REST to "ಹೊಲ ವಿಶ್ರಾಂತಿ ಸೂಚಿಸಲಾಗಿದೆ",
        DayAction.RAIN to if (moisture > 30) "ಭಾರಿ ಮಳೆ ಮುನ್ಸೂಚನೆ — ಚಟುವಟಿಕೆ ನಿಲ್ಲಿಸಿ" else "ಹಗುರ ಮಳೆ ನಿರೀಕ್ಷಿತ"
    )
    return (if (lang == "kn") kn[action] else en[action]) ?: ""
}
