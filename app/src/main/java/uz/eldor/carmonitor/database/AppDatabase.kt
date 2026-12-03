package uz.eldor.carmonitor.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CarModelEntity::class,
        EngineProfileEntity::class,
        VehicleEntity::class,
        ObdAdapterEntity::class,
        ObdSessionEntity::class,
        ObdLiveRecordEntity::class,
        DtcErrorEntity::class,
        FreezeFrameEntity::class,
        FuelRecordEntity::class,
        MaintenanceRecordEntity::class,
        ExpenseRecordEntity::class,
        ReminderEntity::class,
        AppSettingEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun settingsDao(): SettingsDao
}
