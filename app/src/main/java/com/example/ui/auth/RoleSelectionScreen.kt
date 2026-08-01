package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.ui.theme.AurionaPrimary
import com.example.ui.theme.AurionaSecondary

@Composable
fun RoleSelectionScreen(
    activeRole: UserRole,
    isAuthenticated: Boolean,
    pinInput: String,
    authError: String?,
    onRoleSelected: (UserRole) -> Unit,
    onPinChange: (String) -> Unit,
    onVerifyPin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1C1B1F),
                        Color(0xFF2B2930),
                        Color(0xFF1C1B1F)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4F46E5).copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = "Auriona Logo",
                        tint = Color(0xFFA5F3FC),
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AURIONA",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Unified Multi-Portal Healthcare Ecosystem",
                        fontSize = 12.sp,
                        color = Color(0xFFA5F3FC)
                    )
                }
            }

            Text(
                text = "Select Portal Ecosystem Role",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Role Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(UserRole.values()) { role ->
                    val isSelected = role == activeRole
                    RoleCardItem(
                        role = role,
                        isSelected = isSelected,
                        onClick = { onRoleSelected(role) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // MFA PIN Verification Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mfa_pin_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2B2930)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4F46E5).copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "MFA Security",
                            tint = Color(0xFFA5F3FC),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RBAC & MFA Security Challenge",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = "Accessing ${activeRole.label} Portal. Enter 4-Digit Security PIN (Default: 1234):",
                        color = Color(0xFFE2E2E6),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = onPinChange,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text("1234", color = Color.Gray) },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = "PIN", tint = Color(0xFFA5F3FC))
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .testTag("pin_input")
                    )

                    authError?.let { err ->
                        Text(
                            text = err,
                            color = Color(0xFFFF8A80),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onVerifyPin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4F46E5),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verify_pin_button")
                    ) {
                        Text(
                            text = "AUTHENTICATE & ENTER PORTAL",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoleCardItem(
    role: UserRole,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (role) {
        UserRole.PATIENT -> Icons.Default.FamilyRestroom
        UserRole.DOCTOR -> Icons.Default.MedicalServices
        UserRole.FME -> Icons.Default.Badge
        UserRole.NURSE -> Icons.Default.MedicalServices
        UserRole.DIAGNOSIS_CENTER -> Icons.Default.Biotech
        UserRole.MEDICAL_STORE -> Icons.Default.LocalPharmacy
    }

    val (cardBg, textColor) = when (role) {
        UserRole.PATIENT -> Color(0xFFE8DEF8) to Color(0xFF1D192B)
        UserRole.DOCTOR -> Color(0xFFD1E4FF) to Color(0xFF001D36)
        UserRole.FME -> Color(0xFFFFDAD6) to Color(0xFF410002)
        UserRole.NURSE -> Color(0xFFD0F0D8) to Color(0xFF00210B)
        UserRole.DIAGNOSIS_CENTER -> Color(0xFFE8DEF8) to Color(0xFF1D192B)
        UserRole.MEDICAL_STORE -> Color(0xFFD1E4FF) to Color(0xFF001D36)
    }

    val borderColor = if (isSelected) Color(0xFF4F46E5) else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .border(if (isSelected) 3.dp else 0.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("role_card_${role.name}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = role.label,
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = role.label,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
