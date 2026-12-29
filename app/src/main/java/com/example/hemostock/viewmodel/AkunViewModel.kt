package com.example.hemostock.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemostock.local.SessionManager
import com.example.hemostock.modeldata.AkunRequest
import com.example.hemostock.modeldata.User
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.repositori.RepositoryAkun
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AkunViewModel(
    private val repo: RepositoryAkun,
    private val session: SessionManager,
) : ViewModel() {
    var query by mutableStateOf("")
        private set
    var items by mutableStateOf<List<User>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    var formOpen by mutableStateOf(false)
        private set
    var editingId by mutableStateOf<Int?>(null)
        private set
    var nama by mutableStateOf("")
        private set
    var username by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var role by mutableStateOf(User.ROLE_PETUGAS)
        private set
    var errors by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var saving by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun refresh(debounceMs: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            loading = true
            when (val r = repo.list(query)) {
                is ApiResult.Success -> {
                    items = r.data
                    error = null
                }
                is ApiResult.Failure -> error = r.message
            }
            loading = false
        }
    }

    fun onQuery(v: String) {
        query = v
        refresh(debounceMs = 350)
    }

    fun openCreate() {
        editingId = null
        nama = ""; username = ""; password = ""; role = User.ROLE_PETUGAS
        errors = emptyMap()
        formOpen = true
    }

    fun openEdit(u: User) {
        editingId = u.id
        nama = u.nama; username = u.username; password = ""; role = u.role
        errors = emptyMap()
        formOpen = true
    }

    fun closeForm() {
        formOpen = false
    }

    fun onNama(v: String) { nama = v; errors = errors - "nama" }
    fun onUsername(v: String) { username = v; errors = errors - "username" }
    fun onPassword(v: String) { password = v; errors = errors - "password" }
    fun onRole(v: String) { role = v; errors = errors - "role" }

    private fun validate(): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (nama.isBlank()) e["nama"] = "Nama wajib diisi."
        else if (nama.trim().length < 3) e["nama"] = "Nama minimal 3 karakter."
        else if (nama.none { it.isLetter() }) e["nama"] = "Nama harus mengandung minimal satu huruf."
        if (username.isBlank()) e["username"] = "Akun wajib diisi."
        else if (username.trim().length < 4) e["username"] = "Akun minimal 4 karakter."
        else if (username.trim().any { it.isWhitespace() }) e["username"] = "Akun tidak boleh mengandung spasi."
        else if (username.none { it.isLetter() }) e["username"] = "Akun harus mengandung minimal satu huruf."
        if (editingId == null && password.isEmpty()) e["password"] = "Kata sandi wajib diisi."
        else if (password.isNotEmpty() && password.length < 8) e["password"] = "Kata sandi minimal 8 karakter."
        return e
    }

    fun save() {
        if (saving) return
        val local = validate()
        if (local.isNotEmpty()) {
            errors = local
            return
        }
        saving = true
        val req = AkunRequest(nama.trim(), username.trim(), password.ifEmpty { null }, role)
        viewModelScope.launch {
            val id = editingId
            val r = if (id == null) repo.create(req) else repo.update(id, req)
            when (r) {
                is ApiResult.Success -> {
                    message = r.message ?: if (id == null) "Data berhasil disimpan." else "Data berhasil diubah."
                    formOpen = false
                    refresh()
                }
                is ApiResult.Failure -> {
                    errors = r.fieldErrors
                    if (r.fieldErrors.isEmpty()) {
                        message = r.message
                        formOpen = false
                    }
                }
            }
            saving = false
        }
    }

    fun delete(user: User) {
        if (user.id == session.user.value?.id) {
            message = "Akun yang sedang digunakan tidak dapat dihapus."
            return
        }
        viewModelScope.launch {
            when (val r = repo.delete(user.id)) {
                is ApiResult.Success -> {
                    message = r.message ?: "Data berhasil dihapus."
                    refresh()
                }
                is ApiResult.Failure -> message = r.message
            }
        }
    }

    fun messageShown() {
        message = null
    }
}