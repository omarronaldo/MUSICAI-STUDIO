# MUSICAI STUDIO

Aplicación de escritorio para importación y análisis musical local, desarrollada con **Java 21 LTS**, **JavaFX 21**, **ONNX Runtime**, **TarsosDSP**, **FFmpeg** y **SQLite**. El análisis de audio se ejecuta localmente; la separación de fuentes y algunas exportaciones todavía no están implementadas.

## Requisitos del entorno (Visual Studio Code)
- **Windows 10/11 (64 bits)**
- **Visual Studio Code** con las extensiones recomendadas (`.vscode/extensions.json`):
  - `vscjava.vscode-java-pack` (Extension Pack for Java: Red Hat Java, Debugger, Maven, Project Manager, Test Runner)
  - `redhat.vscode-xml` (Soporte XML / FXML)
  - `donjayamanne.git-extension-pack` (Extension Pack for Git)
- **JDK 21 LTS** (incluido localmente en `native/runtime/jdk-21` tras ejecutar `scripts/setup/setup-env.ps1`)
- **FFmpeg** (incluido localmente en `native/ffmpeg/` tras ejecutar `scripts/setup/setup-env.ps1`)

## Configuración inicial reproducible
1. Clonar o abrir el proyecto en Visual Studio Code.
2. Ejecutar el script de preparación para descargar el runtime JDK 21, FFmpeg local y Basic Pitch ONNX. Este paso requiere conexión:
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts/setup/setup-env.ps1
   ```
3. Compilar y empaquetar usando Maven Wrapper. El wrapper selecciona el JDK 21 del proyecto cuando está instalado:
   ```powershell
   .\mvnw.cmd clean package
   ```
4. Ejecutar la aplicación:
   ```powershell
   .\mvnw.cmd javafx:run
   ```
5. Ejecutar pruebas automatizadas:
   ```powershell
   .\mvnw.cmd test
   ```

## Instalador para otras PC
```powershell
powershell -ExecutionPolicy Bypass -File scripts/build/build-installer.ps1
```
Genera `dist/MUSICAI STUDIO-1.0.0.exe`, un instalador autocontenido: incluye runtime Java 21 + JavaFX, el modelo de IA Basic Pitch con ONNX Runtime, FFmpeg/FFprobe y el logo. La PC destino no necesita Java, FFmpeg, Python ni internet. WiX 3.14 se descarga automáticamente en `native/wix` (sólo en la máquina de compilación).
- El instalador se configura para la cuenta actual de Windows, sin pedir permisos de administrador. Al no estar firmado, SmartScreen puede mostrar un aviso.

- Programa instalado: carpeta de instalación por usuario elegida durante la instalación.
- Datos del usuario (base de datos, logs, caché): `%APPDATA%\MUSICAI STUDIO`. Exportaciones: `Documentos\MUSICAI STUDIO\Exportaciones`.
- Diagnóstico: `"MUSICAI STUDIO.exe" --selftest` verifica IA, FFmpeg y base de datos y escribe `%APPDATA%\MUSICAI STUDIO\selftest.txt`.
- Logo: `scripts/build/OMP_MPO_GenerateLogo.java` regenera `packaging/musicai.ico` y `src/main/resources/icons/`.

## Depuración en Visual Studio Code
El archivo `.vscode/launch.json` configura el lanzamiento y depuración directa de `com.musicai.studio.OMP_MPO_Main`. También se incluyen tareas en `.vscode/tasks.json` (`Maven: Compile & Package`, `Maven: Run JavaFX App`, `Maven: Run Tests`, `Build Windows Installer (jpackage)`).
La barra superior incluye el botón `—` para minimizar y `⛶ Pantalla completa` para alternar pantalla completa. También se puede usar `F11`; `Esc` sale de pantalla completa. La ventana mantiene los controles nativos de maximizar/restaurar de Windows.

## Estado funcional actual
- Todas las clases, métodos, campos, parámetros y variables Java llevan el prefijo `OMP_MPO_` en su propio nombre (por ejemplo `OMP_MPO_ChordDetectionService.OMP_MPO_detectChords`). El código no contiene comentarios. Solo conservan su nombre original los métodos que Java o JavaFX invocan por nombre (`main`, `initialize`, `start`, `stop`, `close`, `toString`, `equals`, `hashCode`, `handle`), los valores de los enum (se guardan en la base de datos) y los parámetros de línea de comandos de los scripts.
- Importación de WAV, MP3, FLAC, OGG, AIFF y M4A mediante FFmpeg local.
- Reproducción local, visualización de forma de onda y análisis polifónico mediante Basic Pitch ONNX cuando el modelo está disponible, con respaldo DSP.
- Detección de acordes, tonalidad, tempo y almacenamiento de proyectos/resultados en SQLite.
- Edición básica de notas y vistas de piano, guitarra/tablatura estimada y pentagrama estimado.
- Piano Roll, teclado y tablatura siguen el reloj compartido del reproductor; guitarra usa afinación estándar Mi–Si–Sol–Re–La–Mi, capo ajustable de 0 a 12 y diagramas visibles de acordes con cuerdas abiertas/apagadas y digitaciones. La lista permite saltar al comienzo de cada acorde.
- Interfaz en tema monocromático blanco y negro.
- La separación de fuentes y las exportaciones MIDI/MusicXML/PDF/CSV/WAV todavía no están implementadas. La interfaz informa cuando una de estas funciones no está disponible y no crea resultados ficticios.

El setup descarga recursos y dependencias y por ello necesita red. Una vez instaladas las dependencias, el modelo y FFmpeg, la importación y el análisis de audio se ejecutan localmente sin peticiones de red.
