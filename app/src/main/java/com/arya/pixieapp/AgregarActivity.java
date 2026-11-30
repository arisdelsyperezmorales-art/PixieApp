package com.arya.pixieapp;

import com.arya.pixieapp.DatabaseHelper.DatabaseHelper;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.database.Cursor;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.net.Uri;
import android.widget.ImageView;
import androidx.activity.result.ActivityResultLauncher;
import java.util.Calendar;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import java.util.ArrayList;
import androidx.core.content.ContextCompat;

public class AgregarActivity extends AppCompatActivity {

    private EditText txtTitulo, txtDescripcion, txtFecha, txtHoraInicio, txtHoraFin;

    private Button btnAcademico, btnSalud, btnEntretenimiento, btnHogar, btnCreativo,
            btnSeleccionado, btnOtro, btnCrearTarea, btnBorrarTarea, btnFoto, btnUbicacion;

    private TextView txtAgregarActividad, txtUbicacion;

    private String categoriaSeleccionada = "";

    private final int colorNormal = Color.rgb(183, 208, 204);
    private final int colorSeleccionado = Color.rgb(175, 142, 177);

    private DatabaseHelper databaseHelper;

    // -1 significa que se está creando una actividad
    private int idActividad = -1;

    private LinearLayout contenedorFotos;
    private HorizontalScrollView scrollFotos;
    private final ArrayList<String> rutasFotosNuevas = new ArrayList<>();
    private String rutaFotoPendiente = null;
    private ActivityResultLauncher<Uri> abrirCamara;
    private Uri uriFoto;
    private LocationManager locationManager;
    private double latitud = 0;
    private double longitud = 0;
    private boolean ubicacionObtenida = false;

    private ActivityResultLauncher<String> solicitarPermisoUbicacion;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        solicitarPermisoUbicacion = registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                    if (concedido) {
                        obtenerUbicacion();
                    } else {
                        Toast.makeText(this, "Se necesita permiso de ubicación precisa", Toast.LENGTH_LONG).show();
                    }
                }
        );

        setContentView(R.layout.activity_agregar);
        // Preparar el resultado de la cámara
        abrirCamara = registerForActivityResult(new ActivityResultContracts.TakePicture(), resultado -> {
                    if (resultado) {
                        rutasFotosNuevas.add(rutaFotoPendiente);
                        mostrarFoto(rutaFotoPendiente);
                    } else {
                        Toast.makeText(this, "No se tomó la fotografía", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        databaseHelper = new DatabaseHelper(this);

        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        txtFecha = findViewById(R.id.txtFecha);
        txtHoraInicio = findViewById(R.id.txtHoraInicio);
        txtHoraFin = findViewById(R.id.txtHoraFin);
        txtAgregarActividad = findViewById(R.id.txtAgregarActividad);
        txtUbicacion = findViewById(R.id.txtUbicacion);
        btnAcademico = findViewById(R.id.btnAcademico);
        btnSalud = findViewById(R.id.btnSalud);
        btnEntretenimiento = findViewById(R.id.btnEntretenimiento);
        btnHogar = findViewById(R.id.btnHogar);
        btnCreativo = findViewById(R.id.btnCreativo);
        btnOtro = findViewById(R.id.btnOtro);

        ImageButton btnRegresar = findViewById(R.id.btnRegresar);

        btnCrearTarea = findViewById(R.id.btnCrearTarea);
        btnBorrarTarea = findViewById(R.id.btnBorrarTarea);
        contenedorFotos = findViewById(R.id.contenedorFotos);
        scrollFotos = findViewById(R.id.scrollFotos);
        btnFoto = findViewById(R.id.btnFoto);
        btnUbicacion = findViewById(R.id.btnUbicacion);

        btnFoto.setOnClickListener(v -> tomarFotografia());
        btnUbicacion.setOnClickListener(v -> solicitarUbicacion());

        // Regresar a la agenda
        btnRegresar.setOnClickListener(v -> finish());

        // Seleccionar fecha
        txtFecha.setOnClickListener(v -> seleccionarFecha());

        // Seleccionar horarios
        txtHoraInicio.setOnClickListener(v -> seleccionarHora(txtHoraInicio));

        txtHoraFin.setOnClickListener(v -> seleccionarHora(txtHoraFin));

        configurarCategoria(btnAcademico);
        configurarCategoria(btnSalud);
        configurarCategoria(btnEntretenimiento);
        configurarCategoria(btnHogar);
        configurarCategoria(btnCreativo);
        configurarCategoria(btnOtro);

        // Determinar si es una actividad nueva o una existente
        idActividad = getIntent().getIntExtra("id_actividad", -1);

        if (idActividad == -1) {

            // MODO CREACIÓN
            txtAgregarActividad.setText(R.string.agregar_actividad);

            btnCrearTarea.setText(R.string.crear_act);

            // No se puede borrar algo que todavía no existe
            btnBorrarTarea.setVisibility(View.GONE);

        } else {

            // MODO EDICIÓN
            txtAgregarActividad.setText(R.string.edit_act);

            btnCrearTarea.setText(R.string.guardar);

            btnBorrarTarea.setVisibility(View.VISIBLE);

            cargarDatosActividad();
        }

        // Guardar o actualizar
        btnCrearTarea.setOnClickListener(v -> guardarActividad());

        // Eliminar actividad
        btnBorrarTarea.setOnClickListener(v -> confirmarEliminacion());


    }


    // Seleccionar una categoría
    private void configurarCategoria(Button boton) {

        boton.setOnClickListener(v -> {

            if (btnSeleccionado != null) {

                btnSeleccionado.setBackgroundTintList(ColorStateList.valueOf(colorNormal));
            }

            btnSeleccionado = boton;
            categoriaSeleccionada = boton.getText().toString();
            boton.setBackgroundTintList(ColorStateList.valueOf(colorSeleccionado));
        });
    }

    // Cargar los datos de una actividad existente
    private void cargarDatosActividad() {

        try (Cursor cursor = databaseHelper.consultarActividadPorId(idActividad)) {
            if (cursor.moveToFirst()) {
                txtTitulo.setText(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
                txtDescripcion.setText(cursor.getString(cursor.getColumnIndexOrThrow("descripcion")));
                txtFecha.setText(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));
                txtHoraInicio.setText(cursor.getString(cursor.getColumnIndexOrThrow("hora_inicio")));
                txtHoraFin.setText(cursor.getString(cursor.getColumnIndexOrThrow("hora_fin")));
                String categoria = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
                seleccionarCategoriaGuardada(categoria);

            } else {
                Toast.makeText(this, "No se encontró la actividad", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
        // Recuperar todas las fotografías guardadas
        try (Cursor cursorFotos = databaseHelper.consultarFotosActividad(idActividad)) {
            while (cursorFotos.moveToNext()) {
                String ruta = cursorFotos.getString(
                        cursorFotos.getColumnIndexOrThrow("ruta")
                );

                mostrarFoto(ruta);
            }
        }
        Cursor cursorUbicacion = databaseHelper.consultarUbicacionActividad(idActividad);

        if (cursorUbicacion.moveToFirst()) {

            latitud = cursorUbicacion.getDouble(0);
            longitud = cursorUbicacion.getDouble(1);
            ubicacionObtenida = true;

            txtUbicacion.setText(String.format(Locale.getDefault(), "Ubicación guardada\n\nLatitud: %.6f\nLongitud: %.6f", latitud, longitud));

            txtUbicacion.setVisibility(View.VISIBLE);
        }

        cursorUbicacion.close();
    }

    // Marcar visualmente la categoría que ya tenía la actividad
    private void seleccionarCategoriaGuardada(String categoria) {

        Button[] botones = {btnAcademico, btnSalud, btnEntretenimiento, btnHogar, btnCreativo, btnOtro};

        for (Button boton : botones) {
            if (boton.getText().toString().equals(categoria)) {
                boton.performClick();
                return;
            }
        }
        // Si la categoría guardada no coincide con los botones
        categoriaSeleccionada = categoria;
    }

    // Selector de fecha
    private void seleccionarFecha() {

        Calendar calendario = Calendar.getInstance();

        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog selector = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {

            String fecha = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
            txtFecha.setText(fecha);
        }, anio, mes, dia);
        selector.show();
    }

    // Selector de hora
    private void seleccionarHora(EditText campo) {

        Calendar calendario = Calendar.getInstance();
        int hora = calendario.get(Calendar.HOUR_OF_DAY);
        int minuto = calendario.get(Calendar.MINUTE);
        TimePickerDialog selector = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String horaSeleccionada = String.format("%02d:%02d", hourOfDay, minute);
            campo.setText(horaSeleccionada);
        }, hora, minuto, true);
        selector.show();
    }

    // Guardar una actividad nueva o actualizar una existente
    private void guardarActividad() {

        String titulo = txtTitulo.getText().toString().trim();
        String descripcion = txtDescripcion.getText().toString().trim();
        String fecha = txtFecha.getText().toString().trim();
        String horaInicio = txtHoraInicio.getText().toString().trim();
        String horaFin = txtHoraFin.getText().toString().trim();

        // Validar los campos obligatorios
        if (titulo.isEmpty() || fecha.isEmpty() || horaInicio.isEmpty() || categoriaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Completa el título, fecha, hora de inicio y categoría",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (idActividad == -1) {

            // INSERT: actividad nueva
            long resultado = databaseHelper.insertarActividad(titulo, descripcion,fecha, horaInicio,
                    horaFin, categoriaSeleccionada);

            if (resultado != -1) {
                // Guardar la fotografía si se tomó una
                for (String ruta : rutasFotosNuevas) {
                    databaseHelper.guardarFotoActividad((int) resultado, ruta);
                }
                if (ubicacionObtenida) {
                    databaseHelper.guardarUbicacionActividad((int) resultado, latitud, longitud);
                }
                Toast.makeText(this, "Actividad creada correctamente", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "No se pudo crear la actividad", Toast.LENGTH_LONG).show();
            }

        } else {

            // UPDATE: actividad existente
            int resultado = databaseHelper.actualizarActividad(idActividad, titulo, descripcion, fecha,
                    horaInicio, horaFin, categoriaSeleccionada);

            if (resultado > 0) {

                // Actualizar la fotografía si se tomó una nueva
                for (String ruta : rutasFotosNuevas) {
                    databaseHelper.guardarFotoActividad(idActividad, ruta);
                }
                if (ubicacionObtenida) {
                    databaseHelper.guardarUbicacionActividad(idActividad, latitud, longitud);
                }
                Toast.makeText(this, "Actividad actualizada correctamente", Toast.LENGTH_SHORT).show();
                finish();

            } else {
                Toast.makeText(this, "No se pudieron guardar los cambios", Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // Confirmar antes de eliminar
    // Confirmar antes de eliminar
    private void confirmarEliminacion() {

        new AlertDialog.Builder(this).setTitle(R.string.elimiar_act).setMessage(R.string.pregunta).setPositiveButton("Eliminar", (dialog, which) -> {

                    // Consultar todas las fotografías asociadas
                    try (Cursor cursorFotos = databaseHelper.consultarFotosActividad(idActividad)) {

                        while (cursorFotos.moveToNext()) {
                            String ruta = cursorFotos.getString(cursorFotos.getColumnIndexOrThrow("ruta"));
                            // Eliminar cada archivo físico
                            File archivo = new File(ruta);
                            if (archivo.exists()) {
                                archivo.delete();
                            }
                        }
                    }

                    // Eliminar la actividad de la base de datos
                    // Las fotografías se eliminan de la BD mediante ON DELETE CASCADE
                    databaseHelper.eliminarActividad(idActividad);

                    Toast.makeText(this, "Actividad eliminada",
                            Toast.LENGTH_SHORT).show();

                    finish();

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void tomarFotografia() {

        try {
            // Crear carpeta para guardar las fotografías
            File carpeta = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);

            if (carpeta == null) {
                Toast.makeText(this, "No se pudo acceder al almacenamiento",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear archivo con nombre único
            String nombreArchivo = "FOTO_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                            .format(new Date()) + ".jpg";

            File archivo = new File(carpeta, nombreArchivo);

            // Guardar la ruta de la fotografía
            rutaFotoPendiente = archivo.getAbsolutePath();
            uriFoto = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", archivo);
            abrirCamara.launch(uriFoto);

        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir la cámara: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void mostrarFoto(String ruta) {
        File archivo = new File(ruta);

        if (!archivo.exists()) {
            return;
        }

        ImageView imagen = new ImageView(this);
        imagen.setImageURI(Uri.fromFile(archivo));
        imagen.setScaleType(ImageView.ScaleType.CENTER_CROP);

        int tamano = (int) (120 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(tamano, tamano);

        parametros.setMargins(8, 0, 8, 0);
        imagen.setLayoutParams(parametros);

        contenedorFotos.addView(imagen);
        scrollFotos.setVisibility(View.VISIBLE);
    }
    private void solicitarUbicacion() {

        boolean permisoPreciso = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (permisoPreciso) {
            obtenerUbicacion();
        } else {
            solicitarPermisoUbicacion.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void obtenerUbicacion() {

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        try {
            Location ubicacion = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

            if (ubicacion == null) {
                ubicacion = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }

            if (ubicacion != null) {
                latitud = ubicacion.getLatitude();
                longitud = ubicacion.getLongitude();
                ubicacionObtenida = true;
                txtUbicacion.setText(String.format(Locale.getDefault(), "Ubicación obtenida correctamente\n\nLatitud: %.6f\nLongitud: %.6f", latitud, longitud));

                txtUbicacion.setVisibility(View.VISIBLE);

                Toast.makeText(this, "Ubicación obtenida correctamente", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No se encontró una ubicación. Intenta nuevamente.", Toast.LENGTH_LONG).show();
            }

        } catch (SecurityException e) {
            Toast.makeText(this, "No se pudo acceder a la ubicación", Toast.LENGTH_SHORT).show();
        }
    }
}