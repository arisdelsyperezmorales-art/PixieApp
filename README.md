# Nombre del proyecto: PixieApp

Agenda personal en Android con categorías, fotos, ubicación y contador de pasos.

## Integrantes del equipo

Arisdelsy Pérez Morales (ID: 3470178  Matrícula: 26280175 )
Tania Yamilet Perdomo Quijano (ID: 3520466  Matrícula: 26280203)

## Descripción general

PixieApp es una aplicación para dispositivvos móviles en Android de agenda personal. Permite crear, consultar, editar y eliminar actividades con fecha, horario, categoría, foto y ubicación actual, y muestra los pasos que el usuario lleva en el día. La información se guarda de forma local en el dispositivo con una base de datos SQLite.

## Problema o necesidad

Quienes llevan una rutina de clases, tareas personales y ocio pueden llegar a anotar sus pendientes en lugares dispersos, por ejemplo; notas sueltas en papel, mensajes desordenados en el teléfono o simplemente mantener sus pendientes en la memoria. Esto provoca olvidos, no permite distinguir a simple vista qué tipo de actividad es cada una y la deja fuera del contexto que ayuda a recordarla.

La aplicación “PixieApp” atiende la necesidad de planear, organizar por categoría y consultar las actividades pendientes en una sola aplicación sencilla, con información visual y de ubicación actual que enriquece cada registro, además de un contador de pasos diarios que le permite al usuario visualizar su actividad durante el día.

## Funcionalidades principales

-->Agenda personal: Lista de actividades en tarjetas con título, categoría, descripción y fecha y hora.
-->Contador de pasos: Muestra los pasos que el usuario lleva en el día.
-->Crear actividad: Formulario con título, descripción, fecha, hora de inicio, hora de fin y categoría.
-->Categorías: Académico, Salud, Entretenimiento, Hogar, Creativo y Otro. La categoría es asignada por el usuario dependiendo la naturaleza de la actividad a agregar. 
-->Foto: Captura imágenes con la cámara y vista previa dentro de la actividad. Las imágenes capturadas directamente con la cámara del dispositivo se guardan de manera local en la aplicación “PixieApp”
-->Ubicación: Obtención de la ubicación actual mediante latitud y longitud.
-->Editar y borrar: Modificar los datos de una actividad existente o eliminarla.
-->Almacenamiento local: Las actividades se conservan al cerrar la aplicación.


## Tecnologías utilizadas

| Tecnología --> Uso |
| Android Studio --> Entorno de desarrollo, compilación y ejecución |
| Java --> Lenguaje de programación |
| SQLite --> Base de datos local (actividades, fotos y ubicaciones) |
| Intents --> Navegación entre pantallas y apertura de la cámara |
| Splash screen --> Pantalla de bienvenida con logotipo y barra de progreso |
| Sensor de pasos (`TYPE_STEP_COUNTER`) --> Contador de pasos diarios |
| Cámara --> Captura de fotos de la actividad |
| GPS --> Ubicación actual de la actividad |

## Instrucciones para clonar, abrir, compilar y ejecutar el proyecto.

-->Requisitos previos:

- [Android Studio](https://developer.android.com/studio) en una versión reciente, con el SDK de Android instalado.
- [Git](https://git-scm.com/).
- Un dispositivo Android con depuración USB activada o un emulador configurado en Android Studio.


### 1. Clonar el repositorio

```bash
git clone <URL-del-repositorio>
cd PixieApp
```

### 2. Abrir el proyecto

1. Abre Android Studio y elige **File > Open**.
2. Selecciona la carpeta del proyecto clonado.
3. Espera a que termine la sincronización de Gradle. Si Android Studio pide instalar componentes del SDK, acepta.

### 3. Compilar

- Desde Android Studio: **Build > Make Project**.
- Desde la terminal, en la carpeta del proyecto:

```bash
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```

El APK de depuración queda en `app/build/outputs/apk/debug/`.

### 4. Ejecutar

**En un dispositivo real:**

1. Activa las **Opciones de desarrollador** y la **Depuración USB** en el teléfono.
2. Conéctalo por USB y acepta la autorización en la pantalla.
3. Selecciónalo en la barra superior de Android Studio y pulsa **Run**.

**En un emulador:**

1. Crea un dispositivo en **Device Manager** y pulsa **Run**.
2. Para probar la ubicación, usa **Extended controls > Location** del emulador. El contador de pasos y la cámara pueden estar limitados en emuladores.

### 5. Permisos

Al usar la aplicación por primera vez, concede los permisos que solicita:

- **Cámara:** para tomar fotos.
- **Ubicación:** para guardar la ubicación actual.
- **Actividad física:** para contar los pasos.

## Evidencias visuales

### Prototipo: 
Sección 6 del documento.

### Modelo ERD: 
Imagen del modelo en la Sección 9.3 del documento.

### Ejecución en un dispositivo móvil real: 
Capturas de PixieApp ejecutándose se encuentran en la sección 10 del documento adjunto.

### LINK AL DOCUMENTO: 
https://docs.google.com/document/d/1VO-bX8gJdhvJe2DrmhiNyrpyADBY3gH0D7idet5iStg/edit?usp=sharing
