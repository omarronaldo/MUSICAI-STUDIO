package com.musicai.studio.model;

public class OMP_MPO_ModelInfo {

    public enum OMP_MPO_ModelStatus {
        READY("Disponible"),
        MISSING("Faltante"),
        CORRUPT("Corrupto / Hash inválido"),
        INCOMPATIBLE("Incompatible");

        private final String OMP_MPO_label;

        OMP_MPO_ModelStatus(String OMP_MPO_label) {
            this.OMP_MPO_label = OMP_MPO_label;
        }

        public String OMP_MPO_getLabel() { return OMP_MPO_label; }
    }

    private String OMP_MPO_id;
    private String OMP_MPO_name;
    private String OMP_MPO_taskType;
    private String OMP_MPO_relativePath;
    private long OMP_MPO_expectedSizeBytes;
    private long OMP_MPO_actualSizeBytes;
    private String OMP_MPO_expectedSha256;
    private String OMP_MPO_actualSha256;
    private String OMP_MPO_version;
    private String OMP_MPO_license;
    private OMP_MPO_ModelStatus OMP_MPO_status;
    private String OMP_MPO_inputSignature;
    private String OMP_MPO_outputSignature;
    private String OMP_MPO_message;

    public String OMP_MPO_getId() { return OMP_MPO_id; }
    public void OMP_MPO_setId(String OMP_MPO_id) { this.OMP_MPO_id = OMP_MPO_id; }

    public String OMP_MPO_getName() { return OMP_MPO_name; }
    public void OMP_MPO_setName(String OMP_MPO_name) { this.OMP_MPO_name = OMP_MPO_name; }

    public String OMP_MPO_getTaskType() { return OMP_MPO_taskType; }
    public void OMP_MPO_setTaskType(String OMP_MPO_taskType) { this.OMP_MPO_taskType = OMP_MPO_taskType; }

    public String OMP_MPO_getRelativePath() { return OMP_MPO_relativePath; }
    public void OMP_MPO_setRelativePath(String OMP_MPO_relativePath) { this.OMP_MPO_relativePath = OMP_MPO_relativePath; }

    public long OMP_MPO_getExpectedSizeBytes() { return OMP_MPO_expectedSizeBytes; }
    public void OMP_MPO_setExpectedSizeBytes(long OMP_MPO_expectedSizeBytes) { this.OMP_MPO_expectedSizeBytes = OMP_MPO_expectedSizeBytes; }

    public long OMP_MPO_getActualSizeBytes() { return OMP_MPO_actualSizeBytes; }
    public void OMP_MPO_setActualSizeBytes(long OMP_MPO_actualSizeBytes) { this.OMP_MPO_actualSizeBytes = OMP_MPO_actualSizeBytes; }

    public String OMP_MPO_getExpectedSha256() { return OMP_MPO_expectedSha256; }
    public void OMP_MPO_setExpectedSha256(String OMP_MPO_expectedSha256) { this.OMP_MPO_expectedSha256 = OMP_MPO_expectedSha256; }

    public String OMP_MPO_getActualSha256() { return OMP_MPO_actualSha256; }
    public void OMP_MPO_setActualSha256(String OMP_MPO_actualSha256) { this.OMP_MPO_actualSha256 = OMP_MPO_actualSha256; }

    public String OMP_MPO_getVersion() { return OMP_MPO_version; }
    public void OMP_MPO_setVersion(String OMP_MPO_version) { this.OMP_MPO_version = OMP_MPO_version; }

    public String OMP_MPO_getLicense() { return OMP_MPO_license; }
    public void OMP_MPO_setLicense(String OMP_MPO_license) { this.OMP_MPO_license = OMP_MPO_license; }

    public OMP_MPO_ModelStatus OMP_MPO_getStatus() { return OMP_MPO_status; }
    public void OMP_MPO_setStatus(OMP_MPO_ModelStatus OMP_MPO_status) { this.OMP_MPO_status = OMP_MPO_status; }

    public String OMP_MPO_getInputSignature() { return OMP_MPO_inputSignature; }
    public void OMP_MPO_setInputSignature(String OMP_MPO_inputSignature) { this.OMP_MPO_inputSignature = OMP_MPO_inputSignature; }

    public String OMP_MPO_getOutputSignature() { return OMP_MPO_outputSignature; }
    public void OMP_MPO_setOutputSignature(String OMP_MPO_outputSignature) { this.OMP_MPO_outputSignature = OMP_MPO_outputSignature; }

    public String OMP_MPO_getMessage() { return OMP_MPO_message; }
    public void OMP_MPO_setMessage(String OMP_MPO_message) { this.OMP_MPO_message = OMP_MPO_message; }
}
