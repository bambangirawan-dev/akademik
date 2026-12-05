package com.bi2511510008.akademik.model

import com.google.gson.annotations.SerializedName

/**
 * Satu baris mahasiswa hasil JOIN dengan tabel jurusan.
 * Server mengirim `jurusan` berupa nama jurusan, bukan ID.
 */
data class Mahasiswa(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("nim") val nim: String,
    @SerializedName("jurusan_id") val jurusanId: Int?,
    @SerializedName("jurusan") val jurusan: String?,
    @SerializedName("created_at") val createdAt: String?
)
