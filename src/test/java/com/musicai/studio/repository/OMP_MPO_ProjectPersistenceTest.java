package com.musicai.studio.repository;

import com.musicai.studio.audio.OMP_MPO_AudioMetadata;
import com.musicai.studio.database.OMP_MPO_DatabaseManager;
import com.musicai.studio.model.OMP_MPO_AnalysisResult;
import com.musicai.studio.model.OMP_MPO_ChordEvent;
import com.musicai.studio.model.OMP_MPO_KeySignature;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.model.OMP_MPO_Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OMP_MPO_ProjectPersistenceTest {

    @Test
    void OMP_MPO_savedProjectReopensWithItsAnalysisAndEdits(@TempDir Path OMP_MPO_dir) {
        OMP_MPO_ProjectRepository OMP_MPO_repository = new OMP_MPO_ProjectRepository(new OMP_MPO_DatabaseManager(OMP_MPO_dir.resolve("prueba.db")));
        OMP_MPO_Project OMP_MPO_project = new OMP_MPO_Project("Proyecto de prueba", "cancion.wav");
        OMP_MPO_AnalysisResult OMP_MPO_result = new OMP_MPO_AnalysisResult();
        OMP_MPO_AudioMetadata OMP_MPO_metadata = new OMP_MPO_AudioMetadata("cancion.wav", "cancion.wav", "WAV", 10.0, 22050, 2, 16, 1000, "abc");
        OMP_MPO_result.OMP_MPO_setAudioMetadata(OMP_MPO_metadata);
        OMP_MPO_result.OMP_MPO_setAnalysisEngine("Basic Pitch ONNX + Refinamiento YIN");
        OMP_MPO_result.OMP_MPO_setBpm(96.0);
        OMP_MPO_result.OMP_MPO_setKeySignature(new OMP_MPO_KeySignature("A", OMP_MPO_KeySignature.OMP_MPO_Mode.MINOR, 0.8));
        OMP_MPO_result.OMP_MPO_setNotes(List.of(new OMP_MPO_MusicalNote(57, 0.5, 1.0, 0.7, 0.9, "main"),
                new OMP_MPO_MusicalNote(62, 1.0, 1.5, 0.6, 0.8, "main")));
        OMP_MPO_result.OMP_MPO_setChords(List.of(new OMP_MPO_ChordEvent("A", OMP_MPO_ChordEvent.OMP_MPO_ChordQuality.MINOR, List.of("A", "C", "E"), 0.0, 2.0, 0.9)));
        OMP_MPO_project.OMP_MPO_setAnalysisResult(OMP_MPO_result);
        OMP_MPO_repository.OMP_MPO_saveProject(OMP_MPO_project);

        OMP_MPO_Project OMP_MPO_summary = OMP_MPO_repository.OMP_MPO_findAll().get(0);
        OMP_MPO_Project OMP_MPO_reopened = OMP_MPO_repository.OMP_MPO_findById(OMP_MPO_summary.OMP_MPO_getId()).orElseThrow();
        assertNotNull(OMP_MPO_reopened.OMP_MPO_getAnalysisResult(), "el análisis debe recuperarse al abrir el proyecto");
        assertEquals(2, OMP_MPO_reopened.OMP_MPO_getAnalysisResult().OMP_MPO_getNotes().size());
        assertEquals(62, OMP_MPO_reopened.OMP_MPO_getAnalysisResult().OMP_MPO_getNotes().get(1).OMP_MPO_getMidiNumber());
        assertEquals(1, OMP_MPO_reopened.OMP_MPO_getAnalysisResult().OMP_MPO_getChords().size());
        assertEquals(96.0, OMP_MPO_reopened.OMP_MPO_getAnalysisResult().OMP_MPO_getBpm(), 1e-9);
    }
}
