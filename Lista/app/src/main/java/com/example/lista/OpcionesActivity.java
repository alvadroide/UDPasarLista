package com.example.lista;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import android.view.View;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class OpcionesActivity extends AppCompatActivity {

    private Button btnRegistrarAsistencia, btnModificarAsistencia, btnVerEstadisticas, btnExportar;
    private String cursoSeleccionado;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_options);

        btnRegistrarAsistencia = findViewById(R.id.btnRegistrarAsistencia);
        btnModificarAsistencia = findViewById(R.id.btnModificarAsistencia);
        btnVerEstadisticas = findViewById(R.id.btnVerEstadisticas);
        btnExportar = findViewById(R.id.btnExportar);

        dbHelper = new DBHelper(this);

        if(getIntent()!=null && getIntent().hasExtra("curso")){
            cursoSeleccionado = getIntent().getStringExtra("curso");
        } else {
            cursoSeleccionado = "Sin nombre";
        }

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
    }

    private void registrarAsistencia() {
        Calendar cal = Calendar.getInstance();
        int diaSemana = cal.get(Calendar.DAY_OF_WEEK);
        if(diaSemana == Calendar.MONDAY || diaSemana == Calendar.TUESDAY || diaSemana == Calendar.FRIDAY){
            String fechaHoy = obtenerFechaActual();
            if(dbHelper.existeAsistenciaParaFecha(cursoSeleccionado, fechaHoy)){
                Toast.makeText(this, "Ya se registró asistencia hoy. Use modificar.", Toast.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(this, RegistrarAsistenciaActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Hoy no se puede registrar asistencia (solo lunes, martes y viernes)", Toast.LENGTH_LONG).show();
        }
    }

    private void modificarAsistencia() {
        ArrayList<String> fechas = dbHelper.obtenerFechasConAsistencia(cursoSeleccionado);
        if(fechas.isEmpty()){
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

    private String obtenerFechaActual() {
        Date hoy = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(hoy);
    }
}
