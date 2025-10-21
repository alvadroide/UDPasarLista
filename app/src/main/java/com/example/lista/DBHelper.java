package com.example.lista;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "asistencia.db";
    private static final int VERSION_BD = 1;

    public DBHelper(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlAsistencia = "CREATE TABLE IF NOT EXISTS asistencia_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "curso TEXT," +
                "fecha TEXT," +
                "identificador TEXT," +
                "presente INTEGER," +
                "atrasado INTEGER)";
        db.execSQL(sqlAsistencia);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public void crearTablaCurso(SQLiteDatabase db, String nombreCurso) {
        String tabla = nombreCurso.replaceAll("\\s+", "_");
        String sql = "CREATE TABLE IF NOT EXISTS " + tabla + " (nombre TEXT, identificador TEXT)";
        db.execSQL(sql);
    }

    public void insertarAlumnoEnCurso(SQLiteDatabase db, String nombreCurso, String nombreAlumno, String identificador) {
        String tabla = nombreCurso.replaceAll("\\s+", "_");
        String sql = "INSERT INTO " + tabla + " (nombre, identificador) VALUES (?,?)";
        db.execSQL(sql, new Object[]{nombreAlumno, identificador});
    }

    public ArrayList<String> obtenerCursos() {
        ArrayList<String> cursos = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE '%_config' AND name!='asistencia_records' AND name!='android_metadata';",
                null
        );
        while (c.moveToNext()) {
            String nombreTabla = c.getString(0);
            String nombreLegible = nombreTabla.replaceAll("_", " ");
            cursos.add(nombreLegible);
        }
        c.close();
        return cursos;
    }

    public ArrayList<Alumno> obtenerAlumnosCurso(String curso) {
        ArrayList<Alumno> alumnos = new ArrayList<>();
        String tabla = curso.replaceAll("\\s+", "_");
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nombre, identificador FROM " + tabla, null);
        while (c.moveToNext()) {
            String nombre = c.getString(0);
            String id = c.getString(1);
            alumnos.add(new Alumno(nombre, id));
        }
        c.close();
        return alumnos;
    }
    public boolean existeAsistenciaParaFecha(String curso, String fecha) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM asistencia_records WHERE curso=? AND fecha=?", new String[]{curso, fecha});
        c.moveToFirst();
        int count = c.getInt(0);
        c.close();
        return count > 0;
    }

    public void insertarAsistenciaAlumno(String curso, String fecha, String identificador, boolean presente, boolean atrasado) {
        SQLiteDatabase db = getWritableDatabase();
        int p = presente ? 1 : 0;
        int a = atrasado ? 1 : 0;
        String sql = "INSERT INTO asistencia_records (curso, fecha, identificador, presente, atrasado) VALUES (?,?,?,?,?)";
        db.execSQL(sql, new Object[]{curso, fecha, identificador, p, a});
    }

    public void actualizarAsistenciaAlumno(String curso, String fecha, String identificador, boolean presente, boolean atrasado) {
        SQLiteDatabase db = getWritableDatabase();
        int p = presente ? 1 : 0;
        int a = atrasado ? 1 : 0;
        String sql = "UPDATE asistencia_records SET presente=?, atrasado=? WHERE curso=? AND fecha=? AND identificador=?";
        db.execSQL(sql, new Object[]{p, a, curso, fecha, identificador});
    }
    public void setDiasClase(String curso, ArrayList<Integer> dias) {
        SQLiteDatabase db = getWritableDatabase();
        String diasString = dias.toString().replaceAll("[\\[\\]\\s]", ""); // Convertir lista a "1,2,3"
        String tabla = curso.replaceAll("\\s+", "_");
        String sql = "CREATE TABLE IF NOT EXISTS " + tabla + "_config (dias TEXT)";
        db.execSQL(sql);
        db.execSQL("INSERT INTO " + tabla + "_config (dias) VALUES (?)", new Object[]{diasString});
    }
    public void borrarCurso(String curso) {
        SQLiteDatabase db = getWritableDatabase();
        String tabla = curso.replaceAll("\\s+", "_");
        db.execSQL("DROP TABLE IF EXISTS " + tabla);
        db.execSQL("DROP TABLE IF EXISTS " + tabla + "_config");
        db.execSQL("DELETE FROM asistencia_records WHERE curso=?", new String[]{curso});
    }
    public ArrayList<Integer> getDiasClase(String curso) {
        SQLiteDatabase db = getReadableDatabase();
        ArrayList<Integer> dias = new ArrayList<>();
        String tabla = curso.replaceAll("\\s+", "_");
        Cursor c = db.rawQuery("SELECT dias FROM " + tabla + "_config", null);
        if (c.moveToFirst()) {
            String[] diasArray = c.getString(0).split(",");
            for (String dia : diasArray) {
                dias.add(Integer.parseInt(dia));
            }
        }
        c.close();
        return dias;
    }
    public ArrayList<AlumnoAsistencia> obtenerAsistenciaDia(String curso, String fecha) {
        ArrayList<AlumnoAsistencia> lista = new ArrayList<>();
        ArrayList<Alumno> alumnos = obtenerAlumnosCurso(curso);
        SQLiteDatabase db = getWritableDatabase();

        for (Alumno al : alumnos) {
            Cursor c = db.rawQuery("SELECT presente, atrasado FROM asistencia_records WHERE curso=? AND fecha=? AND identificador=?",
                    new String[]{curso, fecha, al.identificador});
            boolean presente = false;
            boolean atrasado = false;
            if (c.moveToFirst()) {
                presente = c.getInt(0) == 1;
                atrasado = c.getInt(1) == 1;
            } else {
                insertarAsistenciaAlumno(curso, fecha, al.identificador, false, false);
            }
            c.close();
            lista.add(new AlumnoAsistencia(al.nombre, al.identificador, presente, atrasado));
        }

        return lista;
    }

    public ArrayList<String> obtenerFechasConAsistencia(String curso) {
        ArrayList<String> fechas = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT DISTINCT fecha FROM asistencia_records WHERE curso=?", new String[]{curso});
        while (c.moveToNext()) {
            fechas.add(c.getString(0));
        }
        c.close();
        return fechas;
    }

    public String obtenerUltimaFechaAsistencia(String curso) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT fecha FROM asistencia_records WHERE curso=? ORDER BY fecha DESC LIMIT 1", new String[]{curso});
        String ultimaFecha = null;
        if (c.moveToFirst()) {
            ultimaFecha = c.getString(0);
        }
        c.close();
        return ultimaFecha;
    }

    public ArrayList<RegistroAsistencia> obtenerRegistrosAsistenciaCurso(String curso) {
        ArrayList<RegistroAsistencia> registros = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT fecha, identificador, presente, atrasado FROM asistencia_records WHERE curso=? ORDER BY fecha", new String[]{curso});
        while (c.moveToNext()) {
            String fecha = c.getString(0);
            String identificador = c.getString(1);
            boolean presente = c.getInt(2) == 1;
            boolean atrasado = c.getInt(3) == 1;
            registros.add(new RegistroAsistencia(curso, fecha, identificador, presente, atrasado));
        }
        c.close();
        return registros;
    }

    public ArrayList<AlumnoAsistencia> obtenerAsistenciaFecha(String curso, String fecha) {
        ArrayList<AlumnoAsistencia> lista = new ArrayList<>();
        ArrayList<Alumno> alumnos = obtenerAlumnosCurso(curso);
        SQLiteDatabase db = getReadableDatabase();

        for (Alumno alumno : alumnos) {
            Cursor c = db.rawQuery(
                    "SELECT presente, atrasado FROM asistencia_records WHERE curso=? AND fecha=? AND identificador=?",
                    new String[]{curso, fecha, alumno.identificador}
            );

            boolean presente = false;
            boolean atrasado = false;

            if (c.moveToFirst()) {
                presente = c.getInt(0) == 1;
                atrasado = c.getInt(1) == 1;
            }

            c.close();
            lista.add(new AlumnoAsistencia(alumno.nombre, alumno.identificador, presente, atrasado));
        }

        return lista;
    }
}
