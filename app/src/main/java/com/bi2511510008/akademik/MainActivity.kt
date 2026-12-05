package com.bi2511510008.akademik

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bi2511510008.akademik.databinding.ActivityMainBinding
import com.bi2511510008.akademik.model.Mahasiswa
import com.bi2511510008.akademik.network.ApiClient
import com.bi2511510008.akademik.network.ApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MahasiswaAdapter

    /** Dipakai POST/PUT: begitu form selesai dengan RESULT_OK, list di-refresh. */
    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) loadData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        binding.btnUjiKoneksi.setOnClickListener { ujiKoneksi() }

        binding.btnTambah.setOnClickListener {
            formLauncher.launch(Intent(this, TambahMahasiswaActivity::class.java))
        }

        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            if (keyword.isEmpty()) {
                Toast.makeText(this, "Isi kata kunci dulu", Toast.LENGTH_SHORT).show()
            } else {
                loadData(keyword)
            }
        }

        binding.btnReset.setOnClickListener {
            binding.etSearch.setText("")
            loadData()
        }

        loadData()
    }

    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            mutableListOf(),
            onItemClick = { tampilkanDetail(it.id) },
            onEdit = { bukaFormEdit(it) },
            onHapus = { konfirmasiHapus(it) }
        )
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }

    // ---------------------------------------------------------- 3.1 Uji Koneksi

    private fun ujiKoneksi() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvStatus.setTextColor(Color.parseColor("#616161"))
        binding.tvStatus.text = "Status: menghubungi server..."

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.getDaftarMahasiswa()
                }

                if (response.isSuccessful) {
                    val jumlah = response.body()?.data?.size ?: 0
                    binding.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
                    binding.tvStatus.text = "Terhubung (HTTP 200) - $jumlah data"
                } else {
                    binding.tvStatus.setTextColor(Color.parseColor("#C62828"))
                    binding.tvStatus.text = ApiError.pesanHttp(response)
                }
            } catch (e: Exception) {
                binding.tvStatus.setTextColor(Color.parseColor("#C62828"))
                binding.tvStatus.text = ApiError.pesanException(e)
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // ------------------------------------------------- 3.2 GET list + search

    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiClient.instance.getDaftarMahasiswa()
                    } else {
                        ApiClient.instance.searchMahasiswa(keyword)
                    }
                }

                if (response.isSuccessful) {
                    val data = response.body()?.data ?: emptyList()
                    adapter.updateData(data)
                    binding.tvEmpty.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
                    binding.tvEmpty.text =
                        if (keyword.isNullOrEmpty()) "Belum ada data"
                        else "Tidak ada hasil untuk \"$keyword\""
                } else {
                    adapter.updateData(emptyList())
                    toast(ApiError.pesanHttp(response))
                }
            } catch (e: Exception) {
                adapter.updateData(emptyList())
                toast(ApiError.pesanException(e))
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // ------------------------------------------------------ 3.2 Detail ?id=

    private fun tampilkanDetail(id: Int) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.getDetailMahasiswa(id)
                }

                if (response.isSuccessful) {
                    val mhs = response.body()?.data
                    if (mhs == null) {
                        toast("Data detail kosong")
                    } else {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("Detail Mahasiswa")
                            .setMessage(
                                "ID         : ${mhs.id}\n" +
                                "Nama       : ${mhs.nama}\n" +
                                "NIM        : ${mhs.nim}\n" +
                                "Jurusan ID : ${mhs.jurusanId ?: "-"}\n" +
                                "Jurusan    : ${mhs.jurusan ?: "-"}\n" +
                                "Dibuat     : ${mhs.createdAt ?: "-"}"
                            )
                            .setPositiveButton("Tutup", null)
                            .show()
                    }
                } else {
                    toast(ApiError.pesanHttp(response))
                }
            } catch (e: Exception) {
                toast(ApiError.pesanException(e))
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // ----------------------------------------------------------- 3.4 Edit

    private fun bukaFormEdit(mhs: Mahasiswa) {
        val intent = Intent(this, EditMahasiswaActivity::class.java).apply {
            putExtra(EditMahasiswaActivity.EXTRA_ID, mhs.id)
            putExtra(EditMahasiswaActivity.EXTRA_NAMA, mhs.nama)
            putExtra(EditMahasiswaActivity.EXTRA_NIM, mhs.nim)
        }
        formLauncher.launch(intent)
    }

    // ---------------------------------------------------------- 3.4 Hapus

    private fun konfirmasiHapus(mhs: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage("Hapus data ${mhs.nama} (NIM ${mhs.nim})?")
            .setPositiveButton("Hapus") { _, _ -> hapusMahasiswa(mhs.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusMahasiswa(id: Int) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.deleteMahasiswa(id)
                }

                if (response.isSuccessful) {
                    toast("Dihapus")
                    loadData()
                } else {
                    toast(ApiError.pesanHttp(response))
                }
            } catch (e: Exception) {
                toast(ApiError.pesanException(e))
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun toast(pesan: String) =
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
}
