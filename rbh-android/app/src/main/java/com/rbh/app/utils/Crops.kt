package com.rbh.app.utils

data class CropThresholds(
    val moistureMin: Int,
    val moistureMax: Int,
    val tempMin: Int,
    val tempMax: Int,
    val npkMinN: Int,
    val npkMinP: Int,
    val npkMinK: Int
)

data class CropDefinition(
    val key: String,
    val nameEn: String,
    val nameKn: String,
    val thresholds: CropThresholds
)

val CROPS = listOf(
    CropDefinition(
        key = "wheat", nameEn = "Wheat", nameKn = "ಗೋಧಿ",
        thresholds = CropThresholds(15, 25, 18, 25, 100, 50, 40)
    ),
    CropDefinition(
        key = "paddy", nameEn = "Paddy (Rice)", nameKn = "ಭತ್ತ",
        thresholds = CropThresholds(25, 35, 22, 30, 120, 60, 40)
    ),
    CropDefinition(
        key = "sugarcane", nameEn = "Sugarcane", nameKn = "ಕಬ್ಬು",
        thresholds = CropThresholds(25, 35, 25, 35, 150, 80, 100)
    ),
    CropDefinition(
        key = "ragi", nameEn = "Ragi", nameKn = "ರಾಗಿ",
        thresholds = CropThresholds(10, 20, 25, 32, 80, 40, 40)
    ),
    CropDefinition(
        key = "maize", nameEn = "Maize", nameKn = "ಮೆಕ್ಕೆಜೋಳ",
        thresholds = CropThresholds(15, 25, 22, 30, 120, 60, 60)
    ),
    CropDefinition(
        key = "cotton", nameEn = "Cotton", nameKn = "ಹತ್ತಿ",
        thresholds = CropThresholds(15, 25, 25, 35, 100, 60, 60)
    )
)

val DEFAULT_THRESHOLDS = CropThresholds(15, 30, 22, 34, 100, 30, 60)

fun getCropThresholds(key: String): CropThresholds =
    CROPS.find { it.key == key }?.thresholds ?: DEFAULT_THRESHOLDS

fun getCropLabel(key: String, lang: String): String {
    val crop = CROPS.find { it.key == key } ?: return key
    return if (lang == "kn") crop.nameKn else crop.nameEn
}
