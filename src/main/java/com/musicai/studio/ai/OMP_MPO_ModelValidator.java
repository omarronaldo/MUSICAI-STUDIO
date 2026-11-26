package com.musicai.studio.ai;

import ai.onnxruntime.OrtSession;
import com.musicai.studio.model.OMP_MPO_ModelInfo;
import com.musicai.studio.util.OMP_MPO_HashUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public class OMP_MPO_ModelValidator {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_ModelValidator.class);

    private final OMP_MPO_OnnxInferenceEngine OMP_MPO_inferenceEngine;

    public OMP_MPO_ModelValidator(OMP_MPO_OnnxInferenceEngine OMP_MPO_inferenceEngine) {
        this.OMP_MPO_inferenceEngine = OMP_MPO_inferenceEngine;
    }

    public OMP_MPO_ModelInfo OMP_MPO_validate(OMP_MPO_ModelInfo OMP_MPO_descriptor, Path OMP_MPO_baseDir) {
        Path OMP_MPO_modelPath = OMP_MPO_resolveModelPath(OMP_MPO_baseDir, OMP_MPO_descriptor.OMP_MPO_getRelativePath());
        if (OMP_MPO_modelPath == null || !Files.isRegularFile(OMP_MPO_modelPath)) {
            OMP_MPO_descriptor.OMP_MPO_setStatus(OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.MISSING);
            OMP_MPO_descriptor.OMP_MPO_setActualSizeBytes(0);
            OMP_MPO_descriptor.OMP_MPO_setActualSha256("");
            OMP_MPO_descriptor.OMP_MPO_setMessage("Modelo no encontrado en " + OMP_MPO_descriptor.OMP_MPO_getRelativePath()
                    + ". Instala el paquete local siguiendo las instrucciones en Ajustes.");
            return OMP_MPO_descriptor;
        }

        try {
            long OMP_MPO_size = Files.size(OMP_MPO_modelPath);
            OMP_MPO_descriptor.OMP_MPO_setActualSizeBytes(OMP_MPO_size);
            String OMP_MPO_sha = OMP_MPO_HashUtil.OMP_MPO_sha256(OMP_MPO_modelPath);
            OMP_MPO_descriptor.OMP_MPO_setActualSha256(OMP_MPO_sha);

            if (OMP_MPO_descriptor.OMP_MPO_getExpectedSizeBytes() > 0 && OMP_MPO_size != OMP_MPO_descriptor.OMP_MPO_getExpectedSizeBytes()) {
                OMP_MPO_descriptor.OMP_MPO_setStatus(OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.CORRUPT);
                OMP_MPO_descriptor.OMP_MPO_setMessage("Tamaño inesperado (" + OMP_MPO_size + " bytes vs " + OMP_MPO_descriptor.OMP_MPO_getExpectedSizeBytes() + ")");
                return OMP_MPO_descriptor;
            }
            if (OMP_MPO_descriptor.OMP_MPO_getExpectedSha256() != null && !OMP_MPO_descriptor.OMP_MPO_getExpectedSha256().isBlank()
                    && !OMP_MPO_descriptor.OMP_MPO_getExpectedSha256().equalsIgnoreCase(OMP_MPO_sha)) {
                OMP_MPO_descriptor.OMP_MPO_setStatus(OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.CORRUPT);
                OMP_MPO_descriptor.OMP_MPO_setMessage("Hash SHA-256 no coincide con el manifiesto.");
                return OMP_MPO_descriptor;
            }

            try (OrtSession OMP_MPO_session = OMP_MPO_inferenceEngine.OMP_MPO_createSession(OMP_MPO_modelPath)) {
                OMP_MPO_OnnxInferenceEngine.OMP_MPO_ModelSignature OMP_MPO_sig = OMP_MPO_inferenceEngine.OMP_MPO_inspectSignature(OMP_MPO_session);
                OMP_MPO_descriptor.OMP_MPO_setInputSignature(OMP_MPO_sig.OMP_MPO_formatInputs());
                OMP_MPO_descriptor.OMP_MPO_setOutputSignature(OMP_MPO_sig.OMP_MPO_formatOutputs());
                OMP_MPO_descriptor.OMP_MPO_setStatus(OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.READY);
                OMP_MPO_descriptor.OMP_MPO_setMessage("Modelo ONNX verificado y compatible localmente.");
            }
        } catch (Exception OMP_MPO_e) {
            OMP_MPO_log.warn("Modelo {} incompatible o inválido: {}", OMP_MPO_descriptor.OMP_MPO_getId(), OMP_MPO_e.getMessage());
            OMP_MPO_descriptor.OMP_MPO_setStatus(OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.INCOMPATIBLE);
            OMP_MPO_descriptor.OMP_MPO_setMessage("Error de compatibilidad ONNX: " + OMP_MPO_e.getMessage());
        }
        return OMP_MPO_descriptor;
    }

    public Path OMP_MPO_resolveModelPath(Path OMP_MPO_baseDir, String OMP_MPO_relativePath) {
        Path OMP_MPO_direct = OMP_MPO_baseDir.resolve(OMP_MPO_relativePath);
        if (Files.isRegularFile(OMP_MPO_direct)) {
            return OMP_MPO_direct;
        }
        Path OMP_MPO_appDir = OMP_MPO_baseDir.resolve("app").resolve(OMP_MPO_relativePath);
        if (Files.isRegularFile(OMP_MPO_appDir)) {
            return OMP_MPO_appDir;
        }
        return OMP_MPO_direct;
    }
}
