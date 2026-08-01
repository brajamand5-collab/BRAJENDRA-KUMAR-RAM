package com.example.ui.store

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
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Verified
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
import com.example.data.model.PrescriptionEntity

@Composable
fun MedicalStorePortalScreen(
    orders: List<OrderEntity>,
    prescriptions: List<PrescriptionEntity>,
    onUpdateOrderStatus: (OrderEntity, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Prescription Verification", "Doorstep Dispatch", "Inventory Sync")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Pharmacy Header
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
                    Icon(Icons.Default.LocalPharmacy, contentDescription = null, tint = Color(0xFF00E5FF))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Auriona Express Pharmacy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Digital Prescriptions & Doorstep Delivery Hub", color = Color(0xFFB0ECF8), fontSize = 11.sp)
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("store_tab_$index")
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(12.dp)) {
            when (selectedTab) {
                0 -> PharmacyPrescriptionsTab(prescriptions = prescriptions)
                1 -> PharmacyDoorstepDispatchTab(
                    orders = orders.filter { it.orderType.contains("Medicine") },
                    onUpdateOrderStatus = onUpdateOrderStatus
                )
                2 -> PharmacyInventoryTab()
            }
        }
    }
}

@Composable
fun PharmacyPrescriptionsTab(prescriptions: List<PrescriptionEntity>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Verified Doctor e-Prescriptions", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        items(prescriptions) { rx ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF00A896))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Patient: ${rx.patientName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Text("Doctor: ${rx.doctorName}", fontSize = 11.sp, color = Color.Gray)
                    Text("Diagnosis: ${rx.diagnosis}", fontSize = 11.sp)
                    Text("Signature: ${rx.doctorSignature}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun PharmacyDoorstepDispatchTab(
    orders: List<OrderEntity>,
    onUpdateOrderStatus: (OrderEntity, String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Doorstep Medicine Delivery Orders", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        items(orders) { order ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Patient: ${order.patientName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Items: ${order.itemsSummary}", fontSize = 11.sp)
                    Text("Address: ${order.address}", fontSize = 11.sp, color = Color.Gray)
                    Text("Status: ${order.status}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onUpdateOrderStatus(order, "In Transit") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) { Text("Dispatch Courier", fontSize = 10.sp) }
                        Button(
                            onClick = { onUpdateOrderStatus(order, "Delivered") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A896))
                        ) { Text("Mark Delivered", fontSize = 10.sp) }
                    }
                }
            }
        }
    }
}

@Composable
fun PharmacyInventoryTab() {
    val stock = listOf(
        "Potassium Chloride ER 20 mEq" to "450 Units in Stock",
        "Amlodipine Besylate 5 mg" to "1,200 Units in Stock",
        "Metformin HCl 500 mg" to "800 Units in Stock"
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Real-Time Pharmacy Inventory Sync", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        items(stock) { (med, status) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Medication, contentDescription = null, tint = Color(0xFF00A896))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(med, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(status, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
