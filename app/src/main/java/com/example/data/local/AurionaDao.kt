package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppointmentEntity
import com.example.data.model.CareChecklistEntity
import com.example.data.model.EMarLogEntity
import com.example.data.model.LabReportEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VitalsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: UserRole): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY id DESC")
    fun getAllAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY id DESC")
    fun getAppointmentsForPatient(patientId: String): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)
}

@Dao
interface VitalsDao {
    @Query("SELECT * FROM vitals WHERE patientId = :patientId ORDER BY timestamp DESC")
    fun getVitalsForPatient(patientId: String): Flow<List<VitalsEntity>>

    @Query("SELECT * FROM vitals ORDER BY timestamp DESC LIMIT 1")
    fun getLatestVitals(): Flow<VitalsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitals(vitals: VitalsEntity)
}

@Dao
interface LabReportDao {
    @Query("SELECT * FROM lab_reports ORDER BY id DESC")
    fun getAllLabReports(): Flow<List<LabReportEntity>>

    @Query("SELECT * FROM lab_reports WHERE patientId = :patientId ORDER BY id DESC")
    fun getLabReportsForPatient(patientId: String): Flow<List<LabReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabReport(report: LabReportEntity): Long

    @Update
    suspend fun updateLabReport(report: LabReportEntity)
}

@Dao
interface PrescriptionDao {
    @Query("SELECT * FROM prescriptions ORDER BY id DESC")
    fun getAllPrescriptions(): Flow<List<PrescriptionEntity>>

    @Query("SELECT * FROM prescriptions WHERE patientId = :patientId ORDER BY id DESC")
    fun getPrescriptionsForPatient(patientId: String): Flow<List<PrescriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescription(prescription: PrescriptionEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY id DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE patientId = :patientId ORDER BY id DESC")
    fun getOrdersForPatient(patientId: String): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Update
    suspend fun updateOrder(order: OrderEntity)
}

@Dao
interface CareChecklistDao {
    @Query("SELECT * FROM care_checklists WHERE patientId = :patientId ORDER BY id DESC")
    fun getCareChecklistsForPatient(patientId: String): Flow<List<CareChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareChecklist(checklist: CareChecklistEntity)
}

@Dao
interface EMarDao {
    @Query("SELECT * FROM emar_logs WHERE patientId = :patientId ORDER BY id DESC")
    fun getEMarLogsForPatient(patientId: String): Flow<List<EMarLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEMarLog(log: EMarLogEntity)
}
