package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class DoctorViewModel : ViewModel() {

    // --- DOCTORS STATE ---
    val doctors = listOf(
        Doctor("1", "Dr. Rakesh Nandre", "MBBS, MD – General Physician", "RN", 0, onDuty = true),
        Doctor("2", "Dr. Priya Sharma", "BDS – Dental Surgeon", "PS", 1),
        Doctor("3", "Dr. Amit Verma", "MS – Orthopedic Surgeon", "AV", 5)
    )

    private val _selectedLoginDoctor = MutableStateFlow(doctors[0])
    val selectedLoginDoctor: StateFlow<Doctor> = _selectedLoginDoctor.asStateFlow()

    private val _loggedInDoctor = MutableStateFlow<Doctor?>(null)
    val loggedInDoctor: StateFlow<Doctor?> = _loggedInDoctor.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isLoginLoading = MutableStateFlow(false)
    val isLoginLoading: StateFlow<Boolean> = _isLoginLoading.asStateFlow()

    // --- QUEUE & PATIENTS STATE ---
    private val _patients = MutableStateFlow<List<Patient>>(emptyList())
    val patients: StateFlow<List<Patient>> = _patients.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _queueActiveTab = MutableStateFlow("Queue") // "Queue", "Recent", "Delay"
    val queueActiveTab: StateFlow<String> = _queueActiveTab.asStateFlow()

    private val _queueViewLayout = MutableStateFlow("Tiles") // "Tiles", "List", "Table"
    val queueViewLayout: StateFlow<String> = _queueViewLayout.asStateFlow()

    private val _selectedPatientForDetail = MutableStateFlow<Patient?>(null)
    val selectedPatientForDetail: StateFlow<Patient?> = _selectedPatientForDetail.asStateFlow()

    private val _activePrescriptionPatient = MutableStateFlow<Patient?>(null)
    val activePrescriptionPatient: StateFlow<Patient?> = _activePrescriptionPatient.asStateFlow()

    // --- TOAST STATE ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()
    private val _toastIsSuccess = MutableStateFlow(true)
    val toastIsSuccess: StateFlow<Boolean> = _toastIsSuccess.asStateFlow()

    // --- BILLING CHECKOUT STATE ---
    private val _checkoutPatient = MutableStateFlow<Patient?>(null)
    val checkoutPatient: StateFlow<Patient?> = _checkoutPatient.asStateFlow()

    fun openCheckoutFor(patient: Patient) {
        _checkoutPatient.value = patient
    }

    fun closeCheckout() {
        _checkoutPatient.value = null
    }

    fun markPatientAsPaid(patientId: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                it.copy(isPaid = true)
            } else {
                it
            }
        }
        val p = _patients.value.firstOrNull { it.id == patientId }
        p?.let {
            val notif = NotificationItem(
                title = "Payment Received",
                description = "OPD & Consult fee received for ${it.fullName}",
                time = "Just now",
                type = "payment",
                isToday = true
            )
            _notifications.value = listOf(notif) + _notifications.value
            showToast("Payment confirmed for ${it.fullName}!", isSuccess = true)
        }
        if (_selectedPatientForDetail.value?.id == patientId) {
            _selectedPatientForDetail.value = _selectedPatientForDetail.value?.copy(isPaid = true)
        }
    }

    // --- NOTIFICATIONS STATE ---
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    // --- FILE UPLOADING SIMULATOR ---
    private val _uploadProgress = MutableStateFlow<Float?>(null) // null when not uploading, 0 to 1f otherwise
    val uploadProgress: StateFlow<Float?> = _uploadProgress.asStateFlow()

    private var tokenCounter = 1

    init {
        // Pre-populate with typical patients matching the visual specification
        val initialList = listOf(
            Patient(
                firstName = "Aarav",
                lastName = "Mehta",
                phone = "+91 98765 43210",
                age = 42,
                gender = "Male",
                visitType = "New Visit",
                complaint = "Severe throat infection, mild fever for 2 days",
                tokenNumber = "TOKEN-12",
                isAbhaLinked = true,
                abhaAddress = "aaravmehta@sbx",
                isPaid = true,
                status = QueueStatus.WAITING,
                vitalsWeight = "74 kg"
            ),
            Patient(
                firstName = "Siddharth",
                lastName = "Sen",
                phone = "+91 87654 32109",
                age = 35,
                gender = "Male",
                visitType = "Follow Up",
                complaint = "Routine postoperative evaluation, orthosis adjustment",
                tokenNumber = "TOKEN-13",
                isAbhaLinked = false,
                abhaAddress = "",
                isPaid = false,
                status = QueueStatus.DELAYED,
                vitalsWeight = "68 kg"
            ),
            Patient(
                firstName = "Ananya",
                lastName = "Iyer",
                phone = "+91 76543 21098",
                age = 29,
                gender = "Female",
                visitType = "Emergency",
                complaint = "Acute migraine with nausea, photophobia present",
                tokenNumber = "TOKEN-14",
                isAbhaLinked = true,
                abhaAddress = "ananyaiyer9@sbx",
                isPaid = true,
                status = QueueStatus.WAITING,
                vitalsWeight = "55 kg"
            ),
            Patient(
                firstName = "Meera",
                lastName = "Patel",
                phone = "+91 91234 56789",
                age = 61,
                gender = "Female",
                visitType = "Follow Up",
                complaint = "Hypertension check, mild joint swelling",
                tokenNumber = "TOKEN-15",
                isAbhaLinked = true,
                abhaAddress = "meerapatel1@sbx",
                isPaid = true,
                status = QueueStatus.WAITING,
                vitalsWeight = "62 kg"
            ),
            Patient(
                firstName = "Tanmay",
                lastName = "Joshi",
                phone = "+91 93214 56780",
                age = 9,
                gender = "Male",
                visitType = "New Visit",
                complaint = "Allergic rhinitis, skin rashes on arms",
                tokenNumber = "TOKEN-16",
                isAbhaLinked = false,
                abhaAddress = "",
                isPaid = false,
                status = QueueStatus.WAITING,
                vitalsWeight = "28 kg"
            )
        )
        _patients.value = initialList
        tokenCounter = 17

        // Prepopulate Notifications
        _notifications.value = listOf(
            NotificationItem(
                title = "New Patient Arrived",
                description = "Patient Aarav Mehta has checked in for consultation (TOKEN-12)",
                time = "10 mins ago",
                type = "arrival",
                isToday = true
            ),
            NotificationItem(
                title = "Delay Flagged",
                description = "Patient Siddharth Sen marked as Delayed (TOKEN-13)",
                time = "1 hr ago",
                type = "delay",
                isToday = true
            ),
            NotificationItem(
                title = "ABHA Consent Approved",
                description = "Meera Patel consented for shared health record view stream",
                time = "Yesterday, 3:15 PM",
                type = "abha",
                isToday = false
            ),
            NotificationItem(
                title = "Payment Confirmed",
                description = "Consultation fees for Ananya Iyer (TOKEN-14) received via UPI",
                time = "Yesterday, 10:30 AM",
                type = "payment",
                isToday = false
            )
        )
    }

    // --- DOCTOR FLOWS ---
    fun selectLoginDoctor(doc: Doctor) {
        _selectedLoginDoctor.value = doc
        _loginError.value = null
    }

    fun setUsername(u: String) {
        _username.value = u
        _loginError.value = null
    }

    fun setPassword(p: String) {
        _password.value = p
        _loginError.value = null
    }

    fun performLogin(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoginLoading.value = true
            _loginError.value = null
            delay(1000) // Aesthetic delay for progress simulation!
            
            // Allow login either via doctor selector directly OR manually (non-empty fields)
            val selected = _selectedLoginDoctor.value
            _loggedInDoctor.value = selected
            _isLoggedIn.value = true
            _isLoginLoading.value = false
            showToast("Logged in as ${selected.name}!", isSuccess = true)
            onSuccess()
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _loggedInDoctor.value = null
        _username.value = ""
        _password.value = ""
        showToast("Logged out successfully.", isSuccess = true)
    }

    // --- PATIENT MANAGEMENT ---
    fun addPatient(
        first: String,
        last: String,
        phone: String,
        age: Int,
        gender: String,
        visitType: String,
        complaint: String
    ) {
        val nextToken = "TOKEN-$tokenCounter"
        tokenCounter++

        val newPatient = Patient(
            firstName = first,
            lastName = last,
            phone = phone,
            age = age,
            gender = gender,
            visitType = visitType,
            complaint = complaint,
            tokenNumber = nextToken,
            isAbhaLinked = false,
            abhaAddress = "",
            isPaid = false,
            status = QueueStatus.WAITING
        )

        _patients.value = _patients.value + newPatient
        
        // Add notification
        val notif = NotificationItem(
            title = "New Patient Registered",
            description = "${newPatient.fullName} joins the ${newPatient.visitType} queue as $nextToken",
            time = "Just now",
            type = "arrival",
            isToday = true
        )
        _notifications.value = listOf(notif) + _notifications.value

        showToast("${newPatient.fullName} registered as $nextToken!", isSuccess = true)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setQueueActiveTab(tab: String) {
        _queueActiveTab.value = tab
    }

    fun setQueueViewLayout(layout: String) {
        _queueViewLayout.value = layout
    }

    fun selectPatientForDetail(patient: Patient?) {
        _selectedPatientForDetail.value = patient
    }

    fun markPatientAsSeen(patientId: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                it.copy(status = QueueStatus.COMPLETED)
            } else {
                it
            }
        }
        
        val p = _patients.value.firstOrNull { it.id == patientId }
        p?.let {
            showToast("${it.fullName} marked as seen!", isSuccess = true)
        }
        
        // Close modal if open
        if (_selectedPatientForDetail.value?.id == patientId) {
            _selectedPatientForDetail.value = null
        }
    }

    fun markPatientAsDelayed(patientId: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                it.copy(status = QueueStatus.DELAYED)
            } else {
                it
            }
        }
        
        val p = _patients.value.firstOrNull { it.id == patientId }
        p?.let {
            showToast("${it.fullName} marked as delayed (⏳)!", isSuccess = false)
        }

        // Close modal if open
        if (_selectedPatientForDetail.value?.id == patientId) {
            _selectedPatientForDetail.value = null
        }
    }

    fun togglePatientPaid(patientId: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                val nextPaid = !it.isPaid
                showToast(
                    "${it.fullName} payment toggled to: ${if (nextPaid) "PAID" else "UNPAID"}",
                    isSuccess = nextPaid
                )
                // Add notification
                if (nextPaid) {
                    val notif = NotificationItem(
                        title = "Payment Received",
                        description = "UPI transaction complete for ${it.fullName}",
                        time = "Just now",
                        type = "payment",
                        isToday = true
                    )
                    _notifications.value = listOf(notif) + _notifications.value
                }
                it.copy(isPaid = nextPaid)
            } else {
                it
            }
        }
    }

    fun togglePatientAbhaLinked(patientId: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                val nextLinked = !it.isAbhaLinked
                val addr = if (nextLinked) "${it.firstName.lowercase()}${it.lastName.lowercase()}@sbx" else ""
                showToast(
                    "${it.fullName} ABHA address: ${if (nextLinked) "Linked ($addr)" else "Unlinked"}",
                    isSuccess = nextLinked
                )
                if (nextLinked) {
                    val notif = NotificationItem(
                        title = "ABHA Stream Linked",
                        description = "ABHA electronic record linked successfully for ${it.fullName}",
                        time = "Just now",
                        type = "abha",
                        isToday = true
                    )
                    _notifications.value = listOf(notif) + _notifications.value
                }
                it.copy(isAbhaLinked = nextLinked, abhaAddress = addr)
            } else {
                it
            }
        }
    }

    fun addPatientVitals(
        patientId: String,
        weight: String,
        sys: Int,
        dia: Int,
        pulse: Int,
        fasting: Int,
        post: Int
    ) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                it.copy(
                    vitalsWeight = weight,
                    bpSystolic = it.bpSystolic + sys,
                    bpDiastolic = it.bpDiastolic + dia,
                    pulseSpeed = it.pulseSpeed + pulse,
                    bloodSugarFasting = it.bloodSugarFasting + fasting,
                    bloodSugarPost = it.bloodSugarPost + post
                )
            } else {
                it
            }
        }
        val currentDetail = _selectedPatientForDetail.value
        if (currentDetail?.id == patientId) {
            _selectedPatientForDetail.value = currentDetail.copy(
                vitalsWeight = weight,
                bpSystolic = currentDetail.bpSystolic + sys,
                bpDiastolic = currentDetail.bpDiastolic + dia,
                pulseSpeed = currentDetail.pulseSpeed + pulse,
                bloodSugarFasting = currentDetail.bloodSugarFasting + fasting,
                bloodSugarPost = currentDetail.bloodSugarPost + post
            )
        }
        showToast("New vitals record logged successfully!", isSuccess = true)
    }

    fun updatePatientPrescription(patientId: String, text: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                it.copy(prescriptionText = text)
            } else {
                it
            }
        }
        
        // Update detail selection context if needed
        val currentDetail = _selectedPatientForDetail.value
        if (currentDetail?.id == patientId) {
            _selectedPatientForDetail.value = currentDetail.copy(prescriptionText = text)
        }
    }

    fun saveActivePrescription(patientId: String, text: String) {
        updatePatientPrescription(patientId, text)
        showToast("Prescription saved successfully!", isSuccess = true)
        
        // Also add a case study for this prescription
        val p = _patients.value.firstOrNull { it.id == patientId }
        p?.let {
            showToast("Generated medical document in records stream.", isSuccess = true)
        }
    }

    fun openConsultationFor(patient: Patient) {
        _activePrescriptionPatient.value = patient
    }

    fun closeConsultation() {
        _activePrescriptionPatient.value = null
    }

    // --- TOAST SERVICE ---
    fun showToast(msg: String, isSuccess: Boolean) {
        _toastMessage.value = msg
        _toastIsSuccess.value = isSuccess
        viewModelScope.launch {
            delay(3000)
            if (_toastMessage.value == msg) {
                _toastMessage.value = null
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // --- UPLOAD SIMULATOR ---
    fun performSimulatedUpload(fileName: String, type: String, patientId: String) {
        viewModelScope.launch {
            _uploadProgress.value = 0f
            // progress animation (0 to 100% in steps)
            for (i in 1..10) {
                delay(120)
                _uploadProgress.value = i * 0.1f
            }
            delay(100)
            _uploadProgress.value = null

            // Add the document to current patient
            val size = if (type == "pdf") "1.2 MB" else "4.3 MB"
            val newDoc = EhrDocument(name = fileName, size = size, type = type, dateAdded = "Today")
            
            _patients.value = _patients.value.map {
                if (it.id == patientId) {
                    val updatedDocs = it.documents + newDoc
                    it.copy(documents = updatedDocs)
                } else {
                    it
                }
            }

            // Sync the open profile selection:
            val currentDetail = _selectedPatientForDetail.value
            if (currentDetail?.id == patientId) {
                _selectedPatientForDetail.value = currentDetail.copy(documents = currentDetail.documents + newDoc)
            }

            showToast("Uploaded $fileName successfully!", isSuccess = true)
        }
    }

    fun deleteSimulatedDocument(patientId: String, documentId: String) {
        _patients.value = _patients.value.map {
            if (it.id == patientId) {
                val updatedDocs = it.documents.filter { doc -> doc.id != documentId }
                it.copy(documents = updatedDocs)
            } else {
                it
            }
        }

        val currentDetail = _selectedPatientForDetail.value
        if (currentDetail?.id == patientId) {
            _selectedPatientForDetail.value = currentDetail.copy(documents = currentDetail.documents.filter { doc -> doc.id != documentId })
        }

        showToast("Document deleted successfully", isSuccess = true)
    }
}
