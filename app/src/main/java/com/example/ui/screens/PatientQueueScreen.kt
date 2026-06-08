package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.DoctorViewModel
import com.example.ui.theme.*

@Composable
fun PatientQueueScreen(
    viewModel: DoctorViewModel,
    onNavigateToEhr: (String) -> Unit,
    onNavigateToConsultation: (Patient) -> Unit,
    modifier: Modifier = Modifier
) {
    val patients by viewModel.patients.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeTab by viewModel.queueActiveTab.collectAsState()
    val layoutType by viewModel.queueViewLayout.collectAsState()
    
    // Bottom Sheet Visibility States
    var showAddPatientSheet by remember { mutableStateOf(false) }
    val selectedPatientForDetail by viewModel.selectedPatientForDetail.collectAsState()

    // Filter patients based on tab search and status query
    val filteredPatients = remember(patients, searchQuery, activeTab) {
        patients.filter { patient ->
            // Tab filter status:
            val matchesTab = when (activeTab) {
                "Queue" -> patient.status == QueueStatus.WAITING
                "Recent" -> patient.status == QueueStatus.COMPLETED
                "Delay" -> patient.status == QueueStatus.DELAYED
                else -> true
            }
            
            // Search filter:
            val matchesSearch = patient.fullName.contains(searchQuery, ignoreCase = true) ||
                    patient.phone.contains(searchQuery) ||
                    patient.tokenNumber.contains(searchQuery, ignoreCase = true) ||
                    patient.complaint.contains(searchQuery, ignoreCase = true)

            matchesTab && matchesSearch
        }
    }

    // Compute Stat counters
    val statTotal = patients.count { it.status == QueueStatus.WAITING }
    val statSeen = patients.count { it.status == QueueStatus.COMPLETED }
    val statDelayed = patients.count { it.status == QueueStatus.DELAYED }
    val statPaid = patients.count { it.isPaid }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFFF4F6FB))) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Stats & Header Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 4 Stats Cards Grid
                StatsGrid(
                    total = statTotal,
                    seen = statSeen,
                    delayed = statDelayed,
                    paid = statPaid
                )

                // Header Card
                HeaderCard(
                    viewModel = viewModel,
                    activeTab = activeTab,
                    onTabSelected = { viewModel.setQueueActiveTab(it) },
                    layoutType = layoutType,
                    onLayoutSelected = { viewModel.setQueueViewLayout(it) },
                    totalCount = statTotal,
                    delayCount = statDelayed
                )
            }

            // Results List
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (filteredPatients.isEmpty()) {
                    // Modern Empty State
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("📁", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Patients In This Stream",
                            color = Color(0xFF0F172A),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "Add a new patient or change search queries and filters to locate your appointment profiles.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                } else {
                    when (layoutType) {
                        "Tiles" -> {
                            // Grid view
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredPatients) { patient ->
                                    PatientTileItem(
                                        patient = patient,
                                        onClick = { viewModel.selectPatientForDetail(patient) }
                                    )
                                }
                            }
                        }
                        "List" -> {
                            // Column list view
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredPatients) { patient ->
                                    PatientListItem(
                                        patient = patient,
                                        onClick = { viewModel.selectPatientForDetail(patient) }
                                    )
                                }
                            }
                        }
                        else -> {
                            // Table view
                            PatientTableView(
                                filterList = filteredPatients,
                                onSelect = { viewModel.selectPatientForDetail(it) }
                            )
                        }
                    }
                }
            }
        }

        // Add Patient FAB bottom-right.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp, end = 20.dp) // Offset above bottom navbar safe area
        ) {
            FloatingActionButton(
                onClick = { showAddPatientSheet = true },
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .border(width = 0.dp, color = Color.Transparent)
                    .testTag("add_patient_fab")
            ) {
                Box(
                    modifier = Modifier
                        .background(TealButtonGradient)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Icon", tint = Color.White)
                        Text(
                            text = "Add Patient",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }
        }

        // --- SCREEN 4: PATIENT DETAIL SHEET MODAL OVERLAY ---
        AnimatedVisibility(
            visible = selectedPatientForDetail != null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 200)
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            selectedPatientForDetail?.let { patient ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(onClick = { viewModel.selectPatientForDetail(null) }),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    PatientDetailModalSheet(
                        patient = patient,
                        onClose = { viewModel.selectPatientForDetail(null) },
                        onMarkDelayed = { viewModel.markPatientAsDelayed(patient.id) },
                        onMarkSeen = { viewModel.markPatientAsSeen(patient.id) },
                        onOpenEhr = {
                            viewModel.selectPatientForDetail(null)
                            onNavigateToEhr(patient.id)
                        }
                    )
                }
            }
        }

        // --- SCREEN 5: ADD PATIENT SHEET MODAL OVERLAY ---
        AnimatedVisibility(
            visible = showAddPatientSheet,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 200)
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            if (showAddPatientSheet) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(onClick = { showAddPatientSheet = false }),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    AddPatientModalSheet(
                        onClose = { showAddPatientSheet = false },
                        onRegister = { first, last, phone, age, gender, type, comp ->
                            viewModel.addPatient(first, last, phone, age, gender, type, comp)
                            showAddPatientSheet = false
                        }
                    )
                }
            }
        }
    }
}

// --- SUB LEVEL COMPOSABLES ---

@Composable
fun StatsGrid(
    total: Int,
    seen: Int,
    delayed: Int,
    paid: Int,
    modifier: Modifier = Modifier
) {
    // 2x2 custom Grid layout using Columns & Rows
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                icon = "🏥",
                iconBg = Color(0xFFEEF2FF),
                label = "Total Queue",
                value = "$total",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = "✅",
                iconBg = Color(0xFFE8F5E9),
                label = "Seen Today",
                value = "$seen",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                icon = "⏳",
                iconBg = Color(0xFFFFF3E0),
                label = "Delayed",
                value = "$delayed",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = "💳",
                iconBg = Color(0xFFE6F7F5),
                label = "Paid Records",
                value = "$paid",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatCard(
    icon: String,
    iconBg: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 20.sp)
            }
            Column {
                Text(
                    text = label,
                    color = Color(0xFF475569),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = value,
                    color = Color(0xFF0F172A),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
fun HeaderCard(
    viewModel: DoctorViewModel,
    activeTab: String,
    onTabSelected: (String) -> Unit,
    layoutType: String,
    onLayoutSelected: (String) -> Unit,
    totalCount: Int,
    delayCount: Int,
    modifier: Modifier = Modifier
) {
    val loggedInDoctor by viewModel.loggedInDoctor.collectAsState()
    val docName = loggedInDoctor?.name ?: "Dr. Rakesh Nandre"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = docName,
                        color = Color(0xFF0F172A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00A693))
                        )
                        Text(
                            text = "Mon, 08 June 2026 • 08:05 AM",
                            color = Color(0xFF475569),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Live pulsing Dot tag
                LiveDot()
            }

            // Tabs / View toggles Row layered nicely
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab Selection pills
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF4F6FB))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "Queue" to totalCount,
                        "Recent" to -1,
                        "Delay" to delayCount
                    ).forEach { (tab, count) ->
                        val selected = activeTab == tab
                        val bg = if (selected) Color.White else Color.Transparent
                        val textCol = if (selected) PrimaryBlue else Color(0xFF94A3B8)
                        val shad = if (selected) 2.dp else 0.dp

                        Box(
                            modifier = Modifier
                                .shadow(shad, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .clickable { onTabSelected(tab) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tab,
                                    color = textCol,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                                if (count >= 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(if (tab == "Delay") Color(0xFFF57C00) else PrimaryBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$count",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // View Dropdown Toggle
                var viewMenuExpanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(
                        onClick = { viewMenuExpanded = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF475569)
                        ),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = when (layoutType) {
                                    "Tiles" -> Icons.Default.GridView
                                    "List" -> Icons.Default.List
                                    else -> Icons.Default.TableChart
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "View: $layoutType",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = viewMenuExpanded,
                        onDismissRequest = { viewMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Grid View (Tiles)") },
                            leadingIcon = { Icon(Icons.Default.GridView, null, modifier = Modifier.size(16.dp)) },
                            onClick = {
                                onLayoutSelected("Tiles")
                                viewMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("List View") },
                            leadingIcon = { Icon(Icons.Default.List, null, modifier = Modifier.size(16.dp)) },
                            onClick = {
                                onLayoutSelected("List")
                                viewMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Table View") },
                            leadingIcon = { Icon(Icons.Default.TableChart, null, modifier = Modifier.size(16.dp)) },
                            onClick = {
                                onLayoutSelected("Table")
                                viewMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

// --- RENDER LAYOUT DESIGNS ---

@Composable
fun PatientTileItem(
    patient: Patient,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top token & ABHA indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = patient.tokenNumber,
                    color = PrimaryBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                if (patient.isAbhaLinked) {
                    StatusChip("ABHA Verified ✓", ChipType.ABHA)
                } else {
                    StatusChip("Not Linked", ChipType.UNVERIFIED_UNPAID)
                }
            }

            // Avatar + Name + Phone Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Circular gradient avatar (cycling indices)
                PatientAvatar(
                    initials = patient.initials,
                    gradientIndex = patient.fullName.length,
                    size = 40.dp
                )
                
                Column {
                    Text(
                        text = patient.fullName,
                        color = Color(0xFF0F172A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = patient.phone,
                        color = Color(0xFF475569),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            // Bottom Visit details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (patient.visitType.contains("Visit", ignoreCase = true)) "GENERAL CONSULTATION" else patient.visitType.uppercase(),
                    color = Color(0xFF00A693),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                // Paid status indicator
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (patient.isPaid) Color(0xFF2E7D32) else Color(0xFFE53935))
                )
            }
        }
    }
}

@Composable
fun PatientListItem(
    patient: Patient,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                PatientAvatar(
                    initials = patient.initials,
                    gradientIndex = patient.fullName.length,
                    size = 44.dp
                )
                
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = patient.fullName,
                            color = Color(0xFF0F172A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "(${patient.age}y / ${patient.gender.take(1)})",
                            color = Color(0xFF475569),
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "${patient.tokenNumber} • ${patient.phone}",
                        color = Color(0xFF475569),
                        fontSize = 12.sp
                    )
                }
            }

            // Chips status on right
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(
                    text = if (patient.visitType.contains("Visit", ignoreCase = true)) "General Consultation" else patient.visitType,
                    type = if (patient.visitType == "Emergency") ChipType.UNVERIFIED_UNPAID else ChipType.ABHA
                )
                if (patient.isAbhaLinked) {
                    StatusChip("ABHA Verified", ChipType.ABHA)
                } else {
                    StatusChip("Not Linked", ChipType.UNVERIFIED_UNPAID)
                }
                StatusChip(
                    text = if (patient.isPaid) "Paid" else "Unpaid",
                    type = if (patient.isPaid) ChipType.VERIFIED_PAID else ChipType.UNVERIFIED_UNPAID,
                    modifier = Modifier.clickable { viewModel.openCheckoutFor(patient) }
                )
            }
        }
    }
}

@Composable
fun PatientTableView(
    filterList: List<Patient>,
    onSelect: (Patient) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF4F6FB))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TableHeaderText("Token NO", width = 80.dp)
                TableHeaderText("Visit Type", width = 110.dp)
                TableHeaderText("Patient Name", width = 140.dp)
                TableHeaderText("Mobile Number", width = 110.dp)
                TableHeaderText("ABHA Verification status", width = 160.dp)
                TableHeaderText("Payment Status", width = 110.dp)
            }

            Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)

            // Dynamic Rows
            filterList.forEach { patient ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(patient) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(patient.tokenNumber, fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 13.sp, modifier = Modifier.width(80.dp))
                    Text(if (patient.visitType.contains("Visit", ignoreCase = true)) "GENERAL CONSULTATION" else patient.visitType.uppercase(), color = Color(0xFF00A693), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, modifier = Modifier.width(110.dp))
                    Text(patient.fullName, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 13.sp, modifier = Modifier.width(140.dp))
                    Text(patient.phone, color = Color(0xFF475569), fontSize = 13.sp, modifier = Modifier.width(110.dp))
                    Box(modifier = Modifier.width(160.dp)) {
                        StatusChip(
                            text = if (patient.isAbhaLinked) "ABHA Verified ✓" else "Not Linked",
                            type = if (patient.isAbhaLinked) ChipType.ABHA else ChipType.UNVERIFIED_UNPAID
                        )
                    }
                    StatusChip(
                        text = if (patient.isPaid) "Paid" else "Unpaid",
                        type = if (patient.isPaid) ChipType.VERIFIED_PAID else ChipType.UNVERIFIED_UNPAID,
                        modifier = Modifier.width(110.dp).clickable { viewModel.openCheckoutFor(patient) }
                    )
                }
                Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)
            }
        }
    }
}

@Composable
fun TableHeaderText(text: String, width: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        color = Color(0xFF475569),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif,
        modifier = Modifier.width(width)
    )
}

// --- SCREEN 4 detail bottom sheet body ---
@Composable
fun PatientDetailModalSheet(
    patient: Patient,
    onClose: () -> Unit,
    onMarkDelayed: () -> Unit,
    onMarkSeen: () -> Unit,
    onOpenEhr: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Prevent background clicks inside sheet
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = false) {}
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(bottom = 24.dp)
    ) {
        // Handle handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
                .size(width = 32.dp, height = 4.dp)
                .background(Color(0xFFE2E8F0), RoundedCornerShape(2.dp))
        )

        // Header Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = listOf(PrimaryBlue, PrimaryMidBlue)))
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Patient Details", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Full consultation record stream", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Body Elements
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Patient Header profile summary block
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PatientAvatar(initials = patient.initials, gradientIndex = 3, size = 64.dp)
                Column {
                    Text(patient.fullName, color = Color(0xFF0F172A), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
                    Text(patient.phone, color = Color(0xFF475569), fontSize = 14.sp)
                    Text("System token: ${patient.tokenNumber}", color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 2x2 grid stats details
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailKeyPairItem("VISIT TYPE", patient.visitType, modifier = Modifier.weight(1f))
                    DetailKeyPairItem("ABHA STATUS", if (patient.isAbhaLinked) "LINKED (${patient.abhaAddress})" else "NOT LINKED", modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailKeyPairItem(
                        label = "PAYMENT FEE",
                        value = if (patient.isPaid) "PAID (RECEIPT ✓)" else "UNPAID",
                        modifier = Modifier.weight(1f).clickable { viewModel.openCheckoutFor(patient) }
                    )
                    DetailKeyPairItem("AGE / GENDER", "${patient.age} Yrs / ${patient.gender}", modifier = Modifier.weight(1f))
                }
            }

            // Prescription textarea static/text placeholder
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CONSULTATION SYMPTOMS / CLINICAL NOTES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(Color(0xFFF4F6FB), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = patient.complaint.ifBlank { "Write diagnosis, prescriptions, or laboratory diagnostic records details." },
                        color = if (patient.complaint.isBlank()) Color(0xFF94A3B8) else Color(0xFF0F172A),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }

            // Action Buttons row wrapping
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WelldoneDangerButton("⏳ Mark Delayed", onClick = onMarkDelayed, modifier = Modifier.weight(1f))
                    WelldoneSecondaryButton("Close", onClick = onClose, modifier = Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WelldonePrimaryButton("📂 Open Profile & EHR", onClick = onOpenEhr, modifier = Modifier.weight(1.5f))
                    WelldonePrimaryButton("✓ Mark as Seen", onClick = onMarkSeen, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun DetailKeyPairItem(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFFF4F6FB), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Text(value, color = Color(0xFF0F172A), fontSize = 13.sp, fontWeight = FontWeight.Bold, overflow = TextOverflow.Ellipsis, maxLines = 1)
        }
    }
}

// --- SCREEN 5 add patient bottom sheet body ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPatientModalSheet(
    onClose: () -> Unit,
    onRegister: (first: String, last: String, phone: String, age: Int, gender: String, type: String, comp: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Male") }
    var selectedVisitType by remember { mutableStateOf("New Visit") }
    var complaintText by remember { mutableStateOf("") }

    var genderExpanded by remember { mutableStateOf(false) }
    var visitTypeExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = false) {}
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(bottom = 24.dp)
            .heightIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Handle handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
                .size(width = 32.dp, height = 4.dp)
                .background(Color(0xFFE2E8F0), RoundedCornerShape(2.dp))
        )

        // Header Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = listOf(PrimaryBlue, PrimaryMidBlue)))
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Add New Patient", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Register diagnostic patient profile metadata to live queue", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Form fields
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // First Name + Last Name Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("FIRST NAME *", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        singleLine = true,
                        shape = RoundedCornerShape(9.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFF4F6FB),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedBorderColor = PrimaryBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("LAST NAME *", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        singleLine = true,
                        shape = RoundedCornerShape(9.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFF4F6FB),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedBorderColor = PrimaryBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Phone Number
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PHONE NUMBER *", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    singleLine = true,
                    shape = RoundedCornerShape(9.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF4F6FB),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedBorderColor = PrimaryBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Age
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("AGE *", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    singleLine = true,
                    shape = RoundedCornerShape(9.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF4F6FB),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedBorderColor = PrimaryBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Gender Dropdown + Visit Type Dropdown Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gender Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("GENDER", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(
                            expanded = genderExpanded,
                            onExpandedChange = { genderExpanded = !genderExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedGender,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                                shape = RoundedCornerShape(9.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color(0xFFF4F6FB),
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedBorderColor = PrimaryBlue
                                ),
                                modifier = Modifier.menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = genderExpanded,
                                onDismissRequest = { genderExpanded = false }
                            ) {
                                listOf("Male", "Female", "Other").forEach { gender ->
                                    DropdownMenuItem(
                                        text = { Text(gender) },
                                        onClick = {
                                            selectedGender = gender
                                            genderExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Visit Type Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("VISIT TYPE", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(
                            expanded = visitTypeExpanded,
                            onExpandedChange = { visitTypeExpanded = !visitTypeExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedVisitType,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = visitTypeExpanded) },
                                shape = RoundedCornerShape(9.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color(0xFFF4F6FB),
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedBorderColor = PrimaryBlue
                                ),
                                modifier = Modifier.menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = visitTypeExpanded,
                                onDismissRequest = { visitTypeExpanded = false }
                            ) {
                                listOf("New Visit", "Follow Up", "Emergency").forEach { vtype ->
                                    DropdownMenuItem(
                                        text = { Text(vtype) },
                                        onClick = {
                                            selectedVisitType = vtype
                                            visitTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Complaint
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("COMPLAINT / CLINICAL DIAGNOSIS", color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = complaintText,
                    onValueChange = { complaintText = it },
                    shape = RoundedCornerShape(9.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF4F6FB),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedBorderColor = PrimaryBlue
                    ),
                    modifier = Modifier.fillMaxWidth().height(80.dp)
                )
            }

            // FooterButtons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WelldoneSecondaryButton(
                    text = "Cancel",
                    onClick = onClose,
                    modifier = Modifier.weight(1f)
                )
                
                val enabled = firstName.isNotBlank() && lastName.isNotBlank() && phone.isNotBlank() && ageStr.isNotBlank()
                WelldoneTealActionButton(
                    text = "Register Patient →",
                    onClick = {
                        val ageVal = ageStr.toIntOrNull() ?: 30
                        onRegister(firstName, lastName, phone, ageVal, selectedGender, selectedVisitType, complaintText)
                    },
                    modifier = Modifier.weight(1.5f),
                    icon = "✓"
                )
            }
        }
    }
}
