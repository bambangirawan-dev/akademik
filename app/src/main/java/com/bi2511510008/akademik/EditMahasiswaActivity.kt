package com.bi2511510008.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bi2511510008.akademik.databinding.ActivityEditMahasiswaBinding
import com.bi2511510008.akademik.network.ApiClient
import com.bi2511510008.akademik.network.ApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditMahasiswaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_NIM = "extra_nim"
    }

    private lateinit var binding: ActivityEditMahasiswaBinding
    private var id = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pre-fill dari item yang diklik.
        id = intent.getIntExtra(EXTRA_ID, 0)
        binding.tvIdInfo.text = "ID: $id"
        binding.etNama.setText(intent.getStringExtra(EXTRA_NAMA) ?: "")
        binding.etNim.setText(intent.getStringExtra(EXTRA_NIM) ?: "")

        binding.btnUpdate.setOnClickListener { update() }
    }

    private fun update() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        if (id < 1) {
            Toast.makeText(this, "ID tidak valid", Toast.LENGTH_SHORT).show()
            return
        }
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
                    ApiClient.instance.updateMahasiswa(id, body)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@EditMahasiswaActivity, "Diupdate", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        ApiError.pesanHttp(response),
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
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
        binding.btnUpdate.isEnabled = !aktif
    }
}
