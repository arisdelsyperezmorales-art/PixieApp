package com.arya.pixieapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private ProgressBar pgbProgeso;
    private Handler handler = new Handler(Looper.getMainLooper()){
        //Clase anónima, pertenece a new Handler

        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            //Main UI: su resposabilidad es actualizar la pantalla
            //HandleMessage: los mensajes que quiero actualizar
            pgbProgeso.incrementProgressBy(msg.arg1);//Lo incrementa
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        pgbProgeso = findViewById(R.id.pgbProgreso);//Ya me conecté a la barra
        pgbProgeso.setProgress(0); //Ponerle el %

        //Crear un hilo Codificación en linea
        Thread timer = new Thread() {

            @Override
            public void run() { //Compite por recursos del procesador
                super.run();
                try {
                    for (int i = 0; i < 10; i++){//Cada medio segundo, aumenta 10%
                        sleep(500); //Ya descargué un 10% más
                        Message msg = Message.obtain();
                        msg.arg1 = 10;//saca el mensaje y lo pone en el argumento1, y lo que hace despues es send
                        handler.sendMessage(msg);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();//vaciado de pila
                }finally {
                    Intent abreVentanaPrincipal = new Intent();
                    abreVentanaPrincipal.setClassName("com.arya.pixieapp",
                            "com.arya.pixieapp.MainActivity");
                    startActivity(abreVentanaPrincipal);
                }
            }
        };
        timer.start();
    }

}