package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Patient
import com.example.ui.DoctorViewModel
import com.example.ui.theme.*

@Composable
fun PatientTrendsScreen(
    patientId: String,
    viewModel: DoctorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val patients by viewModel.patients.collectAsState()
    
    // Fallback patient
    val patient = remember(patients, patientId) {
        patients.firstOrNull { it.id == patientId } ?: Patient(
            firstName = "Aarav", lastName = "Mehta", phone = "+91 98765 43210",
            age = 42, gender = "Male", visitType = "New Visit", tokenNumber = "TOKEN-12"
        )
    }

    var activeTab by remember { mutableStateOf("Vitals") } // "Vitals", "Investigations", "Blood Sugar"
    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }
    var selectedLineName by remember { mutableStateOf<String?>(null) }

    var showVitalsEntryModal by remember { mutableStateOf(false) }
    var showVitalsSummaryModal by remember { mutableStateOf(false) }

    val dateCoordinates = listOf("May 01", "May 08", "May 15", "May 22", "May 29", "Jun 06")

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
                horizontalArrangement = Arrangement.spacedBy(16.dp)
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
                        text = "Vitals & Investigations Trends",
                        color = Color(0xFF0F172A),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "Historical charts for ${patient.fullName}",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Trends body card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                    .testTag("trends_panel_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Clinical Health Diagnostics",
                            color = Color(0xFF0F172A),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showVitalsSummaryModal = true },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.History, contentDescription = null, modifier = Modifier.size(14.dp), tint = PrimaryBlue)
                                    Text("Vitals Logs", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                }
                            }

                            IconButton(
                                onClick = { showVitalsEntryModal = true },
                                modifier = Modifier
                                    .size(32.dp)
                                    .border(1.5.dp, Color(0xFFE2E8F0), CircleShape)
                                    .background(Color.White, CircleShape)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Log Data", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Tab selections
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF4F6FB))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Vitals", "Investigations", "Blood Sugar").forEach { tab ->
                            val selected = activeTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .clickable {
                                        activeTab = tab
                                        selectedPointIndex = null
                                        selectedLineName = null
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab,
                                    color = if (selected) PrimaryBlue else Color(0xFF94A3B8),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }

                    // Legend Row
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (activeTab) {
                            "Vitals" -> {
                                LegendItem(dotColor = PrimaryBlue, label = "Systolic BP (mmHg)")
                                LegendItem(dotColor = TealAccent, label = "Diastolic BP (mmHg)")
                                LegendItem(dotColor = RedAccent, label = "Pulse Rate (bpm)")
                            }
                            "Investigations" -> {
                                LegendItem(dotColor = Color(0xFF7B1FA2), label = "Haemoglobin Hb (g/dL)")
                                LegendItem(dotColor = Color(0xFFF57C00), label = "WBC Count (x1000/uL)")
                            }
                            "Blood Sugar" -> {
                                LegendItem(dotColor = TealAccent, label = "Fasting Sugar (mg/dL)")
                                LegendItem(dotColor = PrimaryBlue, label = "Post-Prandial Sugar (mg/dL)")
                            }
                        }
                    }

                    // CANVAS SVG LINE CHART RENDERER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .background(Color.White)
                            .pointerInput(activeTab) {
                                detectTapGestures { offset ->
                                    // Map coordinates to index tap
                                    val cellWidth = size.width / 6f
                                    val index = (offset.x / cellWidth).toInt().coerceIn(0, 5)
                                    selectedPointIndex = index
                                    selectedLineName = when (activeTab) {
                                        "Vitals" -> "BP & Pulse"
                                        "Investigations" -> "CBC Parameters"
                                        else -> "Blood Sugar"
                                    }
                                }
                            }
                    ) {
                        val strokeW = 2.5.dp

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            
                            // Y margin spacing values
                            val topY = 20f
                            val bottomY = h - 40f
                            val activeHeight = bottomY - topY

                            // Grid Lines: top and bottom solid, middle dashed
                            drawLine(
                                color = Color(0xFFF1F5F9),
                                start = Offset(0f, topY),
                                end = Offset(w, topY),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color(0xFFF1F5F9),
                                start = Offset(0f, bottomY),
                                end = Offset(w, bottomY),
                                strokeWidth = 1.dp.toPx()
                            )

                            // Middle dashed lines grid coordinate dividers
                            val segments = 3
                            for (i in 1 until segments) {
                                val currentY = topY + (activeHeight / segments) * i
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = Offset(0f, currentY),
                                    end = Offset(w, currentY),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            }

                            // Dynamic calculations based on selected stream metrics mapping 
                            val stepX = w / 6f

                            when (activeTab) {
                                "Vitals" -> {
                                    // Systolic range 80..180
                                    val sysPoints = patient.bpSystolic
                                    drawTrendLinePath(sysPoints, 80, 180, activeHeight, topY, stepX, PrimaryBlue, strokeW.toPx())

                                    // Diastolic range 50..120
                                    val diaPoints = patient.bpDiastolic
                                    drawTrendLinePath(diaPoints, 50, 120, activeHeight, topY, stepX, TealAccent, strokeW.toPx())

                                    // Pulse range 50..120
                                    val pulsePoints = patient.pulseSpeed
                                    drawTrendLinePath(pulsePoints, 50, 120, activeHeight, topY, stepX, RedAccent, strokeW.toPx())
                                }
                                "Investigations" -> {
                                    // Hemoglobin scale 11.0 to 18.0
                                    val hbPoints = patient.hemoglobin.map { (it * 10).toInt() }
                                    drawTrendLinePath(hbPoints, 110, 180, activeHeight, topY, stepX, Color(0xFF7B1FA2), strokeW.toPx())

                                    // WBC count mapped scale (indexed values)
                                    val wbcPoints = listOf(95, 110, 85, 130, 99, 105)
                                    drawTrendLinePath(wbcPoints, 50, 150, activeHeight, topY, stepX, Color(0xFFF57C00), strokeW.toPx())
                                }
                                "Blood Sugar" -> {
                                    // fasting range 70..150
                                    val fPoints = patient.bloodSugarFasting
                                    drawTrendLinePath(fPoints, 70, 150, activeHeight, topY, stepX, TealAccent, strokeW.toPx(), isDashed = true)

                                    // post range 100..200
                                    val pPoints = patient.bloodSugarPost
                                    drawTrendLinePath(pPoints, 100, 200, activeHeight, topY, stepX, PrimaryBlue, strokeW.toPx(), isDashed = false)
                                }
                            }
                        }

                        // X-axis and Y-axis text labels overlaid
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Left Y scale hints labels
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(start = 4.dp, bottom = 48.dp, top = 20.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                val scaleLabels = when (activeTab) {
                                    "Vitals" -> listOf("180 Max", "130 Mid", "80 Min")
                                    "Investigations" -> listOf("18.0 Hb", "14.0 Hb", "11.0 Hb")
                                    else -> listOf("200 Sugar", "135 Sugar", "70 Sugar")
                                }
                                scaleLabels.forEach { Text(it, color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                            }

                            // Dates bottom line
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 14.dp, start = 12.dp, end = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                dateCoordinates.forEach { date ->
                                    Text(
                                        text = date,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // TOOLTIP CARD OVERLAY IF TAPPED
                    selectedPointIndex?.let { index ->
                        val date = dateCoordinates[index]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                                .clickable { selectedPointIndex = null },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "$selectedLineName Tooltip Detail Stream • $date",
                                    color = Color(0xFF7DFFEE),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                when (activeTab) {
                                    "Vitals" -> {
                                        Text("Systolic BP: ${patient.bpSystolic[index]} mmHg", color = Color.White, fontSize = 13.sp)
                                        Text("Diastolic BP: ${patient.bpDiastolic[index]} mmHg", color = Color.White, fontSize = 13.sp)
                                        Text("Pulse Rate: ${patient.pulseSpeed[index]} bpm", color = Color.White, fontSize = 13.sp)
                                    }
                                    "Investigations" -> {
                                        Text("Haemoglobin Hb: ${patient.hemoglobin[index]} g/dL", color = Color.White, fontSize = 13.sp)
                                        Text("WBC Count: 8.4 x1000/uL", color = Color.White, fontSize = 13.sp)
                                    }
                                    "Blood Sugar" -> {
                                        Text("Fasting Sugar: ${patient.bloodSugarFasting[index]} mg/dL", color = Color.White, fontSize = 13.sp)
                                        Text("Post-Prandial: ${patient.bloodSugarPost[index]} mg/dL", color = Color.White, fontSize = 13.sp)
                                    }
                                }
                                Text("Tap tool box again to close.", color = Color(0xFF94A3B8), fontSize = 9.sp)
                            }
                        }
                    }
                }
            }

            // General Advice Tips Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("💡 Clinical Trend Insights", color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
                    Text(
                        "Patient shows highly synchronized heart rate trends. Systolic BP stays within limits with minor evening spike signals. Fasting glucose fluctuations correlate nicely with recent dietary changes.",
                        color = Color(0xFF475569),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Vitals Entry Form Modal Dialog
        if (showVitalsEntryModal) {
            var weightInput by remember { mutableStateOf("70") }
            var sysInput by remember { mutableStateOf("120") }
            var diaInput by remember { mutableStateOf("80") }
            var pulseInput by remember { mutableStateOf("72") }
            var tempInput by remember { mutableStateOf("98.6") }
            var fastingInput by remember { mutableStateOf("95") }
            var postInput by remember { mutableStateOf("140") }

            val tempVal = tempInput.toDoubleOrNull()
            val isTempAbnormal = tempVal != null && (tempVal > 99.5 || tempVal < 97.0)

            AlertDialog(
                onDismissRequest = { showVitalsEntryModal = false },
                title = { Text("Log New Clinical Vitals", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Enter fresh diagnostic values to plot on patient historical trends.", fontSize = 12.sp, color = Color(0xFF475569))
                        
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = sysInput,
                                onValueChange = { sysInput = it },
                                label = { Text("Systolic BP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = diaInput,
                                onValueChange = { diaInput = it },
                                label = { Text("Diastolic BP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = pulseInput,
                                onValueChange = { pulseInput = it },
                                label = { Text("Pulse Rate (bpm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tempInput,
                                onValueChange = { tempInput = it },
                                label = { Text("Body Temp (°F)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = if (isTempAbnormal) Color(0xFFE53935) else PrimaryBlue,
                                    unfocusedBorderColor = if (isTempAbnormal) Color(0xFFE53935) else Color(0xFFE2E8F0),
                                    focusedLabelColor = if (isTempAbnormal) Color(0xFFE53935) else PrimaryBlue,
                                    unfocusedLabelColor = if (isTempAbnormal) Color(0xFFE53935) else Color(0xFF64748B)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (isTempAbnormal) {
                            Text(
                                text = "Warning: Abnormal body temperature detected!",
                                color = Color(0xFFE53935),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = fastingInput,
                                onValueChange = { fastingInput = it },
                                label = { Text("Fasting Sugar") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = postInput,
                                onValueChange = { postInput = it },
                                label = { Text("Post-Prandial") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val sys = sysInput.toIntOrNull() ?: 120
                            val dia = diaInput.toIntOrNull() ?: 80
                            val pulse = pulseInput.toIntOrNull() ?: 72
                            val fasting = fastingInput.toIntOrNull() ?: 95
                            val post = postInput.toIntOrNull() ?: 140
                            viewModel.addPatientVitals(
                                patientId = patient.id,
                                weight = "$weightInput kg",
                                sys = sys,
                                dia = dia,
                                pulse = pulse,
                                fasting = fasting,
                                post = post
                            )
                            showVitalsEntryModal = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Save Record", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVitalsEntryModal = false }) {
                        Text("Cancel", color = Color(0xFF64748B))
                    }
                }
            )
        }

        // Current Vitals Summary & Logs Modal Dialog
        if (showVitalsSummaryModal) {
            val lastSys = patient.bpSystolic.lastOrNull() ?: 120
            val lastDia = patient.bpDiastolic.lastOrNull() ?: 80
            val lastPulse = patient.pulseSpeed.lastOrNull() ?: 72
            val lastFasting = patient.bloodSugarFasting.lastOrNull() ?: 95
            val lastPost = patient.bloodSugarPost.lastOrNull() ?: 140

            Dialog(onDismissRequest = { showVitalsSummaryModal = false }) {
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
                            Text(
                                text = "Current Vitals Summary",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A)
                            )
                            IconButton(onClick = { showVitalsSummaryModal = false }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                            }
                        }

                        // Grid metrics layout
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VitalsCard(title = "Blood Pressure", value = "$lastSys/$lastDia", unit = "mmHg", badge = "Normal ✓", color = Color(0xFFE8F5E9), textColor = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                                VitalsCard(title = "Pulse Rate", value = "$lastPulse", unit = "bpm", badge = "Steady", color = Color(0xFFE8F5E9), textColor = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VitalsCard(title = "Fasting Sugar", value = "$lastFasting", unit = "mg/dL", badge = "Optimal", color = Color(0xFFE8F5E9), textColor = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                                VitalsCard(title = "Postprandial", value = "$lastPost", unit = "mg/dL", badge = "Controlled", color = Color(0xFFE8F5E9), textColor = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                            }
                        }

                        Divider(color = Color(0xFFF1F5F9))

                        Text("HISTORICAL LOG TABLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)

                        // Table logs
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF8FAFC))
                                        .padding(vertical = 6.dp, horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Entry", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), modifier = Modifier.weight(1f))
                                    Text("BP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), modifier = Modifier.weight(1.2f))
                                    Text("Pulse", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), modifier = Modifier.weight(1.3f))
                                    Text("Fasting/Post", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), modifier = Modifier.weight(2f))
                                }
                                Divider(color = Color(0xFFE2E8F0))

                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    val logSize = patient.bpSystolic.size
                                    items(logSize) { idx ->
                                        val revIdx = logSize - 1 - idx
                                        val sys = patient.bpSystolic.getOrNull(revIdx) ?: 120
                                        val dia = patient.bpDiastolic.getOrNull(revIdx) ?: 80
                                        val pulse = patient.pulseSpeed.getOrNull(revIdx) ?: 72
                                        val fasting = patient.bloodSugarFasting.getOrNull(revIdx) ?: 95
                                        val post = patient.bloodSugarPost.getOrNull(revIdx) ?: 140
                                        
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp, horizontal = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Record #${revIdx + 1}", fontSize = 11.sp, color = Color(0xFF475569), modifier = Modifier.weight(1f))
                                            Text("$sys/$dia", fontSize = 11.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                            Text("$pulse bpm", fontSize = 11.sp, color = Color(0xFF0F172A), modifier = Modifier.weight(1.3f))
                                            Text("$fasting / $post", fontSize = 11.sp, color = Color(0xFF0F172A), modifier = Modifier.weight(2f))
                                        }
                                        Divider(color = Color(0xFFF1F5F9))
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { showVitalsSummaryModal = false },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("Close Summary", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VitalsCard(
    title: String,
    value: String,
    unit: String,
    badge: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Text(unit, fontSize = 10.sp, color = Color(0xFF64748B), modifier = Modifier.padding(bottom = 2.dp))
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(badge, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = textColor)
            }
        }
    }
}

// Extends draw Trend path with standard mathematically calculated points mapping offsets.
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTrendLinePath(
    points: List<Int>,
    minVal: Int,
    maxVal: Int,
    activeHeight: Float,
    topY: Float,
    stepX: Float,
    color: Color,
    strokeWidthPx: Float,
    isDashed: Boolean = false
) {
    if (points.isEmpty()) return
    val rangeVec = maxVal - minVal
    val h = size.height
    val bottomY = h - 40f

    // Slice to the last 6 points to align with the 6 x-axis date coordinates
    val displayPoints = if (points.size > 6) points.takeLast(6) else points

    val calculatedOffsetPoints = displayPoints.mapIndexed { idx, value ->
        val percent = (value - minVal).toFloat() / rangeVec
        val clampedPercent = percent.coerceIn(0f, 1f)
        val y = bottomY - (activeHeight * clampedPercent)
        val x = stepX * idx + (stepX / 2.5f) // centered slightly in column index step
        Offset(x, y)
    }

    // Connect line segments
    val path = Path().apply {
        calculatedOffsetPoints.firstOrNull()?.let { moveTo(it.x, it.y) }
        calculatedOffsetPoints.drop(1).forEach { lineTo(it.x, it.y) }
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidthPx,
            pathEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
        )
    )

    // Draw little white filled circle nodes
    calculatedOffsetPoints.forEach { pt ->
        drawCircle(
            color = color,
            radius = 5.dp.toPx(),
            center = pt
        )
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = pt
        )
    }
}

@Composable
fun LegendItem(dotColor: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(text = label, color = Color(0xFF475569), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
