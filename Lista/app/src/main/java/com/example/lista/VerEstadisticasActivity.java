package com.example.lista;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class VerEstadisticasActivity extends AppCompatActivity {

    private TextView txtEstadisticas;
    private DBHelper dbHelper;
    private String curso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_estadisticas);

        txtEstadisticas = findViewById(R.id.txtEstadisticas);
        dbHelper = new DBHelper(this);

        if(getIntent()!=null && getIntent().hasExtra("curso")) {
            curso = getIntent().getStringExtra("curso");
        } else {
            curso = "Sin nombre";
        }

        ArrayList<RegistroAsistencia> registros = dbHelper.obtenerRegistrosAsistenciaCurso(curso);
        ArrayList<Alumno> todosAlumnos = dbHelper.obtenerAlumnosCurso(curso);

        // Filtrar las fechas de las clases válidas
        Calendar cal = Calendar.getInstance();
        int yearActual = cal.get(Calendar.YEAR);

        ArrayList<String> fechasContadas = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for(RegistroAsistencia r : registros) {
            try {
                Date d = sdf.parse(r.fecha);
                if(d == null) continue;
                Calendar c = Calendar.getInstance();
                c.setTime(d);
                int y = c.get(Calendar.YEAR);
                int diaSemana = c.get(Calendar.DAY_OF_WEEK);
                // lunes(2) o martes(3) del año actual
                if(y == yearActual && (diaSemana == Calendar.TUESDAY || diaSemana == Calendar.FRIDAY)) {
                    if(!fechasContadas.contains(r.fecha)) {
                        fechasContadas.add(r.fecha);
                    }
                }
            } catch(Exception e){
                e.printStackTrace();
            }
        }

        int totalClases = fechasContadas.size();
        if(totalClases == 0) {
            txtEstadisticas.setText("No hay clases registradas.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Estadísticas del curso: ").append(curso).append("\n\n");
        sb.append("Total de clases impartidas: ").append(totalClases).append("\n\n");

        // Ajustar el tamaño de letra más pequeña para la lista de alumnos
        txtEstadisticas.setTextSize(14f);

        // Para cada alumno, calcular porcentaje de asistencia
        for(Alumno al : todosAlumnos) {
            int contadorPresente = 0;
            for(String f: fechasContadas) {
                boolean presente = false;
                for(RegistroAsistencia r: registros) {
                    if(r.fecha.equals(f) && r.identificador.equals(al.identificador)) {
                        if(r.presente) presente = true;
                        break;
                    }
                }
                if(presente) contadorPresente++;
            }
            double porcentaje = (contadorPresente * 100.0) / totalClases;
            sb.append(al.nombre)
                    .append(", porcentaje de asistencia: ")
                    .append(String.format("%.2f", porcentaje))
                    .append("%\n\n");
        }

        txtEstadisticas.setText(sb.toString());
    }
}
