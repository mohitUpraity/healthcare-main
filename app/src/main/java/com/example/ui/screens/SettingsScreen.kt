package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DoctorViewModel
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: DoctorViewModel,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loggedInDoctor by viewModel.loggedInDoctor.collectAsState()
    val doctorName = loggedInDoctor?.name ?: "Dr. Rakesh Nandre"
    val docSpecialty = loggedInDoctor?.specialty ?: "MBBS, MD – General Physician"
    val initials = loggedInDoctor?.initials ?: "RN"

    // Toggle switch states
    var queueAlerts by remember { mutableStateOf(true) }
    var paymentAlerts by remember { mutableStateOf(true) }
    var abhaEvents by remember { mutableStateOf(false) }
    var darkThemeActive by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // Profile Section Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 80dp circular avatar initials
                PatientAvatar(
                    initials = initials,
                    gradientIndex = 0,
                    size = 80.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = doctorName,
                        color = Color(0xFF0F172A),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = docSpecialty,
                        color = Color(0xFF475569),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Edit Profile Button outlined
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, PrimaryBlue, RoundedCornerShape(10.dp))
                        .clickable { viewModel.showToast("Edit profile is restricted visually.", isSuccess = false) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Edit Profile Info",
                        color = PrimaryBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }

        // CLINIC SECTION
        SettingsSectionHeader("CLINIC COGNIZANCE")
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(DefaultCardRadius)),
            shape = RoundedCornerShape(DefaultCardRadius),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                SettingsNavigationItem("Manage Clinic", "Update clinic location physical rooms", onClick = { viewModel.showToast("Configure clinical settings.", isSuccess = true) })
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("Clinic Hours", "Set consultation shift hours", onClick = { viewModel.showToast("Shifts configure active.", isSuccess = true) })
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("Staff Directories", "Manage assistant and reception profiles", onClick = { viewModel.showToast("Staff directory loading...", isSuccess = true) })
            }
        }

        // ACCOUNT SECTION
        SettingsSectionHeader("ACCOUNT CONFIGURATION")
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(DefaultCardRadius)),
            shape = RoundedCornerShape(DefaultCardRadius),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                SettingsNavigationItem("Change Account Password", "Rotate log-in cryptography codes", onClick = { viewModel.showToast("Password reset request logged.", isSuccess = true) })
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("Linked ABHA Accounts", "Establish default clinic ABDM nodes", onClick = { viewModel.showToast("ABDM gateway active.", isSuccess = true) })
            }
        }

        // NOTIFICATIONS ALERTS SECTION (WITH REAL SWITCHES)
        SettingsSectionHeader("ALERTS & BROADCASTS")
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(DefaultCardRadius)),
            shape = RoundedCornerShape(DefaultCardRadius),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                SettingsToggleItem(
                    label = "Queue Arrivals Broadcast",
                    sub = "Buzz alert on new patient check-ins",
                    checked = queueAlerts,
                    onCheckedChange = { queueAlerts = it }
                )
                Divider(color = Color(0xFFF1F5F9))
                SettingsToggleItem(
                    label = "Payment Confirm Alerts",
                    sub = "Notify when billing stream finishes",
                    checked = paymentAlerts,
                    onCheckedChange = { paymentAlerts = it }
                )
                Divider(color = Color(0xFFF1F5F9))
                SettingsToggleItem(
                    label = "ABHA Stream Events",
                    sub = "Signal upon ABDM consent approval",
                    checked = abhaEvents,
                    onCheckedChange = { abhaEvents = it }
                )
            }
        }

        // APP APPEARANCE SECTION
        SettingsSectionHeader("APP APPEARANCE")
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(DefaultCardRadius)),
            shape = RoundedCornerShape(DefaultCardRadius),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                SettingsToggleItem(
                    label = "Dark Ambient Mode",
                    sub = "Transition theme colors",
                    checked = darkThemeActive,
                    onCheckedChange = {
                        darkThemeActive = it
                        viewModel.showToast("Theme switched! (Simulation view)", isSuccess = true)
                    }
                )
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("App Language", "Selected: English (US)", onClick = { viewModel.showToast("Language menu opened.", isSuccess = true) })
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("Display Font Size", "Manage sp scaling factors", onClick = { viewModel.showToast("Font scaler active.", isSuccess = true) })
            }
        }

        // SUPPORT SECTION
        SettingsSectionHeader("SUPPORT & LEGAL")
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(DefaultCardRadius)),
            shape = RoundedCornerShape(DefaultCardRadius),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                SettingsNavigationItem("Help Center Guides", "Examine knowledge base streams", onClick = { viewModel.showToast("Opening browser index...", isSuccess = true) })
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("Contact Customer Support", "Launch instant chats with specialists", onClick = { viewModel.showToast("Routing helper center...", isSuccess = true) })
                Divider(color = Color(0xFFF1F5F9))
                SettingsNavigationItem("About Welldone Health", "Platform details v1.0.4 - HIPAA certified", onClick = { viewModel.showToast("Welldone Health Doctor Portal v1.0.4", isSuccess = true) })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Log Out Button at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFFEBEE))
                .border(1.5.dp, Color(0xFFE2E8F0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .border(1.5.dp, Color(0xFFE53935).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .clickable {
                    viewModel.logout()
                    onLogoutSuccess()
                }
                .testTag("logout_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Logout icon",
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Sign Out from Portal",
                    color = Color(0xFFE53935),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        color = Color(0xFF94A3B8),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.8.sp,
        fontFamily = FontFamily.SansSerif,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

@Composable
fun SettingsNavigationItem(
    label: String,
    sub: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
            Text(text = sub, color = Color(0xFF475569), fontSize = 12.sp)
        }
        Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Chevron", tint = Color(0xFF94A3B8))
    }
}

@Composable
fun SettingsToggleItem(
    label: String,
    sub: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
            Text(text = sub, color = Color(0xFF475569), fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryBlue,
                uncheckedThumbColor = Color(0xFF94A3B8),
                uncheckedTrackColor = Color(0xFFE2E8F0)
            )
        )
    }
}

private val DefaultCardRadius = 14.dp
