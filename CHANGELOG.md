# Changelog - MUSICAI STUDIO

Todos los cambios notables de este proyecto serán documentados en este archivo.

## [0.1.0] - 2026-11-25
### Inicialización (En progreso - Fase 1)
- Configuración inicial del entorno de Visual Studio Code (`.vscode/settings.json`, `launch.json`, `tasks.json`, `extensions.json`).
- Documentación de estado y registro de cambios.

## [0.2.0] - 2026-11-25
### Integración funcional inicial
- Conectadas las vistas JavaFX con controladores y navegación.
- Integrados importación local, reproducción, análisis polifónico, acordes, tonalidad, tempo y persistencia SQLite.
- Añadidos controles básicos para edición de notas, vistas de instrumentos y configuración de modelos.
- Maven Wrapper y tareas VS Code usan el JDK 21 del proyecto cuando está disponible.
- Documentación actualizada para distinguir funciones implementadas y pendientes.
- El piano, la guitarra y la tablatura siguen la posición del reproductor y resaltan las notas/acordes actuales.
- El diapasón calcula una posición tocable para cada acorde del análisis; seleccionar un acorde salta a su tiempo.
- Interfaz cambiada a blanco y negro; añadidas pruebas de digitación de acordes.
- Posiciones de guitarra/tablatura precalculadas en segundo plano y lienzo temporal de tamaño acotado para abrir guitarra con rapidez.
- Controles de minimizar/pantalla completa y atajos F11/Esc.
- Guitarra limitada a afinación estándar Mi–Si–Sol–Re–La–Mi y capo ajustable; la digitación y el nombre de forma se recalculan con el capo.

## [1.0.0] - 2026-11-25
### Distribución
- Instalador Windows autocontenido (`scripts/build/build-installer.ps1`, jpackage + WiX 3.14) con runtime Java 21, JavaFX, modelo Basic Pitch, ONNX Runtime y FFmpeg.
- Rutas independientes del directorio de trabajo (`AppPaths`): recursos en la carpeta de instalación, datos en `%LOCALAPPDATA%\MUSICAI STUDIO`.
- Precarga de las DLL de Visual C++ incluidas en el runtime para que ONNX Runtime funcione sin el redistribuible.
- Logo monocromático blanco y negro (icono del instalador, ejecutable, ventana y barra superior).
- Modo `--selftest` para diagnóstico en equipos destino.
### Reconocimiento de notas
- Unión de ventanas de Basic Pitch alineada a 142 × 256 muestras: elimina la deriva temporal acumulada (~0.5 s a los 150 s con el salto anterior).
- Inferencia por lotes de 4 ventanas.
- Remuestreo sinc con ventana Kaiser y antialias (antes lineal).
- Estimación y compensación de afinación global (p. ej. A4 = 432 Hz).
- Post-proceso equivalente al oficial de Basic Pitch: onsets inferidos, tolerancia de energía de 11 frames, supresión de semitonos vecinos y "melodia trick".
- Eliminación de armónicos fantasma (octava, 12.ª, 15.ª, 17.ª, 19.ª) conservando octavas reales.
- Corregido: el refinamiento YIN cambiaba el nombre de la nota sin cambiar su número MIDI.
- Pruebas de precisión con audio sintético: melodía, acordes, A=432 Hz, audio largo y octavas (100 % de aciertos, 0 falsos positivos).

## [1.0.1] - 2026-11-26
### Módulo de piano (corrección)
- El piano roll ya no crea un lienzo proporcional a la duración (más de 26 000 px en una canción de 4 minutos, por encima del límite de textura de JavaFX). Ahora dibuja solo la ventana visible y sigue el cursor de reproducción.
- La vista se centra automáticamente en las notas detectadas. Se añadieron nombres de nota en el borde, una regla de tiempo (clic para ir a ese instante) y una barra para recorrer la canción.
- Teclado real de 88 teclas (A0–C8) con teclas negras superpuestas, ajustado al ancho de la ventana y con iluminación de las notas que suenan.
- Clic en una nota: la selecciona y la reproduce. Doble clic en un espacio vacío: crea una nota. Doble clic en una nota: la elimina. Nuevo botón Pausa.
- El sintetizador MIDI se precarga al abrir el módulo para que la primera tecla suene sin retraso.
- Prueba automática PianoViewRenderTest (dibujado, teclas blancas y negras, crear y eliminar notas).
- Eliminación de comentarios del código; se conservan los identificadores OMP-ID únicos por clase y función.

## [1.0.2] - 2026-11-26
### Nomenclatura OMP_MPO
- Prefijo `OMP_MPO_` en el nombre de todas las clases, records, enums, interfaces, métodos, campos, parámetros y variables locales del proyecto (main, test y `scripts/build`). Los archivos `.java` se renombraron igual (`OMP_MPO_Main.java`, `OMP_MPO_AnalysisController.java`, etc.).
- Eliminadas todas las líneas de comentario `// OMP-ID`; el código no tiene comentarios.
- FXML actualizados: `fx:controller`, `fx:id` y manejadores `#OMP_MPO_...`.
- `pom.xml` y `build-installer.ps1` apuntan a `com.musicai.studio.OMP_MPO_Main`. Funciones y variables internas de PowerShell con prefijo `OMP_MPO_`.
- Sin prefijo por requisito técnico: `main`, `initialize`, `start`, `stop`, `close`, `toString`, `equals`, `hashCode`, `handle`; constantes de enum (persistidas en SQLite); parámetros de línea de comandos de los scripts.
- Verificación: compilación correcta, 21 pruebas sin fallos y autodiagnóstico `--selftest` OK.
