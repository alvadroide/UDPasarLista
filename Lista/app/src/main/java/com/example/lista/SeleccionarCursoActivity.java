package com.example.lista;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ArrayAdapter;

import java.util.ArrayList;

public class SeleccionarCursoActivity extends AppCompatActivity {
    private ListView listaCursos;
    private TextView txtCursosTitulo;
    private DBHelper dbHelper;
    private ArrayList<String> cursos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccionar_curso);

        listaCursos = findViewById(R.id.listaCursos);
        txtCursosTitulo = findViewById(R.id.txtCursosTitulo);
        dbHelper = new DBHelper(this);

        cargarCursos();

        listaCursos.setOnItemClickListener((adapterView, v, pos, id) -> {
            String cursoSeleccionado = cursos.get(pos);
            Intent intent = new Intent(SeleccionarCursoActivity.this, OpcionesActivity.class);
            intent.putExtra("curso", cursoSeleccionado);
            startActivity(intent);
        });
    }

    private void cargarCursos() {
        cursos = dbHelper.obtenerCursos();
        if(cursos.isEmpty()){
            txtCursosTitulo.setText("No hay cursos disponibles.");
        } else {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, cursos);
            listaCursos.setAdapter(adapter);
        }
    }
}
