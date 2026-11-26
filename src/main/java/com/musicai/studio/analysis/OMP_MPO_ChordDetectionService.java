package com.musicai.studio.analysis;

import com.musicai.studio.model.OMP_MPO_ChordEvent;
import com.musicai.studio.model.OMP_MPO_ChordEvent.OMP_MPO_ChordQuality;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OMP_MPO_ChordDetectionService {

    private record OMP_MPO_ChordTemplate(
            OMP_MPO_ChordQuality OMP_MPO_quality, int[] OMP_MPO_intervals, double OMP_MPO_extensionPenalty) {
    }

    private static final List<OMP_MPO_ChordTemplate> OMP_MPO_TEMPLATES = List.of(
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.MAJOR, new int[]{0, 4, 7}, 0.0),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.MINOR, new int[]{0, 3, 7}, 0.0),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.DIMINISHED, new int[]{0, 3, 6}, 0.03),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.AUGMENTED, new int[]{0, 4, 8}, 0.04),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.DOMINANT_7, new int[]{0, 4, 7, 10}, 0.06),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.MAJOR_7, new int[]{0, 4, 7, 11}, 0.06),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.MINOR_7, new int[]{0, 3, 7, 10}, 0.06),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.HALF_DIM_7, new int[]{0, 3, 6, 10}, 0.08),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.SUS4, new int[]{0, 5, 7}, 0.05),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.SUS2, new int[]{0, 2, 7}, 0.05),
            new OMP_MPO_ChordTemplate(OMP_MPO_ChordQuality.POWER_5, new int[]{0, 7}, 0.10)
    );

    public List<OMP_MPO_ChordEvent> OMP_MPO_detectChords(
            List<OMP_MPO_MusicalNote> OMP_MPO_notes,
            double[][] OMP_MPO_spectralChroma,
            double OMP_MPO_chromaHopSeconds,
            double OMP_MPO_totalDurationSeconds) {
        if (OMP_MPO_totalDurationSeconds <= 0.0) return List.of();
        double OMP_MPO_windowSec = 0.50;
        List<OMP_MPO_ChordEvent> OMP_MPO_rawEvents = new ArrayList<>();

        for (double OMP_MPO_t = 0.0;
             OMP_MPO_t < OMP_MPO_totalDurationSeconds - 0.05;
             OMP_MPO_t += OMP_MPO_windowSec) {
            double OMP_MPO_winEnd = Math.min(OMP_MPO_totalDurationSeconds, OMP_MPO_t + OMP_MPO_windowSec);
            double[] OMP_MPO_pcp = OMP_MPO_buildPitchClassProfile(
                    OMP_MPO_notes, OMP_MPO_spectralChroma, OMP_MPO_chromaHopSeconds, OMP_MPO_t, OMP_MPO_winEnd);
            double OMP_MPO_energy = Arrays.stream(OMP_MPO_pcp).sum();
            if (OMP_MPO_energy < 1e-6) continue;

            OMP_MPO_ChordMatch OMP_MPO_best = OMP_MPO_matchBestChord(OMP_MPO_pcp);
            if (OMP_MPO_best != null && OMP_MPO_best.OMP_MPO_score() >= 0.52) {
                List<String> OMP_MPO_chordNotes = OMP_MPO_buildChordNoteNames(
                        OMP_MPO_best.OMP_MPO_rootPc(), OMP_MPO_best.OMP_MPO_template().OMP_MPO_intervals());
                String OMP_MPO_rootName = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP.get(OMP_MPO_best.OMP_MPO_rootPc());
                OMP_MPO_rawEvents.add(new OMP_MPO_ChordEvent(
                        OMP_MPO_rootName,
                        OMP_MPO_best.OMP_MPO_template().OMP_MPO_quality(),
                        OMP_MPO_chordNotes,
                        OMP_MPO_t,
                        OMP_MPO_winEnd,
                        OMP_MPO_best.OMP_MPO_score()));
            }
        }

        return OMP_MPO_mergeConsecutiveChords(OMP_MPO_rawEvents);
    }

    private double[] OMP_MPO_buildPitchClassProfile(
            List<OMP_MPO_MusicalNote> OMP_MPO_notes,
            double[][] OMP_MPO_spectralChroma,
            double OMP_MPO_chromaHopSeconds,
            double OMP_MPO_startSec,
            double OMP_MPO_endSec) {
        double[] OMP_MPO_pcp = new double[12];
        if (OMP_MPO_notes != null) {
            for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_notes) {
                double OMP_MPO_overlap = Math.min(OMP_MPO_endSec, OMP_MPO_note.OMP_MPO_getEndSeconds())
                        - Math.max(OMP_MPO_startSec, OMP_MPO_note.OMP_MPO_getStartSeconds());
                if (OMP_MPO_overlap > 0) {
                    int OMP_MPO_pc = Math.floorMod(OMP_MPO_note.OMP_MPO_getMidiNumber(), 12);
                    OMP_MPO_pcp[OMP_MPO_pc] += OMP_MPO_overlap
                            * (0.4 + 0.6 * OMP_MPO_note.OMP_MPO_getIntensity()) * 2.5;
                }
            }
        }
        if (OMP_MPO_spectralChroma != null
                && OMP_MPO_spectralChroma.length > 0
                && OMP_MPO_chromaHopSeconds > 0) {
            int OMP_MPO_fStart = Math.max(
                    0, (int) Math.floor(OMP_MPO_startSec / OMP_MPO_chromaHopSeconds));
            int OMP_MPO_fEnd = Math.min(
                    OMP_MPO_spectralChroma.length - 1,
                    (int) Math.ceil(OMP_MPO_endSec / OMP_MPO_chromaHopSeconds));
            int OMP_MPO_count = Math.max(1, OMP_MPO_fEnd - OMP_MPO_fStart + 1);
            for (int OMP_MPO_f = OMP_MPO_fStart; OMP_MPO_f <= OMP_MPO_fEnd; OMP_MPO_f++) {
                for (int OMP_MPO_pc = 0; OMP_MPO_pc < 12; OMP_MPO_pc++) {
                    OMP_MPO_pcp[OMP_MPO_pc] += OMP_MPO_spectralChroma[OMP_MPO_f][OMP_MPO_pc]
                            / OMP_MPO_count;
                }
            }
        }
        double OMP_MPO_norm = 0.0;
        for (double OMP_MPO_value : OMP_MPO_pcp) OMP_MPO_norm += OMP_MPO_value * OMP_MPO_value;
        OMP_MPO_norm = Math.sqrt(OMP_MPO_norm);
        if (OMP_MPO_norm > 1e-9) {
            for (int OMP_MPO_i = 0; OMP_MPO_i < 12; OMP_MPO_i++) {
                OMP_MPO_pcp[OMP_MPO_i] /= OMP_MPO_norm;
            }
        }
        return OMP_MPO_pcp;
    }

    private record OMP_MPO_ChordMatch(
            int OMP_MPO_rootPc, OMP_MPO_ChordTemplate OMP_MPO_template, double OMP_MPO_score) {
    }

    private OMP_MPO_ChordMatch OMP_MPO_matchBestChord(double[] OMP_MPO_pcp) {
        OMP_MPO_ChordMatch OMP_MPO_best = null;
        for (int OMP_MPO_root = 0; OMP_MPO_root < 12; OMP_MPO_root++) {
            for (OMP_MPO_ChordTemplate OMP_MPO_template : OMP_MPO_TEMPLATES) {
                double[] OMP_MPO_vec = new double[12];
                for (int OMP_MPO_interval : OMP_MPO_template.OMP_MPO_intervals()) {
                    OMP_MPO_vec[Math.floorMod(OMP_MPO_root + OMP_MPO_interval, 12)] = 1.0;
                }
                double OMP_MPO_vecNorm = Math.sqrt(OMP_MPO_template.OMP_MPO_intervals().length);
                double OMP_MPO_dot = 0.0;
                for (int OMP_MPO_i = 0; OMP_MPO_i < 12; OMP_MPO_i++) {
                    OMP_MPO_dot += OMP_MPO_pcp[OMP_MPO_i] * (OMP_MPO_vec[OMP_MPO_i] / OMP_MPO_vecNorm);
                }
                double OMP_MPO_score = OMP_MPO_dot - OMP_MPO_template.OMP_MPO_extensionPenalty();
                if (OMP_MPO_template.OMP_MPO_intervals().length == 4) {
                    int OMP_MPO_seventhPc = Math.floorMod(
                            OMP_MPO_root + OMP_MPO_template.OMP_MPO_intervals()[3], 12);
                    if (OMP_MPO_pcp[OMP_MPO_seventhPc] < 0.22) OMP_MPO_score -= 0.18;
                }
                if (OMP_MPO_best == null || OMP_MPO_score > OMP_MPO_best.OMP_MPO_score()) {
                    OMP_MPO_best = new OMP_MPO_ChordMatch(
                            OMP_MPO_root,
                            OMP_MPO_template,
                            Math.max(0.0, Math.min(1.0, OMP_MPO_score)));
                }
            }
        }
        return OMP_MPO_best;
    }

    private List<String> OMP_MPO_buildChordNoteNames(int OMP_MPO_rootPc, int[] OMP_MPO_intervals) {
        List<String> OMP_MPO_names = new ArrayList<>(OMP_MPO_intervals.length);
        for (int OMP_MPO_interval : OMP_MPO_intervals) {
            OMP_MPO_names.add(OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP.get(
                    Math.floorMod(OMP_MPO_rootPc + OMP_MPO_interval, 12)));
        }
        return OMP_MPO_names;
    }

    private List<OMP_MPO_ChordEvent> OMP_MPO_mergeConsecutiveChords(List<OMP_MPO_ChordEvent> OMP_MPO_events) {
        if (OMP_MPO_events.isEmpty()) return List.of();
        List<OMP_MPO_ChordEvent> OMP_MPO_merged = new ArrayList<>();
        OMP_MPO_ChordEvent OMP_MPO_current = OMP_MPO_events.get(0);
        double OMP_MPO_confSum = OMP_MPO_current.OMP_MPO_getConfidence();
        int OMP_MPO_count = 1;

        for (int OMP_MPO_i = 1; OMP_MPO_i < OMP_MPO_events.size(); OMP_MPO_i++) {
            OMP_MPO_ChordEvent OMP_MPO_next = OMP_MPO_events.get(OMP_MPO_i);
            if (OMP_MPO_current.OMP_MPO_getDisplayName().equals(OMP_MPO_next.OMP_MPO_getDisplayName())
                    && OMP_MPO_next.OMP_MPO_getStartSeconds() - OMP_MPO_current.OMP_MPO_getEndSeconds() <= 0.15) {
                OMP_MPO_current.OMP_MPO_setEndSeconds(OMP_MPO_next.OMP_MPO_getEndSeconds());
                OMP_MPO_confSum += OMP_MPO_next.OMP_MPO_getConfidence();
                OMP_MPO_count++;
                OMP_MPO_current.OMP_MPO_setConfidence(OMP_MPO_confSum / OMP_MPO_count);
            } else {
                OMP_MPO_merged.add(OMP_MPO_current);
                OMP_MPO_current = OMP_MPO_next;
                OMP_MPO_confSum = OMP_MPO_current.OMP_MPO_getConfidence();
                OMP_MPO_count = 1;
            }
        }
        OMP_MPO_merged.add(OMP_MPO_current);
        return OMP_MPO_merged;
    }
}
