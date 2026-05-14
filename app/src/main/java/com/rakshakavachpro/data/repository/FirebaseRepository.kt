package com.rakshakavachpro.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.rakshakavachpro.data.model.*
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser

    suspend fun login(email: String, password: String): Result<FirebaseUser> = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        Result.success(result.user!!)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun signup(name: String, email: String, password: String, org: String, phone: String): Result<FirebaseUser> = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user!!
        val initials = name.split(" ").take(2).joinToString("") { it.take(1).uppercase() }
        val userObj = User(uid=user.uid, name=name, email=email, organization=org, phone=phone, avatarInitials=initials)
        db.collection("users").document(user.uid).set(userObj.toMap()).await()
        Result.success(user)
    } catch (e: Exception) { Result.failure(e) }

    fun logout() = auth.signOut()

    suspend fun getUserProfile(uid: String): User? = try {
        val doc = db.collection("users").document(uid).get().await()
        if (doc.exists()) User(
            uid=doc.getString("uid") ?: uid,
            name=doc.getString("name") ?: "",
            email=doc.getString("email") ?: "",
            role=doc.getString("role") ?: "Worker",
            organization=doc.getString("organization") ?: "",
            phone=doc.getString("phone") ?: "",
            avatarInitials=doc.getString("avatarInitials") ?: "",
            totalAudits=(doc.getLong("totalAudits") ?: 0L).toInt(),
            safetyScore=(doc.getLong("safetyScore") ?: 100L).toInt()
        ) else null
    } catch (e: Exception) { null }

    suspend fun saveSafetyAudit(audit: SafetyAudit): Result<String> = try {
        val docRef = db.collection("safety_audits").document()
        val withId = audit.copy(id=docRef.id)
        docRef.set(withId.toMap()).await()
        // Update user stats
        val uid = audit.userId
        val userRef = db.collection("users").document(uid)
        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val current = (snap.getLong("totalAudits") ?: 0L).toInt()
            tx.update(userRef, "totalAudits", current + 1)
            tx.update(userRef, "safetyScore", audit.safetyScore)
        }.await()
        Result.success(docRef.id)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun getAuditsForUser(userId: String): Result<List<SafetyAudit>> = try {
        val snap = db.collection("safety_audits")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(100).get().await()
        val list = snap.documents.map { doc ->
            SafetyAudit(
                id=doc.getString("id") ?: "",
                userId=doc.getString("userId") ?: "",
                userName=doc.getString("userName") ?: "",
                workType=doc.getString("workType") ?: "",
                helmetWorn=doc.getBoolean("helmetWorn") ?: true,
                glovesWorn=doc.getBoolean("glovesWorn") ?: true,
                bootsWorn=doc.getBoolean("bootsWorn") ?: true,
                gogglesWorn=doc.getBoolean("gogglesWorn") ?: true,
                riskScore=(doc.getLong("riskScore") ?: 0L).toInt(),
                riskLevel=doc.getString("riskLevel") ?: "Low",
                safetyScore=(doc.getLong("safetyScore") ?: 100L).toInt(),
                location=doc.getString("location") ?: "",
                notes=doc.getString("notes") ?: "",
                timestamp=doc.getLong("timestamp") ?: 0L
            )
        }
        Result.success(list)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun saveIncident(report: IncidentReport): Result<String> = try {
        val docRef = db.collection("incident_reports").document()
        val withId = report.copy(id=docRef.id)
        docRef.set(withId.toMap()).await()
        Result.success(docRef.id)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun getIncidentsForUser(userId: String): Result<List<IncidentReport>> = try {
        val snap = db.collection("incident_reports")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await()
        val list = snap.documents.map { doc ->
            IncidentReport(
                id=doc.getString("id") ?: "",
                userId=doc.getString("userId") ?: "",
                reporterName=doc.getString("reporterName") ?: "",
                incidentType=doc.getString("incidentType") ?: "",
                description=doc.getString("description") ?: "",
                location=doc.getString("location") ?: "",
                severity=doc.getString("severity") ?: "Medium",
                injuriesReported=doc.getBoolean("injuriesReported") ?: false,
                immediateActionTaken=doc.getString("immediateActionTaken") ?: "",
                witnessCount=(doc.getLong("witnessCount") ?: 0L).toInt(),
                timestamp=doc.getLong("timestamp") ?: 0L,
                status=doc.getString("status") ?: "Open"
            )
        }
        Result.success(list)
    } catch (e: Exception) { Result.failure(e) }
}
