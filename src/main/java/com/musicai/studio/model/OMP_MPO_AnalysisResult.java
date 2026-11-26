package com.musicai.studio.model;

import com.musicai.studio.audio.OMP_MPO_AudioMetadata;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OMP_MPO_AnalysisResult {

    private String OMP_MPO_id;
    private OMP_MPO_AudioMetadata OMP_MPO_audioMetadata;
    private List<OMP_MPO_MusicalNote> OMP_MPO_notes;
    private List<OMP_MPO_ChordEvent> OMP_MPO_chords;
    private OMP_MPO_KeySignature OMP_MPO_keySignature;
    private double OMP_MPO_bpm;
    private double OMP_MPO_bpmConfidence;
    private List<Double> OMP_MPO_beatTimesSeconds;
    private int OMP_MPO_timeSignatureNumerator;
    private int OMP_MPO_timeSignatureDenominator;
    private float[][] OMP_MPO_spectrogramFrames;
    private double OMP_MPO_spectrogramHopSeconds;
    private double[] OMP_MPO_peakFrequencies;
    private Instant OMP_MPO_createdAt;
    private String OMP_MPO_analysisEngine;

    public OMP_MPO_AnalysisResult() {
        this.OMP_MPO_id = UUID.randomUUID().toString();
        this.OMP_MPO_notes = new ArrayList<>();
        this.OMP_MPO_chords = new ArrayList<>();
        this.OMP_MPO_beatTimesSeconds = new ArrayList<>();
        this.OMP_MPO_timeSignatureNumerator = 4;
        this.OMP_MPO_timeSignatureDenominator = 4;
        this.OMP_MPO_createdAt = Instant.now();
    }

    public String OMP_MPO_getId() { return OMP_MPO_id; }
    public void OMP_MPO_setId(String OMP_MPO_id) { this.OMP_MPO_id = OMP_MPO_id; }

    public OMP_MPO_AudioMetadata OMP_MPO_getAudioMetadata() { return OMP_MPO_audioMetadata; }
    public void OMP_MPO_setAudioMetadata(OMP_MPO_AudioMetadata OMP_MPO_audioMetadata) { this.OMP_MPO_audioMetadata = OMP_MPO_audioMetadata; }

    public List<OMP_MPO_MusicalNote> OMP_MPO_getNotes() { return OMP_MPO_notes; }
    public void OMP_MPO_setNotes(List<OMP_MPO_MusicalNote> OMP_MPO_notes) { this.OMP_MPO_notes = OMP_MPO_notes != null ? new ArrayList<>(OMP_MPO_notes) : new ArrayList<>(); }

    public List<OMP_MPO_ChordEvent> OMP_MPO_getChords() { return OMP_MPO_chords; }
    public void OMP_MPO_setChords(List<OMP_MPO_ChordEvent> OMP_MPO_chords) { this.OMP_MPO_chords = OMP_MPO_chords != null ? new ArrayList<>(OMP_MPO_chords) : new ArrayList<>(); }

    public OMP_MPO_KeySignature OMP_MPO_getKeySignature() { return OMP_MPO_keySignature; }
    public void OMP_MPO_setKeySignature(OMP_MPO_KeySignature OMP_MPO_keySignature) { this.OMP_MPO_keySignature = OMP_MPO_keySignature; }

    public double OMP_MPO_getBpm() { return OMP_MPO_bpm; }
    public void OMP_MPO_setBpm(double OMP_MPO_bpm) { this.OMP_MPO_bpm = OMP_MPO_bpm; }

    public double OMP_MPO_getBpmConfidence() { return OMP_MPO_bpmConfidence; }
    public void OMP_MPO_setBpmConfidence(double OMP_MPO_bpmConfidence) { this.OMP_MPO_bpmConfidence = OMP_MPO_bpmConfidence; }

    public List<Double> OMP_MPO_getBeatTimesSeconds() { return OMP_MPO_beatTimesSeconds; }
    public void OMP_MPO_setBeatTimesSeconds(List<Double> OMP_MPO_beatTimesSeconds) {
        this.OMP_MPO_beatTimesSeconds = OMP_MPO_beatTimesSeconds != null ? new ArrayList<>(OMP_MPO_beatTimesSeconds) : new ArrayList<>();
    }

    public int OMP_MPO_getTimeSignatureNumerator() { return OMP_MPO_timeSignatureNumerator; }
    public void OMP_MPO_setTimeSignatureNumerator(int OMP_MPO_timeSignatureNumerator) { this.OMP_MPO_timeSignatureNumerator = OMP_MPO_timeSignatureNumerator; }

    public int OMP_MPO_getTimeSignatureDenominator() { return OMP_MPO_timeSignatureDenominator; }
    public void OMP_MPO_setTimeSignatureDenominator(int OMP_MPO_timeSignatureDenominator) { this.OMP_MPO_timeSignatureDenominator = OMP_MPO_timeSignatureDenominator; }

    public float[][] OMP_MPO_getSpectrogramFrames() { return OMP_MPO_spectrogramFrames; }
    public void OMP_MPO_setSpectrogramFrames(float[][] OMP_MPO_spectrogramFrames) { this.OMP_MPO_spectrogramFrames = OMP_MPO_spectrogramFrames; }

    public double OMP_MPO_getSpectrogramHopSeconds() { return OMP_MPO_spectrogramHopSeconds; }
    public void OMP_MPO_setSpectrogramHopSeconds(double OMP_MPO_spectrogramHopSeconds) { this.OMP_MPO_spectrogramHopSeconds = OMP_MPO_spectrogramHopSeconds; }

    public double[] OMP_MPO_getPeakFrequencies() { return OMP_MPO_peakFrequencies; }
    public void OMP_MPO_setPeakFrequencies(double[] OMP_MPO_peakFrequencies) { this.OMP_MPO_peakFrequencies = OMP_MPO_peakFrequencies; }

    public Instant OMP_MPO_getCreatedAt() { return OMP_MPO_createdAt; }
    public void OMP_MPO_setCreatedAt(Instant OMP_MPO_createdAt) { this.OMP_MPO_createdAt = OMP_MPO_createdAt; }

    public String OMP_MPO_getAnalysisEngine() { return OMP_MPO_analysisEngine; }
    public void OMP_MPO_setAnalysisEngine(String OMP_MPO_analysisEngine) { this.OMP_MPO_analysisEngine = OMP_MPO_analysisEngine; }
}
