package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.auth.RoleSelectionScreen
import com.example.ui.diagnosis.DiagnosisPortalScreen
import com.example.ui.doctor.DoctorPortalScreen
import com.example.ui.fme.FmePortalScreen
import com.example.ui.nurse.NursePortalScreen
import com.example.ui.patient.PatientPortalScreen
import com.example.ui.store.MedicalStorePortalScreen
import com.example.ui.theme.AurionaTheme
import com.example.viewmodel.AurionaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AurionaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AurionaTheme {
                AurionaMainApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AurionaMainApp(viewModel: AurionaViewModel) {
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val pinInput by viewModel.pinInput.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    val activeFamilyMember by viewModel.activeFamilyMember.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val labReports by viewModel.labReports.collectAsStateWithLifecycle()
    val prescriptions by viewModel.prescriptions.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val latestVitals by viewModel.latestVitals.collectAsStateWithLifecycle()

    val isAnalyzingReport by viewModel.isAnalyzingReport.collectAsStateWithLifecycle()
    val aiInterpretation by viewModel.currentAiInterpretation.collectAsStateWithLifecycle()
    val isAnalyzingTrends by viewModel.isAnalyzingTrends.collectAsStateWithLifecycle()
    val aiTrendAnalysis by viewModel.currentAiTrendAnalysis.collectAsStateWithLifecycle()

    val isCallActive by viewModel.isTeleConsultationActive.collectAsStateWithLifecycle()
    val isMuted by viewModel.isCallMuted.collectAsStateWithLifecycle()
    val isVideoOn by viewModel.isVideoOn.collectAsStateWithLifecycle()

    val isThreeWayActive by viewModel.isThreeWayCallActive.collectAsStateWithLifecycle()
    val isCodeBlueActive by viewModel.isCodeBlueActive.collectAsStateWithLifecycle()
    val codeBlueMessage by viewModel.codeBlueMessage.collectAsStateWithLifecycle()

    var showPortalMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (isAuthenticated) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF072127),
                        titleContentColor = Color.White
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00E5FF).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = "Auriona",
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("AURIONA", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("${activeRole.label} Portal", fontSize = 10.sp, color = Color(0xFF00E5FF))
                            }
                        }
                    },
                    actions = {
                        Box {
                            Button(
                                onClick = { showPortalMenu = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1B4953),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("switch_portal_button")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Switch Portal", fontSize = 11.sp)
                            }

                            DropdownMenu(
                                expanded = showPortalMenu,
                                onDismissRequest = { showPortalMenu = false }
                            ) {
                                UserRole.values().forEach { role ->
                                    DropdownMenuItem(
                                        text = { Text(role.label) },
                                        onClick = {
                                            viewModel.selectRole(role)
                                            showPortalMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isAuthenticated) {
                RoleSelectionScreen(
                    activeRole = activeRole,
                    isAuthenticated = isAuthenticated,
                    pinInput = pinInput,
                    authError = authError,
                    onRoleSelected = { viewModel.selectRole(it) },
                    onPinChange = { viewModel.pinInput.value = it },
                    onVerifyPin = { viewModel.verifyPinAndLogin() }
                )
            } else {
                when (activeRole) {
                    UserRole.PATIENT -> PatientPortalScreen(
                        activeFamilyMember = activeFamilyMember,
                        appointments = appointments,
                        labReports = labReports,
                        prescriptions = prescriptions,
                        orders = orders,
                        latestVitals = latestVitals,
                        isAnalyzing = isAnalyzingReport,
                        aiInterpretation = aiInterpretation,
                        isAnalyzingTrends = isAnalyzingTrends,
                        aiTrendAnalysis = aiTrendAnalysis,
                        isCallActive = isCallActive,
                        isMuted = isMuted,
                        isVideoOn = isVideoOn,
                        onToggleCall = { viewModel.isTeleConsultationActive.value = !isCallActive },
                        onToggleMute = { viewModel.isCallMuted.value = !isMuted },
                        onToggleVideo = { viewModel.isVideoOn.value = !isVideoOn },
                        onSwitchFamilyMember = { viewModel.switchFamilyMember(it) },
                        onBookAppointment = { role, name, service, date, time, addr ->
                            viewModel.bookAppointment(role, name, service, date, time, addr)
                        },
                        onRequestDoorstepService = { type, items, addr ->
                            viewModel.requestDoorstepService(type, items, addr)
                        },
                        onAnalyzeLabReport = { title, text ->
                            viewModel.analyzeLabReportWithAi(title, text)
                        },
                        onReAnalyzeTrends = { viewModel.analyzeHealthVaultTrends() }
                    )
                    UserRole.DOCTOR -> DoctorPortalScreen(
                        appointments = appointments,
                        prescriptions = prescriptions,
                        latestVitals = latestVitals,
                        isCallActive = isCallActive,
                        isMuted = isMuted,
                        isVideoOn = isVideoOn,
                        onToggleCall = { viewModel.isTeleConsultationActive.value = !isCallActive },
                        onToggleMute = { viewModel.isCallMuted.value = !isMuted },
                        onToggleVideo = { viewModel.isVideoOn.value = !isVideoOn },
                        onGeneratePrescription = { patient, diag, meds, inst ->
                            viewModel.generateDigitalPrescription(patient, diag, meds, inst)
                        }
                    )
                    UserRole.FME -> FmePortalScreen(
                        latestVitals = latestVitals,
                        isThreeWayActive = isThreeWayActive,
                        onToggleThreeWayCall = { viewModel.isThreeWayCallActive.value = !isThreeWayActive },
                        onSyncIotVitals = { viewModel.syncIotVitals() },
                        onSubmitChecklist = { diet, meds, ex, mood ->
                            viewModel.submitCareChecklist(diet, meds, ex, mood)
                        }
                    )
                    UserRole.NURSE -> NursePortalScreen(
                        eMarLogs = viewModel.getEMarLogs("P101").collectAsStateWithLifecycle(initialValue = emptyList()).value,
                        isCodeBlueActive = isCodeBlueActive,
                        codeBlueMessage = codeBlueMessage,
                        onTriggerCodeBlue = { viewModel.triggerCodeBlueEmergency() },
                        onDismissCodeBlue = { viewModel.dismissCodeBlue() },
                        onLogMedication = { med, dose, nurse ->
                            viewModel.logEMarMedication(med, dose, nurse)
                        }
                    )
                    UserRole.DIAGNOSIS_CENTER -> DiagnosisPortalScreen(
                        orders = orders,
                        onUpdateOrderStatus = { order, status ->
                            viewModel.updateOrderStatusByStoreOrLab(order, status)
                        },
                        onUploadReportToAi = { title, text ->
                            viewModel.analyzeLabReportWithAi(title, text)
                        }
                    )
                    UserRole.MEDICAL_STORE -> MedicalStorePortalScreen(
                        orders = orders,
                        prescriptions = prescriptions,
                        onUpdateOrderStatus = { order, status ->
                            viewModel.updateOrderStatusByStoreOrLab(order, status)
                        }
                    )
                }
            }
        }
    }
}
