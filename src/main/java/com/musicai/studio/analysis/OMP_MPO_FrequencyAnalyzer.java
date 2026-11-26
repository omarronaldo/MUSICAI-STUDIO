package com.musicai.studio.analysis;

import be.tarsos.dsp.pitch.PitchDetectionResult;
import be.tarsos.dsp.pitch.Yin;
import be.tarsos.dsp.util.fft.FFT;
import be.tarsos.dsp.util.fft.HannWindow;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OMP_MPO_FrequencyAnalyzer {

    public record OMP_MPO_FrequencyPeak(double OMP_MPO_frequencyHz, double OMP_MPO_magnitude, double OMP_MPO_db) {
    }

    public List<OMP_MPO_FrequencyPeak> OMP_MPO_detectSpectralPeaks(float[] OMP_MPO_monoSamples, int OMP_MPO_sampleRate, int OMP_MPO_fftSize, int OMP_MPO_maxPeaks) {
        if (OMP_MPO_monoSamples == null || OMP_MPO_monoSamples.length == 0) {
            return List.of();
        }
        float[] OMP_MPO_frame = new float[OMP_MPO_fftSize];
        int OMP_MPO_copy = Math.min(OMP_MPO_fftSize, OMP_MPO_monoSamples.length);
        System.arraycopy(OMP_MPO_monoSamples, 0, OMP_MPO_frame, 0, OMP_MPO_copy);

        FFT OMP_MPO_fft = new FFT(OMP_MPO_fftSize, new HannWindow());
        OMP_MPO_fft.forwardTransform(OMP_MPO_frame);
        float[] OMP_MPO_mags = new float[OMP_MPO_fftSize / 2];
        OMP_MPO_fft.modulus(OMP_MPO_frame, OMP_MPO_mags);

        float OMP_MPO_maxMag = 0f;
        for (float OMP_MPO_m : OMP_MPO_mags) {
            if (OMP_MPO_m > OMP_MPO_maxMag) OMP_MPO_maxMag = OMP_MPO_m;
        }
        if (OMP_MPO_maxMag < 1e-6f) {
            return List.of();
        }

        List<OMP_MPO_FrequencyPeak> OMP_MPO_peaks = new ArrayList<>();
        for (int OMP_MPO_b = 2; OMP_MPO_b < OMP_MPO_mags.length - 2; OMP_MPO_b++) {
            float OMP_MPO_m = OMP_MPO_mags[OMP_MPO_b];
            if (OMP_MPO_m > OMP_MPO_mags[OMP_MPO_b - 1] && OMP_MPO_m > OMP_MPO_mags[OMP_MPO_b + 1] && OMP_MPO_m >= OMP_MPO_maxMag * 0.12f) {
                double OMP_MPO_alpha = OMP_MPO_mags[OMP_MPO_b - 1];
                double OMP_MPO_beta = OMP_MPO_mags[OMP_MPO_b];
                double OMP_MPO_gamma = OMP_MPO_mags[OMP_MPO_b + 1];
                double OMP_MPO_denom = OMP_MPO_alpha - 2.0 * OMP_MPO_beta + OMP_MPO_gamma;
                double OMP_MPO_delta = Math.abs(OMP_MPO_denom) > 1e-9 ? 0.5 * (OMP_MPO_alpha - OMP_MPO_gamma) / OMP_MPO_denom : 0.0;
                double OMP_MPO_refinedBin = OMP_MPO_b + Math.max(-0.5, Math.min(0.5, OMP_MPO_delta));
                double OMP_MPO_freq = OMP_MPO_refinedBin * OMP_MPO_sampleRate / OMP_MPO_fftSize;
                if (OMP_MPO_freq >= 27.5 && OMP_MPO_freq <= 4200.0) {
                    double OMP_MPO_db = 20.0 * Math.log10(Math.max(OMP_MPO_m / OMP_MPO_maxMag, 1e-6));
                    OMP_MPO_peaks.add(new OMP_MPO_FrequencyPeak(OMP_MPO_freq, OMP_MPO_m / OMP_MPO_maxMag, OMP_MPO_db));
                }
            }
        }
        OMP_MPO_peaks.sort(Comparator.comparingDouble(OMP_MPO_FrequencyPeak::OMP_MPO_magnitude).reversed());
        return OMP_MPO_peaks.size() > OMP_MPO_maxPeaks ? OMP_MPO_peaks.subList(0, OMP_MPO_maxPeaks) : OMP_MPO_peaks;
    }

    public double OMP_MPO_estimateFundamentalYin(float[] OMP_MPO_monoSegment, int OMP_MPO_sampleRate) {
        if (OMP_MPO_monoSegment == null || OMP_MPO_monoSegment.length < 512) {
            return -1.0;
        }
        int OMP_MPO_windowSize = Math.min(4096, Integer.highestOneBit(OMP_MPO_monoSegment.length));
        if (OMP_MPO_windowSize < 512) return -1.0;
        float[] OMP_MPO_slice = new float[OMP_MPO_windowSize];
        System.arraycopy(OMP_MPO_monoSegment, 0, OMP_MPO_slice, 0, OMP_MPO_windowSize);

        Yin OMP_MPO_yin = new Yin(OMP_MPO_sampleRate, OMP_MPO_windowSize);
        PitchDetectionResult OMP_MPO_result = OMP_MPO_yin.getPitch(OMP_MPO_slice);
        if (OMP_MPO_result.isPitched() && OMP_MPO_result.getProbability() >= 0.70f && OMP_MPO_result.getPitch() >= 27.5f) {
            return OMP_MPO_result.getPitch();
        }
        return -1.0;
    }

    public double[] OMP_MPO_extractDominantFrequencies(OMP_MPO_AudioBuffer OMP_MPO_buffer, int OMP_MPO_maxPeaks) {
        float[] OMP_MPO_mono = OMP_MPO_buffer.OMP_MPO_getMonoSamples();
        int OMP_MPO_fftSize = 8192;
        int OMP_MPO_hop = 4096;
        if (OMP_MPO_mono.length < OMP_MPO_fftSize) {
            return OMP_MPO_detectSpectralPeaks(OMP_MPO_mono, OMP_MPO_buffer.OMP_MPO_getSampleRate(), 4096, OMP_MPO_maxPeaks)
                    .stream().mapToDouble(OMP_MPO_FrequencyPeak::OMP_MPO_frequencyHz).toArray();
        }
        double[] OMP_MPO_accum = new double[OMP_MPO_fftSize / 2];
        FFT OMP_MPO_fft = new FFT(OMP_MPO_fftSize, new HannWindow());
        float[] OMP_MPO_frame = new float[OMP_MPO_fftSize];
        float[] OMP_MPO_mags = new float[OMP_MPO_fftSize / 2];
        int OMP_MPO_count = 0;
        for (int OMP_MPO_off = 0; OMP_MPO_off + OMP_MPO_fftSize <= OMP_MPO_mono.length; OMP_MPO_off += OMP_MPO_hop) {
            System.arraycopy(OMP_MPO_mono, OMP_MPO_off, OMP_MPO_frame, 0, OMP_MPO_fftSize);
            OMP_MPO_fft.forwardTransform(OMP_MPO_frame);
            OMP_MPO_fft.modulus(OMP_MPO_frame, OMP_MPO_mags);
            for (int OMP_MPO_b = 0; OMP_MPO_b < OMP_MPO_mags.length; OMP_MPO_b++) {
                OMP_MPO_accum[OMP_MPO_b] += OMP_MPO_mags[OMP_MPO_b];
            }
            OMP_MPO_count++;
        }
        if (OMP_MPO_count == 0) return new double[0];
        double OMP_MPO_maxVal = 0;
        for (int OMP_MPO_b = 0; OMP_MPO_b < OMP_MPO_accum.length; OMP_MPO_b++) {
            OMP_MPO_accum[OMP_MPO_b] /= OMP_MPO_count;
            if (OMP_MPO_accum[OMP_MPO_b] > OMP_MPO_maxVal) OMP_MPO_maxVal = OMP_MPO_accum[OMP_MPO_b];
        }
        List<OMP_MPO_FrequencyPeak> OMP_MPO_peaks = new ArrayList<>();
        for (int OMP_MPO_b = 2; OMP_MPO_b < OMP_MPO_accum.length - 2; OMP_MPO_b++) {
            if (OMP_MPO_accum[OMP_MPO_b] > OMP_MPO_accum[OMP_MPO_b - 1] && OMP_MPO_accum[OMP_MPO_b] > OMP_MPO_accum[OMP_MPO_b + 1] && OMP_MPO_accum[OMP_MPO_b] > OMP_MPO_maxVal * 0.15) {
                double OMP_MPO_freq = (double) OMP_MPO_b * OMP_MPO_buffer.OMP_MPO_getSampleRate() / OMP_MPO_fftSize;
                if (OMP_MPO_freq >= 27.5 && OMP_MPO_freq <= 4200.0) {
                    OMP_MPO_peaks.add(new OMP_MPO_FrequencyPeak(OMP_MPO_freq, OMP_MPO_accum[OMP_MPO_b], 0));
                }
            }
        }
        OMP_MPO_peaks.sort(Comparator.comparingDouble(OMP_MPO_FrequencyPeak::OMP_MPO_magnitude).reversed());
        return OMP_MPO_peaks.stream().limit(OMP_MPO_maxPeaks).mapToDouble(OMP_MPO_FrequencyPeak::OMP_MPO_frequencyHz).toArray();
    }
}
