package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DatabaseHealthReport
import com.example.data.local.MarketplaceRepository
import com.example.model.WorkerProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: MarketplaceRepository
) : ViewModel() {

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _healthReport = MutableStateFlow<DatabaseHealthReport?>(null)
    val healthReport: StateFlow<DatabaseHealthReport?> = _healthReport.asStateFlow()

    private val _adminMessage = MutableStateFlow<String?>(null)
    val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

    fun unlockAdmin(passcode: String): Boolean {
        val ok = passcode.trim() == "KERA2026"
        _isUnlocked.value = ok
        if (ok) {
            refreshHealthReport()
        } else {
            _adminMessage.value = "Invalid admin passcode. Use KERA2026 for demo admin tools."
        }
        return ok
    }

    fun lockAdmin() {
        _isUnlocked.value = false
    }

    fun refreshHealthReport() {
        viewModelScope.launch {
            _healthReport.value = repository.runDatabaseHealthCheck()
        }
    }

    fun saveWorker(worker: WorkerProfile) {
        viewModelScope.launch {
            repository.upsertWorker(worker)
            refreshHealthReport()
            _adminMessage.value = "Saved demo worker: ${worker.name}"
        }
    }

    fun removeWorker(workerId: String) {
        viewModelScope.launch {
            repository.deleteWorker(workerId)
            refreshHealthReport()
            _adminMessage.value = "Removed worker $workerId"
        }
    }

    fun resetSeedDatabase() {
        viewModelScope.launch {
            repository.resetDemoCatalog()
            refreshHealthReport()
            _adminMessage.value = "Demo worker catalog restored."
        }
    }

    fun clearMessage() {
        _adminMessage.value = null
    }
}
