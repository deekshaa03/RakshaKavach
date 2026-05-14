package com.rakshakavachpro.core.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.rakshakavachpro.data.model.*
import com.rakshakavachpro.data.repository.FirebaseRepository
import com.rakshakavachpro.utils.RiskEngine
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

// ─── Auth ViewModel ───────────────────────────────────────────
class AuthViewModel : ViewModel() {
    private val repo = FirebaseRepository()
    private val _authState = MutableLiveData<UiState<FirebaseUser>>(UiState.Idle)
    val authState: LiveData<UiState<FirebaseUser>> = _authState
    private val _userProfile = MutableLiveData<User?>()
    val userProfile: LiveData<User?> = _userProfile
    val currentUser get() = repo.currentUser

    fun login(email: String, password: String) {
        _authState.value = UiState.Loading
        viewModelScope.launch {
            val r = repo.login(email, password)
            _authState.value = if (r.isSuccess) UiState.Success(r.getOrNull()!!)
            else UiState.Error(r.exceptionOrNull()?.message ?: "Login failed")
        }
    }

    fun signup(name: String, email: String, password: String, org: String, phone: String) {
        _authState.value = UiState.Loading
        viewModelScope.launch {
            val r = repo.signup(name, email, password, org, phone)
            _authState.value = if (r.isSuccess) UiState.Success(r.getOrNull()!!)
            else UiState.Error(r.exceptionOrNull()?.message ?: "Signup failed")
        }
    }

    fun loadProfile(uid: String) = viewModelScope.launch {
        _userProfile.value = repo.getUserProfile(uid)
    }

    fun logout() = repo.logout()
    fun resetState() { _authState.value = UiState.Idle }
}

// ─── Checklist ViewModel ──────────────────────────────────────
class ChecklistViewModel : ViewModel() {
    private val repo = FirebaseRepository()
    val helmetWorn = MutableLiveData(true)
    val glovesWorn = MutableLiveData(true)
    val bootsWorn  = MutableLiveData(true)
    val gogglesWorn = MutableLiveData(true)
    var selectedWorkType = ""
    private val _saveState = MutableLiveData<UiState<String>>(UiState.Idle)
    val saveState: LiveData<UiState<String>> = _saveState

    fun getRiskScore() = RiskEngine.calculate(
        helmetWorn.value ?: true, glovesWorn.value ?: true,
        bootsWorn.value ?: true, gogglesWorn.value ?: true
    )
    fun getRiskLevel() = RiskEngine.level(getRiskScore())
    fun getSafetyScore() = RiskEngine.safetyScore(getRiskScore())
    fun getMissing(): List<String> {
        val m = mutableListOf<String>()
        if (!(helmetWorn.value ?: true)) m.add("Helmet")
        if (!(glovesWorn.value ?: true)) m.add("Gloves")
        if (!(bootsWorn.value ?: true)) m.add("Safety Boots")
        if (!(gogglesWorn.value ?: true)) m.add("Goggles")
        return m
    }

    fun submit(userId: String, userName: String, location: String, notes: String) {
        _saveState.value = UiState.Loading
        val score = getRiskScore()
        val audit = SafetyAudit(
            userId=userId, userName=userName, workType=selectedWorkType,
            helmetWorn=helmetWorn.value ?: true, glovesWorn=glovesWorn.value ?: true,
            bootsWorn=bootsWorn.value ?: true, gogglesWorn=gogglesWorn.value ?: true,
            riskScore=score, riskLevel=getRiskLevel(), safetyScore=getSafetyScore(),
            location=location, notes=notes
        )
        viewModelScope.launch {
            val r = repo.saveSafetyAudit(audit)
            _saveState.value = if (r.isSuccess) UiState.Success(r.getOrNull()!!)
            else UiState.Error(r.exceptionOrNull()?.message ?: "Save failed")
        }
    }
}

// ─── History ViewModel ────────────────────────────────────────
class HistoryViewModel : ViewModel() {
    private val repo = FirebaseRepository()
    private val _audits = MutableLiveData<List<SafetyAudit>>(emptyList())
    val audits: LiveData<List<SafetyAudit>> = _audits
    private val _incidents = MutableLiveData<List<IncidentReport>>(emptyList())
    val incidents: LiveData<List<IncidentReport>> = _incidents
    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    fun load(userId: String) {
        _loading.value = true
        viewModelScope.launch {
            repo.getAuditsForUser(userId).onSuccess { _audits.value = it }
            repo.getIncidentsForUser(userId).onSuccess { _incidents.value = it }
            _loading.value = false
        }
    }

    fun getStats(): DashboardStats {
        val auditList = _audits.value ?: emptyList()
        val incList = _incidents.value ?: emptyList()
        val avg = if (auditList.isEmpty()) 100
                  else auditList.map { it.safetyScore }.average().toInt()
        return DashboardStats(
            totalAudits=auditList.size,
            avgSafetyScore=avg,
            highRiskCount=auditList.count { it.riskLevel in listOf("High","Critical") },
            totalIncidents=incList.size,
            thisWeekAudits=auditList.count {
                System.currentTimeMillis() - it.timestamp < 7 * 86_400_000L
            }
        )
    }
}

// ─── Incident ViewModel ───────────────────────────────────────
class IncidentViewModel : ViewModel() {
    private val repo = FirebaseRepository()
    private val _state = MutableLiveData<UiState<String>>(UiState.Idle)
    val state: LiveData<UiState<String>> = _state

    fun submit(userId: String, name: String, type: String, desc: String,
               loc: String, severity: String, injuries: Boolean, action: String, witnesses: Int) {
        if (type.isBlank() || desc.isBlank() || loc.isBlank()) {
            _state.value = UiState.Error("Please fill in all required fields")
            return
        }
        _state.value = UiState.Loading
        val report = IncidentReport(userId=userId, reporterName=name, incidentType=type,
            description=desc, location=loc, severity=severity,
            injuriesReported=injuries, immediateActionTaken=action, witnessCount=witnesses)
        viewModelScope.launch {
            val r = repo.saveIncident(report)
            _state.value = if (r.isSuccess) UiState.Success(r.getOrNull()!!)
            else UiState.Error(r.exceptionOrNull()?.message ?: "Failed")
        }
    }
}

// ─── PPE Recommendation ViewModel ────────────────────────────
class PpeViewModel : ViewModel() {
    private val _query = MutableLiveData("")
    val query: LiveData<String> = _query
    private val _results = MutableLiveData<List<WorkProfile>>(PpeDatabase.getAllProfiles())
    val results: LiveData<List<WorkProfile>> = _results
    private val _selected = MutableLiveData<WorkProfile?>(null)
    val selected: LiveData<WorkProfile?> = _selected

    fun search(q: String) {
        _query.value = q
        _results.value = PpeDatabase.searchProfiles(q)
        _selected.value = if (q.length > 2) PpeDatabase.findProfile(q) else null
    }

    fun select(profile: WorkProfile) { _selected.value = profile }
    fun clearSelection() { _selected.value = null }
    fun getAllProfiles() = PpeDatabase.getAllProfiles()
}
