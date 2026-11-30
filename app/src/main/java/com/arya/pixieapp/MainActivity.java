/******************************************************************
Integrantes del equipo

Arisdelsy Pérez Morales (ID: 3470178  Matrícula: 26280175 )
Tania Yamilet Perdomo Quijano (ID: 3520466  Matrícula: 26280203)
 ******************************************************************/

package com.arya.pixieapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.arya.pixieapp.DatabaseHelper.DatabaseHelper;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private GridLayout gridActividades;
    private SensorManager sensorManager;
    private Sensor sensorPasos;
    private SensorEventListener listenerPasos;
    private ActivityResultLauncher<String> solicitarPermisoPasos;
    private TextView txtPasos;
    private SharedPreferences preferenciasPasos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        txtPasos = findViewById(R.id.txtPasos);

        preferenciasPasos = getSharedPreferences("PreferenciasPasos", MODE_PRIVATE);

        solicitarPermisoPasos = registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                    if (concedido) {
                        iniciarPodometro();
                    } else {
                        txtPasos.setText(R.string.pasos_denegado);
                    }
                }
        );

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                }
        );

        databaseHelper = new DatabaseHelper(this);

        gridActividades = findViewById(R.id.gridActividades);

        ImageButton btnAgregar = findViewById(R.id.imageButton);

        // Abrir formulario para crear una actividad
        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarActivity.class);
            startActivity(intent);
        });
        verificarPermisoPasos();
    }

    @Override
    protected void onResume() {
        super.onResume();

        cargarActividades();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED)
        {
            if (sensorManager == null || listenerPasos == null) {
                iniciarPodometro();
            } else if (sensorPasos != null) {
                sensorManager.registerListener(listenerPasos, sensorPasos, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
    }
    @Override
    protected void onPause() {
        super.onPause();

        if (sensorManager != null && listenerPasos != null) {
            sensorManager.unregisterListener(listenerPasos);
        }
    }

    private void cargarActividades() {

        gridActividades.removeAllViews();
        try (Cursor cursor = databaseHelper.consultarActividades()) {

            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));

                String titulo = cursor.getString(cursor.getColumnIndexOrThrow("titulo"));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
                String horaInicio = cursor.getString(cursor.getColumnIndexOrThrow("hora_inicio"));
                String categoria = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
                agregarTarjeta(id, titulo, categoria, descripcion, fecha, horaInicio);
            }

        }
    }

    private void agregarTarjeta(int id, String titulo, String categoria, String descripcion, String fecha, String hora) {

        TextView tarjeta = new TextView(this);

        String contenido = titulo + "\n\n" + categoria + "\n" + descripcion + "\n\n" + fecha + " - " + hora;

        tarjeta.setText(contenido);
        tarjeta.setTextColor(Color.rgb(36, 32, 36));
        tarjeta.setTextSize(12);
        tarjeta.setGravity(Gravity.CENTER);
        tarjeta.setTypeface(null, Typeface.NORMAL);
        tarjeta.setPadding(12, 12, 12, 12);

        int color;

        switch (categoria) {
            case "Creativo":
                color = Color.rgb(212, 169, 194);
                break;

            case "Académico":
                color = Color.rgb(175, 142, 177);
                break;

            case "Salud":
                color = Color.rgb(183, 208, 204);
                break;

            case "Hogar":
                color = Color.rgb(241, 227, 196);
                break;

            default:
                color = Color.rgb(166, 200, 226);
                break;
        }

        tarjeta.setBackgroundColor(color);

        // Convertir la tarjeta en un elemento pulsable
        tarjeta.setClickable(true);
        tarjeta.setFocusable(true);

        // Abrir la misma pantalla para editar
        tarjeta.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarActivity.class);
            intent.putExtra("id_actividad", id);
            startActivity(intent);
        });
        GridLayout.LayoutParams parametros = new GridLayout.LayoutParams();

        parametros.width = 0;
        parametros.height = (int) (145 * getResources().getDisplayMetrics().density);

        parametros.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);

        int margen = (int) (4 * getResources().getDisplayMetrics().density);
        parametros.setMargins(margen, margen, margen, margen);

        tarjeta.setLayoutParams(parametros);

        gridActividades.addView(tarjeta);
    }

    private void verificarPermisoPasos() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
            iniciarPodometro();

        } else {
            solicitarPermisoPasos.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        }
    }

    private void iniciarPodometro() {

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        sensorPasos = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        if (sensorPasos == null) {
            txtPasos.setText(R.string.sensor_pasos_no);
            return;
        }

        listenerPasos = new SensorEventListener() {

            @Override
            public void onSensorChanged(SensorEvent event) {

                if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {

                    float totalPasos = event.values[0];
                    registrarPasosDiarios(totalPasos);
                }
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {
            }
        };

        sensorManager.registerListener(listenerPasos, sensorPasos, SensorManager.SENSOR_DELAY_NORMAL);
    }
    private void registrarPasosDiarios(float totalPasos) {

        String fechaActual = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        String fechaGuardada = preferenciasPasos.getString("fecha", "");

        float inicioGuardado = preferenciasPasos.getFloat("pasosIniciales", -1);

        // Si cambió el día o se reinició el contador del sensor
        float pasosIniciales = -1;
        if (!fechaActual.equals(fechaGuardada) || inicioGuardado < 0 || totalPasos < inicioGuardado) {
            pasosIniciales = totalPasos;
            preferenciasPasos.edit().putString("fecha", fechaActual).putFloat("pasosIniciales", pasosIniciales).apply();
        } else {
            pasosIniciales = inicioGuardado;
        }
        int pasosRegistrados = Math.max(0, Math.round(totalPasos - pasosIniciales));
        txtPasos.setText(String.format(Locale.getDefault(), "%,d pasos", pasosRegistrados));
    }
}
