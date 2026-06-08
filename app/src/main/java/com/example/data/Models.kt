package com.example.data

import java.util.UUID

enum class QueueStatus {
    WAITING,
    DELAYED,
    COMPLETED
}

data class Doctor(
    val id: String,
    val name: String,
    val specialty: String,
    val initials: String,
    val gradientIndex: Int,
    val onDuty: Boolean = false
)

data class EhrDocument(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val size: String,
    val type: String, // "pdf" or "image"
    val dateAdded: String
)

data class Patient(
    val id: String = UUID.randomUUID().toString(),
    val firstName: String,
    val lastName: String,
    val phone: String,
    val age: Int,
    val gender: String,
    val visitType: String, // "New Visit", "Follow Up", "Emergency"
    val complaint: String = "",
    val tokenNumber: String,
    val isAbhaLinked: Boolean = false,
    val abhaAddress: String = "",
    val isPaid: Boolean = false,
    var status: QueueStatus = QueueStatus.WAITING,
    var prescriptionText: String = "",
    var vitalsWeight: String = "70 kg",
    val bpSystolic: List<Int> = listOf(120, 122, 118, 125, 121, 119),
    val bpDiastolic: List<Int> = listOf(80, 82, 79, 83, 80, 78),
    val pulseSpeed: List<Int> = listOf(72, 75, 71, 78, 73, 72),
    val bloodSugarFasting: List<Int> = listOf(95, 98, 92, 105, 99, 94),
    val bloodSugarPost: List<Int> = listOf(140, 145, 138, 155, 142, 140),
    val hemoglobin: List<Double> = listOf(14.2, 14.5, 14.1, 14.8, 14.3, 14.2),
    val documents: List<EhrDocument> = listOf(
        EhrDocument(name = "Lab_Report_Jan2026.pdf", size = "2.4 MB", type = "pdf", dateAdded = "15 Jan 2026"),
        EhrDocument(name = "Chest_XRay_Digital.png", size = "5.1 MB", type = "image", dateAdded = "22 May 2026")
    )
) {
    val fullName: String get() = "$firstName $lastName"
    val initials: String get() = "${firstName.firstOrNull() ?: '?'}${lastName.firstOrNull() ?: '?'}"
}

data class NotificationItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val time: String,
    val type: String, // "arrival", "delay", "abha", "payment"
    val isToday: Boolean = true
)
