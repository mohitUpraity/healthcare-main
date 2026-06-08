package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.Patient
import com.example.ui.DoctorViewModel
import com.example.ui.screens.*
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.WelldoneHealthTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WelldoneHealthTheme {
                MainAppHost()
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
fun MainAppHost() {
    val viewModel: DoctorViewModel = viewModel()
    val navController = rememberNavController()

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val toastIsSuccess by viewModel.toastIsSuccess.collectAsState()
    
    // Track current route to sync bottom bar and top bar visibility
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "login"

    // Sync authentication state across routing
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && currentRoute != "login") {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF4F6FB))) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (currentRoute != "login") {
                LeftSidebar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route == "billing") {
                            val patientsList = viewModel.patients.value
                            val unpaidPatient = patientsList.firstOrNull { !it.isPaid } ?: patientsList.firstOrNull()
                            if (unpaidPatient != null) {
                                viewModel.openCheckoutFor(unpaidPatient)
                            } else {
                                viewModel.showToast("No patients registered for billing.", isSuccess = false)
                            }
                        } else {
                            navController.navigate(route) {
                                popUpTo("queue") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onShowToast = { msg -> viewModel.showToast(msg, isSuccess = true) }
                )
            }
            Scaffold(
                modifier = Modifier.weight(1f),
                topBar = {
                    // Hide top bar on login
                    if (currentRoute != "login") {
                        WelldoneTopBar(
                            viewModel = viewModel,
                            onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                            onAbhaClick = { viewModel.showToast("Opening ABHA ID creation portal...", isSuccess = true) },
                            onNotificationsClick = { navController.navigate("notifications") },
                            onSettingsClick = { navController.navigate("settings") },
                            onAddAppointmentClick = { viewModel.showToast("Add Appointment panel triggered.", isSuccess = true) },
                            onClinicSwitchClick = { viewModel.showToast("Clinic context switcher triggered.", isSuccess = true) },
                            showSearch = (currentRoute == "queue" || currentRoute == "reception" || currentRoute == "patients")
                        )
                    }
                },
            bottomBar = {
                // Show bottom bar on primary screen destinations
                val showBottomDestinations = listOf("queue", "reception", "patients", "messages", "settings")
                if (currentRoute in showBottomDestinations) {
                    WelldoneBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo("queue") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = if (isLoggedIn) "dashboard" else "login",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. LOGIN SCREEN
                    composable("login") {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = {
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 2. WELCOME / DASHBOARD GREETING
                    composable("dashboard") {
                        WelcomeScreen(
                            viewModel = viewModel,
                            onNavigateToQueue = {
                                navController.navigate("queue") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 3. PATIENT QUEUE (with inline stats + details)
                    composable("queue") {
                        PatientQueueScreen(
                            viewModel = viewModel,
                            onNavigateToEhr = { patientId ->
                                navController.navigate("patient_ehr/$patientId")
                            },
                            onNavigateToConsultation = { patient ->
                                navController.navigate("prescription_consultation/${patient.id}")
                            }
                        )
                    }

                    // RECEPTION FALLBACK SCREEN (Full functional status overview)
                    composable("reception") {
                        ReceptionView(viewModel = viewModel)
                    }

                    // ALL PATIENTS SEARCH & HISTORY DIRECTORY
                    composable("patients") {
                        PatientsDirectoryView(
                            viewModel = viewModel,
                            onSelectPatient = { patient ->
                                navController.navigate("patient_ehr/${patient.id}")
                            }
                        )
                    }

                    // CLINIC CHATS / MESSAGES PANEL
                    composable("messages") {
                        MessagesView(viewModel = viewModel)
                    }

                    // 6. PATIENT PROFILE / EHR SYSTEM
                    composable(
                        route = "patient_ehr/{patientId}",
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
                        PatientEhrScreen(
                            patientId = patientId,
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenTrends = { navController.navigate("patient_trends/$patientId") },
                            onWritePrescription = { patient ->
                                navController.navigate("prescription_consultation/${patient.id}")
                            }
                        )
                    }

                    // 7. PATIENT HEALTH TRENDS VISUALIZER
                    composable(
                        route = "patient_trends/{patientId}",
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
                        PatientTrendsScreen(
                            patientId = patientId,
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 8. ACTIVE CONSULTATION / PRESCRIPTION EDITOR
                    composable(
                        route = "prescription_consultation/{patientId}",
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
                        PrescriptionScreen(
                            patientId = patientId,
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 9. NOTIFICATIONS BROADCAST DRAWER
                    composable("notifications") {
                        NotificationsScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 10. SETTINGS / DOCTOR PROFILE SCREEN
                    composable("settings") {
                        SettingsScreen(
                            viewModel = viewModel,
                            onLogoutSuccess = {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

        // Display global Billing Checkout Modal drawer
        val checkoutPatient by viewModel.checkoutPatient.collectAsState()
        checkoutPatient?.let { patient ->
            BillingCheckoutModal(
                patient = patient,
                onDismiss = { viewModel.closeCheckout() },
                onPaymentConfirmed = { patientId ->
                    viewModel.markPatientAsPaid(patientId)
                }
            )
        }

        // Display beautiful bottom status Toast layers globally!
        toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 68.dp) // Sits neatly above navigation gesture zones
            ) {
                ToastNotification(
                    message = msg,
                    isSuccess = toastIsSuccess,
                    onDismiss = { viewModel.clearToast() }
                )
            }
        }
    }
}

// --- FULLY WORKED RECEPTION / DESK VIEW ---
@Composable
fun ReceptionView(viewModel: DoctorViewModel) {
    val patients by viewModel.patients.collectAsState()
    val waitingCount = patients.count { it.status == com.example.data.QueueStatus.WAITING }
    val delayedCount = patients.count { it.status == com.example.data.QueueStatus.DELAYED }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🏢", fontSize = 24.sp)
                    Text("Krishana Reception Desk Monitor", color = Color(0xFF0F172A), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text("Operational diagnostics on check-in streams and billing counters.", color = Color(0xFF475569), fontSize = 12.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("LIVE CLINIC METRICS STATS", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Active Waiting", color = Color(0xFF475569), fontSize = 12.sp)
                        Text("$waitingCount Profiles", color = PrimaryBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Delayed Alarms", color = Color(0xFF475569), fontSize = 12.sp)
                        Text("$delayedCount Flagged", color = Color(0xFFF57C00), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Desk Assistants", color = Color(0xFF475569), fontSize = 12.sp)
                        Text("2 Active", color = Color(0xFF00A693), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Desk Activity streams
        Text("LATEST DESK TICKETS Check-Ins", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(patients) { pat ->
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFEEF2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.MeetingRoom, contentDescription = "Room", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(pat.fullName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text("Assigned token: ${pat.tokenNumber} • ${pat.visitType}", fontSize = 11.sp, color = Color(0xFF475569))
                            }
                        }

                        StatusChip(
                            text = if (pat.isPaid) "BILL COLLECTED" else "PENDING CASH",
                            type = if (pat.isPaid) ChipType.VERIFIED_PAID else ChipType.UNVERIFIED_UNPAID,
                            modifier = Modifier.clickable { viewModel.openCheckoutFor(pat) }
                        )
                    }
                }
            }
        }
    }
}

// --- FULLY WORKED ACTIVE PATIENTS LIST DIRECTORY ---
@Composable
fun PatientsDirectoryView(viewModel: DoctorViewModel, onSelectPatient: (Patient) -> Unit) {
    val patients by viewModel.patients.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val displayList = remember(patients, searchQuery) {
        patients.filter {
            it.fullName.contains(searchQuery, ignoreCase = true) ||
                    it.phone.contains(searchQuery) ||
                    it.tokenNumber.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("🗄", fontSize = 22.sp)
            Text("All Patients Clinical Archives", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Filter medical index sheets...", color = Color(0xFF94A3B8), fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedBorderColor = PrimaryBlue
            )
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(displayList) { pat ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .clickable { onSelectPatient(pat) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PatientAvatar(initials = pat.initials, gradientIndex = pat.fullName.length, size = 44.dp)
                            Column {
                                Text(pat.fullName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text("Last consult: 08 June 2026 • Phone: ${pat.phone}", fontSize = 12.sp, color = Color(0xFF475569))
                            }
                        }

                        Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
                    }
                }
            }
        }
    }
}

// --- FULLY WORKED MESSAGES CHAT GRAPH (Doctor to staff chat console) ---
@Composable
fun MessagesView(viewModel: DoctorViewModel) {
    var chats by remember {
        mutableStateOf(
            listOf(
                Pair("Assis. Rohit (Reception)", "Dr. Nandre, TOKEN-12 Aarav Mehta has cleared payment.") to "10 mins ago",
                Pair("Dr. Priya Sharma", "Can you please check the orthopedic diagnostic report in room 2?") to "1 hr ago",
                Pair("Assis. Rohit (Reception)", "ABHA stream consent approved for patient Meera Patel.") to "Yesterday"
            )
        )
    }

    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("💬", fontSize = 22.sp)
            Text("Clinic Internal Staff Comms Log", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(chats) { (titleBody, time) ->
                val (title, body) = titleBody
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryBlue)
                            Text(time, color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                        Text(body, color = Color(0xFF0F172A), fontSize = 13.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Send dispatch instructions to nurse desks...", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedBorderColor = PrimaryBlue
                ),
                modifier = Modifier.weight(1f).height(48.dp)
            )

            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        chats = chats + Pair(Pair("Me (Dr. Rakesh Nandre)", textInput), "Just now")
                        textInput = ""
                        viewModel.showToast("Message dispatched to assistants.", isSuccess = true)
                    }
                },
                modifier = Modifier.size(44.dp).background(PrimaryBlue, CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}
