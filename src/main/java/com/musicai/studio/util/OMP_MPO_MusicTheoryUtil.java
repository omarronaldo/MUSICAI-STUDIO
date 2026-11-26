package com.musicai.studio.util;

import java.util.List;

public final class OMP_MPO_MusicTheoryUtil {

    public static final double OMP_MPO_A4_FREQUENCY = 440.0;
    public static final int OMP_MPO_A4_MIDI = 69;

    public static final List<String> OMP_MPO_NOTE_NAMES_SHARP = List.of(
            "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"
    );

    public static final List<String> OMP_MPO_NOTE_NAMES_FLAT = List.of(
            "C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B"
    );

    public static final double[] OMP_MPO_MAJOR_PROFILE = {
            6.35, 2.23, 3.48, 2.33, 4.38, 4.09, 2.52, 5.19, 2.39, 3.66, 2.29, 2.88
    };

    public static final double[] OMP_MPO_MINOR_PROFILE = {
            6.33, 2.68, 3.52, 5.38, 2.60, 3.53, 2.54, 4.75, 3.98, 2.69, 3.34, 3.17
    };

    private OMP_MPO_MusicTheoryUtil() {
    }

    public static int OMP_MPO_frequencyToMidi(double OMP_MPO_frequencyHz) {
        if (OMP_MPO_frequencyHz <= 0.0) {
            throw new IllegalArgumentException("La frecuencia debe ser positiva: " + OMP_MPO_frequencyHz);
        }
        double OMP_MPO_midiFloat = OMP_MPO_A4_MIDI + 12.0 * (Math.log(OMP_MPO_frequencyHz / OMP_MPO_A4_FREQUENCY) / Math.log(2.0));
        return (int) Math.round(OMP_MPO_midiFloat);
    }

    public static double OMP_MPO_frequencyToMidiExact(double OMP_MPO_frequencyHz) {
        if (OMP_MPO_frequencyHz <= 0.0) {
            throw new IllegalArgumentException("La frecuencia debe ser positiva: " + OMP_MPO_frequencyHz);
        }
        return OMP_MPO_A4_MIDI + 12.0 * (Math.log(OMP_MPO_frequencyHz / OMP_MPO_A4_FREQUENCY) / Math.log(2.0));
    }

    public static double OMP_MPO_midiToFrequency(int OMP_MPO_midiNumber) {
        return OMP_MPO_A4_FREQUENCY * Math.pow(2.0, (OMP_MPO_midiNumber - OMP_MPO_A4_MIDI) / 12.0);
    }

    public static String OMP_MPO_midiToNoteName(int OMP_MPO_midiNumber) {
        int OMP_MPO_pitchClass = Math.floorMod(OMP_MPO_midiNumber, 12);
        return OMP_MPO_NOTE_NAMES_SHARP.get(OMP_MPO_pitchClass);
    }

    public static int OMP_MPO_midiToOctave(int OMP_MPO_midiNumber) {
        return Math.floorDiv(OMP_MPO_midiNumber, 12) - 1;
    }

    public static String OMP_MPO_midiToFullName(int OMP_MPO_midiNumber) {
        return OMP_MPO_midiToNoteName(OMP_MPO_midiNumber) + OMP_MPO_midiToOctave(OMP_MPO_midiNumber);
    }

    public static int OMP_MPO_noteNameToMidi(String OMP_MPO_fullName) {
        if (OMP_MPO_fullName == null || OMP_MPO_fullName.isBlank()) {
            throw new IllegalArgumentException("Nombre de nota vacío");
        }
        String OMP_MPO_trimmed = OMP_MPO_fullName.trim();
        int OMP_MPO_splitIdx = 1;
        if (OMP_MPO_trimmed.length() >= 2 && (OMP_MPO_trimmed.charAt(1) == '#' || OMP_MPO_trimmed.charAt(1) == 'b')) {
            OMP_MPO_splitIdx = 2;
        }
        String OMP_MPO_pitch = OMP_MPO_trimmed.substring(0, OMP_MPO_splitIdx);
        int OMP_MPO_octave = Integer.parseInt(OMP_MPO_trimmed.substring(OMP_MPO_splitIdx));

        int OMP_MPO_pitchClass = OMP_MPO_NOTE_NAMES_SHARP.indexOf(OMP_MPO_pitch);
        if (OMP_MPO_pitchClass < 0) {
            OMP_MPO_pitchClass = OMP_MPO_NOTE_NAMES_FLAT.indexOf(OMP_MPO_pitch);
        }
        if (OMP_MPO_pitchClass < 0) {
            throw new IllegalArgumentException("Nota desconocida: " + OMP_MPO_fullName);
        }
        return (OMP_MPO_octave + 1) * 12 + OMP_MPO_pitchClass;
    }

    public static double OMP_MPO_centsDeviation(double OMP_MPO_frequencyHz) {
        int OMP_MPO_midi = OMP_MPO_frequencyToMidi(OMP_MPO_frequencyHz);
        double OMP_MPO_target = OMP_MPO_midiToFrequency(OMP_MPO_midi);
        return 1200.0 * (Math.log(OMP_MPO_frequencyHz / OMP_MPO_target) / Math.log(2.0));
    }

    public static List<String> OMP_MPO_buildScaleNotes(int OMP_MPO_tonicPitchClass, boolean OMP_MPO_major) {
        int[] OMP_MPO_intervals = OMP_MPO_major
                ? new int[]{0, 2, 4, 5, 7, 9, 11}
                : new int[]{0, 2, 3, 5, 7, 8, 10};
        return java.util.Arrays.stream(OMP_MPO_intervals)
                .mapToObj(OMP_MPO_interval -> OMP_MPO_NOTE_NAMES_SHARP.get(Math.floorMod(OMP_MPO_tonicPitchClass + OMP_MPO_interval, 12)))
                .toList();
    }

    public static int OMP_MPO_calculateCircleOfFifths(int OMP_MPO_tonicPitchClass, boolean OMP_MPO_major) {
        int OMP_MPO_relativeMajorPitch = OMP_MPO_major ? OMP_MPO_tonicPitchClass : Math.floorMod(OMP_MPO_tonicPitchClass + 3, 12);
        return switch (OMP_MPO_relativeMajorPitch) {
            case 0 -> 0;
            case 7 -> 1;
            case 2 -> 2;
            case 9 -> 3;
            case 4 -> 4;
            case 11 -> 5;
            case 6 -> 6;
            case 1 -> -5;
            case 8 -> -4;
            case 3 -> -3;
            case 10 -> -2;
            case 5 -> -1;
            default -> 0;
        };
    }
}
