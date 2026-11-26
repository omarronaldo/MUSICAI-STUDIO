package com.musicai.studio.application;

import com.musicai.studio.ai.OMP_MPO_BasicPitchEngine;
import com.musicai.studio.ai.OMP_MPO_ModelManager;
import com.musicai.studio.analysis.OMP_MPO_FrequencyAnalyzer;
import com.musicai.studio.analysis.OMP_MPO_PolyphonicAnalyzer;
import com.musicai.studio.audio.OMP_MPO_AudioDecoder;
import com.musicai.studio.audio.OMP_MPO_AudioImporter;
import com.musicai.studio.database.OMP_MPO_DatabaseManager;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import com.musicai.studio.model.OMP_MPO_ModelInfo;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_AppPaths;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class OMP_MPO_SelfTest {

    private OMP_MPO_SelfTest() {
    }

    public static int OMP_MPO_run() {
        StringBuilder OMP_MPO_report = new StringBuilder();
        boolean OMP_MPO_ok = true;
        try {
            OMP_MPO_report.append("MUSICAI STUDIO - autodiagnóstico\n");
            OMP_MPO_report.append("Java: ").append(System.getProperty("java.version"))
                    .append(" (").append(System.getProperty("java.home")).append(")\n");
            OMP_MPO_report.append("Instalado: ").append(OMP_MPO_AppPaths.OMP_MPO_isInstalled()).append('\n');
            OMP_MPO_report.append("Recursos: ").append(OMP_MPO_AppPaths.OMP_MPO_resourceRoot()).append('\n');
            OMP_MPO_report.append("Datos: ").append(OMP_MPO_AppPaths.OMP_MPO_dataRoot()).append('\n');

            OMP_MPO_DatabaseManager OMP_MPO_db = new OMP_MPO_DatabaseManager();
            OMP_MPO_report.append("SQLite: OK ").append(OMP_MPO_db.OMP_MPO_getDbPath()).append('\n');

            OMP_MPO_AudioDecoder OMP_MPO_decoder = new OMP_MPO_AudioDecoder();
            OMP_MPO_report.append("FFmpeg: ").append(OMP_MPO_decoder.OMP_MPO_resolveFfmpegExecutable().map(Path::toString).orElse("NO ENCONTRADO")).append('\n');
            OMP_MPO_report.append("FFprobe: ").append(OMP_MPO_decoder.OMP_MPO_resolveFfprobeExecutable().map(Path::toString).orElse("NO ENCONTRADO")).append('\n');
            OMP_MPO_ok &= OMP_MPO_decoder.OMP_MPO_isFfmpegAvailable();

            try (OMP_MPO_ModelManager OMP_MPO_models = new OMP_MPO_ModelManager()) {
                OMP_MPO_ModelInfo OMP_MPO_bp = OMP_MPO_models.OMP_MPO_getModel(OMP_MPO_ModelManager.OMP_MPO_MODEL_BASIC_PITCH).orElseThrow();
                OMP_MPO_report.append("Modelo IA Basic Pitch: ").append(OMP_MPO_bp.OMP_MPO_getStatus()).append(" - ").append(OMP_MPO_bp.OMP_MPO_getMessage()).append('\n');
                OMP_MPO_ok &= OMP_MPO_bp.OMP_MPO_getStatus() == OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.READY;

                int OMP_MPO_sr = 44100;
                int[] OMP_MPO_melody = {60, 64, 67, 72};
                float[] OMP_MPO_mono = new float[(int) (OMP_MPO_sr * 2.6)];
                for (int OMP_MPO_n = 0; OMP_MPO_n < OMP_MPO_melody.length; OMP_MPO_n++) {
                    double OMP_MPO_f0 = 440.0 * Math.pow(2.0, (OMP_MPO_melody[OMP_MPO_n] - 69) / 12.0);
                    int OMP_MPO_s0 = (int) ((0.3 + OMP_MPO_n * 0.55) * OMP_MPO_sr);
                    for (int OMP_MPO_i = 0; OMP_MPO_i < (int) (0.5 * OMP_MPO_sr) && OMP_MPO_s0 + OMP_MPO_i < OMP_MPO_mono.length; OMP_MPO_i++) {
                        double OMP_MPO_t = (double) OMP_MPO_i / OMP_MPO_sr;
                        double OMP_MPO_env = Math.min(1.0, OMP_MPO_t / 0.005) * Math.exp(-2.5 * OMP_MPO_t);
                        double OMP_MPO_v = 0;
                        for (int OMP_MPO_h = 1; OMP_MPO_h <= 5; OMP_MPO_h++) OMP_MPO_v += Math.sin(2 * Math.PI * OMP_MPO_f0 * OMP_MPO_h * OMP_MPO_t) / (OMP_MPO_h * 1.4);
                        OMP_MPO_mono[OMP_MPO_s0 + OMP_MPO_i] += (float) (0.3 * OMP_MPO_env * OMP_MPO_v);
                    }
                }
                Path OMP_MPO_wav = OMP_MPO_AppPaths.OMP_MPO_cacheDir().resolve("selftest-input.wav");
                OMP_MPO_decoder.OMP_MPO_writeWav(new OMP_MPO_AudioBuffer(OMP_MPO_mono, new float[][]{OMP_MPO_mono}, OMP_MPO_sr, 1), OMP_MPO_wav);

                OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_imported = new OMP_MPO_AudioImporter()
                        .OMP_MPO_importAudio(OMP_MPO_wav, OMP_MPO_BasicPitchEngine.OMP_MPO_TARGET_SAMPLE_RATE, true);
                OMP_MPO_report.append("Importación: ").append(OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getSampleRate()).append(" Hz, ")
                        .append(String.format(java.util.Locale.ROOT, "%.2f s", OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getDurationSeconds())).append('\n');

                OMP_MPO_PolyphonicAnalyzer OMP_MPO_analyzer = new OMP_MPO_PolyphonicAnalyzer(new OMP_MPO_BasicPitchEngine(OMP_MPO_models), new OMP_MPO_FrequencyAnalyzer());
                OMP_MPO_PolyphonicAnalyzer.OMP_MPO_PolyphonicResult OMP_MPO_result = OMP_MPO_analyzer.OMP_MPO_analyze(
                        OMP_MPO_imported.OMP_MPO_buffer(), 0.35, "selftest", new AtomicBoolean(false), OMP_MPO_p -> { });
                OMP_MPO_report.append("Motor: ").append(OMP_MPO_result.OMP_MPO_engineName()).append('\n');
                List<OMP_MPO_MusicalNote> OMP_MPO_notes = OMP_MPO_result.OMP_MPO_notes();
                StringBuilder OMP_MPO_found = new StringBuilder();
                for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_notes) OMP_MPO_found.append(OMP_MPO_note.OMP_MPO_getFullName()).append(' ');
                OMP_MPO_report.append("Notas detectadas: ").append(OMP_MPO_found.toString().trim())
                        .append(" (esperadas: C4 E4 G4 C5)\n");
                boolean OMP_MPO_melodyOk = OMP_MPO_notes.size() == OMP_MPO_melody.length;
                for (int OMP_MPO_i = 0; OMP_MPO_melodyOk && OMP_MPO_i < OMP_MPO_melody.length; OMP_MPO_i++) {
                    OMP_MPO_melodyOk = OMP_MPO_notes.get(OMP_MPO_i).OMP_MPO_getMidiNumber() == OMP_MPO_melody[OMP_MPO_i];
                }
                OMP_MPO_ok &= OMP_MPO_melodyOk;
                Files.deleteIfExists(OMP_MPO_wav);
            }
        } catch (Throwable OMP_MPO_t) {
            OMP_MPO_ok = false;
            StringWriter OMP_MPO_sw = new StringWriter();
            OMP_MPO_t.printStackTrace(new PrintWriter(OMP_MPO_sw));
            OMP_MPO_report.append("ERROR: ").append(OMP_MPO_sw);
        }
        OMP_MPO_report.append("RESULTADO: ").append(OMP_MPO_ok ? "OK" : "FALLO").append('\n');
        try {
            Path OMP_MPO_out = OMP_MPO_AppPaths.OMP_MPO_dataRoot().resolve("selftest.txt");
            Files.createDirectories(OMP_MPO_out.getParent());
            Files.writeString(OMP_MPO_out, OMP_MPO_report.toString(), StandardCharsets.UTF_8);
        } catch (Exception OMP_MPO_ignored) {
        }
        System.out.println(OMP_MPO_report);
        return OMP_MPO_ok ? 0 : 1;
    }
}
