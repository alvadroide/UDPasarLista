package com.example.lista;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import android.view.View;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Button btnImportarCSV, btnSeleccionarCurso;
    private DBHelper dbHelper;
    private String nombreCursoActual;

    private final ActivityResultLauncher<Intent> openDocumentLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null && nombreCursoActual != null) {
                        importarCSVDesdeUri(nombreCursoActual, uri);
                    } else {
                        Toast.makeText(this, "No se obtuvo el archivo o el curso", Toast.LENGTH_LONG).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new DBHelper(this);

        btnImportarCSV = findViewById(R.id.btnImportarCSV);
        btnSeleccionarCurso = findViewById(R.id.btnSeleccionarCurso);

        btnImportarCSV.setOnClickListener(view -> pedirNombreCursoYSeleccionarArchivo());

        btnSeleccionarCurso.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, SeleccionarCursoActivity.class);
            startActivity(intent);
        });
    }

    private void pedirNombreCursoYSeleccionarArchivo() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nombre del Curso");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Ej: Programación I");
        builder.setView(input);

        builder.setPositiveButton("Aceptar", (dialog, which) -> {
            String nombreCurso = input.getText().toString().trim();
            if (!nombreCurso.isEmpty()) {
                nombreCursoActual = nombreCurso;
                pedirDiasClase();
            } else {
                Toast.makeText(MainActivity.this, "Nombre de curso inválido", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void pedirDiasClase() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Selecciona los días de clase");

        String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        boolean[] seleccionados = new boolean[dias.length];

        builder.setMultiChoiceItems(dias, seleccionados, (dialog, which, isChecked) -> seleccionados[which] = isChecked);

        builder.setPositiveButton("Aceptar", (dialog, which) -> {
            ArrayList<Integer> diasSeleccionados = new ArrayList<>();
            for (int i = 0; i < seleccionados.length; i++) {
                if (seleccionados[i]) diasSeleccionados.add(i + 1); // Días de la semana: Lunes=1, Domingo=7
            }

            if (!diasSeleccionados.isEmpty()) {
                dbHelper.setDiasClase(nombreCursoActual, diasSeleccionados);
                abrirSelectorArchivos();
            } else {
                Toast.makeText(MainActivity.this, "Debes seleccionar al menos un día", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void abrirSelectorArchivos() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/*");
        openDocumentLauncher.launch(intent);
    }

    private void importarCSVDesdeUri(String nombreCurso, Uri uri) {
        dbHelper.crearTablaCurso(dbHelper.getWritableDatabase(), nombreCurso);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(uri)));
            String linea;
            boolean primera = true;
            while((linea = br.readLine()) != null) {
                if(primera) {
                    primera = false;
                    continue;
                }
                String[] cols = linea.split(",");
                if(cols.length == 2) {
                    String nombreAlumno = cols[0].trim();
                    String identificador = cols[1].trim();
                    dbHelper.insertarAlumnoEnCurso(dbHelper.getWritableDatabase(), nombreCurso, nombreAlumno, identificador);
                }
            }
            br.close();
            Toast.makeText(this, "Curso importado exitosamente", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al importar CSV", Toast.LENGTH_LONG).show();
        }
    }
}
