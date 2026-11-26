package com.musicai.studio.audio;

import com.musicai.studio.exception.OMP_MPO_AudioProcessingException;
import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class OMP_MPO_AudioDecoder {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_AudioDecoder.class);

    public Optional<Path> OMP_MPO_resolveFfmpegExecutable() {
        List<Path> OMP_MPO_candidates = List.of(
                com.musicai.studio.util.OMP_MPO_AppPaths.OMP_MPO_resource("native/ffmpeg/ffmpeg.exe"),
                Path.of("native/ffmpeg/ffmpeg.exe"),
                Path.of("app/native/ffmpeg/ffmpeg.exe")
        );
        for (Path OMP_MPO_candidate : OMP_MPO_candidates) {
            if (Files.isRegularFile(OMP_MPO_candidate)) {
                return Optional.of(OMP_MPO_candidate.toAbsolutePath());
            }
        }
        String OMP_MPO_pathEnv = System.getenv("PATH");
        if (OMP_MPO_pathEnv != null) {
            for (String OMP_MPO_dir : OMP_MPO_pathEnv.split(File.pathSeparator)) {
                Path OMP_MPO_exe = Path.of(OMP_MPO_dir, "ffmpeg.exe");
                if (Files.isRegularFile(OMP_MPO_exe)) {
                    return Optional.of(OMP_MPO_exe);
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Path> OMP_MPO_resolveFfprobeExecutable() {
        Optional<Path> OMP_MPO_ffmpeg = OMP_MPO_resolveFfmpegExecutable();
        if (OMP_MPO_ffmpeg.isPresent()) {
            Path OMP_MPO_probe = OMP_MPO_ffmpeg.get().getParent().resolve("ffprobe.exe");
            if (Files.isRegularFile(OMP_MPO_probe)) {
                return Optional.of(OMP_MPO_probe);
            }
        }
        return Optional.empty();
    }

    public boolean OMP_MPO_isFfmpegAvailable() {
        return OMP_MPO_resolveFfmpegExecutable().isPresent();
    }

    public OMP_MPO_AudioBuffer OMP_MPO_decode(Path OMP_MPO_audioFile, int OMP_MPO_targetSampleRate) {
        if (OMP_MPO_audioFile == null || !Files.isRegularFile(OMP_MPO_audioFile)) {
            throw new OMP_MPO_AudioProcessingException("Archivo de audio no encontrado: " + OMP_MPO_audioFile);
        }
        String OMP_MPO_ext = OMP_MPO_getExtension(OMP_MPO_audioFile);
        if ("wav".equals(OMP_MPO_ext) && OMP_MPO_targetSampleRate <= 0) {
            return OMP_MPO_decodeWavDirect(OMP_MPO_audioFile);
        }
        Optional<Path> OMP_MPO_ffmpeg = OMP_MPO_resolveFfmpegExecutable();
        if ("wav".equals(OMP_MPO_ext)) {
            try {
                OMP_MPO_AudioBuffer OMP_MPO_wav = OMP_MPO_decodeWavDirect(OMP_MPO_audioFile);
                if (OMP_MPO_wav.OMP_MPO_getSampleRate() == OMP_MPO_targetSampleRate || OMP_MPO_targetSampleRate <= 0) {
                    return OMP_MPO_wav;
                }
                if (OMP_MPO_ffmpeg.isEmpty()) {
                    return OMP_MPO_resampleBuffer(OMP_MPO_wav, OMP_MPO_targetSampleRate);
                }
            } catch (Exception OMP_MPO_e) {
                OMP_MPO_log.debug("Lectura directa WAV falló, intentando FFmpeg: {}", OMP_MPO_e.getMessage());
            }
        }
        if (OMP_MPO_ffmpeg.isEmpty()) {
            throw new OMP_MPO_AudioProcessingException("FFmpeg no está disponible localmente en native/ffmpeg/ffmpeg.exe para decodificar ." + OMP_MPO_ext);
        }
        return OMP_MPO_decodeViaFfmpeg(OMP_MPO_ffmpeg.get(), OMP_MPO_audioFile, OMP_MPO_targetSampleRate > 0 ? OMP_MPO_targetSampleRate : 44100);
    }

    public Path OMP_MPO_convertToPlayableWav(Path OMP_MPO_inputAudio, Path OMP_MPO_targetWav, int OMP_MPO_sampleRate) {
        try {
            Files.createDirectories(OMP_MPO_targetWav.getParent());
            Path OMP_MPO_ffmpeg = OMP_MPO_resolveFfmpegExecutable()
                    .orElseThrow(() -> new OMP_MPO_AudioProcessingException("FFmpeg no disponible para convertir audio."));
            List<String> OMP_MPO_cmd = List.of(
                    OMP_MPO_ffmpeg.toString(), "-y", "-v", "error",
                    "-i", OMP_MPO_inputAudio.toAbsolutePath().toString(),
                    "-acodec", "pcm_s16le",
                    "-ar", String.valueOf(OMP_MPO_sampleRate),
                    "-ac", "2",
                    OMP_MPO_targetWav.toAbsolutePath().toString()
            );
            OMP_MPO_runProcess(OMP_MPO_cmd, 120);
            return OMP_MPO_targetWav;
        } catch (OMP_MPO_AudioProcessingException OMP_MPO_e) {
            throw OMP_MPO_e;
        } catch (Exception OMP_MPO_e) {
            throw new OMP_MPO_AudioProcessingException("No se pudo convertir audio a WAV reproducible: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public OMP_MPO_AudioMetadata OMP_MPO_probeMetadata(Path OMP_MPO_audioFile, String OMP_MPO_sha256) {
        try {
            long OMP_MPO_fileSize = Files.size(OMP_MPO_audioFile);
            String OMP_MPO_ext = OMP_MPO_getExtension(OMP_MPO_audioFile).toUpperCase(Locale.ROOT);
            Optional<Path> OMP_MPO_ffprobe = OMP_MPO_resolveFfprobeExecutable();
            if (OMP_MPO_ffprobe.isPresent()) {
                try {
                    return OMP_MPO_probeWithFfprobe(OMP_MPO_ffprobe.get(), OMP_MPO_audioFile, OMP_MPO_ext, OMP_MPO_fileSize, OMP_MPO_sha256);
                } catch (Exception OMP_MPO_e) {
                    OMP_MPO_log.warn("ffprobe falló para {}, usando fallback WAV: {}", OMP_MPO_audioFile.getFileName(), OMP_MPO_e.getMessage());
                }
            }
            if ("WAV".equals(OMP_MPO_ext)) {
                try (AudioInputStream OMP_MPO_ais = AudioSystem.getAudioInputStream(OMP_MPO_audioFile.toFile())) {
                    AudioFormat OMP_MPO_fmt = OMP_MPO_ais.getFormat();
                    long OMP_MPO_frames = OMP_MPO_ais.getFrameLength();
                    double OMP_MPO_duration = OMP_MPO_fmt.getFrameRate() > 0 ? OMP_MPO_frames / OMP_MPO_fmt.getFrameRate() : 0.0;
                    return new OMP_MPO_AudioMetadata(
                            OMP_MPO_audioFile.toAbsolutePath().toString(),
                            OMP_MPO_audioFile.getFileName().toString(),
                            OMP_MPO_ext,
                            OMP_MPO_duration,
                            (int) OMP_MPO_fmt.getSampleRate(),
                            OMP_MPO_fmt.getChannels(),
                            OMP_MPO_fmt.getSampleSizeInBits(),
                            OMP_MPO_fileSize,
                            OMP_MPO_sha256
                    );
                }
            }
            throw new OMP_MPO_AudioProcessingException("No se pudieron leer metadatos de " + OMP_MPO_audioFile.getFileName());
        } catch (OMP_MPO_AudioProcessingException OMP_MPO_e) {
            throw OMP_MPO_e;
        } catch (Exception OMP_MPO_e) {
            throw new OMP_MPO_AudioProcessingException("Error leyendo metadatos de audio: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public void OMP_MPO_writeWav(OMP_MPO_AudioBuffer OMP_MPO_buffer, Path OMP_MPO_outputFile) {
        try {
            Files.createDirectories(OMP_MPO_outputFile.toAbsolutePath().getParent());
            int OMP_MPO_channels = OMP_MPO_buffer.OMP_MPO_getChannels() == 2 ? 2 : 1;
            int OMP_MPO_frames = OMP_MPO_buffer.OMP_MPO_getFrameCount();
            byte[] OMP_MPO_pcmBytes = new byte[OMP_MPO_frames * OMP_MPO_channels * 2];
            ByteBuffer OMP_MPO_bb = ByteBuffer.wrap(OMP_MPO_pcmBytes).order(ByteOrder.LITTLE_ENDIAN);

            if (OMP_MPO_channels == 2 && OMP_MPO_buffer.OMP_MPO_getChannelSamples() != null && OMP_MPO_buffer.OMP_MPO_getChannelSamples().length >= 2) {
                float[] OMP_MPO_left = OMP_MPO_buffer.OMP_MPO_getChannelSamples()[0];
                float[] OMP_MPO_right = OMP_MPO_buffer.OMP_MPO_getChannelSamples()[1];
                for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_frames; OMP_MPO_i++) {
                    short OMP_MPO_l = OMP_MPO_floatToShort(OMP_MPO_left[OMP_MPO_i]);
                    short OMP_MPO_r = OMP_MPO_floatToShort(OMP_MPO_right[OMP_MPO_i]);
                    OMP_MPO_bb.putShort(OMP_MPO_l);
                    OMP_MPO_bb.putShort(OMP_MPO_r);
                }
            } else {
                float[] OMP_MPO_mono = OMP_MPO_buffer.OMP_MPO_getMonoSamples();
                for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_frames; OMP_MPO_i++) {
                    OMP_MPO_bb.putShort(OMP_MPO_floatToShort(OMP_MPO_mono[OMP_MPO_i]));
                }
            }

            AudioFormat OMP_MPO_format = new AudioFormat(OMP_MPO_buffer.OMP_MPO_getSampleRate(), 16, OMP_MPO_channels, true, false);
            try (ByteArrayInputStream OMP_MPO_bais = new ByteArrayInputStream(OMP_MPO_pcmBytes);
                 AudioInputStream OMP_MPO_ais = new AudioInputStream(OMP_MPO_bais, OMP_MPO_format, OMP_MPO_frames)) {
                AudioSystem.write(OMP_MPO_ais, AudioFileFormat.Type.WAVE, OMP_MPO_outputFile.toFile());
            }
        } catch (IOException OMP_MPO_e) {
            throw new OMP_MPO_AudioProcessingException("Error escribiendo archivo WAV: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    private OMP_MPO_AudioMetadata OMP_MPO_probeWithFfprobe(Path OMP_MPO_ffprobe, Path OMP_MPO_audioFile, String OMP_MPO_ext, long OMP_MPO_fileSize, String OMP_MPO_sha256)
            throws IOException, InterruptedException {
        ProcessBuilder OMP_MPO_pb = new ProcessBuilder(
                OMP_MPO_ffprobe.toString(),
                "-v", "error",
                "-select_streams", "a:0",
                "-show_entries", "stream=sample_rate,channels,bits_per_raw_sample,duration:format=duration",
                "-of", "default=noprint_wrappers=1:nokey=0",
                OMP_MPO_audioFile.toAbsolutePath().toString()
        );
        OMP_MPO_pb.redirectErrorStream(true);
        Process OMP_MPO_process = OMP_MPO_pb.start();
        String OMP_MPO_output;
        try (BufferedReader OMP_MPO_reader = new BufferedReader(new InputStreamReader(OMP_MPO_process.getInputStream()))) {
            StringBuilder OMP_MPO_sb = new StringBuilder();
            String OMP_MPO_line;
            while ((OMP_MPO_line = OMP_MPO_reader.readLine()) != null) {
                OMP_MPO_sb.append(OMP_MPO_line).append('\n');
            }
            OMP_MPO_output = OMP_MPO_sb.toString();
        }
        if (!OMP_MPO_process.waitFor(30, TimeUnit.SECONDS) || OMP_MPO_process.exitValue() != 0) {
            throw new OMP_MPO_AudioProcessingException("ffprobe terminó con error: " + OMP_MPO_output);
        }

        int OMP_MPO_sampleRate = 44100;
        int OMP_MPO_channels = 2;
        int OMP_MPO_bitDepth = 16;
        double OMP_MPO_duration = 0.0;
        for (String OMP_MPO_line : OMP_MPO_output.split("\\R")) {
            int OMP_MPO_eq = OMP_MPO_line.indexOf('=');
            if (OMP_MPO_eq <= 0) continue;
            String OMP_MPO_key = OMP_MPO_line.substring(0, OMP_MPO_eq).trim();
            String OMP_MPO_val = OMP_MPO_line.substring(OMP_MPO_eq + 1).trim();
            if (OMP_MPO_val.isEmpty() || "N/A".equalsIgnoreCase(OMP_MPO_val)) continue;
            switch (OMP_MPO_key) {
                case "sample_rate" -> OMP_MPO_sampleRate = Integer.parseInt(OMP_MPO_val);
                case "channels" -> OMP_MPO_channels = Integer.parseInt(OMP_MPO_val);
                case "bits_per_raw_sample" -> OMP_MPO_bitDepth = Integer.parseInt(OMP_MPO_val);
                case "duration" -> {
                    if (OMP_MPO_duration <= 0.0) {
                        OMP_MPO_duration = Double.parseDouble(OMP_MPO_val);
                    }
                }
                default -> { }
            }
        }
        return new OMP_MPO_AudioMetadata(
                OMP_MPO_audioFile.toAbsolutePath().toString(),
                OMP_MPO_audioFile.getFileName().toString(),
                OMP_MPO_ext,
                OMP_MPO_duration,
                OMP_MPO_sampleRate,
                OMP_MPO_channels,
                OMP_MPO_bitDepth,
                OMP_MPO_fileSize,
                OMP_MPO_sha256
        );
    }

    private OMP_MPO_AudioBuffer OMP_MPO_decodeViaFfmpeg(Path OMP_MPO_ffmpeg, Path OMP_MPO_audioFile, int OMP_MPO_sampleRate) {
        try {
            List<String> OMP_MPO_cmd = new ArrayList<>();
            OMP_MPO_cmd.add(OMP_MPO_ffmpeg.toString());
            OMP_MPO_cmd.add("-v");
            OMP_MPO_cmd.add("error");
            OMP_MPO_cmd.add("-i");
            OMP_MPO_cmd.add(OMP_MPO_audioFile.toAbsolutePath().toString());
            OMP_MPO_cmd.add("-f");
            OMP_MPO_cmd.add("s16le");
            OMP_MPO_cmd.add("-acodec");
            OMP_MPO_cmd.add("pcm_s16le");
            OMP_MPO_cmd.add("-ar");
            OMP_MPO_cmd.add(String.valueOf(OMP_MPO_sampleRate));
            OMP_MPO_cmd.add("-ac");
            OMP_MPO_cmd.add("2");
            OMP_MPO_cmd.add("pipe:1");

            ProcessBuilder OMP_MPO_pb = new ProcessBuilder(OMP_MPO_cmd);
            Process OMP_MPO_process = OMP_MPO_pb.start();

            ByteArrayOutputStream OMP_MPO_pcmOut = new ByteArrayOutputStream();
            Thread OMP_MPO_stderrReader = new Thread(() -> {
                try (InputStream OMP_MPO_err = OMP_MPO_process.getErrorStream()) {
                    OMP_MPO_err.transferTo(OutputStream.nullOutputStream());
                } catch (IOException OMP_MPO_ignored) { }
            });
            OMP_MPO_stderrReader.setDaemon(true);
            OMP_MPO_stderrReader.start();

            try (InputStream OMP_MPO_in = OMP_MPO_process.getInputStream()) {
                OMP_MPO_in.transferTo(OMP_MPO_pcmOut);
            }
            boolean OMP_MPO_finished = OMP_MPO_process.waitFor(180, TimeUnit.SECONDS);
            if (!OMP_MPO_finished || OMP_MPO_process.exitValue() != 0) {
                throw new OMP_MPO_AudioProcessingException("FFmpeg falló al decodificar " + OMP_MPO_audioFile.getFileName());
            }

            byte[] OMP_MPO_raw = OMP_MPO_pcmOut.toByteArray();
            int OMP_MPO_totalSamples = OMP_MPO_raw.length / 2;
            int OMP_MPO_frames = OMP_MPO_totalSamples / 2;
            float[] OMP_MPO_left = new float[OMP_MPO_frames];
            float[] OMP_MPO_right = new float[OMP_MPO_frames];
            float[] OMP_MPO_mono = new float[OMP_MPO_frames];

            ByteBuffer OMP_MPO_bb = ByteBuffer.wrap(OMP_MPO_raw).order(ByteOrder.LITTLE_ENDIAN);
            for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_frames; OMP_MPO_i++) {
                float OMP_MPO_l = OMP_MPO_bb.getShort() / 32768.0f;
                float OMP_MPO_r = OMP_MPO_bb.getShort() / 32768.0f;
                OMP_MPO_left[OMP_MPO_i] = OMP_MPO_l;
                OMP_MPO_right[OMP_MPO_i] = OMP_MPO_r;
                OMP_MPO_mono[OMP_MPO_i] = 0.5f * (OMP_MPO_l + OMP_MPO_r);
            }
            return new OMP_MPO_AudioBuffer(OMP_MPO_mono, new float[][]{OMP_MPO_left, OMP_MPO_right}, OMP_MPO_sampleRate, 2);
        } catch (OMP_MPO_AudioProcessingException OMP_MPO_e) {
            throw OMP_MPO_e;
        } catch (Exception OMP_MPO_e) {
            throw new OMP_MPO_AudioProcessingException("Error en decodificación FFmpeg: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    private OMP_MPO_AudioBuffer OMP_MPO_decodeWavDirect(Path OMP_MPO_wavFile) {
        try (AudioInputStream OMP_MPO_sourceStream = AudioSystem.getAudioInputStream(OMP_MPO_wavFile.toFile())) {
            AudioFormat OMP_MPO_baseFormat = OMP_MPO_sourceStream.getFormat();
            AudioFormat OMP_MPO_pcm16 = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    OMP_MPO_baseFormat.getSampleRate(),
                    16,
                    OMP_MPO_baseFormat.getChannels(),
                    OMP_MPO_baseFormat.getChannels() * 2,
                    OMP_MPO_baseFormat.getSampleRate(),
                    false
            );
            try (AudioInputStream OMP_MPO_decoded = AudioSystem.getAudioInputStream(OMP_MPO_pcm16, OMP_MPO_sourceStream)) {
                byte[] OMP_MPO_bytes = OMP_MPO_decoded.readAllBytes();
                int OMP_MPO_channels = OMP_MPO_pcm16.getChannels();
                int OMP_MPO_frames = OMP_MPO_bytes.length / (2 * OMP_MPO_channels);
                float[] OMP_MPO_mono = new float[OMP_MPO_frames];
                float[][] OMP_MPO_channelData = new float[OMP_MPO_channels][OMP_MPO_frames];
                ByteBuffer OMP_MPO_bb = ByteBuffer.wrap(OMP_MPO_bytes).order(ByteOrder.LITTLE_ENDIAN);
                for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_frames; OMP_MPO_i++) {
                    float OMP_MPO_sum = 0f;
                    for (int OMP_MPO_ch = 0; OMP_MPO_ch < OMP_MPO_channels; OMP_MPO_ch++) {
                        float OMP_MPO_sample = OMP_MPO_bb.getShort() / 32768.0f;
                        OMP_MPO_channelData[OMP_MPO_ch][OMP_MPO_i] = OMP_MPO_sample;
                        OMP_MPO_sum += OMP_MPO_sample;
                    }
                    OMP_MPO_mono[OMP_MPO_i] = OMP_MPO_sum / OMP_MPO_channels;
                }
                return new OMP_MPO_AudioBuffer(OMP_MPO_mono, OMP_MPO_channelData, (int) OMP_MPO_pcm16.getSampleRate(), OMP_MPO_channels);
            }
        } catch (UnsupportedAudioFileException | IOException OMP_MPO_e) {
            throw new OMP_MPO_AudioProcessingException("Error leyendo WAV directo: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    private OMP_MPO_AudioBuffer OMP_MPO_resampleBuffer(OMP_MPO_AudioBuffer OMP_MPO_source, int OMP_MPO_targetSampleRate) {
        float[] OMP_MPO_mono = OMP_MPO_AudioProcessor.OMP_MPO_resampleLinear(OMP_MPO_source.OMP_MPO_getMonoSamples(), OMP_MPO_source.OMP_MPO_getSampleRate(), OMP_MPO_targetSampleRate);
        int OMP_MPO_ch = OMP_MPO_source.OMP_MPO_getChannels();
        float[][] OMP_MPO_channels = new float[OMP_MPO_ch][];
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_ch; OMP_MPO_i++) {
            OMP_MPO_channels[OMP_MPO_i] = OMP_MPO_AudioProcessor.OMP_MPO_resampleLinear(OMP_MPO_source.OMP_MPO_getChannelSamples()[OMP_MPO_i], OMP_MPO_source.OMP_MPO_getSampleRate(), OMP_MPO_targetSampleRate);
        }
        return new OMP_MPO_AudioBuffer(OMP_MPO_mono, OMP_MPO_channels, OMP_MPO_targetSampleRate, OMP_MPO_ch);
    }

    private void OMP_MPO_runProcess(List<String> OMP_MPO_cmd, int OMP_MPO_timeoutSeconds) throws IOException, InterruptedException {
        ProcessBuilder OMP_MPO_pb = new ProcessBuilder(OMP_MPO_cmd);
        OMP_MPO_pb.redirectErrorStream(true);
        Process OMP_MPO_p = OMP_MPO_pb.start();
        String OMP_MPO_out = new String(OMP_MPO_p.getInputStream().readAllBytes());
        if (!OMP_MPO_p.waitFor(OMP_MPO_timeoutSeconds, TimeUnit.SECONDS) || OMP_MPO_p.exitValue() != 0) {
            throw new OMP_MPO_AudioProcessingException("FFmpeg error: " + OMP_MPO_out);
        }
    }

    private static short OMP_MPO_floatToShort(float OMP_MPO_sample) {
        float OMP_MPO_clamped = Math.max(-1.0f, Math.min(1.0f, OMP_MPO_sample));
        return (short) Math.round(OMP_MPO_clamped * 32767.0f);
    }

    private static String OMP_MPO_getExtension(Path OMP_MPO_path) {
        String OMP_MPO_name = OMP_MPO_path.getFileName().toString();
        int OMP_MPO_idx = OMP_MPO_name.lastIndexOf('.');
        return OMP_MPO_idx >= 0 ? OMP_MPO_name.substring(OMP_MPO_idx + 1).toLowerCase(Locale.ROOT) : "";
    }
}
