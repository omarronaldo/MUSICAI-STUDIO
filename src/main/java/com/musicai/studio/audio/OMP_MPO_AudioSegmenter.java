package com.musicai.studio.audio;

import java.util.ArrayList;
import java.util.List;

public class OMP_MPO_AudioSegmenter {

    public record OMP_MPO_AudioBlock(int OMP_MPO_index, int OMP_MPO_startSample, double OMP_MPO_startSeconds, float[] OMP_MPO_samples) {
    }

    public List<OMP_MPO_AudioBlock> OMP_MPO_segment(float[] OMP_MPO_monoSamples, int OMP_MPO_sampleRate, int OMP_MPO_blockSizeSamples, int OMP_MPO_hopSizeSamples) {
        List<OMP_MPO_AudioBlock> OMP_MPO_blocks = new ArrayList<>();
        if (OMP_MPO_monoSamples == null || OMP_MPO_monoSamples.length == 0) {
            return OMP_MPO_blocks;
        }
        int OMP_MPO_index = 0;
        for (int OMP_MPO_start = 0; OMP_MPO_start < OMP_MPO_monoSamples.length; OMP_MPO_start += OMP_MPO_hopSizeSamples) {
            float[] OMP_MPO_block = new float[OMP_MPO_blockSizeSamples];
            int OMP_MPO_copyLen = Math.min(OMP_MPO_blockSizeSamples, OMP_MPO_monoSamples.length - OMP_MPO_start);
            System.arraycopy(OMP_MPO_monoSamples, OMP_MPO_start, OMP_MPO_block, 0, OMP_MPO_copyLen);
            OMP_MPO_blocks.add(new OMP_MPO_AudioBlock(OMP_MPO_index++, OMP_MPO_start, (double) OMP_MPO_start / OMP_MPO_sampleRate, OMP_MPO_block));
            if (OMP_MPO_start + OMP_MPO_copyLen >= OMP_MPO_monoSamples.length) {
                break;
            }
        }
        return OMP_MPO_blocks;
    }
}
