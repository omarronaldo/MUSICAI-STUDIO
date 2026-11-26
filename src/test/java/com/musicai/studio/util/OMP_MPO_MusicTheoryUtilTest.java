package com.musicai.studio.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OMP_MPO_MusicTheoryUtilTest {

    @Test
    void OMP_MPO_shouldMatchStandardFrequenciesForOctave4() {
        assertEquals(60, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(261.63));
        assertEquals(62, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(293.66));
        assertEquals(64, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(329.63));
        assertEquals(65, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(349.23));
        assertEquals(67, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(392.00));
        assertEquals(69, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(440.00));
        assertEquals(71, OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(493.88));

        assertEquals("C4", OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFullName(60));
        assertEquals("A4", OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFullName(69));
        assertEquals(261.63, OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(60), 0.02);
        assertEquals(440.00, OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(69), 0.001);
    }

    @Test
    void OMP_MPO_shouldConvertNoteNamesAndScalesCorrectly() {
        assertEquals(60, OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi("C4"));
        assertEquals(66, OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi("F#4"));
        assertEquals(70, OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi("Bb4"));

        List<String> OMP_MPO_cMajor = OMP_MPO_MusicTheoryUtil.OMP_MPO_buildScaleNotes(0, true);
        assertEquals(List.of("C", "D", "E", "F", "G", "A", "B"), OMP_MPO_cMajor);

        List<String> OMP_MPO_aMinor = OMP_MPO_MusicTheoryUtil.OMP_MPO_buildScaleNotes(9, false);
        assertEquals(List.of("A", "B", "C", "D", "E", "F", "G"), OMP_MPO_aMinor);

        assertEquals(0, OMP_MPO_MusicTheoryUtil.OMP_MPO_calculateCircleOfFifths(0, true));
        assertEquals(1, OMP_MPO_MusicTheoryUtil.OMP_MPO_calculateCircleOfFifths(7, true));
        assertEquals(-1, OMP_MPO_MusicTheoryUtil.OMP_MPO_calculateCircleOfFifths(5, true));
    }
}
