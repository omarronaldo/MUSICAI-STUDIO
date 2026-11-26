package com.musicai.studio.analysis;

import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import com.musicai.studio.model.OMP_MPO_MusicalNote;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.DoubleConsumer;

public class OMP_MPO_NoteDetectionService {

    private final OMP_MPO_PolyphonicAnalyzer OMP_MPO_polyphonicAnalyzer;

    public OMP_MPO_NoteDetectionService(OMP_MPO_PolyphonicAnalyzer OMP_MPO_polyphonicAnalyzer) {
        this.OMP_MPO_polyphonicAnalyzer = OMP_MPO_polyphonicAnalyzer;
    }

    public OMP_MPO_PolyphonicAnalyzer.OMP_MPO_PolyphonicResult OMP_MPO_detectNotes(OMP_MPO_AudioBuffer OMP_MPO_buffer,
                                                          double OMP_MPO_confidenceThreshold,
                                                          String OMP_MPO_trackId,
                                                          AtomicBoolean OMP_MPO_cancelled,
                                                          DoubleConsumer OMP_MPO_progressCallback) {
        return OMP_MPO_polyphonicAnalyzer.OMP_MPO_analyze(OMP_MPO_buffer, OMP_MPO_confidenceThreshold, OMP_MPO_trackId, OMP_MPO_cancelled, OMP_MPO_progressCallback);
    }

    public List<OMP_MPO_MusicalNote> OMP_MPO_filterByConfidence(List<OMP_MPO_MusicalNote> OMP_MPO_notes, double OMP_MPO_minConfidence) {
        return OMP_MPO_notes.stream().filter(OMP_MPO_n -> OMP_MPO_n.OMP_MPO_getConfidence() >= OMP_MPO_minConfidence).toList();
    }
}
