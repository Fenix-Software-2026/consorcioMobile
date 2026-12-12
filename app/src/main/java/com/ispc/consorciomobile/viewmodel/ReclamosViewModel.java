package com.ispc.consorciomobile.viewmodel;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ispc.consorciomobile.data.ReclamoRepository;
import com.ispc.consorciomobile.model.Reclamo;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ReclamosViewModel extends ViewModel{

    private final ReclamoRepository repository = new ReclamoRepository();
    private final MutableLiveData <List<Reclamo>> listaReclamos = new MutableLiveData<>();
    private final MutableLiveData <Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData <String> mensajeError = new MutableLiveData<>();

    // Exponemos LiveData para que la Activity pueda observarlo.

    public LiveData<List<Reclamo>> getListaReclamos() {
        return listaReclamos;
    }

    public LiveData <Boolean> getIsLoading() {
        return isLoading;
    }

   public LiveData <String> getMensajeError() {
        return mensajeError;
   }
    // Solicita los reclamos al Repository.

    public void cargarReclamos() {

        isLoading.setValue(true);

        repository.obtenerReclamos().enqueue(new Callback<List<Reclamo>>() {

            @Override
            public void onResponse(
                    Call<List<Reclamo>> call,
                    Response<List<Reclamo>> response) {

                isLoading.setValue(false);

                if (response.isSuccessful() && response.body() != null) {

                    listaReclamos.setValue(response.body());

                } else {

                    mensajeError.setValue(
                            "Error HTTP: " + response.code()
                    );
                }
            }

            @Override
            public void onFailure(
                    Call<List<Reclamo>> call,
                    @NonNull Throwable t) {

                isLoading.setValue(false);

                mensajeError.setValue(
                        "Error de conexión: " + t.getMessage()
                );
            }
        });
    }


}


