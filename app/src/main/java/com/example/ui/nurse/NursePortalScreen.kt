package com.example.ui.nurse

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.data.model.EMarLogEntity

@Composable
fun NursePortalScreen(
    eMarLogs: List<EMarLogEntity>,
    isCodeBlueActive: Boolean,
    codeBlueMessage: String?,
    onTriggerCodeBlue: () -> Unit,
    onDismissCodeBlue: () -> Unit,
    onLogMedication: (String, String, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showLogMedDialog by remember { mutableStateOf(false) }

    val tabs = listOf("Clinical Procedures", "eMAR Medication Log", "Emergency Trigger")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Nurse Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B4953)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E5FF).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFF00E5FF))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Nurse Sarah Miller (RN)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Home Clinical Care & eMAR Management", color = Color(0xFFB0ECF8), fontSize = 11.sp)
                }
            }
        }

        // Code Blue Banner Alert
        if (isCodeBlueActive) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD90429)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Emergency", tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CODE BLUE EMERGENCY ACTIVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(codeBlueMessage ?: "Ambulance & Doctor Dispatched!", color = Color.White, fontSize = 11.sp)
                    }
                    Button(
                        onClick = onDismissCodeBlue,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFFD90429))
                    ) {
                        Text("CLEAR", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("nurse_tab_$index")
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(12.dp)) {
            when (selectedTab) {
                0 -> ClinicalProceduresTab()
                1 -> EMarMedicationTab(
                    eMarLogs = eMarLogs,
                    onNewMedLog = { showLogMedDialog = true }
                )
                2 -> EmergencyTriggerTab(
                    isCodeBlueActive = isCodeBlueActive,
                    onTriggerCodeBlue = onTriggerCodeBlue
                )
            }
        }
    }

    if (showLogMedDialog) {
        LogMedicationDialog(
            onDismiss = { showLogMedDialog = false },
            onConfirm = { med, dose, nurse ->
                onLogMedication(med, dose, nurse)
                showLogMedDialog = false
            }
        )
    }
}

@Composable
fun ClinicalProceduresTab() {
    val procedures = listOf(
        "IV Hydration Therapy (0.9% Normal Saline - 500 ml)" to "Completed at 10:15 AM",
        "Aseptic Wound Dressing Change (Left Lower Extremity)" to "Scheduled 02:00 PM",
        "Catheter Care & Sterilization Protocol" to "Scheduled 04:30 PM"
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Prescribed Home Nursing Procedures", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        items(procedures) { (proc, status) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(proc, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(status, fontSize = 11.sp, color = Color.Gray)
                    }
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00A896))
                }
            }
        }
    }
}

@Composable
fun EMarMedicationTab(
    eMarLogs: List<EMarLogEntity>,
    onNewMedLog: () -> Unit
) {
    Column {
        Button(
            onClick = onNewMedLog,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("log_emar_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("eMAR Log Administration (Medication & Dosage)")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Electronic Medication Administration Record (eMAR)", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(eMarLogs) { log ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Medication, contentDescription = null, tint = Color(0xFF00A896))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${log.medicationName} (${log.dosage})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Time: ${log.administeredTime} • Route: ${log.route}", fontSize = 11.sp, color = Color.Gray)
                            Text("Administered by: ${log.nurseName}", fontSize = 10.sp)
                        }
                        Text(log.status, fontWeight = FontWeight.Bold, color = Color(0xFF00A896), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyTriggerTab(
    isCodeBlueActive: Boolean,
    onTriggerCodeBlue: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF38040E)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(56.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("EMERGENCY CODE BLUE TRIGGER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                "Instantly alerts Dr. Marcus Thorne, triggers GPS emergency beacon, and dispatches the nearest Auriona ICU Ambulance to patient home.",
                color = Color(0xFFFFCDD2),
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Button(
                onClick = onTriggerCodeBlue,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD90429), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("code_blue_button")
            ) {
                Text("TRIGGER CODE BLUE ALERT", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun LogMedicationDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var medName by remember { mutableStateOf("Potassium Chloride Extended Release") }
    var dose by remember { mutableStateOf("20 mEq (1 Tablet)") }
    var nurseName by remember { mutableStateOf("Nurse Sarah Miller") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Medication Administration (eMAR)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = medName, onValueChange = { medName = it }, label = { Text("Medication Name") })
                OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("Exact Dosage Administered") })
                OutlinedTextField(value = nurseName, onValueChange = { nurseName = it }, label = { Text("Administering Nurse") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(medName, dose, nurseName) },
                modifier = Modifier.testTag("confirm_emar_button")
            ) { Text("Record Administration") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
