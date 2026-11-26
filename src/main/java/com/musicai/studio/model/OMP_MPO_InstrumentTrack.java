package com.musicai.studio.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OMP_MPO_InstrumentTrack {

    public enum OMP_MPO_StemType {
        FULL_MIX("Mezcla completa"),
        VOCALS("Voz"),
        DRUMS("Batería"),
        BASS("Bajo"),
        OTHER("Otros"),
        PIANO("Piano"),
        GUITAR("Guitarra");

        private final String OMP_MPO_label;

        OMP_MPO_StemType(String OMP_MPO_label) {
            this.OMP_MPO_label = OMP_MPO_label;
        }

        public String OMP_MPO_getLabel() { return OMP_MPO_label; }
    }

    private String OMP_MPO_id;
    private String OMP_MPO_name;
    private OMP_MPO_StemType OMP_MPO_stemType;
    private String OMP_MPO_audioFilePath;
    private List<OMP_MPO_MusicalNote> OMP_MPO_notes;
    private boolean OMP_MPO_muted;
    private boolean OMP_MPO_solo;
    private double OMP_MPO_volume;

    public OMP_MPO_InstrumentTrack() {
        this.OMP_MPO_id = UUID.randomUUID().toString();
        this.OMP_MPO_notes = new ArrayList<>();
        this.OMP_MPO_volume = 1.0;
    }

    public OMP_MPO_InstrumentTrack(String OMP_MPO_name, OMP_MPO_StemType OMP_MPO_stemType, String OMP_MPO_audioFilePath) {
        this();
        this.OMP_MPO_name = OMP_MPO_name;
        this.OMP_MPO_stemType = OMP_MPO_stemType;
        this.OMP_MPO_audioFilePath = OMP_MPO_audioFilePath;
    }

    public String OMP_MPO_getId() { return OMP_MPO_id; }
    public void OMP_MPO_setId(String OMP_MPO_id) { this.OMP_MPO_id = OMP_MPO_id; }

    public String OMP_MPO_getName() { return OMP_MPO_name; }
    public void OMP_MPO_setName(String OMP_MPO_name) { this.OMP_MPO_name = OMP_MPO_name; }

    public OMP_MPO_StemType OMP_MPO_getStemType() { return OMP_MPO_stemType; }
    public void OMP_MPO_setStemType(OMP_MPO_StemType OMP_MPO_stemType) { this.OMP_MPO_stemType = OMP_MPO_stemType; }

    public String OMP_MPO_getAudioFilePath() { return OMP_MPO_audioFilePath; }
    public void OMP_MPO_setAudioFilePath(String OMP_MPO_audioFilePath) { this.OMP_MPO_audioFilePath = OMP_MPO_audioFilePath; }

    public List<OMP_MPO_MusicalNote> OMP_MPO_getNotes() { return OMP_MPO_notes; }
    public void OMP_MPO_setNotes(List<OMP_MPO_MusicalNote> OMP_MPO_notes) {
        this.OMP_MPO_notes = OMP_MPO_notes != null ? new ArrayList<>(OMP_MPO_notes) : new ArrayList<>();
    }

    public boolean OMP_MPO_isMuted() { return OMP_MPO_muted; }
    public void OMP_MPO_setMuted(boolean OMP_MPO_muted) { this.OMP_MPO_muted = OMP_MPO_muted; }

    public boolean OMP_MPO_isSolo() { return OMP_MPO_solo; }
    public void OMP_MPO_setSolo(boolean OMP_MPO_solo) { this.OMP_MPO_solo = OMP_MPO_solo; }

    public double OMP_MPO_getVolume() { return OMP_MPO_volume; }
    public void OMP_MPO_setVolume(double OMP_MPO_volume) { this.OMP_MPO_volume = Math.max(0.0, Math.min(1.5, OMP_MPO_volume)); }
}
