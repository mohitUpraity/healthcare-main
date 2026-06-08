package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.DoctorViewModel
import com.example.ui.theme.*

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PatientEhrScreen(
    patientId: String,
    viewModel: DoctorViewModel,
    onNavigateBack: () -> Unit,
    onOpenTrends: () -> Unit,
    onWritePrescription: (Patient) -> Unit,
    modifier: Modifier = Modifier
) {
    val patients by viewModel.patients.collectAsState()
    val uploadProgress by viewModel.uploadProgress.collectAsState()
    
    // Find the current active Patient state
    val patient = remember(patients, patientId) {
        patients.firstOrNull { it.id == patientId } ?: Patient(
            firstName = "Aarav", lastName = "Mehta", phone = "+91 98765 43210",
            age = 42, gender = "Male", visitType = "New Visit", tokenNumber = "TOKEN-12"
        )
    }

    // List of custom simulated cases added dynamically
    var caseStudies by remember {
        mutableStateOf(
            listOf(
                "Chronic Gastritis Management Study" to "12 May 2026",
                "Acute Streptococcal Pharyngitis Stream" to "03 Feb 2026"
            )
        )
    }

    // Custom layout customizer presets and ABHA gateway sync loader states
    var activeLayoutPreset by remember { mutableStateOf("Auto") } // "Auto", "Tiled", "Spotlight", "Side Bar"
    var showAdjustViewModal by remember { mutableStateOf(false) }
    var abhaSyncing by remember { mutableStateOf(false) }
    var abhaSynced by remember { mutableStateOf(patient.isAbhaLinked) }
    val scope = rememberCoroutineScope()

    // Dialog layout presets selector modal
    if (showAdjustViewModal) {
        AlertDialog(
            onDismissRequest = { showAdjustViewModal = false },
            title = { Text("Adjust View Dashboard Preset", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select a preset layout to customize this patient profile page.", fontSize = 12.sp, color = Color(0xFF475569))
                    listOf("Auto (Dynamic)", "Tiled", "Spotlight", "Side Bar").forEach { preset ->
                        val active = (activeLayoutPreset == preset.substringBefore(" (")) || (activeLayoutPreset == preset)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeLayoutPreset = if (preset.contains(" ")) preset.substringBefore(" ") else preset
                                    showAdjustViewModal = false
                                    viewModel.showToast("Layout preset set to: $activeLayoutPreset", isSuccess = true)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = active,
                                onClick = {
                                    activeLayoutPreset = if (preset.contains(" ")) preset.substringBefore(" ") else preset
                                    showAdjustViewModal = false
                                    viewModel.showToast("Layout preset set to: $activeLayoutPreset", isSuccess = true)
                                }
                            )
                            Text(preset, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdjustViewModal = false }) {
                    Text("Close", color = PrimaryBlue)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
    ) {
        // App Bar Header Action Row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(38.dp)
                            .border(1.5.dp, Color(0xFFE2E8F0), CircleShape)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = patient.fullName,
                        color = Color(0xFF0F172A),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WelldoneTealActionButton(
                        text = "Vitals Trends",
                        onClick = onOpenTrends,
                        icon = "📊"
                    )
                    IconButton(onClick = { viewModel.showToast("Clinical backup saved.", isSuccess = true) }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu", tint = Color(0xFF94A3B8))
                    }
                }
            }
        }

        // Scrollable Contents
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Patient Identity Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            PatientAvatar(initials = patient.initials, gradientIndex = patient.fullName.length, size = 56.dp)
                            
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = patient.fullName,
                                        color = Color(0xFF0F172A),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Name",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                viewModel.showToast("Patient records edit restricted visually.", isSuccess = false)
                                            }
                                    )
                                }
                                Text(
                                    text = "${patient.gender} | ${patient.age} Yrs",
                                    color = Color(0xFF475569),
                                    fontSize = 14.sp
                                )
                                Text("System ID: ${patient.tokenNumber}", color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Adjust View Action button (Customize layout presets)
                        IconButton(
                            onClick = { showAdjustViewModal = true },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFF4F6FB), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DashboardCustomize,
                                contentDescription = "Adjust View",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Divider(color = Color(0xFFF1F5F9))

                    // Horizontal interactive pill badge row
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Interactive Paid Pill
                        Card(
                            modifier = Modifier.clickable { viewModel.openCheckoutFor(patient) },
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (patient.isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Text(
                                text = if (patient.isPaid) "Paid" else "Unpaid",
                                color = if (patient.isPaid) Color(0xFF2E7D32) else Color(0xFFE53935),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        // Interactive ABHA Pill
                        Card(
                            modifier = Modifier.clickable { viewModel.togglePatientAbhaLinked(patient.id) },
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (patient.isAbhaLinked) Color(0xFFE6F7F5) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Text(
                                text = if (patient.isAbhaLinked) "ABHA Verified ✓" else "Not Linked",
                                color = if (patient.isAbhaLinked) Color(0xFF00A693) else Color(0xFFE53935),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        StatusChip(patient.visitType, ChipType.ABHA)
                    }

                    // Action Button Group (New Case Study & Vaccination Chart)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                caseStudies = listOf("Diagnostic Study ${patient.fullName}" to "Today") + caseStudies
                                viewModel.showToast("Case Study document generated.", isSuccess = true)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text("+ New case study", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.showToast("Vaccination Chart details loaded.", isSuccess = true)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Text("Vaccination Chart", color = Color(0xFF475569), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // DYNAMIC LAYOUT PRESETS RENDERER
            val isTiled = activeLayoutPreset == "Tiled"
            val isSpotlight = activeLayoutPreset == "Spotlight"
            val isSideBar = activeLayoutPreset == "Side Bar"

            if (isTiled || isSideBar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LastRecordWidget(patient)
                        AbhaRecordsWidget(
                            patient = patient,
                            viewModel = viewModel,
                            abhaSyncing = abhaSyncing,
                            onDiscover = {
                                if (patient.isAbhaLinked) {
                                    abhaSyncing = true
                                    scope.launch {
                                        delay(1500)
                                        abhaSyncing = false
                                        abhaSynced = true
                                        viewModel.showToast("Decrypted clinical streams synced from ABDM Gateway!", isSuccess = true)
                                    }
                                } else {
                                    viewModel.showToast("Please tap 'Not Linked' to link a digital account first.", isSuccess = false)
                                }
                            }
                        )
                        CareContextWidget(patient, abhaSynced)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EhrDocumentsWidget(patient, viewModel, uploadProgress)
                        VitalsTrendWidget(onOpenTrends)
                        PrescriptionCardWidget(patient, onWritePrescription)
                    }
                }
            } else {
                // Spotlight puts Vitals Trend at the top!
                if (isSpotlight) {
                    VitalsTrendWidget(onOpenTrends)
                }

                LastRecordWidget(patient)

                AbhaRecordsWidget(
                    patient = patient,
                    viewModel = viewModel,
                    abhaSyncing = abhaSyncing,
                    onDiscover = {
                        if (patient.isAbhaLinked) {
                            abhaSyncing = true
                            scope.launch {
                                delay(1500)
                                abhaSyncing = false
                                abhaSynced = true
                                viewModel.showToast("Decrypted clinical streams synced from ABDM Gateway!", isSuccess = true)
                            }
                        } else {
                            viewModel.showToast("Please tap 'Not Linked' to link a digital account first.", isSuccess = false)
                        }
                    }
                )

                CareContextWidget(patient, abhaSynced)

                EhrDocumentsWidget(patient, viewModel, uploadProgress)

                if (!isSpotlight) {
                    VitalsTrendWidget(onOpenTrends)
                }

                PrescriptionCardWidget(patient, onWritePrescription)
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// --- PROFILE WIDGETS COMPONENTS ---

@Composable
fun LastRecordWidget(patient: Patient, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Check last record", color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Mon, 08 June 2026", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEEF2FF))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Rx Document", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Miniaturized preview layout of prescription
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFAF9F6))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Rx: Tab Paracetamol 650mg — 1-0-1", color = Color(0xFF475569), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("    Cap Omeprazole 20mg — 1-0-0", color = Color(0xFF475569), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Click Profile & Write Rx button to open full print view.", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AbhaRecordsWidget(
    patient: Patient,
    viewModel: DoctorViewModel,
    abhaSyncing: Boolean,
    onDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text("ABHA Health Records", color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Consent-based record sharing - ABDM Gateway", color = Color(0xFF475569), fontSize = 12.sp)
            }

            // address panel row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF4F6FB))
                    .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (patient.isAbhaLinked) Color(0xFF00A693) else Color(0xFFE53935))
                    )
                    Text(
                        text = if (patient.isAbhaLinked) patient.abhaAddress else "unlinked_profile@abha",
                        color = Color(0xFF0F172A),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                StatusChip(
                    text = if (patient.isAbhaLinked) "Linked" else "Unlinked",
                    type = if (patient.isAbhaLinked) ChipType.ABHA else ChipType.UNVERIFIED_UNPAID
                )
            }

            // Discover Records button
            Button(
                onClick = onDiscover,
                enabled = !abhaSyncing,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                if (abhaSyncing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Discover Records", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CareContextWidget(patient: Patient, isSynced: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("CARE CONTEXT RECORDS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)

            if (!patient.isAbhaLinked || !isSynced) {
                // Empty state with folder icon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .dashedBorder(Color(0xFFE2E8F0), 1.5.dp)
                        .background(Color(0xFFF4F6FB), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("📁", fontSize = 32.sp)
                        Text("No Care Context Yet Click Discover Records...", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            } else {
                // Synced lists
                listOf(
                    Triple("Govt Dental General Consult, New Delhi", "Diagnosis: Gingivitis Prophylaxis", "12 Mar 2026"),
                    Triple("Fortis Max Lab Diagnostics", "CBC blood report, Haemoglobin check", "19 Jan 2026")
                ).forEach { (title, sub, date) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = title, color = Color(0xFF0F172A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = date, color = Color(0xFF00A693), fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = sub, color = Color(0xFF475569), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EhrDocumentsWidget(
    patient: Patient,
    viewModel: DoctorViewModel,
    uploadProgress: Float?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("EHR Diagnostic Digital Documents", color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { viewModel.performSimulatedUpload("XRay_Spine.pdf", "pdf", patient.id) }) {
                    Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "Quick Upload", tint = PrimaryBlue)
                }
            }

            // Drag drop dashed zone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .dashedBorder(PrimaryMidBlue, 2.dp)
                    .background(Color(0xFFEEF2FF), RoundedCornerShape(10.dp))
                    .clickable {
                        viewModel.performSimulatedUpload("Lab_BloodScreening.pdf", "pdf", patient.id)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("☁️", fontSize = 28.sp)
                    Text("Click or drag files to upload", color = PrimaryMidBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Support PDF, JPEG files up to 10MB", color = Color(0xFF475569), fontSize = 10.sp)
                }

                uploadProgress?.let { prog ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.White)
                            .align(Alignment.BottomCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(prog)
                                .fillMaxHeight()
                                .background(PrimaryBlue)
                        )
                    }
                }
            }

            // Documents listings
            patient.documents.forEach { doc ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val iconBg = if (doc.type == "pdf") Color(0xFFFFEBEE) else Color(0xFFEEF2FF)
                            val iconCol = if (doc.type == "pdf") Color(0xFFE53935) else PrimaryBlue

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (doc.type == "pdf") Icons.Default.Description else Icons.Default.Image,
                                    contentDescription = doc.type,
                                    tint = iconCol,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Column {
                                Text(text = doc.name, color = Color(0xFF0F172A), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(text = "${doc.size} • Uploaded ${doc.dateAdded}", color = Color(0xFF475569), fontSize = 11.sp)
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteSimulatedDocument(patient.id, doc.id) },
                            modifier = Modifier.size(24.dp).background(Color(0xFFFFEBEE), CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE53935), modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VitalsTrendWidget(onOpenTrends: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenTrends),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Patient Health Trends", color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ArrowForward, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
            }
            Text("Click here to view vitals historical data line charts, blood glucose parameters, and CBC values.", color = Color(0xFF475569), fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
fun PrescriptionCardWidget(
    patient: Patient,
    onWritePrescription: (Patient) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Prescription & Consult", color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Active consultation sheet", color = Color(0xFF475569), fontSize = 12.sp)
                }
                Text("08 Jun 2026", color = Color(0xFF94A3B8), fontSize = 12.sp)
            }

            WelldonePrimaryButton(
                text = "Write Active Rx & Consult",
                onClick = { onWritePrescription(patient) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// Custom modifier helper to draw beautiful dashed borders on card items.
fun Modifier.dashedBorder(color: Color, strokeWidth: Dp, strokeLength: Dp = 6.dp, gapLength: Dp = 4.dp): Modifier = this.drawBehind {
    val strokeWidthPx = strokeWidth.toPx()
    val strokeLengthPx = strokeLength.toPx()
    val gapLengthPx = gapLength.toPx()
    
    drawRoundRect(
        color = color,
        style = Stroke(
            width = strokeWidthPx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(strokeLengthPx, gapLengthPx), 0f)
        ),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx(), 10.dp.toPx())
    )
}ight(100.dp))
        }
    }
}

// Custom modifier helper to draw beautiful dashed borders on card items.
fun Modifier.dashedBorder(color: Color, strokeWidth: Dp, strokeLength: Dp = 6.dp, gapLength: Dp = 4.dp): Modifier = this.drawBehind {
    val strokeWidthPx = strokeWidth.toPx()
    val strokeLengthPx = strokeLength.toPx()
    val gapLengthPx = gapLength.toPx()
    
    drawRoundRect(
        color = color,
        style = Stroke(
            width = strokeWidthPx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(strokeLengthPx, gapLengthPx), 0f)
        ),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx(), 10.dp.toPx())
    )
}
