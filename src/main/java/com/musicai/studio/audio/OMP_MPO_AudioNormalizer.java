package com.musicai.studio.audio;

public class OMP_MPO_AudioNormalizer {

    public void OMP_MPO_removeDcOffset(float[] OMP_MPO_samples) {
        if (OMP_MPO_samples == null || OMP_MPO_samples.length == 0) return;
        double OMP_MPO_sum = 0.0;
        for (float OMP_MPO_s : OMP_MPO_samples) {
            OMP_MPO_sum += OMP_MPO_s;
        }
        float OMP_MPO_mean = (float) (OMP_MPO_sum / OMP_MPO_samples.length);
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_samples.length; OMP_MPO_i++) {
            OMP_MPO_samples[OMP_MPO_i] -= OMP_MPO_mean;
        }
    }

    public void OMP_MPO_normalizePeak(float[] OMP_MPO_samples, float OMP_MPO_targetPeak) {
        if (OMP_MPO_samples == null || OMP_MPO_samples.length == 0) return;
        float OMP_MPO_maxAbs = 0.0f;
        for (float OMP_MPO_s : OMP_MPO_samples) {
            float OMP_MPO_abs = Math.abs(OMP_MPO_s);
            if (OMP_MPO_abs > OMP_MPO_maxAbs) OMP_MPO_maxAbs = OMP_MPO_abs;
        }
        if (OMP_MPO_maxAbs < 1e-6f) return;
        float OMP_MPO_gain = OMP_MPO_targetPeak / OMP_MPO_maxAbs;
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_samples.length; OMP_MPO_i++) {
            OMP_MPO_samples[OMP_MPO_i] = Math.max(-1.0f, Math.min(1.0f, OMP_MPO_samples[OMP_MPO_i] * OMP_MPO_gain));
        }
    }

    public float OMP_MPO_computeRms(float[] OMP_MPO_samples, int OMP_MPO_offset, int OMP_MPO_length) {
        if (OMP_MPO_samples == null || OMP_MPO_length <= 0) return 0f;
        int OMP_MPO_end = Math.min(OMP_MPO_samples.length, OMP_MPO_offset + OMP_MPO_length);
        double OMP_MPO_sumSq = 0.0;
        int OMP_MPO_count = 0;
        for (int OMP_MPO_i = Math.max(0, OMP_MPO_offset); OMP_MPO_i < OMP_MPO_end; OMP_MPO_i++) {
            OMP_MPO_sumSq += OMP_MPO_samples[OMP_MPO_i] * OMP_MPO_samples[OMP_MPO_i];
            OMP_MPO_count++;
        }
        return OMP_MPO_count > 0 ? (float) Math.sqrt(OMP_MPO_sumSq / OMP_MPO_count) : 0f;
    }
}
