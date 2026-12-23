package com.example.hemostock.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemostock.R
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.ui.theme.HsColors
import com.example.hemostock.viewmodel.LoginViewModel
import com.example.hemostock.viewmodel.RegisterViewModel

@Composable
fun HalamanLogin(onLoggedIn: () -> Unit, onRegister: () -> Unit) {
    val c = appContainer()
    val vm: LoginViewModel = viewModel(factory = vmFactory { LoginViewModel(c.repositoryAuth, c.session) })
    val notice by vm.notice.collectAsState()
    var showPassword by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.jarak_xl), vertical = dimensionResource(R.dimen.jarak_xxl)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Filled.WaterDrop,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_logo)),
        )
        Text(
            stringResource(R.string.hemostock),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(stringResource(R.string.manajemen_stok_kantong_darah), color = HsColors.textSecondary)
        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_sm)))
        Text(stringResource(R.string.masuk), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_xxl)))

        notice?.let {
            PesanBanner(it, Modifier.padding(bottom = dimensionResource(R.dimen.jarak_md)))
        }

        vm.error?.let { PesanBanner(it, Modifier.padding(bottom = dimensionResource(R.dimen.jarak_md))) }
        HsTextField(
            value = vm.username,
            onValueChange = vm::onUsername,
            label = stringResource(R.string.akun),
            error = vm.usernameError,
            enabled = !vm.loading,
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_sm)))
        HsTextField(
            value = vm.password,
            onValueChange = vm::onPassword,
            label = stringResource(R.string.kata_sandi),
            error = vm.passwordError,
            enabled = !vm.loading,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (showPassword) stringResource(R.string.sembunyikan_kata_sandi) else stringResource(R.string.tampilkan_kata_sandi),
                    )
                }
            },
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_md)))
        PrimaryButton(text = stringResource(R.string.masuk), loading = vm.loading, onClick = { vm.submit(onLoggedIn) })
        TextButton(onClick = onRegister, enabled = !vm.loading) {
            Text(stringResource(R.string.belum_punya_akun_registrasi))
        }
    }
}

@Composable
fun HalamanSplash(onLoggedIn: () -> Unit, onNeedLogin: () -> Unit) {
    val c = appContainer()
    LaunchedEffect(Unit) {
        if (!c.tokenManager.hasSession) {
            onNeedLogin()
            return@LaunchedEffect
        }
        when (val r = c.repositoryAuth.restoreSession()) {
            is ApiResult.Success -> onLoggedIn()
            is ApiResult.Failure -> {
                if (r.message.isNotBlank() && c.session.notice.value == null) c.session.showNotice(r.message)
                onNeedLogin()
            }
        }
    }
    LoadingBox()
}

@Composable
fun HalamanRegister(onRegistered: () -> Unit, onBackToLogin: () -> Unit) {
    val c = appContainer()
    val vm: RegisterViewModel = viewModel(factory = vmFactory { RegisterViewModel(c.repositoryAuth, c.session) })
    var showPassword by remember { mutableStateOf(false) }
    val transform = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.jarak_xl), vertical = dimensionResource(R.dimen.jarak_xxl)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.registrasi), fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onBackToLogin, enabled = !vm.loading) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.kembali_ke_login))
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_lg)))

        vm.generalError?.let { PesanBanner(it, Modifier.padding(bottom = dimensionResource(R.dimen.jarak_md))) }
        HsTextField(vm.nama, vm::onNama, "Nama", error = vm.errors["nama"], enabled = !vm.loading)
        HsTextField(vm.username, vm::onUsername, "Akun", error = vm.errors["username"], enabled = !vm.loading)
        HsTextField(
            vm.password, vm::onPassword, stringResource(R.string.kata_sandi),
            error = vm.errors["password"], enabled = !vm.loading, visualTransformation = transform,
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (showPassword) stringResource(R.string.sembunyikan_kata_sandi) else stringResource(R.string.tampilkan_kata_sandi),
                    )
                }
            },
        )
        HsTextField(
            vm.konfirmasi, vm::onKonfirmasi, stringResource(R.string.konfirmasi_kata_sandi),
            error = vm.errors["konfirmasi_password"], enabled = !vm.loading, visualTransformation = transform,
        )

        Text(stringResource(R.string.akun_baru_otomatis_menjadi_petugas), color = HsColors.textSecondary, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.jarak_xs)))
        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_md)))
        PrimaryButton(text = stringResource(R.string.daftar), loading = vm.loading, onClick = { vm.submit(onRegistered) })
        TextButton(onClick = onBackToLogin, enabled = !vm.loading) { Text(stringResource(R.string.sudah_punya_akun_masuk)) }
    }
}