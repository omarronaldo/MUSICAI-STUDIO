package com.musicai.studio.controller;

import com.musicai.studio.instruments.OMP_MPO_GuitarFingeringService;
import com.musicai.studio.instruments.OMP_MPO_GuitarChordDiagramService;
import com.musicai.studio.model.OMP_MPO_AnalysisResult;
import com.musicai.studio.model.OMP_MPO_ChordEvent;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public final class OMP_MPO_GuitarController extends OMP_MPO_ContextAwareController {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_GuitarController.class);
    private static final int[] OMP_MPO_STANDARD_TUNING_MIDI = {64, 59, 55, 50, 45, 40};
    private static final String[] OMP_MPO_STANDARD_TUNING_NAMES = {
            "E4 (Mi)", "B3 (Si)", "G3 (Sol)", "D3 (Re)", "A2 (La)", "E2 (Mi)"
    };
    private static final int OMP_MPO_MAX_FRET = 17;
    private static final double OMP_MPO_TABLATURE_PIXELS_PER_SECOND = 75;
    private static final double OMP_MPO_TABLATURE_LEAD_IN_SECONDS = 2;

    private record OMP_MPO_TabNote(double OMP_MPO_start, double OMP_MPO_end, int OMP_MPO_string, int OMP_MPO_fret) {
    }

    @FXML private Spinner<Integer> OMP_MPO_capoSpinner;
    @FXML private Canvas OMP_MPO_chordDiagramCanvas;
    @FXML private Label OMP_MPO_chordDiagramTitle;
    @FXML private Label OMP_MPO_chordDiagramHint;
    @FXML private Canvas OMP_MPO_fretboardCanvas;
    @FXML private Canvas OMP_MPO_tablatureCanvas;
    @FXML private ScrollPane OMP_MPO_tablatureScrollPane;
    @FXML private ListView<String> OMP_MPO_chordPositionsList;
    @FXML private Label OMP_MPO_guitarChordLabel;
    @FXML private Label OMP_MPO_guitarPositionLabel;

    private final OMP_MPO_GuitarFingeringService OMP_MPO_fingeringService = new OMP_MPO_GuitarFingeringService();
    private final OMP_MPO_GuitarChordDiagramService OMP_MPO_chordDiagramService = new OMP_MPO_GuitarChordDiagramService();
    private final AtomicLong OMP_MPO_calculationGeneration = new AtomicLong();
    private List<OMP_MPO_ChordEvent> OMP_MPO_chords = List.of();
    private List<List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition>> OMP_MPO_fingerings = List.of();
    private List<OMP_MPO_TabNote> OMP_MPO_tablatureNotes = List.of();
    private boolean OMP_MPO_selectingPlaybackChord;
    private int OMP_MPO_displayedChordIndex = -1;
    private double OMP_MPO_lastRenderedPosition = -1;

    private final AnimationTimer OMP_MPO_playbackTimer = new AnimationTimer()
           {
        private long OMP_MPO_lastRender;

        @Override
        public void handle(long OMP_MPO_now) {
            if (OMP_MPO_context == null || OMP_MPO_now - OMP_MPO_lastRender < 100_000_000L) return;
            OMP_MPO_lastRender = OMP_MPO_now;
            double OMP_MPO_position = OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getPositionSeconds();
            int OMP_MPO_activeIndex = OMP_MPO_findActiveChord(OMP_MPO_position);
            if (OMP_MPO_activeIndex != OMP_MPO_displayedChordIndex || Math.abs(OMP_MPO_position - OMP_MPO_lastRenderedPosition) >= 0.1) {
                OMP_MPO_lastRenderedPosition = OMP_MPO_position;
                OMP_MPO_updateAt(OMP_MPO_position);
            }
        }
    };

    @FXML
    public void initialize() {
        OMP_MPO_capoSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 12, 0));
        OMP_MPO_capoSpinner.setEditable(true);
        OMP_MPO_capoSpinner.valueProperty().addListener((OMP_MPO_observable, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            if (OMP_MPO_newValue != null) {
                OMP_MPO_refreshChords();
                OMP_MPO_drawAt(OMP_MPO_currentPosition());
            }
        });
        OMP_MPO_capoSpinner.getEditor().focusedProperty().addListener((OMP_MPO_observable, OMP_MPO_wasFocused, OMP_MPO_isFocused) -> {
            if (!OMP_MPO_isFocused) OMP_MPO_commitCapoValue();
        });
        OMP_MPO_chordPositionsList.getSelectionModel().selectedIndexProperty().addListener((OMP_MPO_observable, OMP_MPO_oldIndex, OMP_MPO_newIndex) -> {
            int OMP_MPO_index = OMP_MPO_newIndex.intValue();
            if (!OMP_MPO_selectingPlaybackChord && OMP_MPO_index >= 0 && OMP_MPO_index < OMP_MPO_chords.size()) {
                OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_seek(OMP_MPO_chords.get(OMP_MPO_index).OMP_MPO_getStartSeconds());
            }
        });
    }

    @Override
    public void OMP_MPO_setContext(com.musicai.studio.application.OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_refreshChords();
        OMP_MPO_drawAt(OMP_MPO_currentPosition());
        OMP_MPO_playbackTimer.start();
    }

    @Override
    public void OMP_MPO_onViewHidden() {
        OMP_MPO_playbackTimer.stop();
        OMP_MPO_calculationGeneration.incrementAndGet();
    }

    @FXML
    public void OMP_MPO_onPlaySynchronized() {
        if (OMP_MPO_context.OMP_MPO_getImportedAudio() == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Reproducción", "Importa audio desde Análisis Musical primero.");
            return;
        }
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_play();
    }

    @FXML
    public void OMP_MPO_onStop() {
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_stop();
    }

    private void OMP_MPO_commitCapoValue() {
        try {
            int OMP_MPO_value = Integer.parseInt(OMP_MPO_capoSpinner.getEditor().getText().trim());
            OMP_MPO_capoSpinner.getValueFactory().setValue(Math.max(0, Math.min(12, OMP_MPO_value)));
        } catch (NumberFormatException OMP_MPO_exception) {
            OMP_MPO_capoSpinner.getEditor().setText(Integer.toString(OMP_MPO_capoSpinner.getValue()));
        }
    }

    private double OMP_MPO_currentPosition() {
        return OMP_MPO_context == null ? 0 : OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getPositionSeconds();
    }

    private void OMP_MPO_refreshChords() {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        OMP_MPO_chords = OMP_MPO_result == null ? List.of() : OMP_MPO_result.OMP_MPO_getChords();
        int OMP_MPO_capo = OMP_MPO_capoSpinner.getValue();
        int OMP_MPO_maxFret = Math.min(OMP_MPO_MAX_FRET, OMP_MPO_capo + 5);
        long OMP_MPO_generation = OMP_MPO_calculationGeneration.incrementAndGet();
        OMP_MPO_fingerings = java.util.Collections.nCopies(OMP_MPO_chords.size(), List.of());
        OMP_MPO_tablatureNotes = List.of();
        OMP_MPO_displayedChordIndex = -1;
        OMP_MPO_chordPositionsList.getItems().clear();
        for (OMP_MPO_ChordEvent OMP_MPO_chord : OMP_MPO_chords) {
            OMP_MPO_chordPositionsList.getItems().add(String.format("%s (forma %s) · %.2f s · calculando...",
                    OMP_MPO_chord.OMP_MPO_getDisplayName(), OMP_MPO_shapeName(OMP_MPO_chord, OMP_MPO_capo), OMP_MPO_chord.OMP_MPO_getStartSeconds()));
        }

        List<OMP_MPO_MusicalNote> OMP_MPO_notes = OMP_MPO_result == null ? List.of() : List.copyOf(OMP_MPO_result.OMP_MPO_getNotes());
        if (OMP_MPO_chords.isEmpty() && OMP_MPO_notes.isEmpty()) return;
        List<OMP_MPO_ChordEvent> OMP_MPO_chordSnapshot = OMP_MPO_chords;
        OMP_MPO_context.OMP_MPO_getAnalysisExecutor().execute(() -> OMP_MPO_calculatePositions(
                OMP_MPO_result, OMP_MPO_chordSnapshot, OMP_MPO_notes, OMP_MPO_capo, OMP_MPO_maxFret, OMP_MPO_generation));
    }

    private void OMP_MPO_calculatePositions(
            OMP_MPO_AnalysisResult OMP_MPO_result, List<OMP_MPO_ChordEvent> OMP_MPO_chordSnapshot,
            List<OMP_MPO_MusicalNote> OMP_MPO_notes, int OMP_MPO_capo, int OMP_MPO_maxFret, long OMP_MPO_generation) {
        try {
            Map<List<String>, List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition>> OMP_MPO_cache = new HashMap<>();
            List<List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition>> OMP_MPO_calculated = new ArrayList<>(OMP_MPO_chordSnapshot.size());
            for (OMP_MPO_ChordEvent OMP_MPO_chord : OMP_MPO_chordSnapshot) {
                List<String> OMP_MPO_key = List.copyOf(OMP_MPO_chord.OMP_MPO_getNotes());
                OMP_MPO_calculated.add(OMP_MPO_cache.computeIfAbsent(OMP_MPO_key, OMP_MPO_ignored ->
                        OMP_MPO_fingeringService.OMP_MPO_findPlayablePosition(OMP_MPO_key, OMP_MPO_STANDARD_TUNING_MIDI, OMP_MPO_capo, OMP_MPO_maxFret)));
            }
            List<OMP_MPO_TabNote> OMP_MPO_calculatedTab = OMP_MPO_calculateTabNotes(OMP_MPO_notes, OMP_MPO_capo, OMP_MPO_maxFret);

            Platform.runLater(() -> {
                if (!OMP_MPO_isCalculationCurrent(OMP_MPO_generation, OMP_MPO_result, OMP_MPO_capo)) return;
                OMP_MPO_fingerings = List.copyOf(OMP_MPO_calculated);
                OMP_MPO_tablatureNotes = OMP_MPO_calculatedTab;
                for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_calculated.size(); OMP_MPO_i++) {
                    OMP_MPO_ChordEvent OMP_MPO_chord = OMP_MPO_chordSnapshot.get(OMP_MPO_i);
                    List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_voicing = OMP_MPO_calculated.get(OMP_MPO_i);
                    OMP_MPO_chordPositionsList.getItems().set(OMP_MPO_i, OMP_MPO_formatChordListEntry(OMP_MPO_chord, OMP_MPO_capo, OMP_MPO_voicing));
                }
                OMP_MPO_drawAt(OMP_MPO_currentPosition());
            });
        } catch (RuntimeException OMP_MPO_exception) {
            OMP_MPO_log.error("No se pudieron calcular las posiciones de guitarra.", OMP_MPO_exception);
            Platform.runLater(() -> {
                if (!OMP_MPO_isCalculationCurrent(OMP_MPO_generation, OMP_MPO_result, OMP_MPO_capo)) return;
                for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_chordSnapshot.size(); OMP_MPO_i++) {
                    OMP_MPO_ChordEvent OMP_MPO_chord = OMP_MPO_chordSnapshot.get(OMP_MPO_i);
                    OMP_MPO_chordPositionsList.getItems().set(OMP_MPO_i, OMP_MPO_chord.OMP_MPO_getDisplayName()
                            + " (forma " + OMP_MPO_shapeName(OMP_MPO_chord, OMP_MPO_capo) + ") · error al calcular");
                }
                OMP_MPO_guitarPositionLabel.setText("Error al calcular las posiciones; revisa el registro.");
            });
        }
    }

    private boolean OMP_MPO_isCalculationCurrent(long OMP_MPO_generation, OMP_MPO_AnalysisResult OMP_MPO_result, int OMP_MPO_capo) {
        return OMP_MPO_generation == OMP_MPO_calculationGeneration.get()
                && OMP_MPO_context.OMP_MPO_getCurrentAnalysis() == OMP_MPO_result
                && OMP_MPO_capoSpinner.getValue() == OMP_MPO_capo;
    }

    private String OMP_MPO_formatChordListEntry(
            OMP_MPO_ChordEvent OMP_MPO_chord, int OMP_MPO_capo, List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_voicing) {
        String OMP_MPO_shape = OMP_MPO_shapeName(OMP_MPO_chord, OMP_MPO_capo);
        String OMP_MPO_position = OMP_MPO_voicing.isEmpty() ? "digitación no disponible" : OMP_MPO_formatFingering(OMP_MPO_voicing);
        return String.format("%s (forma %s) · %.2f s · %s", OMP_MPO_chord.OMP_MPO_getDisplayName(), OMP_MPO_shape,
                OMP_MPO_chord.OMP_MPO_getStartSeconds(), OMP_MPO_position);
    }

    private String OMP_MPO_formatFingering(List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_positions) {
        return OMP_MPO_positions.stream()
                .map(OMP_MPO_position -> "cuerda " + (OMP_MPO_position.OMP_MPO_stringIndex() + 1)
                        + " traste " + OMP_MPO_position.OMP_MPO_fret())
                .collect(java.util.stream.Collectors.joining(" · "));
    }

    private String OMP_MPO_shapeName(OMP_MPO_ChordEvent OMP_MPO_chord, int OMP_MPO_capo) {
        if (OMP_MPO_chord.OMP_MPO_getRoot() == null || OMP_MPO_chord.OMP_MPO_getQuality() == null) return "N/C";
        String OMP_MPO_suffix = OMP_MPO_chord.OMP_MPO_getQuality() == null ? "" : OMP_MPO_chord.OMP_MPO_getQuality().OMP_MPO_getSuffix();
        return OMP_MPO_fingeringService.OMP_MPO_getChordShapeName(OMP_MPO_chord.OMP_MPO_getRoot() + OMP_MPO_suffix, OMP_MPO_capo);
    }

    private void OMP_MPO_updateAt(double OMP_MPO_position) {
        int OMP_MPO_activeIndex = OMP_MPO_findActiveChord(OMP_MPO_position);
        if (OMP_MPO_activeIndex != OMP_MPO_displayedChordIndex) {
            OMP_MPO_selectingPlaybackChord = true;
            if (OMP_MPO_activeIndex >= 0) {
                OMP_MPO_chordPositionsList.getSelectionModel().select(OMP_MPO_activeIndex);
                OMP_MPO_chordPositionsList.scrollTo(OMP_MPO_activeIndex);
            } else {
                OMP_MPO_chordPositionsList.getSelectionModel().clearSelection();
            }
            OMP_MPO_selectingPlaybackChord = false;
            OMP_MPO_displayedChordIndex = OMP_MPO_activeIndex;
        }
        OMP_MPO_drawAt(OMP_MPO_position);
    }

    private int OMP_MPO_findActiveChord(double OMP_MPO_position) {
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_chords.size(); OMP_MPO_i++) {
            OMP_MPO_ChordEvent OMP_MPO_chord = OMP_MPO_chords.get(OMP_MPO_i);
            if (OMP_MPO_position >= OMP_MPO_chord.OMP_MPO_getStartSeconds() && OMP_MPO_position < OMP_MPO_chord.OMP_MPO_getEndSeconds()) return OMP_MPO_i;
        }
        return -1;
    }

    private void OMP_MPO_drawAt(double OMP_MPO_position) {
        OMP_MPO_drawChordDiagram(OMP_MPO_findActiveChord(OMP_MPO_position));
        OMP_MPO_drawFretboard(OMP_MPO_position);
        OMP_MPO_drawTablature(OMP_MPO_position);
    }

    private void OMP_MPO_drawChordDiagram(int OMP_MPO_chordIndex) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_chordDiagramCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_chordDiagramCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_chordDiagramCanvas.getHeight();
        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        if (OMP_MPO_chordIndex < 0 || OMP_MPO_chordIndex >= OMP_MPO_chords.size()) {
            OMP_MPO_chordDiagramTitle.setText("Acorde actual");
            OMP_MPO_chordDiagramHint.setText("El diagrama aparecerá sincronizado con la canción.");
            OMP_MPO_gc.setFill(Color.GRAY);
            OMP_MPO_gc.setFont(Font.font("System", 16));
            OMP_MPO_gc.fillText("▶  Reproduce la canción", 46, OMP_MPO_height / 2);
            return;
        }

        OMP_MPO_ChordEvent OMP_MPO_chord = OMP_MPO_chords.get(OMP_MPO_chordIndex);
        int OMP_MPO_capo = OMP_MPO_capoSpinner.getValue();
        String OMP_MPO_shapeName = OMP_MPO_shapeName(OMP_MPO_chord, OMP_MPO_capo);
        OMP_MPO_chordDiagramTitle.setText(OMP_MPO_capo == 0 ? OMP_MPO_shapeName : OMP_MPO_shapeName + "  →  " + OMP_MPO_chord.OMP_MPO_getDisplayName());
        OMP_MPO_chordDiagramHint.setText(OMP_MPO_capo == 0 ? "Forma de acorde · E A D G B E"
                : "Capo " + OMP_MPO_capo + " · forma " + OMP_MPO_shapeName + " · suena " + OMP_MPO_chord.OMP_MPO_getDisplayName());

        if ("N/C".equals(OMP_MPO_shapeName)) {
            OMP_MPO_gc.setFill(Color.GRAY);
            OMP_MPO_gc.setFont(Font.font("System", 14));
            OMP_MPO_gc.fillText("No se detectó un acorde", 42, OMP_MPO_height / 2);
            return;
        }
        OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_shape = OMP_MPO_chordDiagramService.OMP_MPO_findShape(OMP_MPO_shapeName)
                .orElseGet(() -> OMP_MPO_createFallbackDiagram(OMP_MPO_chordIndex, OMP_MPO_shapeName, OMP_MPO_capo));
        if (OMP_MPO_shape == null) {
            OMP_MPO_gc.setFill(Color.GRAY);
            OMP_MPO_gc.setFont(Font.font("System", 14));
            OMP_MPO_gc.fillText("No hay diagrama disponible", 40, OMP_MPO_height / 2);
            return;
        }
        OMP_MPO_renderChordDiagram(OMP_MPO_gc, OMP_MPO_shape, OMP_MPO_width, OMP_MPO_height);
    }

    private OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_createFallbackDiagram(
            int OMP_MPO_chordIndex, String OMP_MPO_shapeName, int OMP_MPO_capo) {
        if (OMP_MPO_chordIndex >= OMP_MPO_fingerings.size()) return null;
        List<Integer> OMP_MPO_frets = new ArrayList<>(java.util.Collections.nCopies(6, -1));
        List<Integer> OMP_MPO_fingers = new ArrayList<>(java.util.Collections.nCopies(6, 0));
        Map<Integer, Integer> OMP_MPO_fingerByFret = new HashMap<>();
        for (OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition OMP_MPO_note : OMP_MPO_fingerings.get(OMP_MPO_chordIndex)) {
            int OMP_MPO_string = 5 - OMP_MPO_note.OMP_MPO_stringIndex();
            int OMP_MPO_fret = OMP_MPO_note.OMP_MPO_fret() - OMP_MPO_capo;
            OMP_MPO_frets.set(OMP_MPO_string, OMP_MPO_fret);
            if (OMP_MPO_fret > 0) {
                OMP_MPO_fingers.set(OMP_MPO_string, OMP_MPO_fingerByFret.computeIfAbsent(OMP_MPO_fret, OMP_MPO_ignored -> OMP_MPO_fingerByFret.size() + 1));
            }
        }
        int OMP_MPO_firstFret = OMP_MPO_frets.stream().filter(OMP_MPO_fret -> OMP_MPO_fret > 0).mapToInt(Integer::intValue).min().orElse(1);
        return new OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape(OMP_MPO_shapeName, OMP_MPO_firstFret, OMP_MPO_frets, OMP_MPO_fingers, -1);
    }

    private void OMP_MPO_renderChordDiagram(
            GraphicsContext OMP_MPO_gc, OMP_MPO_GuitarChordDiagramService.OMP_MPO_ChordShape OMP_MPO_shape, double OMP_MPO_width, double OMP_MPO_height) {
        double OMP_MPO_left = 44;
        double OMP_MPO_right = OMP_MPO_width - 18;
        double OMP_MPO_top = 43;
        double OMP_MPO_fretHeight = 35;
        double OMP_MPO_stringWidth = (OMP_MPO_right - OMP_MPO_left) / 5;
        int OMP_MPO_firstFret = OMP_MPO_shape.OMP_MPO_firstFret();
        int OMP_MPO_lastFret = OMP_MPO_firstFret + 4;

        OMP_MPO_gc.setFill(Color.BLACK);
        OMP_MPO_gc.setStroke(Color.BLACK);
        OMP_MPO_gc.setFont(Font.font("System", 11));
        for (int OMP_MPO_string = 0; OMP_MPO_string < 6; OMP_MPO_string++) {
            double OMP_MPO_x = OMP_MPO_left + OMP_MPO_string * OMP_MPO_stringWidth;
            int OMP_MPO_fret = OMP_MPO_shape.OMP_MPO_frets().get(OMP_MPO_string);
            String OMP_MPO_marker = OMP_MPO_fret < 0 ? "×" : OMP_MPO_fret == 0 ? "○" : "";
            if (!OMP_MPO_marker.isEmpty()) OMP_MPO_gc.fillText(OMP_MPO_marker, OMP_MPO_x - 5, OMP_MPO_top - 12);
            OMP_MPO_gc.setLineWidth(OMP_MPO_string == 0 || OMP_MPO_string == 5 ? 2 : 1.5);
            OMP_MPO_gc.strokeLine(OMP_MPO_x, OMP_MPO_top, OMP_MPO_x, OMP_MPO_top + OMP_MPO_fretHeight * 5);
            OMP_MPO_gc.setFont(Font.font("System", 10));
            OMP_MPO_gc.fillText(new String[]{"E", "A", "D", "G", "B", "E"}[OMP_MPO_string], OMP_MPO_x - 4,
                    OMP_MPO_top + OMP_MPO_fretHeight * 5 + 17);
            OMP_MPO_gc.setFont(Font.font("System", 11));
        }

        for (int OMP_MPO_row = 0; OMP_MPO_row <= 5; OMP_MPO_row++) {
            double OMP_MPO_y = OMP_MPO_top + OMP_MPO_row * OMP_MPO_fretHeight;
            OMP_MPO_gc.setLineWidth(OMP_MPO_row == 0 && OMP_MPO_firstFret == 1 ? 6 : 2);
            OMP_MPO_gc.strokeLine(OMP_MPO_left, OMP_MPO_y, OMP_MPO_right, OMP_MPO_y);
            if (OMP_MPO_row < 5) {
                OMP_MPO_gc.setFill(Color.GRAY);
                OMP_MPO_gc.fillText(Integer.toString(OMP_MPO_firstFret + OMP_MPO_row), 18, OMP_MPO_y + OMP_MPO_fretHeight / 2 + 4);
                OMP_MPO_gc.setFill(Color.BLACK);
            }
        }

        if (OMP_MPO_shape.OMP_MPO_barreFret() >= OMP_MPO_firstFret && OMP_MPO_shape.OMP_MPO_barreFret() <= OMP_MPO_lastFret) {
            double OMP_MPO_y = OMP_MPO_top + (OMP_MPO_shape.OMP_MPO_barreFret() - OMP_MPO_firstFret + 0.5) * OMP_MPO_fretHeight;
            OMP_MPO_gc.setLineWidth(18);
            OMP_MPO_gc.strokeLine(OMP_MPO_left, OMP_MPO_y, OMP_MPO_right, OMP_MPO_y);
        }
        for (int OMP_MPO_string = 0; OMP_MPO_string < 6; OMP_MPO_string++) {
            int OMP_MPO_fret = OMP_MPO_shape.OMP_MPO_frets().get(OMP_MPO_string);
            if (OMP_MPO_fret < OMP_MPO_firstFret || OMP_MPO_fret > OMP_MPO_lastFret) continue;
            double OMP_MPO_x = OMP_MPO_left + OMP_MPO_string * OMP_MPO_stringWidth;
            double OMP_MPO_y = OMP_MPO_top + (OMP_MPO_fret - OMP_MPO_firstFret + 0.5) * OMP_MPO_fretHeight;
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillOval(OMP_MPO_x - 12, OMP_MPO_y - 12, 24, 24);
            int OMP_MPO_finger = OMP_MPO_shape.OMP_MPO_fingers().get(OMP_MPO_string);
            if (OMP_MPO_finger > 0) {
                OMP_MPO_gc.setFill(Color.WHITE);
                OMP_MPO_gc.setFont(Font.font("System", 11));
                OMP_MPO_gc.fillText(Integer.toString(OMP_MPO_finger), OMP_MPO_x - 3.5, OMP_MPO_y + 4);
            }
        }
    }

    private void OMP_MPO_drawFretboard(double OMP_MPO_position) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_fretboardCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_fretboardCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_fretboardCanvas.getHeight();
        double OMP_MPO_left = 80;
        double OMP_MPO_right = OMP_MPO_width - 18;
        double OMP_MPO_top = 26;
        double OMP_MPO_bottom = OMP_MPO_height - 20;
        int OMP_MPO_capo = OMP_MPO_capoSpinner.getValue();
        int OMP_MPO_visibleFrets = Math.max(12, Math.min(OMP_MPO_MAX_FRET, OMP_MPO_capo + 5));

        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        OMP_MPO_gc.setStroke(Color.BLACK);
        for (int OMP_MPO_string = 0; OMP_MPO_string < OMP_MPO_STANDARD_TUNING_NAMES.length; OMP_MPO_string++) {
            double OMP_MPO_y = OMP_MPO_top + OMP_MPO_string * (OMP_MPO_bottom - OMP_MPO_top) / 5;
            OMP_MPO_gc.setLineWidth(OMP_MPO_string == 0 || OMP_MPO_string == 5 ? 2 : 1);
            OMP_MPO_gc.strokeLine(OMP_MPO_left, OMP_MPO_y, OMP_MPO_right, OMP_MPO_y);
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillText(OMP_MPO_STANDARD_TUNING_NAMES[OMP_MPO_string], 4, OMP_MPO_y + 4);
        }
        for (int OMP_MPO_fret = 0; OMP_MPO_fret <= OMP_MPO_visibleFrets; OMP_MPO_fret++) {
            double OMP_MPO_x = OMP_MPO_left + OMP_MPO_fret * (OMP_MPO_right - OMP_MPO_left) / OMP_MPO_visibleFrets;
            OMP_MPO_gc.setLineWidth(OMP_MPO_fret == 0 ? 3 : 1);
            OMP_MPO_gc.strokeLine(OMP_MPO_x, OMP_MPO_top - 8, OMP_MPO_x, OMP_MPO_bottom + 8);
            if (OMP_MPO_fret > 0) {
                OMP_MPO_gc.setFill(Color.BLACK);
                OMP_MPO_gc.fillText(Integer.toString(OMP_MPO_fret), OMP_MPO_x - 3, OMP_MPO_height - 2);
            }
        }
        if (OMP_MPO_capo > 0) {
            double OMP_MPO_capoX = OMP_MPO_left + OMP_MPO_capo * (OMP_MPO_right - OMP_MPO_left) / OMP_MPO_visibleFrets;
            OMP_MPO_gc.setStroke(Color.BLACK);
            OMP_MPO_gc.setLineWidth(6);
            OMP_MPO_gc.strokeLine(OMP_MPO_capoX, OMP_MPO_top - 8, OMP_MPO_capoX, OMP_MPO_bottom + 8);
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillText("CAPO " + OMP_MPO_capo, OMP_MPO_capoX + 4, OMP_MPO_top - 10);
        }

        int OMP_MPO_activeIndex = OMP_MPO_findActiveChord(OMP_MPO_position);
        if (OMP_MPO_activeIndex < 0) {
            OMP_MPO_guitarChordLabel.setText("Acorde actual: —");
            OMP_MPO_guitarPositionLabel.setText(OMP_MPO_chords.isEmpty()
                    ? "Analiza una canción para ver los acordes"
                    : OMP_MPO_capo == 0 ? "Esperando el siguiente acorde" : "Capo en traste " + OMP_MPO_capo);
            return;
        }

        OMP_MPO_ChordEvent OMP_MPO_chord = OMP_MPO_chords.get(OMP_MPO_activeIndex);
        List<OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition> OMP_MPO_voicing =
                OMP_MPO_activeIndex < OMP_MPO_fingerings.size() ? OMP_MPO_fingerings.get(OMP_MPO_activeIndex) : List.of();
        OMP_MPO_guitarChordLabel.setText("Forma " + OMP_MPO_shapeName(OMP_MPO_chord, OMP_MPO_capo) + " · suena "
                + OMP_MPO_chord.OMP_MPO_getDisplayName() + " · " + String.join(" ", OMP_MPO_chord.OMP_MPO_getNotes()));
        if (OMP_MPO_voicing.isEmpty()) {
            OMP_MPO_guitarPositionLabel.setText(OMP_MPO_chordPositionsList.getItems().size() > OMP_MPO_activeIndex
                    && OMP_MPO_chordPositionsList.getItems().get(OMP_MPO_activeIndex).contains("calculando")
                    ? "Calculando digitación..."
                    : "No se encontró una forma tocable en este rango.");
            return;
        }

        int OMP_MPO_lowestFret = OMP_MPO_voicing.stream().mapToInt(OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition::OMP_MPO_fret)
                .filter(OMP_MPO_fret -> OMP_MPO_fret > OMP_MPO_capo).min().orElse(OMP_MPO_capo);
        int OMP_MPO_highestFret = OMP_MPO_voicing.stream().mapToInt(OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition::OMP_MPO_fret).max().orElse(OMP_MPO_capo);
        OMP_MPO_guitarPositionLabel.setText((OMP_MPO_capo == 0 ? "" : "Capo " + OMP_MPO_capo + " · ")
                + "Posición: trastes " + OMP_MPO_lowestFret + "–" + OMP_MPO_highestFret
                + " · " + OMP_MPO_formatFingering(OMP_MPO_voicing));
        for (OMP_MPO_GuitarFingeringService.OMP_MPO_FingeringPosition OMP_MPO_note : OMP_MPO_voicing) {
            double OMP_MPO_x = OMP_MPO_left + (OMP_MPO_note.OMP_MPO_fret() + 0.5) * (OMP_MPO_right - OMP_MPO_left) / OMP_MPO_visibleFrets;
            double OMP_MPO_y = OMP_MPO_top + OMP_MPO_note.OMP_MPO_stringIndex() * (OMP_MPO_bottom - OMP_MPO_top) / 5;
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillOval(OMP_MPO_x - 9, OMP_MPO_y - 9, 18, 18);
            OMP_MPO_gc.setFill(Color.WHITE);
            OMP_MPO_gc.fillText(OMP_MPO_note.OMP_MPO_noteName(), OMP_MPO_x - 8, OMP_MPO_y + 4);
        }
    }

    private void OMP_MPO_drawTablature(double OMP_MPO_position) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_tablatureCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_tablatureCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_tablatureCanvas.getHeight();
        double OMP_MPO_windowStart = Math.max(0, OMP_MPO_position - OMP_MPO_TABLATURE_LEAD_IN_SECONDS);
        double OMP_MPO_windowEnd = OMP_MPO_windowStart + Math.max(1, (OMP_MPO_width - 100) / OMP_MPO_TABLATURE_PIXELS_PER_SECOND);

        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        OMP_MPO_gc.setStroke(Color.BLACK);
        for (int OMP_MPO_string = 0; OMP_MPO_string < OMP_MPO_STANDARD_TUNING_NAMES.length; OMP_MPO_string++) {
            double OMP_MPO_y = 28 + OMP_MPO_string * 30;
            OMP_MPO_gc.strokeLine(35, OMP_MPO_y, OMP_MPO_width - 16, OMP_MPO_y);
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillText(Integer.toString(OMP_MPO_string + 1), 10, OMP_MPO_y + 4);
        }
        if (OMP_MPO_context == null || OMP_MPO_context.OMP_MPO_getCurrentAnalysis() == null) {
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillText("Importa y analiza audio para crear una tablatura temporal.", 50, OMP_MPO_height / 2);
            return;
        }
        int OMP_MPO_capo = OMP_MPO_capoSpinner.getValue();
        for (OMP_MPO_TabNote OMP_MPO_note : OMP_MPO_tablatureNotes) {
            if (OMP_MPO_note.OMP_MPO_end() < OMP_MPO_windowStart || OMP_MPO_note.OMP_MPO_start() > OMP_MPO_windowEnd) continue;
            double OMP_MPO_x = 50 + (OMP_MPO_note.OMP_MPO_start() - OMP_MPO_windowStart) * OMP_MPO_TABLATURE_PIXELS_PER_SECOND;
            double OMP_MPO_y = 28 + OMP_MPO_note.OMP_MPO_string() * 30;
            boolean OMP_MPO_active = OMP_MPO_position >= OMP_MPO_note.OMP_MPO_start() && OMP_MPO_position < OMP_MPO_note.OMP_MPO_end();
            OMP_MPO_gc.setFill(OMP_MPO_active ? Color.BLACK : Color.WHITE);
            if (OMP_MPO_active) {
                OMP_MPO_gc.fillOval(OMP_MPO_x - 11, OMP_MPO_y - 14, 22, 18);
                OMP_MPO_gc.setFill(Color.WHITE);
            }
            OMP_MPO_gc.fillText(Integer.toString(OMP_MPO_note.OMP_MPO_fret() - OMP_MPO_capo), OMP_MPO_x - 3, OMP_MPO_y - 2);
        }
        double OMP_MPO_playheadX = 50 + (OMP_MPO_position - OMP_MPO_windowStart) * OMP_MPO_TABLATURE_PIXELS_PER_SECOND;
        OMP_MPO_gc.setStroke(Color.BLACK);
        OMP_MPO_gc.setLineWidth(2);
        OMP_MPO_gc.strokeLine(OMP_MPO_playheadX, 10, OMP_MPO_playheadX, OMP_MPO_height - 8);
    }

    private List<OMP_MPO_TabNote> OMP_MPO_calculateTabNotes(List<OMP_MPO_MusicalNote> OMP_MPO_notes, int OMP_MPO_capo, int OMP_MPO_maxFret) {
        List<OMP_MPO_TabNote> OMP_MPO_calculated = new ArrayList<>(OMP_MPO_notes.size());
        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_notes) {
            for (int OMP_MPO_string = 0; OMP_MPO_string < OMP_MPO_STANDARD_TUNING_MIDI.length; OMP_MPO_string++) {
                int OMP_MPO_fret = OMP_MPO_note.OMP_MPO_getMidiNumber() - OMP_MPO_STANDARD_TUNING_MIDI[OMP_MPO_string];
                if (OMP_MPO_fret >= OMP_MPO_capo && OMP_MPO_fret <= OMP_MPO_maxFret) {
                    OMP_MPO_calculated.add(new OMP_MPO_TabNote(OMP_MPO_note.OMP_MPO_getStartSeconds(), OMP_MPO_note.OMP_MPO_getEndSeconds(), OMP_MPO_string, OMP_MPO_fret));
                    break;
                }
            }
        }
        return List.copyOf(OMP_MPO_calculated);
    }
}
