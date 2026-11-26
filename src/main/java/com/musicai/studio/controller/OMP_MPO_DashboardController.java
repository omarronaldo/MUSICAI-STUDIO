package com.musicai.studio.controller;

import com.musicai.studio.model.OMP_MPO_ModelInfo;
import com.musicai.studio.model.OMP_MPO_Project;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public final class OMP_MPO_DashboardController extends OMP_MPO_ContextAwareController {

    @FXML private Label OMP_MPO_heroTuningLabel;
    @FXML private Label OMP_MPO_statProjectsCount;
    @FXML private Label OMP_MPO_statModelsCount;
    @FXML private Label OMP_MPO_statModelsDetail;
    @FXML private Label OMP_MPO_statExportsCount;
    @FXML private Label OMP_MPO_statFfmpegReady;
    @FXML private TableView<OMP_MPO_Project> OMP_MPO_recentProjectsTable;
    @FXML private TableColumn<OMP_MPO_Project, String> OMP_MPO_colProjectName;
    @FXML private TableColumn<OMP_MPO_Project, String> OMP_MPO_colProjectFile;
    @FXML private TableColumn<OMP_MPO_Project, String> OMP_MPO_colProjectUpdated;
    @FXML private TableView<OMP_MPO_ModelInfo> OMP_MPO_modelsStatusTable;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colModelName;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colModelTask;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colModelStatus;

    private OMP_MPO_MainController OMP_MPO_mainController;

    public void OMP_MPO_setMainController(OMP_MPO_MainController OMP_MPO_mainController) {
        this.OMP_MPO_mainController = OMP_MPO_mainController;
        OMP_MPO_refreshDashboard();
    }

    @Override
    public void OMP_MPO_setContext(com.musicai.studio.application.OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_configureTables();
        OMP_MPO_refreshDashboard();
    }

    @FXML
    public void initialize() {
        OMP_MPO_colProjectName.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(OMP_MPO_value.getValue().OMP_MPO_getName()));
        OMP_MPO_colProjectFile.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(
                OMP_MPO_value.getValue().OMP_MPO_getAudioFilePath() == null ? "—" : OMP_MPO_value.getValue().OMP_MPO_getAudioFilePath()));
        OMP_MPO_colProjectUpdated.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                        .withZone(ZoneId.systemDefault()).format(OMP_MPO_value.getValue().OMP_MPO_getUpdatedAt())));
        OMP_MPO_colModelName.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(OMP_MPO_value.getValue().OMP_MPO_getName()));
        OMP_MPO_colModelTask.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(OMP_MPO_value.getValue().OMP_MPO_getTaskType()));
        OMP_MPO_colModelStatus.setCellValueFactory(OMP_MPO_value -> new SimpleStringProperty(OMP_MPO_value.getValue().OMP_MPO_getStatus().OMP_MPO_getLabel()));
    }

    private void OMP_MPO_configureTables() {
        if (OMP_MPO_context != null) {
            OMP_MPO_refreshDashboard();
        }
    }

    @FXML
    public void OMP_MPO_refreshDashboard() {
        if (OMP_MPO_context == null || OMP_MPO_recentProjectsTable == null) {
            return;
        }
        OMP_MPO_recentProjectsTable.getItems().setAll(OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_findAll());
        OMP_MPO_modelsStatusTable.getItems().setAll(OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_getRegisteredModels());
        OMP_MPO_statProjectsCount.setText(Integer.toString(OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_countProjects()));
        OMP_MPO_statExportsCount.setText(Integer.toString(OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_countExports()));
        long OMP_MPO_readyModels = OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_getRegisteredModels().stream()
                .filter(OMP_MPO_model -> OMP_MPO_model.OMP_MPO_getStatus() == OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.READY).count();
        OMP_MPO_statModelsCount.setText(OMP_MPO_readyModels + " / " + OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_getRegisteredModels().size());
        OMP_MPO_statModelsDetail.setText(OMP_MPO_readyModels == 0 ? "Sin modelos ONNX locales listos" : "Modelos validados por SHA-256");
        boolean OMP_MPO_ffmpeg = new com.musicai.studio.audio.OMP_MPO_AudioDecoder().OMP_MPO_isFfmpegAvailable();
        OMP_MPO_statFfmpegReady.setText(OMP_MPO_ffmpeg ? "Disponible" : "No encontrado");
        OMP_MPO_heroTuningLabel.setText("Afinación: A4 = 440.0 Hz");
    }

    @FXML public void OMP_MPO_onNewProject() { OMP_MPO_mainController.OMP_MPO_onNewProject(); }
    @FXML public void OMP_MPO_onImportSong() { OMP_MPO_mainController.OMP_MPO_onImportAudio(); }
    @FXML public void OMP_MPO_onOpenProject() { OMP_MPO_mainController.OMP_MPO_onOpenProject(); }
    @FXML public void OMP_MPO_openAnalysisModule() { OMP_MPO_mainController.OMP_MPO_showAnalysis(); }
    @FXML public void OMP_MPO_openPianoModule() { OMP_MPO_mainController.OMP_MPO_showPiano(); }
    @FXML public void OMP_MPO_openGuitarModule() { OMP_MPO_mainController.OMP_MPO_showGuitar(); }
    @FXML public void OMP_MPO_openSheetModule() { OMP_MPO_mainController.OMP_MPO_showSheet(); }
    @FXML public void OMP_MPO_openSettingsModule() { OMP_MPO_mainController.OMP_MPO_showSettings(); }

    @FXML
    public void OMP_MPO_onOpenSelectedProject() {
        OMP_MPO_Project OMP_MPO_selected = OMP_MPO_recentProjectsTable.getSelectionModel().getSelectedItem();
        if (OMP_MPO_selected != null) {
            OMP_MPO_mainController.OMP_MPO_openProject(OMP_MPO_selected);
        }
    }

    @FXML
    public void OMP_MPO_onDeleteSelectedProject() {
        OMP_MPO_Project OMP_MPO_selected = OMP_MPO_recentProjectsTable.getSelectionModel().getSelectedItem();
        if (OMP_MPO_selected == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Eliminar proyecto", "Selecciona un proyecto primero.");
            return;
        }
        Alert OMP_MPO_confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el proyecto \"" + OMP_MPO_selected.OMP_MPO_getName() + "\"? Esta acción no se puede deshacer.",
                ButtonType.CANCEL, ButtonType.OK);
        OMP_MPO_confirm.setTitle("Confirmar eliminación");
        OMP_MPO_confirm.setHeaderText(null);
        Optional<ButtonType> OMP_MPO_answer = OMP_MPO_confirm.showAndWait();
        if (OMP_MPO_answer.orElse(ButtonType.CANCEL) == ButtonType.OK) {
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_deleteById(OMP_MPO_selected.OMP_MPO_getId());
            if (OMP_MPO_context.OMP_MPO_getCurrentProject() != null
                    && OMP_MPO_context.OMP_MPO_getCurrentProject().OMP_MPO_getId().equals(OMP_MPO_selected.OMP_MPO_getId())) {
                OMP_MPO_context.OMP_MPO_setCurrentProject(null);
                OMP_MPO_context.OMP_MPO_setImportedAudio(null);
            }
            OMP_MPO_refreshDashboard();
        }
    }
}
