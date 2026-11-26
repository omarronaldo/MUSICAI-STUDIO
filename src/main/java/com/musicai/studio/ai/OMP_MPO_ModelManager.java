package com.musicai.studio.ai;

import ai.onnxruntime.OrtSession;
import com.musicai.studio.model.OMP_MPO_ModelInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OMP_MPO_ModelManager implements AutoCloseable {

    public static final String OMP_MPO_MODEL_BASIC_PITCH = "basic-pitch";
    public static final String OMP_MPO_MODEL_HTDEMUCS = "htdemucs";

    private final Path OMP_MPO_workspaceDir;
    private final OMP_MPO_OnnxInferenceEngine OMP_MPO_inferenceEngine;
    private final OMP_MPO_ModelValidator OMP_MPO_validator;
    private final OMP_MPO_ModelLoader OMP_MPO_loader;
    private final List<OMP_MPO_ModelInfo> OMP_MPO_registeredModels = new ArrayList<>();

    public OMP_MPO_ModelManager() {
        this(com.musicai.studio.util.OMP_MPO_AppPaths.OMP_MPO_resourceRoot());
    }

    public OMP_MPO_ModelManager(Path OMP_MPO_workspaceDir) {
        this.OMP_MPO_workspaceDir = OMP_MPO_workspaceDir;
        this.OMP_MPO_inferenceEngine = new OMP_MPO_OnnxInferenceEngine();
        this.OMP_MPO_validator = new OMP_MPO_ModelValidator(OMP_MPO_inferenceEngine);
        this.OMP_MPO_loader = new OMP_MPO_ModelLoader(OMP_MPO_inferenceEngine);
        OMP_MPO_refreshRegistry();
    }

    public synchronized void OMP_MPO_refreshRegistry() {
        OMP_MPO_registeredModels.clear();

        OMP_MPO_ModelInfo OMP_MPO_basicPitch = new OMP_MPO_ModelInfo();
        OMP_MPO_basicPitch.OMP_MPO_setId(OMP_MPO_MODEL_BASIC_PITCH);
        OMP_MPO_basicPitch.OMP_MPO_setName("Spotify Basic Pitch");
        OMP_MPO_basicPitch.OMP_MPO_setTaskType("Transcripción polifónica");
        OMP_MPO_basicPitch.OMP_MPO_setRelativePath("models/basic-pitch/nmp.onnx");
        OMP_MPO_basicPitch.OMP_MPO_setExpectedSizeBytes(230444L);
        OMP_MPO_basicPitch.OMP_MPO_setExpectedSha256("2c3c1d144bfa61ad236e92e169c13535c880469a12a047d4e73451f2c059a0ec");
        OMP_MPO_basicPitch.OMP_MPO_setVersion("icassp-2022");
        OMP_MPO_basicPitch.OMP_MPO_setLicense("Apache-2.0");
        OMP_MPO_registeredModels.add(OMP_MPO_validator.OMP_MPO_validate(OMP_MPO_basicPitch, OMP_MPO_workspaceDir));

        OMP_MPO_ModelInfo OMP_MPO_htdemucs = new OMP_MPO_ModelInfo();
        OMP_MPO_htdemucs.OMP_MPO_setId(OMP_MPO_MODEL_HTDEMUCS);
        OMP_MPO_htdemucs.OMP_MPO_setName("HTDemucs ONNX (4 Stems)");
        OMP_MPO_htdemucs.OMP_MPO_setTaskType("Separación de fuentes");
        OMP_MPO_htdemucs.OMP_MPO_setRelativePath("models/source-separation/htdemucs_fp16weights.onnx");
        OMP_MPO_htdemucs.OMP_MPO_setVersion("v4-fp16");
        OMP_MPO_htdemucs.OMP_MPO_setLicense("MIT");
        OMP_MPO_registeredModels.add(OMP_MPO_validator.OMP_MPO_validate(OMP_MPO_htdemucs, OMP_MPO_workspaceDir));
    }

    public synchronized List<OMP_MPO_ModelInfo> OMP_MPO_getRegisteredModels() {
        return List.copyOf(OMP_MPO_registeredModels);
    }

    public synchronized Optional<OMP_MPO_ModelInfo> OMP_MPO_getModel(String OMP_MPO_id) {
        return OMP_MPO_registeredModels.stream().filter(OMP_MPO_m -> OMP_MPO_m.OMP_MPO_getId().equals(OMP_MPO_id)).findFirst();
    }

    public boolean OMP_MPO_isModelReady(String OMP_MPO_id) {
        return OMP_MPO_getModel(OMP_MPO_id).map(OMP_MPO_m -> OMP_MPO_m.OMP_MPO_getStatus() == OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.READY).orElse(false);
    }

    public OrtSession OMP_MPO_getSession(String OMP_MPO_modelId) {
        OMP_MPO_ModelInfo OMP_MPO_info = OMP_MPO_getModel(OMP_MPO_modelId)
                .orElseThrow(() -> new IllegalArgumentException("Modelo no registrado: " + OMP_MPO_modelId));
        return OMP_MPO_loader.OMP_MPO_getOrLoadSession(OMP_MPO_info, OMP_MPO_workspaceDir);
    }

    public OMP_MPO_OnnxInferenceEngine OMP_MPO_getInferenceEngine() {
        return OMP_MPO_inferenceEngine;
    }

    public OMP_MPO_ModelInfo OMP_MPO_installLocalModel(String OMP_MPO_modelId, Path OMP_MPO_sourceFile) throws IOException {
        OMP_MPO_ModelInfo OMP_MPO_info = OMP_MPO_getModel(OMP_MPO_modelId)
                .orElseThrow(() -> new IllegalArgumentException("Modelo no registrado: " + OMP_MPO_modelId));
        Path OMP_MPO_target = OMP_MPO_workspaceDir.resolve(OMP_MPO_info.OMP_MPO_getRelativePath());
        Files.createDirectories(OMP_MPO_target.getParent());
        Files.copy(OMP_MPO_sourceFile, OMP_MPO_target, StandardCopyOption.REPLACE_EXISTING);
        OMP_MPO_loader.OMP_MPO_unload(OMP_MPO_modelId);
        OMP_MPO_refreshRegistry();
        return OMP_MPO_getModel(OMP_MPO_modelId).orElseThrow();
    }

    public String OMP_MPO_getOfflineInstallInstructions() {
        return """
                Instrucciones para instalación offline de modelos:
                1. Transcripción polifónica (Basic Pitch): copiar 'nmp.onnx' en 'models/basic-pitch/nmp.onnx'.
                2. Separación de instrumentos (HTDemucs 4 Stems): copiar 'htdemucs_fp16weights.onnx' en 'models/source-separation/htdemucs_fp16weights.onnx'.
                3. También puede usar el botón 'Instalar Paquete Local...' para importar archivos .onnx desde disco o USB sin conexión.
                """;
    }

    @Override
    public void close() {
        OMP_MPO_loader.close();
        OMP_MPO_inferenceEngine.close();
    }
}
