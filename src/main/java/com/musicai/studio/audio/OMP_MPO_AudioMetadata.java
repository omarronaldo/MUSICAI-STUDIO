package com.musicai.studio.audio;

public class OMP_MPO_AudioMetadata {

    private String OMP_MPO_filePath;
    private String OMP_MPO_fileName;
    private String OMP_MPO_format;
    private double OMP_MPO_durationSeconds;
    private int OMP_MPO_sampleRate;
    private int OMP_MPO_channels;
    private int OMP_MPO_bitDepth;
    private long OMP_MPO_fileSizeBytes;
    private String OMP_MPO_sha256;

    public OMP_MPO_AudioMetadata() {
    }

    public OMP_MPO_AudioMetadata(String OMP_MPO_filePath, String OMP_MPO_fileName, String OMP_MPO_format,
                         double OMP_MPO_durationSeconds, int OMP_MPO_sampleRate, int OMP_MPO_channels,
                         int OMP_MPO_bitDepth, long OMP_MPO_fileSizeBytes, String OMP_MPO_sha256) {
        this.OMP_MPO_filePath = OMP_MPO_filePath;
        this.OMP_MPO_fileName = OMP_MPO_fileName;
        this.OMP_MPO_format = OMP_MPO_format;
        this.OMP_MPO_durationSeconds = OMP_MPO_durationSeconds;
        this.OMP_MPO_sampleRate = OMP_MPO_sampleRate;
        this.OMP_MPO_channels = OMP_MPO_channels;
        this.OMP_MPO_bitDepth = OMP_MPO_bitDepth;
        this.OMP_MPO_fileSizeBytes = OMP_MPO_fileSizeBytes;
        this.OMP_MPO_sha256 = OMP_MPO_sha256;
    }

    public String OMP_MPO_getFormattedDuration() {
        int OMP_MPO_totalSec = (int) Math.round(OMP_MPO_durationSeconds);
        int OMP_MPO_mins = OMP_MPO_totalSec / 60;
        int OMP_MPO_secs = OMP_MPO_totalSec % 60;
        return String.format("%02d:%02d", OMP_MPO_mins, OMP_MPO_secs);
    }

    public String OMP_MPO_getFilePath() { return OMP_MPO_filePath; }
    public void OMP_MPO_setFilePath(String OMP_MPO_filePath) { this.OMP_MPO_filePath = OMP_MPO_filePath; }

    public String OMP_MPO_getFileName() { return OMP_MPO_fileName; }
    public void OMP_MPO_setFileName(String OMP_MPO_fileName) { this.OMP_MPO_fileName = OMP_MPO_fileName; }

    public String OMP_MPO_getFormat() { return OMP_MPO_format; }
    public void OMP_MPO_setFormat(String OMP_MPO_format) { this.OMP_MPO_format = OMP_MPO_format; }

    public double OMP_MPO_getDurationSeconds() { return OMP_MPO_durationSeconds; }
    public void OMP_MPO_setDurationSeconds(double OMP_MPO_durationSeconds) { this.OMP_MPO_durationSeconds = OMP_MPO_durationSeconds; }

    public int OMP_MPO_getSampleRate() { return OMP_MPO_sampleRate; }
    public void OMP_MPO_setSampleRate(int OMP_MPO_sampleRate) { this.OMP_MPO_sampleRate = OMP_MPO_sampleRate; }

    public int OMP_MPO_getChannels() { return OMP_MPO_channels; }
    public void OMP_MPO_setChannels(int OMP_MPO_channels) { this.OMP_MPO_channels = OMP_MPO_channels; }

    public int OMP_MPO_getBitDepth() { return OMP_MPO_bitDepth; }
    public void OMP_MPO_setBitDepth(int OMP_MPO_bitDepth) { this.OMP_MPO_bitDepth = OMP_MPO_bitDepth; }

    public long OMP_MPO_getFileSizeBytes() { return OMP_MPO_fileSizeBytes; }
    public void OMP_MPO_setFileSizeBytes(long OMP_MPO_fileSizeBytes) { this.OMP_MPO_fileSizeBytes = OMP_MPO_fileSizeBytes; }

    public String OMP_MPO_getSha256() { return OMP_MPO_sha256; }
    public void OMP_MPO_setSha256(String OMP_MPO_sha256) { this.OMP_MPO_sha256 = OMP_MPO_sha256; }
}
