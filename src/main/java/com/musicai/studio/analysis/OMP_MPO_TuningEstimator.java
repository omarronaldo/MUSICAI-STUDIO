package com.musicai.studio.analysis;

import be.tarsos.dsp.util.fft.FFT;
import be.tarsos.dsp.util.fft.HannWindow;

public class OMP_MPO_TuningEstimator {

    public record OMP_MPO_Tuning(double OMP_MPO_cents, double OMP_MPO_reliability) {
        public double OMP_MPO_referenceA4() {
            return 440.0 * Math.pow(2.0, OMP_MPO_cents / 1200.0);
        }
    }

    private static final int OMP_MPO_FFT_SIZE = 8192;
    private static final int OMP_MPO_MAX_FRAMES = 360;
    private static final double OMP_MPO_MIN_FREQ = 110.0;
    private static final double OMP_MPO_MAX_FREQ = 3000.0;

    public OMP_MPO_Tuning OMP_MPO_estimate(float[] OMP_MPO_mono, int OMP_MPO_sampleRate) {
        if (OMP_MPO_mono == null || OMP_MPO_mono.length < OMP_MPO_FFT_SIZE || OMP_MPO_sampleRate <= 0) {
            return new OMP_MPO_Tuning(0.0, 0.0);
        }
        int OMP_MPO_available = (OMP_MPO_mono.length - OMP_MPO_FFT_SIZE) / (OMP_MPO_FFT_SIZE / 2) + 1;
        int OMP_MPO_frames = Math.min(OMP_MPO_MAX_FRAMES, OMP_MPO_available);
        double OMP_MPO_step = OMP_MPO_available <= 1 ? 0 : (double) (OMP_MPO_mono.length - OMP_MPO_FFT_SIZE) / Math.max(1, OMP_MPO_frames - 1);

        FFT OMP_MPO_fft = new FFT(OMP_MPO_FFT_SIZE, new HannWindow());
        float[] OMP_MPO_buffer = new float[OMP_MPO_FFT_SIZE];
        float[] OMP_MPO_mags = new float[OMP_MPO_FFT_SIZE / 2];
        int OMP_MPO_minBin = Math.max(2, (int) Math.floor(OMP_MPO_MIN_FREQ * OMP_MPO_FFT_SIZE / OMP_MPO_sampleRate));
        int OMP_MPO_maxBin = Math.min(OMP_MPO_mags.length - 3, (int) Math.ceil(OMP_MPO_MAX_FREQ * OMP_MPO_FFT_SIZE / OMP_MPO_sampleRate));

        double OMP_MPO_sumCos = 0.0;
        double OMP_MPO_sumSin = 0.0;
        double OMP_MPO_sumWeight = 0.0;

        for (int OMP_MPO_f = 0; OMP_MPO_f < OMP_MPO_frames; OMP_MPO_f++) {
            int OMP_MPO_offset = (int) Math.round(OMP_MPO_f * OMP_MPO_step);
            System.arraycopy(OMP_MPO_mono, OMP_MPO_offset, OMP_MPO_buffer, 0, OMP_MPO_FFT_SIZE);
            OMP_MPO_fft.forwardTransform(OMP_MPO_buffer);
            OMP_MPO_fft.modulus(OMP_MPO_buffer, OMP_MPO_mags);

            float OMP_MPO_frameMax = 0f;
            for (int OMP_MPO_b = OMP_MPO_minBin; OMP_MPO_b <= OMP_MPO_maxBin; OMP_MPO_b++) {
                OMP_MPO_frameMax = Math.max(OMP_MPO_frameMax, OMP_MPO_mags[OMP_MPO_b]);
            }
            if (OMP_MPO_frameMax < 1e-4f) {
                continue;
            }
            float OMP_MPO_floor = OMP_MPO_frameMax * 0.08f;
            for (int OMP_MPO_b = OMP_MPO_minBin; OMP_MPO_b <= OMP_MPO_maxBin; OMP_MPO_b++) {
                float OMP_MPO_m = OMP_MPO_mags[OMP_MPO_b];
                if (OMP_MPO_m < OMP_MPO_floor || OMP_MPO_m <= OMP_MPO_mags[OMP_MPO_b - 1] || OMP_MPO_m < OMP_MPO_mags[OMP_MPO_b + 1]
                        || OMP_MPO_m <= OMP_MPO_mags[OMP_MPO_b - 2] || OMP_MPO_m < OMP_MPO_mags[OMP_MPO_b + 2]) {
                    continue;
                }
                double OMP_MPO_a = Math.log(OMP_MPO_mags[OMP_MPO_b - 1] + 1e-12);
                double OMP_MPO_c = Math.log(OMP_MPO_m + 1e-12);
                double OMP_MPO_d = Math.log(OMP_MPO_mags[OMP_MPO_b + 1] + 1e-12);
                double OMP_MPO_denom = OMP_MPO_a - 2.0 * OMP_MPO_c + OMP_MPO_d;
                if (OMP_MPO_denom >= 0) {
                    continue;
                }
                double OMP_MPO_delta = 0.5 * (OMP_MPO_a - OMP_MPO_d) / OMP_MPO_denom;
                if (Math.abs(OMP_MPO_delta) > 0.5) {
                    continue;
                }
                double OMP_MPO_freq = (OMP_MPO_b + OMP_MPO_delta) * OMP_MPO_sampleRate / OMP_MPO_FFT_SIZE;
                double OMP_MPO_midi = 69.0 + 12.0 * Math.log(OMP_MPO_freq / 440.0) / Math.log(2.0);
                double OMP_MPO_deviation = OMP_MPO_midi - Math.rint(OMP_MPO_midi);
                double OMP_MPO_angle = 2.0 * Math.PI * OMP_MPO_deviation;
                double OMP_MPO_weight = OMP_MPO_m / OMP_MPO_frameMax;
                OMP_MPO_sumCos += OMP_MPO_weight * Math.cos(OMP_MPO_angle);
                OMP_MPO_sumSin += OMP_MPO_weight * Math.sin(OMP_MPO_angle);
                OMP_MPO_sumWeight += OMP_MPO_weight;
            }
        }
        if (OMP_MPO_sumWeight < 1e-9) {
            return new OMP_MPO_Tuning(0.0, 0.0);
        }
        double OMP_MPO_meanAngle = Math.atan2(OMP_MPO_sumSin, OMP_MPO_sumCos);
        double OMP_MPO_cents = 100.0 * OMP_MPO_meanAngle / (2.0 * Math.PI);
        double OMP_MPO_reliability = Math.hypot(OMP_MPO_sumCos, OMP_MPO_sumSin) / OMP_MPO_sumWeight;
        return new OMP_MPO_Tuning(OMP_MPO_cents, OMP_MPO_reliability);
    }
}
