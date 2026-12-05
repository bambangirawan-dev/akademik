package com.bi2511510008.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bi2511510008.akademik.databinding.ActivityTambahMahasiswaBinding
import com.bi2511510008.akademik.network.ApiClient
import com.bi2511510008.akademik.network.ApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TambahMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahMahasiswaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSimpan.setOnClickListener { simpan() }
    }

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        // Validasi client: form TIDAK ditutup kalau gagal.
        if (nama.isEmpty()) {
            binding.etNama.error = "Nama wajib diisi"
            return
        }
        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            return
        }
        val jurusan = jurusanId.toIntOrNull()
        if (jurusan == null || jurusan < 1) {
            binding.etJurusanId.error = "Jurusan ID harus angka"
            return
        }

        loading(true)

        lifecycleScope.launch {
            try {
                val body = mapOf<String, Any>(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusan
                )

                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.addMahasiswa(body)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@TambahMahasiswaActivity, "Tersimpan", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        ApiError.pesanHttp(response),
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    ApiError.pesanException(e),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading(false)
            }
        }
    }

    private fun loading(aktif: Boolean) {
        binding.progressBar.visibility = if (aktif) View.VISIBLE else View.GONE
        binding.btnSimpan.isEnabled = !aktif
    }
}
