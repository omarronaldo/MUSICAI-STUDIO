package com.musicai.studio.ai;

import ai.onnxruntime.OrtSession;
import com.musicai.studio.exception.OMP_MPO_ModelInferenceException;
import com.musicai.studio.model.OMP_MPO_ModelInfo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OMP_MPO_ModelLoader implements AutoCloseable {

    private final OMP_MPO_OnnxInferenceEngine OMP_MPO_inferenceEngine;
    private final Map<String, OrtSession> OMP_MPO_sessionCache = new ConcurrentHashMap<>();

    public OMP_MPO_ModelLoader(OMP_MPO_OnnxInferenceEngine OMP_MPO_inferenceEngine) {
        this.OMP_MPO_inferenceEngine = OMP_MPO_inferenceEngine;
    }

    public OrtSession OMP_MPO_getOrLoadSession(OMP_MPO_ModelInfo OMP_MPO_info, Path OMP_MPO_baseDir) {
        if (OMP_MPO_info.OMP_MPO_getStatus() != OMP_MPO_ModelInfo.OMP_MPO_ModelStatus.READY) {
            throw new OMP_MPO_ModelInferenceException("El modelo '" + OMP_MPO_info.OMP_MPO_getName() + "' no está listo: " + OMP_MPO_info.OMP_MPO_getMessage());
        }
        return OMP_MPO_sessionCache.computeIfAbsent(OMP_MPO_info.OMP_MPO_getId(), OMP_MPO_id -> {
            Path OMP_MPO_path = new OMP_MPO_ModelValidator(OMP_MPO_inferenceEngine).OMP_MPO_resolveModelPath(OMP_MPO_baseDir, OMP_MPO_info.OMP_MPO_getRelativePath());
            if (!Files.isRegularFile(OMP_MPO_path)) {
                throw new OMP_MPO_ModelInferenceException("Archivo de modelo no encontrado: " + OMP_MPO_path);
            }
            return OMP_MPO_inferenceEngine.OMP_MPO_createSession(OMP_MPO_path);
        });
    }

    public void OMP_MPO_unload(String OMP_MPO_modelId) {
        OrtSession OMP_MPO_removed = OMP_MPO_sessionCache.remove(OMP_MPO_modelId);
        if (OMP_MPO_removed != null) {
            try {
                OMP_MPO_removed.close();
            } catch (Exception OMP_MPO_ignored) {
            }
        }
    }

    @Override
    public void close() {
        for (OrtSession OMP_MPO_session : OMP_MPO_sessionCache.values()) {
            try {
                OMP_MPO_session.close();
            } catch (Exception OMP_MPO_ignored) {
            }
        }
        OMP_MPO_sessionCache.clear();
    }
}
