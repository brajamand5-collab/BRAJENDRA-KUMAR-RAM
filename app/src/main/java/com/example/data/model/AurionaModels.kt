package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val label: String, val iconName: String) {
    PATIENT("Patient & Family", "family_restroom"),
    DOCTOR("Consultant Doctor", "stethoscope"),
    FME("Field Medical Executive", "badge"),
    NURSE("Registered Nurse", "medical_services"),
    DIAGNOSIS_CENTER("Diagnosis Lab", "biotech"),
    MEDICAL_STORE("Medical Pharmacy", "local_pharmacy")
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: UserRole,
    val email: String,
    val phone: String,
    val mfaPin: String = "1234",
    val avatarUrl: String = "",
    val activeFamilyMember: String = "Self (Main)",
    val emergencyContact: String = "+1 (800) 555-0199"
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val patientName: String,
    val providerRole: UserRole, // DOCTOR, FME, NURSE
    val providerName: String,
    val serviceType: String, // "Home-visit Consultation", "FME Vitals & Tele-Sync", "Nursing IV Therapy", "Virtual Follow-up"
    val date: String,
    val time: String,
    val address: String,
    val status: String = "Scheduled", // Scheduled, Completed, In-Progress, Cancelled
    val notes: String = ""
)

@Entity(tableName = "vitals")
data class VitalsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val bloodPressureSystolic: Int = 120,
    val bloodPressureDiastolic: Int = 80,
    val heartRateBpm: Int = 72,
    val spo2Percentage: Int = 98,
    val temperatureF: Float = 98.6f,
    val bloodGlucoseMgDl: Int = 100,
    val loggedByRole: UserRole = UserRole.FME,
    val loggedByName: String = "Field Executive",
    val deviceSynced: Boolean = true
)

@Entity(tableName = "lab_reports")
data class LabReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val patientName: String,
    val testTitle: String,
    val labName: String,
    val reportDate: String,
    val rawReportText: String,
    val aiInterpretationText: String = "",
    val flaggedLevel: String = "NORMAL", // NORMAL (Green), BORDERLINE (Yellow), CRITICAL (Red)
    val status: String = "Uploaded",
    val pdfUrl: String = ""
)

@Entity(tableName = "prescriptions")
data class PrescriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val patientName: String,
    val doctorName: String,
    val doctorSpecialty: String,
    val date: String,
    val diagnosis: String,
    val medicinesJson: String, // JSON array of medication items
    val instructions: String,
    val status: String = "Active", // Active, Fulfilled, Pending Dispatch
    val doctorSignature: String = "Digitally Signed - Auriona EHR"
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val patientName: String,
    val orderType: String, // "Sample Collection", "Medicine Delivery"
    val itemsSummary: String,
    val address: String,
    val status: String = "Order Placed", // Order Placed, Assigned, In Transit, Delivered
    val assignedStaff: String = "Phlebotomist Alex",
    val eta: String = "30 mins",
    val date: String
)

@Entity(tableName = "care_checklists")
data class CareChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val patientName: String,
    val date: String,
    val dietAssistanceDone: Boolean = true,
    val medicationTaken: Boolean = true,
    val mobilityExerciseDone: Boolean = false,
    val moodBehaviorLog: String = "Calm and cooperative",
    val loggedByFme: String = "FME John Doe",
    val notes: String = "Elderly care routine completed smoothly."
)

@Entity(tableName = "emar_logs")
data class EMarLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val patientName: String,
    val medicationName: String,
    val dosage: String,
    val route: String = "Oral / IV",
    val administeredTime: String,
    val nurseName: String,
    val status: String = "Given" // Given, Refused, Held
)

data class LabMetricAnalysis(
    val parameterName: String,
    val resultValue: String,
    val referenceRange: String,
    val statusFlag: String, // GREEN, YELLOW, RED
    val simplifiedExplanation: String
)

data class AiReportInterpretationResult(
    val title: String,
    val summaryText: String,
    val metrics: List<LabMetricAnalysis>,
    val actionAdvice: String,
    val overallStatus: String // NORMAL, BORDERLINE, CRITICAL
)

data class TrendDataPoint(
    val date: String,
    val value: Double,
    val valueDisplay: String,
    val statusFlag: String // GREEN, YELLOW, RED
)

data class ParameterTrend(
    val parameterName: String,
    val unit: String,
    val referenceRange: String,
    val normalMin: Double,
    val normalMax: Double,
    val currentStatus: String, // GREEN, YELLOW, RED
    val trendDirection: String, // RISING, FALLING, STABLE, VOLATILE
    val percentChange: String,
    val dataPoints: List<TrendDataPoint>,
    val aiInsight: String
)

data class AiLabTrendAnalysisResult(
    val title: String,
    val timeRangeCovered: String,
    val overallHealthTrajectory: String,
    val executiveSummary: String,
    val flaggedChanges: List<String>,
    val parameterTrends: List<ParameterTrend>,
    val clinicalActionPlan: String
)
