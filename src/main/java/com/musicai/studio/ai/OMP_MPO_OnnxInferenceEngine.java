package com.musicai.studio.ai;

import ai.onnxruntime.NodeInfo;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import ai.onnxruntime.TensorInfo;
import com.musicai.studio.exception.OMP_MPO_ModelInferenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class OMP_MPO_OnnxInferenceEngine implements AutoCloseable {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_OnnxInferenceEngine.class);
    private static final OrtEnvironment OMP_MPO_ENV = OrtEnvironment.getEnvironment();

    public record OMP_MPO_ModelSignature(
            Map<String, String> OMP_MPO_inputs,
            Map<String, String> OMP_MPO_outputs
    ) {
        public String OMP_MPO_formatInputs() {
            return OMP_MPO_inputs.toString();
        }

        public String OMP_MPO_formatOutputs() {
            return OMP_MPO_outputs.toString();
        }
    }

    public OrtEnvironment OMP_MPO_getEnvironment() {
        return OMP_MPO_ENV;
    }

    public OrtSession OMP_MPO_createSession(Path OMP_MPO_modelPath) {
        try {
            OrtSession.SessionOptions OMP_MPO_options = new OrtSession.SessionOptions();
            OMP_MPO_options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
            int OMP_MPO_threads = Math.max(2, Math.min(8, Runtime.getRuntime().availableProcessors() / 2));
            OMP_MPO_options.setIntraOpNumThreads(OMP_MPO_threads);
            OMP_MPO_log.info("Cargando sesión ONNX desde {} (hilos={})", OMP_MPO_modelPath.getFileName(), OMP_MPO_threads);
            return OMP_MPO_ENV.createSession(OMP_MPO_modelPath.toAbsolutePath().toString(), OMP_MPO_options);
        } catch (OrtException OMP_MPO_e) {
            throw new OMP_MPO_ModelInferenceException("Error cargando modelo ONNX " + OMP_MPO_modelPath + ": " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public OMP_MPO_ModelSignature OMP_MPO_inspectSignature(OrtSession OMP_MPO_session) {
        try {
            Map<String, String> OMP_MPO_inputs = new LinkedHashMap<>();
            for (Map.Entry<String, NodeInfo> OMP_MPO_entry : OMP_MPO_session.getInputInfo().entrySet()) {
                OMP_MPO_inputs.put(OMP_MPO_entry.getKey(), OMP_MPO_describeNode(OMP_MPO_entry.getValue()));
            }
            Map<String, String> OMP_MPO_outputs = new LinkedHashMap<>();
            for (Map.Entry<String, NodeInfo> OMP_MPO_entry : OMP_MPO_session.getOutputInfo().entrySet()) {
                OMP_MPO_outputs.put(OMP_MPO_entry.getKey(), OMP_MPO_describeNode(OMP_MPO_entry.getValue()));
            }
            return new OMP_MPO_ModelSignature(OMP_MPO_inputs, OMP_MPO_outputs);
        } catch (OrtException OMP_MPO_e) {
            throw new OMP_MPO_ModelInferenceException("Error inspeccionando firma ONNX: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    private String OMP_MPO_describeNode(NodeInfo OMP_MPO_nodeInfo) {
        if (OMP_MPO_nodeInfo.getInfo() instanceof TensorInfo OMP_MPO_ti) {
            return OMP_MPO_ti.type + " " + java.util.Arrays.toString(OMP_MPO_ti.getShape());
        }
        return OMP_MPO_nodeInfo.getInfo().toString();
    }

    @Override
    public void close() {
    }
}
