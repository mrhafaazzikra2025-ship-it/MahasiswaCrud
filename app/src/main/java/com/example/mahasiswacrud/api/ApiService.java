package com.example.mahasiswacrud.api;

import com.example.mahasiswacrud.model.Mahasiswa;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface ApiService {

    @GET("read.php")
    Call<List<Mahasiswa>> getAllMahasiswa();

    @POST("create.php")
    Call<Map<String, String>> createMahasiswa(@Body Mahasiswa mahasiswa);

    @PUT("update.php")
    Call<Map<String, String>> updateMahasiswa(@Body Mahasiswa mahasiswa);

    @DELETE("delete.php")
    Call<Map<String, String>> deleteMahasiswa(@Body Mahasiswa mahasiswa);
}
