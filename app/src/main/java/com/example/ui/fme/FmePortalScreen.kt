package com.example.ui.fme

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import com.example.data.model.VitalsEntity

@Composable
fun FmePortalScreen(
    latestVitals: VitalsEntity?,
    isThreeWayActive: Boolean,
    onToggleThreeWayCall: () -> Unit,
    onSyncIotVitals: () -> Unit,
    onSubmitChecklist: (Boolean, Boolean, Boolean, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Connectivity Hub", "Elderly Care Checklist", "IoT Vitals Sync", "GPS Route")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // FME Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF13323B)),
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
                    Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFF00E5FF))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Jason Vance (FME #F301)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Field Medical Executive • Home Care Division", color = Color(0xFFB0ECF8), fontSize = 11.sp)
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("fme_tab_$index")
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(12.dp)) {
            when (selectedTab) {
                0 -> FmeConnectivityHubTab(
                    isThreeWayActive = isThreeWayActive,
                    onToggleThreeWayCall = onToggleThreeWayCall
                )
                1 -> FmeElderlyCareTab(onSubmitChecklist = onSubmitChecklist)
                2 -> FmeIotVitalsTab(
                    latestVitals = latestVitals,
                    onSyncIotVitals = onSyncIotVitals
                )
                3 -> FmeGpsRouteTab()
            }
        }
    }
}

@Composable
fun FmeConnectivityHubTab(
    isThreeWayActive: Boolean,
    onToggleThreeWayCall: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B252C)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Bridge Connectivity Hub", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "Initiate a 3-way live telemetry and video consultation between Patient (Eleanor Vance) & Specialist (Dr. Thorne) during doorstep visit.",
                color = Color(0xFFB0ECF8),
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Button(
                onClick = onToggleThreeWayCall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isThreeWayActive) Color.Red else Color(0xFF00E5FF),
                    contentColor = if (isThreeWayActive) Color.White else Color(0xFF0B252C)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("three_way_call_button")
            ) {
                Icon(Icons.Default.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isThreeWayActive) "DISCONNECT 3-WAY TELE-SYNC" else "INITIATE 3-WAY DOCTOR-PATIENT CALL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun FmeElderlyCareTab(
    onSubmitChecklist: (Boolean, Boolean, Boolean, String) -> Unit
) {
    var dietDone by remember { mutableStateOf(true) }
    var medsDone by remember { mutableStateOf(true) }
    var exerciseDone by remember { mutableStateOf(false) }
    var moodLog by remember { mutableStateOf("Patient is cheerful, relaxed, and oriented.") }
    var submitted by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Elderly Daily Living Care Checklist", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = dietDone, onCheckedChange = { dietDone = it })
                        Text("Dietary Assistance & Hydration Completed", fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = medsDone, onCheckedChange = { medsDone = it })
                        Text("Medication Adherence (Morning Dose Monitored)", fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = exerciseDone, onCheckedChange = { exerciseDone = it })
                        Text("Light Mobility & Walking Exercise Completed", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = moodLog,
                        onValueChange = { moodLog = it },
                        label = { Text("Mood & Behavioral Log") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            onSubmitChecklist(dietDone, medsDone, exerciseDone, moodLog)
                            submitted = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_care_checklist_button")
                    ) {
                        Text("Save & Sync Care Log with Family")
                    }

                    if (submitted) {
                        Text("Care Checklist saved and shared with family profile!", color = Color(0xFF00A896), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FmeIotVitalsTab(
    latestVitals: VitalsEntity?,
    onSyncIotVitals: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Bluetooth IoT Vitals Monitor Integration", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Pair with BP Monitor, Oximeter, and Thermometer for instant EHR sync.", fontSize = 11.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onSyncIotVitals,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_iot_vitals_button")
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Trigger Bluetooth IoT Measurement Sync")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Current Synced Vitals", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("BP: ${latestVitals?.bloodPressureSystolic ?: 120}/${latestVitals?.bloodPressureDiastolic ?: 80} mmHg", fontSize = 12.sp)
                Text("Heart Rate: ${latestVitals?.heartRateBpm ?: 72} BPM", fontSize = 12.sp)
                Text("SpO2: ${latestVitals?.spo2Percentage ?: 98}%", fontSize = 12.sp)
                Text("Device Status: Connected (Auriona BLE Hub)", fontSize = 10.sp, color = Color(0xFF00A896))
            }
        }
    }
}

@Composable
fun FmeGpsRouteTab() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF071F26)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Navigation, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Optimized GPS Visit Route Navigation", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Stop 1: Eleanor Vance (742 Evergreen Terr) • 2.4 km (ETA 8 mins)", color = Color(0xFFB0ECF8), fontSize = 12.sp)
            Text("Stop 2: Robert Paulson (108 Ocean Dr) • 5.1 km", color = Color.Gray, fontSize = 11.sp)
        }
    }
}
