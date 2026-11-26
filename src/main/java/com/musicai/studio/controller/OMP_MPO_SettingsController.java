package com.musicai.studio.controller;

import com.musicai.studio.model.OMP_MPO_ModelInfo;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.nio.file.Files;
import java.nio.file.Path;

public final class OMP_MPO_SettingsController extends OMP_MPO_ContextAwareController {

    @FXML private TableView<OMP_MPO_ModelInfo> OMP_MPO_modelRegistryTable;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colId;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colName;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colVersion;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colSize;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colSha;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colStatus;
    @FXML private TableColumn<OMP_MPO_ModelInfo, String> OMP_MPO_colSignature;
    @FXML private TextArea OMP_MPO_modelInstructionsArea;
    @FXML private ComboBox<Integer> OMP_MPO_sampleRateCombo;
    @FXML private ComboBox<Integer> OMP_MPO_fftSizeCombo;
    @FXML private Slider OMP_MPO_confidenceSlider;
    @FXML private CheckBox OMP_MPO_normalizeAudioCheck;
    @FXML private Label OMP_MPO_dbPathLabel;
    @FXML private Label OMP_MPO_ffmpegPathLabel;
    @FXML private Label OMP_MPO_settingsFeedbackLabel;

    @FXML
    public void initialize() {
        OMP_MPO_colId.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(OMP_MPO_value.getValue().OMP_MPO_getId()));
        OMP_MPO_colName.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(OMP_MPO_value.getValue().OMP_MPO_getName()));
        OMP_MPO_colVersion.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(OMP_MPO_value.getValue().OMP_MPO_getVersion()));
        OMP_MPO_colSize.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(Long.toString(OMP_MPO_value.getValue().OMP_MPO_getActualSizeBytes())));
        OMP_MPO_colSha.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(OMP_MPO_value.getValue().OMP_MPO_getActualSha256()));
        OMP_MPO_colStatus.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(OMP_MPO_value.getValue().OMP_MPO_getStatus().OMP_MPO_getLabel()));
        OMP_MPO_colSignature.setCellValueFactory(OMP_MPO_value -> OMP_MPO_property(
                OMP_MPO_value.getValue().OMP_MPO_getInputSignature() == null ? "Sin inspeccionar" : OMP_MPO_value.getValue().OMP_MPO_getInputSignature()));
        OMP_MPO_sampleRateCombo.getItems().setAll(16000, 22050, 44100, 48000);
        OMP_MPO_fftSizeCombo.getItems().setAll(2048, 4096, 8192);
    }

    private javafx.beans.property.SimpleStringProperty OMP_MPO_property(String OMP_MPO_value) {
        return new javafx.beans.property.SimpleStringProperty(OMP_MPO_value == null ? "—" : OMP_MPO_value);
    }

    @Override
    public void OMP_MPO_setContext(com.musicai.studio.application.OMP_MPO_StudioContext OMP_MPO_context) {
        super.OMP_MPO_setContext(OMP_MPO_context);
        OMP_MPO_sampleRateCombo.setValue(OMP_MPO_context.OMP_MPO_getSampleRate());
        OMP_MPO_confidenceSlider.setValue(OMP_MPO_context.OMP_MPO_getConfidenceThreshold());
        OMP_MPO_normalizeAudioCheck.setSelected(OMP_MPO_context.OMP_MPO_isNormalizeAudio());
        OMP_MPO_dbPathLabel.setText("SQLite: " + OMP_MPO_context.OMP_MPO_getDatabaseManager().OMP_MPO_getDbPath().toAbsolutePath());
        OMP_MPO_ffmpegPathLabel.setText("FFmpeg: " + new com.musicai.studio.audio.OMP_MPO_AudioDecoder()
                .OMP_MPO_resolveFfmpegExecutable().map(Path::toString).orElse("no encontrado"));
        OMP_MPO_modelInstructionsArea.setText(OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_getOfflineInstallInstructions());
        OMP_MPO_refreshModelTable();
    }

    @FXML
    public void OMP_MPO_onRevalidateModels() {
        OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_refreshRegistry();
        OMP_MPO_refreshModelTable();
        OMP_MPO_settingsFeedbackLabel.setText("Registro de modelos revalidado localmente.");
    }

    @FXML
    public void OMP_MPO_onInstallLocalModel() {
        OMP_MPO_ModelInfo OMP_MPO_selected = OMP_MPO_modelRegistryTable.getSelectionModel().getSelectedItem();
        if (OMP_MPO_selected == null) {
            OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Instalar modelo", "Selecciona primero un modelo de la tabla.");
            return;
        }
        FileChooser OMP_MPO_chooser = new FileChooser();
        OMP_MPO_chooser.setTitle("Seleccionar modelo ONNX local");
        OMP_MPO_chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Modelos ONNX", "*.onnx"));
        java.io.File OMP_MPO_file = OMP_MPO_chooser.showOpenDialog(OMP_MPO_modelRegistryTable.getScene().getWindow());
        if (OMP_MPO_file == null) return;
        try {
            OMP_MPO_ModelInfo OMP_MPO_installed = OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_installLocalModel(OMP_MPO_selected.OMP_MPO_getId(), OMP_MPO_file.toPath());
            OMP_MPO_refreshModelTable();
            OMP_MPO_settingsFeedbackLabel.setText("Validación después de instalar: " + OMP_MPO_installed.OMP_MPO_getStatus().OMP_MPO_getLabel());
            if (OMP_MPO_installed.OMP_MPO_getStatus() != OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.READY) {
                OMP_MPO_showMessage(Alert.AlertType.WARNING, "Modelo no válido", OMP_MPO_installed.OMP_MPO_getMessage());
            }
        } catch (java.io.IOException | IllegalArgumentException OMP_MPO_exception) {
            OMP_MPO_showMessage(Alert.AlertType.ERROR, "No se pudo instalar el modelo", OMP_MPO_exception.getMessage());
        }
    }

    @FXML
    public void OMP_MPO_onSaveSettings() {
        try {
            OMP_MPO_context.OMP_MPO_setSampleRate(OMP_MPO_sampleRateCombo.getValue());
            OMP_MPO_context.OMP_MPO_setConfidenceThreshold(OMP_MPO_confidenceSlider.getValue());
            OMP_MPO_context.OMP_MPO_setNormalizeAudio(OMP_MPO_normalizeAudioCheck.isSelected());
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_putSetting("sampleRate", OMP_MPO_sampleRateCombo.getValue().toString());
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_putSetting("fftSize", OMP_MPO_fftSizeCombo.getValue().toString());
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_putSetting("confidenceThreshold", Double.toString(OMP_MPO_confidenceSlider.getValue()));
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_putSetting("normalizeAudio", Boolean.toString(OMP_MPO_normalizeAudioCheck.isSelected()));
            OMP_MPO_settingsFeedbackLabel.setText("Configuración guardada en SQLite local.");
        } catch (RuntimeException OMP_MPO_exception) {
            OMP_MPO_showMessage(Alert.AlertType.ERROR, "Error de configuración", OMP_MPO_exception.getMessage());
        }
    }

    @FXML
    public void OMP_MPO_onBackupDatabase() {
        FileChooser OMP_MPO_chooser = new FileChooser();
        OMP_MPO_chooser.setTitle("Guardar copia de seguridad SQLite");
        OMP_MPO_chooser.setInitialFileName("musicai-backup.db");
        OMP_MPO_chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Base de datos SQLite", "*.db"));
        java.io.File OMP_MPO_output = OMP_MPO_chooser.showSaveDialog(OMP_MPO_modelRegistryTable.getScene().getWindow());
        if (OMP_MPO_output == null) return;
        try {
            OMP_MPO_context.OMP_MPO_getDatabaseManager().OMP_MPO_backupTo(OMP_MPO_output.toPath());
            OMP_MPO_settingsFeedbackLabel.setText("Copia creada: " + OMP_MPO_output.getAbsolutePath());
        } catch (RuntimeException OMP_MPO_exception) {
            OMP_MPO_showMessage(Alert.AlertType.ERROR, "Error de copia de seguridad", OMP_MPO_exception.getMessage());
        }
    }

    @FXML
    public void OMP_MPO_onOpenExportsFolder() {
        try {
            Path OMP_MPO_folder = com.musicai.studio.util.OMP_MPO_AppPaths.OMP_MPO_exportsDir();
            Files.createDirectories(OMP_MPO_folder);
            if (!Desktop.isDesktopSupported()) {
                OMP_MPO_showMessage(Alert.AlertType.INFORMATION, "Exportaciones", "Carpeta: " + OMP_MPO_folder);
                return;
            }
            Desktop.getDesktop().open(OMP_MPO_folder.toFile());
        } catch (java.io.IOException OMP_MPO_exception) {
            OMP_MPO_showMessage(Alert.AlertType.ERROR, "No se pudo abrir la carpeta", OMP_MPO_exception.getMessage());
        }
    }

    private void OMP_MPO_refreshModelTable() {
        OMP_MPO_modelRegistryTable.getItems().setAll(OMP_MPO_context.OMP_MPO_getModelManager().OMP_MPO_getRegisteredModels());
    }
}
