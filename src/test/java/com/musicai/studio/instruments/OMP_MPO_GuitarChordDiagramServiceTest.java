package com.musicai.studio.instruments;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OMP_MPO_GuitarChordDiagramServiceTest {

    private final OMP_MPO_GuitarChordDiagramService OMP_MPO_service = new OMP_MPO_GuitarChordDiagramService();

    @Test
    void OMP_MPO_providesRecognizableOpenCShapeWithMutedAndOpenStrings() {
        OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_shape = OMP_MPO_service.OMP_MPO_findShape("C").orElseThrow();

        assertEquals(List.of(-1, 3, 2, 0, 1, 0), OMP_MPO_shape.OMP_MPO_frets());
        assertEquals(List.of(0, 3, 2, 0, 1, 0), OMP_MPO_shape.OMP_MPO_fingers());
        assertEquals(1, OMP_MPO_shape.OMP_MPO_firstFret());
    }

    @Test
    void OMP_MPO_providesMoveableBarreShapeForFAndTransposedMinorChords() {
        OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_fMajor = OMP_MPO_service.OMP_MPO_findShape("F").orElseThrow();
        OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_fSharpMinor = OMP_MPO_service.OMP_MPO_findShape("F#m").orElseThrow();

        assertEquals(List.of(1, 3, 3, 2, 1, 1), OMP_MPO_fMajor.OMP_MPO_frets());
        assertEquals(1, OMP_MPO_fMajor.OMP_MPO_barreFret());
        assertEquals(List.of(2, 4, 4, 2, 2, 2), OMP_MPO_fSharpMinor.OMP_MPO_frets());
        assertEquals(2, OMP_MPO_fSharpMinor.OMP_MPO_firstFret());
    }

    @Test
    void OMP_MPO_normalizesFlatRootWhenChoosingMovableChordShape() {
        OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_shape = OMP_MPO_service.OMP_MPO_findShape("Bb").orElseThrow();

        assertEquals(List.of(6, 8, 8, 7, 6, 6), OMP_MPO_shape.OMP_MPO_frets());
        assertTrue(OMP_MPO_shape.OMP_MPO_frets().stream().allMatch(OMP_MPO_fret -> OMP_MPO_fret >= OMP_MPO_shape.OMP_MPO_firstFret()));
    }
}
