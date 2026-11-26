package com.musicai.studio.audio;

import com.musicai.studio.exception.OMP_MPO_AudioProcessingException;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import com.musicai.studio.util.OMP_MPO_HashUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

public class OMP_MPO_AudioImporter {

    public static final Set<String> OMP_MPO_SUPPORTED_EXTENSIONS = Set.of(
            "wav", "mp3", "flac", "ogg", "aiff", "aif", "m4a"
    );

    private final OMP_MPO_AudioDecoder OMP_MPO_decoder;
    private final OMP_MPO_AudioNormalizer OMP_MPO_normalizer;

    public OMP_MPO_AudioImporter() {
        this(new OMP_MPO_AudioDecoder(), new OMP_MPO_AudioNormalizer());
    }

    public OMP_MPO_AudioImporter(OMP_MPO_AudioDecoder OMP_MPO_decoder, OMP_MPO_AudioNormalizer OMP_MPO_normalizer) {
        this.OMP_MPO_decoder = OMP_MPO_decoder;
        this.OMP_MPO_normalizer = OMP_MPO_normalizer;
    }

    public boolean OMP_MPO_isSupported(Path OMP_MPO_file) {
        if (OMP_MPO_file == null) return false;
        String OMP_MPO_name = OMP_MPO_file.getFileName().toString().toLowerCase(Locale.ROOT);
        int OMP_MPO_dot = OMP_MPO_name.lastIndexOf('.');
        return OMP_MPO_dot >= 0 && OMP_MPO_SUPPORTED_EXTENSIONS.contains(OMP_MPO_name.substring(OMP_MPO_dot + 1));
    }

    public OMP_MPO_ImportedAudio OMP_MPO_importAudio(Path OMP_MPO_file, int OMP_MPO_targetSampleRate, boolean OMP_MPO_normalize) {
        if (OMP_MPO_file == null || !Files.isRegularFile(OMP_MPO_file)) {
            throw new OMP_MPO_AudioProcessingException("El archivo de audio no existe: " + OMP_MPO_file);
        }
        if (!OMP_MPO_isSupported(OMP_MPO_file)) {
            throw new OMP_MPO_AudioProcessingException("Formato de audio no soportado: " + OMP_MPO_file.getFileName());
        }
        try {
            String OMP_MPO_sha256 = OMP_MPO_HashUtil.OMP_MPO_sha256(OMP_MPO_file);
            OMP_MPO_AudioMetadata OMP_MPO_metadata = OMP_MPO_decoder.OMP_MPO_probeMetadata(OMP_MPO_file, OMP_MPO_sha256);
            OMP_MPO_AudioBuffer OMP_MPO_buffer = OMP_MPO_decoder.OMP_MPO_decode(OMP_MPO_file, OMP_MPO_targetSampleRate);
            if (OMP_MPO_metadata.OMP_MPO_getDurationSeconds() <= 0.0) {
                OMP_MPO_metadata.OMP_MPO_setDurationSeconds(OMP_MPO_buffer.OMP_MPO_getDurationSeconds());
            }
            if (OMP_MPO_normalize) {
                OMP_MPO_normalizer.OMP_MPO_removeDcOffset(OMP_MPO_buffer.OMP_MPO_getMonoSamples());
                OMP_MPO_normalizer.OMP_MPO_normalizePeak(OMP_MPO_buffer.OMP_MPO_getMonoSamples(), 0.95f);
            }
            return new OMP_MPO_ImportedAudio(OMP_MPO_metadata, OMP_MPO_buffer);
        } catch (IOException OMP_MPO_e) {
            throw new OMP_MPO_AudioProcessingException("Error importando archivo de audio: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public record OMP_MPO_ImportedAudio(OMP_MPO_AudioMetadata OMP_MPO_metadata, OMP_MPO_AudioBuffer OMP_MPO_buffer) {
    }
}
