package com.example.lista;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class VerEstadisticasActivity extends AppCompatActivity {

    private TextView txtEstadisticas;
    private DBHelper dbHelper;
    private String curso;
    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_estadisticas);

        txtEstadisticas = findViewById(R.id.txtEstadisticas);
        btnVolver = findViewById(R.id.btnVolver); // Botón "Volver"
        dbHelper = new DBHelper(this);

        if (getIntent() != null && getIntent().hasExtra("curso")) {
            curso = getIntent().getStringExtra("curso");
        } else {
            curso = "Sin nombre";
        }

        ArrayList<RegistroAsistencia> registros = dbHelper.obtenerRegistrosAsistenciaCurso(curso);
        ArrayList<Alumno> todosAlumnos = dbHelper.obtenerAlumnosCurso(curso);

        // Obtener los días configurados para las clases
        ArrayList<Integer> diasClase = dbHelper.getDiasClase(curso);

        // Filtrar las fechas de las clases válidas
        ArrayList<String> fechasContadas = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (RegistroAsistencia r : registros) {
            try {
                Date d = sdf.parse(r.fecha);
                if (d == null) continue;
                Calendar c = Calendar.getInstance();
                c.setTime(d);
                int diaSemana = ajustarDiaSemana(c.get(Calendar.DAY_OF_WEEK)); // Normaliza el día de la semana
                if (diasClase.contains(diaSemana)) {
                    if (!fechasContadas.contains(r.fecha)) {
                        fechasContadas.add(r.fecha);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        int totalClases = fechasContadas.size();

        // Configurar el comportamiento del botón "Volver"
        btnVolver.setOnClickListener(v -> finish());

        if (totalClases == 0) {
            txtEstadisticas.setText("No hay clases registradas.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Estadísticas del curso: ").append(curso).append("\n\n");
        sb.append("Total de clases impartidas: ").append(totalClases).append("\n\n");

        txtEstadisticas.setTextSize(14f);

        for (Alumno al : todosAlumnos) {
            int contadorPresente = 0;
            for (String f : fechasContadas) {
                boolean presente = false;
                for (RegistroAsistencia r : registros) {
                    if (r.fecha.equals(f) && r.identificador.equals(al.identificador)) {
                        if (r.presente) presente = true;
                        break;
                    }
                }
                if (presente) contadorPresente++;
            }
            double porcentaje = (contadorPresente * 100.0) / totalClases;
            sb.append(al.nombre)
                    .append(", porcentaje de asistencia: ")
                    .append(String.format("%.2f", porcentaje))
                    .append("%\n\n");
        }

        txtEstadisticas.setText(sb.toString());
    }

    // Método para ajustar el día de la semana
    private int ajustarDiaSemana(int diaSemana) {
        // Cambiar el domingo (1) al final de la semana
        return (diaSemana == Calendar.SUNDAY) ? 7 : diaSemana - 1;
    }
}
