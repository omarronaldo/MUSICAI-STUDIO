package com.musicai.studio.model;

import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

import java.util.List;

public class OMP_MPO_KeySignature {

    public enum OMP_MPO_Mode {
        MAJOR("Mayor"),
        MINOR("Menor");

        private final String OMP_MPO_label;

        OMP_MPO_Mode(String OMP_MPO_label) {
            this.OMP_MPO_label = OMP_MPO_label;
        }

        public String OMP_MPO_getLabel() { return OMP_MPO_label; }
    }

    private String OMP_MPO_tonic;
    private OMP_MPO_Mode OMP_MPO_mode;
    private List<String> OMP_MPO_scaleNotes;
    private int OMP_MPO_fifths;
    private double OMP_MPO_confidence;

    public OMP_MPO_KeySignature() {
        this("C", OMP_MPO_Mode.MAJOR, 0.0);
    }

    public OMP_MPO_KeySignature(String OMP_MPO_tonic, OMP_MPO_Mode OMP_MPO_mode, double OMP_MPO_confidence) {
        this.OMP_MPO_tonic = OMP_MPO_tonic;
        this.OMP_MPO_mode = OMP_MPO_mode;
        this.OMP_MPO_confidence = Math.max(0.0, Math.min(1.0, OMP_MPO_confidence));
        int OMP_MPO_pitchClass = Math.max(0, OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_SHARP.indexOf(OMP_MPO_tonic));
        if (OMP_MPO_pitchClass == 0 && !"C".equals(OMP_MPO_tonic)) {
            OMP_MPO_pitchClass = Math.max(0, OMP_MPO_MusicTheoryUtil.OMP_MPO_NOTE_NAMES_FLAT.indexOf(OMP_MPO_tonic));
        }
        boolean OMP_MPO_isMajor = OMP_MPO_mode == OMP_MPO_Mode.MAJOR;
        this.OMP_MPO_scaleNotes = OMP_MPO_MusicTheoryUtil.OMP_MPO_buildScaleNotes(OMP_MPO_pitchClass, OMP_MPO_isMajor);
        this.OMP_MPO_fifths = OMP_MPO_MusicTheoryUtil.OMP_MPO_calculateCircleOfFifths(OMP_MPO_pitchClass, OMP_MPO_isMajor);
    }

    public String OMP_MPO_getDisplayName() {
        return OMP_MPO_tonic + " " + (OMP_MPO_mode != null ? OMP_MPO_mode.OMP_MPO_getLabel() : "");
    }

    public String OMP_MPO_getTonic() { return OMP_MPO_tonic; }
    public void OMP_MPO_setTonic(String OMP_MPO_tonic) { this.OMP_MPO_tonic = OMP_MPO_tonic; }

    public OMP_MPO_Mode OMP_MPO_getMode() { return OMP_MPO_mode; }
    public void OMP_MPO_setMode(OMP_MPO_Mode OMP_MPO_mode) { this.OMP_MPO_mode = OMP_MPO_mode; }

    public List<String> OMP_MPO_getScaleNotes() { return OMP_MPO_scaleNotes; }
    public void OMP_MPO_setScaleNotes(List<String> OMP_MPO_scaleNotes) { this.OMP_MPO_scaleNotes = OMP_MPO_scaleNotes; }

    public int OMP_MPO_getFifths() { return OMP_MPO_fifths; }
    public void OMP_MPO_setFifths(int OMP_MPO_fifths) { this.OMP_MPO_fifths = OMP_MPO_fifths; }

    public double OMP_MPO_getConfidence() { return OMP_MPO_confidence; }
    public void OMP_MPO_setConfidence(double OMP_MPO_confidence) { this.OMP_MPO_confidence = OMP_MPO_confidence; }

    @Override
    public String toString() {
        return OMP_MPO_getDisplayName() + " (" + Math.round(OMP_MPO_confidence * 100) + "%)";
    }
}
