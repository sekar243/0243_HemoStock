package com.example.hemostock.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemostock.local.SessionManager
import com.example.hemostock.modeldata.RegisterRequest
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.repositori.RepositoryAuth
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repo: RepositoryAuth,
    session: SessionManager,
) : ViewModel() {
    var username by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var usernameError by mutableStateOf<String?>(null)
        private set
    var passwordError by mutableStateOf<String?>(null)
        private set

    val notice = session.notice

    fun dismissError() {
        error = null
    }

    fun onUsername(v: String) {
        username = v
        usernameError = null
        error = null
    }

    fun onPassword(v: String) {
        password = v
        passwordError = null
        error = null
    }

    fun submit(onSuccess: () -> Unit) {
        if (loading) return
        if (username.isBlank() || password.isEmpty()) {
               error = "Akun dan kata sandi wajib diisi."
            usernameError = if (username.isBlank()) "Akun wajib diisi." else null
            passwordError = if (password.isEmpty()) "Kata sandi wajib diisi." else null
            return
        }
        loading = true
        error = null
        viewModelScope.launch {
            when (val r = repo.login(username, password)) {
                is ApiResult.Success -> onSuccess()
                is ApiResult.Failure -> error = r.message
            }
            loading = false
        }
    }
}

class RegisterViewModel(
    private val repo: RepositoryAuth,
    private val session: SessionManager,
) : ViewModel() {
    var nama by mutableStateOf("")
        private set
    var username by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var konfirmasi by mutableStateOf("")
        private set
    var loading by mutableStateOf(false)
        private set
    var errors by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var generalError by mutableStateOf<String?>(null)
        private set

    fun dismissGeneralError() { generalError = null }

    fun onNama(v: String) { nama = v; clear("nama") }
    fun onUsername(v: String) { username = v; clear("username") }
    fun onPassword(v: String) { password = v; clear("password") }
    fun onKonfirmasi(v: String) { konfirmasi = v; clear("konfirmasi_password") }

    private fun clear(key: String) {
        errors = errors - key
        generalError = null
    }

    private fun validate(): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (nama.isBlank()) e["nama"] = "Nama wajib diisi."
        else if (nama.trim().length < 3) e["nama"] = "Nama minimal 3 karakter."
        else if (nama.none { it.isLetter() }) e["nama"] = "Nama harus mengandung minimal satu huruf."
        if (username.isBlank()) e["username"] = "Akun wajib diisi."
        if (password.isEmpty()) e["password"] = "Kata sandi wajib diisi."
        else if (password.length < 8) e["password"] = "Kata sandi minimal 8 karakter."
        if (konfirmasi.isEmpty()) e["konfirmasi_password"] = "Konfirmasi kata sandi wajib diisi."
        else if (password.isNotEmpty() && password != konfirmasi) e["konfirmasi_password"] = "Konfirmasi kata sandi tidak sama."
        return e
    }

    fun submit(onSuccess: () -> Unit) {
        if (loading) return
        val local = validate()
        if (local.isNotEmpty()) {
            errors = local
            return
        }
        loading = true
        generalError = null
        viewModelScope.launch {
            when (val r = repo.register(RegisterRequest(nama.trim(), username.trim(), password, konfirmasi))) {
                is ApiResult.Success -> {
                    session.showNotice("Registrasi berhasil. Silakan login.")
                    onSuccess()
                }
                is ApiResult.Failure -> {
                    errors = r.fieldErrors
                    generalError = if (r.fieldErrors.isEmpty()) r.message else null
                }
            }
            loading = false
        }
    }
}