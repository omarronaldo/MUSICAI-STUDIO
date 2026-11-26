package com.musicai.studio.instruments;

import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class OMP_MPO_GuitarFingeringService {

    public record OMP_MPO_FingeringPosition(int OMP_MPO_stringIndex, int OMP_MPO_fret, int OMP_MPO_midiNumber, String OMP_MPO_noteName) {
    }

    public List<OMP_MPO_FingeringPosition> OMP_MPO_findPlayablePosition(List<String> OMP_MPO_chordNotes, int[] OMP_MPO_openStringMidis, int OMP_MPO_maxFret) {
        return OMP_MPO_findPlayablePosition(OMP_MPO_chordNotes, OMP_MPO_openStringMidis, 0, OMP_MPO_maxFret);
    }

    public List<OMP_MPO_FingeringPosition> OMP_MPO_findPlayablePosition(
            List<String> OMP_MPO_chordNotes, int[] OMP_MPO_openStringMidis, int OMP_MPO_minFret, int OMP_MPO_maxFret) {
        if (OMP_MPO_chordNotes == null || OMP_MPO_chordNotes.isEmpty() || OMP_MPO_openStringMidis == null || OMP_MPO_openStringMidis.length == 0) {
            return List.of();
        }
        if (OMP_MPO_minFret < 0 || OMP_MPO_maxFret < OMP_MPO_minFret) {
            throw new IllegalArgumentException("El rango de trastes no es válido.");
        }

        List<Integer> OMP_MPO_pitchClasses = OMP_MPO_chordNotes.stream()
                .map(this::OMP_MPO_toPitchClass)
                .distinct()
                .toList();
        List<List<OMP_MPO_FingeringPosition>> OMP_MPO_choices = new ArrayList<>();
        for (int OMP_MPO_pitchClass : OMP_MPO_pitchClasses) {
            List<OMP_MPO_FingeringPosition> OMP_MPO_positions = new ArrayList<>();
            for (int OMP_MPO_string = 0; OMP_MPO_string < OMP_MPO_openStringMidis.length; OMP_MPO_string++) {
                for (int OMP_MPO_fret = OMP_MPO_minFret; OMP_MPO_fret <= OMP_MPO_maxFret; OMP_MPO_fret++) {
                    int OMP_MPO_midi = OMP_MPO_openStringMidis[OMP_MPO_string] + OMP_MPO_fret;
                    if (Math.floorMod(OMP_MPO_midi, 12) == OMP_MPO_pitchClass) {
                        OMP_MPO_positions.add(new OMP_MPO_FingeringPosition(
                                OMP_MPO_string, OMP_MPO_fret, OMP_MPO_midi, OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToNoteName(OMP_MPO_midi)));
                    }
                }
            }
            if (OMP_MPO_positions.isEmpty()) {
                return List.of();
            }
            OMP_MPO_choices.add(OMP_MPO_positions);
        }

        OMP_MPO_SearchResult OMP_MPO_best = new OMP_MPO_SearchResult();
        OMP_MPO_search(OMP_MPO_choices, 0, new ArrayList<>(), new HashSet<>(), OMP_MPO_best);
        return OMP_MPO_best.OMP_MPO_positions == null ? List.of() : List.copyOf(OMP_MPO_best.OMP_MPO_positions);
    }

    public String OMP_MPO_getChordShapeName(String OMP_MPO_soundingChord, int OMP_MPO_capoFret) {
        if (OMP_MPO_soundingChord == null || OMP_MPO_soundingChord.isBlank()) {
            throw new IllegalArgumentException("El nombre del acorde está vacío.");
        }
        if (OMP_MPO_capoFret < 0 || OMP_MPO_capoFret > 12) {
            throw new IllegalArgumentException("El capo debe estar entre los trastes 0 y 12.");
        }
        if (OMP_MPO_capoFret == 0) return OMP_MPO_soundingChord;

        String OMP_MPO_chord = OMP_MPO_soundingChord.trim();
        int OMP_MPO_rootLength = OMP_MPO_chord.length() > 1
                && (OMP_MPO_chord.charAt(1) == '#' || OMP_MPO_chord.charAt(1) == 'b') ? 2 : 1;
        String OMP_MPO_root = OMP_MPO_chord.substring(0, OMP_MPO_rootLength);
        int OMP_MPO_rootPitch = OMP_MPO_toPitchClass(OMP_MPO_root);
        String OMP_MPO_transposedRoot = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP
                .get(Math.floorMod(OMP_MPO_rootPitch - OMP_MPO_capoFret, 12));
        return OMP_MPO_transposedRoot + OMP_MPO_chord.substring(OMP_MPO_rootLength);
    }

    private void OMP_MPO_search(List<List<OMP_MPO_FingeringPosition>> OMP_MPO_choices,
                        int OMP_MPO_noteIndex,
                        List<OMP_MPO_FingeringPosition> OMP_MPO_current,
                        Set<Integer> OMP_MPO_usedStrings,
                        OMP_MPO_SearchResult OMP_MPO_best) {
        if (OMP_MPO_noteIndex == OMP_MPO_choices.size()) {
            double OMP_MPO_score = OMP_MPO_score(OMP_MPO_current);
            if (OMP_MPO_score < OMP_MPO_best.OMP_MPO_score) {
                OMP_MPO_best.OMP_MPO_score = OMP_MPO_score;
                OMP_MPO_best.OMP_MPO_positions = new ArrayList<>(OMP_MPO_current);
            }
            return;
        }
        for (OMP_MPO_FingeringPosition OMP_MPO_position : OMP_MPO_choices.get(OMP_MPO_noteIndex)) {
            if (OMP_MPO_usedStrings.add(OMP_MPO_position.OMP_MPO_stringIndex())) {
                OMP_MPO_current.add(OMP_MPO_position);
                OMP_MPO_search(OMP_MPO_choices, OMP_MPO_noteIndex + 1, OMP_MPO_current, OMP_MPO_usedStrings, OMP_MPO_best);
                OMP_MPO_current.remove(OMP_MPO_current.size() - 1);
                OMP_MPO_usedStrings.remove(OMP_MPO_position.OMP_MPO_stringIndex());
            }
        }
    }

    private double OMP_MPO_score(List<OMP_MPO_FingeringPosition> OMP_MPO_positions) {
        int OMP_MPO_minFret = OMP_MPO_positions.stream().mapToInt(OMP_MPO_FingeringPosition::OMP_MPO_fret).min().orElse(0);
        int OMP_MPO_maxFret = OMP_MPO_positions.stream().mapToInt(OMP_MPO_FingeringPosition::OMP_MPO_fret).max().orElse(0);
        int OMP_MPO_sumFrets = OMP_MPO_positions.stream().mapToInt(OMP_MPO_FingeringPosition::OMP_MPO_fret).sum();
        return (OMP_MPO_maxFret - OMP_MPO_minFret) * 3.0 + OMP_MPO_maxFret * 0.25 + OMP_MPO_sumFrets * 0.08;
    }

    private int OMP_MPO_toPitchClass(String OMP_MPO_noteName) {
        if (OMP_MPO_noteName == null || OMP_MPO_noteName.isBlank()) {
            throw new IllegalArgumentException("El nombre de nota del acorde está vacío.");
        }
        String OMP_MPO_normalized = OMP_MPO_noteName.trim();
        int OMP_MPO_pitchClass = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP.indexOf(OMP_MPO_normalized);
        if (OMP_MPO_pitchClass < 0) {
            OMP_MPO_pitchClass = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_FLAT.indexOf(OMP_MPO_normalized);
        }
        if (OMP_MPO_pitchClass < 0) {
            throw new IllegalArgumentException("Nombre de nota no válido en el acorde: " + OMP_MPO_noteName);
        }
        return OMP_MPO_pitchClass;
    }

    private static final class OMP_MPO_SearchResult {
        private double OMP_MPO_score = Double.POSITIVE_INFINITY;
        private List<OMP_MPO_FingeringPosition> OMP_MPO_positions;
    }
}
