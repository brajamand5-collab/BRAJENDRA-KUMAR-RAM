package com.example.data.repository

import com.example.data.local.AurionaDatabase
import com.example.data.model.AiLabTrendAnalysisResult
import com.example.data.model.AiReportInterpretationResult
import com.example.data.model.AppointmentEntity
import com.example.data.model.CareChecklistEntity
import com.example.data.model.EMarLogEntity
import com.example.data.model.LabReportEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VitalsEntity
import com.example.data.remote.GeminiLabInterpreterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AurionaRepository(private val db: AurionaDatabase) {

    private val geminiInterpreter = GeminiLabInterpreterRepository()

    val appointments: Flow<List<AppointmentEntity>> = db.appointmentDao().getAllAppointments()
    val labReports: Flow<List<LabReportEntity>> = db.labReportDao().getAllLabReports()
    val prescriptions: Flow<List<PrescriptionEntity>> = db.prescriptionDao().getAllPrescriptions()
    val orders: Flow<List<OrderEntity>> = db.orderDao().getAllOrders()
    val latestVitals: Flow<VitalsEntity?> = db.vitalsDao().getLatestVitals()

    fun getVitalsForPatient(patientId: String): Flow<List<VitalsEntity>> =
        db.vitalsDao().getVitalsForPatient(patientId)

    fun getCareChecklists(patientId: String): Flow<List<CareChecklistEntity>> =
        db.careChecklistDao().getCareChecklistsForPatient(patientId)

    fun getEMarLogs(patientId: String): Flow<List<EMarLogEntity>> =
        db.emarDao().getEMarLogsForPatient(patientId)

    suspend fun saveAppointment(appointment: AppointmentEntity) = withContext(Dispatchers.IO) {
        db.appointmentDao().insertAppointment(appointment)
    }

    suspend fun saveVitals(vitals: VitalsEntity) = withContext(Dispatchers.IO) {
        db.vitalsDao().insertVitals(vitals)
    }

    suspend fun savePrescription(prescription: PrescriptionEntity) = withContext(Dispatchers.IO) {
        db.prescriptionDao().insertPrescription(prescription)
    }

    suspend fun saveOrder(order: OrderEntity) = withContext(Dispatchers.IO) {
        db.orderDao().insertOrder(order)
    }

    suspend fun updateOrderStatus(order: OrderEntity) = withContext(Dispatchers.IO) {
        db.orderDao().updateOrder(order)
    }

    suspend fun saveCareChecklist(checklist: CareChecklistEntity) = withContext(Dispatchers.IO) {
        db.careChecklistDao().insertCareChecklist(checklist)
    }

    suspend fun saveEMarLog(log: EMarLogEntity) = withContext(Dispatchers.IO) {
        db.emarDao().insertEMarLog(log)
    }

    suspend fun processAndSaveLabReport(
        patientId: String,
        patientName: String,
        reportTitle: String,
        labName: String,
        rawText: String
    ): AiReportInterpretationResult = withContext(Dispatchers.IO) {
        val interpretation = geminiInterpreter.interpretLabReport(reportTitle, rawText)
        
        val newReport = LabReportEntity(
            patientId = patientId,
            patientName = patientName,
            testTitle = reportTitle,
            labName = labName,
            reportDate = "2026-08-01",
            rawReportText = rawText,
            aiInterpretationText = interpretation.summaryText,
            flaggedLevel = interpretation.overallStatus,
            status = "Analyzed by AI"
        )
        db.labReportDao().insertLabReport(newReport)
        return@withContext interpretation
    }

    suspend fun analyzeHealthVaultTrends(labReports: List<LabReportEntity>): AiLabTrendAnalysisResult = withContext(Dispatchers.IO) {
        geminiInterpreter.analyzeLabTrends(labReports)
    }

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingPatient = db.userDao().getUserById("P101")
        if (existingPatient == null) {
            // Seed Users
            val users = listOf(
                UserEntity("P101", "Eleanor Vance", UserRole.PATIENT, "eleanor@auriona.org", "+1-555-0101"),
                UserEntity("D201", "Dr. Marcus Thorne", UserRole.DOCTOR, "dr.thorne@auriona.org", "+1-555-0201"),
                UserEntity("F301", "Jason Vance (FME)", UserRole.FME, "jason.fme@auriona.org", "+1-555-0301"),
                UserEntity("N401", "Nurse Sarah Miller", UserRole.NURSE, "sarah.nurse@auriona.org", "+1-555-0401"),
                UserEntity("L501", "Auriona Diagnostics Central", UserRole.DIAGNOSIS_CENTER, "lab@auriona.org", "+1-555-0501"),
                UserEntity("S601", "Auriona Express Pharmacy", UserRole.MEDICAL_STORE, "pharmacy@auriona.org", "+1-555-0601")
            )
            users.forEach { db.userDao().insertUser(it) }

            // Seed Appointments
            db.appointmentDao().insertAppointment(
                AppointmentEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance (Elderly Parent)",
                    providerRole = UserRole.DOCTOR,
                    providerName = "Dr. Marcus Thorne",
                    serviceType = "Home-visit Consultation",
                    date = "Today",
                    time = "02:30 PM",
                    address = "742 Evergreen Terrace, Suite 4B",
                    status = "Scheduled",
                    notes = "Follow up on hypertensive regimen and fatigue symptoms."
                )
            )
            db.appointmentDao().insertAppointment(
                AppointmentEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    providerRole = UserRole.NURSE,
                    providerName = "Nurse Sarah Miller",
                    serviceType = "Home Nursing - IV Hydration & Wound Care",
                    date = "Tomorrow",
                    time = "10:00 AM",
                    address = "742 Evergreen Terrace",
                    status = "Scheduled"
                )
            )

            // Seed Vitals
            db.vitalsDao().insertVitals(
                VitalsEntity(
                    patientId = "P101",
                    bloodPressureSystolic = 138,
                    bloodPressureDiastolic = 88,
                    heartRateBpm = 76,
                    spo2Percentage = 97,
                    temperatureF = 98.4f,
                    bloodGlucoseMgDl = 138,
                    loggedByRole = UserRole.FME,
                    loggedByName = "Jason Vance (FME)",
                    deviceSynced = true
                )
            )

            // Seed Historical Lab Reports in Vault (Jan 2026 - Jul 2026)
            val historicalReports = listOf(
                LabReportEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    testTitle = "Annual Comprehensive Wellness Panel",
                    labName = "Auriona Diagnostics Central",
                    reportDate = "2026-01-15",
                    rawReportText = "Serum Potassium: 4.2 mEq/L (Normal). Fasting Glucose: 105 mg/dL. Hemoglobin: 13.8 g/dL. Total Cholesterol: 190 mg/dL. Creatinine: 0.8 mg/dL.",
                    aiInterpretationText = "Baseline parameters healthy. Electrolytes and cell counts within optimal normal bounds.",
                    flaggedLevel = "GREEN",
                    status = "Analyzed by AI"
                ),
                LabReportEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    testTitle = "Quarterly Diagnostic Routine",
                    labName = "Auriona Diagnostics Central",
                    reportDate = "2026-03-20",
                    rawReportText = "Serum Potassium: 3.8 mEq/L. Fasting Glucose: 118 mg/dL (Slightly High). Hemoglobin: 12.8 g/dL. Total Cholesterol: 205 mg/dL. Creatinine: 0.85 mg/dL.",
                    aiInterpretationText = "Early downward trend in serum potassium and mild rise in fasting blood glucose noted.",
                    flaggedLevel = "YELLOW",
                    status = "Analyzed by AI"
                ),
                LabReportEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    testTitle = "Mid-Year Metabolic & Lipid Panel",
                    labName = "Auriona Diagnostics Central",
                    reportDate = "2026-05-28",
                    rawReportText = "Serum Potassium: 3.4 mEq/L (Borderline Low). Fasting Glucose: 128 mg/dL (High). Hemoglobin: 11.9 g/dL. Total Cholesterol: 215 mg/dL. Creatinine: 0.9 mg/dL.",
                    aiInterpretationText = "Potassium approaching low threshold. Blood glucose showing persistent escalation.",
                    flaggedLevel = "YELLOW",
                    status = "Analyzed by AI"
                ),
                LabReportEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    testTitle = "Comprehensive Metabolic & CBC Evaluation",
                    labName = "Auriona Diagnostics Central",
                    reportDate = "2026-07-28",
                    rawReportText = "Serum Potassium: 3.1 mEq/L (Critical Low). Fasting Glucose: 138 mg/dL (High). Hemoglobin: 11.2 g/dL. Total Cholesterol: 225 mg/dL. Creatinine: 0.9 mg/dL.",
                    aiInterpretationText = "Active Hypokalemia detected (Potassium 3.1 mEq/L). Fasting glucose elevated at 138 mg/dL.",
                    flaggedLevel = "RED",
                    status = "Analyzed by AI"
                )
            )
            historicalReports.forEach { db.labReportDao().insertLabReport(it) }

            // Seed Prescription
            db.prescriptionDao().insertPrescription(
                PrescriptionEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    doctorName = "Dr. Marcus Thorne",
                    doctorSpecialty = "Cardiology & Internal Medicine",
                    date = "2026-07-30",
                    diagnosis = "Essential Hypertension & Mild Hypokalemia",
                    medicinesJson = """[{"name":"Potassium Chloride Extended Release","dose":"20 mEq","freq":"Once daily with lunch"},{"name":"Amlodipine Besylate","dose":"5 mg","freq":"Once daily in morning"}]""",
                    instructions = "Take with food. Monitor blood pressure daily via FME IoT sync.",
                    status = "Active"
                )
            )

            // Seed Orders
            db.orderDao().insertOrder(
                OrderEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    orderType = "Medicine Delivery",
                    itemsSummary = "Potassium Chloride ER 20 mEq, Amlodipine 5 mg (30-day supply)",
                    address = "742 Evergreen Terrace",
                    status = "In Transit",
                    assignedStaff = "Express Courier Alex",
                    eta = "18 mins",
                    date = "2026-08-01"
                )
            )

            // Seed Care Checklist
            db.careChecklistDao().insertCareChecklist(
                CareChecklistEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    date = "2026-08-01",
                    dietAssistanceDone = true,
                    medicationTaken = true,
                    mobilityExerciseDone = true,
                    moodBehaviorLog = "Energetic, cheerful, good appetite.",
                    loggedByFme = "Jason Vance (FME)"
                )
            )

            // Seed eMAR
            db.emarDao().insertEMarLog(
                EMarLogEntity(
                    patientId = "P101",
                    patientName = "Eleanor Vance",
                    medicationName = "Potassium Chloride 20 mEq",
                    dosage = "1 Tablet",
                    administeredTime = "12:30 PM",
                    nurseName = "Nurse Sarah Miller",
                    status = "Given"
                )
            )
        }
    }
}
