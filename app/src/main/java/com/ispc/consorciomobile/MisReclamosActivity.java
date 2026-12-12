package com.ispc.consorciomobile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ispc.consorciomobile.model.Reclamo;
import com.ispc.consorciomobile.adapter.ReclamoAdapter;
import com.ispc.consorciomobile.viewmodel.ReclamosViewModel;

import java.util.ArrayList;
import java.util.List;

public class MisReclamosActivity extends AppCompatActivity {

    private static final String TAG = "PRUEBA_RECLAMOS";
    private RecyclerView recyclerMisReclamos;
    private ReclamoAdapter reclamoAdapter;
    private Button btn_crear_reclamo_activity;
    private ReclamosViewModel viewModel;
    private boolean esAdmin;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_reclamos);

        Toast.makeText(this, "Abriendo Mis Reclamos...", Toast.LENGTH_SHORT).show();

        btn_crear_reclamo_activity = findViewById(R.id.btn_crear_reclamo_activity);
        recyclerMisReclamos = findViewById(R.id.recyclerMisReclamos);
        esAdmin = getIntent().getBooleanExtra("ES_ADMIN", false);
        recyclerMisReclamos.setLayoutManager(new LinearLayoutManager(this));

        // Mostrar u ocultar botón según el rol
        btn_crear_reclamo_activity.setVisibility(
                esAdmin ? View.GONE : View.VISIBLE
        );

        // Inicializar Adapter
        reclamoAdapter = new ReclamoAdapter(
                this,
                new ArrayList<>(),
                esAdmin
        );
        recyclerMisReclamos.setAdapter(reclamoAdapter);

        //Inicializa el viewmodel
        viewModel = new ViewModelProvider(this)
                .get(ReclamosViewModel.class);

        observarViewModel();

        btn_crear_reclamo_activity.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MisReclamosActivity.this, CrearReclamoActivity.class);
                startActivity(intent);
            }
        });

        // Salimos del panel para volver a la pantalla anterior.
        TextView btnVolver = findViewById(R.id.btnVolverBarra);
        btnVolver.setOnClickListener(view -> finish());

        // Titulo barra
        TextView txtTituloBarra = findViewById(R.id.txtTituloBarra);
        txtTituloBarra.setText("Mis Reclamos");
    }

    private void observarViewModel() {

        viewModel.getListaReclamos().observe(this, reclamos -> {

            if (reclamos != null) {
                reclamoAdapter.actualizarLista(reclamos);

                Log.d(TAG, "Reclamos recibidos: " + reclamos.size());
            }
        });

        viewModel.getMensajeError().observe(this, mensaje -> {

            if (mensaje != null) {
                Toast.makeText(
                        this,
                        mensaje,
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        viewModel.getIsLoading().observe(this, cargando -> {

        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.cargarReclamos();
        }
    }
}






