package uz.eldor.carmonitor.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Katalog: ma'lumot aniq bo'lmasa maydon null qoldiriladi (taxmin yozilmaydi).
 * dataVerified = false bo'lsa, ma'lumot hali tasdiqlanmagan.
 */
@Entity(tableName = "car_models", indices = [Index("name")])
data class CarModelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val generation: String? = null,
    val yearFrom: Int? = null,
    val yearTo: Int? = null,
    val bodyType: String? = null,
    val dataVerified: Boolean = false,
    val notes: String? = null,
)

@Entity(
    tableName = "engine_profiles",
    foreignKeys = [ForeignKey(CarModelEntity::class, ["id"], ["modelId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("modelId")],
)
data class EngineProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modelId: Long,
    val displacementCc: Int? = null,
    val fuelType: String,
    val engineCode: String? = null,
    val obdProtocol: String? = null,
    val supportedPidsJson: String? = null,
    val dataVerified: Boolean = false,
    val notes: String? = null,
)

@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(CarModelEntity::class, ["id"], ["modelId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(EngineProfileEntity::class, ["id"], ["engineProfileId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("modelId"), Index("engineProfileId")],
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modelId: Long? = null,
    val engineProfileId: Long? = null,
    val displayName: String,
    val modelYear: Int,
    val displacementCc: Int? = null,
    val fuelType: String,
    val plateNumber: String,
    val vin: String? = null,
    val odometerKm: Int,
    val isActive: Boolean = false,
    val createdAt: Long,
)

@Entity(tableName = "obd_adapters", indices = [Index("macAddress", unique = true)])
data class ObdAdapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val macAddress: String,
    val transport: String, // CLASSIC | BLE
    val lastProtocol: String? = null,
    val lastConnectedAt: Long? = null,
)

@Entity(
    tableName = "obd_sessions",
    foreignKeys = [
        ForeignKey(VehicleEntity::class, ["id"], ["vehicleId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ObdAdapterEntity::class, ["id"], ["adapterId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("vehicleId", "startedAt"), Index("adapterId")],
)
data class ObdSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val adapterId: Long? = null,
    val startedAt: Long,
    val endedAt: Long? = null,
    val protocol: String? = null,
    val kind: String, // DIAGNOSTIC | MONITORING
    val note: String? = null,
)

@Entity(
    tableName = "obd_live_records",
    foreignKeys = [ForeignKey(ObdSessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId", "pid", "recordedAt")],
)
data class ObdLiveRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val pid: Int,
    val value: Double,
    val unit: String,
    val recordedAt: Long,
)

@Entity(
    tableName = "dtc_errors",
    foreignKeys = [ForeignKey(ObdSessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId"), Index("vehicleId", "code")],
)
data class DtcErrorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val vehicleId: Long,
    val code: String,
    val type: String, // STORED | PENDING | PERMANENT
    val readAt: Long,
    val clearedAt: Long? = null,
)

@Entity(
    tableName = "freeze_frames",
    foreignKeys = [ForeignKey(ObdSessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId")],
)
data class FreezeFrameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val dtcCode: String? = null,
    val rpm: Double? = null,
    val speedKmh: Double? = null,
    val coolantC: Double? = null,
    val engineLoadPct: Double? = null,
    val capturedAt: Long,
)

@Entity(
    tableName = "fuel_records",
    foreignKeys = [ForeignKey(VehicleEntity::class, ["id"], ["vehicleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("vehicleId", "date")],
)
data class FuelRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val fuelType: String, // PETROL (litr) | METHANE (m3)
    val date: Long,
    val odometerKm: Int,
    val quantity: Double,
    val unitPrice: Long,  // so'm
    val totalPrice: Long, // so'm
    val note: String? = null,
)

@Entity(
    tableName = "maintenance_records",
    foreignKeys = [ForeignKey(VehicleEntity::class, ["id"], ["vehicleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("vehicleId", "date")],
)
data class MaintenanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val category: String,
    val title: String,
    val date: Long,
    val odometerKm: Int,
    val cost: Long,
    val nextServiceKm: Int? = null,
    val nextServiceDate: Long? = null,
    val note: String? = null,
)

@Entity(
    tableName = "expense_records",
    foreignKeys = [ForeignKey(VehicleEntity::class, ["id"], ["vehicleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("vehicleId", "date")],
)
data class ExpenseRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val category: String,
    val date: Long,
    val amount: Long,
    val note: String? = null,
)

@Entity(
    tableName = "reminders",
    foreignKeys = [ForeignKey(VehicleEntity::class, ["id"], ["vehicleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("vehicleId"), Index("dueDate")],
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val maintenanceId: Long? = null,
    val title: String,
    val dueKm: Int? = null,
    val dueDate: Long? = null,
    val isDone: Boolean = false,
    val notifiedAt: Long? = null,
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)
