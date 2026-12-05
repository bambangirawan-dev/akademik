package com.bi2511510008.akademik

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bi2511510008.akademik.databinding.ItemMahasiswaBinding
import com.bi2511510008.akademik.model.Mahasiswa

class MahasiswaAdapter(
    private var items: MutableList<Mahasiswa>,
    private val onItemClick: (Mahasiswa) -> Unit,
    private val onEdit: (Mahasiswa) -> Unit,
    private val onHapus: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemMahasiswaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMahasiswaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mhs = items[position]
        with(holder.binding) {
            tvNama.text = mhs.nama
            tvNim.text = "NIM: ${mhs.nim}"
            tvJurusan.text = "Jurusan: ${mhs.jurusan ?: "-"}"

            root.setOnClickListener { onItemClick(mhs) }
            btnEdit.setOnClickListener { onEdit(mhs) }
            btnHapus.setOnClickListener { onHapus(mhs) }
        }
    }

    fun updateData(baru: List<Mahasiswa>) {
        items = baru.toMutableList()
        notifyDataSetChanged()
    }
}
