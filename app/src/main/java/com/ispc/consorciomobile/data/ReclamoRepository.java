package com.ispc.consorciomobile.data;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.ispc.consorciomobile.model.Reclamo;
import com.ispc.consorciomobile.network.RetrofitClient;
import com.ispc.consorciomobile.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ReclamoRepository {

    private final ApiService apiService;

    public ReclamoRepository (){
        apiService = RetrofitClient
                .getRetrofitInstance()
                .create(ApiService.class);
    }

    public Call<List<Reclamo>> obtenerReclamos(){
        return apiService.obtenerReclamos();
    }



    public void obtenerReclamos(
            MutableLiveData<List<Reclamo>> listaReclamos,
            MutableLiveData<String> mensajeError,
            MutableLiveData<Boolean> isLoading
    ) {

        isLoading.setValue(true);

        ApiService apiService = RetrofitClient
                .getRetrofitInstance()
                .create(ApiService.class);

        apiService.obtenerReclamos().enqueue(
                new Callback<List<Reclamo>>() {

                    @Override
                    public void onResponse(
                            Call<List<Reclamo>> call,
                            Response<List<Reclamo>> response
                    ) {

                        isLoading.setValue(false);

                        if (response.isSuccessful() && response.body() != null) {

                            List<Reclamo> misReclamos = response.body();

                            listaReclamos.setValue(misReclamos);

                            for (Reclamo r : misReclamos) {
                                Log.d("PRUEBA_RECLAMOS",
                                        "ID: " + r.getId()
                                                + " | Título: " + r.getTitulo()
                                                + " | Estado: " + r.getEstado());
                            }

                        } else {

                            Log.e("PRUEBA_RECLAMOS",
                                    "Error HTTP: " + response.code());

                            mensajeError.setValue(
                                    "Error HTTP: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Reclamo>> call,
                            Throwable t
                    ) {

                        isLoading.setValue(false);

                        Log.e("PRUEBA_RECLAMOS",
                                "Error de red", t);

                        mensajeError.setValue(
                                "Falló la conexión: " + t.getMessage()
                        );
                    }
                });
    }

}
