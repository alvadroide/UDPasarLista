package com.example.lista;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import android.view.View;

import java.io.OutputStream;
import java.util.ArrayList;

public class ExportarAsistenciaActivity extends AppCompatActivity {

    private TextView txtMensaje;
    private Button btnExportar;
    private DBHelper dbHelper;
    private String curso;
    private String contenidoCSV;
    private static final int CREATE_FILE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exportar_asistencia);

        txtMensaje = findViewById(R.id.txtMensajeExportar);
        btnExportar = findViewById(R.id.btnExportarCSV);
        dbHelper = new DBHelper(this);

        if(getIntent()!=null && getIntent().hasExtra("curso")){
            curso = getIntent().getStringExtra("curso");
        } else {
            curso = "Sin nombre";
        }

        btnExportar.setOnClickListener(v -> exportarCSV());
    }

    private void exportarCSV() {
        ArrayList<RegistroAsistencia> registros = dbHelper.obtenerRegistrosAsistenciaCurso(curso);
        if(registros.isEmpty()){
            Toast.makeText(this, "No hay asistencia registrada", Toast.LENGTH_LONG).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("curso,fecha,identificador,presente,atrasado\n");
        for(RegistroAsistencia r : registros) {
            sb.append(r.curso).append(",").append(r.fecha).append(",").append(r.identificador)
                    .append(",").append(r.presente?1:0)
                    .append(",").append(r.atrasado?1:0).append("\n");
        }

        contenidoCSV = sb.toString();

        // Usar SAF para que el usuario elija dónde guardar el archivo
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, curso.replaceAll("\\s+","_")+"_asistencia.csv");
        startActivityForResult(intent, CREATE_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_FILE && resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                Uri uri = data.getData();
                try {
                    OutputStream os = getContentResolver().openOutputStream(uri);
                    if(os != null) {
                        os.write(contenidoCSV.getBytes());
                        os.close();
                        Toast.makeText(this, "Exportado con éxito", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "No se pudo abrir el archivo", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error al exportar", Toast.LENGTH_LONG).show();
                }
            }
        }
    }
}
