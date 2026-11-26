# Plan de capturas: Manual de usuario de MUSICAI STUDIO

## Preparación (una sola vez)

1. **Abrir la aplicación:** `D:\MUSICAI STUDIO\target\jpackage\MUSICAI STUDIO\MUSICAI STUDIO.exe`.
   Es la misma versión 1.0.0 que contiene el instalador. El instalador se usará en la Etapa 3.
2. **Maximizar la ventana** con el botón de maximizar de Windows. No usar "⛶ Pantalla completa".
3. **Preparar una canción** propia en MP3, de 1 a 3 minutos, preferiblemente con piano o guitarra y pocos instrumentos. Renombrarla `cancion_ejemplo.mp3` y guardarla en la carpeta **Música**.
4. **Cómo capturar:** pulsar `Win + Shift + S`, elegir **Recorte de ventana** y hacer clic en la ventana o el diálogo indicado. Después, hacer clic en la notificación, pulsar **Guardar** y guardar como **PNG** en
   `D:\MUSICAI STUDIO\documentacion\02_Manual_Usuario\capturas\` con el nombre indicado.
   No recortar, marcar ni editar las imágenes.
5. **Hacer las capturas en orden:** cada paso deja la aplicación en el estado que necesita el siguiente.

---

## CAPTURA 01: PANTALLA PRINCIPAL
- **Pantalla:** Dashboard (se abre al iniciar).
- **Acción:** abrir la aplicación y esperar unos 5 segundos.
- **Visible:** barra superior, menú lateral, tarjetas del Dashboard, tablas "Proyectos Recientes" y "Estado de Modelos Locales".
- **Estado:** el menú lateral muestra "Basic Pitch listo para transcripción local." y "FFmpeg: Disponible"; la barra superior muestra "Sin proyecto activo".
- **Tipo:** ventana completa.
- **Apartados:** 2 (Descripción de la interfaz) y 3 (Inicio de la aplicación).
- **Archivo:** `01_pantalla_principal.png`

## CAPTURA 02: DIÁLOGO NUEVO PROYECTO
- **Acción:** hacer clic en **Nuevo** (barra superior), borrar el texto y escribir `Proyecto de ejemplo`. **No pulsar Aceptar todavía.**
- **Visible:** diálogo "Crear proyecto musical" con el campo "Nombre:".
- **Tipo:** ventana del diálogo.
- **Apartado:** 4 (Creación de un proyecto).
- **Archivo:** `02_dialogo_nuevo_proyecto.png`

## CAPTURA 03: PROYECTO CREADO
- **Acción:** pulsar **Aceptar**.
- **Visible:** "Proyecto de ejemplo" en la barra superior y el mensaje "Proyecto creado: Proyecto de ejemplo" en la barra de estado inferior.
- **Tipo:** ventana completa.
- **Apartado:** 4.
- **Archivo:** `03_proyecto_creado.png`

## CAPTURA 04: SELECCIÓN DEL ARCHIVO DE AUDIO
- **Acción:** hacer clic en **Importar Audio** (barra superior), ir a **Música** y hacer **un solo clic** sobre `cancion_ejemplo.mp3`. No abrir el archivo todavía.
- **Visible:** ventana "Importar archivo de audio", el filtro "Archivos de audio" y el archivo seleccionado.
- **Tipo:** ventana del diálogo.
- **Apartado:** 5 (Importación de archivos de audio).
- **Archivo:** `04_seleccion_archivo_audio.png`

## CAPTURA 05: AUDIO IMPORTADO
- **Acción:** pulsar **Abrir**. Se abre automáticamente el módulo "Análisis Musical". Esperar al mensaje "Audio listo para analizar.".
- **Visible:** nombre del archivo, línea de datos técnicos (formato, duración, Hz, canales), forma de onda y botón "▶ Analizar Audio".
- **Tipo:** ventana completa.
- **Apartado:** 5.
- **Archivo:** `05_audio_importado.png`

## CAPTURA 06: ANÁLISIS EN PROGRESO
- **Acción:** pulsar **▶ Analizar Audio** y capturar **en los primeros segundos**, mientras la barra de progreso avanza.
- **Visible:** barra de progreso a medio avanzar y botón "Cancelar" activo.
- **Tipo:** ventana completa.
- **Apartado:** 6 (Análisis musical).
- **Archivo:** `06_analisis_en_progreso.png`
- Si el análisis termina antes de poder capturar, pulsar de nuevo **▶ Analizar Audio** y repetir.

## CAPTURA 07: RESULTADOS DEL ANÁLISIS
- **Acción:** esperar al mensaje "Análisis finalizado. Verifica los resultados antes de exportar.".
- **Visible:** Tonalidad, Tempo (BPM), Notas detectadas, Acordes detectados, Motor usado, forma de onda y frecuencias, espectrograma, y tablas de notas y de acordes con datos.
- **Tipo:** ventana completa.
- **Apartado:** 6.
- **Archivo:** `07_resultados_analisis.png`

## CAPTURA 08: REPRODUCCIÓN CON BUCLE A/B
- **Acción**, en Análisis Musical:
  1. Pulsar **▶ Play**.
  2. Hacia el segundo 10, pulsar **A**.
  3. Hacia el segundo 20, pulsar **B**.
  4. Activar **Bucle**.
  5. Capturar mientras suena.
- **Visible:** contador de tiempo, botón "Bucle" activado y el mensaje "Bucle A/B: …–… s".
- **Tipo:** ventana completa.
- **Apartado:** 8 (Reproducción y controles).
- **Archivo:** `08_reproduccion_bucle.png`
- **Después:** pulsar **⏹ Stop** y desactivar **Bucle**.

## CAPTURA 09: PIANO Y PIANO ROLL
- **Acción:** en el menú lateral, abrir **Piano y Piano Roll** y pulsar **▶ Reproducir Sincronizado**. Esperar unos 10 segundos y capturar mientras suena.
- **Visible:** botones superiores (Reproducir, Pausa, Detener, edición y Zoom), regla de tiempo, piano roll con notas y cursor, nombres de nota a la izquierda, barra de desplazamiento horizontal, la línea "Ahora: … | Acorde: …" y el teclado de 88 teclas con las teclas que suenan iluminadas.
- **Tipo:** ventana completa.
- **Apartados:** 7 (Visualización) y 9 (Edición).
- **Archivo:** `09_piano_roll.png`
- **Después:** pulsar **⏹ Detener**.

## CAPTURA 10: GUITARRA Y TABLATURA
- **Acción:** abrir **Guitarra y Tablatura** con Capo en 0 y pulsar **▶ Reproducir Sincronizado**. Capturar cuando el diagrama muestre un acorde.
- **Visible:** diagrama del acorde, diapasón, tablatura y lista "Posiciones de Acordes Detectados".
- **Tipo:** ventana completa.
- **Apartado:** 7.
- **Archivo:** `10_guitarra_tablatura.png`
- **Después:** pulsar **⏹ Detener**.

## CAPTURA 11: GUITARRA CON CAPO
- **Acción:** subir **Capo** a 2 con la flecha y hacer clic en un acorde de la lista "Posiciones de Acordes Detectados".
- **Visible:** Capo = 2, el acorde seleccionado en la lista y su diagrama.
- **Tipo:** ventana completa.
- **Apartado:** 7.
- **Archivo:** `11_guitarra_capo.png`
- **Después:** volver a poner Capo en 0.

## CAPTURA 12: PARTITURA
- **Acción:** abrir **Partituras** en el menú lateral.
- **Visible:** pentagrama con notas, selectores "Cuantización" y "Compás", y botones de edición y exportación.
- **Tipo:** ventana completa.
- **Apartado:** 7.
- **Archivo:** `12_partitura.png`

## CAPTURA 13: CUANTIZACIÓN APLICADA
- **Acción:** en Partituras, elegir Cuantización **1/8** y pulsar **Aplicar Cuantización**.
- **Visible:** "1/8" seleccionado y el pentagrama actualizado.
- **Tipo:** ventana completa.
- **Apartado:** 9 (Edición de resultados).
- **Archivo:** `13_cuantizacion.png`

## CAPTURA 14: DESHACER
- **Acción:** pulsar **↶ Deshacer** en la barra superior.
- **Visible:** el mensaje "Última edición de notas deshecha." en la barra de estado inferior.
- **Tipo:** ventana completa.
- **Apartado:** 9.
- **Archivo:** `14_deshacer.png`

## CAPTURA 15: AGREGAR NOTA
- **Acción:** abrir **Análisis Musical**, pulsar **+ Nota** y escribir `C4,5,0.5`. **No pulsar Aceptar todavía.**
- **Visible:** diálogo "Agregar nota" con el formato indicado.
- **Tipo:** ventana del diálogo.
- **Apartado:** 9.
- **Archivo:** `15_dialogo_agregar_nota.png`
- **Después:** pulsar **Aceptar**.

## CAPTURA 16: EDITAR NOTA
- **Acción:** seleccionar una fila de la tabla de notas, pulsar **Editar** y escribir `D4`. **No pulsar Aceptar todavía.**
- **Visible:** diálogo "Editar nota".
- **Tipo:** ventana del diálogo.
- **Apartado:** 9.
- **Archivo:** `16_dialogo_editar_nota.png`
- **Después:** pulsar **Aceptar**.

## CAPTURA 17: CAMBIAR ACORDE
- **Acción:** seleccionar una fila de la tabla de acordes, pulsar **Cambiar Acorde** y desplegar la lista "Calidad:".
- **Visible:** diálogo "Cambiar acorde" con la lista de calidades abierta.
- **Tipo:** `Win + Shift + S` en modo **Recorte de pantalla completa**, porque la lista desplegada es una ventana aparte.
- **Apartado:** 9.
- **Archivo:** `17_dialogo_cambiar_acorde.png`
- **Después:** pulsar **Cancelar**.

## CAPTURA 18: PROYECTO GUARDADO
- **Acción:** pulsar **Guardar** en la barra superior.
- **Visible:** el mensaje "Proyecto guardado localmente." en la barra de estado.
- **Tipo:** ventana completa.
- **Apartado:** 10 (Guardado y administración de proyectos).
- **Archivo:** `18_proyecto_guardado.png`

## CAPTURA 19: PROYECTOS RECIENTES
- **Acción:** abrir **Dashboard**, pulsar **Actualizar** y hacer clic en la fila "Proyecto de ejemplo".
- **Visible:** la tabla "Proyectos Recientes" con el proyecto seleccionado y su archivo de audio.
- **Tipo:** ventana completa.
- **Apartado:** 10.
- **Archivo:** `19_proyectos_recientes.png`

## CAPTURA 20: ABRIR PROYECTO
- **Acción:** pulsar **Abrir** en la barra superior.
- **Visible:** diálogo "Abrir proyecto" con "Proyecto de ejemplo" en la lista.
- **Tipo:** ventana del diálogo.
- **Apartado:** 10.
- **Archivo:** `20_dialogo_abrir_proyecto.png`
- **Después:** pulsar **Aceptar** y esperar a que se cargue el audio.

## CAPTURA 21: CONFIRMAR ELIMINACIÓN
- **Acción:** abrir **Dashboard**, seleccionar el proyecto y pulsar **Eliminar Seleccionado**.
- **Visible:** diálogo "Confirmar eliminación".
- **Tipo:** ventana del diálogo.
- **Apartado:** 10.
- **Archivo:** `21_confirmacion_eliminar.png`
- **IMPORTANTE:** después pulsar **Cancelar**, no Aceptar.

## CAPTURA 22: MENÚ EXPORTAR
- **Acción:** pulsar **Exportar** en la barra superior para desplegar el menú.
- **Visible:** las cinco opciones: MIDI, MusicXML, PDF, CSV y WAV.
- **Tipo:** **Recorte de pantalla completa**.
- **Apartado:** 11 (Exportación).
- **Archivo:** `22_menu_exportar.png`

## CAPTURA 23: AVISO DE EXPORTACIÓN
- **Acción:** elegir **Exportar MIDI (.mid)**.
- **Visible:** el mensaje "La exportación MIDI todavía no está implementada; no se generó ningún archivo.".
- **Tipo:** ventana del diálogo.
- **Apartado:** 11.
- **Archivo:** `23_mensaje_exportacion.png`
- **Después:** pulsar **Aceptar**.

## CAPTURA 24: MODELOS Y AJUSTES
- **Acción:** abrir **Modelos y Ajustes** en el menú lateral.
- **Visible:** tabla de modelos (Basic Pitch "Disponible"), parámetros de análisis y rutas de SQLite y FFmpeg.
- **Tipo:** ventana completa.
- **Apartados:** 2 y 12 (Solución de problemas).
- **Archivo:** `24_modelos_ajustes.png`

## CAPTURA 25: AVISO DE SEPARACIÓN DE PISTAS
- **Acción:** abrir **Análisis Musical** y pulsar **Separar Pistas (IA)**.
- **Visible:** el mensaje "Separación de pistas no disponible".
- **Tipo:** ventana del diálogo.
- **Apartados:** 12 y 13.
- **Archivo:** `25_mensaje_separar_pistas.png`
