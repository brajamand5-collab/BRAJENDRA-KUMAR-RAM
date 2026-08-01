package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppointmentEntity
import com.example.data.model.CareChecklistEntity
import com.example.data.model.EMarLogEntity
import com.example.data.model.LabReportEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.UserEntity
import com.example.data.model.VitalsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        AppointmentEntity::class,
        VitalsEntity::class,
        LabReportEntity::class,
        PrescriptionEntity::class,
        OrderEntity::class,
        CareChecklistEntity::class,
        EMarLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AurionaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun vitalsDao(): VitalsDao
    abstract fun labReportDao(): LabReportDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun orderDao(): OrderDao
    abstract fun careChecklistDao(): CareChecklistDao
    abstract fun emarDao(): EMarDao

    companion object {
        @Volatile
        private var INSTANCE: AurionaDatabase? = null

        fun getDatabase(context: Context): AurionaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AurionaDatabase::class.java,
                    "auriona_healthcare_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
