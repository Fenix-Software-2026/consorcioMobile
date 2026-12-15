
package com.ispc.consorciomobile.data;

import com.ispc.consorciomobile.model.Reclamo;
import com.ispc.consorciomobile.network.ApiService;
import com.ispc.consorciomobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;

public class ReclamoRepository {

    private final ApiService apiService;

    public ReclamoRepository() {
        this(RetrofitClient.getRetrofitInstance()
                .create(ApiService.class));
    }

    public ReclamoRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    public Call<List<Reclamo>> obtenerReclamos() {
        return apiService.obtenerReclamos();
    }
}
