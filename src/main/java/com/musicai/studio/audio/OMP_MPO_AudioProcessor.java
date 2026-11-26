package com.musicai.studio.audio;

import be.tarsos.dsp.util.fft.FFT;
import be.tarsos.dsp.util.fft.HannWindow;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

public class OMP_MPO_AudioProcessor {

    public record OMP_MPO_SpectralAnalysis(
            float[][] OMP_MPO_spectrogramDbFrames,
            double[][] OMP_MPO_chromagramFrames,
            double[] OMP_MPO_spectralFlux,
            double[] OMP_MPO_averageSpectrum,
            double OMP_MPO_hopSeconds,
            int OMP_MPO_fftSize,
            int OMP_MPO_sampleRate
    ) {
    }

    public OMP_MPO_SpectralAnalysis OMP_MPO_computeSpectralFeatures(float[] OMP_MPO_monoSamples, int OMP_MPO_sampleRate, int OMP_MPO_fftSize, int OMP_MPO_hopSize) {
        if (OMP_MPO_monoSamples == null || OMP_MPO_monoSamples.length == 0) {
            return new OMP_MPO_SpectralAnalysis(new float[0][0], new double[0][12], new double[0], new double[OMP_MPO_fftSize / 2],
                    (double) OMP_MPO_hopSize / OMP_MPO_sampleRate, OMP_MPO_fftSize, OMP_MPO_sampleRate);
        }
        int OMP_MPO_numFrames = Math.max(1, 1 + Math.max(0, OMP_MPO_monoSamples.length - OMP_MPO_fftSize) / OMP_MPO_hopSize);
        int OMP_MPO_bins = OMP_MPO_fftSize / 2;
        float[][] OMP_MPO_spec = new float[OMP_MPO_numFrames][OMP_MPO_bins];
        double[][] OMP_MPO_chroma = new double[OMP_MPO_numFrames][12];
        double[] OMP_MPO_flux = new double[OMP_MPO_numFrames];
        double[] OMP_MPO_avgSpec = new double[OMP_MPO_bins];

        FFT OMP_MPO_fft = new FFT(OMP_MPO_fftSize, new HannWindow());
        float[] OMP_MPO_frameBuffer = new float[OMP_MPO_fftSize];
        float[] OMP_MPO_amplitudes = new float[OMP_MPO_bins];
        float[] OMP_MPO_prevAmplitudes = new float[OMP_MPO_bins];

        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_numFrames; OMP_MPO_f++) {
            int OMP_MPO_offset = OMP_MPO_f * OMP_MPO_hopSize;
            java.util.Arrays.fill(OMP_MPO_frameBuffer, 0f);
            int OMP_MPO_copy = Math.min(OMP_MPO_fftSize, OMP_MPO_monoSamples.length - OMP_MPO_offset);
            if (OMP_MPO_copy > 0) {
                System.arraycopy(OMP_MPO_monoSamples, OMP_MPO_offset, OMP_MPO_frameBuffer, 0, OMP_MPO_copy);
            }
            OMP_MPO_fft.forwardTransform(OMP_MPO_frameBuffer);
            OMP_MPO_fft.modulus(OMP_MPO_frameBuffer, OMP_MPO_amplitudes);

            double OMP_MPO_frameFlux = 0.0;
            for (int OMP_MPO_b = 1; OMP_MPO_b < OMP_MPO_bins; OMP_MPO_b++) {
                float OMP_MPO_mag = OMP_MPO_amplitudes[OMP_MPO_b];
                OMP_MPO_spec[OMP_MPO_f][OMP_MPO_b] = (float) (20.0 * Math.log10(Math.max(OMP_MPO_mag, 1e-6)));
                OMP_MPO_avgSpec[OMP_MPO_b] += OMP_MPO_mag;

                double OMP_MPO_diff = OMP_MPO_mag - OMP_MPO_prevAmplitudes[OMP_MPO_b];
                if (OMP_MPO_diff > 0) {
                    OMP_MPO_frameFlux += OMP_MPO_diff;
                }
                OMP_MPO_prevAmplitudes[OMP_MPO_b] = OMP_MPO_mag;

                double OMP_MPO_freq = (double) OMP_MPO_b * OMP_MPO_sampleRate / OMP_MPO_fftSize;
                if (OMP_MPO_freq >= 55.0 && OMP_MPO_freq <= 4186.0) {
                    int OMP_MPO_midi = OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(OMP_MPO_freq);
                    int OMP_MPO_pitchClass = Math.floorMod(OMP_MPO_midi, 12);
                    OMP_MPO_chroma[OMP_MPO_f][OMP_MPO_pitchClass] += OMP_MPO_mag * OMP_MPO_mag;
                }
            }
            OMP_MPO_flux[OMP_MPO_f] = OMP_MPO_frameFlux;

            double OMP_MPO_chromaSum = 0.0;
            for (int OMP_MPO_p = 0; OMP_MPO_p < 12; OMP_MPO_p++) OMP_MPO_chromaSum += OMP_MPO_chroma[OMP_MPO_f][OMP_MPO_p];
            if (OMP_MPO_chromaSum > 1e-9) {
                for (int OMP_MPO_p = 0; OMP_MPO_p < 12; OMP_MPO_p++) OMP_MPO_chroma[OMP_MPO_f][OMP_MPO_p] /= OMP_MPO_chromaSum;
            }
        }

        for (int OMP_MPO_b = 0; OMP_MPO_b < OMP_MPO_bins; OMP_MPO_b++) {
            OMP_MPO_avgSpec[OMP_MPO_b] /= OMP_MPO_numFrames;
        }

        return new OMP_MPO_SpectralAnalysis(
                OMP_MPO_spec,
                OMP_MPO_chroma,
                OMP_MPO_flux,
                OMP_MPO_avgSpec,
                (double) OMP_MPO_hopSize / OMP_MPO_sampleRate,
                OMP_MPO_fftSize,
                OMP_MPO_sampleRate
        );
    }

    private static final int OMP_MPO_SINC_ZERO_CROSSINGS = 16;
    private static final int OMP_MPO_SINC_TABLE_RESOLUTION = 512;
    private static final float[] OMP_MPO_SINC_TABLE = OMP_MPO_buildKaiserSincTable(8.6);

    public static float[] OMP_MPO_resampleHighQuality(float[] OMP_MPO_input, double OMP_MPO_srcRate, double OMP_MPO_dstRate) {
        if (OMP_MPO_input == null || OMP_MPO_input.length == 0 || Math.abs(OMP_MPO_srcRate - OMP_MPO_dstRate) < 1e-9) {
            return OMP_MPO_input;
        }
        double OMP_MPO_ratio = OMP_MPO_dstRate / OMP_MPO_srcRate;
        double OMP_MPO_cutoff = Math.min(1.0, OMP_MPO_ratio) * 0.94;
        double OMP_MPO_halfWidth = OMP_MPO_SINC_ZERO_CROSSINGS / OMP_MPO_cutoff;
        int OMP_MPO_outLen = Math.max(1, (int) Math.floor(OMP_MPO_input.length * OMP_MPO_ratio));
        float[] OMP_MPO_output = new float[OMP_MPO_outLen];
        int OMP_MPO_last = OMP_MPO_input.length - 1;
        int OMP_MPO_tableMax = OMP_MPO_SINC_TABLE.length - 2;
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_outLen; OMP_MPO_i++) {
            double OMP_MPO_t = OMP_MPO_i / OMP_MPO_ratio;
            int OMP_MPO_lo = Math.max(0, (int) Math.ceil(OMP_MPO_t - OMP_MPO_halfWidth));
            int OMP_MPO_hi = Math.min(OMP_MPO_last, (int) Math.floor(OMP_MPO_t + OMP_MPO_halfWidth));
            double OMP_MPO_sum = 0.0;
            for (int OMP_MPO_j = OMP_MPO_lo; OMP_MPO_j <= OMP_MPO_hi; OMP_MPO_j++) {
                double OMP_MPO_pos = Math.abs(OMP_MPO_t - OMP_MPO_j) * OMP_MPO_cutoff * OMP_MPO_SINC_TABLE_RESOLUTION;
                int OMP_MPO_idx = (int) OMP_MPO_pos;
                if (OMP_MPO_idx > OMP_MPO_tableMax) {
                    continue;
                }
                double OMP_MPO_frac = OMP_MPO_pos - OMP_MPO_idx;
                double OMP_MPO_k = OMP_MPO_SINC_TABLE[OMP_MPO_idx] + (OMP_MPO_SINC_TABLE[OMP_MPO_idx + 1] - OMP_MPO_SINC_TABLE[OMP_MPO_idx]) * OMP_MPO_frac;
                OMP_MPO_sum += OMP_MPO_input[OMP_MPO_j] * OMP_MPO_k;
            }
            OMP_MPO_output[OMP_MPO_i] = (float) (OMP_MPO_sum * OMP_MPO_cutoff);
        }
        return OMP_MPO_output;
    }

    private static float[] OMP_MPO_buildKaiserSincTable(double OMP_MPO_beta) {
        int OMP_MPO_n = OMP_MPO_SINC_ZERO_CROSSINGS * OMP_MPO_SINC_TABLE_RESOLUTION;
        float[] OMP_MPO_table = new float[OMP_MPO_n + 2];
        double OMP_MPO_i0Beta = OMP_MPO_besselI0(OMP_MPO_beta);
        for (int OMP_MPO_k = 0; OMP_MPO_k <= OMP_MPO_n; OMP_MPO_k++) {
            double OMP_MPO_x = (double) OMP_MPO_k / OMP_MPO_SINC_TABLE_RESOLUTION;
            double OMP_MPO_sinc = OMP_MPO_k == 0 ? 1.0 : Math.sin(Math.PI * OMP_MPO_x) / (Math.PI * OMP_MPO_x);
            double OMP_MPO_r = OMP_MPO_x / OMP_MPO_SINC_ZERO_CROSSINGS;
            double OMP_MPO_window = OMP_MPO_besselI0(OMP_MPO_beta * Math.sqrt(Math.max(0.0, 1.0 - OMP_MPO_r * OMP_MPO_r))) / OMP_MPO_i0Beta;
            OMP_MPO_table[OMP_MPO_k] = (float) (OMP_MPO_sinc * OMP_MPO_window);
        }
        OMP_MPO_table[OMP_MPO_n + 1] = 0f;
        return OMP_MPO_table;
    }

    private static double OMP_MPO_besselI0(double OMP_MPO_x) {
        double OMP_MPO_sum = 1.0;
        double OMP_MPO_term = 1.0;
        double OMP_MPO_half = OMP_MPO_x / 2.0;
        for (int OMP_MPO_k = 1; OMP_MPO_k < 50; OMP_MPO_k++) {
            OMP_MPO_term *= (OMP_MPO_half / OMP_MPO_k) * (OMP_MPO_half / OMP_MPO_k);
            OMP_MPO_sum += OMP_MPO_term;
            if (OMP_MPO_term < 1e-12 * OMP_MPO_sum) {
                break;
            }
        }
        return OMP_MPO_sum;
    }

    public static float[] OMP_MPO_resampleLinear(float[] OMP_MPO_input, int OMP_MPO_srcRate, int OMP_MPO_dstRate) {
        return OMP_MPO_resampleHighQuality(OMP_MPO_input, OMP_MPO_srcRate, OMP_MPO_dstRate);
    }

    public static float[] OMP_MPO_resampleLinearFast(float[] OMP_MPO_input, int OMP_MPO_srcRate, int OMP_MPO_dstRate) {
        if (OMP_MPO_input == null || OMP_MPO_input.length == 0 || OMP_MPO_srcRate == OMP_MPO_dstRate) {
            return OMP_MPO_input;
        }
        double OMP_MPO_ratio = (double) OMP_MPO_dstRate / OMP_MPO_srcRate;
        int OMP_MPO_outLen = Math.max(1, (int) Math.round(OMP_MPO_input.length * OMP_MPO_ratio));
        float[] OMP_MPO_output = new float[OMP_MPO_outLen];
        double OMP_MPO_step = (double) OMP_MPO_srcRate / OMP_MPO_dstRate;
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_outLen; OMP_MPO_i++) {
            double OMP_MPO_srcPos = OMP_MPO_i * OMP_MPO_step;
            int OMP_MPO_idx0 = (int) OMP_MPO_srcPos;
            int OMP_MPO_idx1 = Math.min(OMP_MPO_idx0 + 1, OMP_MPO_input.length - 1);
            double OMP_MPO_frac = OMP_MPO_srcPos - OMP_MPO_idx0;
            OMP_MPO_output[OMP_MPO_i] = (float) (OMP_MPO_input[OMP_MPO_idx0] * (1.0 - OMP_MPO_frac) + OMP_MPO_input[OMP_MPO_idx1] * OMP_MPO_frac);
        }
        return OMP_MPO_output;
    }
}
