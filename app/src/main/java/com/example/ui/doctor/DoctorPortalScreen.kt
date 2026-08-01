package com.example.ui.doctor

import androidx.compose.animation.AnimatedVisibility
import com.example.ui.webrtc.WebRtcVideoCallViewport
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.AppointmentEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.VitalsEntity

@Composable
fun DoctorPortalScreen(
    appointments: List<AppointmentEntity>,
    prescriptions: List<PrescriptionEntity>,
    latestVitals: VitalsEntity?,
    isCallActive: Boolean,
    isMuted: Boolean,
    isVideoOn: Boolean,
    onToggleCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVideo: () -> Unit,
    onGeneratePrescription: (String, String, String, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showPrescriptionDialog by remember { mutableStateOf(false) }

    val tabs = listOf("Tele-Consultation", "EHR & Live Vitals", "Digital Prescriptions", "Schedule")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Doctor Header Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F3B44)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E5FF).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFF00E5FF))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Dr. Marcus Thorne", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Cardiology & Primary Tele-Care • Auriona EHR", color = Color(0xFFB0ECF8), fontSize = 11.sp)
                    }
                }

                Button(
                    onClick = { showPrescriptionDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color(0xFF0F3B44)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("new_rx_button")
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("e-Prescription", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Doctor Tabs
        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("doctor_tab_$index")
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp)
        ) {
            when (selectedTab) {
                0 -> TeleConsultationTab(
                    isCallActive = isCallActive,
                    isMuted = isMuted,
                    isVideoOn = isVideoOn,
                    latestVitals = latestVitals,
                    onToggleCall = onToggleCall,
                    onToggleMute = onToggleMute,
                    onToggleVideo = onToggleVideo,
                    onNewRx = { showPrescriptionDialog = true }
                )
                1 -> DoctorEhrTab(latestVitals = latestVitals)
                2 -> DoctorPrescriptionsTab(
                    prescriptions = prescriptions,
                    onNewRx = { showPrescriptionDialog = true }
                )
                3 -> DoctorScheduleTab(appointments = appointments)
            }
        }
    }

    if (showPrescriptionDialog) {
        CreatePrescriptionDialog(
            onDismiss = { showPrescriptionDialog = false },
            onConfirm = { patient, diag, meds, inst ->
                onGeneratePrescription(patient, diag, meds, inst)
                showPrescriptionDialog = false
            }
        )
    }
}

@Composable
fun TeleConsultationTab(
    isCallActive: Boolean,
    isMuted: Boolean,
    isVideoOn: Boolean,
    latestVitals: VitalsEntity?,
    onToggleCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVideo: () -> Unit,
    onNewRx: () -> Unit
) {
    var isFrontCamera by remember { mutableStateOf(true) }
    var isScreenSharing by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // WebRTC Consultation Studio Viewport
        WebRtcVideoCallViewport(
            isDoctorView = true,
            isCallActive = isCallActive,
            isMuted = isMuted,
            isVideoOn = isVideoOn,
            isFrontCamera = isFrontCamera,
            isScreenSharing = isScreenSharing,
            latestVitals = latestVitals,
            onToggleCall = onToggleCall,
            onToggleMute = onToggleMute,
            onToggleVideo = onToggleVideo,
            onFlipCamera = { isFrontCamera = !isFrontCamera },
            onToggleScreenShare = { isScreenSharing = !isScreenSharing },
            onOpenRx = onNewRx
        )

        // Clinical Tele-Consultation Notes
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Real-Time Clinical Consultation Notes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = "Patient Eleanor Vance reporting mild fatigue. Synced BP is 138/88 mmHg. Advised continuation of Amlodipine 5mg and Potassium Chloride ER supplement.",
                    onValueChange = {},
                    label = { Text("Clinical Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        }
    }
}

@Composable
fun DoctorEhrTab(latestVitals: VitalsEntity?) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Electronic Health Record (EHR)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Real-time vitals synced live from Field Executive (FME) IoT monitors.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Latest Synced Vitals (Patient: Eleanor Vance)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Column { Text("BP", fontSize = 10.sp); Text("${latestVitals?.bloodPressureSystolic ?: 120}/${latestVitals?.bloodPressureDiastolic ?: 80}", fontWeight = FontWeight.Bold) }
                        Column { Text("Heart Rate", fontSize = 10.sp); Text("${latestVitals?.heartRateBpm ?: 72} BPM", fontWeight = FontWeight.Bold) }
                        Column { Text("SpO2", fontSize = 10.sp); Text("${latestVitals?.spo2Percentage ?: 98}%", fontWeight = FontWeight.Bold) }
                        Column { Text("Temp", fontSize = 10.sp); Text("${latestVitals?.temperatureF ?: 98.6f} °F", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorPrescriptionsTab(
    prescriptions: List<PrescriptionEntity>,
    onNewRx: () -> Unit
) {
    Column {
        Button(
            onClick = onNewRx,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("generate_rx_button")
        ) {
            Icon(Icons.Default.Description, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Generate New e-Prescription (Syncs to Patient & Pharmacy)")
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(prescriptions) { rx ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Patient: ${rx.patientName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Diagnosis: ${rx.diagnosis}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Instructions: ${rx.instructions}", fontSize = 11.sp)
                        Text("Signature: ${rx.doctorSignature}", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorScheduleTab(appointments: List<AppointmentEntity>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Doctor Home Visit & Tele-Consultation Schedule", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        items(appointments) { apt ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(apt.serviceType, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Patient: ${apt.patientName}", fontSize = 11.sp)
                    Text("Time: ${apt.date} at ${apt.time} • ${apt.address}", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun CreatePrescriptionDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var patientName by remember { mutableStateOf("Eleanor Vance") }
    var diagnosis by remember { mutableStateOf("Essential Hypertension & Hypokalemia") }
    var medicines by remember { mutableStateOf("[{\"name\":\"Potassium Chloride ER\",\"dose\":\"20 mEq\"}]") }
    var instructions by remember { mutableStateOf("Take 1 tablet daily with meal. Monitor BP via FME device.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Digital e-Prescription Generator", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = patientName, onValueChange = { patientName = it }, label = { Text("Patient Name") })
                OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Clinical Diagnosis") })
                OutlinedTextField(value = medicines, onValueChange = { medicines = it }, label = { Text("Medications (JSON/Text)") })
                OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(patientName, diagnosis, medicines, instructions) },
                modifier = Modifier.testTag("confirm_rx_button")
            ) { Text("Sign & Sync Prescription") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
