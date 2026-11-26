package com.musicai.studio.ai;

import com.musicai.studio.model.OMP_MPO_ModelInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OMP_MPO_OnnxModelInspectionTest {

    @Test
    void OMP_MPO_inspectBasicPitchOnnxModelIfPresent() {
        try (OMP_MPO_ModelManager OMP_MPO_manager = new OMP_MPO_ModelManager()) {
            OMP_MPO_ModelInfo OMP_MPO_bp = OMP_MPO_manager.OMP_MPO_getModel(OMP_MPO_ModelManager.OMP_MPO_MODEL_BASIC_PITCH).orElseThrow();
            System.out.println("Basic Pitch status: " + OMP_MPO_bp.OMP_MPO_getStatus());
            System.out.println("Basic Pitch size: " + OMP_MPO_bp.OMP_MPO_getActualSizeBytes());
            System.out.println("Basic Pitch sha256: " + OMP_MPO_bp.OMP_MPO_getActualSha256());
            System.out.println("Basic Pitch inputs: " + OMP_MPO_bp.OMP_MPO_getInputSignature());
            System.out.println("Basic Pitch outputs: " + OMP_MPO_bp.OMP_MPO_getOutputSignature());
            System.out.println("Basic Pitch message: " + OMP_MPO_bp.OMP_MPO_getMessage());
            assertNotNull(OMP_MPO_bp.OMP_MPO_getStatus());
        }
    }
}
