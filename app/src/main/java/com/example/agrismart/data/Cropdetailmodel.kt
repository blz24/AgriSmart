package com.example.agrismart.data

data class Crop(
    val id: String = "",
    val name: String = "",
    val details: String = "",
    val imageUrl: String = "",
    val stage: Int = 0,

    val plantingDate: String = "",
    val lastWatered: String? = null,

    // 📈 REAL TRACKING
    val growthHistory: List<Float> = emptyList(),
    val lastGrowthUpdate: Long? = null,

    // 🌡 SENSOR DATA
    val temp: Double = 0.0,
    val humidity: Int = 0,
    val soilMoisture: Int = 50,

    val health: String = "Healthy",

    // 🌾 FARM DATA
    val farmSize: Float = 1.0f,
    val lastYield: Float = 0.0f,

    // 🤖 SMART SYSTEM (NEW)
    val predictedHarvestDate: Long? = null,
    val diseaseRisk: Float = 0.0f,
    val growthRate: Float = 1.0f
) {

    companion object {

        fun fromSnapshot(data: Map<String, Any?>, id: String): Crop {

            val growthRaw = data["growthHistory"]

            val growthList = when (growthRaw) {
                is List<*> -> growthRaw.map { (it as? Number)?.toFloat() ?: 0f }
                is Map<*, *> -> growthRaw.values.map { (it as? Number)?.toFloat() ?: 0f }
                else -> emptyList()
            }

            return Crop(
                id = id,
                name = data["name"] as? String ?: "",
                details = data["details"] as? String ?: "",
                imageUrl = data["imageUrl"] as? String ?: "",
                stage = (data["stage"] as? Number)?.toInt() ?: 0,

                plantingDate = data["plantingDate"] as? String ?: "",
                lastWatered = data["lastWatered"] as? String,

                growthHistory = growthList,
                lastGrowthUpdate = (data["lastGrowthUpdate"] as? Number)?.toLong(),

                temp = (data["temp"] as? Number)?.toDouble() ?: 0.0,
                humidity = (data["humidity"] as? Number)?.toInt() ?: 0,
                soilMoisture = (data["soilMoisture"] as? Number)?.toInt() ?: 50,

                health = data["health"] as? String ?: "Healthy",

                farmSize = (data["farmSize"] as? Number)?.toFloat() ?: 1.0f,
                lastYield = (data["lastYield"] as? Number)?.toFloat() ?: 0.0f,

                predictedHarvestDate = (data["predictedHarvestDate"] as? Number)?.toLong(),
                diseaseRisk = (data["diseaseRisk"] as? Number)?.toFloat() ?: 0f,
                growthRate = (data["growthRate"] as? Number)?.toFloat() ?: 1f
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "details" to details,
            "imageUrl" to imageUrl,
            "stage" to stage,

            "plantingDate" to plantingDate,
            "lastWatered" to lastWatered,

            "growthHistory" to growthHistory,
            "lastGrowthUpdate" to lastGrowthUpdate,

            "temp" to temp,
            "humidity" to humidity,
            "soilMoisture" to soilMoisture,

            "health" to health,

            "farmSize" to farmSize,
            "lastYield" to lastYield,

            "predictedHarvestDate" to predictedHarvestDate,
            "diseaseRisk" to diseaseRisk,
            "growthRate" to growthRate
        )
    }
}