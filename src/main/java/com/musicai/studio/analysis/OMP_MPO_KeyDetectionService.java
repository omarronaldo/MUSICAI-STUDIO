package com.musicai.studio.analysis;

import com.musicai.studio.model.OMP_MPO_KeySignature;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

import java.util.List;

public class OMP_MPO_KeyDetectionService {

    public OMP_MPO_KeySignature OMP_MPO_detectKey(List<OMP_MPO_MusicalNote> OMP_MPO_notes, double[][] OMP_MPO_spectralChroma) {
        double[] OMP_MPO_globalPcp = new double[12];
        if (OMP_MPO_notes != null) {
            for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_notes) {
                int OMP_MPO_pc = Math.floorMod(OMP_MPO_note.OMP_MPO_getMidiNumber(), 12);
                OMP_MPO_globalPcp[OMP_MPO_pc] += Math.max(0.05, OMP_MPO_note.OMP_MPO_getDurationSeconds()) * (0.4 + 0.6 * OMP_MPO_note.OMP_MPO_getIntensity()) * 2.0;
            }
        }
        if (OMP_MPO_spectralChroma != null && OMP_MPO_spectralChroma.length > 0) {
            for (double[] OMP_MPO_frame : OMP_MPO_spectralChroma) {
                for (int OMP_MPO_pc = 0; OMP_MPO_pc < 12; OMP_MPO_pc++) {
                    OMP_MPO_globalPcp[OMP_MPO_pc] += OMP_MPO_frame[OMP_MPO_pc];
                }
            }
        }

        double OMP_MPO_total = 0;
        for (double OMP_MPO_v : OMP_MPO_globalPcp) OMP_MPO_total += OMP_MPO_v;
        if (OMP_MPO_total < 1e-9) {
            return new OMP_MPO_KeySignature("C", OMP_MPO_KeySignature.OMP_MPO_Mode.MAJOR, 0.0);
        }

        int OMP_MPO_bestTonic = 0;
        OMP_MPO_KeySignature.OMP_MPO_Mode OMP_MPO_bestMode = OMP_MPO_KeySignature.OMP_MPO_Mode.MAJOR;
        double OMP_MPO_bestCorr = -2.0;
        double OMP_MPO_secondBest = -2.0;

        for (int OMP_MPO_tonic = 0; OMP_MPO_tonic < 12; OMP_MPO_tonic++) {
            double OMP_MPO_majCorr = OMP_MPO_correlateRotated(OMP_MPO_globalPcp, OMP_MPO_MusicTheoryUtil.OMP_MPO_MAJOR_PROFILE, OMP_MPO_tonic);
            if (OMP_MPO_majCorr > OMP_MPO_bestCorr) {
                OMP_MPO_secondBest = OMP_MPO_bestCorr;
                OMP_MPO_bestCorr = OMP_MPO_majCorr;
                OMP_MPO_bestTonic = OMP_MPO_tonic;
                OMP_MPO_bestMode = OMP_MPO_KeySignature.OMP_MPO_Mode.MAJOR;
            } else if (OMP_MPO_majCorr > OMP_MPO_secondBest) {
                OMP_MPO_secondBest = OMP_MPO_majCorr;
            }

            double OMP_MPO_minCorr = OMP_MPO_correlateRotated(OMP_MPO_globalPcp, OMP_MPO_MusicTheoryUtil.OMP_MPO_MINOR_PROFILE, OMP_MPO_tonic);
            if (OMP_MPO_minCorr > OMP_MPO_bestCorr) {
                OMP_MPO_secondBest = OMP_MPO_bestCorr;
                OMP_MPO_bestCorr = OMP_MPO_minCorr;
                OMP_MPO_bestTonic = OMP_MPO_tonic;
                OMP_MPO_bestMode = OMP_MPO_KeySignature.OMP_MPO_Mode.MINOR;
            } else if (OMP_MPO_minCorr > OMP_MPO_secondBest) {
                OMP_MPO_secondBest = OMP_MPO_minCorr;
            }
        }

        double OMP_MPO_confidence = Math.max(0.15, Math.min(0.99, (OMP_MPO_bestCorr + 1.0) * 0.45 + Math.max(0.0, OMP_MPO_bestCorr - OMP_MPO_secondBest)));
        String OMP_MPO_tonicName = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP.get(OMP_MPO_bestTonic);
        return new OMP_MPO_KeySignature(OMP_MPO_tonicName, OMP_MPO_bestMode, OMP_MPO_confidence);
    }

    private double OMP_MPO_correlateRotated(double[] OMP_MPO_pcp, double[] OMP_MPO_profile, int OMP_MPO_shift) {
        double OMP_MPO_meanX = 0.0;
        double OMP_MPO_meanY = 0.0;
        for (int OMP_MPO_i = 0; OMP_MPO_i < 12; OMP_MPO_i++) {
            OMP_MPO_meanX += OMP_MPO_pcp[Math.floorMod(OMP_MPO_i + OMP_MPO_shift, 12)];
            OMP_MPO_meanY += OMP_MPO_profile[OMP_MPO_i];
        }
        OMP_MPO_meanX /= 12.0;
        OMP_MPO_meanY /= 12.0;

        double OMP_MPO_num = 0.0;
        double OMP_MPO_denX = 0.0;
        double OMP_MPO_denY = 0.0;
        for (int OMP_MPO_i = 0; OMP_MPO_i < 12; OMP_MPO_i++) {
            double OMP_MPO_dx = OMP_MPO_pcp[Math.floorMod(OMP_MPO_i + OMP_MPO_shift, 12)] - OMP_MPO_meanX;
            double OMP_MPO_dy = OMP_MPO_profile[OMP_MPO_i] - OMP_MPO_meanY;
            OMP_MPO_num += OMP_MPO_dx * OMP_MPO_dy;
            OMP_MPO_denX += OMP_MPO_dx * OMP_MPO_dx;
            OMP_MPO_denY += OMP_MPO_dy * OMP_MPO_dy;
        }
        double OMP_MPO_denom = Math.sqrt(OMP_MPO_denX * OMP_MPO_denY);
        return OMP_MPO_denom > 1e-9 ? OMP_MPO_num / OMP_MPO_denom : 0.0;
    }
}
