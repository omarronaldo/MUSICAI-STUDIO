package com.musicai.studio.controller;

import com.musicai.studio.model.OMP_MPO_AnalysisResult;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.util.OMP_MPO_MusicTheoryUtil;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.paint.Color;

public final class OMP_MPO_SheetController extends OMP_MPO_ContextAwareController {

    @FXML private ComboBox<String> OMP_MPO_quantizationCombo;
    @FXML private ComboBox<String> OMP_MPO_timeSignatureCombo;
    @FXML private Label OMP_MPO_sheetSummaryLabel;
    @FXML private Canvas OMP_MPO_sheetCanvas;
    private OMP_MPO_MusicalNote OMP_MPO_selectedNote;

    @FXML
    public void initialize() {
        OMP_MPO_quantizationCombo.getItems().setAll("Sin cuantizar", "1/4", "1/8", "1/16");
        OMP_MPO_quantizationCombo.setValue("Sin cuantizar");
        OMP_MPO_timeSignatureCombo.getItems().setAll("4/4", "3/4", "6/8", "2/4");
        OMP_MPO_timeSignatureCombo.setValue("4/4");
        OMP_MPO_sheetCanvas.setOnMouseClicked(OMP_MPO_event -> {
            if (OMP_MPO_context != null && OMP_MPO_context.OMP_MPO_getCurrentAnalysis() != null) {
                OMP_MPO_selectedNote = OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().stream()
                        .min(java.util.Comparator.comparingDouble(OMP_MPO_note ->
                                Math.abs(OMP_MPO_note.OMP_MPO_getStartSeconds() * 90 - OMP_MPO_event.getX())))
                        .orElse(null);
            }
        });
    }

    @Override
    public void OMP_MPO_setContext(com.musicai.studio.application.OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_drawSheet();
    }

    @FXML
    public void OMP_MPO_onApplyQuantization() {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Cuantización", "No hay notas analizadas para cuantizar.");
            return;
        }
        String OMP_MPO_selection = OMP_MPO_quantizationCombo.getValue();
        if (OMP_MPO_selection == null || "Sin cuantizar".equals(OMP_MPO_selection)) return;
        int OMP_MPO_denominator = Integer.parseInt(OMP_MPO_selection.substring(OMP_MPO_selection.indexOf('/') + 1));
        double OMP_MPO_gridSeconds = 60.0 / Math.max(1.0, OMP_MPO_result.OMP_MPO_getBpm()) * 4.0 / OMP_MPO_denominator;
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_result.OMP_MPO_getNotes()) {
            double OMP_MPO_start = Math.rint(OMP_MPO_note.OMP_MPO_getStartSeconds() / OMP_MPO_gridSeconds) * OMP_MPO_gridSeconds;
            double OMP_MPO_end = Math.rint(OMP_MPO_note.OMP_MPO_getEndSeconds() / OMP_MPO_gridSeconds) * OMP_MPO_gridSeconds;
            OMP_MPO_note.OMP_MPO_setStartSeconds(Math.max(0.0, OMP_MPO_start));
            OMP_MPO_note.OMP_MPO_setEndSeconds(Math.max(OMP_MPO_note.OMP_MPO_getStartSeconds() + OMP_MPO_gridSeconds, OMP_MPO_end));
            OMP_MPO_note.OMP_MPO_setQuantizedDuration(OMP_MPO_selection);
        }
        OMP_MPO_saveAndDraw();
    }

    @FXML public void OMP_MPO_onExportMusicXml() { OMP_MPO_unavailableExport("MusicXML"); }
    @FXML public void OMP_MPO_onExportPdf() { OMP_MPO_unavailableExport("PDF"); }

    @FXML
    public void OMP_MPO_onAddNote() {
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Partitura", "Ejecuta un análisis antes de editar.");
            return;
        }
        TextInputDialog OMP_MPO_dialog = new TextInputDialog("C4,0,0.5");
        OMP_MPO_dialog.setTitle("Agregar nota a la partitura");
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
                OMP_MPO_context.OMP_MPO_recordNoteEdit();
                OMP_MPO_MusicalNote OMP_MPO_note = new OMP_MPO_MusicalNote(OMP_MPO_midi, OMP_MPO_start, OMP_MPO_start + OMP_MPO_duration, 0.8, 1.0, "main");
                OMP_MPO_result.OMP_MPO_getNotes().add(OMP_MPO_note);
                OMP_MPO_selectedNote = OMP_MPO_note;
                OMP_MPO_saveAndDraw();
            } catch (IllegalArgumentException OMP_MPO_exception) {
                OMP_MPO_showMessage(Alert.AlertType.WARNING, "Nota no válida", OMP_MPO_exception.getMessage());
            }
        });
    }

    @FXML
    public void OMP_MPO_onTransposeUp() {
        OMP_MPO_transpose(1);
    }

    @FXML
    public void OMP_MPO_onTransposeDown() {
        OMP_MPO_transpose(-1);
    }

    private void OMP_MPO_transpose(int OMP_MPO_semitones) {
        if (OMP_MPO_selectedNote == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Transposición", "Selecciona una nota en el pentagrama.");
            return;
        }
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        OMP_MPO_selectedNote.OMP_MPO_setMidiNumber(Math.max(0, Math.min(127, OMP_MPO_selectedNote.OMP_MPO_getMidiNumber() + OMP_MPO_semitones)));
        OMP_MPO_saveAndDraw();
    }

    @FXML
    public void OMP_MPO_onDeleteSelected() {
        if (OMP_MPO_selectedNote == null || OMP_MPO_context.OMP_MPO_getCurrentAnalysis() == null) return;
        OMP_MPO_context.OMP_MPO_recordNoteEdit();
        OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().remove(OMP_MPO_selectedNote);
        OMP_MPO_selectedNote = null;
        OMP_MPO_saveAndDraw();
    }

    private void OMP_MPO_unavailableExport(String OMP_MPO_format) {
        OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Exportación " + OMP_MPO_format,
                "La exportación " + OMP_MPO_format + " todavía no está implementada; no se generó ningún archivo.");
    }

    private void OMP_MPO_saveAndDraw() {
        if (OMP_MPO_context.OMP_MPO_getCurrentProject() != null) {
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_context.OMP_MPO_getCurrentProject());
        }
        OMP_MPO_drawSheet();
    }

    private void OMP_MPO_drawSheet() {
        if (OMP_MPO_sheetCanvas == null) return;
        GraphicsContext OMP_MPO_gc = OMP_MPO_sheetCanvas.getGraphicsContext2D();
        double OMP_MPO_width = OMP_MPO_sheetCanvas.getWidth();
        double OMP_MPO_height = OMP_MPO_sheetCanvas.getHeight();
        OMP_MPO_gc.setFill(Color.WHITE);
        OMP_MPO_gc.fillRect(0, 0, OMP_MPO_width, OMP_MPO_height);
        OMP_MPO_gc.setStroke(Color.BLACK);
        double OMP_MPO_top = 100;
        for (int OMP_MPO_line = 0; OMP_MPO_line < 5; OMP_MPO_line++) {
            OMP_MPO_gc.strokeLine(45, OMP_MPO_top + OMP_MPO_line * 14, OMP_MPO_width - 30, OMP_MPO_top + OMP_MPO_line * 14);
        }
        OMP_MPO_gc.setFill(Color.BLACK);
        OMP_MPO_gc.fillText("𝄞", 52, OMP_MPO_top + 44);
        OMP_MPO_AnalysisResult OMP_MPO_result = OMP_MPO_context == null ? null : OMP_MPO_context.OMP_MPO_getCurrentAnalysis();
        if (OMP_MPO_result == null) {
            OMP_MPO_gc.fillText("Las notas transcritas aparecerán aquí. La posición representa una estimación visual.", 130, OMP_MPO_top + 40);
            OMP_MPO_sheetSummaryLabel.setText("Sin análisis | Compás: " + OMP_MPO_timeSignatureCombo.getValue());
            return;
        }
        OMP_MPO_sheetSummaryLabel.setText("Armadura: "
                + (OMP_MPO_result.OMP_MPO_getKeySignature() == null ? "—" : OMP_MPO_result.OMP_MPO_getKeySignature().OMP_MPO_getDisplayName())
                + " | Compás: " + OMP_MPO_timeSignatureCombo.getValue()
                + " | Las duraciones son estimadas; revisa antes de exportar.");
        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_result.OMP_MPO_getNotes()) {
            double OMP_MPO_x = 130 + OMP_MPO_note.OMP_MPO_getStartSeconds() * 90;
            double OMP_MPO_y = OMP_MPO_top + 56 - (OMP_MPO_note.OMP_MPO_getMidiNumber() - 60) * 3.5;
            if (OMP_MPO_y < OMP_MPO_top - 16 || OMP_MPO_y > OMP_MPO_top + 78) continue;
            OMP_MPO_gc.setFill(Color.BLACK);
            OMP_MPO_gc.fillOval(OMP_MPO_x, OMP_MPO_y, 10, 7);
            OMP_MPO_gc.setStroke(Color.BLACK);
            OMP_MPO_gc.strokeLine(OMP_MPO_x + 9, OMP_MPO_y + 2, OMP_MPO_x + 9, OMP_MPO_y - 25);
        }
    }
}
