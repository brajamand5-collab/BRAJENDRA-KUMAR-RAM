package com.example.ui.patient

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiLabTrendAnalysisResult
import com.example.data.model.AiReportInterpretationResult
import com.example.data.model.AppointmentEntity
import com.example.data.model.LabReportEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.UserRole
import com.example.data.model.VitalsEntity

@Composable
fun PatientPortalScreen(
    activeFamilyMember: String,
    appointments: List<AppointmentEntity>,
    labReports: List<LabReportEntity>,
    prescriptions: List<PrescriptionEntity>,
    orders: List<OrderEntity>,
    latestVitals: VitalsEntity?,
    isAnalyzing: Boolean,
    aiInterpretation: AiReportInterpretationResult?,
    isAnalyzingTrends: Boolean = false,
    aiTrendAnalysis: AiLabTrendAnalysisResult? = null,
    isCallActive: Boolean = false,
    isMuted: Boolean = false,
    isVideoOn: Boolean = true,
    onToggleCall: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onToggleVideo: () -> Unit = {},
    onSwitchFamilyMember: (String) -> Unit,
    onBookAppointment: (UserRole, String, String, String, String, String) -> Unit,
    onRequestDoorstepService: (String, String, String) -> Unit,
    onAnalyzeLabReport: (String, String) -> Unit,
    onReAnalyzeTrends: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showFamilyDropdown by remember { mutableStateOf(false) }
    var showBookingDialog by remember { mutableStateOf(false) }
    var showDoorstepDialog by remember { mutableStateOf(false) }
    var showReportUploadDialog by remember { mutableStateOf(false) }

    val tabs = listOf("Overview", "Tele-Consult", "AI Lab Assistant", "Booking Engine", "Doorstep Services", "Health Vault")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Family Access Bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FamilyRestroom,
                            contentDescription = "Family Access",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "WELCOME TO AURIONA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = activeFamilyMember,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box {
                    Button(
                        onClick = { showFamilyDropdown = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("switch_profile_button")
                    ) {
                        Text("Switch Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    DropdownMenu(
                        expanded = showFamilyDropdown,
                        onDismissRequest = { showFamilyDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Mother (Eleanor Vance - 76)") },
                            onClick = {
                                onSwitchFamilyMember("Mother (Eleanor Vance - 76)")
                                showFamilyDropdown = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Self (Main Profile)") },
                            onClick = {
                                onSwitchFamilyMember("Self (Main Profile)")
                                showFamilyDropdown = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Son (Leo Vance - 8)") },
                            onClick = {
                                onSwitchFamilyMember("Son (Leo Vance - 8)")
                                showFamilyDropdown = false
                            }
                        )
                    }
                }
            }
        }

        // Horizontal Tab Bar
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 8.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier.testTag("patient_tab_$index")
                )
            }
        }

        // Main Tab Content
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp)
        ) {
            when (selectedTab) {
                0 -> PatientOverviewTab(
                    latestVitals = latestVitals,
                    appointments = appointments,
                    labReports = labReports,
                    orders = orders,
                    onBookClick = { showBookingDialog = true },
                    onDoorstepClick = { showDoorstepDialog = true },
                    onAiClick = { selectedTab = 2 }
                )
                1 -> PatientTeleConsultationTab(
                    isCallActive = isCallActive,
                    isMuted = isMuted,
                    isVideoOn = isVideoOn,
                    latestVitals = latestVitals,
                    onToggleCall = onToggleCall,
                    onToggleMute = onToggleMute,
                    onToggleVideo = onToggleVideo
                )
                2 -> AiLabAssistantTab(
                    isAnalyzing = isAnalyzing,
                    aiResult = aiInterpretation,
                    isAnalyzingTrends = isAnalyzingTrends,
                    aiTrendAnalysis = aiTrendAnalysis,
                    labReports = labReports,
                    onUploadClick = { showReportUploadDialog = true },
                    onAnalyzeSample = { title, text -> onAnalyzeLabReport(title, text) },
                    onReAnalyzeTrends = onReAnalyzeTrends
                )
                3 -> BookingEngineTab(
                    appointments = appointments,
                    onNewBooking = { showBookingDialog = true }
                )
                4 -> DoorstepServicesTab(
                    orders = orders,
                    onRequestService = { showDoorstepDialog = true }
                )
                5 -> HealthVaultTab(
                    prescriptions = prescriptions,
                    labReports = labReports,
                    vitals = latestVitals
                )
            }
        }
    }

    // Booking Dialog
    if (showBookingDialog) {
        BookingDialog(
            onDismiss = { showBookingDialog = false },
            onConfirm = { role, name, service, date, time, addr ->
                onBookAppointment(role, name, service, date, time, addr)
                showBookingDialog = false
            }
        )
    }

    // Doorstep Service Dialog
    if (showDoorstepDialog) {
        DoorstepServiceDialog(
            onDismiss = { showDoorstepDialog = false },
            onConfirm = { type, items, addr ->
                onRequestDoorstepService(type, items, addr)
                showDoorstepDialog = false
            }
        )
    }

    // Upload Report Dialog
    if (showReportUploadDialog) {
        ReportUploadDialog(
            onDismiss = { showReportUploadDialog = false },
            onAnalyze = { title, text ->
                onAnalyzeLabReport(title, text)
                showReportUploadDialog = false
                selectedTab = 1
            }
        )
    }
}

@Composable
fun PatientOverviewTab(
    latestVitals: VitalsEntity?,
    appointments: List<AppointmentEntity>,
    labReports: List<LabReportEntity>,
    orders: List<OrderEntity>,
    onBookClick: () -> Unit,
    onDoorstepClick: () -> Unit,
    onAiClick: () -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Quick Booking 2x2 Grid (Geometric Balance Theme)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Doctor Card (Soft Lilac)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .clickable { onBookClick() }
                            .testTag("quick_book_card"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🩺", fontSize = 18.sp)
                            }
                            Column {
                                Text("Doctor", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1D192B))
                                Text("Home & Video Consult", fontSize = 10.sp, color = Color(0xFF49454F))
                            }
                        }
                    }

                    // Nurse Card (Soft Sky Blue)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .clickable { onBookClick() },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD1E4FF)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("💉", fontSize = 18.sp)
                            }
                            Column {
                                Text("Nurse", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF001D36))
                                Text("Clinical Procedures", fontSize = 10.sp, color = Color(0xFF001D36).copy(alpha = 0.7f))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // FME Card (Soft Rose)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .clickable { onBookClick() },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🤝", fontSize = 18.sp)
                            }
                            Column {
                                Text("FME", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF410002))
                                Text("Connectivity Hub", fontSize = 10.sp, color = Color(0xFF410002).copy(alpha = 0.7f))
                            }
                        }
                    }

                    // Labs Card (Soft Mint Green)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .clickable { onDoorstepClick() }
                            .testTag("quick_doorstep_card"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD0F0D8)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🧪", fontSize = 18.sp)
                            }
                            Column {
                                Text("Labs", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF00210B))
                                Text("Doorstep Collection", fontSize = 10.sp, color = Color(0xFF00210B).copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }

        // AI Lab Assistant Hero Card (Dark Geometric Section)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAiClick() }
                    .testTag("quick_ai_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                shape = RoundedCornerShape(32.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF4F46E5), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "AI LAB ASSISTANT",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Divider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.2f))
                    }

                    Text(
                        text = "Latest Interpretation: CBC Report",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80))
                            )
                            Text(
                                text = "\"Your Hemoglobin levels (14.2) are normal. Ferritin shows a slight upward trend. No immediate action required.\"",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Button(
                        onClick = onAiClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("upload_report_button")
                    ) {
                        Text("Upload New Report / View Details", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Live Synced Vitals Widget
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E2EC))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Synced IoT Vitals", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1C1E))
                        Text("Source: FME IoT Hub", fontSize = 10.sp, color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        VitalChip(label = "Blood Pressure", valStr = "${latestVitals?.bloodPressureSystolic ?: 120}/${latestVitals?.bloodPressureDiastolic ?: 80}", unit = "mmHg")
                        VitalChip(label = "Heart Rate", valStr = "${latestVitals?.heartRateBpm ?: 72}", unit = "BPM")
                        VitalChip(label = "Oxygen (SpO2)", valStr = "${latestVitals?.spo2Percentage ?: 98}%", unit = "")
                        VitalChip(label = "Glucose", valStr = "${latestVitals?.bloodGlucoseMgDl ?: 100}", unit = "mg/dL")
                    }
                }
            }
        }

        // Upcoming Home Visits
        item {
            Text("Upcoming Home Visits & Consultations", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1C1E))
        }

        items(appointments) { apt ->
            AppointmentItemCard(apt)
        }

        // Doorstep Delivery Status
        item {
            Text("Active Doorstep Orders", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1C1E))
        }

        items(orders) { order ->
            OrderItemCard(order)
        }
    }
}

@Composable
fun VitalChip(label: String, valStr: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valStr, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
        Text("$label $unit", fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun AppointmentItemCard(apt: AppointmentEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(apt.serviceType, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Provider: ${apt.providerName}", fontSize = 11.sp, color = Color.Gray)
                Text("${apt.date} at ${apt.time} • ${apt.address}", fontSize = 10.sp, color = Color.DarkGray)
            }
            Text(
                text = apt.status,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun OrderItemCard(order: OrderEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.LocalPharmacy, contentDescription = null, tint = Color(0xFF00A896))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${order.orderType}: ${order.itemsSummary}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Assigned: ${order.assignedStaff} • ETA: ${order.eta}", fontSize = 10.sp, color = Color.Gray)
            }
            Text(order.status, color = Color(0xFF00A896), fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}

@Composable
fun AiLabAssistantTab(
    isAnalyzing: Boolean,
    aiResult: AiReportInterpretationResult?,
    isAnalyzingTrends: Boolean = false,
    aiTrendAnalysis: AiLabTrendAnalysisResult? = null,
    labReports: List<LabReportEntity>,
    onUploadClick: () -> Unit,
    onAnalyzeSample: (String, String) -> Unit,
    onReAnalyzeTrends: () -> Unit = {}
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // AI Diagnostic Agent Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2E36)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Diagnostic Agent & Trend Engine", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Text(
                        text = "Instant OCR & NLP translation of medical terms, color-coded lab flags, and AI analysis of historical Vault reports.",
                        color = Color(0xFFB0ECF8),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onUploadClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color(0xFF0A2E36)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upload_report_button")
                        ) {
                            Text("Upload / Paste Report", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                onAnalyzeSample(
                                    "Comprehensive Metabolic Panel",
                                    "Serum Potassium: 3.1 mEq/L (Low), Fasting Glucose: 138 mg/dL (High), Creatinine: 0.9 mg/dL"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4953), contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sample_metabolic_button")
                        ) {
                            Text("Test Sample Report", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Section 1: Historical Lab Report Health Vault Trend Analysis (Graph & Flagging)
        item {
            HealthVaultTrendDashboard(
                isAnalyzing = isAnalyzingTrends,
                trendResult = aiTrendAnalysis,
                onReAnalyzeClick = onReAnalyzeTrends
            )
        }

        // Section 2: Single-Report Immediate Interpretation Output
        if (isAnalyzing) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Auriona Gemini AI is interpreting medical terminology & assessing flags...", fontSize = 12.sp)
                    }
                }
            }
        }

        aiResult?.let { result ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF102830)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(result.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            
                            val flagColor = when(result.overallStatus) {
                                "RED", "CRITICAL" -> Color(0xFFFF5252)
                                "YELLOW", "BORDERLINE" -> Color(0xFFFFD700)
                                else -> Color(0xFF00E676)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(flagColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(result.overallStatus, color = flagColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(result.summaryText, color = Color(0xFFE0ECEF), fontSize = 12.sp)

                        Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(alpha = 0.3f))

                        Text("LAB PARAMETERS & JARGON TRANSLATION", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        
                        Spacer(modifier = Modifier.height(6.dp))

                        result.metrics.forEach { metric ->
                            MetricInterpretationCard(metric)
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Clinical Advice: ${result.actionAdvice}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

                        // Mandatory Disclaimer Prompt Requirement
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1015))
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = "Disclaimer", tint = Color(0xFFFF8A80), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "This is an AI summary; please consult your Auriona doctor for clinical decisions.",
                                    color = Color(0xFFFF8A80),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Historical Lab Reports", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(labReports) { report ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(report.testTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Lab: ${report.labName} • Date: ${report.reportDate}", fontSize = 11.sp, color = Color.Gray)
                    Text("AI Summary: ${report.aiInterpretationText}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun MetricInterpretationCard(metric: com.example.data.model.LabMetricAnalysis) {
    val flagColor = when(metric.statusFlag) {
        "RED" -> Color(0xFFFF5252)
        "YELLOW" -> Color(0xFFFFD700)
        else -> Color(0xFF00E676)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF183B44)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(flagColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(metric.parameterName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Result: ${metric.resultValue} (Ref: ${metric.referenceRange})", color = Color(0xFFB0ECF8), fontSize = 11.sp)
                Text("Plain Language: ${metric.simplifiedExplanation}", color = Color.White.copy(alpha = 0.9f), fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun BookingEngineTab(
    appointments: List<AppointmentEntity>,
    onNewBooking: () -> Unit
) {
    Column {
        Button(
            onClick = onNewBooking,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_booking_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Schedule Doorstep Doctor, FME or Nurse Visit")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Booked Visits & Consultations", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(appointments) { apt ->
                AppointmentItemCard(apt)
            }
        }
    }
}

@Composable
fun DoorstepServicesTab(
    orders: List<OrderEntity>,
    onRequestService: () -> Unit
) {
    Column {
        Button(
            onClick = onRequestService,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A896)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("request_doorstep_service_button")
        ) {
            Icon(Icons.Default.LocalPharmacy, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("1-Tap Doorstep Sample Collection or Medicine Order")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Doorstep Orders & Sample Collections", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(orders) { order ->
                OrderItemCard(order)
            }
        }
    }
}

@Composable
fun HealthVaultTab(
    prescriptions: List<PrescriptionEntity>,
    labReports: List<LabReportEntity>,
    vitals: VitalsEntity?
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Secure Health Vault", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Central storage for e-prescriptions, lab reports, and vitals history.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        item {
            Text("Digital Prescriptions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(prescriptions) { rx ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Diagnosis: ${rx.diagnosis}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Doctor: ${rx.doctorName} (${rx.doctorSpecialty})", fontSize = 11.sp, color = Color.Gray)
                    Text("Instructions: ${rx.instructions}", fontSize = 11.sp)
                    Text("Status: ${rx.status} • ${rx.doctorSignature}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Text("Stored Lab PDF Reports", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(labReports) { report ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(report.testTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${report.labName} • ${report.reportDate}", fontSize = 10.sp, color = Color.Gray)
                    }
                    Text("DOWNLOAD PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun BookingDialog(onDismiss: () -> Unit, onConfirm: (UserRole, String, String, String, String, String) -> Unit) {
    var selectedRole by remember { mutableStateOf(UserRole.DOCTOR) }
    var serviceType by remember { mutableStateOf("Home Visit Consultation") }
    var date by remember { mutableStateOf("Tomorrow") }
    var time by remember { mutableStateOf("11:00 AM") }
    var address by remember { mutableStateOf("742 Evergreen Terrace") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Doorstep Medical Visit", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Medical Provider Role:", fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { selectedRole = UserRole.DOCTOR; serviceType = "Home Visit Consultation" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (selectedRole == UserRole.DOCTOR) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) { Text("Doctor", fontSize = 10.sp) }
                    Button(
                        onClick = { selectedRole = UserRole.FME; serviceType = "FME Telemetry & Care Check" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (selectedRole == UserRole.FME) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) { Text("FME", fontSize = 10.sp) }
                    Button(
                        onClick = { selectedRole = UserRole.NURSE; serviceType = "Home Nursing & IV Care" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (selectedRole == UserRole.NURSE) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) { Text("Nurse", fontSize = 10.sp) }
                }

                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") })
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time Slot") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Patient Home Address") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val providerName = when (selectedRole) {
                        UserRole.DOCTOR -> "Dr. Marcus Thorne"
                        UserRole.FME -> "Jason Vance (FME)"
                        else -> "Nurse Sarah Miller"
                    }
                    onConfirm(selectedRole, providerName, serviceType, date, time, address)
                },
                modifier = Modifier.testTag("confirm_booking_button")
            ) { Text("Confirm Booking") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DoorstepServiceDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var serviceType by remember { mutableStateOf("Sample Collection") }
    var itemsText by remember { mutableStateOf("Complete Blood Count & Lipid Profile Sample") }
    var address by remember { mutableStateOf("742 Evergreen Terrace") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Doorstep Service Request", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { serviceType = "Sample Collection"; itemsText = "Blood & Urine Sample Collection" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (serviceType == "Sample Collection") Color(0xFF00A896) else Color.LightGray)
                    ) { Text("Lab Sample Pickup", fontSize = 10.sp) }
                    Button(
                        onClick = { serviceType = "Medicine Delivery"; itemsText = "Prescription Refill Order" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (serviceType == "Medicine Delivery") Color(0xFF00A896) else Color.LightGray)
                    ) { Text("Medicine Delivery", fontSize = 10.sp) }
                }

                OutlinedTextField(value = itemsText, onValueChange = { itemsText = it }, label = { Text("Service / Order Summary") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Delivery Address") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(serviceType, itemsText, address) },
                modifier = Modifier.testTag("confirm_doorstep_button")
            ) { Text("Place Doorstep Order") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ReportUploadDialog(onDismiss: () -> Unit, onAnalyze: (String, String) -> Unit) {
    var title by remember { mutableStateOf("Blood Test Report") }
    var rawText by remember { mutableStateOf("Hemoglobin: 11.2 g/dL (Low), WBC: 7200 /uL, Platelets: 240,000 /uL") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Lab Report for AI Analysis", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Report Title") })
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Raw Report Text / OCR Content") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAnalyze(title, rawText) },
                modifier = Modifier.testTag("confirm_ai_analyze_button")
            ) { Text("Analyze with Gemini AI") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun PatientTeleConsultationTab(
    isCallActive: Boolean,
    isMuted: Boolean,
    isVideoOn: Boolean,
    latestVitals: VitalsEntity?,
    onToggleCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVideo: () -> Unit
) {
    var isFrontCamera by remember { mutableStateOf(true) }
    var isScreenSharing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // WebRTC Video Call Viewport for Patient
        WebRtcVideoCallViewport(
            isDoctorView = false,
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
            onToggleScreenShare = { isScreenSharing = !isScreenSharing }
        )

        // Remote Consultation Quick Guidance & Doctor Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🩺", fontSize = 20.sp)
                    Column {
                        Text("Assigned Specialist: Dr. Marcus Thorne", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Cardiology & Internal Medicine • Auriona Central Hospital", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Text(
                    text = "• WebRTC peer-to-peer streaming ensures low-latency HD video with end-to-end DTLS-SRTP encryption.\n• Your Field Executive (Jason Vance) is bridging live IoT vitals directly to your doctor's screen.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
