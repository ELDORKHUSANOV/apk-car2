package uz.eldor.carmonitor.obd

class PidDefinition(
    val pid: Int,
    val nameUz: String,
    val unit: String,
    val dataBytes: Int,
    val label: ((IntArray) -> String?)? = null,
    val decode: (IntArray) -> Double,
)

/** Foydalanuvchiga ko'rsatiladigan o'qish. Vaqt belgisi majburiy: eski qiymat yangi deb ko'rsatilmaydi. */
data class PidReading(
    val pid: Int,
    val value: Double,
    val unit: String,
    val label: String?,
    val timestampMs: Long,
)

object ObdPids {
    const val FUEL_SYSTEM_STATUS = 0x03
    const val ENGINE_LOAD = 0x04
    const val COOLANT_TEMP = 0x05
    const val MAP = 0x0B
    const val RPM = 0x0C
    const val SPEED = 0x0D
    const val INTAKE_TEMP = 0x0F
    const val MAF = 0x10
    const val THROTTLE = 0x11
    const val CONTROL_MODULE_VOLTAGE = 0x42

    fun fuelStatusLabel(a: Int): String? = when (a) {
        0 -> "Yoqilg'i tizimi faol emas"
        1 -> "Ochiq sikl: harorat yetarli emas"
        2 -> "Yopiq sikl: lambda datchik bo'yicha"
        4 -> "Ochiq sikl: yuklama yoki yoqilg'i uzilishi"
        8 -> "Ochiq sikl: tizim xatosi"
        16 -> "Yopiq sikl: datchik xatosi"
        else -> null
    }

    val all: List<PidDefinition> = listOf(
        PidDefinition(FUEL_SYSTEM_STATUS, "Yoqilg'i tizimi holati", "", 2,
            label = { fuelStatusLabel(it[0]) }) { it[0].toDouble() },
        PidDefinition(ENGINE_LOAD, "Dvigatel yuklamasi", "%", 1) { it[0] * 100.0 / 255.0 },
        PidDefinition(COOLANT_TEMP, "Sovutish suyuqligi harorati", "°C", 1) { it[0] - 40.0 },
        PidDefinition(MAP, "MAP bosimi", "kPa", 1) { it[0].toDouble() },
        PidDefinition(RPM, "Dvigatel aylanish tezligi", "RPM", 2) { (it[0] * 256 + it[1]) / 4.0 },
        PidDefinition(SPEED, "Avtomobil tezligi", "km/soat", 1) { it[0].toDouble() },
        PidDefinition(INTAKE_TEMP, "Intake harorati", "°C", 1) { it[0] - 40.0 },
        PidDefinition(MAF, "Havo oqimi", "g/s", 2) { (it[0] * 256 + it[1]) / 100.0 },
        PidDefinition(THROTTLE, "Drossel holati", "%", 1) { it[0] * 100.0 / 255.0 },
        PidDefinition(CONTROL_MODULE_VOLTAGE, "OBD kuchlanish", "V", 2) { (it[0] * 256 + it[1]) / 1000.0 },
    )

    val byPid: Map<Int, PidDefinition> = all.associateBy { it.pid }
}
