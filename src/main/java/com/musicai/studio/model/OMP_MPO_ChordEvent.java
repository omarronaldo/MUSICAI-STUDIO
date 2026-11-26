package com.musicai.studio.model;

import java.util.List;
import java.util.UUID;

public class OMP_MPO_ChordEvent {

    public enum OMP_MPO_ChordQuality {
        MAJOR("", "Mayor"),
        MINOR("m", "Menor"),
        DIMINISHED("dim", "Disminuido"),
        AUGMENTED("aug", "Aumentado"),
        DOMINANT_7("7", "Séptima dominante"),
        MAJOR_7("maj7", "Séptima mayor"),
        MINOR_7("m7", "Menor séptima"),
        HALF_DIM_7("m7b5", "Semidisminuido"),
        SUS2("sus2", "Suspendido 2"),
        SUS4("sus4", "Suspendido 4"),
        POWER_5("5", "Quinta");

        private final String OMP_MPO_suffix;
        private final String OMP_MPO_spanishLabel;

        OMP_MPO_ChordQuality(String OMP_MPO_suffix, String OMP_MPO_spanishLabel) {
            this.OMP_MPO_suffix = OMP_MPO_suffix;
            this.OMP_MPO_spanishLabel = OMP_MPO_spanishLabel;
        }

        public String OMP_MPO_getSuffix() { return OMP_MPO_suffix; }
        public String OMP_MPO_getSpanishLabel() { return OMP_MPO_spanishLabel; }
    }

    private String OMP_MPO_id;
    private String OMP_MPO_root;
    private OMP_MPO_ChordQuality OMP_MPO_quality;
    private List<String> OMP_MPO_notes;
    private double OMP_MPO_startSeconds;
    private double OMP_MPO_endSeconds;
    private double OMP_MPO_confidence;

    public OMP_MPO_ChordEvent() {
        this.OMP_MPO_id = UUID.randomUUID().toString();
        this.OMP_MPO_notes = List.of();
    }

    public OMP_MPO_ChordEvent(String OMP_MPO_root, OMP_MPO_ChordQuality OMP_MPO_quality, List<String> OMP_MPO_notes,
                      double OMP_MPO_startSeconds, double OMP_MPO_endSeconds, double OMP_MPO_confidence) {
        this();
        this.OMP_MPO_root = OMP_MPO_root;
        this.OMP_MPO_quality = OMP_MPO_quality;
        this.OMP_MPO_notes = OMP_MPO_notes != null ? List.copyOf(OMP_MPO_notes) : List.of();
        this.OMP_MPO_startSeconds = Math.max(0.0, OMP_MPO_startSeconds);
        this.OMP_MPO_endSeconds = Math.max(this.OMP_MPO_startSeconds, OMP_MPO_endSeconds);
        this.OMP_MPO_confidence = Math.max(0.0, Math.min(1.0, OMP_MPO_confidence));
    }

    public String OMP_MPO_getDisplayName() {
        if (OMP_MPO_root == null || OMP_MPO_quality == null) {
            return "N/C";
        }
        return OMP_MPO_root + OMP_MPO_quality.OMP_MPO_getSuffix();
    }

    public double OMP_MPO_getDurationSeconds() {
        return Math.max(0.0, OMP_MPO_endSeconds - OMP_MPO_startSeconds);
    }

    public String OMP_MPO_getId() { return OMP_MPO_id; }
    public void OMP_MPO_setId(String OMP_MPO_id) { this.OMP_MPO_id = OMP_MPO_id; }

    public String OMP_MPO_getRoot() { return OMP_MPO_root; }
    public void OMP_MPO_setRoot(String OMP_MPO_root) { this.OMP_MPO_root = OMP_MPO_root; }

    public OMP_MPO_ChordQuality OMP_MPO_getQuality() { return OMP_MPO_quality; }
    public void OMP_MPO_setQuality(OMP_MPO_ChordQuality OMP_MPO_quality) { this.OMP_MPO_quality = OMP_MPO_quality; }

    public List<String> OMP_MPO_getNotes() { return OMP_MPO_notes; }
    public void OMP_MPO_setNotes(List<String> OMP_MPO_notes) { this.OMP_MPO_notes = OMP_MPO_notes != null ? List.copyOf(OMP_MPO_notes) : List.of(); }

    public double OMP_MPO_getStartSeconds() { return OMP_MPO_startSeconds; }
    public void OMP_MPO_setStartSeconds(double OMP_MPO_startSeconds) { this.OMP_MPO_startSeconds = Math.max(0.0, OMP_MPO_startSeconds); }

    public double OMP_MPO_getEndSeconds() { return OMP_MPO_endSeconds; }
    public void OMP_MPO_setEndSeconds(double OMP_MPO_endSeconds) { this.OMP_MPO_endSeconds = Math.max(this.OMP_MPO_startSeconds, OMP_MPO_endSeconds); }

    public double OMP_MPO_getConfidence() { return OMP_MPO_confidence; }
    public void OMP_MPO_setConfidence(double OMP_MPO_confidence) { this.OMP_MPO_confidence = Math.max(0.0, Math.min(1.0, OMP_MPO_confidence)); }

    @Override
    public String toString() {
        return String.format("%s %s [%.2fs - %.2fs]", OMP_MPO_getDisplayName(), OMP_MPO_notes, OMP_MPO_startSeconds, OMP_MPO_endSeconds);
    }
}
