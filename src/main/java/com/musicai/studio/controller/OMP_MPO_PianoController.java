package com.musicai.studio.controller;

import com.musicai.studio.model.OMP_MPO_AnalysisResult;
import com.musicai.studio.model.OMP_MPO_ChordEvent;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class OMP_MPO_PianoController extends OMP_MPO_ContextAwareController {

    private static final int OMP_MPO_LOWEST_MIDI = 21;
    private static final int OMP_MPO_HIGHEST_MIDI = 108;
    private static final double OMP_MPO_ROW_HEIGHT = 12.0;
    private static final double OMP_MPO_GUTTER_WIDTH = 46.0;
    private static final double OMP_MPO_BLACK_KEY_HEIGHT_RATIO = 0.62;
    private static final double OMP_MPO_BLACK_KEY_WIDTH_RATIO = 0.62;
    private static final Set<Integer> OMP_MPO_BLACK_PITCH_CLASSES = Set.of(1, 3, 6, 8, 10);
    private static final int[] OMP_MPO_WHITE_KEYS = OMP_MPO_buildWhiteKeys();
    private static final Color OMP_MPO_NOTE_COLOR = Color.web("#7A7A7A");
    private static final Color OMP_MPO_ACTIVE_NOTE_COLOR = Color.BLACK;
    private static final long OMP_MPO_FRAME_NANOS = 33_000_000L;

    @FXML private Canvas OMP_MPO_pianoRollCanvas;
    @FXML private Canvas OMP_MPO_pianoKeyboardCanvas;
    @FXML private Canvas OMP_MPO_timeRulerCanvas;
    @FXML private ScrollPane OMP_MPO_pianoRollScrollPane;
    @FXML private ScrollBar OMP_MPO_timeScrollBar;
    @FXML private Pane OMP_MPO_keyboardHost;
    @FXML private Label OMP_MPO_activePianoNotesLabel;
    @FXML private Label OMP_MPO_lastPressedKeyLabel;
    @FXML private Slider OMP_MPO_zoomSlider;

    private OMP_MPO_MusicalNote OMP_MPO_selectedNote;
    private double OMP_MPO_viewStartSeconds;
    private boolean OMP_MPO_updatingScrollBar;
    private OMP_MPO_AnalysisResult OMP_MPO_centeredResult;
    private int OMP_MPO_pressedKeyMidi = -1;
    private long OMP_MPO_pressedKeyUntilMillis;
    private double OMP_MPO_lastDrawnPosition = -1;
    private boolean OMP_MPO_dirty = true;

    private final AnimationTimer OMP_MPO_playbackTimer = new AnimationTimer()
           {
        private long OMP_MPO_lastRender;

        @Override
        public void handle(long OMP_MPO_now) {
            if (OMP_MPO_context == null || OMP_MPO_now - OMP_MPO_lastRender < OMP_MPO_FRAME_NANOS) return;
            OMP_MPO_lastRender = OMP_MPO_now;
            double OMP_MPO_position = OMP_MPO_currentPosition();
            if (OMP_MPO_pressedKeyMidi >= 0 && System.currentTimeMillis() > OMP_MPO_pressedKeyUntilMillis) {
                OMP_MPO_pressedKeyMidi = -1;
                OMP_MPO_dirty = true;
            }
            if (OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_isPlaying()) {
                OMP_MPO_followPlayhead(OMP_MPO_position);
            }
            if (OMP_MPO_dirty || Math.abs(OMP_MPO_position - OMP_MPO_lastDrawnPosition) >= 0.015) {
                OMP_MPO_redraw(OMP_MPO_position);
            }
        }
    };

    @FXML
    public void initialize() {
        OMP_MPO_pianoRollCanvas.setHeight((OMP_MPO_HIGHEST_MIDI - OMP_MPO_LOWEST_MIDI + 1) * OMP_MPO_ROW_HEIGHT);
        OMP_MPO_pianoRollCanvas.setOnMouseClicked(this::OMP_MPO_onPianoRollClick);
        OMP_MPO_pianoKeyboardCanvas.setOnMousePressed(this::OMP_MPO_onKeyboardClick);
        OMP_MPO_timeRulerCanvas.setOnMouseClicked(this::OMP_MPO_onRulerClick);
        OMP_MPO_pianoRollScrollPane.viewportBoundsProperty().addListener((OMP_MPO_obs, OMP_MPO_oldBounds, OMP_MPO_newBounds) -> OMP_MPO_resizeCanvases());
        OMP_MPO_pianoRollScrollPane.vvalueProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> OMP_MPO_dirty = true);
        OMP_MPO_keyboardHost.widthProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            OMP_MPO_pianoKeyboardCanvas.setWidth(Math.max(300, OMP_MPO_newValue.doubleValue()));
            OMP_MPO_dirty = true;
        });
        OMP_MPO_keyboardHost.heightProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            OMP_MPO_pianoKeyboardCanvas.setHeight(Math.max(60, OMP_MPO_newValue.doubleValue()));
            OMP_MPO_dirty = true;
        });
        OMP_MPO_zoomSlider.valueProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            OMP_MPO_updateScrollBar();
            OMP_MPO_dirty = true;
        });
        OMP_MPO_timeScrollBar.valueProperty().addListener((OMP_MPO_obs, OMP_MPO_oldValue, OMP_MPO_newValue) -> {
            if (!OMP_MPO_updatingScrollBar) {
                OMP_MPO_viewStartSeconds = OMP_MPO_newValue.doubleValue();
                OMP_MPO_dirty = true;
            }
        });
    }

    @Override
    public void OMP_MPO_setContext(com.musicai.studio.application.OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_warmUpSynth();
        OMP_MPO_resizeCanvases();
        OMP_MPO_followPlayhead(OMP_MPO_currentPosition());
        OMP_MPO_redraw(OMP_MPO_currentPosition());
        OMP_MPO_playbackTimer.start();
    }

    @Override
    public void OMP_MPO_onViewHidden() {
        OMP_MPO_playbackTimer.stop();
    }

    @FXML
    public void OMP_MPO_onPlaySynchronized() {
        if (OMP_MPO_context.OMP_MPO_getImportedAudio() == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Reproducción", "Importa audio desde Análisis Musical primero.");
            return;
        }
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_play();
        OMP_MPO_followPlayhead(OMP_MPO_currentPosition());
        OMP_MPO_dirty = true;
    }

    @FXML
    public void OMP_MPO_onPausePlayback() {
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_pause();
        OMP_MPO_dirty = true;
    }

    @FXML
    public void OMP_MPO_onStop() {
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_stop();
        OMP_MPO_viewStartSeconds = 0.0;
        OMP_MPO_updateScrollBar();
        OMP_MPO_dirty = true;
    }

    @FXML
    public void OMP_MPO_onAddNoteDialog() {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Piano Roll", "Ejecuta un análisis antes de editar notas.");
            return;
        }
        TextInputDialog OMP_MPO_dialog = new TextInputDialog(String.format(Locale.ROOT, "C4,%.2f,0.5", OMP_MPO_currentPosition()));
        OMP_MPO_dialog.setTitle("Agregar nota al Piano Roll");
        OMP_MPO_dialog.setHeaderText(null);
        OMP_MPO_dialog.setContentText("Nota, inicio (s), duración (s):");
        OMP_MPO_dialog.showAndWait().ifPresent(OMP_MPO_value -> {
            try {
                String[] OMP_MPO_parts = OMP_MPO_value.split(",");
                if (OMP_MPO_parts.length != 3) throw new IllegalArgumentException("Usa el formato nota,inicio,duración.");
                int OMP_MPO_midi = OMP_MPO_MusicTheoryUtil.OMP_MPO_noteNameToMidi(OMP_MPO_parts[0].trim());
                double OMP_MPO_start = Double.parseDouble(OMP_MPO_parts[1].trim());
                double OMP_MPO_duration = Double.parseDouble(OMP_MPO_parts[2].trim());
                if (OMP_MPO_start < 0 || OMP_MPO_duration <= 0) throw new IllegalArgumentException("Tiempo o duración no válidos.");
                OMP_MPO_addNote(OMP_MPO_result, OMP_MPO_midi, OMP_MPO_start, OMP_MPO_duration);
            } catch (IllegalArgumentException OMP_MPO_exception) {
                OMP_MPO_showMessage(Alert.AlertType.WARNING, "Nota no válida", OMP_MPO_exception.getMessage());
            }
        });
    }

    @FXML
    public void OMP_MPO_onShiftOctaveUp() {
        OMP_MPO_shiftSelected(12);
    }

    @FXML
    public void OMP_MPO_onShiftOctaveDown() {
        OMP_MPO_shiftSelected(-12);
    }

    private void OMP_MPO_shiftSelected(int OMP_MPO_amount) {
        if (OMP_MPO_selectedNote == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Piano Roll", "Selecciona una nota en el piano roll primero.");
            return;
        }
        int OMP_MPO_nextMidi = OMP_MPO_selectedNote.OMP_MPO_getMidiNumber() + OMP_MPO_amount;
        if (OMP_MPO_nextMidi < OMP_MPO_LOWEST_MIDI || OMP_MPO_nextMidi > OMP_MPO_HIGHEST_MIDI) {
            OMP_MPO_showMessage(Alert.AlertType.WARNING, "Rango del piano", "La nota quedaría fuera de las 88 teclas del piano.");
            return;
        }
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        OMP_MPO_selectedNote.OMP_MPO_setMidiNumber(OMP_MPO_nextMidi);
        OMP_MPO_previewNote(OMP_MPO_nextMidi, 400);
        OMP_MPO_saveAndDraw();
    }

    @FXML
    public void OMP_MPO_onDeleteSelectedNote() {
        if (OMP_MPO_selectedNote == null || OMP_MPO_context.OMP_MPO_getCurrentAnalysis() == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Piano Roll", "Selecciona una nota en el piano roll primero.");
            return;
        }
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().remove(OMP_MPO_selectedNote);
        OMP_MPO_selectedNote = null;
        OMP_MPO_saveAndDraw();
    }

    private void OMP_MPO_addNote(OMP_MPO_AnalysisResult OMP_MPO_result, int OMP_MPO_midi, double OMP_MPO_start, double OMP_MPO_duration) {
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        OMP_MPO_MusicalNote OMP_MPO_note = new OMP_MPO_MusicalNote(OMP_MPO_midi, OMP_MPO_start, OMP_MPO_start + OMP_MPO_duration, 0.8, 1.0, "main");
        OMP_MPO_result.OMP_MPO_getNotes().add(OMP_MPO_note);
        OMP_MPO_result.OMP_MPO_getNotes().sort(Comparator.comparingDouble(OMP_MPO_MusicalNote::OMP_MPO_getStartSeconds));
        OMP_MPO_selectedNote = OMP_MPO_note;
        OMP_MPO_previewNote(OMP_MPO_midi, 400);
        OMP_MPO_saveAndDraw();
    }

    private void OMP_MPO_onPianoRollClick(MouseEvent OMP_MPO_event) {
        int OMP_MPO_midi = OMP_MPO_HIGHEST_MIDI - (int) Math.floor(OMP_MPO_event.getY() / OMP_MPO_ROW_HEIGHT);
        if (OMP_MPO_midi < OMP_MPO_LOWEST_MIDI || OMP_MPO_midi > OMP_MPO_HIGHEST_MIDI) return;
        if (OMP_MPO_event.getX() < OMP_MPO_GUTTER_WIDTH) {
            OMP_MPO_pressKey(OMP_MPO_midi);
            return;
        }
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) return;
        double OMP_MPO_time = OMP_MPO_viewStartSeconds + (OMP_MPO_event.getX() - OMP_MPO_GUTTER_WIDTH) / OMP_MPO_zoomSlider.getValue();
        OMP_MPO_MusicalNote OMP_MPO_hit = OMP_MPO_result.OMP_MPO_getNotes().stream()
                .filter(OMP_MPO_note -> OMP_MPO_note.OMP_MPO_getMidiNumber() == OMP_MPO_midi
                        && OMP_MPO_time >= OMP_MPO_note.OMP_MPO_getStartSeconds()
                        && OMP_MPO_time <= OMP_MPO_note.OMP_MPO_getEndSeconds())
                .findFirst().orElse(null);
        if (OMP_MPO_event.getClickCount() >= 2) {
            if (OMP_MPO_hit != null) {
                OMP_MPO_context.OMP_MPO_recordNoteEdit();
                OMP_MPO_result.OMP_MPO_getNotes().remove(OMP_MPO_hit);
                if (OMP_MPO_selectedNote == OMP_MPO_hit) OMP_MPO_selectedNote = null;
                OMP_MPO_saveAndDraw();
            } else {
                double OMP_MPO_beat = OMP_MPO_result.OMP_MPO_getBpm() > 0 ? 60.0 / OMP_MPO_result.OMP_MPO_getBpm() : 0.5;
                OMP_MPO_addNote(OMP_MPO_result, OMP_MPO_midi, Math.max(0.0, OMP_MPO_time), Math.max(0.1, OMP_MPO_beat));
            }
            return;
        }
        OMP_MPO_selectedNote = OMP_MPO_hit;
        if (OMP_MPO_hit != null) {
            OMP_MPO_previewNote(OMP_MPO_midi, (int) Math.min(1200, Math.max(250, OMP_MPO_hit.OMP_MPO_getDurationSeconds() * 1000)));
            OMP_MPO_lastPressedKeyLabel.setText("Nota seleccionada: " + OMP_MPO_hit.OMP_MPO_getFullName()
                    + String.format(Locale.ROOT, "  (%.2f s – %.2f s)", OMP_MPO_hit.OMP_MPO_getStartSeconds(), OMP_MPO_hit.OMP_MPO_getEndSeconds()));
        }
        OMP_MPO_dirty = true;
    }

    private void OMP_MPO_onRulerClick(MouseEvent OMP_MPO_event) {
        if (OMP_MPO_context == null || OMP_MPO_event.getX() < OMP_MPO_GUTTER_WIDTH) return;
        double OMP_MPO_time = OMP_MPO_viewStartSeconds + (OMP_MPO_event.getX() - OMP_MPO_GUTTER_WIDTH) / OMP_MPO_zoomSlider.getValue();
        OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_seek(Math.max(0.0, OMP_MPO_time));
        OMP_MPO_dirty = true;
    }

    private void OMP_MPO_onKeyboardClick(MouseEvent OMP_MPO_event) {
        int OMP_MPO_midi = OMP_MPO_keyAt(OMP_MPO_event.getX(), OMP_MPO_event.getY());
        if (OMP_MPO_midi >= 0) {
            OMP_MPO_pressKey(OMP_MPO_midi);
        }
    }

    private void OMP_MPO_pressKey(int OMP_MPO_midi) {
        OMP_MPO_previewNote(OMP_MPO_midi, 600);
        OMP_MPO_pressedKeyMidi = OMP_MPO_midi;
        OMP_MPO_pressedKeyUntilMillis = System.currentTimeMillis() + 350;
        OMP_MPO_lastPressedKeyLabel.setText("Última tecla: " + OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToNoteName(OMP_MPO_midi)
                + OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToOctave(OMP_MPO_midi)
                + String.format(Locale.ROOT, "  (%.2f Hz)", OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToFrequency(OMP_MPO_midi)));
        OMP_MPO_dirty = true;
    }

    private void OMP_MPO_previewNote(int OMP_MPO_midi, int OMP_MPO_durationMs) {
        if (OMP_MPO_context != null) {
            OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_previewMidiNote(OMP_MPO_midi, 90, OMP_MPO_durationMs);
        }
    }

    private void OMP_MPO_saveAndDraw() {
        if (OMP_MPO_context.OMP_MPO_getCurrentProject() != null) {
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_context.OMP_MPO_getCurrentProject());
        }
        OMP_MPO_updateScrollBar();
        OMP_MPO_dirty = true;
        OMP_MPO_redraw(OMP_MPO_currentPosition());
    }

    private void OMP_MPO_resizeCanvases() {
        if (OMP_MPO_pianoRollScrollPane == null) return;
        double OMP_MPO_width = Math.max(300, OMP_MPO_pianoRollScrollPane.getViewportBounds().getWidth());
        OMP_MPO_pianoRollCanvas.setWidth(OMP_MPO_width);
        OMP_MPO_timeRulerCanvas.setWidth(OMP_MPO_width);
        OMP_MPO_updateScrollBar();
        OMP_MPO_dirty = true;
    }

    private double OMP_MPO_visibleSeconds() {
        return Math.max(0.5, (OMP_MPO_pianoRollCanvas.getWidth() - OMP_MPO_GUTTER_WIDTH) / OMP_MPO_zoomSlider.getValue());
    }

    private double OMP_MPO_durationSeconds() {
        double OMP_MPO_duration = 0.0;
        if (OMP_MPO_context == null) return OMP_MPO_duration;
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result != null) {
            if (OMP_MPO_result.OMP_MPO_getAudioMetadata() != null) {
                OMP_MPO_duration = Math.max(OMP_MPO_duration, OMP_MPO_result.OMP_MPO_getAudioMetadata().OMP_MPO_getDurationSeconds());
            }
            for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_result.OMP_MPO_getNotes()) {
                OMP_MPO_duration = Math.max(OMP_MPO_duration, OMP_MPO_note.OMP_MPO_getEndSeconds());
            }
        }
        return Math.max(OMP_MPO_duration, OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getDurationSeconds());
    }

    private void OMP_MPO_updateScrollBar() {
        if (OMP_MPO_timeScrollBar == null) return;
        double OMP_MPO_visible = OMP_MPO_visibleSeconds();
        double OMP_MPO_max = Math.max(0.0, OMP_MPO_durationSeconds() - OMP_MPO_visible);
        OMP_MPO_viewStartSeconds = Math.max(0.0, Math.min(OMP_MPO_max, OMP_MPO_viewStartSeconds));
        OMP_MPO_updatingScrollBar = true;
        OMP_MPO_timeScrollBar.setMin(0.0);
        OMP_MPO_timeScrollBar.setMax(OMP_MPO_max);
        OMP_MPO_timeScrollBar.setVisibleAmount(OMP_MPO_visible);
        OMP_MPO_timeScrollBar.setUnitIncrement(1.0);
        OMP_MPO_timeScrollBar.setBlockIncrement(OMP_MPO_visible * 0.8);
        OMP_MPO_timeScrollBar.setValue(OMP_MPO_viewStartSeconds);
        OMP_MPO_timeScrollBar.setDisable(OMP_MPO_max <= 0.0);
        OMP_MPO_updatingScrollBar = false;
    }

    private double OMP_MPO_currentPosition() {
        return OMP_MPO_context == null ? 0.0 : OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_getPositionSeconds();
    }

    private void OMP_MPO_followPlayhead(double OMP_MPO_position) {
        double OMP_MPO_visible = OMP_MPO_visibleSeconds();
        if (OMP_MPO_position < OMP_MPO_viewStartSeconds || OMP_MPO_position > OMP_MPO_viewStartSeconds + OMP_MPO_visible * 0.8) {
            OMP_MPO_viewStartSeconds = Math.max(0.0, OMP_MPO_position - OMP_MPO_visible * 0.2);
            OMP_MPO_updateScrollBar();
            OMP_MPO_dirty = true;
        }
    }

    private void OMP_MPO_centerOnNotes(OMP_MPO_AnalysisResult OMP_MPO_result) {
        if (OMP_MPO_result == null || OMP_MPO_result == OMP_MPO_centeredResult || OMP_MPO_result.OMP_MPO_getNotes().isEmpty()) return;
        double OMP_MPO_viewportHeight = OMP_MPO_pianoRollScrollPane.getViewportBounds().getHeight();
        if (OMP_MPO_viewportHeight <= 0) return;
        List<Integer> OMP_MPO_pitches = new ArrayList<>(OMP_MPO_result.OMP_MPO_getNotes().size());
        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_result.OMP_MPO_getNotes()) OMP_MPO_pitches.add(OMP_MPO_note.OMP_MPO_getMidiNumber());
        OMP_MPO_pitches.sort(Integer::compare);
        int OMP_MPO_median = OMP_MPO_pitches.get(OMP_MPO_pitches.size() / 2);
        double OMP_MPO_centerY = (OMP_MPO_HIGHEST_MIDI - OMP_MPO_median) * OMP_MPO_ROW_HEIGHT + OMP_MPO_ROW_HEIGHT / 2;
        double OMP_MPO_scrollable = OMP_MPO_pianoRollCanvas.getHeight() - OMP_MPO_viewportHeight;
        if (OMP_MPO_scrollable > 0) {
            OMP_MPO_pianoRollScrollPane.setVvalue(Math.max(0.0, Math.min(1.0, (OMP_MPO_centerY - OMP_MPO_viewportHeight / 2) / OMP_MPO_scrollable)));
        }
        OMP_MPO_centeredResult = OMP_MPO_result;
    }

    private void OMP_MPO_redraw(double OMP_MPO_position) {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        OMP_MPO_centerOnNotes(OMP_MPO_result);
        OMP_MPO_drawRuler(OMP_MPO_position);
        OMP_MPO_drawPianoRoll(OMP_MPO_position);
        OMP_MPO_drawKeyboard(OMP_MPO_position);
        OMP_MPO_lastDrawnPosition = OMP_MPO_position;
        OMP_MPO_dirty = false;
    }

    private void OMP_MPO_drawRuler(double OMP_MPO_position) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_timeRulerCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_timeRulerCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_timeRulerCanvas.getHeight();
        double OMP_MPO_zoom = OMP_MPO_zoomSlider.getValue();
        OMP_MPO_gc.setFill(Color.web("#F4F4F4"));
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        OMP_MPO_gc.setStroke(Color.web("#B0B0B0"));
        OMP_MPO_gc.setLineWidth(1);
        OMP_MPO_gc.strokeLine(0, OMP_MPO_height - 0.5, OMP_MPO_width, OMP_MPO_height - 0.5);
        OMP_MPO_gc.setFill(Color.web("#333333"));
        OMP_MPO_gc.setFont(Font.font(10));
        OMP_MPO_gc.setTextBaseline(VPos.CENTER);
        OMP_MPO_gc.setTextAlign(TextAlignment.LEFT);
        OMP_MPO_gc.fillText("Tiempo", 4, OMP_MPO_height / 2);
        int[] OMP_MPO_steps = {1, 2, 5, 10, 15, 30, 60};
        int OMP_MPO_step = 60;
        for (int OMP_MPO_candidate : OMP_MPO_steps) {
            if (OMP_MPO_candidate * OMP_MPO_zoom >= 56) {
                OMP_MPO_step = OMP_MPO_candidate;
                break;
            }
        }
        double OMP_MPO_end = OMP_MPO_viewStartSeconds + OMP_MPO_visibleSeconds();
        for (int OMP_MPO_second = (int) Math.floor(OMP_MPO_viewStartSeconds); OMP_MPO_second <= OMP_MPO_end; OMP_MPO_second++) {
            double OMP_MPO_x = OMP_MPO_GUTTER_WIDTH + (OMP_MPO_second - OMP_MPO_viewStartSeconds) * OMP_MPO_zoom;
            if (OMP_MPO_x < OMP_MPO_GUTTER_WIDTH) continue;
            boolean OMP_MPO_major = OMP_MPO_second % OMP_MPO_step == 0;
            OMP_MPO_gc.setStroke(Color.web(OMP_MPO_major ? "#666666" : "#C4C4C4"));
            OMP_MPO_gc.strokeLine(OMP_MPO_x, OMP_MPO_major ? OMP_MPO_height * 0.35 : OMP_MPO_height * 0.65, OMP_MPO_x, OMP_MPO_height);
            if (OMP_MPO_major) {
                OMP_MPO_gc.setFill(Color.web("#222222"));
                OMP_MPO_gc.fillText(String.format(Locale.ROOT, "%d:%02d", OMP_MPO_second / 60, OMP_MPO_second % 60), OMP_MPO_x + 3, OMP_MPO_height * 0.38);
            }
        }
        if (OMP_MPO_position >= OMP_MPO_viewStartSeconds && OMP_MPO_position <= OMP_MPO_end) {
            double OMP_MPO_x = OMP_MPO_GUTTER_WIDTH + (OMP_MPO_position - OMP_MPO_viewStartSeconds) * OMP_MPO_zoom;
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillPolygon(new double[]{OMP_MPO_x - 5, OMP_MPO_x + 5, OMP_MPO_x}, new double[]{0, 0, 8}, 3);
        }
    }

    private void OMP_MPO_drawPianoRoll(double OMP_MPO_position) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_pianoRollCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_pianoRollCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_pianoRollCanvas.getHeight();
        double OMP_MPO_zoom = OMP_MPO_zoomSlider.getValue();
        double OMP_MPO_start = OMP_MPO_viewStartSeconds;
        double OMP_MPO_end = OMP_MPO_start + OMP_MPO_visibleSeconds();
        OMP_MPO_gc.setTextBaseline(VPos.CENTER);
        OMP_MPO_gc.setTextAlign(TextAlignment.LEFT);

        for (int OMP_MPO_midi = OMP_MPO_HIGHEST_MIDI; OMP_MPO_midi >= OMP_MPO_LOWEST_MIDI; OMP_MPO_midi--) {
            double OMP_MPO_y = (OMP_MPO_HIGHEST_MIDI - OMP_MPO_midi) * OMP_MPO_ROW_HEIGHT;
            boolean OMP_MPO_black = OMP_MPO_isBlack(OMP_MPO_midi);
            OMP_MPO_gc.setFill(OMP_MPO_black ? Color.web("#EBEBEB") : Color.WHITE);
            OMP_MPO_gc.fillRect(OMP_MPO_GUTTER_WIDTH, OMP_MPO_y, OMP_MPO_width - OMP_MPO_GUTTER_WIDTH, OMP_MPO_ROW_HEIGHT);
            OMP_MPO_gc.setStroke(Color.web(Math.floorMod(OMP_MPO_midi, 12) == 0 ? "#B8B8B8" : "#E0E0E0"));
            OMP_MPO_gc.setLineWidth(Math.floorMod(OMP_MPO_midi, 12) == 0 ? 1.0 : 0.5);
            OMP_MPO_gc.strokeLine(OMP_MPO_GUTTER_WIDTH, OMP_MPO_y + OMP_MPO_ROW_HEIGHT, OMP_MPO_width, OMP_MPO_y + OMP_MPO_ROW_HEIGHT);
        }

        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result != null) {
            OMP_MPO_gc.setLineWidth(0.5);
            OMP_MPO_gc.setStroke(Color.web("#EFEFEF"));
            for (double OMP_MPO_beat : OMP_MPO_result.OMP_MPO_getBeatTimesSeconds()) {
                if (OMP_MPO_beat < OMP_MPO_start || OMP_MPO_beat > OMP_MPO_end) continue;
                double OMP_MPO_x = OMP_MPO_GUTTER_WIDTH + (OMP_MPO_beat - OMP_MPO_start) * OMP_MPO_zoom;
                OMP_MPO_gc.strokeLine(OMP_MPO_x, 0, OMP_MPO_x, OMP_MPO_height);
            }
        }
        for (int OMP_MPO_second = (int) Math.ceil(OMP_MPO_start); OMP_MPO_second <= OMP_MPO_end; OMP_MPO_second++) {
            double OMP_MPO_x = OMP_MPO_GUTTER_WIDTH + (OMP_MPO_second - OMP_MPO_start) * OMP_MPO_zoom;
            boolean OMP_MPO_major = OMP_MPO_second % 5 == 0;
            OMP_MPO_gc.setStroke(Color.web(OMP_MPO_major ? "#B0B0B0" : "#E2E2E2"));
            OMP_MPO_gc.setLineWidth(OMP_MPO_major ? 1.0 : 0.5);
            OMP_MPO_gc.strokeLine(OMP_MPO_x, 0, OMP_MPO_x, OMP_MPO_height);
        }

        OMP_MPO_gc.setFont(Font.font(9));
        List<String> OMP_MPO_activeNotes = new ArrayList<>();
        if (OMP_MPO_result != null) {
            for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_result.OMP_MPO_getNotes()) {
                boolean OMP_MPO_active = OMP_MPO_position >= OMP_MPO_note.OMP_MPO_getStartSeconds() && OMP_MPO_position < OMP_MPO_note.OMP_MPO_getEndSeconds();
                if (OMP_MPO_active) OMP_MPO_activeNotes.add(OMP_MPO_note.OMP_MPO_getFullName());
                int OMP_MPO_midi = OMP_MPO_note.OMP_MPO_getMidiNumber();
                if (OMP_MPO_note.OMP_MPO_getEndSeconds() < OMP_MPO_start || OMP_MPO_note.OMP_MPO_getStartSeconds() > OMP_MPO_end
                        || OMP_MPO_midi < OMP_MPO_LOWEST_MIDI || OMP_MPO_midi > OMP_MPO_HIGHEST_MIDI) continue;
                double OMP_MPO_x = OMP_MPO_GUTTER_WIDTH + (OMP_MPO_note.OMP_MPO_getStartSeconds() - OMP_MPO_start) * OMP_MPO_zoom;
                double OMP_MPO_noteWidth = Math.max(4, OMP_MPO_note.OMP_MPO_getDurationSeconds() * OMP_MPO_zoom);
                if (OMP_MPO_x < OMP_MPO_GUTTER_WIDTH) {
                    OMP_MPO_noteWidth -= OMP_MPO_GUTTER_WIDTH - OMP_MPO_x;
                    OMP_MPO_x = OMP_MPO_GUTTER_WIDTH;
                }
                if (OMP_MPO_noteWidth <= 0) continue;
                double OMP_MPO_y = (OMP_MPO_HIGHEST_MIDI - OMP_MPO_midi) * OMP_MPO_ROW_HEIGHT + 1;
                boolean OMP_MPO_selected = OMP_MPO_note == OMP_MPO_selectedNote;
                OMP_MPO_gc.setFill(OMP_MPO_selected ? Color.WHITE : OMP_MPO_active ? OMP_MPO_ACTIVE_NOTE_COLOR : OMP_MPO_NOTE_COLOR);
                OMP_MPO_gc.fillRoundRect(OMP_MPO_x, OMP_MPO_y, OMP_MPO_noteWidth, OMP_MPO_ROW_HEIGHT - 2, 4, 4);
                if (OMP_MPO_selected) {
                    OMP_MPO_gc.setStroke(Color.BLACK);
                    OMP_MPO_gc.setLineWidth(2);
                    OMP_MPO_gc.strokeRoundRect(OMP_MPO_x + 1, OMP_MPO_y + 1, Math.max(2, OMP_MPO_noteWidth - 2), OMP_MPO_ROW_HEIGHT - 4, 4, 4);
                }
                if (OMP_MPO_noteWidth > 30) {
                    OMP_MPO_gc.setFill(OMP_MPO_selected ? Color.BLACK : Color.WHITE);
                    OMP_MPO_gc.fillText(OMP_MPO_note.OMP_MPO_getFullName(), OMP_MPO_x + 4, OMP_MPO_y + (OMP_MPO_ROW_HEIGHT - 2) / 2);
                }
            }
        }

        if (OMP_MPO_position >= OMP_MPO_start && OMP_MPO_position <= OMP_MPO_end) {
            double OMP_MPO_x = OMP_MPO_GUTTER_WIDTH + (OMP_MPO_position - OMP_MPO_start) * OMP_MPO_zoom;
            OMP_MPO_gc.setStroke(Color.BLACK);
            OMP_MPO_gc.setLineWidth(2);
            OMP_MPO_gc.strokeLine(OMP_MPO_x, 0, OMP_MPO_x, OMP_MPO_height);
        }

        OMP_MPO_gc.setFont(Font.font(9));
        for (int OMP_MPO_midi = OMP_MPO_HIGHEST_MIDI; OMP_MPO_midi >= OMP_MPO_LOWEST_MIDI; OMP_MPO_midi--) {
            double OMP_MPO_y = (OMP_MPO_HIGHEST_MIDI - OMP_MPO_midi) * OMP_MPO_ROW_HEIGHT;
            boolean OMP_MPO_black = OMP_MPO_isBlack(OMP_MPO_midi);
            boolean OMP_MPO_pressed = OMP_MPO_midi == OMP_MPO_pressedKeyMidi;
            OMP_MPO_gc.setFill(OMP_MPO_pressed ? Color.web("#9A9A9A") : OMP_MPO_black ? Color.web("#2B2B2B") : Color.WHITE);
            OMP_MPO_gc.fillRect(0, OMP_MPO_y, OMP_MPO_GUTTER_WIDTH, OMP_MPO_ROW_HEIGHT);
            OMP_MPO_gc.setStroke(Color.web("#C8C8C8"));
            OMP_MPO_gc.setLineWidth(0.5);
            OMP_MPO_gc.strokeLine(0, OMP_MPO_y + OMP_MPO_ROW_HEIGHT, OMP_MPO_GUTTER_WIDTH, OMP_MPO_y + OMP_MPO_ROW_HEIGHT);
            if (Math.floorMod(OMP_MPO_midi, 12) == 0 || OMP_MPO_midi == OMP_MPO_LOWEST_MIDI) {
                OMP_MPO_gc.setFill(Color.BLACK);
                OMP_MPO_gc.fillText(OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToNoteName(OMP_MPO_midi) + OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToOctave(OMP_MPO_midi), 4, OMP_MPO_y + OMP_MPO_ROW_HEIGHT / 2);
            }
        }
        OMP_MPO_gc.setStroke(Color.web("#888888"));
        OMP_MPO_gc.setLineWidth(1);
        OMP_MPO_gc.strokeLine(OMP_MPO_GUTTER_WIDTH, 0, OMP_MPO_GUTTER_WIDTH, OMP_MPO_height);

        if (OMP_MPO_result == null) {
            double OMP_MPO_viewportHeight = OMP_MPO_pianoRollScrollPane.getViewportBounds().getHeight();
            double OMP_MPO_top = OMP_MPO_pianoRollScrollPane.getVvalue() * Math.max(0, OMP_MPO_height - OMP_MPO_viewportHeight);
            OMP_MPO_gc.setFill(Color.web("#555555"));
            OMP_MPO_gc.setFont(Font.font(13));
            OMP_MPO_gc.fillText("Las notas aparecerán aquí después de analizar una canción en Análisis Musical.",
                    OMP_MPO_GUTTER_WIDTH + 20, OMP_MPO_top + 30);
        }

        OMP_MPO_ChordEvent OMP_MPO_chord = OMP_MPO_result == null ? null : OMP_MPO_result.OMP_MPO_getChords().stream()
                .filter(OMP_MPO_candidate -> OMP_MPO_position >= OMP_MPO_candidate.OMP_MPO_getStartSeconds()
                        && OMP_MPO_position < OMP_MPO_candidate.OMP_MPO_getEndSeconds())
                .findFirst().orElse(null);
        OMP_MPO_activePianoNotesLabel.setText(OMP_MPO_result == null ? "Ahora: —  |  Acorde: —" : "Ahora: "
                + (OMP_MPO_activeNotes.isEmpty() ? "—" : String.join(", ", OMP_MPO_activeNotes))
                + "  |  Acorde: " + (OMP_MPO_chord == null ? "—"
                : OMP_MPO_chord.OMP_MPO_getDisplayName() + " [" + String.join(", ", OMP_MPO_chord.OMP_MPO_getNotes()) + "]"));
    }

    private void OMP_MPO_drawKeyboard(double OMP_MPO_position) {
        GraphicsContext OMP_MPO_gc = OMP_MPO_pianoKeyboardCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_pianoKeyboardCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_pianoKeyboardCanvas.getHeight();
        OMP_MPO_gc.setFill(Color.web("#F2F2F2"));
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        Set<Integer> OMP_MPO_activeMidi = new HashSet<>();
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result != null) {
            for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_result.OMP_MPO_getNotes()) {
                if (OMP_MPO_position >= OMP_MPO_note.OMP_MPO_getStartSeconds() && OMP_MPO_position < OMP_MPO_note.OMP_MPO_getEndSeconds()) {
                    OMP_MPO_activeMidi.add(OMP_MPO_note.OMP_MPO_getMidiNumber());
                }
            }
        }
        if (OMP_MPO_pressedKeyMidi >= 0) OMP_MPO_activeMidi.add(OMP_MPO_pressedKeyMidi);
        double OMP_MPO_whiteWidth = OMP_MPO_width / OMP_MPO_WHITE_KEYS.length;
        OMP_MPO_gc.setFont(Font.font(Math.max(8, Math.min(11, OMP_MPO_whiteWidth * 0.45))));
        OMP_MPO_gc.setTextAlign(TextAlignment.CENTER);
        OMP_MPO_gc.setTextBaseline(VPos.BOTTOM);
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_WHITE_KEYS.length; OMP_MPO_i++) {
            int OMP_MPO_midi = OMP_MPO_WHITE_KEYS[OMP_MPO_i];
            boolean OMP_MPO_active = OMP_MPO_activeMidi.contains(OMP_MPO_midi);
            double OMP_MPO_x = OMP_MPO_i * OMP_MPO_whiteWidth;
            OMP_MPO_gc.setFill(OMP_MPO_active ? Color.web("#3A3A3A") : Color.WHITE);
            OMP_MPO_gc.fillRect(OMP_MPO_x, 0, OMP_MPO_whiteWidth, OMP_MPO_height);
            OMP_MPO_gc.setStroke(Color.web("#8A8A8A"));
            OMP_MPO_gc.setLineWidth(1);
            OMP_MPO_gc.strokeRect(OMP_MPO_x + 0.5, 0.5, OMP_MPO_whiteWidth - 1, OMP_MPO_height - 1);
            if (Math.floorMod(OMP_MPO_midi, 12) == 0) {
                OMP_MPO_gc.setFill(OMP_MPO_active ? Color.WHITE : Color.web("#333333"));
                OMP_MPO_gc.fillText("C" + OMP_MPO_MusicTheoryUtil.OMP_MPO_midiToOctave(OMP_MPO_midi), OMP_MPO_x + OMP_MPO_whiteWidth / 2, OMP_MPO_height - 4);
            }
        }
        double OMP_MPO_blackWidth = OMP_MPO_whiteWidth * OMP_MPO_BLACK_KEY_WIDTH_RATIO;
        double OMP_MPO_blackHeight = OMP_MPO_height * OMP_MPO_BLACK_KEY_HEIGHT_RATIO;
        for (int OMP_MPO_midi = OMP_MPO_LOWEST_MIDI; OMP_MPO_midi <= OMP_MPO_HIGHEST_MIDI; OMP_MPO_midi++) {
            if (!OMP_MPO_isBlack(OMP_MPO_midi)) continue;
            double OMP_MPO_x = OMP_MPO_blackKeyX(OMP_MPO_midi, OMP_MPO_whiteWidth, OMP_MPO_blackWidth);
            boolean OMP_MPO_active = OMP_MPO_activeMidi.contains(OMP_MPO_midi);
            OMP_MPO_gc.setFill(OMP_MPO_active ? Color.web("#A6A6A6") : Color.web("#111111"));
            OMP_MPO_gc.fillRoundRect(OMP_MPO_x, 0, OMP_MPO_blackWidth, OMP_MPO_blackHeight, 3, 3);
        }
        OMP_MPO_gc.setTextAlign(TextAlignment.LEFT);
    }

    private int OMP_MPO_keyAt(double OMP_MPO_x, double OMP_MPO_y) {
        double OMP_MPO_width = OMP_MPO_pianoKeyboardCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_pianoKeyboardCanvas.getHeight();
        double OMP_MPO_whiteWidth = OMP_MPO_width / OMP_MPO_WHITE_KEYS.length;
        double OMP_MPO_blackWidth = OMP_MPO_whiteWidth * OMP_MPO_BLACK_KEY_WIDTH_RATIO;
        if (OMP_MPO_y <= OMP_MPO_height * OMP_MPO_BLACK_KEY_HEIGHT_RATIO) {
            for (int OMP_MPO_midi = OMP_MPO_LOWEST_MIDI; OMP_MPO_midi <= OMP_MPO_HIGHEST_MIDI; OMP_MPO_midi++) {
                if (!OMP_MPO_isBlack(OMP_MPO_midi)) continue;
                double OMP_MPO_left = OMP_MPO_blackKeyX(OMP_MPO_midi, OMP_MPO_whiteWidth, OMP_MPO_blackWidth);
                if (OMP_MPO_x >= OMP_MPO_left && OMP_MPO_x <= OMP_MPO_left + OMP_MPO_blackWidth) return OMP_MPO_midi;
            }
        }
        int OMP_MPO_index = (int) Math.floor(OMP_MPO_x / OMP_MPO_whiteWidth);
        return OMP_MPO_index >= 0 && OMP_MPO_index < OMP_MPO_WHITE_KEYS.length ? OMP_MPO_WHITE_KEYS[OMP_MPO_index] : -1;
    }

    private static double OMP_MPO_blackKeyX(int OMP_MPO_midi, double OMP_MPO_whiteWidth, double OMP_MPO_blackWidth) {
        int OMP_MPO_whitesBefore = 0;
        for (int OMP_MPO_white : OMP_MPO_WHITE_KEYS) {
            if (OMP_MPO_white < OMP_MPO_midi) OMP_MPO_whitesBefore++;
        }
        return OMP_MPO_whitesBefore * OMP_MPO_whiteWidth - OMP_MPO_blackWidth / 2;
    }

    private static boolean OMP_MPO_isBlack(int OMP_MPO_midi) {
        return OMP_MPO_BLACK_PITCH_CLASSES.contains(Math.floorMod(OMP_MPO_midi, 12));
    }

    private static int[] OMP_MPO_buildWhiteKeys() {
        List<Integer> OMP_MPO_whites = new ArrayList<>();
        for (int OMP_MPO_midi = OMP_MPO_LOWEST_MIDI; OMP_MPO_midi <= OMP_MPO_HIGHEST_MIDI; OMP_MPO_midi++) {
            if (!OMP_MPO_BLACK_PITCH_CLASSES.contains(Math.floorMod(OMP_MPO_midi, 12))) OMP_MPO_whites.add(OMP_MPO_midi);
        }
        return OMP_MPO_whites.stream().mapToInt(Integer::intValue).toArray();
    }
}
