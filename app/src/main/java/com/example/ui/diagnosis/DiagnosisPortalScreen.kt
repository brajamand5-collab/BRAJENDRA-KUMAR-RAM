package com.example.ui.diagnosis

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
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.OrderEntity

@Composable
fun DiagnosisPortalScreen(
    orders: List<OrderEntity>,
    onUpdateOrderStatus: (OrderEntity, String) -> Unit,
    onUploadReportToAi: (String, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Sample Orders", "Phlebotomist Dispatch", "Report PDF & AI Sync")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Lab Header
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E5FF).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Biotech, contentDescription = null, tint = Color(0xFF00E5FF))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Auriona Central Diagnostics Lab", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Order Management & AI Engine Data Feeder", color = Color(0xFFB0ECF8), fontSize = 11.sp)
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("diagnosis_tab_$index")
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(12.dp)) {
            when (selectedTab) {
                0 -> LabSampleOrdersTab(
                    orders = orders.filter { it.orderType.contains("Sample") || it.orderType.contains("Lab") },
                    onUpdateStatus = onUpdateOrderStatus
                )
                1 -> PhlebotomistTrackingTab()
                2 -> LabReportAiFeederTab(onUploadReportToAi = onUploadReportToAi)
            }
        }
    }
}

@Composable
fun LabSampleOrdersTab(
    orders: List<OrderEntity>,
    onUpdateStatus: (OrderEntity, String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Home Sample Collection Requests", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        items(orders) { order ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Patient: ${order.patientName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Tests: ${order.itemsSummary}", fontSize = 11.sp)
                    Text("Address: ${order.address}", fontSize = 11.sp, color = Color.Gray)
                    Text("Status: ${order.status}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onUpdateStatus(order, "Phlebotomist Assigned") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) { Text("Assign Staff", fontSize = 10.sp) }
                        Button(
                            onClick = { onUpdateStatus(order, "Sample Collected") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A896))
                        ) { Text("Mark Collected", fontSize = 10.sp) }
                    }
                }
            }
        }
    }
}

@Composable
fun PhlebotomistTrackingTab() {
    val staff = listOf("Phlebotomist Alex" to "Active • En Route to 742 Evergreen Terr", "Phlebotomist Mark" to "Available • Lab Central")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Field Phlebotomist Staff Status", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        items(staff) { (name, status) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(status, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun LabReportAiFeederTab(onUploadReportToAi: (String, String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Upload Lab Report Data to AI Engine", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Sync structured JSON or OCR PDF content directly into patient's AI Lab Assistant.", fontSize = 11.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    onUploadReportToAi(
                        "Lipid & Cholesterol Profile",
                        "Total Cholesterol: 225 mg/dL (High), Triglycerides: 140 mg/dL, HDL: 58 mg/dL, LDL: 128 mg/dL"
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color(0xFF0F3B44)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_report_ai_button")
            ) {
                Icon(Icons.Default.FileUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload Lipid Panel & Trigger AI Analysis", fontWeight = FontWeight.Bold)
            }
        }
    }
}
