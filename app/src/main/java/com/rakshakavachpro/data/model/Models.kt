package com.rakshakavachpro.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "Worker",
    val organization: String = "",
    val phone: String = "",
    val avatarInitials: String = "",
    val totalAudits: Int = 0,
    val safetyScore: Int = 100,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "uid" to uid, "name" to name, "email" to email,
        "role" to role, "organization" to organization,
        "phone" to phone, "avatarInitials" to avatarInitials,
        "totalAudits" to totalAudits, "safetyScore" to safetyScore,
        "createdAt" to createdAt
    )
}

data class SafetyAudit(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val workType: String = "",
    val helmetWorn: Boolean = true,
    val glovesWorn: Boolean = true,
    val bootsWorn: Boolean = true,
    val gogglesWorn: Boolean = true,
    val extraPpeWorn: Map<String, Boolean> = emptyMap(),
    val riskScore: Int = 0,
    val riskLevel: String = "Low",
    val safetyScore: Int = 100,
    val location: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val weather: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id, "userId" to userId, "userName" to userName,
        "workType" to workType, "helmetWorn" to helmetWorn,
        "glovesWorn" to glovesWorn, "bootsWorn" to bootsWorn,
        "gogglesWorn" to gogglesWorn, "extraPpeWorn" to extraPpeWorn,
        "riskScore" to riskScore, "riskLevel" to riskLevel,
        "safetyScore" to safetyScore, "location" to location,
        "notes" to notes, "timestamp" to timestamp, "weather" to weather
    )
}

data class IncidentReport(
    val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val incidentType: String = "",
    val description: String = "",
    val location: String = "",
    val severity: String = "Medium",
    val injuriesReported: Boolean = false,
    val immediateActionTaken: String = "",
    val witnessCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Open",
    val photoUrls: List<String> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id, "userId" to userId, "reporterName" to reporterName,
        "incidentType" to incidentType, "description" to description,
        "location" to location, "severity" to severity,
        "injuriesReported" to injuriesReported,
        "immediateActionTaken" to immediateActionTaken,
        "witnessCount" to witnessCount, "timestamp" to timestamp,
        "status" to status, "photoUrls" to photoUrls
    )
}

data class PpeItem(
    val name: String,
    val icon: String,
    val description: String,
    val isMandatory: Boolean = true,
    val riskPenalty: Int = 20
)

data class WorkProfile(
    val workType: String,
    val emoji: String,
    val riskLevel: String,
    val requiredPpe: List<PpeItem>,
    val commonHazards: List<String>,
    val safetyPrecautions: List<String>,
    val emergencyMeasures: List<String>,
    val recommendedTraining: List<String>,
    val description: String
)

data class SafetyTip(
    val title: String,
    val description: String,
    val icon: String,
    val color: String
)

data class DashboardStats(
    val totalAudits: Int = 0,
    val avgSafetyScore: Int = 100,
    val highRiskCount: Int = 0,
    val totalIncidents: Int = 0,
    val streakDays: Int = 0,
    val thisWeekAudits: Int = 0
)
