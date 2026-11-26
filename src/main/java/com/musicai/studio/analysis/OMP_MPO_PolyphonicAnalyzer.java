package com.musicai.studio.analysis;

import be.tarsos.dsp.util.fft.FFT;
import be.tarsos.dsp.util.fft.HannWindow;
import com.musicai.studio.ai.OMP_MPO_BasicPitchEngine;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.DoubleConsumer;

public class OMP_MPO_PolyphonicAnalyzer {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_PolyphonicAnalyzer.class);

    private final OMP_MPO_BasicPitchEngine OMP_MPO_basicPitchEngine;
    private final OMP_MPO_FrequencyAnalyzer OMP_MPO_frequencyAnalyzer;

    public OMP_MPO_PolyphonicAnalyzer(OMP_MPO_BasicPitchEngine OMP_MPO_basicPitchEngine, OMP_MPO_FrequencyAnalyzer OMP_MPO_frequencyAnalyzer) {
        this.OMP_MPO_basicPitchEngine = OMP_MPO_basicPitchEngine;
        this.OMP_MPO_frequencyAnalyzer = OMP_MPO_frequencyAnalyzer;
    }

    public record OMP_MPO_PolyphonicResult(List<OMP_MPO_MusicalNote> OMP_MPO_notes, String OMP_MPO_engineName) {
    }

    public OMP_MPO_PolyphonicResult OMP_MPO_analyze(OMP_MPO_AudioBuffer OMP_MPO_buffer,
                                    double OMP_MPO_confidenceThreshold,
                                    String OMP_MPO_trackId,
                                    AtomicBoolean OMP_MPO_cancelled,
                                    DoubleConsumer OMP_MPO_progressCallback) {
        if (OMP_MPO_basicPitchEngine != null && OMP_MPO_basicPitchEngine.OMP_MPO_isAvailable()) {
            double OMP_MPO_onsetThresh = Math.max(0.20, Math.min(0.85, 0.5 + (OMP_MPO_confidenceThreshold - 0.35) * 0.9));
            double OMP_MPO_frameThresh = Math.max(0.12, Math.min(0.60, 0.3 + (OMP_MPO_confidenceThreshold - 0.35) * 0.6));
            OMP_MPO_TuningEstimator.OMP_MPO_Tuning OMP_MPO_tuning = new OMP_MPO_TuningEstimator().OMP_MPO_estimate(OMP_MPO_buffer.OMP_MPO_getMonoSamples(), OMP_MPO_buffer.OMP_MPO_getSampleRate());
            double OMP_MPO_tuningCents = OMP_MPO_tuning.OMP_MPO_reliability() >= 0.25 ? OMP_MPO_tuning.OMP_MPO_cents() : 0.0;
            OMP_MPO_log.info("Afinación estimada: {} cents (A4 = {} Hz, fiabilidad {}).",
                    String.format(java.util.Locale.ROOT, "%+.1f", OMP_MPO_tuning.OMP_MPO_cents()),
                    String.format(java.util.Locale.ROOT, "%.1f", OMP_MPO_tuning.OMP_MPO_referenceA4()),
                    String.format(java.util.Locale.ROOT, "%.2f", OMP_MPO_tuning.OMP_MPO_reliability()));
            List<OMP_MPO_MusicalNote> OMP_MPO_notes = OMP_MPO_basicPitchEngine.OMP_MPO_transcribe(
                    OMP_MPO_buffer, OMP_MPO_onsetThresh, OMP_MPO_frameThresh, 0.058, OMP_MPO_tuningCents, OMP_MPO_trackId, OMP_MPO_cancelled, OMP_MPO_progressCallback);
            OMP_MPO_refineIsolatedNoteFrequencies(OMP_MPO_buffer, OMP_MPO_notes);
            double OMP_MPO_minAmplitude = Math.max(0.0, OMP_MPO_frameThresh * 0.6);
            List<OMP_MPO_MusicalNote> OMP_MPO_filtered = OMP_MPO_notes.stream()
                    .filter(OMP_MPO_n -> OMP_MPO_n.OMP_MPO_getIntensity() >= OMP_MPO_minAmplitude)
                    .filter(OMP_MPO_n -> OMP_MPO_n.OMP_MPO_getDurationSeconds() >= 0.12 || OMP_MPO_n.OMP_MPO_getConfidence() >= 0.4)
                    .toList();
            String OMP_MPO_engine = Math.abs(OMP_MPO_tuningCents) >= 10.0
                    ? String.format(java.util.Locale.ROOT, "Basic Pitch ONNX (afinación corregida %+.0f cents) + YIN", OMP_MPO_tuningCents)
                    : "Basic Pitch ONNX + Refinamiento YIN";
            return new OMP_MPO_PolyphonicResult(OMP_MPO_filtered, OMP_MPO_engine);
        }

        OMP_MPO_log.warn("Modelo Basic Pitch ONNX no disponible; ejecutando respaldo DSP polifónico multipico.");
        List<OMP_MPO_MusicalNote> OMP_MPO_dspNotes = OMP_MPO_analyzeMultiPitchDsp(OMP_MPO_buffer, OMP_MPO_confidenceThreshold, OMP_MPO_trackId, OMP_MPO_cancelled, OMP_MPO_progressCallback);
        return new OMP_MPO_PolyphonicResult(OMP_MPO_dspNotes, "DSP Multi-Pico (Sin modelo ONNX)");
    }

    private void OMP_MPO_refineIsolatedNoteFrequencies(OMP_MPO_AudioBuffer OMP_MPO_buffer, List<OMP_MPO_MusicalNote> OMP_MPO_notes) {
        if (OMP_MPO_notes.isEmpty() || OMP_MPO_buffer.OMP_MPO_getMonoSamples() == null) return;
        float[] OMP_MPO_mono = OMP_MPO_buffer.OMP_MPO_getMonoSamples();
        int OMP_MPO_sr = OMP_MPO_buffer.OMP_MPO_getSampleRate();

        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_notes.size(); OMP_MPO_i++) {
            OMP_MPO_MusicalNote OMP_MPO_note = OMP_MPO_notes.get(OMP_MPO_i);
            boolean OMP_MPO_overlaps = false;
            for (int OMP_MPO_j = 0; OMP_MPO_j < OMP_MPO_notes.size(); OMP_MPO_j++) {
                if (OMP_MPO_i == OMP_MPO_j) continue;
                OMP_MPO_MusicalNote OMP_MPO_other = OMP_MPO_notes.get(OMP_MPO_j);
                if (OMP_MPO_other.OMP_MPO_getStartSeconds() >= OMP_MPO_note.OMP_MPO_getEndSeconds()) break;
                if (OMP_MPO_other.OMP_MPO_getStartSeconds() < OMP_MPO_note.OMP_MPO_getEndSeconds() - 0.02
                        && OMP_MPO_other.OMP_MPO_getEndSeconds() > OMP_MPO_note.OMP_MPO_getStartSeconds() + 0.02) {
                    OMP_MPO_overlaps = true;
                    break;
                }
            }
            if (!OMP_MPO_overlaps && OMP_MPO_note.OMP_MPO_getDurationSeconds() >= 0.08) {
                int OMP_MPO_startSample = Math.max(0, (int) ((OMP_MPO_note.OMP_MPO_getStartSeconds() + 0.02) * OMP_MPO_sr));
                int OMP_MPO_endSample = Math.min(OMP_MPO_mono.length, (int) ((OMP_MPO_note.OMP_MPO_getEndSeconds() - 0.01) * OMP_MPO_sr));
                if (OMP_MPO_endSample - OMP_MPO_startSample >= 1024) {
                    float[] OMP_MPO_seg = Arrays.copyOfRange(OMP_MPO_mono, OMP_MPO_startSample, OMP_MPO_endSample);
                    double OMP_MPO_yinFreq = OMP_MPO_frequencyAnalyzer.OMP_MPO_estimateFundamentalYin(OMP_MPO_seg, OMP_MPO_sr);
                    if (OMP_MPO_yinFreq > 0 && OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(OMP_MPO_yinFreq) == OMP_MPO_note.OMP_MPO_getMidiNumber()) {
                        OMP_MPO_note.OMP_MPO_setFrequencyHz(OMP_MPO_yinFreq);
                    }
                }
            }
        }
    }

    private List<OMP_MPO_MusicalNote> OMP_MPO_analyzeMultiPitchDsp(OMP_MPO_AudioBuffer OMP_MPO_buffer,
                                                   double OMP_MPO_threshold,
                                                   String OMP_MPO_trackId,
                                                   AtomicBoolean OMP_MPO_cancelled,
                                                   DoubleConsumer OMP_MPO_progressCallback) {
        float[] OMP_MPO_mono = OMP_MPO_buffer.OMP_MPO_getMonoSamples();
        int OMP_MPO_sr = OMP_MPO_buffer.OMP_MPO_getSampleRate();
        int OMP_MPO_fftSize = 4096;
        int OMP_MPO_hop = 1024;
        if (OMP_MPO_mono.length < OMP_MPO_fftSize) {
            return List.of();
        }
        int OMP_MPO_numFrames = 1 + (OMP_MPO_mono.length - OMP_MPO_fftSize) / OMP_MPO_hop;
        double[][] OMP_MPO_pitchEnergy = new double[OMP_MPO_numFrames][88];

        FFT OMP_MPO_fft = new FFT(OMP_MPO_fftSize, new HannWindow());
        float[] OMP_MPO_frame = new float[OMP_MPO_fftSize];
        float[] OMP_MPO_mags = new float[OMP_MPO_fftSize / 2];

        double OMP_MPO_globalMax = 1e-6;
        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_numFrames; OMP_MPO_f++) {
            if (OMP_MPO_cancelled != null && OMP_MPO_cancelled.get()) return List.of();
            System.arraycopy(OMP_MPO_mono, OMP_MPO_f * OMP_MPO_hop, OMP_MPO_frame, 0, OMP_MPO_fftSize);
            OMP_MPO_fft.forwardTransform(OMP_MPO_frame);
            OMP_MPO_fft.modulus(OMP_MPO_frame, OMP_MPO_mags);

            for (int OMP_MPO_midi = 21; OMP_MPO_midi <= 108; OMP_MPO_midi++) {
                double OMP_MPO_f0 = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(OMP_MPO_midi);
                if (OMP_MPO_f0 * 2 >= OMP_MPO_sr / 2.0) continue;
                double OMP_MPO_e = OMP_MPO_binEnergyAround(OMP_MPO_mags, OMP_MPO_f0, OMP_MPO_sr, OMP_MPO_fftSize)
                        + 0.45 * OMP_MPO_binEnergyAround(OMP_MPO_mags, OMP_MPO_f0 * 2.0, OMP_MPO_sr, OMP_MPO_fftSize);
                OMP_MPO_pitchEnergy[OMP_MPO_f][OMP_MPO_midi - 21] = OMP_MPO_e;
                if (OMP_MPO_e > OMP_MPO_globalMax) OMP_MPO_globalMax = OMP_MPO_e;
            }
            if (OMP_MPO_progressCallback != null && OMP_MPO_f % 20 == 0) {
                OMP_MPO_progressCallback.accept((double) OMP_MPO_f / OMP_MPO_numFrames);
            }
        }

        List<OMP_MPO_MusicalNote> OMP_MPO_notes = new ArrayList<>();
        double OMP_MPO_hopSec = (double) OMP_MPO_hop / OMP_MPO_sr;
        for (int OMP_MPO_p = 0; OMP_MPO_p < 88; OMP_MPO_p++) {
            int OMP_MPO_f = 0;
            while (OMP_MPO_f < OMP_MPO_numFrames) {
                double OMP_MPO_norm = OMP_MPO_pitchEnergy[OMP_MPO_f][OMP_MPO_p] / OMP_MPO_globalMax;
                boolean OMP_MPO_strongerThanSubOctave = (OMP_MPO_p < 12) || (OMP_MPO_pitchEnergy[OMP_MPO_f][OMP_MPO_p] > OMP_MPO_pitchEnergy[OMP_MPO_f][OMP_MPO_p - 12] * 0.9);
                if (OMP_MPO_norm >= OMP_MPO_threshold && OMP_MPO_strongerThanSubOctave) {
                    int OMP_MPO_start = OMP_MPO_f;
                    double OMP_MPO_maxVal = 0;
                    while (OMP_MPO_f < OMP_MPO_numFrames && (OMP_MPO_pitchEnergy[OMP_MPO_f][OMP_MPO_p] / OMP_MPO_globalMax) >= OMP_MPO_threshold * 0.6) {
                        OMP_MPO_maxVal = Math.max(OMP_MPO_maxVal, OMP_MPO_pitchEnergy[OMP_MPO_f][OMP_MPO_p] / OMP_MPO_globalMax);
                        OMP_MPO_f++;
                    }
                    double OMP_MPO_startSec = OMP_MPO_start * OMP_MPO_hopSec;
                    double OMP_MPO_endSec = OMP_MPO_f * OMP_MPO_hopSec;
                    if (OMP_MPO_endSec - OMP_MPO_startSec >= 0.08) {
                        OMP_MPO_notes.add(new OMP_MPO_MusicalNote(21 + OMP_MPO_p, OMP_MPO_startSec, OMP_MPO_endSec, OMP_MPO_maxVal, Math.min(0.95, OMP_MPO_maxVal), OMP_MPO_trackId));
                    }
                } else {
                    OMP_MPO_f++;
                }
            }
        }
        OMP_MPO_notes.sort(Comparator.comparingDouble(OMP_MPO_MusicalNote::OMP_MPO_getStartSeconds)
                .thenComparingInt(OMP_MPO_MusicalNote::OMP_MPO_getMidiNumber));
        return OMP_MPO_notes;
    }

    private double OMP_MPO_binEnergyAround(float[] OMP_MPO_mags, double OMP_MPO_freq, int OMP_MPO_sr, int OMP_MPO_fftSize) {
        int OMP_MPO_centerBin = (int) Math.round(OMP_MPO_freq * OMP_MPO_fftSize / OMP_MPO_sr);
        double OMP_MPO_best = 0;
        for (int OMP_MPO_b = Math.max(1, OMP_MPO_centerBin - 1); OMP_MPO_b <= Math.min(OMP_MPO_mags.length - 1, OMP_MPO_centerBin + 1); OMP_MPO_b++) {
            if (OMP_MPO_mags[OMP_MPO_b] > OMP_MPO_best) OMP_MPO_best = OMP_MPO_mags[OMP_MPO_b];
        }
        return OMP_MPO_best;
    }
}
