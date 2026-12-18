package com.example.bangunku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.AuthRepository
import com.example.bangunku.data.HasilDaftar
import com.example.bangunku.data.HasilMasuk
import com.example.bangunku.data.PenggunaAktif
import com.example.bangunku.data.ValidasiForm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Status sesi seluruh aplikasi: sedang dicek, belum login, atau sudah login. */
sealed interface StatusSesi {
    data object Memeriksa : StatusSesi
    data object BelumMasuk : StatusSesi
    data class Masuk(val pengguna: PenggunaAktif) : StatusSesi
}

data class LoginUiState(
    val email: String = "",
    val kataSandi: String = "",
    val tampilkanKataSandi: Boolean = false,
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
)

data class RegistrasiUiState(
    val nama: String = "",
    val email: String = "",
    val kataSandi: String = "",
    val ulangiKataSandi: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val kataSandiError: String? = null,
    val ulangiError: String? = null,
    val pesanUmum: String? = null,
    val sedangMemuat: Boolean = false,
)

/** Menyimpan state layar Login dan Registrasi, serta status sesi untuk navigasi. */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _statusSesi = MutableStateFlow<StatusSesi>(StatusSesi.Memeriksa)
    val statusSesi: StateFlow<StatusSesi> = _statusSesi.asStateFlow()

    private val _login = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _login.asStateFlow()

    private val _registrasi = MutableStateFlow(RegistrasiUiState())
    val registrasiState: StateFlow<RegistrasiUiState> = _registrasi.asStateFlow()

    init {
        // Saat aplikasi dibuka: cek sesi Firebase Auth yang tersimpan.
        viewModelScope.launch {
            _statusSesi.value = try {
                repository.pulihkanSesi()?.let { StatusSesi.Masuk(it) } ?: StatusSesi.BelumMasuk
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusSesi.BelumMasuk
            }
        }
    }

    // ---------- Login ----------

    fun onLoginEmailChange(nilai: String) =
        _login.update { it.copy(email = nilai, pesanError = null) }

    fun onLoginKataSandiChange(nilai: String) =
        _login.update { it.copy(kataSandi = nilai, pesanError = null) }

    fun onToggleTampilkanKataSandi() =
        _login.update { it.copy(tampilkanKataSandi = !it.tampilkanKataSandi) }

    fun onLoginClick() {
        val s = _login.value
        if (s.sedangMemuat) return
        if (s.email.isBlank() || s.kataSandi.isEmpty()) {
            _login.update { it.copy(pesanError = "Email dan kata sandi wajib diisi") }
            return
        }
        _login.update { it.copy(sedangMemuat = true, pesanError = null) }
        viewModelScope.launch {
            val hasil = try {
                repository.masuk(s.email, s.kataSandi)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                HasilMasuk.Gagal("Terjadi kesalahan. Coba lagi.")
            }
            when (hasil) {
                is HasilMasuk.Sukses -> {
                    _login.value = LoginUiState() // kosongkan form (termasuk kata sandi)
                    _statusSesi.value = StatusSesi.Masuk(hasil.pengguna)
                }
                HasilMasuk.KredensialSalah -> _login.update {
                    it.copy(sedangMemuat = false, pesanError = "Email atau kata sandi salah")
                }
                is HasilMasuk.Gagal -> _login.update {
                    it.copy(sedangMemuat = false, pesanError = hasil.pesan)
                }
            }
        }
    }

    // ---------- Registrasi ----------

    fun onNamaChange(nilai: String) =
        _registrasi.update { it.copy(nama = nilai, namaError = null, pesanUmum = null) }

    fun onRegistrasiEmailChange(nilai: String) =
        _registrasi.update { it.copy(email = nilai, emailError = null, pesanUmum = null) }

    fun onRegistrasiKataSandiChange(nilai: String) =
        _registrasi.update { it.copy(kataSandi = nilai, kataSandiError = null, pesanUmum = null) }

    fun onUlangiKataSandiChange(nilai: String) =
        _registrasi.update { it.copy(ulangiKataSandi = nilai, ulangiError = null, pesanUmum = null) }

    fun onDaftarClick() {
        val s = _registrasi.value
        if (s.sedangMemuat) return

        val namaError = ValidasiForm.validasiNama(s.nama)
        val emailError = ValidasiForm.validasiEmail(s.email)
        val kataSandiError = ValidasiForm.validasiKataSandi(s.kataSandi)
        val ulangiError = ValidasiForm.validasiUlangiKataSandi(s.kataSandi, s.ulangiKataSandi)
        if (listOf(namaError, emailError, kataSandiError, ulangiError).any { it != null }) {
            _registrasi.update {
                it.copy(
                    namaError = namaError,
                    emailError = emailError,
                    kataSandiError = kataSandiError,
                    ulangiError = ulangiError,
                )
            }
            return
        }

        _registrasi.update { it.copy(sedangMemuat = true, pesanUmum = null) }
        viewModelScope.launch {
            val hasil = try {
                repository.daftar(s.nama, s.email, s.kataSandi)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                HasilDaftar.Gagal("Terjadi kesalahan. Coba lagi.")
            }
            when (hasil) {
                is HasilDaftar.Sukses -> {
                    _registrasi.value = RegistrasiUiState()
                    _statusSesi.value = StatusSesi.Masuk(hasil.pengguna)
                }
                HasilDaftar.EmailSudahAda -> _registrasi.update {
                    it.copy(sedangMemuat = false, emailError = "Email sudah terdaftar")
                }
                is HasilDaftar.Gagal -> _registrasi.update {
                    it.copy(sedangMemuat = false, pesanUmum = hasil.pesan)
                }
            }
        }
    }

    // ---------- Logout ----------

    fun keluar() {
        viewModelScope.launch {
            repository.keluar()
            _statusSesi.value = StatusSesi.BelumMasuk
        }
    }

    companion object {
        /** Pabrik ViewModel manual (karena tidak pakai Hilt). */
        fun factory(repository: AuthRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { AuthViewModel(repository) }
        }
    }
}