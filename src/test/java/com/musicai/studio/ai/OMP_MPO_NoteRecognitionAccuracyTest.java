package com.musicai.studio.ai;

import com.musicai.studio.analysis.OMP_MPO_FrequencyAnalyzer;
import com.musicai.studio.analysis.OMP_MPO_PolyphonicAnalyzer;
import com.musicai.studio.analysis.OMP_MPO_TuningEstimator;
import com.musicai.studio.audio.OMP_MPO_AudioProcessor;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class OMP_MPO_NoteRecognitionAccuracyTest {

    private static final int OMP_MPO_SR = 22050;
    private static OMP_MPO_ModelManager OMP_MPO_manager;
    private static OMP_MPO_BasicPitchEngine OMP_MPO_engine;

    @BeforeAll
    static void OMP_MPO_setUp() {
        OMP_MPO_manager = new OMP_MPO_ModelManager();
        OMP_MPO_engine = new OMP_MPO_BasicPitchEngine(OMP_MPO_manager);
    }

    @AfterAll
    static void OMP_MPO_tearDown() {
        OMP_MPO_manager.close();
    }

    record OMP_MPO_Ref(int OMP_MPO_midi, double OMP_MPO_start, double OMP_MPO_end) {
    }

    static void OMP_MPO_addTone(float[] OMP_MPO_out, int OMP_MPO_midi, double OMP_MPO_start, double OMP_MPO_end, double OMP_MPO_a4, double OMP_MPO_gain) {
        double OMP_MPO_f0 = OMP_MPO_a4 * Math.pow(2.0, (OMP_MPO_midi - 69) / 12.0);
        int OMP_MPO_s0 = (int) (OMP_MPO_start * OMP_MPO_SR);
        int OMP_MPO_s1 = Math.min(OMP_MPO_out.length, (int) (OMP_MPO_end * OMP_MPO_SR));
        for (int OMP_MPO_i = OMP_MPO_s0; OMP_MPO_i < OMP_MPO_s1; OMP_MPO_i++) {
            double OMP_MPO_t = (OMP_MPO_i - OMP_MPO_s0) / (double) OMP_MPO_SR;
            double OMP_MPO_env = Math.min(1.0, OMP_MPO_t / 0.005) * Math.exp(-OMP_MPO_t * 2.2) * Math.min(1.0, (OMP_MPO_s1 - OMP_MPO_i) / (0.01 * OMP_MPO_SR));
            double OMP_MPO_v = 0;
            for (int OMP_MPO_h = 1; OMP_MPO_h <= 6; OMP_MPO_h++) {
                OMP_MPO_v += Math.sin(2 * Math.PI * OMP_MPO_f0 * OMP_MPO_h * OMP_MPO_t) / (OMP_MPO_h * 1.3);
            }
            OMP_MPO_out[OMP_MPO_i] += (float) (OMP_MPO_gain * OMP_MPO_env * OMP_MPO_v);
        }
    }

    static List<OMP_MPO_Ref> OMP_MPO_melody(double OMP_MPO_offset) {
        int[] OMP_MPO_seq = {60, 62, 64, 65, 67, 69, 71, 72, 55, 59, 62, 67};
        List<OMP_MPO_Ref> OMP_MPO_refs = new ArrayList<>();
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_seq.length; OMP_MPO_i++) {
            double OMP_MPO_s = OMP_MPO_offset + OMP_MPO_i * 0.5;
            OMP_MPO_refs.add(new OMP_MPO_Ref(OMP_MPO_seq[OMP_MPO_i], OMP_MPO_s, OMP_MPO_s + 0.45));
        }
        return OMP_MPO_refs;
    }

    static OMP_MPO_AudioBuffer OMP_MPO_render(List<OMP_MPO_Ref> OMP_MPO_refs, double OMP_MPO_seconds, double OMP_MPO_a4) {
        float[] OMP_MPO_mono = new float[(int) (OMP_MPO_seconds * OMP_MPO_SR)];
        for (OMP_MPO_Ref OMP_MPO_r : OMP_MPO_refs) OMP_MPO_addTone(OMP_MPO_mono, OMP_MPO_r.OMP_MPO_midi(), OMP_MPO_r.OMP_MPO_start(), OMP_MPO_r.OMP_MPO_end(), OMP_MPO_a4, 0.25);
        return new OMP_MPO_AudioBuffer(OMP_MPO_mono, new float[][]{OMP_MPO_mono}, OMP_MPO_SR, 1);
    }

    static int[] OMP_MPO_score(List<OMP_MPO_Ref> OMP_MPO_refs, List<OMP_MPO_MusicalNote> OMP_MPO_notes) {
        boolean[] OMP_MPO_used = new boolean[OMP_MPO_notes.size()];
        int OMP_MPO_hits = 0;
        for (OMP_MPO_Ref OMP_MPO_r : OMP_MPO_refs) {
            for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_notes.size(); OMP_MPO_i++) {
                OMP_MPO_MusicalNote OMP_MPO_n = OMP_MPO_notes.get(OMP_MPO_i);
                if (!OMP_MPO_used[OMP_MPO_i] && OMP_MPO_n.OMP_MPO_getMidiNumber() == OMP_MPO_r.OMP_MPO_midi() && Math.abs(OMP_MPO_n.OMP_MPO_getStartSeconds() - OMP_MPO_r.OMP_MPO_start()) <= 0.05) {
                    OMP_MPO_used[OMP_MPO_i] = true;
                    OMP_MPO_hits++;
                    break;
                }
            }
        }
        int OMP_MPO_fp = 0;
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_used.length; OMP_MPO_i++) {
            if (!OMP_MPO_used[OMP_MPO_i]) {
                OMP_MPO_fp++;
                System.out.println("  falso positivo: " + OMP_MPO_notes.get(OMP_MPO_i));
            }
        }
        return new int[]{OMP_MPO_hits, OMP_MPO_fp};
    }

    private List<OMP_MPO_MusicalNote> OMP_MPO_analyze(OMP_MPO_AudioBuffer OMP_MPO_buffer) {
        OMP_MPO_PolyphonicAnalyzer OMP_MPO_analyzer = new OMP_MPO_PolyphonicAnalyzer(OMP_MPO_engine, new OMP_MPO_FrequencyAnalyzer());
        return OMP_MPO_analyzer.OMP_MPO_analyze(OMP_MPO_buffer, 0.35, "test", new AtomicBoolean(false), OMP_MPO_p -> { }).OMP_MPO_notes();
    }

    @Test
    void OMP_MPO_sincResamplerPreservesToneAndRejectsAliasing() {
        int OMP_MPO_src = 44100;
        float[] OMP_MPO_in = new float[OMP_MPO_src];
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_in.length; OMP_MPO_i++) {
            OMP_MPO_in[OMP_MPO_i] = (float) (Math.sin(2 * Math.PI * 1000 * OMP_MPO_i / OMP_MPO_src) + Math.sin(2 * Math.PI * 15000 * OMP_MPO_i / OMP_MPO_src));
        }
        float[] OMP_MPO_out = OMP_MPO_AudioProcessor.OMP_MPO_resampleHighQuality(OMP_MPO_in, OMP_MPO_src, 22050);
        assertEquals(22050, OMP_MPO_out.length);
        double OMP_MPO_p1000 = OMP_MPO_goertzel(OMP_MPO_out, 22050, 1000), OMP_MPO_pAlias = OMP_MPO_goertzel(OMP_MPO_out, 22050, 7050);
        assertTrue(OMP_MPO_p1000 > 100 * OMP_MPO_pAlias, "aliasing no suprimido: " + OMP_MPO_p1000 + " vs " + OMP_MPO_pAlias);
    }

    @Test
    void OMP_MPO_tuningEstimatorDetects432Hz() {
        OMP_MPO_AudioBuffer OMP_MPO_buf = OMP_MPO_render(OMP_MPO_melody(0.2), 7.0, 432.0);
        OMP_MPO_TuningEstimator.OMP_MPO_Tuning OMP_MPO_t = new OMP_MPO_TuningEstimator().OMP_MPO_estimate(OMP_MPO_buf.OMP_MPO_getMonoSamples(), OMP_MPO_SR);
        assertEquals(-31.8, OMP_MPO_t.OMP_MPO_cents(), 4.0, "cents estimados");
        OMP_MPO_AudioBuffer OMP_MPO_std = OMP_MPO_render(OMP_MPO_melody(0.2), 7.0, 440.0);
        assertEquals(0.0, new OMP_MPO_TuningEstimator().OMP_MPO_estimate(OMP_MPO_std.OMP_MPO_getMonoSamples(), OMP_MPO_SR).OMP_MPO_cents(), 4.0);
    }

    @Test
    void OMP_MPO_recognizesMelodyAtStandardTuning() {
        assumeTrue(OMP_MPO_engine.OMP_MPO_isAvailable(), "Modelo Basic Pitch no instalado");
        List<OMP_MPO_Ref> OMP_MPO_refs = OMP_MPO_melody(0.3);
        int[] OMP_MPO_s = OMP_MPO_score(OMP_MPO_refs, OMP_MPO_analyze(OMP_MPO_render(OMP_MPO_refs, 7.0, 440.0)));
        System.out.printf("A440: %d/%d aciertos, %d falsos positivos%n", OMP_MPO_s[0], OMP_MPO_refs.size(), OMP_MPO_s[1]);
        assertTrue(OMP_MPO_s[0] >= OMP_MPO_refs.size() - 1, "aciertos=" + OMP_MPO_s[0]);
        assertTrue(OMP_MPO_s[1] <= 2, "falsos positivos=" + OMP_MPO_s[1]);
    }

    @Test
    void OMP_MPO_recognizesMelodyTunedTo432Hz() {
        assumeTrue(OMP_MPO_engine.OMP_MPO_isAvailable(), "Modelo Basic Pitch no instalado");
        List<OMP_MPO_Ref> OMP_MPO_refs = OMP_MPO_melody(0.3);
        int[] OMP_MPO_s = OMP_MPO_score(OMP_MPO_refs, OMP_MPO_analyze(OMP_MPO_render(OMP_MPO_refs, 7.0, 432.0)));
        System.out.printf("A432: %d/%d aciertos, %d falsos positivos%n", OMP_MPO_s[0], OMP_MPO_refs.size(), OMP_MPO_s[1]);
        assertTrue(OMP_MPO_s[0] >= OMP_MPO_refs.size() - 1, "aciertos=" + OMP_MPO_s[0]);
        assertTrue(OMP_MPO_s[1] <= 2, "falsos positivos=" + OMP_MPO_s[1]);
    }

    @Test
    void OMP_MPO_noTimingDriftInLongAudio() {
        assumeTrue(OMP_MPO_engine.OMP_MPO_isAvailable(), "Modelo Basic Pitch no instalado");
        List<OMP_MPO_Ref> OMP_MPO_refs = OMP_MPO_melody(150.0);
        int[] OMP_MPO_s = OMP_MPO_score(OMP_MPO_refs, OMP_MPO_analyze(OMP_MPO_render(OMP_MPO_refs, 157.0, 440.0)));
        System.out.printf("Largo (150 s): %d/%d aciertos, %d falsos positivos%n", OMP_MPO_s[0], OMP_MPO_refs.size(), OMP_MPO_s[1]);
        assertTrue(OMP_MPO_s[0] >= OMP_MPO_refs.size() - 1, "aciertos=" + OMP_MPO_s[0]);
    }

    @Test
    void OMP_MPO_recognizesChords() {
        assumeTrue(OMP_MPO_engine.OMP_MPO_isAvailable(), "Modelo Basic Pitch no instalado");
        List<OMP_MPO_Ref> OMP_MPO_refs = new ArrayList<>();
        int[][] OMP_MPO_chords = {{60, 64, 67}, {57, 60, 64}, {53, 57, 60}, {55, 59, 62}};
        for (int OMP_MPO_c = 0; OMP_MPO_c < OMP_MPO_chords.length; OMP_MPO_c++) {
            for (int OMP_MPO_m : OMP_MPO_chords[OMP_MPO_c]) OMP_MPO_refs.add(new OMP_MPO_Ref(OMP_MPO_m, 0.3 + OMP_MPO_c, 0.3 + OMP_MPO_c + 0.9));
        }
        int[] OMP_MPO_s = OMP_MPO_score(OMP_MPO_refs, OMP_MPO_analyze(OMP_MPO_render(OMP_MPO_refs, 5.0, 440.0)));
        System.out.printf("Acordes: %d/%d aciertos, %d falsos positivos%n", OMP_MPO_s[0], OMP_MPO_refs.size(), OMP_MPO_s[1]);
        assertTrue(OMP_MPO_s[0] >= OMP_MPO_refs.size() - 2, "aciertos=" + OMP_MPO_s[0]);
    }

    @Test
    void OMP_MPO_keepsRealOctaveDoublings() {
        assumeTrue(OMP_MPO_engine.OMP_MPO_isAvailable(), "Modelo Basic Pitch no instalado");
        List<OMP_MPO_Ref> OMP_MPO_refs = List.of(new OMP_MPO_Ref(48, 0.3, 1.2), new OMP_MPO_Ref(60, 0.3, 1.2),
                new OMP_MPO_Ref(43, 1.3, 2.2), new OMP_MPO_Ref(55, 1.3, 2.2));
        int[] OMP_MPO_s = OMP_MPO_score(OMP_MPO_refs, OMP_MPO_analyze(OMP_MPO_render(OMP_MPO_refs, 3.0, 440.0)));
        System.out.printf("Octavas: %d/%d aciertos, %d falsos positivos%n", OMP_MPO_s[0], OMP_MPO_refs.size(), OMP_MPO_s[1]);
        assertEquals(OMP_MPO_refs.size(), OMP_MPO_s[0], "las octavas reales deben conservarse");
    }

    private static double OMP_MPO_goertzel(float[] OMP_MPO_x, int OMP_MPO_sr, double OMP_MPO_freq) {
        double OMP_MPO_w = 2 * Math.PI * OMP_MPO_freq / OMP_MPO_sr, OMP_MPO_c = 2 * Math.cos(OMP_MPO_w), OMP_MPO_s1 = 0, OMP_MPO_s2 = 0;
        for (float OMP_MPO_v : OMP_MPO_x) {
            double OMP_MPO_s0 = OMP_MPO_v + OMP_MPO_c * OMP_MPO_s1 - OMP_MPO_s2;
            OMP_MPO_s2 = OMP_MPO_s1;
            OMP_MPO_s1 = OMP_MPO_s0;
        }
        return OMP_MPO_s1 * OMP_MPO_s1 + OMP_MPO_s2 * OMP_MPO_s2 - OMP_MPO_c * OMP_MPO_s1 * OMP_MPO_s2;
    }
}
