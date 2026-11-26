package com.musicai.studio.ai;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import com.musicai.studio.audio.OMP_MPO_AudioProcessor;
import com.musicai.studio.exception.OMP_MPO_ModelInferenceException;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.FloatBuffer;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.DoubleConsumer;

public class OMP_MPO_BasicPitchEngine {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_BasicPitchEngine.class);

    public static final int OMP_MPO_TARGET_SAMPLE_RATE = 22050;
    public static final int OMP_MPO_AUDIO_N_SAMPLES = 43844;
    public static final int OMP_MPO_FFT_HOP = 256;
    public static final int OMP_MPO_ANNOTATIONS_N_FRAMES = 172;
    public static final int OMP_MPO_N_OVERLAP_FRAMES = 30;
    public static final int OMP_MPO_TRIM_FRAMES = OMP_MPO_N_OVERLAP_FRAMES / 2;
    public static final int OMP_MPO_USABLE_FRAMES = OMP_MPO_ANNOTATIONS_N_FRAMES - 2 * OMP_MPO_TRIM_FRAMES;
    public static final int OMP_MPO_HOP_SIZE = OMP_MPO_USABLE_FRAMES * OMP_MPO_FFT_HOP;
    public static final int OMP_MPO_FRONT_PAD = OMP_MPO_TRIM_FRAMES * OMP_MPO_FFT_HOP;
    public static final int OMP_MPO_MIDI_OFFSET = 21;
    public static final int OMP_MPO_NUM_PITCHES = 88;
    public static final double OMP_MPO_FRAMES_PER_SECOND = (double) OMP_MPO_TARGET_SAMPLE_RATE / OMP_MPO_FFT_HOP;

    private static final int OMP_MPO_ENERGY_TOLERANCE = 11;
    private static final int OMP_MPO_BATCH_SIZE = 4;
    private static final double OMP_MPO_MIN_TUNING_CORRECTION_CENTS = 10.0;

    private final OMP_MPO_ModelManager OMP_MPO_modelManager;

    public OMP_MPO_BasicPitchEngine(OMP_MPO_ModelManager OMP_MPO_modelManager) {
        this.OMP_MPO_modelManager = OMP_MPO_modelManager;
    }

    public boolean OMP_MPO_isAvailable() {
        return OMP_MPO_modelManager.OMP_MPO_isModelReady(OMP_MPO_ModelManager.OMP_MPO_MODEL_BASIC_PITCH);
    }

    public record OMP_MPO_RawModelOutputs(float[][] OMP_MPO_noteProbs, float[][] OMP_MPO_onsetProbs) {
    }

    public List<OMP_MPO_MusicalNote> OMP_MPO_transcribe(OMP_MPO_AudioBuffer OMP_MPO_buffer,
                                        double OMP_MPO_onsetThreshold,
                                        double OMP_MPO_frameThreshold,
                                        double OMP_MPO_minNoteSeconds,
                                        String OMP_MPO_trackId,
                                        AtomicBoolean OMP_MPO_cancelled,
                                        DoubleConsumer OMP_MPO_progressCallback) {
        return OMP_MPO_transcribe(OMP_MPO_buffer, OMP_MPO_onsetThreshold, OMP_MPO_frameThreshold, OMP_MPO_minNoteSeconds, 0.0,
                OMP_MPO_trackId, OMP_MPO_cancelled, OMP_MPO_progressCallback);
    }

    public List<OMP_MPO_MusicalNote> OMP_MPO_transcribe(OMP_MPO_AudioBuffer OMP_MPO_buffer,
                                        double OMP_MPO_onsetThreshold,
                                        double OMP_MPO_frameThreshold,
                                        double OMP_MPO_minNoteSeconds,
                                        double OMP_MPO_tuningCents,
                                        String OMP_MPO_trackId,
                                        AtomicBoolean OMP_MPO_cancelled,
                                        DoubleConsumer OMP_MPO_progressCallback) {
        if (!OMP_MPO_isAvailable()) {
            throw new OMP_MPO_ModelInferenceException("El modelo Basic Pitch (nmp.onnx) no está disponible.");
        }
        double OMP_MPO_cents = Math.abs(OMP_MPO_tuningCents) >= OMP_MPO_MIN_TUNING_CORRECTION_CENTS
                ? Math.max(-50.0, Math.min(50.0, OMP_MPO_tuningCents)) : 0.0;
        double OMP_MPO_timeScale = Math.pow(2.0, -OMP_MPO_cents / 1200.0);
        double OMP_MPO_effectiveSourceRate = OMP_MPO_buffer.OMP_MPO_getSampleRate() * OMP_MPO_timeScale;
        float[] OMP_MPO_audio22k = OMP_MPO_AudioProcessor.OMP_MPO_resampleHighQuality(
                OMP_MPO_buffer.OMP_MPO_getMonoSamples(), OMP_MPO_effectiveSourceRate, OMP_MPO_TARGET_SAMPLE_RATE);

        OMP_MPO_RawModelOutputs OMP_MPO_raw = OMP_MPO_runInference(OMP_MPO_audio22k, OMP_MPO_cancelled, OMP_MPO_progressCallback);
        if (OMP_MPO_cancelled != null && OMP_MPO_cancelled.get()) {
            return List.of();
        }
        int OMP_MPO_minFrames = Math.max(3, (int) Math.round(OMP_MPO_minNoteSeconds * OMP_MPO_FRAMES_PER_SECOND));
        List<OMP_MPO_MusicalNote> OMP_MPO_notes = OMP_MPO_extractNotes(OMP_MPO_raw.OMP_MPO_noteProbs(), OMP_MPO_raw.OMP_MPO_onsetProbs(),
                OMP_MPO_onsetThreshold, OMP_MPO_frameThreshold, OMP_MPO_minFrames, OMP_MPO_trackId, Double.MAX_VALUE);
        OMP_MPO_notes = OMP_MPO_removeHarmonicGhosts(OMP_MPO_notes);

        double OMP_MPO_frequencyScale = Math.pow(2.0, OMP_MPO_cents / 1200.0);
        double OMP_MPO_duration = OMP_MPO_buffer.OMP_MPO_getDurationSeconds();
        List<OMP_MPO_MusicalNote> OMP_MPO_result = new ArrayList<>(OMP_MPO_notes.size());
        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_notes) {
            double OMP_MPO_start = OMP_MPO_note.OMP_MPO_getStartSeconds() * OMP_MPO_timeScale;
            double OMP_MPO_end = Math.min(OMP_MPO_duration, OMP_MPO_note.OMP_MPO_getEndSeconds() * OMP_MPO_timeScale);
            if (OMP_MPO_end - OMP_MPO_start < 0.02) {
                continue;
            }
            OMP_MPO_note.OMP_MPO_setStartSeconds(OMP_MPO_start);
            OMP_MPO_note.OMP_MPO_setEndSeconds(OMP_MPO_end);
            OMP_MPO_note.OMP_MPO_setFrequencyHz(OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(OMP_MPO_note.OMP_MPO_getMidiNumber()) * OMP_MPO_frequencyScale);
            OMP_MPO_result.add(OMP_MPO_note);
        }
        OMP_MPO_log.info("Basic Pitch ONNX transcribió {} notas (afinación {} cents).",
                OMP_MPO_result.size(), String.format(Locale.ROOT, "%+.1f", OMP_MPO_cents));
        return OMP_MPO_result;
    }

    public OMP_MPO_RawModelOutputs OMP_MPO_runInference(float[] OMP_MPO_audio22k, AtomicBoolean OMP_MPO_cancelled, DoubleConsumer OMP_MPO_progressCallback) {
        if (OMP_MPO_audio22k == null || OMP_MPO_audio22k.length == 0) {
            return new OMP_MPO_RawModelOutputs(new float[0][OMP_MPO_NUM_PITCHES], new float[0][OMP_MPO_NUM_PITCHES]);
        }
        int OMP_MPO_totalFrames = (int) Math.ceil((double) OMP_MPO_audio22k.length / OMP_MPO_FFT_HOP);
        int OMP_MPO_nWindows = Math.max(1, (int) Math.ceil((double) OMP_MPO_totalFrames / OMP_MPO_USABLE_FRAMES));
        float[] OMP_MPO_padded = new float[(OMP_MPO_nWindows - 1) * OMP_MPO_HOP_SIZE + OMP_MPO_AUDIO_N_SAMPLES];
        System.arraycopy(OMP_MPO_audio22k, 0, OMP_MPO_padded, OMP_MPO_FRONT_PAD,
                Math.min(OMP_MPO_audio22k.length, OMP_MPO_padded.length - OMP_MPO_FRONT_PAD));

        OrtSession OMP_MPO_session = OMP_MPO_modelManager.OMP_MPO_getSession(OMP_MPO_ModelManager.OMP_MPO_MODEL_BASIC_PITCH);
        String OMP_MPO_inputName = OMP_MPO_session.getInputNames().iterator().next();

        float[][] OMP_MPO_noteArr = new float[OMP_MPO_totalFrames][];
        float[][] OMP_MPO_onsetArr = new float[OMP_MPO_totalFrames][];

        for (int OMP_MPO_first = 0; OMP_MPO_first < OMP_MPO_nWindows; OMP_MPO_first += OMP_MPO_BATCH_SIZE) {
            if (OMP_MPO_cancelled != null && OMP_MPO_cancelled.get()) {
                return new OMP_MPO_RawModelOutputs(new float[0][OMP_MPO_NUM_PITCHES], new float[0][OMP_MPO_NUM_PITCHES]);
            }
            int OMP_MPO_batch = Math.min(OMP_MPO_BATCH_SIZE, OMP_MPO_nWindows - OMP_MPO_first);
            float[] OMP_MPO_input = new float[OMP_MPO_batch * OMP_MPO_AUDIO_N_SAMPLES];
            for (int OMP_MPO_b = 0; OMP_MPO_b < OMP_MPO_batch; OMP_MPO_b++) {
                System.arraycopy(OMP_MPO_padded, (OMP_MPO_first + OMP_MPO_b) * OMP_MPO_HOP_SIZE, OMP_MPO_input, OMP_MPO_b * OMP_MPO_AUDIO_N_SAMPLES, OMP_MPO_AUDIO_N_SAMPLES);
            }
            long[] OMP_MPO_shape = {OMP_MPO_batch, OMP_MPO_AUDIO_N_SAMPLES, 1};
            try (OnnxTensor OMP_MPO_inputTensor = OnnxTensor.createTensor(
                    OMP_MPO_modelManager.OMP_MPO_getInferenceEngine().OMP_MPO_getEnvironment(), FloatBuffer.wrap(OMP_MPO_input), OMP_MPO_shape);
                 OrtSession.Result OMP_MPO_result = OMP_MPO_session.run(Map.of(OMP_MPO_inputName, OMP_MPO_inputTensor))) {

                float[][][] OMP_MPO_notes = (float[][][]) OMP_MPO_result.get("StatefulPartitionedCall:1").orElseThrow().getValue();
                float[][][] OMP_MPO_onsets = (float[][][]) OMP_MPO_result.get("StatefulPartitionedCall:2").orElseThrow().getValue();
                for (int OMP_MPO_b = 0; OMP_MPO_b < OMP_MPO_batch; OMP_MPO_b++) {
                    int OMP_MPO_base = (OMP_MPO_first + OMP_MPO_b) * OMP_MPO_USABLE_FRAMES;
                    for (int OMP_MPO_k = 0; OMP_MPO_k < OMP_MPO_USABLE_FRAMES; OMP_MPO_k++) {
                        int OMP_MPO_g = OMP_MPO_base + OMP_MPO_k;
                        if (OMP_MPO_g >= OMP_MPO_totalFrames) {
                            break;
                        }
                        OMP_MPO_noteArr[OMP_MPO_g] = OMP_MPO_notes[OMP_MPO_b][OMP_MPO_TRIM_FRAMES + OMP_MPO_k];
                        OMP_MPO_onsetArr[OMP_MPO_g] = OMP_MPO_onsets[OMP_MPO_b][OMP_MPO_TRIM_FRAMES + OMP_MPO_k];
                    }
                }
            } catch (OrtException OMP_MPO_e) {
                throw new OMP_MPO_ModelInferenceException("Fallo en inferencia Basic Pitch ONNX: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
            }
            if (OMP_MPO_progressCallback != null) {
                OMP_MPO_progressCallback.accept((double) Math.min(OMP_MPO_nWindows, OMP_MPO_first + OMP_MPO_batch) / OMP_MPO_nWindows);
            }
        }
        for (int OMP_MPO_g = 0; OMP_MPO_g < OMP_MPO_totalFrames; OMP_MPO_g++) {
            if (OMP_MPO_noteArr[OMP_MPO_g] == null) OMP_MPO_noteArr[OMP_MPO_g] = new float[OMP_MPO_NUM_PITCHES];
            if (OMP_MPO_onsetArr[OMP_MPO_g] == null) OMP_MPO_onsetArr[OMP_MPO_g] = new float[OMP_MPO_NUM_PITCHES];
        }
        return new OMP_MPO_RawModelOutputs(OMP_MPO_noteArr, OMP_MPO_onsetArr);
    }

    public List<OMP_MPO_MusicalNote> OMP_MPO_extractNotes(float[][] OMP_MPO_noteProbs,
                                          float[][] OMP_MPO_onsetProbs,
                                          double OMP_MPO_onsetThreshold,
                                          double OMP_MPO_frameThreshold,
                                          int OMP_MPO_minNoteLenFrames,
                                          String OMP_MPO_trackId,
                                          double OMP_MPO_maxDurationSeconds) {
        int OMP_MPO_nFrames = OMP_MPO_noteProbs.length;
        if (OMP_MPO_nFrames < 3) return List.of();

        float[][] OMP_MPO_onsets = OMP_MPO_inferOnsets(OMP_MPO_onsetProbs, OMP_MPO_noteProbs);
        float[][] OMP_MPO_remaining = new float[OMP_MPO_nFrames][];
        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_nFrames; OMP_MPO_f++) {
            OMP_MPO_remaining[OMP_MPO_f] = OMP_MPO_noteProbs[OMP_MPO_f].clone();
        }

        List<int[]> OMP_MPO_peaks = new ArrayList<>();
        for (int OMP_MPO_f = 1; OMP_MPO_f < OMP_MPO_nFrames - 1; OMP_MPO_f++) {
            for (int OMP_MPO_p = 0; OMP_MPO_p < OMP_MPO_NUM_PITCHES; OMP_MPO_p++) {
                float OMP_MPO_v = OMP_MPO_onsets[OMP_MPO_f][OMP_MPO_p];
                if (OMP_MPO_v >= OMP_MPO_onsetThreshold && OMP_MPO_v > OMP_MPO_onsets[OMP_MPO_f - 1][OMP_MPO_p] && OMP_MPO_v > OMP_MPO_onsets[OMP_MPO_f + 1][OMP_MPO_p]) {
                    OMP_MPO_peaks.add(new int[]{OMP_MPO_f, OMP_MPO_p});
                }
            }
        }

        List<OMP_MPO_MusicalNote> OMP_MPO_events = new ArrayList<>();
        for (int OMP_MPO_idx = OMP_MPO_peaks.size() - 1; OMP_MPO_idx >= 0; OMP_MPO_idx--) {
            int OMP_MPO_start = OMP_MPO_peaks.get(OMP_MPO_idx)[0];
            int OMP_MPO_p = OMP_MPO_peaks.get(OMP_MPO_idx)[1];
            if (OMP_MPO_start >= OMP_MPO_nFrames - 1) continue;

            int OMP_MPO_i = OMP_MPO_start + 1;
            int OMP_MPO_k = 0;
            while (OMP_MPO_i < OMP_MPO_nFrames - 1 && OMP_MPO_k < OMP_MPO_ENERGY_TOLERANCE) {
                if (OMP_MPO_remaining[OMP_MPO_i][OMP_MPO_p] < OMP_MPO_frameThreshold) OMP_MPO_k++;
                else OMP_MPO_k = 0;
                OMP_MPO_i++;
            }
            OMP_MPO_i -= OMP_MPO_k;
            if (OMP_MPO_i - OMP_MPO_start <= OMP_MPO_minNoteLenFrames) continue;

            double OMP_MPO_sum = 0;
            for (int OMP_MPO_f = OMP_MPO_start; OMP_MPO_f < OMP_MPO_i; OMP_MPO_f++) {
                OMP_MPO_sum += OMP_MPO_noteProbs[OMP_MPO_f][OMP_MPO_p];
                OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p] = 0f;
                if (OMP_MPO_p < OMP_MPO_NUM_PITCHES - 1) OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p + 1] = 0f;
                if (OMP_MPO_p > 0) OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p - 1] = 0f;
            }
            double OMP_MPO_amplitude = OMP_MPO_sum / (OMP_MPO_i - OMP_MPO_start);
            double OMP_MPO_onsetStrength = OMP_MPO_onsets[OMP_MPO_start][OMP_MPO_p];
            OMP_MPO_addEvent(OMP_MPO_events, OMP_MPO_start, OMP_MPO_i, OMP_MPO_p, OMP_MPO_amplitude, 0.5 * OMP_MPO_onsetStrength + 0.5 * OMP_MPO_amplitude,
                    OMP_MPO_trackId, OMP_MPO_maxDurationSeconds);
        }

        int OMP_MPO_candidateCount = 0;
        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_nFrames; OMP_MPO_f++) {
            for (int OMP_MPO_p = 0; OMP_MPO_p < OMP_MPO_NUM_PITCHES; OMP_MPO_p++) {
                if (OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p] > OMP_MPO_frameThreshold) OMP_MPO_candidateCount++;
            }
        }
        long[] OMP_MPO_candidates = new long[OMP_MPO_candidateCount];
        int OMP_MPO_c = 0;
        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_nFrames; OMP_MPO_f++) {
            for (int OMP_MPO_p = 0; OMP_MPO_p < OMP_MPO_NUM_PITCHES; OMP_MPO_p++) {
                float OMP_MPO_v = OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p];
                if (OMP_MPO_v > OMP_MPO_frameThreshold) {
                    OMP_MPO_candidates[OMP_MPO_c++] = ((long) Float.floatToIntBits(OMP_MPO_v) << 32) | ((long) OMP_MPO_f * OMP_MPO_NUM_PITCHES + OMP_MPO_p);
                }
            }
        }
        Arrays.sort(OMP_MPO_candidates);
        for (int OMP_MPO_ci = OMP_MPO_candidates.length - 1; OMP_MPO_ci >= 0; OMP_MPO_ci--) {
            int OMP_MPO_cell = (int) (OMP_MPO_candidates[OMP_MPO_ci] & 0xFFFFFFFFL);
            int OMP_MPO_mid = OMP_MPO_cell / OMP_MPO_NUM_PITCHES;
            int OMP_MPO_p = OMP_MPO_cell % OMP_MPO_NUM_PITCHES;
            if (OMP_MPO_remaining[OMP_MPO_mid][OMP_MPO_p] <= OMP_MPO_frameThreshold) continue;
            OMP_MPO_remaining[OMP_MPO_mid][OMP_MPO_p] = 0f;

            int OMP_MPO_i = OMP_MPO_mid + 1;
            int OMP_MPO_k = 0;
            while (OMP_MPO_i < OMP_MPO_nFrames - 1 && OMP_MPO_k < OMP_MPO_ENERGY_TOLERANCE) {
                if (OMP_MPO_remaining[OMP_MPO_i][OMP_MPO_p] < OMP_MPO_frameThreshold) OMP_MPO_k++;
                else OMP_MPO_k = 0;
                OMP_MPO_clearCell(OMP_MPO_remaining, OMP_MPO_i, OMP_MPO_p);
                OMP_MPO_i++;
            }
            int OMP_MPO_end = OMP_MPO_i - 1 - OMP_MPO_k;

            OMP_MPO_i = OMP_MPO_mid - 1;
            OMP_MPO_k = 0;
            while (OMP_MPO_i > 0 && OMP_MPO_k < OMP_MPO_ENERGY_TOLERANCE) {
                if (OMP_MPO_remaining[OMP_MPO_i][OMP_MPO_p] < OMP_MPO_frameThreshold) OMP_MPO_k++;
                else OMP_MPO_k = 0;
                OMP_MPO_clearCell(OMP_MPO_remaining, OMP_MPO_i, OMP_MPO_p);
                OMP_MPO_i--;
            }
            int OMP_MPO_start = OMP_MPO_i + 1 + OMP_MPO_k;
            if (OMP_MPO_end - OMP_MPO_start <= OMP_MPO_minNoteLenFrames) continue;

            double OMP_MPO_sum = 0;
            for (int OMP_MPO_f = OMP_MPO_start; OMP_MPO_f < OMP_MPO_end; OMP_MPO_f++) OMP_MPO_sum += OMP_MPO_noteProbs[OMP_MPO_f][OMP_MPO_p];
            double OMP_MPO_amplitude = OMP_MPO_sum / Math.max(1, OMP_MPO_end - OMP_MPO_start);
            OMP_MPO_addEvent(OMP_MPO_events, OMP_MPO_start, OMP_MPO_end, OMP_MPO_p, OMP_MPO_amplitude, OMP_MPO_amplitude, OMP_MPO_trackId, OMP_MPO_maxDurationSeconds);
        }

        OMP_MPO_events.sort(Comparator.comparingDouble(OMP_MPO_MusicalNote::OMP_MPO_getStartSeconds)
                .thenComparingInt(OMP_MPO_MusicalNote::OMP_MPO_getMidiNumber));
        return OMP_MPO_events;
    }

    private static void OMP_MPO_clearCell(float[][] OMP_MPO_remaining, int OMP_MPO_f, int OMP_MPO_p) {
        OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p] = 0f;
        if (OMP_MPO_p < OMP_MPO_NUM_PITCHES - 1) OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p + 1] = 0f;
        if (OMP_MPO_p > 0) OMP_MPO_remaining[OMP_MPO_f][OMP_MPO_p - 1] = 0f;
    }

    private static void OMP_MPO_addEvent(List<OMP_MPO_MusicalNote> OMP_MPO_events, int OMP_MPO_startFrame, int OMP_MPO_endFrame, int OMP_MPO_pitchIdx,
                                 double OMP_MPO_amplitude, double OMP_MPO_confidence, String OMP_MPO_trackId, double OMP_MPO_maxDurationSeconds) {
        double OMP_MPO_startSec = OMP_MPO_startFrame / OMP_MPO_FRAMES_PER_SECOND;
        double OMP_MPO_endSec = Math.min(OMP_MPO_maxDurationSeconds, OMP_MPO_endFrame / OMP_MPO_FRAMES_PER_SECOND);
        if (OMP_MPO_endSec - OMP_MPO_startSec < 0.03) return;
        OMP_MPO_events.add(new OMP_MPO_MusicalNote(OMP_MPO_MIDI_OFFSET + OMP_MPO_pitchIdx, OMP_MPO_startSec, OMP_MPO_endSec,
                Math.min(1.0, OMP_MPO_amplitude), Math.min(1.0, OMP_MPO_confidence), OMP_MPO_trackId));
    }

    static float[][] OMP_MPO_inferOnsets(float[][] OMP_MPO_onsets, float[][] OMP_MPO_frames) {
        int OMP_MPO_n = OMP_MPO_frames.length;
        float[][] OMP_MPO_diff = new float[OMP_MPO_n][OMP_MPO_NUM_PITCHES];
        float OMP_MPO_maxDiff = 0f;
        float OMP_MPO_maxOnset = 0f;
        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_n; OMP_MPO_f++) {
            for (int OMP_MPO_p = 0; OMP_MPO_p < OMP_MPO_NUM_PITCHES; OMP_MPO_p++) {
                OMP_MPO_maxOnset = Math.max(OMP_MPO_maxOnset, OMP_MPO_onsets[OMP_MPO_f][OMP_MPO_p]);
                if (OMP_MPO_f < 2) continue;
                float OMP_MPO_d1 = OMP_MPO_frames[OMP_MPO_f][OMP_MPO_p] - OMP_MPO_frames[OMP_MPO_f - 1][OMP_MPO_p];
                float OMP_MPO_d2 = OMP_MPO_frames[OMP_MPO_f][OMP_MPO_p] - OMP_MPO_frames[OMP_MPO_f - 2][OMP_MPO_p];
                float OMP_MPO_d = Math.max(0f, Math.min(OMP_MPO_d1, OMP_MPO_d2));
                OMP_MPO_diff[OMP_MPO_f][OMP_MPO_p] = OMP_MPO_d;
                OMP_MPO_maxDiff = Math.max(OMP_MPO_maxDiff, OMP_MPO_d);
            }
        }
        float[][] OMP_MPO_out = new float[OMP_MPO_n][OMP_MPO_NUM_PITCHES];
        float OMP_MPO_scale = OMP_MPO_maxDiff > 1e-9f ? OMP_MPO_maxOnset / OMP_MPO_maxDiff : 0f;
        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_n; OMP_MPO_f++) {
            for (int OMP_MPO_p = 0; OMP_MPO_p < OMP_MPO_NUM_PITCHES; OMP_MPO_p++) {
                OMP_MPO_out[OMP_MPO_f][OMP_MPO_p] = Math.max(OMP_MPO_onsets[OMP_MPO_f][OMP_MPO_p], OMP_MPO_diff[OMP_MPO_f][OMP_MPO_p] * OMP_MPO_scale);
            }
        }
        return OMP_MPO_out;
    }

    static double OMP_MPO_harmonicGhostRatio(int OMP_MPO_interval) {
        return switch (OMP_MPO_interval) {
            case 12, 19 -> 0.55;
            case 24 -> 0.65;
            case 28, 31 -> 0.85;
            default -> 0.0;
        };
    }

    static List<OMP_MPO_MusicalNote> OMP_MPO_removeHarmonicGhosts(List<OMP_MPO_MusicalNote> OMP_MPO_notes) {
        if (OMP_MPO_notes.size() < 2) return OMP_MPO_notes;
        List<OMP_MPO_MusicalNote> OMP_MPO_sorted = new ArrayList<>(OMP_MPO_notes);
        OMP_MPO_sorted.sort(Comparator.comparingDouble(OMP_MPO_MusicalNote::OMP_MPO_getStartSeconds));
        boolean[] OMP_MPO_remove = new boolean[OMP_MPO_sorted.size()];
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_sorted.size(); OMP_MPO_i++) {
            OMP_MPO_MusicalNote OMP_MPO_upper = OMP_MPO_sorted.get(OMP_MPO_i);
            for (int OMP_MPO_j = 0; OMP_MPO_j < OMP_MPO_sorted.size(); OMP_MPO_j++) {
                if (OMP_MPO_i == OMP_MPO_j) continue;
                OMP_MPO_MusicalNote OMP_MPO_lower = OMP_MPO_sorted.get(OMP_MPO_j);
                if (OMP_MPO_lower.OMP_MPO_getStartSeconds() > OMP_MPO_upper.OMP_MPO_getEndSeconds()) break;
                double OMP_MPO_maxRatio = OMP_MPO_harmonicGhostRatio(OMP_MPO_upper.OMP_MPO_getMidiNumber() - OMP_MPO_lower.OMP_MPO_getMidiNumber());
                if (OMP_MPO_maxRatio <= 0) continue;
                double OMP_MPO_onsetDelta = OMP_MPO_upper.OMP_MPO_getStartSeconds() - OMP_MPO_lower.OMP_MPO_getStartSeconds();
                if (OMP_MPO_onsetDelta < -0.03 || OMP_MPO_onsetDelta > 0.08) continue;
                double OMP_MPO_overlap = Math.min(OMP_MPO_upper.OMP_MPO_getEndSeconds(), OMP_MPO_lower.OMP_MPO_getEndSeconds())
                        - Math.max(OMP_MPO_upper.OMP_MPO_getStartSeconds(), OMP_MPO_lower.OMP_MPO_getStartSeconds());
                if (OMP_MPO_overlap < 0.8 * OMP_MPO_upper.OMP_MPO_getDurationSeconds()) continue;
                if (OMP_MPO_upper.OMP_MPO_getIntensity() < OMP_MPO_maxRatio * OMP_MPO_lower.OMP_MPO_getIntensity()) {
                    OMP_MPO_remove[OMP_MPO_i] = true;
                    break;
                }
            }
        }
        List<OMP_MPO_MusicalNote> OMP_MPO_kept = new ArrayList<>(OMP_MPO_sorted.size());
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_sorted.size(); OMP_MPO_i++) {
            if (!OMP_MPO_remove[OMP_MPO_i]) OMP_MPO_kept.add(OMP_MPO_sorted.get(OMP_MPO_i));
        }
        OMP_MPO_kept.sort(Comparator.comparingDouble(OMP_MPO_MusicalNote::OMP_MPO_getStartSeconds)
                .thenComparingInt(OMP_MPO_MusicalNote::OMP_MPO_getMidiNumber));
        return OMP_MPO_kept;
    }
}
