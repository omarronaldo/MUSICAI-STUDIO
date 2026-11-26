package com.musicai.studio.controller;

import com.musicai.studio.analysis.*;
import com.musicai.studio.application.OMP_MPO_StudioContext;
import com.musicai.studio.audio.OMP_MPO_AudioImporter;
import com.musicai.studio.audio.OMP_MPO_AudioProcessor;
import com.musicai.studio.model.*;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

public final class OMP_MPO_AnalysisController extends OMP_MPO_ContextAwareController {

    @FXML private Label OMP_MPO_fileNameLabel;
    @FXML private Label OMP_MPO_fileMetadataLabel;
    @FXML private Label OMP_MPO_analysisStageLabel;
    @FXML private ProgressBar OMP_MPO_analysisProgressBar;
    @FXML private Button OMP_MPO_btnAnalyze;
    @FXML private Button OMP_MPO_btnCancelAnalysis;
    @FXML private Slider OMP_MPO_seekSlider;
    @FXML private Slider OMP_MPO_volumeSlider;
    @FXML private Label OMP_MPO_timeDisplayLabel;
    @FXML private ComboBox<Double> OMP_MPO_speedCombo;
    @FXML private ToggleButton OMP_MPO_btnLoop;
    @FXML private Label OMP_MPO_keyResultLabel;
    @FXML private ComboBox<String> OMP_MPO_keyOverrideCombo;
    @FXML private Label OMP_MPO_bpmResultLabel;
    @FXML private Spinner<Integer> OMP_MPO_bpmSpinner;
    @FXML private Label OMP_MPO_notesCountLabel;
    @FXML private Label OMP_MPO_chordsCountLabel;
    @FXML private Label OMP_MPO_engineUsedLabel;
    @FXML private Canvas OMP_MPO_waveformCanvas;
    @FXML private Canvas OMP_MPO_spectrumCanvas;
    @FXML private Canvas OMP_MPO_spectrogramCanvas;
    @FXML private TableView<OMP_MPO_MusicalNote> OMP_MPO_notesTable;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteName;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteOctave;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteFreq;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteStart;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteEnd;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteDur;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteInt;
    @FXML private TableColumn<OMP_MPO_MusicalNote, String> OMP_MPO_colNoteConf;
    @FXML private TableView<OMP_MPO_ChordEvent> OMP_MPO_chordsTable;
    @FXML private TableColumn<OMP_MPO_ChordEvent, String> OMP_MPO_colChordName;
    @FXML private TableColumn<OMP_MPO_ChordEvent, String> OMP_MPO_colChordNotes;
    @FXML private TableColumn<OMP_MPO_ChordEvent, String> OMP_MPO_colChordTime;
    @FXML private TableColumn<OMP_MPO_ChordEvent, String> OMP_MPO_colChordConf;

    private final AtomicBoolean OMP_MPO_cancelled = new AtomicBoolean();
    private Future<?> OMP_MPO_currentTask;
    private boolean OMP_MPO_updatingSeek;
    private double OMP_MPO_loopStart;
    private double OMP_MPO_loopEnd;

    @Override
    public void OMP_MPO_setContext(OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_configurePlayback();
        if (OMP_MPO_context.OMP_MPO_getImportedAudio() != null) {
            OMP_MPO_showImportedAudio(OMP_MPO_context.OMP_MPO_getImportedAudio());
        } else if (OMP_MPO_context.OMP_MPO_getCurrentProject() != null
                && OMP_MPO_context.OMP_MPO_getCurrentProject().OMP_MPO_getAudioFilePath() != null) {
            OMP_MPO_importAudio(Path.of(OMP_MPO_context.OMP_MPO_getCurrentProject().OMP_MPO_getAudioFilePath()));
        }
        OMP_MPO_showAnalysisResult(OMP_MPO_context.OMP_MPO_getCurrentAnalysis());
    }

    @Override
    public void OMP_MPO_onViewHidden() {
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setPositionListener(null);
    }

    @FXML
    public void initialize() {
        OMP_MPO_configureTables();
        OMP_MPO_speedCombo.getItems().setAll(0.5, 0.75, 1.0, 1.25, 1.5, 2.0);
        OMP_MPO_speedCombo.setValue(1.0);
        OMP_MPO_keyOverrideCombo.getItems().setAll(
                "C Mayor", "C Menor", "C# Mayor", "C# Menor", "D Mayor", "D Menor",
                "D# Mayor", "D# Menor", "E Mayor", "E Menor", "F Mayor", "F Menor",
                "F# Mayor", "F# Menor", "G Mayor", "G Menor", "G# Mayor", "G# Menor",
                "A Mayor", "A Menor", "A# Mayor", "A# Menor", "B Mayor", "B Menor");
        OMP_MPO_bpmSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(40, 240, 120));
        OMP_MPO_waveformCanvas.widthProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> OMP_MPO_drawWaveform());
        OMP_MPO_waveformCanvas.heightProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> OMP_MPO_drawWaveform());
    }

    private void OMP_MPO_configureTables() {
        OMP_MPO_colNoteName.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(OMP_MPO_value.getValue().OMP_MPO_getNoteName()));
        OMP_MPO_colNoteOctave.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(Integer.toString(OMP_MPO_value.getValue().OMP_MPO_getOctave())));
        OMP_MPO_colNoteFreq.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.2f", OMP_MPO_value.getValue().OMP_MPO_getFrequencyHz()));
        OMP_MPO_colNoteStart.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.3f", OMP_MPO_value.getValue().OMP_MPO_getStartSeconds()));
        OMP_MPO_colNoteEnd.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.3f", OMP_MPO_value.getValue().OMP_MPO_getEndSeconds()));
        OMP_MPO_colNoteDur.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.3f", OMP_MPO_value.getValue().OMP_MPO_getDurationSeconds()));
        OMP_MPO_colNoteInt.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.2f", OMP_MPO_value.getValue().OMP_MPO_getIntensity()));
        OMP_MPO_colNoteConf.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.2f", OMP_MPO_value.getValue().OMP_MPO_getConfidence()));
        OMP_MPO_colChordName.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(OMP_MPO_value.getValue().OMP_MPO_getDisplayName()));
        OMP_MPO_colChordNotes.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(String.join(", ", OMP_MPO_value.getValue().OMP_MPO_getNotes())));
        OMP_MPO_colChordTime.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(
                String.format("%.2f–%.2f", OMP_MPO_value.getValue().OMP_MPO_getStartSeconds(), OMP_MPO_value.getValue().OMP_MPO_getEndSeconds())));
        OMP_MPO_colChordConf.setCellValueFactory(OMP_MPO_value -> OMP_MPO_text("%.2f", OMP_MPO_value.getValue().OMP_MPO_getConfidence()));
    }

    private SimpleStringProperty OMP_MPO_text(String OMP_MPO_format, double OMP_MPO_value) {
        return new SimpleStringProperty(String.format(OMP_MPO_format, OMP_MPO_value));
    }

    private void OMP_MPO_configurePlayback() {
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setPositionListener(OMP_MPO_seconds -> Platform.runLater(() -> OMP_MPO_updatePosition(OMP_MPO_seconds)));
        OMP_MPO_volumeSlider.valueProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) ->
                OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setVolume(OMP_MPO_newValue.doubleValue()));
        OMP_MPO_speedCombo.valueProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            if (OMP_MPO_newValue != null) {
                OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setSpeed(OMP_MPO_newValue);
            }
        });
        OMP_MPO_seekSlider.valueProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            if (!OMP_MPO_updatingSeek && OMP_MPO_context.OMP_MPO_getImportedAudio() != null) {
                OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_seek(OMP_MPO_newValue.doubleValue());
            }
        });
        OMP_MPO_btnLoop.selectedProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_enabled) ->
                OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setLoopEnabled(OMP_MPO_enabled));
    }

    public void OMP_MPO_importAudio(Path OMP_MPO_path) {
        if (OMP_MPO_currentTask != null && !OMP_MPO_currentTask.isDone()) {
            OMP_MPO_showMessage(Alert.AlertType.WARNING, "Análisis ocupado", "Espera o cancela la tarea actual antes de importar otro archivo.");
            return;
        }
        OMP_MPO_btnAnalyze.setDisable(true);
        OMP_MPO_analysisStageLabel.setText("Importando audio local...");
        OMP_MPO_analysisProgressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        OMP_MPO_currentTask = OMP_MPO_context.OMP_MPO_getAnalysisExecutor().submit(() -> {
            try {
                OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_imported =
                        OMP_MPO_context.OMP_MPO_getAudioImporter().OMP_MPO_importAudio(OMP_MPO_path, OMP_MPO_context.OMP_MPO_getSampleRate(), OMP_MPO_context.OMP_MPO_isNormalizeAudio());
                OMP_MPO_context.OMP_MPO_setImportedAudio(OMP_MPO_imported);
                Platform.runLater(() -> {
                    OMP_MPO_showImportedAudio(OMP_MPO_imported);
                    OMP_MPO_showAnalysisResult(OMP_MPO_context.OMP_MPO_getCurrentAnalysis());
                    OMP_MPO_analysisStageLabel.setText("Audio listo para analizar.");
                    OMP_MPO_analysisProgressBar.setProgress(0);
                    OMP_MPO_btnAnalyze.setDisable(false);
                });
            } catch (RuntimeException OMP_MPO_exception) {
                Platform.runLater(() -> {
                    OMP_MPO_analysisStageLabel.setText("Falló la importación.");
                    OMP_MPO_analysisProgressBar.setProgress(0);
                    OMP_MPO_btnAnalyze.setDisable(false);
                    OMP_MPO_showMessage(Alert.AlertType.ERROR, "Error de importación", OMP_MPO_exception.getMessage());
                });
            }
        });
    }

    @FXML
    public void OMP_MPO_onAnalyzeAudio() {
        OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_imported = OMP_MPO_context.OMP_MPO_getImportedAudio();
        if (OMP_MPO_imported == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Análisis", "Importa un archivo de audio antes de analizar.");
            return;
        }
        if (OMP_MPO_currentTask != null && !OMP_MPO_currentTask.isDone()) {
            return;
        }
        OMP_MPO_cancelled.set(false);
        OMP_MPO_btnAnalyze.setDisable(true);
        OMP_MPO_btnCancelAnalysis.setDisable(false);
        OMP_MPO_analysisStageLabel.setText("Preparando análisis DSP + modelo local...");
        OMP_MPO_analysisProgressBar.setProgress(0);
        OMP_MPO_currentTask = OMP_MPO_context.OMP_MPO_getAnalysisExecutor().submit(() -> OMP_MPO_runAnalysis(OMP_MPO_imported));
    }

    private void OMP_MPO_runAnalysis(OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_imported) {
        try {
            OMP_MPO_AudioProcessor OMP_MPO_processor = new OMP_MPO_AudioProcessor();
            OMP_MPO_AudioProcessor.OMP_MPO_SpectralAnalysis OMP_MPO_spectral = OMP_MPO_processor.OMP_MPO_computeSpectralFeatures(
                    OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getMonoSamples(), OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getSampleRate(), 4096, 1024);
            OMP_MPO_FrequencyAnalyzer OMP_MPO_frequencyAnalyzer = new OMP_MPO_FrequencyAnalyzer();
            OMP_MPO_PolyphonicAnalyzer OMP_MPO_polyphonicAnalyzer = new OMP_MPO_PolyphonicAnalyzer(
                    OMP_MPO_context.OMP_MPO_getBasicPitchEngine(), OMP_MPO_frequencyAnalyzer);
            OMP_MPO_PolyphonicAnalyzer.OMP_MPO_PolyphonicResult OMP_MPO_noteResult = OMP_MPO_polyphonicAnalyzer.OMP_MPO_analyze(
                    OMP_MPO_imported.OMP_MPO_buffer(), OMP_MPO_context.OMP_MPO_getConfidenceThreshold(), "main", OMP_MPO_cancelled,
                    OMP_MPO_progress -> Platform.runLater(() -> OMP_MPO_analysisProgressBar.setProgress(OMP_MPO_progress * 0.75)));
            if (OMP_MPO_cancelled.get()) {
                OMP_MPO_finishCancelled();
                return;
            }

            OMP_MPO_AnalysisResult OMP_MPO_result = new OMP_MPO_AnalysisResult();
            OMP_MPO_result.OMP_MPO_setAudioMetadata(OMP_MPO_imported.OMP_MPO_metadata());
            OMP_MPO_result.OMP_MPO_setNotes(OMP_MPO_noteResult.OMP_MPO_notes());
            OMP_MPO_result.OMP_MPO_setAnalysisEngine(OMP_MPO_noteResult.OMP_MPO_engineName());
            OMP_MPO_result.OMP_MPO_setPeakFrequencies(OMP_MPO_frequencyAnalyzer.OMP_MPO_extractDominantFrequencies(OMP_MPO_imported.OMP_MPO_buffer(), 12));
            OMP_MPO_result.OMP_MPO_setSpectrogramFrames(OMP_MPO_spectral.OMP_MPO_spectrogramDbFrames());
            OMP_MPO_result.OMP_MPO_setSpectrogramHopSeconds(OMP_MPO_spectral.OMP_MPO_hopSeconds());
            OMP_MPO_result.OMP_MPO_setKeySignature(new OMP_MPO_KeyDetectionService().OMP_MPO_detectKey(OMP_MPO_noteResult.OMP_MPO_notes(), OMP_MPO_spectral.OMP_MPO_chromagramFrames()));
            OMP_MPO_TempoDetectionService.OMP_MPO_TempoEstimate OMP_MPO_tempo = new OMP_MPO_TempoDetectionService().OMP_MPO_detectTempo(
                    OMP_MPO_spectral.OMP_MPO_spectralFlux(), OMP_MPO_spectral.OMP_MPO_hopSeconds(), OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getDurationSeconds());
            OMP_MPO_result.OMP_MPO_setBpm(OMP_MPO_tempo.OMP_MPO_bpm());
            OMP_MPO_result.OMP_MPO_setBpmConfidence(OMP_MPO_tempo.OMP_MPO_confidence());
            OMP_MPO_result.OMP_MPO_setBeatTimesSeconds(OMP_MPO_tempo.OMP_MPO_beatTimesSeconds());
            OMP_MPO_result.OMP_MPO_setChords(new OMP_MPO_ChordDetectionService().OMP_MPO_detectChords(
                    OMP_MPO_noteResult.OMP_MPO_notes(), OMP_MPO_spectral.OMP_MPO_chromagramFrames(), OMP_MPO_spectral.OMP_MPO_hopSeconds(),
                    OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getDurationSeconds()));

            if (OMP_MPO_cancelled.get()) {
                OMP_MPO_finishCancelled();
                return;
            }
            OMP_MPO_Project OMP_MPO_project = OMP_MPO_context.OMP_MPO_getCurrentProject();
            if (OMP_MPO_project == null) {
                OMP_MPO_project = new OMP_MPO_Project(OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getFileName(), OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getFilePath());
                OMP_MPO_context.OMP_MPO_setCurrentProject(OMP_MPO_project);
            }
            OMP_MPO_project.OMP_MPO_setAudioFilePath(OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getFilePath());
            OMP_MPO_project.OMP_MPO_setAnalysisResult(OMP_MPO_result);
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_project);
            Platform.runLater(() -> {
                OMP_MPO_showAnalysisResult(OMP_MPO_result);
                OMP_MPO_analysisProgressBar.setProgress(1);
                OMP_MPO_analysisStageLabel.setText("Análisis finalizado. Verifica los resultados antes de exportar.");
                OMP_MPO_btnAnalyze.setDisable(false);
                OMP_MPO_btnCancelAnalysis.setDisable(true);
            });
        } catch (RuntimeException OMP_MPO_exception) {
            Platform.runLater(() -> {
                OMP_MPO_analysisStageLabel.setText("El análisis falló.");
                OMP_MPO_analysisProgressBar.setProgress(0);
                OMP_MPO_btnAnalyze.setDisable(false);
                OMP_MPO_btnCancelAnalysis.setDisable(true);
                OMP_MPO_showMessage(Alert.AlertType.ERROR, "Error de análisis", OMP_MPO_exception.getMessage());
            });
        }
    }

    @FXML
    public void OMP_MPO_onCancelAnalysis() {
        OMP_MPO_cancelled.set(true);
        OMP_MPO_analysisStageLabel.setText("Cancelando análisis...");
        OMP_MPO_btnCancelAnalysis.setDisable(true);
    }

    @FXML public void OMP_MPO_onPlay() { OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_play(); }
    @FXML public void OMP_MPO_onPause() { OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_pause(); }
    @FXML public void OMP_MPO_onStop() { OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_stop(); }
    @FXML public void OMP_MPO_onRewind() { OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_skip(-5); }
    @FXML public void OMP_MPO_onForward() { OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_skip(5); }

    @FXML
    public void OMP_MPO_onToggleLoop() {
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setLoopEnabled(OMP_MPO_btnLoop.isSelected());
    }

    @FXML
    public void OMP_MPO_onMarkLoopStart() {
        OMP_MPO_loopStart = OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getPositionSeconds();
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setLoopRange(OMP_MPO_loopStart, Math.max(OMP_MPO_loopStart + 0.1, OMP_MPO_loopEnd));
        OMP_MPO_analysisStageLabel.setText(String.format("Inicio de bucle: %.2f s", OMP_MPO_loopStart));
    }

    @FXML
    public void OMP_MPO_onMarkLoopEnd() {
        OMP_MPO_loopEnd = OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getPositionSeconds();
        if (OMP_MPO_loopEnd <= OMP_MPO_loopStart) {
            OMP_MPO_showMessage(Alert.AlertType.WARNING, "Bucle A/B", "El punto B debe estar después del punto A.");
            return;
        }
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_setLoopRange(OMP_MPO_loopStart, OMP_MPO_loopEnd);
        OMP_MPO_analysisStageLabel.setText(String.format("Bucle A/B: %.2f–%.2f s", OMP_MPO_loopStart, OMP_MPO_loopEnd));
    }

    @FXML
    public void OMP_MPO_onSeparateStems() {
        OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Separación de pistas no disponible",
                "El archivo HTDemucs puede registrarse localmente, pero todavía no existe un motor de inferencia de separación integrado. No se generaron pistas.");
    }

    @FXML
    public void OMP_MPO_onAddNote() {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Agregar nota", "Primero ejecuta el análisis.");
            return;
        }
        TextInputDialog OMP_MPO_dialog = new TextInputDialog("C4,0,0.5");
        OMP_MPO_dialog.setTitle("Agregar nota");
        OMP_MPO_dialog.setHeaderText("Nota y tiempo en segundos");
        OMP_MPO_dialog.setContentText("Formato: nombre de nota, inicio, duración");
        OMP_MPO_dialog.showAndWait().ifPresent(OMP_MPO_value -> {
            try {
                String[] OMP_MPO_parts = OMP_MPO_value.split(",");
                if (OMP_MPO_parts.length != 3) throw new IllegalArgumentException("Usa el formato nota,inicio,duración.");
                int OMP_MPO_midi = OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi(OMP_MPO_parts[0].trim());
                double OMP_MPO_start = Double.parseDouble(OMP_MPO_parts[1].trim());
                double OMP_MPO_duration = Double.parseDouble(OMP_MPO_parts[2].trim());
                if (OMP_MPO_start < 0 || OMP_MPO_duration <= 0) throw new IllegalArgumentException("El tiempo y la duración deben ser positivos.");
                OMP_MPO_context.OMP_MPO_recordNoteEdit();
                OMP_MPO_result.OMP_MPO_getNotes().add(new OMP_MPO_MusicalNote(OMP_MPO_midi, OMP_MPO_start, OMP_MPO_start + OMP_MPO_duration, 0.8, 1.0, "main"));
                OMP_MPO_result.OMP_MPO_getNotes().sort(java.util.Comparator.comparingDouble(OMP_MPO_MusicalNote::OMP_MPO_getStartSeconds));
                OMP_MPO_persistEdits();
                OMP_MPO_showAnalysisResult(OMP_MPO_result);
            } catch (IllegalArgumentException OMP_MPO_exception) {
                OMP_MPO_showMessage(Alert.AlertType.WARNING, "Nota no válida", OMP_MPO_exception.getMessage());
            }
        });
    }

    @FXML
    public void OMP_MPO_onEditSelectedNote() {
        OMP_MPO_MusicalNote OMP_MPO_note = OMP_MPO_notesTable.getSelectionModel().getSelectedItem();
        if (OMP_MPO_note == null) return;
        TextInputDialog OMP_MPO_dialog = new TextInputDialog(OMP_MPO_note.OMP_MPO_getFullName());
        OMP_MPO_dialog.setTitle("Editar nota");
        OMP_MPO_dialog.setHeaderText("Cambiar altura; el tiempo se conserva");
        OMP_MPO_dialog.setContentText("Nota (por ejemplo C#4):");
        OMP_MPO_dialog.showAndWait().ifPresent(OMP_MPO_value -> {
            try {
                OMP_MPO_context.OMP_MPO_recordNoteEdit();
                OMP_MPO_note.OMP_MPO_setMidiNumber(OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi(OMP_MPO_value.trim()));
                OMP_MPO_persistEdits();
                OMP_MPO_showAnalysisResult(OMP_MPO_context.OMP_MPO_getCurrentAnalysis());
            } catch (IllegalArgumentException OMP_MPO_exception) {
                OMP_MPO_showMessage(Alert.AlertType.WARNING, "Nota no válida", OMP_MPO_exception.getMessage());
            }
        });
    }

    @FXML
    public void OMP_MPO_onDeleteSelectedNote() {
        OMP_MPO_MusicalNote OMP_MPO_selected = OMP_MPO_notesTable.getSelectionModel().getSelectedItem();
        if (OMP_MPO_selected == null || OMP_MPO_context.OMP_MPO_getCurrentAnalysis() == null) return;
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().remove(OMP_MPO_selected);
        OMP_MPO_persistEdits();
        OMP_MPO_showAnalysisResult(OMP_MPO_context.OMP_MPO_getCurrentAnalysis());
    }

    @FXML
    public void OMP_MPO_onEditSelectedChord() {
        OMP_MPO_ChordEvent OMP_MPO_selected = OMP_MPO_chordsTable.getSelectionModel().getSelectedItem();
        if (OMP_MPO_selected == null) return;
        ChoiceDialog<OMP_MPO_ChordEvent.OMP_MPO_ChordQuality> OMP_MPO_dialog = new ChoiceDialog<>(
                OMP_MPO_selected.OMP_MPO_getQuality(), List.of(OMP_MPO_ChordEvent.OMP_MPO_ChordQuality.values()));
        OMP_MPO_dialog.setTitle("Cambiar acorde");
        OMP_MPO_dialog.setHeaderText("Selecciona la calidad del acorde " + OMP_MPO_selected.OMP_MPO_getRoot());
        OMP_MPO_dialog.setContentText("Calidad:");
        OMP_MPO_dialog.showAndWait().ifPresent(OMP_MPO_selected::OMP_MPO_setQuality);
        OMP_MPO_chordsTable.refresh();
    }

    private void OMP_MPO_persistEdits() {
        if (OMP_MPO_context.OMP_MPO_getCurrentProject() != null) {
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_context.OMP_MPO_getCurrentProject());
        }
    }

    private void OMP_MPO_showImportedAudio(OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_imported) {
        OMP_MPO_fileNameLabel.setText(OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getFileName());
        OMP_MPO_fileMetadataLabel.setText(String.format("%s · %s · %d Hz · %d canales · %s",
                OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getFormat(), OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getFormattedDuration(),
                OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getSampleRate(), OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getChannels(),
                OMP_MPO_imported.OMP_MPO_metadata().OMP_MPO_getSha256()));
        OMP_MPO_drawWaveform();
    }

    private void OMP_MPO_showAnalysisResult(OMP_MPO_AnalysisResult OMP_MPO_result) {
        if (OMP_MPO_result == null) {
            OMP_MPO_notesTable.getItems().clear();
            OMP_MPO_chordsTable.getItems().clear();
            return;
        }
        OMP_MPO_notesTable.getItems().setAll(OMP_MPO_result.OMP_MPO_getNotes());
        OMP_MPO_chordsTable.getItems().setAll(OMP_MPO_result.OMP_MPO_getChords());
        OMP_MPO_notesCountLabel.setText(Integer.toString(OMP_MPO_result.OMP_MPO_getNotes().size()));
        OMP_MPO_chordsCountLabel.setText(Integer.toString(OMP_MPO_result.OMP_MPO_getChords().size()));
        OMP_MPO_engineUsedLabel.setText(OMP_MPO_result.OMP_MPO_getAnalysisEngine() == null ? "—" : OMP_MPO_result.OMP_MPO_getAnalysisEngine());
        if (OMP_MPO_result.OMP_MPO_getKeySignature() != null) {
            OMP_MPO_keyResultLabel.setText(OMP_MPO_result.OMP_MPO_getKeySignature().OMP_MPO_getDisplayName());
        }
        OMP_MPO_bpmResultLabel.setText(String.format("%.1f", OMP_MPO_result.OMP_MPO_getBpm()));
        OMP_MPO_bpmSpinner.getValueFactory().setValue((int) Math.round(OMP_MPO_result.OMP_MPO_getBpm()));
        OMP_MPO_drawSpectrum(OMP_MPO_result.OMP_MPO_getPeakFrequencies());
        OMP_MPO_drawSpectrogram(OMP_MPO_result.OMP_MPO_getSpectrogramFrames());
    }

    private void OMP_MPO_updatePosition(double OMP_MPO_seconds) {
        OMP_MPO_updatingSeek = true;
        OMP_MPO_seekSlider.setMax(Math.max(0.1, OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getDurationSeconds()));
        OMP_MPO_seekSlider.setValue(OMP_MPO_seconds);
        OMP_MPO_updatingSeek = false;
        OMP_MPO_timeDisplayLabel.setText(OMP_MPO_formatTime(OMP_MPO_seconds) + " / " + OMP_MPO_formatTime(OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getDurationSeconds()));
    }

    private String OMP_MPO_formatTime(double OMP_MPO_seconds) {
        int OMP_MPO_total = Math.max(0, (int) OMP_MPO_seconds);
        return String.format("%02d:%02d", OMP_MPO_total / 60, OMP_MPO_total % 60);
    }

    private void OMP_MPO_drawWaveform() {
        GraphicsContext OMP_MPO_gc = OMP_MPO_waveformCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_waveformCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_waveformCanvas.getHeight();
        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        OMP_MPO_AudioImporter.OMP_MPO_ImportedAudio OMP_MPO_imported = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getImportedAudio();
        if (OMP_MPO_imported == null) {
            OMP_MPO_gc.setFill(Color.web("#555555"));
            OMP_MPO_gc.fillText("Importa audio para ver la forma de onda", 20, OMP_MPO_height / 2);
            return;
        }
        float[] OMP_MPO_samples = OMP_MPO_imported.OMP_MPO_buffer().OMP_MPO_getMonoSamples();
        int OMP_MPO_columns = Math.max(1, (int) OMP_MPO_width);
        double OMP_MPO_center = OMP_MPO_height / 2;
        OMP_MPO_gc.setStroke(Color.BLACK);
        for (int OMP_MPO_x = 0; OMP_MPO_x < OMP_MPO_columns; OMP_MPO_x++) {
            int OMP_MPO_start = (int) ((long) OMP_MPO_x * OMP_MPO_samples.length / OMP_MPO_columns);
            int OMP_MPO_end = Math.max(OMP_MPO_start + 1, (int) ((long) (OMP_MPO_x + 1) * OMP_MPO_samples.length / OMP_MPO_columns));
            OMP_MPO_end = Math.min(OMP_MPO_end, OMP_MPO_samples.length);
            float OMP_MPO_peak = 0;
            for (int OMP_MPO_i = OMP_MPO_start; OMP_MPO_i < OMP_MPO_end; OMP_MPO_i++) OMP_MPO_peak = Math.max(OMP_MPO_peak, Math.abs(OMP_MPO_samples[OMP_MPO_i]));
            OMP_MPO_gc.strokeLine(OMP_MPO_x, OMP_MPO_center - OMP_MPO_peak * OMP_MPO_center * 0.9, OMP_MPO_x, OMP_MPO_center + OMP_MPO_peak * OMP_MPO_center * 0.9);
        }
    }

    private void OMP_MPO_drawSpectrum(double[] OMP_MPO_peaks) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_spectrumCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_spectrumCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_spectrumCanvas.getHeight();
        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        if (OMP_MPO_peaks == null || OMP_MPO_peaks.length == 0) return;
        OMP_MPO_gc.setStroke(Color.BLACK);
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_peaks.length; OMP_MPO_i++) {
            double OMP_MPO_x = 18 + OMP_MPO_i * (OMP_MPO_width - 36) / Math.max(1, OMP_MPO_peaks.length - 1);
            double OMP_MPO_y = OMP_MPO_height - 24 - (Math.min(1.0, OMP_MPO_peaks[OMP_MPO_i] / 2000.0) * (OMP_MPO_height - 50));
            OMP_MPO_gc.strokeLine(OMP_MPO_x, OMP_MPO_height - 24, OMP_MPO_x, OMP_MPO_y);
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillText(String.format("%.0f", OMP_MPO_peaks[OMP_MPO_i]), OMP_MPO_x + 2, OMP_MPO_y - 3);
        }
    }

    private void OMP_MPO_drawSpectrogram(float[][] OMP_MPO_frames) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_spectrogramCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_spectrogramCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_spectrogramCanvas.getHeight();
        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        if (OMP_MPO_frames == null || OMP_MPO_frames.length == 0) {
            OMP_MPO_gc.setFill(Color.web("#555555"));
            OMP_MPO_gc.fillText("Ejecuta un análisis para generar el espectrograma.", 20, OMP_MPO_height / 2);
            return;
        }
        int OMP_MPO_step = Math.max(1, OMP_MPO_frames.length / Math.max(1, (int) OMP_MPO_width));
        for (int OMP_MPO_x = 0; OMP_MPO_x < OMP_MPO_width; OMP_MPO_x++) {
            int OMP_MPO_frame = Math.min(OMP_MPO_frames.length - 1, OMP_MPO_x * OMP_MPO_step);
            float[] OMP_MPO_bins = OMP_MPO_frames[OMP_MPO_frame];
            for (int OMP_MPO_y = 0; OMP_MPO_y < OMP_MPO_height; OMP_MPO_y++) {
                int OMP_MPO_bin = Math.min(OMP_MPO_bins.length - 1, (int) ((1.0 - OMP_MPO_y / OMP_MPO_height) * OMP_MPO_bins.length));
                double OMP_MPO_intensity = Math.max(0.0, Math.min(1.0, (OMP_MPO_bins[OMP_MPO_bin] + 90.0) / 90.0));
                double OMP_MPO_shade = 1.0 - OMP_MPO_intensity * 0.9;
                OMP_MPO_gc.setFill(Color.gray(OMP_MPO_shade));
                OMP_MPO_gc.fillRect(OMP_MPO_x, OMP_MPO_y, 1, 1);
            }
        }
    }

    private void OMP_MPO_finishCancelled() {
        Platform.runLater(() -> {
            OMP_MPO_analysisStageLabel.setText("Análisis cancelado.");
            OMP_MPO_analysisProgressBar.setProgress(0);
            OMP_MPO_btnAnalyze.setDisable(false);
            OMP_MPO_btnCancelAnalysis.setDisable(true);
        });
    }
}
