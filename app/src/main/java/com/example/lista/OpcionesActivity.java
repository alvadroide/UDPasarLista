package com.example.lista;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;

public class OpcionesActivity extends AppCompatActivity {

    private Button btnRegistrarAsistencia, btnModificarAsistencia, btnVerEstadisticas, btnExportar, btnBorrarCurso;
    private String cursoSeleccionado;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_options);

        // Inicializar botones
        btnRegistrarAsistencia = findViewById(R.id.btnRegistrarAsistencia);
        btnModificarAsistencia = findViewById(R.id.btnModificarAsistencia);
        btnVerEstadisticas = findViewById(R.id.btnVerEstadisticas);
        btnExportar = findViewById(R.id.btnExportar);
        btnBorrarCurso = findViewById(R.id.btnBorrarCurso);

        dbHelper = new DBHelper(this);

        if (getIntent() != null && getIntent().hasExtra("curso")) {
            cursoSeleccionado = getIntent().getStringExtra("curso");
        } else {
            cursoSeleccionado = "Sin nombre";
        }

        // Configurar eventos de los botones
        btnRegistrarAsistencia.setOnClickListener(view -> registrarAsistencia());

        btnModificarAsistencia.setOnClickListener(view -> modificarAsistencia());

        btnVerEstadisticas.setOnClickListener(view -> {
            Intent intent = new Intent(OpcionesActivity.this, VerEstadisticasActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            startActivity(intent);
        });

        btnExportar.setOnClickListener(v -> {
            Intent intent = new Intent(OpcionesActivity.this, ExportarAsistenciaActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            startActivity(intent);
        });

        // Configurar evento para borrar curso
        btnBorrarCurso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(OpcionesActivity.this)
                        .setTitle("Confirmar borrado")
                        .setMessage("¿Estás seguro de borrar el curso? Esta acción no se puede deshacer.")
                        .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dbHelper.borrarCurso(cursoSeleccionado);
                                Toast.makeText(OpcionesActivity.this, "Curso borrado", Toast.LENGTH_SHORT).show();

                                // Regresar a la lista de cursos
                                Intent intent = new Intent(OpcionesActivity.this, SeleccionarCursoActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }

    private void registrarAsistencia() {
        String ultimaFecha = dbHelper.obtenerUltimaFechaAsistencia(cursoSeleccionado);
        if (ultimaFecha != null) {
            Intent intent = new Intent(this, RegistrarAsistenciaActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            intent.putExtra("fecha", ultimaFecha);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, RegistrarAsistenciaActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            startActivity(intent);
        }
    }

    private void modificarAsistencia() {
        ArrayList<String> fechas = dbHelper.obtenerFechasConAsistencia(cursoSeleccionado);
        if (fechas.isEmpty()) {
            Toast.makeText(this, "No hay asistencias registradas.", Toast.LENGTH_LONG).show();
            return;
        }

        CharSequence[] items = fechas.toArray(new CharSequence[0]);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Seleccione una fecha");
        builder.setItems(items, (dialog, which) -> {
            String fechaSeleccionada = fechas.get(which);
            Intent intent = new Intent(OpcionesActivity.this, ModificarAsistenciaActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            intent.putExtra("fecha", fechaSeleccionada);
            startActivity(intent);
        });
        builder.show();
    }
}
