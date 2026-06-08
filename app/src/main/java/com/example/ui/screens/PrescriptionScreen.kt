package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Patient
import com.example.ui.DoctorViewModel
import com.example.ui.theme.*
import java.util.UUID

data class MedicationRow(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val instruction: String,
    val days: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionScreen(
    patientId: String,
    viewModel: DoctorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val patients by viewModel.patients.collectAsState()
    
    // Find patient
    val patient = remember(patients, patientId) {
        patients.firstOrNull { it.id == patientId } ?: Patient(
            firstName = "Aarav", lastName = "Mehta", phone = "+91 98765 43210",
            age = 42, gender = "Male", visitType = "New Visit", tokenNumber = "TOKEN-12"
        )
    }

    // Toggle Modes & Modals
    var printPreviewMode by remember { mutableStateOf(false) }
    var showEmrPreview by remember { mutableStateOf(false) }
    var showUploadEhr by remember { mutableStateOf(false) }

    // Prescription Field States
    var referredBy by remember { mutableStateOf("Self") }
    var heightInput by remember { mutableStateOf("175 cm") }
    var weightInput by remember { mutableStateOf(patient.vitalsWeight) }
    var pulseInput by remember { mutableStateOf((patient.pulseSpeed.lastOrNull() ?: 72).toString()) }
    var bpInput by remember { mutableStateOf("${patient.bpSystolic.lastOrNull() ?: 120}/${patient.bpDiastolic.lastOrNull() ?: 80}") }
    var tempInput by remember { mutableStateOf("98.6") }
    var spo2Input by remember { mutableStateOf("98") }
    var bmiInput by remember { mutableStateOf("22.8") }

    var symptomsInput by remember { mutableStateOf("Severe throat congestion, difficulty swallowing fluids, dry cough at night.") }
    var diagnosisInput by remember { mutableStateOf("Acute Pharyngitis & Tonsillar Congestion") }
    var summaryInput by remember { mutableStateOf("Take medications regularly after food. Drink plenty of lukewarm fluids. Avoid carbonated drinks.") }

    // Interactive drug list
    var medications by remember {
        mutableStateOf(
            listOf(
                MedicationRow(name = "Tab Paracetamol 650mg", instruction = "1 - 0 - 1 (After Food)", days = "5 Days"),
                MedicationRow(name = "Cap Omeprazole 20mg", instruction = "1 - 0 - 0 (Before Food)", days = "10 Days"),
                MedicationRow(name = "Syp Alex Cough Formula", instruction = "0 - 1 - 1 (Oral / Post Meals)", days = "5 Days")
            )
        )
    }

    // Drug Row temp edit inputs
    var newDrugName by remember { mutableStateOf("") }
    var newDrugInstruction by remember { mutableStateOf("1 - 0 - 1") }
    var newDrugDays by remember { mutableStateOf("5 Days") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
    ) {
        // App Bar Nav header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF475569))
                    }
                    Column {
                        Text(
                            text = "Prescription Editor & A4 Print Preview",
                            color = Color(0xFF0F172A),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = if (printPreviewMode) "Clean printable template layout view" else "Editing consult records for ${patient.fullName}",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                // Action controls group (Toggle view / EMR modals / Save)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // EMR Preview Button
                    OutlinedButton(
                        onClick = { showEmrPreview = true },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("EMR Preview", fontSize = 11.sp, color = Color(0xFF475569))
                    }

                    // EMR Upload Button
                    OutlinedButton(
                        onClick = { showUploadEhr = true },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Upload EHR", fontSize = 11.sp, color = Color(0xFF475569))
                    }

                    // Print Preview Mode Toggle Button
                    Button(
                        onClick = { printPreviewMode = !printPreviewMode },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (printPreviewMode) Color(0xFF00A693) else PrimaryBlue
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = if (printPreviewMode) Icons.Default.Edit else Icons.Default.Print,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (printPreviewMode) "Edit Sheet" else "A4 Preview", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        // Main Body scroll area
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // A4-styled print preview layout card
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 1. Bilingual Clinic Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "कृष्णा क्लीनिक और मेडिकल लैब्स",
                                color = PrimaryBlue,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "KRISHANA CLINIC & MEDICAL LABS",
                                color = PrimaryBlue,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "Block-G, DLF City Phase-3, Gurgaon, Haryana 122002  |  Ph: +91 93214-92182",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                            Text(
                                text = "Regd No: DLF-3-2026/0049  •  24x7 Digital Pharmacy Counter",
                                color = Color(0xFF94A3B8),
                                fontSize = 9.sp
                            )
                        }

                        // Logo emblem
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEEF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💊", fontSize = 24.sp)
                        }
                    }

                    Divider(color = Color(0xFF00A693), thickness = 2.dp)

                    // 2. Doctor details & referred by row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text("Dr. Rakesh Nandre", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text("MBBS, MD (Internal Medicine)", fontSize = 11.sp, color = Color(0xFF475569))
                            Text("Reg No: MCI-82938/HR", fontSize = 10.sp, color = Color(0xFF64748B))
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Referred By:", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            if (printPreviewMode) {
                                Text(referredBy, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            } else {
                                OutlinedTextField(
                                    value = referredBy,
                                    onValueChange = { referredBy = it },
                                    singleLine = true,
                                    textStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.width(130.dp).height(38.dp)
                                )
                            }
                        }
                    }

                    Divider(color = Color(0xFFF1F5F9))

                    // 3. Patient Info row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PATIENT: ${patient.fullName.uppercase()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "AGE/GENDER: ${patient.age} Yrs / ${patient.gender.uppercase()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = "DATE: 08 June 2026",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    // 4. Vitals Banner Strip (Weight, Height, BP, Pulse, Temp, SPO2, BMI)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VitalStripItem("WEIGHT", weightInput, printPreviewMode) { weightInput = it }
                        VitalStripItem("HEIGHT", heightInput, printPreviewMode) { heightInput = it }
                        VitalStripItem("BP (sys/dia)", bpInput, printPreviewMode) { bpInput = it }
                        VitalStripItem("PULSE", pulseInput, printPreviewMode) { pulseInput = it }
                        VitalStripItem("TEMP", tempInput, printPreviewMode) { tempInput = it }
                        VitalStripItem("SPO2", spo2Input, printPreviewMode) { spo2Input = it }
                        VitalStripItem("BMI", bmiInput, printPreviewMode) { bmiInput = it }
                    }

                    // 5. Clinical details columns (Symptoms, Diagnosis, Summary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left Column: Symptoms & Diagnosis
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("SYMPTOMS / COMPLAINTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            if (printPreviewMode) {
                                Text(symptomsInput, fontSize = 11.sp, color = Color(0xFF334155))
                            } else {
                                OutlinedTextField(
                                    value = symptomsInput,
                                    onValueChange = { symptomsInput = it },
                                    modifier = Modifier.fillMaxWidth().height(80.dp),
                                    textStyle = TextStyle(fontSize = 11.sp)
                                )
                            }

                            Text("DIAGNOSIS SUMMARY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            if (printPreviewMode) {
                                Text(diagnosisInput, fontSize = 11.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                            } else {
                                OutlinedTextField(
                                    value = diagnosisInput,
                                    onValueChange = { diagnosisInput = it },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    textStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Right Column: General Advice Summary
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("CLINICAL ADVICE & INSTRUCTIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            if (printPreviewMode) {
                                Text(summaryInput, fontSize = 11.sp, color = Color(0xFF334155))
                            } else {
                                OutlinedTextField(
                                    value = summaryInput,
                                    onValueChange = { summaryInput = it },
                                    modifier = Modifier.fillMaxWidth().height(146.dp),
                                    textStyle = TextStyle(fontSize = 11.sp)
                                )
                            }
                        }
                    }

                    // 6. Medication Table (Rx)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PRESCRIBED MEDICATION SCHEDULE (Rx)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, letterSpacing = 0.5.sp)
                        
                        // Table Layout Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        ) {
                            Column {
                                // Table Headers
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFEEF2FF))
                                        .padding(vertical = 8.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("No.", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), modifier = Modifier.width(30.dp))
                                    Text("Drug / Medicine Name", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), modifier = Modifier.weight(2f))
                                    Text("Instruction Frequency", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), modifier = Modifier.weight(1.5f))
                                    Text("Duration", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), modifier = Modifier.weight(1f))
                                    if (!printPreviewMode) {
                                        Spacer(modifier = Modifier.width(28.dp))
                                    }
                                }
                                Divider(color = Color(0xFFE2E8F0))

                                // Table Rows list
                                medications.forEachIndexed { index, med ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${index + 1}.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), modifier = Modifier.width(30.dp))
                                        Text(med.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), modifier = Modifier.weight(2f))
                                        Text(med.instruction, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF475569), modifier = Modifier.weight(1.5f))
                                        Text(med.days, fontSize = 11.sp, color = Color(0xFF475569), modifier = Modifier.weight(1f))
                                        if (!printPreviewMode) {
                                            IconButton(
                                                onClick = { medications = medications.filter { it.id != med.id } },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE53935), modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                    Divider(color = Color(0xFFF1F5F9))
                                }

                                // Inline edit Add Row
                                if (!printPreviewMode) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFFAF9F6))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = newDrugName,
                                            onValueChange = { newDrugName = it },
                                            placeholder = { Text("Tab Paracetamol", fontSize = 10.sp) },
                                            singleLine = true,
                                            textStyle = TextStyle(fontSize = 11.sp),
                                            modifier = Modifier.weight(2f).height(44.dp)
                                        )
                                        OutlinedTextField(
                                            value = newDrugInstruction,
                                            onValueChange = { newDrugInstruction = it },
                                            placeholder = { Text("1-0-1 (After Food)", fontSize = 10.sp) },
                                            singleLine = true,
                                            textStyle = TextStyle(fontSize = 11.sp),
                                            modifier = Modifier.weight(1.5f).height(44.dp)
                                        )
                                        OutlinedTextField(
                                            value = newDrugDays,
                                            onValueChange = { newDrugDays = it },
                                            placeholder = { Text("5 Days", fontSize = 10.sp) },
                                            singleLine = true,
                                            textStyle = TextStyle(fontSize = 11.sp),
                                            modifier = Modifier.weight(1f).height(44.dp)
                                        )
                                        IconButton(
                                            onClick = {
                                                if (newDrugName.isNotBlank()) {
                                                    medications = medications + MedicationRow(name = newDrugName, instruction = newDrugInstruction, days = newDrugDays)
                                                    newDrugName = ""
                                                }
                                            },
                                            modifier = Modifier.size(32.dp).background(Color(0xFFE8F5E9), CircleShape)
                                        ) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 7. Footer QR Code scan & signature line
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // QR Code ABDM Verification block
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFF64748B))
                                    .padding(3.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val segments = 8
                                    val step = size.width / segments
                                    for (x in 0 until segments) {
                                        for (y in 0 until segments) {
                                            if ((x + y) % 2 != 0 && (x < 3 && y < 3 || x > 4 && y < 3 || x < 3 && y > 4)) {
                                                drawRect(
                                                    color = Color.Black,
                                                    topLeft = Offset(x * step, y * step),
                                                    size = androidx.compose.ui.geometry.Size(step, step)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Column {
                                Text("ABDM QR Code", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text("Scan to fetch digitally synced\nclinical EHR record streams.", fontSize = 8.sp, color = Color(0xFF64748B), lineHeight = 10.sp)
                            }
                        }

                        // Doctor Cursive Signature
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Dr. Rakesh Nandre",
                                fontFamily = FontFamily.Cursive,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Box(modifier = Modifier.width(130.dp).height(1.dp).background(Color(0xFFE2E8F0)))
                            Text("Authorised Signature", fontSize = 9.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    // ABDM tag line disclaimer
                    Text(
                        text = "Powered by Welldone Health Clinics. Syncing clinical streams via NDHM/ABDM secure pathways.",
                        color = Color(0xFF94A3B8),
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
            }

            // Right column sidebar action sheet (Print/Share/Save details)
            if (!printPreviewMode) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .padding(start = 16.dp)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Quick Consult Panel",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            
                            Text(
                                text = "Verify and add custom clinical drugs using the interactive Rx A4 form builder. Hit A4 Preview to toggle printable sheet view.",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 15.sp
                            )

                            Divider(color = Color(0xFFF1F5F9))

                            Text("QUICK INSTRUCTIONS TIPS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            Text("• Click delete bin icon to remove drug row\n• Fill inline bottom drug row and tap green plus to add\n• Toggle A4 Preview to hide edit inputs", fontSize = 11.sp, color = Color(0xFF475569), lineHeight = 16.sp)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Dispatch action
                            Button(
                                onClick = {
                                    // Compile medications into prescription text format
                                    val compiledText = medications.mapIndexed { idx, med ->
                                        "${idx + 1}. ${med.name} — ${med.instruction} (${med.days})"
                                    }.joinToString("\n")
                                    viewModel.saveActivePrescription(patient.id, compiledText)
                                    viewModel.showToast("Prescription dispatched successfully!", isSuccess = true)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A693)),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("Dispatch Prescription", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Print action
                            OutlinedButton(
                                onClick = {
                                    viewModel.showToast("Readying document template print stream...", isSuccess = true)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth().height(40.dp)
                            ) {
                                Text("Print / Download Rx", color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                            }

                            // Mark Seen
                            Button(
                                onClick = {
                                    viewModel.markPatientAsSeen(patient.id)
                                    onNavigateBack()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Text("Complete Consultation", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // --- 1. EMR RECORD PREVIEW MODAL ---
    if (showEmrPreview) {
        Dialog(onDismissRequest = { showEmrPreview = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(8.dp)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("EMR Diagnostic Record Viewer", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                            Text("Mocking PDF Viewer: Lab_Report_Jan2026.pdf", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                        IconButton(onClick = { showEmrPreview = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                        }
                    }

                    // Mock PDF Paper Sheet
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFAF9F6))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("FORTIS CLINICAL DIAGNOSTICS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text("Date: 15 Jan 2026", fontSize = 9.sp, color = Color(0xFF64748B))
                            }
                            Divider(color = Color(0xFFE2E8F0))
                            Text("INVESTIGATION: Complete Blood Count (CBC)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Lab results
                            listOf(
                                Triple("Haemoglobin (Hb)", "14.2 g/dL", "Normal (13.0 - 17.0)"),
                                Triple("Total WBC Count", "6.4 x1000/uL", "Normal (4.0 - 11.0)"),
                                Triple("Platelet Count", "250 x1000/uL", "Normal (150 - 450)"),
                                Triple("Red Blood Cells (RBC)", "4.8 million/uL", "Normal (4.5 - 5.9)")
                            ).forEach { (param, value, ref) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(param, fontSize = 11.sp, color = Color(0xFF475569))
                                    Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    Text(ref, fontSize = 9.sp, color = Color(0xFF2E7D32))
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Interpretation: Hemogram values are normal. Platelet aggregation is adequate.", fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }

                    // Zoom / Download Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = { viewModel.showToast("Zoom Out", isSuccess = true) }, modifier = Modifier.size(32.dp).background(Color(0xFFF1F5F9), CircleShape)) {
                                Icon(imageVector = Icons.Default.ZoomOut, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { viewModel.showToast("Zoom In", isSuccess = true) }, modifier = Modifier.size(32.dp).background(Color(0xFFF1F5F9), CircleShape)) {
                                Icon(imageVector = Icons.Default.ZoomIn, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(16.dp))
                            }
                        }

                        Button(
                            onClick = { showEmrPreview = false },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Done", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // --- 2. UPLOAD EHR RECORD MODAL ---
    if (showUploadEhr) {
        var docNameInput by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf("Report") } // "Report", "Prescription", "Scan", "Other"
        var mockUploading by remember { mutableStateOf(false) }
        var mockProgress by remember { mutableStateOf(0f) }

        Dialog(onDismissRequest = { showUploadEhr = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(8.dp)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Upload EHR Digitised Records", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                        IconButton(onClick = { showUploadEhr = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                        }
                    }

                    // Drag Drop Zone
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(Color(0xFFEEF2FF), RoundedCornerShape(10.dp))
                            .border(1.5.dp, PrimaryMidBlue, RoundedCornerShape(10.dp))
                            .clickable {
                                docNameInput = "Diagnostic_Imaging_Chest.png"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("☁️", fontSize = 24.sp)
                            Text("Tap to simulate file selection", color = PrimaryMidBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("PDF or image up to 10MB", color = Color(0xFF64748B), fontSize = 10.sp)
                        }
                    }

                    // File metadata edits
                    OutlinedTextField(
                        value = docNameInput,
                        onValueChange = { docNameInput = it },
                        label = { Text("EHR Document File Name") },
                        placeholder = { Text("e.g. Lab_Report_CBC.pdf") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category switcher chips
                    Text("Select Records Category", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Report", "Prescription", "Scan", "Other").forEach { category ->
                            val active = selectedCategory == category
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) Color(0xFFEEF2FF) else Color(0xFFF1F5F9))
                                    .border(1.dp, if (active) PrimaryBlue else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(category, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) PrimaryBlue else Color(0xFF64748B))
                            }
                        }
                    }

                    // Upload progress indicator
                    if (mockUploading) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(progress = mockProgress, modifier = Modifier.fillMaxWidth(), color = PrimaryBlue)
                            Text("Uploading file stream: ${(mockProgress * 100).toInt()}%", fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }

                    // Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showUploadEhr = false }) {
                            Text("Cancel", color = Color(0xFF64748B))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (docNameInput.isNotBlank()) {
                                    mockUploading = true
                                    viewModel.performSimulatedUpload(docNameInput, if (docNameInput.endsWith(".pdf")) "pdf" else "image", patient.id)
                                    showUploadEhr = false
                                } else {
                                    viewModel.showToast("Please tap the cloud box to select a mock file.", isSuccess = false)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Upload", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VitalStripItem(
    label: String,
    value: String,
    printPreviewMode: Boolean,
    onValueChange: (String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
        if (printPreviewMode) {
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
        } else {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A), textAlign = TextAlign.Center),
                modifier = Modifier
                    .width(46.dp)
                    .background(Color.White, RoundedCornerShape(4.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(4.dp))
                    .padding(vertical = 2.dp)
            )
        }
    }
}
