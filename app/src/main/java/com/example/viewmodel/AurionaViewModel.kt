package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AurionaDatabase
import com.example.data.model.AiLabTrendAnalysisResult
import com.example.data.model.AiReportInterpretationResult
import com.example.data.model.AppointmentEntity
import com.example.data.model.CareChecklistEntity
import com.example.data.model.EMarLogEntity
import com.example.data.model.LabReportEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.UserRole
import com.example.data.model.VitalsEntity
import com.example.data.repository.AurionaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AurionaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AurionaRepository

    val activeRole = MutableStateFlow(UserRole.PATIENT)
    val isAuthenticated = MutableStateFlow(true)
    val pinInput = MutableStateFlow("")
    val authError = MutableStateFlow<String?>(null)

    val activeFamilyMember = MutableStateFlow("Mother (Eleanor Vance - 76)")
    val selectedPatientId = MutableStateFlow("P101")

    // Dynamic Database flows
    val appointments: StateFlow<List<AppointmentEntity>>
    val labReports: StateFlow<List<LabReportEntity>>
    val prescriptions: StateFlow<List<PrescriptionEntity>>
    val orders: StateFlow<List<OrderEntity>>
    val latestVitals: StateFlow<VitalsEntity?>

    // AI Lab Assistant state
    val isAnalyzingReport = MutableStateFlow(false)
    val currentAiInterpretation = MutableStateFlow<AiReportInterpretationResult?>(null)
    val isAnalyzingTrends = MutableStateFlow(false)
    val currentAiTrendAnalysis = MutableStateFlow<AiLabTrendAnalysisResult?>(null)
    val reportUploadDialogText = MutableStateFlow("")
    val selectedReportTitle = MutableStateFlow("Comprehensive Metabolic Panel")

    // Video Tele-Consultation Call State
    val isTeleConsultationActive = MutableStateFlow(false)
    val isCallMuted = MutableStateFlow(false)
    val isVideoOn = MutableStateFlow(true)
    val consultationNotes = MutableStateFlow("")

    // FME 3-Way Sync & IoT Vitals State
    val isThreeWayCallActive = MutableStateFlow(false)
    val iotBpSystolic = MutableStateFlow(135)
    val iotBpDiastolic = MutableStateFlow(85)
    val iotHeartRate = MutableStateFlow(78)
    val iotSpo2 = MutableStateFlow(98)
    val iotTemp = MutableStateFlow(98.6f)

    // Code Blue Emergency Trigger State
    val isCodeBlueActive = MutableStateFlow(false)
    val codeBlueMessage = MutableStateFlow<String?>(null)

    init {
        val db = AurionaDatabase.getDatabase(application)
        repository = AurionaRepository(db)

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        appointments = repository.appointments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        labReports = repository.labReports.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        prescriptions = repository.prescriptions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orders = repository.orders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        latestVitals = repository.latestVitals.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        viewModelScope.launch {
            // Trigger automatic initial Health Vault trend calculation
            analyzeHealthVaultTrends()
        }
    }

    fun selectRole(role: UserRole) {
        activeRole.value = role
        isAuthenticated.value = false
        pinInput.value = ""
        authError.value = null
    }

    fun verifyPinAndLogin() {
        if (pinInput.value == "1234" || pinInput.value.length == 4) {
            isAuthenticated.value = true
            authError.value = null
        } else {
            authError.value = "Invalid MFA PIN. Default PIN is 1234."
        }
    }

    fun switchFamilyMember(memberLabel: String) {
        activeFamilyMember.value = memberLabel
    }

    fun analyzeLabReportWithAi(reportTitle: String, rawText: String) {
        viewModelScope.launch {
            isAnalyzingReport.value = true
            val result = repository.processAndSaveLabReport(
                patientId = selectedPatientId.value,
                patientName = "Eleanor Vance",
                reportTitle = reportTitle,
                labName = "Auriona Diagnostics Central",
                rawText = rawText
            )
            currentAiInterpretation.value = result
            isAnalyzingReport.value = false
            // Re-run health trends after uploading a new report
            analyzeHealthVaultTrends()
        }
    }

    fun analyzeHealthVaultTrends() {
        viewModelScope.launch {
            isAnalyzingTrends.value = true
            val reports = labReports.value
            val trendResult = repository.analyzeHealthVaultTrends(reports)
            currentAiTrendAnalysis.value = trendResult
            isAnalyzingTrends.value = false
        }
    }

    fun bookAppointment(
        providerRole: UserRole,
        providerName: String,
        serviceType: String,
        date: String,
        time: String,
        address: String
    ) {
        viewModelScope.launch {
            val appointment = AppointmentEntity(
                patientId = selectedPatientId.value,
                patientName = "Eleanor Vance",
                providerRole = providerRole,
                providerName = providerName,
                serviceType = serviceType,
                date = date,
                time = time,
                address = address,
                status = "Scheduled"
            )
            repository.saveAppointment(appointment)
        }
    }

    fun requestDoorstepService(orderType: String, itemsSummary: String, address: String) {
        viewModelScope.launch {
            val order = OrderEntity(
                patientId = selectedPatientId.value,
                patientName = "Eleanor Vance",
                orderType = orderType,
                itemsSummary = itemsSummary,
                address = address,
                status = "Order Placed",
                assignedStaff = if (orderType == "Sample Collection") "Phlebotomist Mark" else "Courier Dispatch Alex",
                eta = "25 mins",
                date = "2026-08-01"
            )
            repository.saveOrder(order)
        }
    }

    fun syncIotVitals() {
        viewModelScope.launch {
            val vitals = VitalsEntity(
                patientId = selectedPatientId.value,
                bloodPressureSystolic = iotBpSystolic.value,
                bloodPressureDiastolic = iotBpDiastolic.value,
                heartRateBpm = iotHeartRate.value,
                spo2Percentage = iotSpo2.value,
                temperatureF = iotTemp.value,
                loggedByRole = activeRole.value,
                loggedByName = "IoT Wearable Sync",
                deviceSynced = true
            )
            repository.saveVitals(vitals)
        }
    }

    fun generateDigitalPrescription(
        patientName: String,
        diagnosis: String,
        medicinesJson: String,
        instructions: String
    ) {
        viewModelScope.launch {
            val prescription = PrescriptionEntity(
                patientId = selectedPatientId.value,
                patientName = patientName,
                doctorName = "Dr. Marcus Thorne",
                doctorSpecialty = "Cardiology & Primary Care",
                date = "2026-08-01",
                diagnosis = diagnosis,
                medicinesJson = medicinesJson,
                instructions = instructions,
                status = "Active"
            )
            repository.savePrescription(prescription)

            // Auto-create doorstep medicine order notification for pharmacy store
            val order = OrderEntity(
                patientId = selectedPatientId.value,
                patientName = patientName,
                orderType = "Medicine Delivery",
                itemsSummary = "Prescription Order: $diagnosis",
                address = "742 Evergreen Terrace",
                status = "Order Placed",
                assignedStaff = "Express Pharmacy Dispatch",
                eta = "30 mins",
                date = "2026-08-01"
            )
            repository.saveOrder(order)
        }
    }

    fun getEMarLogs(patientId: String): kotlinx.coroutines.flow.Flow<List<EMarLogEntity>> {
        return repository.getEMarLogs(patientId)
    }

    fun submitCareChecklist(
        dietDone: Boolean,
        medsDone: Boolean,
        exerciseDone: Boolean,
        moodLog: String
    ) {
        viewModelScope.launch {
            val checklist = CareChecklistEntity(
                patientId = selectedPatientId.value,
                patientName = "Eleanor Vance",
                date = "2026-08-01",
                dietAssistanceDone = dietDone,
                medicationTaken = medsDone,
                mobilityExerciseDone = exerciseDone,
                moodBehaviorLog = moodLog,
                loggedByFme = "Jason Vance (FME)"
            )
            repository.saveCareChecklist(checklist)
        }
    }

    fun logEMarMedication(medName: String, dose: String, nurseName: String) {
        viewModelScope.launch {
            val log = EMarLogEntity(
                patientId = selectedPatientId.value,
                patientName = "Eleanor Vance",
                medicationName = medName,
                dosage = dose,
                administeredTime = "Just now",
                nurseName = nurseName,
                status = "Given"
            )
            repository.saveEMarLog(log)
        }
    }

    fun triggerCodeBlueEmergency() {
        isCodeBlueActive.value = true
        codeBlueMessage.value = "CODE BLUE ALERT TRIGGERED! Nearest Auriona Ambulance (#AMB-902) & Dr. Thorne dispatched to 742 Evergreen Terrace."
    }

    fun dismissCodeBlue() {
        isCodeBlueActive.value = false
        codeBlueMessage.value = null
    }

    fun updateOrderStatusByStoreOrLab(order: OrderEntity, newStatus: String) {
        viewModelScope.launch {
            val updated = order.copy(status = newStatus)
            repository.updateOrderStatus(updated)
        }
    }
}
