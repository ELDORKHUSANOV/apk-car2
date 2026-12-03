package uz.eldor.carmonitor.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import uz.eldor.carmonitor.database.AppDatabase
import uz.eldor.carmonitor.database.SettingsDao
import uz.eldor.carmonitor.database.VehicleDao

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    // Ataylab fallbackToDestructiveMigration() yo'q: foydalanuvchi ma'lumoti hech qachon
    // jimgina o'chib ketmasligi kerak. Sxema o'zgarsa, aniq Migration yoziladi.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "carmonitor.db").build()

    @Provides
    fun provideVehicleDao(db: AppDatabase): VehicleDao = db.vehicleDao()

    @Provides
    fun provideSettingsDao(db: AppDatabase): SettingsDao = db.settingsDao()
}
