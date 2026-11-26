package com.musicai.studio.instruments;

import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class OMP_MPO_GuitarChordDiagramService {

    public record OMP_MPO_ChordShape(
            String OMP_MPO_name, int OMP_MPO_firstFret, List<Integer> OMP_MPO_frets, List<Integer> OMP_MPO_fingers, int OMP_MPO_barreFret) {
        public OMP_MPO_ChordShape {
            OMP_MPO_frets = List.copyOf(OMP_MPO_frets);
            OMP_MPO_fingers = List.copyOf(OMP_MPO_fingers);
            if (OMP_MPO_frets.size() != 6 || OMP_MPO_fingers.size() != 6) {
                throw new IllegalArgumentException("Un diagrama de guitarra debe tener seis cuerdas.");
            }
        }
    }

    private record OMP_MPO_Template(int OMP_MPO_rootPitch, int[] OMP_MPO_frets, int[] OMP_MPO_fingers) {
    }

    private final Map<String, OMP_MPO_ChordShape> OMP_MPO_openShapes = new HashMap<>();
    private final Map<String, OMP_MPO_Template> OMP_MPO_movableShapes = new HashMap<>();

    public OMP_MPO_GuitarChordDiagramService() {
        OMP_MPO_addOpen("E", 4, "0,2,2,1,0,0", "0,2,3,1,0,0");
        OMP_MPO_addOpen("A", 9, "-1,0,2,2,2,0", "0,0,1,2,3,0");
        OMP_MPO_addOpen("D", 2, "-1,-1,0,2,3,2", "0,0,0,1,3,2");
        OMP_MPO_addOpen("G", 7, "3,2,0,0,0,3", "2,1,0,0,0,3");
        OMP_MPO_addOpen("C", 0, "-1,3,2,0,1,0", "0,3,2,0,1,0");
        OMP_MPO_addOpen("Em", 4, "0,2,2,0,0,0", "0,2,3,0,0,0");
        OMP_MPO_addOpen("Am", 9, "-1,0,2,2,1,0", "0,0,2,3,1,0");
        OMP_MPO_addOpen("Dm", 2, "-1,-1,0,2,3,1", "0,0,0,2,3,1");
        OMP_MPO_addOpen("A7", 9, "-1,0,2,0,2,0", "0,0,2,0,3,0");
        OMP_MPO_addOpen("C7", 0, "-1,3,2,3,1,0", "0,3,2,4,1,0");
        OMP_MPO_addOpen("D7", 2, "-1,-1,0,2,1,2", "0,0,0,2,1,3");
        OMP_MPO_addOpen("E7", 4, "0,2,0,1,0,0", "0,2,0,1,0,0");
        OMP_MPO_addOpen("G7", 7, "3,2,0,0,0,1", "3,2,0,0,0,1");
        OMP_MPO_addOpen("Am7", 9, "-1,0,2,0,1,0", "0,0,2,0,1,0");
        OMP_MPO_addOpen("Em7", 4, "0,2,0,0,0,0", "0,2,0,0,0,0");
        OMP_MPO_addOpen("Dm7", 2, "-1,-1,0,2,1,1", "0,0,0,2,1,1");
        OMP_MPO_addOpen("Cmaj7", 0, "-1,3,2,0,0,0", "0,3,2,0,0,0");
        OMP_MPO_addOpen("Amaj7", 9, "-1,0,2,1,2,0", "0,0,2,1,3,0");
        OMP_MPO_addOpen("Dmaj7", 2, "-1,-1,0,2,2,2", "0,0,0,1,1,1");

        OMP_MPO_addMovable("", 4, "0,2,2,1,0,0", "0,2,3,1,0,0");
        OMP_MPO_addMovable("m", 4, "0,2,2,0,0,0", "0,2,3,0,0,0");
        OMP_MPO_addMovable("7", 4, "0,2,0,1,0,0", "0,2,0,1,0,0");
        OMP_MPO_addMovable("m7", 4, "0,2,0,0,0,0", "0,2,0,0,0,0");
        OMP_MPO_addMovable("maj7", 4, "0,2,1,1,0,0", "0,3,1,2,0,0");
    }

    public Optional<OMP_MPO_ChordShape> OMP_MPO_findShape(String OMP_MPO_chordName) {
        OMP_MPO_ParsedChord OMP_MPO_chord = OMP_MPO_parse(OMP_MPO_chordName);
        OMP_MPO_ChordShape OMP_MPO_open = OMP_MPO_openShapes.get(OMP_MPO_key(OMP_MPO_chord.OMP_MPO_rootPitch(), OMP_MPO_chord.OMP_MPO_quality()));
        if (OMP_MPO_open != null) {
            return Optional.of(OMP_MPO_open);
        }

        OMP_MPO_Template OMP_MPO_template = OMP_MPO_movableShapes.get(OMP_MPO_chord.OMP_MPO_quality());
        if (OMP_MPO_template == null) {
            return Optional.empty();
        }
        int OMP_MPO_shift = Math.floorMod(OMP_MPO_chord.OMP_MPO_rootPitch() - OMP_MPO_template.OMP_MPO_rootPitch(), 12);
        int[] OMP_MPO_frets = OMP_MPO_template.OMP_MPO_frets();
        int[] OMP_MPO_fingers = OMP_MPO_template.OMP_MPO_fingers();
        List<Integer> OMP_MPO_movedFrets = java.util.stream.IntStream.range(0, 6)
                .map(OMP_MPO_string -> OMP_MPO_frets[OMP_MPO_string] < 0 ? -1 : OMP_MPO_frets[OMP_MPO_string] + OMP_MPO_shift)
                .boxed()
                .toList();
        int OMP_MPO_firstFret = OMP_MPO_shift == 0 ? 1 : OMP_MPO_shift;
        int OMP_MPO_barreFret = OMP_MPO_shift == 0 ? -1 : OMP_MPO_shift;
        return Optional.of(new OMP_MPO_ChordShape(
                OMP_MPO_chordName.trim(), OMP_MPO_firstFret, OMP_MPO_movedFrets,
                java.util.Arrays.stream(OMP_MPO_fingers).boxed().toList(), OMP_MPO_barreFret));
    }

    private void OMP_MPO_addOpen(String OMP_MPO_name, int OMP_MPO_rootPitch, String OMP_MPO_frets, String OMP_MPO_fingers) {
        OMP_MPO_openShapes.put(OMP_MPO_key(OMP_MPO_rootPitch, OMP_MPO_qualityOf(OMP_MPO_name)), new OMP_MPO_ChordShape(
                OMP_MPO_name, 1, OMP_MPO_parsePositionsAsList(OMP_MPO_frets), OMP_MPO_parsePositionsAsList(OMP_MPO_fingers), -1));
    }

    private void OMP_MPO_addMovable(String OMP_MPO_quality, int OMP_MPO_rootPitch, String OMP_MPO_frets, String OMP_MPO_fingers) {
        OMP_MPO_movableShapes.put(OMP_MPO_quality, new OMP_MPO_Template(
                OMP_MPO_rootPitch, OMP_MPO_parsePositions(OMP_MPO_frets), OMP_MPO_parsePositions(OMP_MPO_fingers)));
    }

    private static String OMP_MPO_qualityOf(String OMP_MPO_chordName) {
        return OMP_MPO_chordName.substring(OMP_MPO_noteNameForRoot(OMP_MPO_chordName).length());
    }

    private static String OMP_MPO_noteNameForRoot(String OMP_MPO_chordName) {
        return OMP_MPO_chordName.length() > 1
                && (OMP_MPO_chordName.charAt(1) == '#' || OMP_MPO_chordName.charAt(1) == 'b')
                ? OMP_MPO_chordName.substring(0, 2) : OMP_MPO_chordName.substring(0, 1);
    }

    private static int[] OMP_MPO_parsePositions(String values) {
        return java.util.Arrays.stream(values.split(","))
                .mapToInt(Integer::parseInt)
                .toArray();
    }

    private static List<Integer> OMP_MPO_parsePositionsAsList(String values) {
        return java.util.Arrays.stream(OMP_MPO_parsePositions(values)).boxed().toList();
    }

    private static String OMP_MPO_key(int OMP_MPO_rootPitch, String OMP_MPO_quality) {
        return OMP_MPO_rootPitch + ":" + OMP_MPO_quality;
    }

    private OMP_MPO_ParsedChord OMP_MPO_parse(String OMP_MPO_chordName) {
        if (OMP_MPO_chordName == null || OMP_MPO_chordName.isBlank()) {
            throw new IllegalArgumentException("El nombre del acorde está vacío.");
        }
        String OMP_MPO_normalized = OMP_MPO_chordName.trim();
        int OMP_MPO_rootLength = OMP_MPO_normalized.length() > 1
                && (OMP_MPO_normalized.charAt(1) == '#' || OMP_MPO_normalized.charAt(1) == 'b') ? 2 : 1;
        String OMP_MPO_root = OMP_MPO_normalized.substring(0, OMP_MPO_rootLength);
        String OMP_MPO_quality = OMP_MPO_normalized.substring(OMP_MPO_rootLength);
        int OMP_MPO_rootPitch = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP.indexOf(OMP_MPO_root);
        if (OMP_MPO_rootPitch < 0) OMP_MPO_rootPitch = OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_FLAT.indexOf(OMP_MPO_root);
        if (OMP_MPO_rootPitch < 0) {
            throw new IllegalArgumentException("Raíz de acorde no válida: " + OMP_MPO_root);
        }
        return new OMP_MPO_ParsedChord(OMP_MPO_rootPitch, OMP_MPO_quality);
    }

    private record OMP_MPO_ParsedChord(int OMP_MPO_rootPitch, String OMP_MPO_quality) {
    }
}
