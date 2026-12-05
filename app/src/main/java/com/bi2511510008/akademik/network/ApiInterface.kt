package com.bi2511510008.akademik.network

import com.bi2511510008.akademik.model.MahasiswaDetailResponse
import com.bi2511510008.akademik.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiInterface {

    /** GET api/mahasiswa.php */
    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<MahasiswaResponse>

    /** GET api/mahasiswa.php?search=<nama/NIM> */
    @GET("mahasiswa.php")
    suspend fun searchMahasiswa(@Query("search") keyword: String): Response<MahasiswaResponse>

    /** GET api/mahasiswa.php?id=<id> -> data berupa object, bukan list. */
    @GET("mahasiswa.php")
    suspend fun getDetailMahasiswa(@Query("id") id: Int): Response<MahasiswaDetailResponse>

    /** POST api/mahasiswa.php body {"nama","nim","jurusan_id"} */
    @POST("mahasiswa.php")
    suspend fun addMahasiswa(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<MahasiswaDetailResponse>

    /** PUT api/mahasiswa.php?id=<id> */
    @PUT("mahasiswa.php")
    suspend fun updateMahasiswa(
        @Query("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<MahasiswaDetailResponse>

    /** DELETE api/mahasiswa.php?id=<id> */
    @DELETE("mahasiswa.php")
    suspend fun deleteMahasiswa(@Query("id") id: Int): Response<MahasiswaDetailResponse>
}
