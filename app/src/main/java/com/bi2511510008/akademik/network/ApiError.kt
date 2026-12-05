package com.bi2511510008.akademik.network

import com.google.gson.Gson
import com.bi2511510008.akademik.model.MahasiswaDetailResponse
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Kumpulan helper supaya pesan gagal di semua layar seragam
 * dan selalu memakai `message` dari errorBody, bukan sekadar "Not Found".
 */
object ApiError {

    /** Ambil field "message" dari errorBody; kalau gagal parse pakai pesan HTTP bawaan. */
    fun pesanHttp(response: Response<*>): String {
        val raw = try {
            response.errorBody()?.string()
        } catch (e: IOException) {
            null
        }

        val pesan = raw?.takeIf { it.isNotBlank() }?.let {
            try {
                Gson().fromJson(it, MahasiswaDetailResponse::class.java)?.message
            } catch (e: Exception) {
                null
            }
        } ?: response.message().ifBlank { "terjadi kesalahan" }

        return "Gagal (${response.code()}): $pesan"
    }

    /** Bedakan timeout vs gagal terhubung (IP salah / server mati) vs error lain. */
    fun pesanException(e: Throwable): String = when (e) {
        is SocketTimeoutException ->
            "Timeout: server tidak merespons dalam 10 detik."
        is ConnectException, is UnknownHostException ->
            "Gagal terhubung: cek BASE_URL/IP, server Apache & MySQL mungkin mati."
        is IOException ->
            "Gagal terhubung: ${e.message ?: "jaringan bermasalah"}"
        else ->
            "Error: ${e.message ?: e.javaClass.simpleName}"
    }
}
