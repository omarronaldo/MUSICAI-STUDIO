package com.musicai.studio.controller;

import com.musicai.studio.model.OMP_MPO_Project;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.control.Tooltip;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class OMP_MPO_MainController extends OMP_MPO_ContextAwareController {

    @FXML private Label OMP_MPO_projectTitleLabel;
    @FXML private Label OMP_MPO_sidebarModelStatus;
    @FXML private Label OMP_MPO_sidebarFfmpegStatus;
    @FXML private Label OMP_MPO_statusLabel;
    @FXML private ProgressBar OMP_MPO_globalProgress;
    @FXML private StackPane OMP_MPO_contentHost;
    @FXML private Button OMP_MPO_navDashboard;
    @FXML private Button OMP_MPO_navAnalysis;
    @FXML private Button OMP_MPO_navPiano;
    @FXML private Button OMP_MPO_navGuitar;
    @FXML private Button OMP_MPO_navSheet;
    @FXML private Button OMP_MPO_navSettings;
    @FXML private Button OMP_MPO_fullScreenButton;

    private String OMP_MPO_currentView;

    public void OMP_MPO_configureWindowControls(Scene OMP_MPO_scene) {
        Stage OMP_MPO_stage = (Stage) OMP_MPO_scene.getWindow();
        OMP_MPO_fullScreenButton.setTooltip(new Tooltip("Alternar pantalla completa (F11)"));
        OMP_MPO_stage.fullScreenProperty().addListener((OMP_MPO_observable, OMP_MPO_wasFullScreen, OMP_MPO_isFullScreen) ->
                OMP_MPO_fullScreenButton.setText(OMP_MPO_isFullScreen ? "⛶ Salir pantalla completa" : "⛶ Pantalla completa"));
        OMP_MPO_scene.setOnKeyPressed(OMP_MPO_event -> {
            if (OMP_MPO_event.getCode() == KeyCode.F11) {
                OMP_MPO_toggleFullScreen(OMP_MPO_stage);
                OMP_MPO_event.consume();
            } else if (OMP_MPO_event.getCode() == KeyCode.ESCAPE && OMP_MPO_stage.isFullScreen()) {
                OMP_MPO_stage.setFullScreen(false);
                OMP_MPO_event.consume();
            }
        });
    }

    @FXML
    public void OMP_MPO_onMinimizeWindow() {
        Stage OMP_MPO_stage = (Stage) OMP_MPO_contentHost.getScene().getWindow();
        OMP_MPO_stage.setIconified(true);
    }

    @FXML
    public void OMP_MPO_onToggleFullScreen() {
        Stage OMP_MPO_stage = (Stage) OMP_MPO_contentHost.getScene().getWindow();
        OMP_MPO_toggleFullScreen(OMP_MPO_stage);
    }

    private void OMP_MPO_toggleFullScreen(Stage OMP_MPO_stage) {
        OMP_MPO_stage.setFullScreen(!OMP_MPO_stage.isFullScreen());
    }

    @Override
    public void OMP_MPO_setContext(com.musicai.studio.application.OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_refreshProjectTitle();
        OMP_MPO_refreshRuntimeStatus();
        OMP_MPO_showDashboard();
    }

    @FXML
    public void OMP_MPO_showDashboard() { OMP_MPO_loadView("DashboardView.fxml", "dashboard"); }

    @FXML
    public void OMP_MPO_showAnalysis() { OMP_MPO_loadView("AnalysisView.fxml", "analysis"); }

    @FXML
    public void OMP_MPO_showPiano() { OMP_MPO_loadView("PianoView.fxml", "piano"); }

    @FXML
    public void OMP_MPO_showGuitar() { OMP_MPO_loadView("GuitarView.fxml", "guitar"); }

    @FXML
    public void OMP_MPO_showSheet() { OMP_MPO_loadView("SheetView.fxml", "sheet"); }

    @FXML
    public void OMP_MPO_showSettings() { OMP_MPO_loadView("SettingsView.fxml", "settings"); }

    @FXML
    public void OMP_MPO_onNewProject() {
        javafx.scene.control.TextInputDialog OMP_MPO_dialog = new javafx.scene.control.TextInputDialog("Nuevo proyecto");
        OMP_MPO_dialog.setTitle("Nuevo proyecto");
        OMP_MPO_dialog.setHeaderText("Crear proyecto musical");
        OMP_MPO_dialog.setContentText("Nombre:");
        OMP_MPO_dialog.showAndWait().ifPresent(OMP_MPO_name -> {
            String OMP_MPO_trimmed = OMP_MPO_name.trim();
            if (OMP_MPO_trimmed.isEmpty()) {
                OMP_MPO_showMessage(Alert.AlertType.WARNING, "Nombre requerido", "Escribe un nombre para el proyecto.");
                return;
            }
            OMP_MPO_Project OMP_MPO_project = new OMP_MPO_Project(OMP_MPO_trimmed, null);
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_project);
            OMP_MPO_context.OMP_MPO_setCurrentProject(OMP_MPO_project);
            OMP_MPO_refreshProjectTitle();
            OMP_MPO_statusLabel.setText("Proyecto creado: " + OMP_MPO_trimmed);
        });
    }

    @FXML
    public void OMP_MPO_onOpenProject() {
        List<OMP_MPO_Project> OMP_MPO_projects = OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_findAll();
        if (OMP_MPO_projects.isEmpty()) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Proyectos", "Todavía no hay proyectos guardados.");
            return;
        }
        List<String> OMP_MPO_names = OMP_MPO_projects.stream().map(OMP_MPO_Project::OMP_MPO_getName).toList();
        javafx.scene.control.ChoiceDialog<String> OMP_MPO_dialog =
                new javafx.scene.control.ChoiceDialog<>(OMP_MPO_names.get(0), OMP_MPO_names);
        OMP_MPO_dialog.setTitle("Abrir proyecto");
        OMP_MPO_dialog.setHeaderText("Selecciona un proyecto guardado");
        OMP_MPO_dialog.setContentText("Proyecto:");
        OMP_MPO_dialog.showAndWait().ifPresent(OMP_MPO_name -> OMP_MPO_projects.stream()
                .filter(OMP_MPO_project -> OMP_MPO_project.OMP_MPO_getName().equals(OMP_MPO_name))
                .findFirst()
                .ifPresent(this::OMP_MPO_openProject));
    }

    public void OMP_MPO_openProject(OMP_MPO_Project OMP_MPO_summary) {
        OMP_MPO_Project OMP_MPO_project = OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_findById(OMP_MPO_summary.OMP_MPO_getId()).orElse(OMP_MPO_summary);
        OMP_MPO_context.OMP_MPO_setCurrentProject(OMP_MPO_project);
        OMP_MPO_refreshProjectTitle();
        if (OMP_MPO_project.OMP_MPO_getAudioFilePath() != null && !OMP_MPO_project.OMP_MPO_getAudioFilePath().isBlank()) {
            OMP_MPO_importAudio(Path.of(OMP_MPO_project.OMP_MPO_getAudioFilePath()));
        } else {
            OMP_MPO_statusLabel.setText("Proyecto abierto: " + OMP_MPO_project.OMP_MPO_getName());
            OMP_MPO_showDashboard();
        }
    }

    @FXML
    public void OMP_MPO_onSaveProject() {
        OMP_MPO_Project OMP_MPO_project = OMP_MPO_context.OMP_MPO_getCurrentProject();
        if (OMP_MPO_project == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Guardar proyecto", "Crea o abre un proyecto primero.");
            return;
        }
        OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_project);
        OMP_MPO_refreshProjectTitle();
        OMP_MPO_statusLabel.setText("Proyecto guardado localmente.");
    }

    @FXML
    public void OMP_MPO_onImportAudio() {
        FileChooser OMP_MPO_chooser = new FileChooser();
        OMP_MPO_chooser.setTitle("Importar archivo de audio");
        OMP_MPO_chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Archivos de audio", "*.wav", "*.mp3", "*.flac", "*.ogg", "*.aiff", "*.aif", "*.m4a"));
        Stage OMP_MPO_stage = (Stage) OMP_MPO_contentHost.getScene().getWindow();
        java.io.File OMP_MPO_selected = OMP_MPO_chooser.showOpenDialog(OMP_MPO_stage);
        if (OMP_MPO_selected != null) {
            OMP_MPO_importAudio(OMP_MPO_selected.toPath());
        }
    }

    private void OMP_MPO_importAudio(Path OMP_MPO_path) {
        if (!OMP_MPO_context.OMP_MPO_getAudioImporter().OMP_MPO_isSupported(OMP_MPO_path)) {
            OMP_MPO_showMessage(Alert.AlertType.WARNING, "Formato no compatible",
                    "El formato seleccionado no es compatible. El archivo original no fue modificado.");
            return;
        }
        OMP_MPO_Project OMP_MPO_project = OMP_MPO_context.OMP_MPO_getCurrentProject();
        if (OMP_MPO_project == null) {
            OMP_MPO_project = new OMP_MPO_Project(OMP_MPO_stripExtension(OMP_MPO_path.getFileName().toString()), OMP_MPO_path.toAbsolutePath().toString());
            OMP_MPO_context.OMP_MPO_setCurrentProject(OMP_MPO_project);
        } else {
            OMP_MPO_project.OMP_MPO_setAudioFilePath(OMP_MPO_path.toAbsolutePath().toString());
        }
        OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_saveProject(OMP_MPO_project);
        OMP_MPO_refreshProjectTitle();
        OMP_MPO_showAnalysis();
        if (OMP_MPO_contentHost.getChildren().isEmpty()) {
            return;
        }
        Object OMP_MPO_controller = OMP_MPO_contentHost.getChildren().get(0).getProperties().get("controller");
        if (OMP_MPO_controller instanceof OMP_MPO_AnalysisController OMP_MPO_analysisController) {
            OMP_MPO_analysisController.OMP_MPO_importAudio(OMP_MPO_path);
        } else {
            OMP_MPO_showMessage(Alert.AlertType.ERROR, "Importación", "No se pudo inicializar la vista de análisis.");
        }
    }

    @FXML public void OMP_MPO_onExportMidi() { OMP_MPO_showExportUnavailable("MIDI"); }
    @FXML public void OMP_MPO_onExportMusicXml() { OMP_MPO_showExportUnavailable("MusicXML"); }
    @FXML public void OMP_MPO_onExportPdf() { OMP_MPO_showExportUnavailable("PDF"); }
    @FXML public void OMP_MPO_onExportCsv() { OMP_MPO_showExportUnavailable("CSV"); }
    @FXML public void OMP_MPO_onExportWav() { OMP_MPO_showExportUnavailable("WAV"); }

    @FXML
    public void OMP_MPO_onUndo() {
        if (OMP_MPO_context.OMP_MPO_undoNoteEdit()) {
            OMP_MPO_statusLabel.setText("Última edición de notas deshecha.");
            OMP_MPO_refreshCurrentView();
        } else {
            OMP_MPO_statusLabel.setText("No hay ediciones de notas para deshacer.");
        }
    }

    @FXML
    public void OMP_MPO_onRedo() {
        if (OMP_MPO_context.OMP_MPO_redoNoteEdit()) {
            OMP_MPO_statusLabel.setText("Edición de notas restaurada.");
            OMP_MPO_refreshCurrentView();
        } else {
            OMP_MPO_statusLabel.setText("No hay ediciones de notas para rehacer.");
        }
    }

    private void OMP_MPO_showExportUnavailable(String OMP_MPO_format) {
        OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Exportación " + OMP_MPO_format,
                "La exportación " + OMP_MPO_format + " todavía no está implementada; no se generó ningún archivo.");
    }

    private void OMP_MPO_loadView(String OMP_MPO_resource, String OMP_MPO_viewName) {
        if (OMP_MPO_context == null || OMP_MPO_currentView != null && OMP_MPO_currentView.equals(OMP_MPO_viewName)) {
            return;
        }
        try {
            FXMLLoader OMP_MPO_loader = new FXMLLoader(getClass().getResource("/fxml/" + OMP_MPO_resource));
            Parent OMP_MPO_page = OMP_MPO_loader.load();
            Object OMP_MPO_controller = OMP_MPO_loader.getController();
            if (OMP_MPO_controller instanceof OMP_MPO_ContextAwareController OMP_MPO_awareController) {
                OMP_MPO_awareController.OMP_MPO_setContext(OMP_MPO_context);
            }
            if (OMP_MPO_controller instanceof OMP_MPO_DashboardController OMP_MPO_dashboardController) {
                OMP_MPO_dashboardController.OMP_MPO_setMainController(this);
            }
            if (!OMP_MPO_contentHost.getChildren().isEmpty()) {
                Object OMP_MPO_previousController = OMP_MPO_contentHost.getChildren().get(0).getProperties().get("controller");
                if (OMP_MPO_previousController instanceof OMP_MPO_ContextAwareController OMP_MPO_previous) {
                    OMP_MPO_previous.OMP_MPO_onViewHidden();
                }
            }
            OMP_MPO_page.getProperties().put("controller", OMP_MPO_controller);
            OMP_MPO_contentHost.getChildren().setAll(OMP_MPO_page);
            OMP_MPO_currentView = OMP_MPO_viewName;
            OMP_MPO_updateNavigation(OMP_MPO_viewName);
            if (OMP_MPO_statusLabel != null) {
                OMP_MPO_statusLabel.setText("Listo. Procesamiento local; no se realizan solicitudes de red.");
            }
        } catch (IOException OMP_MPO_e) {
            OMP_MPO_showMessage(Alert.AlertType.ERROR, "Error al abrir módulo",
                    "No se pudo cargar " + OMP_MPO_resource + ": " + OMP_MPO_e.getMessage());
        }
    }

    private void OMP_MPO_refreshCurrentView() {
        String OMP_MPO_view = OMP_MPO_currentView;
        OMP_MPO_currentView = null;
        switch (OMP_MPO_view == null ? "" : OMP_MPO_view) {
            case "analysis" -> OMP_MPO_showAnalysis();
            case "piano" -> OMP_MPO_showPiano();
            case "guitar" -> OMP_MPO_showGuitar();
            case "sheet" -> OMP_MPO_showSheet();
            case "settings" -> OMP_MPO_showSettings();
            default -> OMP_MPO_showDashboard();
        }
    }

    private void OMP_MPO_updateNavigation(String OMP_MPO_activeView) {
        OMP_MPO_setActive(OMP_MPO_navDashboard, "dashboard".equals(OMP_MPO_activeView));
        OMP_MPO_setActive(OMP_MPO_navAnalysis, "analysis".equals(OMP_MPO_activeView));
        OMP_MPO_setActive(OMP_MPO_navPiano, "piano".equals(OMP_MPO_activeView));
        OMP_MPO_setActive(OMP_MPO_navGuitar, "guitar".equals(OMP_MPO_activeView));
        OMP_MPO_setActive(OMP_MPO_navSheet, "sheet".equals(OMP_MPO_activeView));
        OMP_MPO_setActive(OMP_MPO_navSettings, "settings".equals(OMP_MPO_activeView));
    }

    private void OMP_MPO_setActive(Button OMP_MPO_button, boolean OMP_MPO_active) {
        if (OMP_MPO_button != null) {
            OMP_MPO_button.getStyleClass().remove("nav-button-active");
            if (OMP_MPO_active) {
                OMP_MPO_button.getStyleClass().add("nav-button-active");
            }
        }
    }

    private void OMP_MPO_refreshProjectTitle() {
        if (OMP_MPO_projectTitleLabel != null) {
            OMP_MPO_Project OMP_MPO_project = OMP_MPO_context.OMP_MPO_getCurrentProject();
            OMP_MPO_projectTitleLabel.setText(OMP_MPO_project == null ? "Sin proyecto activo" : OMP_MPO_project.OMP_MPO_getName());
        }
    }

    private void OMP_MPO_refreshRuntimeStatus() {
        if (OMP_MPO_context == null) {
            return;
        }
        boolean OMP_MPO_pitchReady = OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_isModelReady(
                com.musicai.studio.ai.OMP_MPO_ModelManager.OMP_MPO_MODEL_BASIC_PITCH);
        OMP_MPO_sidebarModelStatus.setText(OMP_MPO_pitchReady
                ? "Basic Pitch listo para transcripción local."
                : "Modelo Basic Pitch faltante o inválido. El análisis DSP permanece disponible.");
        OMP_MPO_sidebarFfmpegStatus.setText("FFmpeg: "
                + (new com.musicai.studio.audio.OMP_MPO_AudioDecoder().OMP_MPO_isFfmpegAvailable() ? "Disponible" : "No encontrado"));
    }

    private String OMP_MPO_stripExtension(String OMP_MPO_name) {
        int OMP_MPO_dot = OMP_MPO_name.lastIndexOf('.');
        return OMP_MPO_dot > 0 ? OMP_MPO_name.substring(0, OMP_MPO_dot) : OMP_MPO_name;
    }
}
