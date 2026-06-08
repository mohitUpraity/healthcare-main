package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Patient
import com.example.ui.DoctorViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingCheckoutModal(
    patient: Patient,
    onDismiss: () -> Unit,
    onPaymentConfirmed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentStep by remember { mutableStateOf(1) } // 1: Method, 2: Services, 3: Receipt

    // Step 1 States
    var selectedMethod by remember { mutableStateOf("UPI") } // "UPI" or "Cash"

    // Step 2 States
    var selectedPackagePrice by remember { mutableStateOf(200) } // 200, 100, 0, Custom
    var selectedPackageLabel by remember { mutableStateOf("First Consultation") }
    var customPriceText by remember { mutableStateOf("") }
    
    var includeLab by remember { mutableStateOf(false) }
    var includePharmacy by remember { mutableStateOf(false) }
    var includeGst by remember { mutableStateOf(true) }

    // Constants/Costs
    val labCost = 350
    val pharmacyCost = 180
    
    val basePrice = if (selectedPackagePrice == -1) {
        customPriceText.toIntOrNull() ?: 0
    } else {
        selectedPackagePrice
    }

    val subtotal = basePrice + (if (includeLab) labCost else 0) + (if (includePharmacy) pharmacyCost else 0)
    val gstAmount = if (includeGst) (subtotal * 0.18).toInt() else 0
    val grandTotal = subtotal + gstAmount

    // Step 3 States (frozen when moving to Step 3)
    var receiptTxnId by remember { mutableStateOf("") }
    var receiptDate by remember { mutableStateOf("") }
    var finalGrandTotal by remember { mutableStateOf(0) }
    var finalBasePrice by remember { mutableStateOf(0) }
    var finalLabCost by remember { mutableStateOf(0) }
    var finalPharmacyCost by remember { mutableStateOf(0) }
    var finalGst by remember { mutableStateOf(0) }
    var finalMethod by remember { mutableStateOf("") }

    LaunchedEffect(currentStep) {
        if (currentStep == 3) {
            receiptTxnId = "TXN-${(100000..999999).random()}"
            receiptDate = "08 Jun 2026, 06:12 PM"
            finalGrandTotal = grandTotal
            finalBasePrice = basePrice
            finalLabCost = if (includeLab) labCost else 0
            finalPharmacyCost = if (includePharmacy) pharmacyCost else 0
            finalGst = gstAmount
            finalMethod = selectedMethod
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp)
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Billing & Checkout Flow",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "${patient.fullName} (${patient.tokenNumber})",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                    }
                }

                // Step progress indicators
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepIndicator(step = 1, label = "Method", active = currentStep >= 1, complete = currentStep > 1)
                    Divider(modifier = Modifier.width(24.dp).padding(bottom = 12.dp), color = if (currentStep > 1) PrimaryBlue else Color(0xFFE2E8F0), strokeWidth = 2.dp)
                    StepIndicator(step = 2, label = "Services", active = currentStep >= 2, complete = currentStep > 2)
                    Divider(modifier = Modifier.width(24.dp).padding(bottom = 12.dp), color = if (currentStep > 2) PrimaryBlue else Color(0xFFE2E8F0), strokeWidth = 2.dp)
                    StepIndicator(step = 3, label = "Receipt", active = currentStep >= 3, complete = false)
                }

                Divider(color = Color(0xFFF1F5F9))

                // Step content switch
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "billing_steps"
                ) { step ->
                    when (step) {
                        1 -> {
                            StepOneMethod(
                                selectedMethod = selectedMethod,
                                onMethodSelected = { selectedMethod = it }
                            )
                        }
                        2 -> {
                            StepTwoServices(
                                selectedPackagePrice = selectedPackagePrice,
                                selectedPackageLabel = selectedPackageLabel,
                                customPriceText = customPriceText,
                                includeLab = includeLab,
                                includePharmacy = includePharmacy,
                                includeGst = includeGst,
                                grandTotal = grandTotal,
                                onPackageSelected = { price, label ->
                                    selectedPackagePrice = price
                                    selectedPackageLabel = label
                                },
                                onCustomPriceChanged = { customPriceText = it },
                                onLabToggled = { includeLab = it },
                                onPharmacyToggled = { includePharmacy = it },
                                onGstToggled = { includeGst = it }
                            )
                        }
                        3 -> {
                            StepThreeReceipt(
                                txnId = receiptTxnId,
                                date = receiptDate,
                                patientName = patient.fullName,
                                method = finalMethod,
                                basePrice = finalBasePrice,
                                labCost = finalLabCost,
                                pharmacyCost = finalPharmacyCost,
                                gst = finalGst,
                                total = finalGrandTotal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1 && currentStep < 3) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Text("Back", color = Color(0xFF475569))
                        }
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    if (currentStep < 3) {
                        Button(
                            onClick = { currentStep++ },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Next Step", color = Color.White)
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                onPaymentConfirmed(patient.id)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A693)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Finish & Save Receipt", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicator(
    step: Int,
    label: String,
    active: Boolean,
    complete: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (complete) Color(0xFF00A693)
                    else if (active) PrimaryBlue
                    else Color(0xFFF1F5F9)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (complete) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = step.toString(),
                    color = if (active) Color.White else Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) Color(0xFF1E293B) else Color(0xFF94A3B8)
        )
    }
}

@Composable
fun StepOneMethod(
    selectedMethod: String,
    onMethodSelected: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Select Payment Method",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // UPI Payment Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onMethodSelected("UPI") }
                    .border(
                        1.5.dp,
                        if (selectedMethod == "UPI") PrimaryBlue else Color(0xFFE2E8F0),
                        RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedMethod == "UPI") Color(0xFFEEF2FF) else Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📱", fontSize = 28.sp)
                    Text("UPI / Digital QR", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                    Text("Scan from mobile app", fontSize = 10.sp, color = Color(0xFF64748B))
                }
            }

            // Cash Payment Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onMethodSelected("Cash") }
                    .border(
                        1.5.dp,
                        if (selectedMethod == "Cash") PrimaryBlue else Color(0xFFE2E8F0),
                        RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedMethod == "Cash") Color(0xFFEEF2FF) else Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💵", fontSize = 28.sp)
                    Text("Cash Counter", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                    Text("Collect physical cash", fontSize = 10.sp, color = Color(0xFF64748B))
                }
            }
        }

        if (selectedMethod == "UPI") {
            Spacer(modifier = Modifier.height(4.dp))
            // High fidelity simulated QR Code block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFAF9F6))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // QR mockup block
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color.White)
                            .border(1.dp, Color.Black)
                            .padding(4.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Draw grid dots to look like QR Code
                            val segments = 8
                            val step = size.width / segments
                            for (x in 0 until segments) {
                                for (y in 0 until segments) {
                                    if ((x + y) % 2 == 0 && (x < 3 && y < 3 || x > 4 && y < 3 || x < 3 && y > 4 || x == 4 || y == 4)) {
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
                    
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Simulated Dynamic QR Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("Payee: Welldone Health Clinics", fontSize = 10.sp, color = Color(0xFF64748B))
                        Text("Amount: (Auto Generated)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        Text("Status: Waiting for scan...", fontSize = 9.sp, color = Color(0xFFE53935))
                    }
                }
            }
        }
    }
}

@Composable
fun StepTwoServices(
    selectedPackagePrice: Int,
    selectedPackageLabel: String,
    customPriceText: String,
    includeLab: Boolean,
    includePharmacy: Boolean,
    includeGst: Boolean,
    grandTotal: Int,
    onPackageSelected: (Int, String) -> Unit,
    onCustomPriceChanged: (String) -> Unit,
    onLabToggled: (Boolean) -> Unit,
    onPharmacyToggled: (Boolean) -> Unit,
    onGstToggled: (Boolean) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Select Consultation Package",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )

        // Consultation package items list
        val packages = listOf(
            Triple(200, "First Consultation", "Standard first visit package"),
            Triple(100, "Follow-up Visit", "Re-evaluation within 14 days"),
            Triple(0, "Free Consultation", "Emergency check / Charity visit")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            packages.forEach { pkg ->
                val active = selectedPackagePrice == pkg.first
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPackageSelected(pkg.first, pkg.second) }
                        .border(
                            1.dp,
                            if (active) PrimaryBlue else Color(0xFFE2E8F0),
                            RoundedCornerShape(8.dp)
                        ),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (active) Color(0xFFEEF2FF) else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RadioButton(selected = active, onClick = { onPackageSelected(pkg.first, pkg.second) })
                            Column {
                                Text(pkg.second, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text(pkg.third, fontSize = 10.sp, color = Color(0xFF64748B))
                            }
                        }
                        Text("₹${pkg.first}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
            }

            // Custom price entry
            val customActive = selectedPackagePrice == -1
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPackageSelected(-1, "Custom Consult") }
                    .border(
                        1.dp,
                        if (customActive) PrimaryBlue else Color(0xFFE2E8F0),
                        RoundedCornerShape(8.dp)
                    ),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (customActive) Color(0xFFEEF2FF) else Color.White
                )
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RadioButton(selected = customActive, onClick = { onPackageSelected(-1, "Custom Consult") })
                            Text("Custom Services Package", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }
                    if (customActive) {
                        OutlinedTextField(
                            value = customPriceText,
                            onValueChange = onCustomPriceChanged,
                            label = { Text("Enter custom fee (₹)") },
                            placeholder = { Text("e.g. 500") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Additional Clinic Services",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )

        // Lab Diagnostics Service Checkbox
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF8FAFC))
                .clickable { onLabToggled(!includeLab) }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = includeLab, onCheckedChange = onLabToggled)
                Text("Lab Diagnostics Screening", fontSize = 12.sp, color = Color(0xFF1E293B))
            }
            Text("+₹350", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
        }

        // Pharmacy Meds Service Checkbox
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF8FAFC))
                .clickable { onPharmacyToggled(!includePharmacy) }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = includePharmacy, onCheckedChange = onPharmacyToggled)
                Text("Pharmacy/Meds Dispensing", fontSize = 12.sp, color = Color(0xFF1E293B))
            }
            Text("+₹180", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
        }

        // GST Checkbox
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF8FAFC))
                .clickable { onGstToggled(!includeGst) }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = includeGst, onCheckedChange = onGstToggled)
                Text("Add GST Tax (18%)", fontSize = 12.sp, color = Color(0xFF1E293B))
            }
            Text("18% GST", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
        }

        Divider(color = Color(0xFFF1F5F9))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Estimated Grand Total:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            Text("₹$grandTotal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        }
    }
}

@Composable
fun StepThreeReceipt(
    txnId: String,
    date: String,
    patientName: String,
    method: String,
    basePrice: Int,
    labCost: Int,
    pharmacyCost: Int,
    gst: Int,
    total: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Success checkmark badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE8F5E9))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Success",
                tint = Color(0xFF2E7D32)
            )
            Column {
                Text(
                    text = "RECEIPT GENERATED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Transaction receipt is ready to commit & print.",
                    fontSize = 11.sp,
                    color = Color(0xFF33691E)
                )
            }
        }

        // Receipt layout sheet
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFFAF9F6))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                .padding(14.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Receipt Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Welldone Health Receipt", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("ID: $txnId", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
                    }
                    Text(date, fontSize = 10.sp, color = Color(0xFF64748B))
                }

                Divider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 2.dp))

                // Metadata items
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Patient", fontSize = 11.sp, color = Color(0xFF64748B))
                    Text(patientName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Payment Method", fontSize = 11.sp, color = Color(0xFF64748B))
                    Text(method, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }

                Divider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 2.dp))

                // Itemized prices list
                Text("ITEMIZED CHARGES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Consultation Charge", fontSize = 11.sp, color = Color(0xFF475569))
                    Text("₹$basePrice", fontSize = 11.sp, color = Color(0xFF1E293B))
                }

                if (labCost > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lab Diagnostic Screening", fontSize = 11.sp, color = Color(0xFF475569))
                        Text("₹$labCost", fontSize = 11.sp, color = Color(0xFF1E293B))
                    }
                }

                if (pharmacyCost > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pharmacy Meds Package", fontSize = 11.sp, color = Color(0xFF475569))
                        Text("₹$pharmacyCost", fontSize = 11.sp, color = Color(0xFF1E293B))
                    }
                }

                if (gst > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("GST Tax (18%)", fontSize = 11.sp, color = Color(0xFF475569))
                        Text("₹$gst", fontSize = 11.sp, color = Color(0xFF1E293B))
                    }
                }

                Divider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 2.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Grand Total Collected", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                    Text("₹$total", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }
    }
}
