package com.musicai.studio.playback;

import com.musicai.studio.model.OMP_MPO_AudioBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Synthesizer;
import javax.sound.sampled.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.DoubleConsumer;

public class OMP_MPO_AudioPlayerService implements AutoCloseable {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_AudioPlayerService.class);

    private OMP_MPO_AudioBuffer OMP_MPO_currentBuffer;
    private volatile double OMP_MPO_positionSeconds = 0.0;
    private volatile double OMP_MPO_volume = 0.85;
    private volatile double OMP_MPO_speed = 1.0;
    private volatile boolean OMP_MPO_loopEnabled = false;
    private volatile double OMP_MPO_loopStartSeconds = 0.0;
    private volatile double OMP_MPO_loopEndSeconds = 0.0;

    private final AtomicBoolean OMP_MPO_playing = new AtomicBoolean(false);
    private final AtomicReference<Thread> OMP_MPO_playbackThread = new AtomicReference<>();
    private DoubleConsumer OMP_MPO_positionListener;
    private Runnable OMP_MPO_onStopListener;

    private Synthesizer OMP_MPO_midiSynth;

    public synchronized void OMP_MPO_loadBuffer(OMP_MPO_AudioBuffer OMP_MPO_buffer) {
        OMP_MPO_stop();
        this.OMP_MPO_currentBuffer = OMP_MPO_buffer;
        this.OMP_MPO_positionSeconds = 0.0;
        this.OMP_MPO_loopStartSeconds = 0.0;
        this.OMP_MPO_loopEndSeconds = OMP_MPO_buffer != null ? OMP_MPO_buffer.OMP_MPO_getDurationSeconds() : 0.0;
        OMP_MPO_notifyPosition();
    }

    public void OMP_MPO_setPositionListener(DoubleConsumer OMP_MPO_listener) {
        this.OMP_MPO_positionListener = OMP_MPO_listener;
    }

    public void OMP_MPO_setOnStopListener(Runnable OMP_MPO_listener) {
        this.OMP_MPO_onStopListener = OMP_MPO_listener;
    }

    public synchronized void OMP_MPO_play() {
        if (OMP_MPO_currentBuffer == null || OMP_MPO_currentBuffer.OMP_MPO_getFrameCount() == 0) {
            return;
        }
        if (OMP_MPO_playing.get()) {
            return;
        }
        if (OMP_MPO_positionSeconds >= OMP_MPO_currentBuffer.OMP_MPO_getDurationSeconds() - 0.05) {
            OMP_MPO_positionSeconds = 0.0;
        }
        OMP_MPO_playing.set(true);
        Thread OMP_MPO_thread = new Thread(this::OMP_MPO_runPlaybackLoop, "musicai-audio-playback");
        OMP_MPO_thread.setDaemon(true);
        OMP_MPO_playbackThread.set(OMP_MPO_thread);
        OMP_MPO_thread.start();
    }

    public synchronized void OMP_MPO_pause() {
        OMP_MPO_playing.set(false);
        Thread OMP_MPO_t = OMP_MPO_playbackThread.getAndSet(null);
        if (OMP_MPO_t != null) {
            OMP_MPO_t.interrupt();
        }
    }

    public synchronized void OMP_MPO_stop() {
        OMP_MPO_pause();
        OMP_MPO_positionSeconds = 0.0;
        OMP_MPO_notifyPosition();
        if (OMP_MPO_onStopListener != null) {
            OMP_MPO_onStopListener.run();
        }
    }

    public void OMP_MPO_seek(double OMP_MPO_seconds) {
        if (OMP_MPO_currentBuffer == null) return;
        this.OMP_MPO_positionSeconds = Math.max(0.0, Math.min(OMP_MPO_currentBuffer.OMP_MPO_getDurationSeconds(), OMP_MPO_seconds));
        OMP_MPO_notifyPosition();
    }

    public void OMP_MPO_skip(double OMP_MPO_deltaSeconds) {
        OMP_MPO_seek(OMP_MPO_positionSeconds + OMP_MPO_deltaSeconds);
    }

    public double OMP_MPO_getPositionSeconds() { return OMP_MPO_positionSeconds; }
    public double OMP_MPO_getDurationSeconds() { return OMP_MPO_currentBuffer != null ? OMP_MPO_currentBuffer.OMP_MPO_getDurationSeconds() : 0.0; }
    public boolean OMP_MPO_isPlaying() { return OMP_MPO_playing.get(); }

    public void OMP_MPO_setVolume(double OMP_MPO_volume) { this.OMP_MPO_volume = Math.max(0.0, Math.min(1.5, OMP_MPO_volume)); }
    public void OMP_MPO_setSpeed(double OMP_MPO_speed) { this.OMP_MPO_speed = Math.max(0.25, Math.min(2.0, OMP_MPO_speed)); }
    public void OMP_MPO_setLoopEnabled(boolean OMP_MPO_loopEnabled) { this.OMP_MPO_loopEnabled = OMP_MPO_loopEnabled; }
    public void OMP_MPO_setLoopRange(double OMP_MPO_startSec, double OMP_MPO_endSec) {
        this.OMP_MPO_loopStartSeconds = Math.max(0.0, OMP_MPO_startSec);
        this.OMP_MPO_loopEndSeconds = Math.max(this.OMP_MPO_loopStartSeconds + 0.1, OMP_MPO_endSec);
    }

    public void OMP_MPO_previewMidiNote(int OMP_MPO_midiNumber, int OMP_MPO_velocity, int OMP_MPO_durationMs) {
        Thread OMP_MPO_t = new Thread(() -> {
            try {
                OMP_MPO_ensureSynth();
                if (OMP_MPO_midiSynth == null) return;
                MidiChannel[] OMP_MPO_channels = OMP_MPO_midiSynth.getChannels();
                if (OMP_MPO_channels.length > 0 && OMP_MPO_channels[0] != null) {
                    OMP_MPO_channels[0].noteOn(OMP_MPO_midiNumber, Math.max(20, Math.min(127, OMP_MPO_velocity)));
                    Thread.sleep(OMP_MPO_durationMs);
                    OMP_MPO_channels[0].noteOff(OMP_MPO_midiNumber);
                }
            } catch (Exception OMP_MPO_e) {
                OMP_MPO_log.debug("No se pudo previsualizar nota MIDI {}: {}", OMP_MPO_midiNumber, OMP_MPO_e.getMessage());
            }
        }, "musicai-midi-preview");
        OMP_MPO_t.setDaemon(true);
        OMP_MPO_t.start();
    }

    public void OMP_MPO_warmUpSynth() {
        Thread OMP_MPO_t = new Thread(this::OMP_MPO_ensureSynth, "musicai-midi-warmup");
        OMP_MPO_t.setDaemon(true);
        OMP_MPO_t.start();
    }

    private synchronized void OMP_MPO_ensureSynth() {
        if (OMP_MPO_midiSynth != null && OMP_MPO_midiSynth.isOpen()) return;
        try {
            OMP_MPO_midiSynth = MidiSystem.getSynthesizer();
            OMP_MPO_midiSynth.open();
        } catch (Exception OMP_MPO_e) {
            OMP_MPO_log.warn("Sintetizador MIDI JVM no disponible: {}", OMP_MPO_e.getMessage());
            OMP_MPO_midiSynth = null;
        }
    }

    private void OMP_MPO_runPlaybackLoop() {
        OMP_MPO_AudioBuffer OMP_MPO_buf = OMP_MPO_currentBuffer;
        int OMP_MPO_sampleRate = OMP_MPO_buf.OMP_MPO_getSampleRate();
        int OMP_MPO_channels = OMP_MPO_buf.OMP_MPO_getChannels() >= 2 ? 2 : 1;
        AudioFormat OMP_MPO_format = new AudioFormat(OMP_MPO_sampleRate, 16, OMP_MPO_channels, true, false);
        DataLine.Info OMP_MPO_info = new DataLine.Info(SourceDataLine.class, OMP_MPO_format);

        try (SourceDataLine OMP_MPO_line = (SourceDataLine) AudioSystem.getLine(OMP_MPO_info)) {
            OMP_MPO_line.open(OMP_MPO_format, 8192);
            OMP_MPO_line.start();

            float[] OMP_MPO_left = OMP_MPO_buf.OMP_MPO_getChannelSamples()[0];
            float[] OMP_MPO_right = OMP_MPO_channels == 2 && OMP_MPO_buf.OMP_MPO_getChannelSamples().length >= 2
                    ? OMP_MPO_buf.OMP_MPO_getChannelSamples()[1]
                    : OMP_MPO_left;
            int OMP_MPO_totalFrames = OMP_MPO_buf.OMP_MPO_getFrameCount();
            final int OMP_MPO_chunkFrames = 1024;
            byte[] OMP_MPO_outBytes = new byte[OMP_MPO_chunkFrames * OMP_MPO_channels * 2];

            double OMP_MPO_frameCursor = OMP_MPO_positionSeconds * OMP_MPO_sampleRate;
            long OMP_MPO_lastNotify = 0;

            while (OMP_MPO_playing.get()) {
                double OMP_MPO_effectiveEnd = OMP_MPO_loopEnabled && OMP_MPO_loopEndSeconds > OMP_MPO_loopStartSeconds
                        ? Math.min(OMP_MPO_totalFrames, OMP_MPO_loopEndSeconds * OMP_MPO_sampleRate)
                        : OMP_MPO_totalFrames;

                if (OMP_MPO_frameCursor >= OMP_MPO_effectiveEnd) {
                    if (OMP_MPO_loopEnabled) {
                        OMP_MPO_frameCursor = OMP_MPO_loopStartSeconds * OMP_MPO_sampleRate;
                    } else {
                        OMP_MPO_playing.set(false);
                        OMP_MPO_positionSeconds = OMP_MPO_buf.OMP_MPO_getDurationSeconds();
                        OMP_MPO_notifyPosition();
                        if (OMP_MPO_onStopListener != null) OMP_MPO_onStopListener.run();
                        break;
                    }
                }

                double OMP_MPO_step = OMP_MPO_speed;
                float OMP_MPO_vol = (float) OMP_MPO_volume;
                int OMP_MPO_byteIdx = 0;
                int OMP_MPO_producedFrames = 0;

                for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_chunkFrames; OMP_MPO_i++) {
                    int OMP_MPO_idx = (int) OMP_MPO_frameCursor;
                    if (OMP_MPO_idx >= OMP_MPO_effectiveEnd || OMP_MPO_idx >= OMP_MPO_totalFrames) {
                        break;
                    }
                    int OMP_MPO_nextIdx = Math.min(OMP_MPO_idx + 1, OMP_MPO_totalFrames - 1);
                    double OMP_MPO_frac = OMP_MPO_frameCursor - OMP_MPO_idx;

                    float OMP_MPO_lVal = (float) (OMP_MPO_left[OMP_MPO_idx] * (1.0 - OMP_MPO_frac) + OMP_MPO_left[OMP_MPO_nextIdx] * OMP_MPO_frac) * OMP_MPO_vol;
                    short OMP_MPO_lShort = OMP_MPO_floatToShort(OMP_MPO_lVal);
                    OMP_MPO_outBytes[OMP_MPO_byteIdx++] = (byte) (OMP_MPO_lShort & 0xFF);
                    OMP_MPO_outBytes[OMP_MPO_byteIdx++] = (byte) ((OMP_MPO_lShort >> 8) & 0xFF);

                    if (OMP_MPO_channels == 2) {
                        float OMP_MPO_rVal = (float) (OMP_MPO_right[OMP_MPO_idx] * (1.0 - OMP_MPO_frac) + OMP_MPO_right[OMP_MPO_nextIdx] * OMP_MPO_frac) * OMP_MPO_vol;
                        short OMP_MPO_rShort = OMP_MPO_floatToShort(OMP_MPO_rVal);
                        OMP_MPO_outBytes[OMP_MPO_byteIdx++] = (byte) (OMP_MPO_rShort & 0xFF);
                        OMP_MPO_outBytes[OMP_MPO_byteIdx++] = (byte) ((OMP_MPO_rShort >> 8) & 0xFF);
                    }
                    OMP_MPO_frameCursor += OMP_MPO_step;
                    OMP_MPO_producedFrames++;
                }

                if (OMP_MPO_producedFrames > 0) {
                    OMP_MPO_line.write(OMP_MPO_outBytes, 0, OMP_MPO_byteIdx);
                    OMP_MPO_positionSeconds = OMP_MPO_frameCursor / OMP_MPO_sampleRate;
                    long OMP_MPO_now = System.currentTimeMillis();
                    if (OMP_MPO_now - OMP_MPO_lastNotify >= 45) {
                        OMP_MPO_notifyPosition();
                        OMP_MPO_lastNotify = OMP_MPO_now;
                    }
                }
            }
            OMP_MPO_line.drain();
        } catch (Exception OMP_MPO_e) {
            OMP_MPO_log.error("Error en reproducción PCM: {}", OMP_MPO_e.getMessage(), OMP_MPO_e);
            OMP_MPO_playing.set(false);
        }
    }

    private void OMP_MPO_notifyPosition() {
        if (OMP_MPO_positionListener != null) {
            OMP_MPO_positionListener.accept(OMP_MPO_positionSeconds);
        }
    }

    private static short OMP_MPO_floatToShort(float OMP_MPO_v) {
        float OMP_MPO_clamped = Math.max(-1.0f, Math.min(1.0f, OMP_MPO_v));
        return (short) Math.round(OMP_MPO_clamped * 32767.0f);
    }

    @Override
    public void close() {
        OMP_MPO_stop();
        if (OMP_MPO_midiSynth != null && OMP_MPO_midiSynth.isOpen()) {
            OMP_MPO_midiSynth.close();
        }
    }
}
