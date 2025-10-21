package com.example.lista;

public class RegistroAsistencia {
    public String curso;
    public String fecha;
    public String identificador;
    public boolean presente;
    public boolean atrasado;

    public RegistroAsistencia(String curso, String fecha, String identificador, boolean presente, boolean atrasado){
        this.curso = curso;
        this.fecha = fecha;
        this.identificador = identificador;
        this.presente = presente;
        this.atrasado = atrasado;
    }
}
