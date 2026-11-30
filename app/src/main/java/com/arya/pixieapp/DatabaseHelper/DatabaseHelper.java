package com.arya.pixieapp.DatabaseHelper;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;

public class DatabaseHelper extends SQLiteOpenHelper{
    //Base de Datos
    public static final String DATABASE_NAME = "db";

    //Tabla Actividad
    public static final String TABLE_ACTIVIDAD="actividad";
    public static final String ACT_ID="_id";
    public static final String ACT_TITULO ="titulo";
    public static final String ACT_DESCRIPCION="descripcion";
    public static final String ACT_HORA_INICIO ="hora_inicio";
    public static final String ACT_HORA_FIN ="hora_fin";
    public static final String ACT_FECHA="fecha";
    public static final String ACT_CATEGORIA="categoria";

    //Tabla Foto
    public static final String TABLE_FOTO="foto";
    public static final String FOTO_ID = "_id";
    public static final String FOTO_RUTA = "ruta";
    public static final String FOTO_ID_ACTIVIDAD = "id_actividad";

    //Tabla Ubicación
    public static final String TABLE_UBICACION = "ubicacion";
    public static final String UBI_NOMBRE = "nombre";
    public static final String UBI_DIRECCION = "direccion";
    public static final String UBI_LATITUD = "latitud";
    public static final String UBI_LONGITUD = "longitud";
    public static final String UBI_ID_ACTIVIDAD = "id_actividad";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        //Para activar las claves foráneas
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + TABLE_ACTIVIDAD + " (" + ACT_ID + " integer primary key autoincrement, "
                + ACT_TITULO + " text, " + ACT_DESCRIPCION + " text, " + ACT_HORA_INICIO + " time, "
                + ACT_HORA_FIN + " time, " + ACT_FECHA + " date, " + ACT_CATEGORIA + " text)");

        db.execSQL("create table " + TABLE_FOTO + " (" + FOTO_ID + " integer primary key autoincrement, "
                + FOTO_RUTA + " text, " + FOTO_ID_ACTIVIDAD + " integer, "
                + "foreign key (" + FOTO_ID_ACTIVIDAD + ") references " + TABLE_ACTIVIDAD + "(" + ACT_ID + ") on delete cascade)");

        db.execSQL("create table " + TABLE_UBICACION + " (" + UBI_NOMBRE + " text primary key, "
                + UBI_DIRECCION + " text, " + UBI_LATITUD + " real, " + UBI_LONGITUD + " real, " + UBI_ID_ACTIVIDAD + " integer, "
                + "foreign key (" + UBI_ID_ACTIVIDAD + ") references " + TABLE_ACTIVIDAD + "(" + ACT_ID + ") on delete cascade)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //Avisar en el logcat  de que se actualiza la BD
        android.util.Log.w(TABLE_ACTIVIDAD, "Actualizando la base de datos.");
    }

    public long insertarActividad(String titulo, String descripcion, String fecha, String horaInicio, String horaFin, String categoria)
    {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put(ACT_TITULO, titulo);
        valores.put(ACT_DESCRIPCION, descripcion);
        valores.put(ACT_FECHA, fecha);
        valores.put(ACT_HORA_INICIO, horaInicio);
        valores.put(ACT_HORA_FIN, horaFin);
        valores.put(ACT_CATEGORIA, categoria);

        return db.insert(TABLE_ACTIVIDAD, null, valores);
    }
    //Para que MainActivivy lea los datos
    public Cursor consultarActividades() {SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_ACTIVIDAD, null, null, null, null,
                null, ACT_FECHA + " ASC, " + ACT_HORA_INICIO + " ASC");
    }
    // Consultar una actividad específica por su ID
    public Cursor consultarActividadPorId(int id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_ACTIVIDAD,
                null,
                ACT_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // Actualizar una actividad existente
    public int actualizarActividad(int id, String titulo, String descripcion, String fecha, String horaInicio, String horaFin, String categoria) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(ACT_TITULO, titulo);
        valores.put(ACT_DESCRIPCION, descripcion);
        valores.put(ACT_FECHA, fecha);
        valores.put(ACT_HORA_INICIO, horaInicio);
        valores.put(ACT_HORA_FIN, horaFin);
        valores.put(ACT_CATEGORIA, categoria);

        return db.update(TABLE_ACTIVIDAD, valores, ACT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // Eliminar una actividad
    public int eliminarActividad(int id) {

        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_ACTIVIDAD, ACT_ID + " = ?", new String[]{String.valueOf(id)});
    }


    //FOTOS
    // Agrega una fotografía a la actividad sin borrar las anteriores
    public long guardarFotoActividad(int idActividad, String ruta) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put(FOTO_RUTA, ruta);
        valores.put(FOTO_ID_ACTIVIDAD, idActividad);

        return db.insert(TABLE_FOTO, null, valores);
    }
    // Consulta todas las fotografías de una actividad
    public Cursor consultarFotosActividad(int idActividad) {
        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_FOTO,
                new String[]{FOTO_ID, FOTO_RUTA},
                FOTO_ID_ACTIVIDAD + " = ?",
                new String[]{String.valueOf(idActividad)},
                null,
                null,
                FOTO_ID + " ASC"
        );
    }

    //UBICACIÓN
    public long guardarUbicacionActividad(int idActividad, double latitud, double longitud) {

        SQLiteDatabase db = getWritableDatabase();

        // Eliminar ubicación anterior de esta actividad
        db.delete(TABLE_UBICACION, UBI_ID_ACTIVIDAD + " = ?", new String[]{String.valueOf(idActividad)});

        ContentValues valores = new ContentValues();
        valores.put(UBI_NOMBRE, "Ubicación actividad " + idActividad);
        valores.put(UBI_LATITUD, latitud);
        valores.put(UBI_LONGITUD, longitud);
        valores.put(UBI_ID_ACTIVIDAD, idActividad);

        return db.insert(TABLE_UBICACION, null, valores);
    }

    public Cursor consultarUbicacionActividad(int idActividad) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(TABLE_UBICACION, new String[]{UBI_LATITUD, UBI_LONGITUD},
                UBI_ID_ACTIVIDAD + " = ?", new String[]{String.valueOf(idActividad)}, null, null, null
        );
    }
}