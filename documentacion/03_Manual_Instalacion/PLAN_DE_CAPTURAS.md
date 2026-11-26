# Plan de capturas: Manual de instalación de MUSICAI STUDIO

## Antes de empezar
- **Espacio en C:** debe tener al menos 2 GB libres. La instalación ocupa unos 560 MB, y Windows usa espacio adicional temporal y una copia del instalador.
- **Instalación previa:** si MUSICAI STUDIO ya estuviera instalado, desinstálelo primero, para que el asistente muestre todas las pantallas.
- **Cómo capturar:** `Win + Shift + S`, elegir **Recorte de ventana** (salvo donde se indique **pantalla completa**) y guardar como PNG en
  `D:\MUSICAI STUDIO\documentacion\03_Manual_Instalacion\capturas\` con el nombre indicado.
- **Idioma:** el asistente de instalación aparece en inglés. Es el comportamiento normal de la herramienta de empaquetado.
- **Orden:** hacer las capturas en orden. La desinstalación va al final.

## A. Descarga
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 01 | Abrir el enlace de Google Drive en el navegador | Nombre `MUSICAI STUDIO-1.0.0.zip` y el botón de descarga | `01_drive_archivo.png` |
| 02 | Pulsar **Descargar** | Aviso "Google Drive no puede analizar este archivo en busca de virus" con el botón **Descargar de todas formas** | `02_drive_aviso_descarga.png` |
| 03 | Pulsar **Descargar de todas formas**, esperar y abrir la carpeta **Descargas** | El archivo `MUSICAI STUDIO-1.0.0.zip` en el Explorador | `03_zip_descargado.png` |

## B. Extracción
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 04 | Clic derecho en el zip → **Extraer todo…** | Ventana "Extraer carpetas comprimidas" con la carpeta de destino | `04_extraer_todo.png` |
| 05 | Pulsar **Extraer** | Carpeta con `MUSICAI STUDIO-1.0.0.exe` y su icono | `05_instalador_extraido.png` |

## C. Instalación
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 06 | Doble clic en el `.exe`. Si aparece "Windows protegió su PC", pulsar **Más información** | El aviso con el botón **Ejecutar de todas formas** (si no aparece, omitir esta captura) | `06_smartscreen.png` |
| 07 | Pulsar **Ejecutar de todas formas**, si procede, y esperar el asistente | Pantalla de bienvenida (*Welcome*) | `07_asistente_bienvenida.png` |
| 08 | **Next** | Contrato de licencia (*License Agreement*) con la casilla de aceptación marcada | `08_licencia.png` |
| 09 | Marcar la aceptación → **Next** | Carpeta de destino (*Destination Folder*) | `09_carpeta_destino.png` |
| 10 | **Next** | Pantalla *Shortcuts* con *Create desktop shortcut(s)* y *Create start menu shortcut(s)* marcadas | `10_accesos_directos.png` |
| 11 | **Next** | Listo para instalar (*Ready to install*) | `11_listo_instalar.png` |
| — | **Install** → en el Control de cuentas de usuario pulsar **Sí** | Windows no permite capturar esta pantalla; no hace falta | — |
| 12 | Durante la instalación | Barra de progreso | `12_progreso_instalacion.png` |
| 13 | Al terminar | Pantalla final (*Completed*) con el botón **Finish** | `13_instalacion_completada.png` |

## D. Primera ejecución
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 14 | Pulsar Inicio y escribir "MUSICAI" | MUSICAI STUDIO con su logo en los resultados (**pantalla completa**) | `14_menu_inicio.png` |
| 15 | Abrir la aplicación y esperar 5 s | Dashboard con "Basic Pitch listo para transcripción local." y "FFmpeg: Disponible" | `15_primera_ejecucion.png` |

## E. Funcionamiento sin conexión
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 16 | Desactivar el Wi-Fi o desconectar el cable de red, importar una canción y analizarla | Resultados del análisis y el icono de red sin conexión en la barra de tareas (**pantalla completa**). Después, volver a conectarse | `16_funcionamiento_offline.png` |

## F. Ubicación de archivos
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 17 | Explorador → `C:\Program Files\MUSICAI STUDIO` (o la carpeta elegida en la captura 09) | Carpetas `app`, `runtime` y el archivo `MUSICAI STUDIO.exe` | `17_carpeta_instalacion.png` |
| 18 | Escribir `%LOCALAPPDATA%\MUSICAI STUDIO` en la barra de direcciones del Explorador | Carpetas `cache`, `database` y `logs` | `18_carpeta_datos.png` |
| 19 | En la aplicación instalada: **Modelos y Ajustes** | Rutas de SQLite y FFmpeg en la sección "Base de Datos y Copias de Seguridad" | `19_rutas_en_ajustes.png` |

## G. Desinstalación (al final)
| N.º | Acción | Debe verse | Archivo |
|---|---|---|---|
| 20 | Configuración → Aplicaciones → Aplicaciones instaladas → buscar "MUSICAI" → menú **⋯** | La opción **Desinstalar** | `20_aplicaciones_instaladas.png` |
| 21 | Pulsar **Desinstalar** | Confirmación de Windows antes de desinstalar | `21_confirmar_desinstalacion.png` |

Después de la captura 21, puede confirmar la desinstalación y volver a instalar la aplicación.
