package com.musicai.studio.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OMP_MPO_Project {

    private String OMP_MPO_id;
    private String OMP_MPO_name;
    private String OMP_MPO_description;
    private String OMP_MPO_audioFilePath;
    private Instant OMP_MPO_createdAt;
    private Instant OMP_MPO_updatedAt;
    private OMP_MPO_AnalysisResult OMP_MPO_analysisResult;
    private List<OMP_MPO_InstrumentTrack> OMP_MPO_tracks;
    private Double OMP_MPO_customBpm;
    private OMP_MPO_KeySignature OMP_MPO_customKey;
    private boolean OMP_MPO_notesEdited;

    public OMP_MPO_Project() {
        this.OMP_MPO_id = UUID.randomUUID().toString();
        this.OMP_MPO_createdAt = Instant.now();
        this.OMP_MPO_updatedAt = this.OMP_MPO_createdAt;
        this.OMP_MPO_tracks = new ArrayList<>();
    }

    public OMP_MPO_Project(String OMP_MPO_name, String OMP_MPO_audioFilePath) {
        this();
        this.OMP_MPO_name = OMP_MPO_name;
        this.OMP_MPO_audioFilePath = OMP_MPO_audioFilePath;
    }

    public String OMP_MPO_getId() { return OMP_MPO_id; }
    public void OMP_MPO_setId(String OMP_MPO_id) { this.OMP_MPO_id = OMP_MPO_id; }

    public String OMP_MPO_getName() { return OMP_MPO_name; }
    public void OMP_MPO_setName(String OMP_MPO_name) { this.OMP_MPO_name = OMP_MPO_name; }

    public String OMP_MPO_getDescription() { return OMP_MPO_description; }
    public void OMP_MPO_setDescription(String OMP_MPO_description) { this.OMP_MPO_description = OMP_MPO_description; }

    public String OMP_MPO_getAudioFilePath() { return OMP_MPO_audioFilePath; }
    public void OMP_MPO_setAudioFilePath(String OMP_MPO_audioFilePath) { this.OMP_MPO_audioFilePath = OMP_MPO_audioFilePath; }

    public Instant OMP_MPO_getCreatedAt() { return OMP_MPO_createdAt; }
    public void OMP_MPO_setCreatedAt(Instant OMP_MPO_createdAt) { this.OMP_MPO_createdAt = OMP_MPO_createdAt; }

    public Instant OMP_MPO_getUpdatedAt() { return OMP_MPO_updatedAt; }
    public void OMP_MPO_setUpdatedAt(Instant OMP_MPO_updatedAt) { this.OMP_MPO_updatedAt = OMP_MPO_updatedAt; }

    public OMP_MPO_AnalysisResult OMP_MPO_getAnalysisResult() { return OMP_MPO_analysisResult; }
    public void OMP_MPO_setAnalysisResult(OMP_MPO_AnalysisResult OMP_MPO_analysisResult) { this.OMP_MPO_analysisResult = OMP_MPO_analysisResult; }

    public List<OMP_MPO_InstrumentTrack> OMP_MPO_getTracks() { return OMP_MPO_tracks; }
    public void OMP_MPO_setTracks(List<OMP_MPO_InstrumentTrack> OMP_MPO_tracks) {
        this.OMP_MPO_tracks = OMP_MPO_tracks != null ? new ArrayList<>(OMP_MPO_tracks) : new ArrayList<>();
    }

    public Double OMP_MPO_getCustomBpm() { return OMP_MPO_customBpm; }
    public void OMP_MPO_setCustomBpm(Double OMP_MPO_customBpm) { this.OMP_MPO_customBpm = OMP_MPO_customBpm; }

    public OMP_MPO_KeySignature OMP_MPO_getCustomKey() { return OMP_MPO_customKey; }
    public void OMP_MPO_setCustomKey(OMP_MPO_KeySignature OMP_MPO_customKey) { this.OMP_MPO_customKey = OMP_MPO_customKey; }

    public boolean OMP_MPO_isNotesEdited() { return OMP_MPO_notesEdited; }
    public void OMP_MPO_setNotesEdited(boolean OMP_MPO_notesEdited) { this.OMP_MPO_notesEdited = OMP_MPO_notesEdited; }
}
