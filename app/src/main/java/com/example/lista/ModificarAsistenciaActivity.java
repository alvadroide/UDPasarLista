package com.example.lista;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ModificarAsistenciaActivity extends AppCompatActivity {
    private TextView txtFecha;
    private ListView listaAlumnos;
    private Button btnGuardar;
    private DBHelper dbHelper;
    private String cursoSeleccionado;
    private String fechaSeleccionada;
    private ArrayList<AlumnoAsistencia> listaAsistencia;
    private AsistenciaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modificar_asistencia);

        txtFecha = findViewById(R.id.txtFecha);
        listaAlumnos = findViewById(R.id.listaAlumnos);
        btnGuardar = findViewById(R.id.btnGuardar);
        dbHelper = new DBHelper(this);

        if(getIntent()!=null && getIntent().hasExtra("curso") && getIntent().hasExtra("fecha")){
            cursoSeleccionado = getIntent().getStringExtra("curso");
            fechaSeleccionada = getIntent().getStringExtra("fecha");
        } else {
            Toast.makeText(this, "Faltan datos", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        txtFecha.setText(formatearFecha(fechaSeleccionada));

        listaAsistencia = dbHelper.obtenerAsistenciaFecha(cursoSeleccionado, fechaSeleccionada);

        adapter = new AsistenciaAdapter(this, listaAsistencia);
        listaAlumnos.setAdapter(adapter);

        btnGuardar.setOnClickListener(view -> {
            for (AlumnoAsistencia aa : adapter.getLista()) {
                dbHelper.actualizarAsistenciaAlumno(cursoSeleccionado, fechaSeleccionada, aa.identificador, aa.presente, aa.atrasado);
            }
            Toast.makeText(ModificarAsistenciaActivity.this, "Asistencia modificada", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private String formatearFecha(String fechaYYYYMMDD) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat sdfDia = new SimpleDateFormat("EEEE d 'de' MMMM", Locale.getDefault());
            Date date = sdf.parse(fechaYYYYMMDD);
            return sdfDia.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return fechaYYYYMMDD;
        }
    }
}
