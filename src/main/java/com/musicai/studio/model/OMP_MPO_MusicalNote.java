package com.musicai.studio.model;

import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;

import java.util.Objects;
import java.util.UUID;

public class OMP_MPO_MusicalNote {

    private String OMP_MPO_id;
    private String OMP_MPO_noteName;
    private int OMP_MPO_octave;
    private int OMP_MPO_midiNumber;
    private double OMP_MPO_frequencyHz;
    private double OMP_MPO_startSeconds;
    private double OMP_MPO_endSeconds;
    private double OMP_MPO_intensity;
    private double OMP_MPO_confidence;
    private String OMP_MPO_trackId;
    private String OMP_MPO_quantizedDuration;

    public OMP_MPO_MusicalNote() {
        this.OMP_MPO_id = UUID.randomUUID().toString();
        this.OMP_MPO_trackId = "main";
    }

    public OMP_MPO_MusicalNote(int OMP_MPO_midiNumber, double OMP_MPO_startSeconds, double OMP_MPO_endSeconds,
                       double OMP_MPO_intensity, double OMP_MPO_confidence, String OMP_MPO_trackId) {
        this();
        this.OMP_MPO_midiNumber = OMP_MPO_midiNumber;
        this.OMP_MPO_noteName = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToNoteName(OMP_MPO_midiNumber);
        this.OMP_MPO_octave = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToOctave(OMP_MPO_midiNumber);
        this.OMP_MPO_frequencyHz = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(OMP_MPO_midiNumber);
        this.OMP_MPO_startSeconds = Math.max(0.0, OMP_MPO_startSeconds);
        this.OMP_MPO_endSeconds = Math.max(this.OMP_MPO_startSeconds, OMP_MPO_endSeconds);
        this.OMP_MPO_intensity = Math.max(0.0, Math.min(1.0, OMP_MPO_intensity));
        this.OMP_MPO_confidence = Math.max(0.0, Math.min(1.0, OMP_MPO_confidence));
        this.OMP_MPO_trackId = OMP_MPO_trackId != null ? OMP_MPO_trackId : "main";
    }

    public OMP_MPO_MusicalNote(String OMP_MPO_noteName, int OMP_MPO_octave, double OMP_MPO_frequencyHz,
                       double OMP_MPO_startSeconds, double OMP_MPO_endSeconds,
                       double OMP_MPO_intensity, double OMP_MPO_confidence, String OMP_MPO_trackId) {
        this();
        this.OMP_MPO_noteName = OMP_MPO_noteName;
        this.OMP_MPO_octave = OMP_MPO_octave;
        this.OMP_MPO_frequencyHz = OMP_MPO_frequencyHz;
        this.OMP_MPO_midiNumber = OMP_MPO_MusicTheoryUtil.OMP_MPO_frequencyToMidi(OMP_MPO_frequencyHz);
        this.OMP_MPO_startSeconds = Math.max(0.0, OMP_MPO_startSeconds);
        this.OMP_MPO_endSeconds = Math.max(this.OMP_MPO_startSeconds, OMP_MPO_endSeconds);
        this.OMP_MPO_intensity = Math.max(0.0, Math.min(1.0, OMP_MPO_intensity));
        this.OMP_MPO_confidence = Math.max(0.0, Math.min(1.0, OMP_MPO_confidence));
        this.OMP_MPO_trackId = OMP_MPO_trackId != null ? OMP_MPO_trackId : "main";
    }

    public double OMP_MPO_getDurationSeconds() {
        return Math.max(0.0, OMP_MPO_endSeconds - OMP_MPO_startSeconds);
    }

    public String OMP_MPO_getFullName() {
        return OMP_MPO_noteName + OMP_MPO_octave;
    }

    public int OMP_MPO_getMidiVelocity() {
        return Math.max(1, Math.min(127, (int) Math.round(OMP_MPO_intensity * 127.0)));
    }

    public OMP_MPO_MusicalNote OMP_MPO_copy() {
        OMP_MPO_MusicalNote OMP_MPO_copy = new OMP_MPO_MusicalNote();
        OMP_MPO_copy.OMP_MPO_id = this.OMP_MPO_id;
        OMP_MPO_copy.OMP_MPO_noteName = this.OMP_MPO_noteName;
        OMP_MPO_copy.OMP_MPO_octave = this.OMP_MPO_octave;
        OMP_MPO_copy.OMP_MPO_midiNumber = this.OMP_MPO_midiNumber;
        OMP_MPO_copy.OMP_MPO_frequencyHz = this.OMP_MPO_frequencyHz;
        OMP_MPO_copy.OMP_MPO_startSeconds = this.OMP_MPO_startSeconds;
        OMP_MPO_copy.OMP_MPO_endSeconds = this.OMP_MPO_endSeconds;
        OMP_MPO_copy.OMP_MPO_intensity = this.OMP_MPO_intensity;
        OMP_MPO_copy.OMP_MPO_confidence = this.OMP_MPO_confidence;
        OMP_MPO_copy.OMP_MPO_trackId = this.OMP_MPO_trackId;
        OMP_MPO_copy.OMP_MPO_quantizedDuration = this.OMP_MPO_quantizedDuration;
        return OMP_MPO_copy;
    }

    public String OMP_MPO_getId() { return OMP_MPO_id; }
    public void OMP_MPO_setId(String OMP_MPO_id) { this.OMP_MPO_id = OMP_MPO_id; }

    public String OMP_MPO_getNoteName() { return OMP_MPO_noteName; }
    public void OMP_MPO_setNoteName(String OMP_MPO_noteName) { this.OMP_MPO_noteName = OMP_MPO_noteName; }

    public int OMP_MPO_getOctave() { return OMP_MPO_octave; }
    public void OMP_MPO_setOctave(int OMP_MPO_octave) {
        this.OMP_MPO_octave = OMP_MPO_octave;
        OMP_MPO_updateMidiAndFrequencyFromNameAndOctave();
    }

    public int OMP_MPO_getMidiNumber() { return OMP_MPO_midiNumber; }
    public void OMP_MPO_setMidiNumber(int OMP_MPO_midiNumber) {
        this.OMP_MPO_midiNumber = OMP_MPO_midiNumber;
        this.OMP_MPO_noteName = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToNoteName(OMP_MPO_midiNumber);
        this.OMP_MPO_octave = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToOctave(OMP_MPO_midiNumber);
        this.OMP_MPO_frequencyHz = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(OMP_MPO_midiNumber);
    }

    private void OMP_MPO_updateMidiAndFrequencyFromNameAndOctave() {
        if (this.OMP_MPO_noteName != null && !this.OMP_MPO_noteName.isBlank()) {
            this.OMP_MPO_midiNumber = OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi(this.OMP_MPO_noteName + this.OMP_MPO_octave);
            this.OMP_MPO_frequencyHz = OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(this.OMP_MPO_midiNumber);
        }
    }

    public double OMP_MPO_getFrequencyHz() { return OMP_MPO_frequencyHz; }
    public void OMP_MPO_setFrequencyHz(double OMP_MPO_frequencyHz) { this.OMP_MPO_frequencyHz = OMP_MPO_frequencyHz; }

    public double OMP_MPO_getStartSeconds() { return OMP_MPO_startSeconds; }
    public void OMP_MPO_setStartSeconds(double OMP_MPO_startSeconds) { this.OMP_MPO_startSeconds = Math.max(0.0, OMP_MPO_startSeconds); }

    public double OMP_MPO_getEndSeconds() { return OMP_MPO_endSeconds; }
    public void OMP_MPO_setEndSeconds(double OMP_MPO_endSeconds) { this.OMP_MPO_endSeconds = Math.max(this.OMP_MPO_startSeconds, OMP_MPO_endSeconds); }

    public double OMP_MPO_getIntensity() { return OMP_MPO_intensity; }
    public void OMP_MPO_setIntensity(double OMP_MPO_intensity) { this.OMP_MPO_intensity = Math.max(0.0, Math.min(1.0, OMP_MPO_intensity)); }

    public double OMP_MPO_getConfidence() { return OMP_MPO_confidence; }
    public void OMP_MPO_setConfidence(double OMP_MPO_confidence) { this.OMP_MPO_confidence = Math.max(0.0, Math.min(1.0, OMP_MPO_confidence)); }

    public String OMP_MPO_getTrackId() { return OMP_MPO_trackId; }
    public void OMP_MPO_setTrackId(String OMP_MPO_trackId) { this.OMP_MPO_trackId = OMP_MPO_trackId; }

    public String OMP_MPO_getQuantizedDuration() { return OMP_MPO_quantizedDuration; }
    public void OMP_MPO_setQuantizedDuration(String OMP_MPO_quantizedDuration) { this.OMP_MPO_quantizedDuration = OMP_MPO_quantizedDuration; }

    @Override
    public boolean equals(Object OMP_MPO_o) {
        if (this == OMP_MPO_o) return true;
        if (!(OMP_MPO_o instanceof OMP_MPO_MusicalNote OMP_MPO_that)) return false;
        return Objects.equals(OMP_MPO_id, OMP_MPO_that.OMP_MPO_id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(OMP_MPO_id);
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f Hz) [%.2fs - %.2fs] conf=%.2f",
                OMP_MPO_getFullName(), OMP_MPO_frequencyHz, OMP_MPO_startSeconds, OMP_MPO_endSeconds, OMP_MPO_confidence);
    }
}
