package com.bi2511510008.akademik.model

import com.google.gson.annotations.SerializedName

/** Response untuk endpoint yang mengembalikan LIST (GET semua / GET ?search=). */
data class MahasiswaResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<Mahasiswa>?
)

/** Response untuk endpoint yang mengembalikan SATU OBJEK (GET ?id=, POST, PUT, DELETE). */
data class MahasiswaDetailResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: Mahasiswa?
)
