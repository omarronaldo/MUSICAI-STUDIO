package com.musicai.studio.instruments;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OMP_MPO_GuitarFingeringServiceTest {

    private final OMP_MPO_GuitarFingeringService OMP_MPO_service = new OMP_MPO_GuitarFingeringService();
    private final int[] OMP_MPO_standardTuning = {40, 45, 50, 55, 59, 64};

    @Test
    void OMP_MPO_findsPlayableGuitarPositionForChordNotes() {
        List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_position =
                OMP_MPO_service.OMP_MPO_findPlayablePosition(List.of("G", "B", "D"), OMP_MPO_standardTuning, 12);

        assertEquals(3, OMP_MPO_position.size());
        assertEquals(3, OMP_MPO_position.stream().map(OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition::OMP_MPO_stringIndex).distinct().count());
        assertTrue(OMP_MPO_position.stream().allMatch(OMP_MPO_note -> OMP_MPO_note.OMP_MPO_fret() >= 0 && OMP_MPO_note.OMP_MPO_fret() <= 12));
        assertEquals(
                List.of(2, 7, 11),
                OMP_MPO_position.stream()
                        .map(OMP_MPO_note -> Math.floorMod(OMP_MPO_note.OMP_MPO_midiNumber(), 12))
                        .sorted()
                        .toList());
    }

    @Test
    void OMP_MPO_returnsNoFingeringWhenChordNeedsMoreStringsThanInstrumentHas() {
        List<String> OMP_MPO_allPitchClasses = List.of("C", "C#", "D", "D#", "E", "F", "F#");

        assertTrue(OMP_MPO_service.OMP_MPO_findPlayablePosition(OMP_MPO_allPitchClasses, OMP_MPO_standardTuning, 12).isEmpty());
    }

    @Test
    void OMP_MPO_supportsFlatChordSpellings() {
        List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_position =
                OMP_MPO_service.OMP_MPO_findPlayablePosition(List.of("Bb", "D", "F"), OMP_MPO_standardTuning, 12);

        assertFalse(OMP_MPO_position.isEmpty());
        assertTrue(OMP_MPO_position.stream().anyMatch(OMP_MPO_note -> Math.floorMod(OMP_MPO_note.OMP_MPO_midiNumber(), 12) == 10));
        assertEquals(3, OMP_MPO_position.stream().map(OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition::OMP_MPO_stringIndex).distinct().count());
    }

    @Test
    void OMP_MPO_capoKeepsEveryChordToneAboveTheCapo() {
        int OMP_MPO_capo = 2;
        List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_position =
                OMP_MPO_service.OMP_MPO_findPlayablePosition(List.of("D", "F#", "A"), OMP_MPO_standardTuning, OMP_MPO_capo, OMP_MPO_capo + 5);

        assertEquals(3, OMP_MPO_position.size());
        assertTrue(OMP_MPO_position.stream().allMatch(OMP_MPO_note -> OMP_MPO_note.OMP_MPO_fret() >= OMP_MPO_capo));
        assertEquals(
                List.of(2, 6, 9),
                OMP_MPO_position.stream()
                        .map(OMP_MPO_note -> Math.floorMod(OMP_MPO_note.OMP_MPO_midiNumber(), 12))
                        .sorted()
                        .toList());
    }

    @Test
    void OMP_MPO_capoChangesSoundingChordIntoItsFamiliarGuitarShape() {
        assertEquals("C", OMP_MPO_service.OMP_MPO_getChordShapeName("D", 2));
        assertEquals("A", OMP_MPO_service.OMP_MPO_getChordShapeName("C", 3));
        assertEquals("C7", OMP_MPO_service.OMP_MPO_getChordShapeName("D7", 2));
        assertEquals("D", OMP_MPO_service.OMP_MPO_getChordShapeName("D", 0));
    }
}
