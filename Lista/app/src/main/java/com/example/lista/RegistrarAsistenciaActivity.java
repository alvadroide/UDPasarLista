package com.example.lista;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import android.app.DatePickerDialog;
import android.text.InputType;
import android.widget.DatePicker;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_asistencia);
        edtFecha = findViewById(R.id.edtFecha);
        listaAlumnos = findViewById(R.id.listaAlumnos);
        btnGuardar = findViewById(R.id.btnGuardar);
        dbHelper = new DBHelper(this);

        if (getIntent() != null && getIntent().hasExtra("curso")) {
            cursoSeleccionado = getIntent().getStringExtra("curso");
        }

        // Configurar EditText para que abra el DatePickerDialog
        edtFecha.setInputType(InputType.TYPE_NULL); // Desactiva el teclado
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
    }

    private void mostrarCalendario() {
        Calendar cal = Calendar.getInstance();
        int anio = cal.get(Calendar.YEAR);
        int mes = cal.get(Calendar.MONTH);
        int dia = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    int diaSemana = selectedDate.get(Calendar.DAY_OF_WEEK);
                    if (diaSemana != Calendar.TUESDAY && diaSemana != Calendar.FRIDAY) {
                        Toast.makeText(this, "Solo puedes seleccionar martes o viernes", Toast.LENGTH_LONG).show();
                        return;
                    }

                    SimpleDateFormat sdfDisplay = new SimpleDateFormat("dd-MM-yyyy");
                    SimpleDateFormat sdfBD = new SimpleDateFormat("yyyy-MM-dd");
                    fechaSeleccionada = sdfBD.format(selectedDate.getTime());
                    edtFecha.setText(sdfDisplay.format(selectedDate.getTime()));

                    cargarAsistencia();
                },
                anio,
                mes,
                dia
        );

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // Limita fechas futuras
        datePickerDialog.show();
    }

    private void cargarAsistencia() {
        if (fechaSeleccionada != null) {
            listaAsistencia = dbHelper.obtenerAsistenciaDia(cursoSeleccionado, fechaSeleccionada);
            adapter = new AsistenciaAdapter(this, listaAsistencia);
            listaAlumnos.setAdapter(adapter);
        }
    }
}