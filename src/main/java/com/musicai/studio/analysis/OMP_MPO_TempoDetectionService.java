package com.musicai.studio.analysis;

import java.util.ArrayList;
import java.util.List;

public class OMP_MPO_TempoDetectionService {

    public record OMP_MPO_TempoEstimate(double OMP_MPO_bpm, double OMP_MPO_confidence, List<Double> OMP_MPO_beatTimesSeconds) {
    }

    public OMP_MPO_TempoEstimate OMP_MPO_detectTempo(double[] OMP_MPO_spectralFlux, double OMP_MPO_hopSeconds, double OMP_MPO_durationSeconds) {
        if (OMP_MPO_spectralFlux == null || OMP_MPO_spectralFlux.length < 16 || OMP_MPO_hopSeconds <= 0) {
            return new OMP_MPO_TempoEstimate(120.0, 0.0, List.of());
        }

        double[] OMP_MPO_onset = new double[OMP_MPO_spectralFlux.length];
        double OMP_MPO_mean = 0;
        for (double OMP_MPO_v : OMP_MPO_spectralFlux) OMP_MPO_mean += OMP_MPO_v;
        OMP_MPO_mean /= OMP_MPO_spectralFlux.length;
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_spectralFlux.length; OMP_MPO_i++) {
            OMP_MPO_onset[OMP_MPO_i] = Math.max(0.0, OMP_MPO_spectralFlux[OMP_MPO_i] - OMP_MPO_mean * 0.8);
        }

        int OMP_MPO_minLag = Math.max(1, (int) Math.floor((60.0 / 195.0) / OMP_MPO_hopSeconds));
        int OMP_MPO_maxLag = Math.min(OMP_MPO_onset.length / 2, (int) Math.ceil((60.0 / 55.0) / OMP_MPO_hopSeconds));
        if (OMP_MPO_maxLag <= OMP_MPO_minLag) {
            return new OMP_MPO_TempoEstimate(120.0, 0.2, OMP_MPO_buildBeats(120.0, 0.0, OMP_MPO_durationSeconds));
        }

        double OMP_MPO_bestScore = -1.0;
        double OMP_MPO_secondScore = -1.0;
        int OMP_MPO_bestLag = (OMP_MPO_minLag + OMP_MPO_maxLag) / 2;

        for (int OMP_MPO_lag = OMP_MPO_minLag; OMP_MPO_lag <= OMP_MPO_maxLag; OMP_MPO_lag++) {
            double OMP_MPO_corr = 0.0;
            for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_onset.length - OMP_MPO_lag; OMP_MPO_i++) {
                OMP_MPO_corr += OMP_MPO_onset[OMP_MPO_i] * OMP_MPO_onset[OMP_MPO_i + OMP_MPO_lag];
            }
            double OMP_MPO_candidateBpm = 60.0 / (OMP_MPO_lag * OMP_MPO_hopSeconds);
            double OMP_MPO_prior = Math.exp(-0.5 * Math.pow((OMP_MPO_candidateBpm - 115.0) / 42.0, 2));
            double OMP_MPO_weighted = OMP_MPO_corr * (0.75 + 0.25 * OMP_MPO_prior);
            if (OMP_MPO_weighted > OMP_MPO_bestScore) {
                OMP_MPO_secondScore = OMP_MPO_bestScore;
                OMP_MPO_bestScore = OMP_MPO_weighted;
                OMP_MPO_bestLag = OMP_MPO_lag;
            } else if (OMP_MPO_weighted > OMP_MPO_secondScore) {
                OMP_MPO_secondScore = OMP_MPO_weighted;
            }
        }

        double OMP_MPO_bpm = Math.round((60.0 / (OMP_MPO_bestLag * OMP_MPO_hopSeconds)) * 10.0) / 10.0;
        if (OMP_MPO_bpm < 55.0 || OMP_MPO_bpm > 195.0) OMP_MPO_bpm = 120.0;

        double OMP_MPO_beatPeriodSec = 60.0 / OMP_MPO_bpm;
        int OMP_MPO_periodFrames = Math.max(1, (int) Math.round(OMP_MPO_beatPeriodSec / OMP_MPO_hopSeconds));
        int OMP_MPO_bestPhase = 0;
        double OMP_MPO_bestPhaseScore = -1.0;
        for (int OMP_MPO_phase = 0; OMP_MPO_phase < OMP_MPO_periodFrames; OMP_MPO_phase++) {
            double OMP_MPO_sum = 0;
            for (int OMP_MPO_i = OMP_MPO_phase; OMP_MPO_i < OMP_MPO_onset.length; OMP_MPO_i += OMP_MPO_periodFrames) {
                OMP_MPO_sum += OMP_MPO_onset[OMP_MPO_i];
            }
            if (OMP_MPO_sum > OMP_MPO_bestPhaseScore) {
                OMP_MPO_bestPhaseScore = OMP_MPO_sum;
                OMP_MPO_bestPhase = OMP_MPO_phase;
            }
        }

        double OMP_MPO_confidence = OMP_MPO_bestScore > 1e-9
                ? Math.max(0.2, Math.min(0.98, 0.55 + 0.43 * ((OMP_MPO_bestScore - OMP_MPO_secondScore) / OMP_MPO_bestScore)))
                : 0.2;
        List<Double> OMP_MPO_beats = OMP_MPO_buildBeats(OMP_MPO_bpm, OMP_MPO_bestPhase * OMP_MPO_hopSeconds, OMP_MPO_durationSeconds);
        return new OMP_MPO_TempoEstimate(OMP_MPO_bpm, OMP_MPO_confidence, OMP_MPO_beats);
    }

    public List<Double> OMP_MPO_buildBeats(double OMP_MPO_bpm, double OMP_MPO_firstBeatOffset, double OMP_MPO_durationSeconds) {
        List<Double> OMP_MPO_beats = new ArrayList<>();
        if (OMP_MPO_bpm <= 0 || OMP_MPO_durationSeconds <= 0) return OMP_MPO_beats;
        double OMP_MPO_period = 60.0 / OMP_MPO_bpm;
        for (double OMP_MPO_t = Math.max(0.0, OMP_MPO_firstBeatOffset); OMP_MPO_t <= OMP_MPO_durationSeconds; OMP_MPO_t += OMP_MPO_period) {
            OMP_MPO_beats.add(OMP_MPO_t);
        }
        return OMP_MPO_beats;
    }
}
