package com.example.lista;

public class AlumnoAsistencia {
    public String nombre;
    public String identificador;
    public boolean presente;
    public boolean atrasado;

    public AlumnoAsistencia(String nombre, String identificador, boolean presente, boolean atrasado) {
        this.nombre = nombre;
        this.identificador = identificador;
        this.presente = presente;
        this.atrasado = atrasado;
    }
}
