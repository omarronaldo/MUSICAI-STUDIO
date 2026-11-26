# DEVELOPMENT STATUS - MUSICAI STUDIO

Última actualización: 2026-11-25

## Resumen de Fases

| Fase | Nombre | Estado | Notas |
|---|---|---|---|
| Fase 1 | Preparación | Completada | Wrapper/configuración VS Code, JDK 21 y FFmpeg locales; pruebas Maven pasan con JDK 21 |
| Fase 2 | Interfaz | En progreso | Navegación cargada por prueba FXML; tema monocromático; revisión visual manual pendiente |
| Fase 3 | Audio | En progreso | Importación, reproducción, forma de onda, espectrograma y pipeline de análisis conectado |
| Fase 4 | Inteligencia artificial | En progreso | Basic Pitch ONNX se valida y puede transcribir; falta validación con corpus de referencia y métricas |
| Fase 5 | Instrumentos | En progreso | Piano y guitarra sincronizados al reproductor; digitaciones de acordes verificadas; notación profesional pendiente |
| Fase 6 | Proyectos y exportaciones | En progreso | Proyectos y análisis persisten en SQLite; exportadores aún no implementados |
| Fase 7 | Integración avanzada | Pendiente | - |
| Fase 8 | Pruebas finales | Pendiente | - |
| Fase 9 | Distribución | Completada | Instalador autocontenido jpackage + WiX; verificado con `--selftest` fuera del proyecto |

## Registro de validación del entorno
- **SO / herramientas**: Windows x64; Maven Wrapper 3.9.9.
- **Java del PATH**: 17; el proyecto incluye JDK 21 en `native/runtime/jdk-21`. El wrapper y las tareas VS Code se fijaron al JDK del proyecto cuando existe.
- **FFmpeg**: disponible en `native/ffmpeg/`.
- **Basic Pitch**: modelo ONNX validado; entrada `[batch, 43844, 1]`, salidas identificadas y hash verificado.
- **Pruebas**: 7 pruebas pasan, incluidas carga de todas las vistas FXML y cálculo de digitaciones ejecutables.

## Avance de esta continuación
- Se conectaron las vistas FXML con controladores para Dashboard, análisis, piano, guitarra, pentagrama y configuración.
- Se añadió contexto compartido para proyectos, base de datos, modelo local, importador, reproducción y edición con undo/redo de notas.
- El análisis se ejecuta en un executor fuera del hilo JavaFX y compone características espectrales, notas, acordes, tonalidad y tempo.
- Se añadieron acciones para importación local, edición de notas, configuración de modelos y copia de seguridad SQLite.
- **Limitaciones explícitas**: exportadores, separación HTDemucs, instalador y aceptación con grabaciones de referencia permanecen pendientes. Vistas de guitarra/partitura son representaciones estimadas, no notación validada profesionalmente.
- **Empaquetado**: `clean package` termina correctamente y genera `target/musicai-studio.jar`.

## Próximos pasos
1. Validar visualmente la sincronización con canciones largas y distintas afinaciones.
2. Implementar exportadores MIDI, MusicXML, PDF, CSV y WAV con pruebas de validez.
3. Incorporar pruebas sintéticas para DSP y corpus etiquetado para medir precisión de Basic Pitch.
4. Completar separación de fuentes sólo tras validar modelo, licencia, firma y posprocesamiento.
5. Implementar y probar el empaquetado con `jpackage` en Windows.

## Ajustes de reproducción y presentación
- Piano Roll y teclado resaltan notas activas y siguen automáticamente la posición de reproducción.
- La tablatura tiene escala temporal y playhead sincronizados con el mismo reproductor; auto-desplaza durante la canción.
- El diapasón muestra el acorde activo y una digitación calculada con cuerdas distintas y trastes disponibles; el listado presenta las posiciones por acorde y permite saltar al inicio del evento.
- Se reemplazó el tema de color por una interfaz en escala monocromática blanco/negro/grises.
- El módulo de guitarra ya no calcula todas las digitaciones en el hilo de JavaFX ni crea un canvas proporcional a la duración total; las digitaciones y posiciones de tablatura se preparan en segundo plano y la tablatura presenta una ventana temporal alrededor del playhead.
- La guitarra quedó limitada a seis cuerdas en afinación estándar Mi–Si–Sol–Re–La–Mi; se eliminó bajo y afinaciones alternativas. Se agregó capo ajustable 0–12 que recalcula digitaciones y tablatura, más un diagrama grande sincronizado de acordes conocidos con cuerdas apagadas/abiertas, números de dedos y cejilla.
- La barra superior dispone de minimizar y pantalla completa; F11 alterna y Esc sale de pantalla completa.
