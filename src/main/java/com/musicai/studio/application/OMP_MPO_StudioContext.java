package com.musicai.studio.application;

import com.musicai.studio.ai.OMP_MPO_BasicPitchEngine;
import com.musicai.studio.ai.OMP_MPO_ModelManager;
import com.musicai.studio.audio.OMP_MPO_AudioImporter;
import com.musicai.studio.database.OMP_MPO_DatabaseManager;
import com.musicai.studio.model.OMP_MPO_AnalysisResult;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.model.OMP_MPO_Project;
import com.musicai.studio.playback.OMP_MPO_AudioPlayerService;
import com.musicai.studio.repository.OMP_MPO_ProjectRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class OMP_MPO_StudioContext implements AutoCloseable {

    private final OMP_MPO_DatabaseManager OMP_MPO_databaseManager = new OMP_MPO_DatabaseManager();
    private final OMP_MPO_ProjectRepository OMP_MPO_projectRepository = new OMP_MPO_ProjectRepository(OMP_MPO_databaseManager);
    private final OMP_MPO_ModelManager OMP_MPO_modelManager = new OMP_MPO_ModelManager();
    private final OMP_MPO_BasicPitchEngine OMP_MPO_basicPitchEngine = new OMP_MPO_BasicPitchEngine(OMP_MPO_modelManager);
    private final OMP_MPO_AudioImporter OMP_MPO_audioImporter = new OMP_MPO_AudioImporter();
    private final OMP_MPO_AudioPlayerService OMP_MPO_audioPlayer = new OMP_MPO_AudioPlayerService();
    private final ExecutorService OMP_MPO_analysisExecutor = Executors.newSingleThreadExecutor(OMP_MPO_runnable -> {
        Thread OMP_MPO_thread = new Thread(OMP_MPO_runnable, "musicai-analysis");
        OMP_MPO_thread.setDaemon(true);
        return OMP_MPO_thread;
    });
    private final Deque<List<OMP_MPO_MusicalNote>> OMP_MPO_undoHistory = new ArrayDeque<>();
    private final Deque<List<OMP_MPO_MusicalNote>> OMP_MPO_redoHistory = new ArrayDeque<>();

    private OMP_MPO_Project OMP_MPO_currentProject;
    private OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_importedAudio;
    private int OMP_MPO_sampleRate = OMP_MPO_BasicPitchEngine.OMP_MPO_TARGET_SAMPLE_RATE;
    private double OMP_MPO_confidenceThreshold = 0.35;
    private boolean OMP_MPO_normalizeAudio = true;

    public OMP_MPO_DatabaseManager OMP_MPO_getDatabaseManager() { return OMP_MPO_databaseManager; }
    public OMP_MPO_ProjectRepository OMP_MPO_getProjectRepository() { return OMP_MPO_projectRepository; }
    public OMP_MPO_ModelManager OMP_MPO_getModelManager() { return OMP_MPO_modelManager; }
    public OMP_MPO_BasicPitchEngine OMP_MPO_getBasicPitchEngine() { return OMP_MPO_basicPitchEngine; }
    public OMP_MPO_AudioImporter OMP_MPO_getAudioImporter() { return OMP_MPO_audioImporter; }
    public OMP_MPO_AudioPlayerService OMP_MPO_getAudioPlayer() { return OMP_MPO_audioPlayer; }
    public ExecutorService OMP_MPO_getAnalysisExecutor() { return OMP_MPO_analysisExecutor; }
    public OMP_MPO_Project OMP_MPO_getCurrentProject() { return OMP_MPO_currentProject; }
    public OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_getImportedAudio() { return OMP_MPO_importedAudio; }
    public int OMP_MPO_getSampleRate() { return OMP_MPO_sampleRate; }
    public double OMP_MPO_getConfidenceThreshold() { return OMP_MPO_confidenceThreshold; }
    public boolean OMP_MPO_isNormalizeAudio() { return OMP_MPO_normalizeAudio; }

    public void OMP_MPO_setCurrentProject(OMP_MPO_Project OMP_MPO_currentProject) {
        this.OMP_MPO_currentProject = OMP_MPO_currentProject;
    }

    public void OMP_MPO_setImportedAudio(OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_importedAudio) {
        this.OMP_MPO_importedAudio = OMP_MPO_importedAudio;
        OMP_MPO_audioPlayer.OMP_MPO_loadBuffer(OMP_MPO_importedAudio == null ? null : OMP_MPO_importedAudio.OMP_MPO_buffer());
    }

    public void OMP_MPO_setSampleRate(int OMP_MPO_sampleRate) {
        if (OMP_MPO_sampleRate < 8000 || OMP_MPO_sampleRate > 192000) {
            throw new IllegalArgumentException("La frecuencia de muestreo debe estar entre 8000 y 192000 Hz.");
        }
        this.OMP_MPO_sampleRate = OMP_MPO_sampleRate;
    }

    public void OMP_MPO_setConfidenceThreshold(double OMP_MPO_confidenceThreshold) {
        if (!Double.isFinite(OMP_MPO_confidenceThreshold) || OMP_MPO_confidenceThreshold < 0.1 || OMP_MPO_confidenceThreshold > 0.9) {
            throw new IllegalArgumentException("El umbral de confianza debe estar entre 0.1 y 0.9.");
        }
        this.OMP_MPO_confidenceThreshold = OMP_MPO_confidenceThreshold;
    }

    public void OMP_MPO_setNormalizeAudio(boolean OMP_MPO_normalizeAudio) {
        this.OMP_MPO_normalizeAudio = OMP_MPO_normalizeAudio;
    }

    public void OMP_MPO_recordNoteEdit() {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) {
            return;
        }
        OMP_MPO_undoHistory.push(OMP_MPO_copyNotes(OMP_MPO_result.OMP_MPO_getNotes()));
        OMP_MPO_redoHistory.clear();
        if (OMP_MPO_currentProject != null) {
            OMP_MPO_currentProject.OMP_MPO_setNotesEdited(true);
        }
    }

    public boolean OMP_MPO_undoNoteEdit() {
        return OMP_MPO_restoreNoteSnapshot(OMP_MPO_undoHistory, OMP_MPO_redoHistory);
    }

    public boolean OMP_MPO_redoNoteEdit() {
        return OMP_MPO_restoreNoteSnapshot(OMP_MPO_redoHistory, OMP_MPO_undoHistory);
    }

    public OMP_MPO_AnalysisResult OMP_MPO_getCurrentAnalysis() {
        return OMP_MPO_currentProject == null ? null : OMP_MPO_currentProject.OMP_MPO_getAnalysisResult();
    }

    private boolean OMP_MPO_restoreNoteSnapshot(Deque<List<OMP_MPO_MusicalNote>> OMP_MPO_source, Deque<List<OMP_MPO_MusicalNote>> OMP_MPO_destination) {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null || OMP_MPO_source.isEmpty()) {
            return false;
        }
        OMP_MPO_destination.push(OMP_MPO_copyNotes(OMP_MPO_result.OMP_MPO_getNotes()));
        OMP_MPO_result.OMP_MPO_setNotes(OMP_MPO_source.pop());
        return true;
    }

    private List<OMP_MPO_MusicalNote> OMP_MPO_copyNotes(List<OMP_MPO_MusicalNote> OMP_MPO_notes) {
        List<OMP_MPO_MusicalNote> OMP_MPO_copies = new ArrayList<>(OMP_MPO_notes.size());
        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_notes) {
            OMP_MPO_copies.add(OMP_MPO_note.OMP_MPO_copy());
        }
        return OMP_MPO_copies;
    }

    @Override
    public void close() {
        OMP_MPO_analysisExecutor.shutdownNow();
        OMP_MPO_audioPlayer.close();
        OMP_MPO_modelManager.close();
    }
}
