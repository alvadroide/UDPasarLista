package com.example.lista;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import android.app.DatePickerDialog;
import android.text.InputType;
import android.widget.EditText;

public class RegistrarAsistenciaActivity extends AppCompatActivity {
    private EditText edtFecha;
    private ListView listaAlumnos;
    private Button btnGuardar;
    private DBHelper dbHelper;
    private String cursoSeleccionado;
    private ArrayList<AlumnoAsistencia> listaAsistencia;
    private AsistenciaAdapter adapter;
    private String fechaSeleccionada;

    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_asistencia);

        edtFecha = findViewById(R.id.edtFecha);
        listaAlumnos = findViewById(R.id.listaAlumnos);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVolver = findViewById(R.id.btnVolver);
        dbHelper = new DBHelper(this);

        if (getIntent() != null && getIntent().hasExtra("curso")) {
            cursoSeleccionado = getIntent().getStringExtra("curso");
        }

        edtFecha.setInputType(InputType.TYPE_NULL); // Desactiva el teclado para el campo de fecha
        edtFecha.setOnClickListener(view -> mostrarCalendario());


        btnGuardar.setOnClickListener(view -> {
            if (fechaSeleccionada == null) {
                Toast.makeText(this, "Selecciona una fecha primero", Toast.LENGTH_SHORT).show();
                return;
            }
            for (AlumnoAsistencia aa : adapter.getLista()) {
                dbHelper.actualizarAsistenciaAlumno(cursoSeleccionado, fechaSeleccionada, aa.identificador, aa.presente, aa.atrasado);
            }
            Toast.makeText(this, "Asistencia guardada", Toast.LENGTH_SHORT).show();
            finish();
        });
        cargarUltimoRegistro();
    }



    private void cargarUltimoRegistro() {
        SimpleDateFormat sdfBD = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfDisplay = new SimpleDateFormat("dd-MM-yyyy");

        // Obtener la última fecha registrada para el curso
        String ultimaFecha = dbHelper.obtenerUltimaFechaAsistencia(cursoSeleccionado);

        if (ultimaFecha != null) {
            // Si hay registros, cargar la última fecha registrada
            fechaSeleccionada = ultimaFecha;
            edtFecha.setText(sdfDisplay.format(parseFecha(ultimaFecha)));
            cargarAsistencia();
        } else {
            // Si no hay registros, pedir al usuario que seleccione una fecha
            mostrarCalendario();
        }
    }

    private int ajustarDiaSemana(int diaSemana) {
        // Cambiar el domingo (1) al final de la semana
        return (diaSemana == Calendar.SUNDAY) ? 7 : diaSemana - 1;
    }

    private void mostrarCalendario() {
        Calendar cal = Calendar.getInstance();
        ArrayList<Integer> diasClase = dbHelper.getDiasClase(cursoSeleccionado);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    int diaSemana = ajustarDiaSemana(selectedDate.get(Calendar.DAY_OF_WEEK)); // Normaliza el día de la semana
                    if (!diasClase.contains(diaSemana)) {
                        Toast.makeText(this, "Este día no pertenece a los días de clase.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    SimpleDateFormat sdfBD = new SimpleDateFormat("yyyy-MM-dd");
                    SimpleDateFormat sdfDisplay = new SimpleDateFormat("dd-MM-yyyy");
                    fechaSeleccionada = sdfBD.format(selectedDate.getTime());
                    edtFecha.setText(sdfDisplay.format(selectedDate.getTime()));

                    cargarAsistencia();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void cargarAsistencia() {
        if (fechaSeleccionada != null) {
            listaAsistencia = dbHelper.obtenerAsistenciaDia(cursoSeleccionado, fechaSeleccionada);
            if (listaAsistencia == null || listaAsistencia.isEmpty()) {
                ArrayList<Alumno> alumnos = dbHelper.obtenerAlumnosCurso(cursoSeleccionado);
                listaAsistencia = new ArrayList<>();
                for (Alumno alumno : alumnos) {
                    listaAsistencia.add(new AlumnoAsistencia(alumno.nombre, alumno.identificador, false, false));
                }
            }
            adapter = new AsistenciaAdapter(this, listaAsistencia);
            listaAlumnos.setAdapter(adapter);
        }
    }

    private Date parseFecha(String fecha) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.parse(fecha);
        } catch (Exception e) {
            e.printStackTrace();
            return new Date(); // Retorna la fecha actual en caso de error
        }
    }
}
