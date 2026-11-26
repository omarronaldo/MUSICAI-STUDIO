package com.musicai.studio.model;

public class OMP_MPO_AudioBuffer {

    private final float[] OMP_MPO_monoSamples;
    private final float[][] OMP_MPO_channelSamples;
    private final int OMP_MPO_sampleRate;
    private final int OMP_MPO_channels;

    public OMP_MPO_AudioBuffer(float[] OMP_MPO_monoSamples, float[][] OMP_MPO_channelSamples, int OMP_MPO_sampleRate, int OMP_MPO_channels) {
        this.OMP_MPO_monoSamples = OMP_MPO_monoSamples;
        this.OMP_MPO_channelSamples = OMP_MPO_channelSamples;
        this.OMP_MPO_sampleRate = OMP_MPO_sampleRate;
        this.OMP_MPO_channels = OMP_MPO_channels;
    }

    public OMP_MPO_AudioBuffer(float[] OMP_MPO_monoSamples, int OMP_MPO_sampleRate) {
        this(OMP_MPO_monoSamples, new float[][]{OMP_MPO_monoSamples}, OMP_MPO_sampleRate, 1);
    }

    public float[] OMP_MPO_getMonoSamples() { return OMP_MPO_monoSamples; }
    public float[][] OMP_MPO_getChannelSamples() { return OMP_MPO_channelSamples; }
    public int OMP_MPO_getSampleRate() { return OMP_MPO_sampleRate; }
    public int OMP_MPO_getChannels() { return OMP_MPO_channels; }

    public int OMP_MPO_getFrameCount() {
        return OMP_MPO_monoSamples != null ? OMP_MPO_monoSamples.length : 0;
    }

    public double OMP_MPO_getDurationSeconds() {
        return OMP_MPO_sampleRate > 0 ? (double) OMP_MPO_getFrameCount() / OMP_MPO_sampleRate : 0.0;
    }
}
