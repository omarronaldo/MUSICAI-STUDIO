package com.musicai.studio.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.musicai.studio.audio.OMP_MPO_AudioMetadata;
import com.musicai.studio.database.OMP_MPO_DatabaseManager;
import com.musicai.studio.exception.OMP_MPO_PersistenceException;
import com.musicai.studio.model.*;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OMP_MPO_ProjectRepository {

    private final OMP_MPO_DatabaseManager OMP_MPO_db;
    private final ObjectMapper OMP_MPO_mapper = new ObjectMapper();

    public OMP_MPO_ProjectRepository(OMP_MPO_DatabaseManager OMP_MPO_db) {
        this.OMP_MPO_db = OMP_MPO_db;
    }

    public void OMP_MPO_saveProject(OMP_MPO_Project OMP_MPO_project) {
        OMP_MPO_project.OMP_MPO_setUpdatedAt(Instant.now());
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection()) {
            OMP_MPO_conn.setAutoCommit(false);
            try {
                try (PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("""
                        INSERT INTO projects (id, name, description, audio_file_path, custom_bpm,
                                              custom_key_tonic, custom_key_mode, notes_edited, created_at, updated_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT(id) DO UPDATE SET
                            name = excluded.name,
                            description = excluded.description,
                            audio_file_path = excluded.audio_file_path,
                            custom_bpm = excluded.custom_bpm,
                            custom_key_tonic = excluded.custom_key_tonic,
                            custom_key_mode = excluded.custom_key_mode,
                            notes_edited = excluded.notes_edited,
                            updated_at = excluded.updated_at
                        """)) {
                    OMP_MPO_ps.setString(1, OMP_MPO_project.OMP_MPO_getId());
                    OMP_MPO_ps.setString(2, OMP_MPO_project.OMP_MPO_getName());
                    OMP_MPO_ps.setString(3, OMP_MPO_project.OMP_MPO_getDescription());
                    OMP_MPO_ps.setString(4, OMP_MPO_project.OMP_MPO_getAudioFilePath());
                    if (OMP_MPO_project.OMP_MPO_getCustomBpm() != null) OMP_MPO_ps.setDouble(5, OMP_MPO_project.OMP_MPO_getCustomBpm());
                    else OMP_MPO_ps.setNull(5, Types.REAL);
                    if (OMP_MPO_project.OMP_MPO_getCustomKey() != null) {
                        OMP_MPO_ps.setString(6, OMP_MPO_project.OMP_MPO_getCustomKey().OMP_MPO_getTonic());
                        OMP_MPO_ps.setString(7, OMP_MPO_project.OMP_MPO_getCustomKey().OMP_MPO_getMode().name());
                    } else {
                        OMP_MPO_ps.setNull(6, Types.VARCHAR);
                        OMP_MPO_ps.setNull(7, Types.VARCHAR);
                    }
                    OMP_MPO_ps.setInt(8, OMP_MPO_project.OMP_MPO_isNotesEdited() ? 1 : 0);
                    OMP_MPO_ps.setString(9, OMP_MPO_project.OMP_MPO_getCreatedAt().toString());
                    OMP_MPO_ps.setString(10, OMP_MPO_project.OMP_MPO_getUpdatedAt().toString());
                    OMP_MPO_ps.executeUpdate();
                }

                try (PreparedStatement OMP_MPO_delAudio = OMP_MPO_conn.prepareStatement("DELETE FROM audio_files WHERE project_id = ?")) {
                    OMP_MPO_delAudio.setString(1, OMP_MPO_project.OMP_MPO_getId());
                    OMP_MPO_delAudio.executeUpdate();
                }
                OMP_MPO_AnalysisResult OMP_MPO_ar = OMP_MPO_project.OMP_MPO_getAnalysisResult();
                if (OMP_MPO_ar != null && OMP_MPO_ar.OMP_MPO_getAudioMetadata() != null) {
                    OMP_MPO_AudioMetadata OMP_MPO_meta = OMP_MPO_ar.OMP_MPO_getAudioMetadata();
                    try (PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("""
                            INSERT INTO audio_files (id, project_id, file_path, file_name, format,
                                                     duration_seconds, sample_rate, channels, bit_depth,
                                                     file_size_bytes, sha256)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """)) {
                        OMP_MPO_ps.setString(1, UUID.randomUUID().toString());
                        OMP_MPO_ps.setString(2, OMP_MPO_project.OMP_MPO_getId());
                        OMP_MPO_ps.setString(3, OMP_MPO_meta.OMP_MPO_getFilePath());
                        OMP_MPO_ps.setString(4, OMP_MPO_meta.OMP_MPO_getFileName());
                        OMP_MPO_ps.setString(5, OMP_MPO_meta.OMP_MPO_getFormat());
                        OMP_MPO_ps.setDouble(6, OMP_MPO_meta.OMP_MPO_getDurationSeconds());
                        OMP_MPO_ps.setInt(7, OMP_MPO_meta.OMP_MPO_getSampleRate());
                        OMP_MPO_ps.setInt(8, OMP_MPO_meta.OMP_MPO_getChannels());
                        OMP_MPO_ps.setInt(9, OMP_MPO_meta.OMP_MPO_getBitDepth());
                        OMP_MPO_ps.setLong(10, OMP_MPO_meta.OMP_MPO_getFileSizeBytes());
                        OMP_MPO_ps.setString(11, OMP_MPO_meta.OMP_MPO_getSha256());
                        OMP_MPO_ps.executeUpdate();
                    }
                }

                try (PreparedStatement OMP_MPO_delSessions = OMP_MPO_conn.prepareStatement("DELETE FROM analysis_sessions WHERE project_id = ?")) {
                    OMP_MPO_delSessions.setString(1, OMP_MPO_project.OMP_MPO_getId());
                    OMP_MPO_delSessions.executeUpdate();
                }
                if (OMP_MPO_ar != null) {
                    try (PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("""
                            INSERT INTO analysis_sessions (id, project_id, engine_used, bpm, bpm_confidence,
                                                           key_tonic, key_mode, key_confidence,
                                                           time_sig_num, time_sig_den, created_at)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """)) {
                        OMP_MPO_ps.setString(1, OMP_MPO_ar.OMP_MPO_getId());
                        OMP_MPO_ps.setString(2, OMP_MPO_project.OMP_MPO_getId());
                        OMP_MPO_ps.setString(3, OMP_MPO_ar.OMP_MPO_getAnalysisEngine());
                        OMP_MPO_ps.setDouble(4, OMP_MPO_ar.OMP_MPO_getBpm());
                        OMP_MPO_ps.setDouble(5, OMP_MPO_ar.OMP_MPO_getBpmConfidence());
                        if (OMP_MPO_ar.OMP_MPO_getKeySignature() != null) {
                            OMP_MPO_ps.setString(6, OMP_MPO_ar.OMP_MPO_getKeySignature().OMP_MPO_getTonic());
                            OMP_MPO_ps.setString(7, OMP_MPO_ar.OMP_MPO_getKeySignature().OMP_MPO_getMode().name());
                            OMP_MPO_ps.setDouble(8, OMP_MPO_ar.OMP_MPO_getKeySignature().OMP_MPO_getConfidence());
                        } else {
                            OMP_MPO_ps.setString(6, "C");
                            OMP_MPO_ps.setString(7, OMP_MPO_KeySignature.OMP_MPO_Mode.MAJOR.name());
                            OMP_MPO_ps.setDouble(8, 0.0);
                        }
                        OMP_MPO_ps.setInt(9, OMP_MPO_ar.OMP_MPO_getTimeSignatureNumerator());
                        OMP_MPO_ps.setInt(10, OMP_MPO_ar.OMP_MPO_getTimeSignatureDenominator());
                        OMP_MPO_ps.setString(11, OMP_MPO_ar.OMP_MPO_getCreatedAt().toString());
                        OMP_MPO_ps.executeUpdate();
                    }

                    try (PreparedStatement OMP_MPO_psNote = OMP_MPO_conn.prepareStatement("""
                            INSERT INTO musical_notes (id, session_id, track_id, note_name, octave, midi_number,
                                                       frequency_hz, start_seconds, end_seconds, intensity,
                                                       confidence, quantized_duration)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """)) {
                        for (OMP_MPO_MusicalNote OMP_MPO_note : OMP_MPO_ar.OMP_MPO_getNotes()) {
                            OMP_MPO_psNote.setString(1, OMP_MPO_note.OMP_MPO_getId());
                            OMP_MPO_psNote.setString(2, OMP_MPO_ar.OMP_MPO_getId());
                            OMP_MPO_psNote.setString(3, OMP_MPO_note.OMP_MPO_getTrackId());
                            OMP_MPO_psNote.setString(4, OMP_MPO_note.OMP_MPO_getNoteName());
                            OMP_MPO_psNote.setInt(5, OMP_MPO_note.OMP_MPO_getOctave());
                            OMP_MPO_psNote.setInt(6, OMP_MPO_note.OMP_MPO_getMidiNumber());
                            OMP_MPO_psNote.setDouble(7, OMP_MPO_note.OMP_MPO_getFrequencyHz());
                            OMP_MPO_psNote.setDouble(8, OMP_MPO_note.OMP_MPO_getStartSeconds());
                            OMP_MPO_psNote.setDouble(9, OMP_MPO_note.OMP_MPO_getEndSeconds());
                            OMP_MPO_psNote.setDouble(10, OMP_MPO_note.OMP_MPO_getIntensity());
                            OMP_MPO_psNote.setDouble(11, OMP_MPO_note.OMP_MPO_getConfidence());
                            OMP_MPO_psNote.setString(12, OMP_MPO_note.OMP_MPO_getQuantizedDuration());
                            OMP_MPO_psNote.addBatch();
                        }
                        OMP_MPO_psNote.executeBatch();
                    }

                    try (PreparedStatement OMP_MPO_psChord = OMP_MPO_conn.prepareStatement("""
                            INSERT INTO chords (id, session_id, root, quality, notes_json,
                                                start_seconds, end_seconds, confidence)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                            """)) {
                        for (OMP_MPO_ChordEvent OMP_MPO_chord : OMP_MPO_ar.OMP_MPO_getChords()) {
                            OMP_MPO_psChord.setString(1, OMP_MPO_chord.OMP_MPO_getId());
                            OMP_MPO_psChord.setString(2, OMP_MPO_ar.OMP_MPO_getId());
                            OMP_MPO_psChord.setString(3, OMP_MPO_chord.OMP_MPO_getRoot());
                            OMP_MPO_psChord.setString(4, OMP_MPO_chord.OMP_MPO_getQuality().name());
                            OMP_MPO_psChord.setString(5, OMP_MPO_mapper.writeValueAsString(OMP_MPO_chord.OMP_MPO_getNotes()));
                            OMP_MPO_psChord.setDouble(6, OMP_MPO_chord.OMP_MPO_getStartSeconds());
                            OMP_MPO_psChord.setDouble(7, OMP_MPO_chord.OMP_MPO_getEndSeconds());
                            OMP_MPO_psChord.setDouble(8, OMP_MPO_chord.OMP_MPO_getConfidence());
                            OMP_MPO_psChord.addBatch();
                        }
                        OMP_MPO_psChord.executeBatch();
                    }
                }

                try (PreparedStatement OMP_MPO_delTracks = OMP_MPO_conn.prepareStatement("DELETE FROM tracks WHERE project_id = ?")) {
                    OMP_MPO_delTracks.setString(1, OMP_MPO_project.OMP_MPO_getId());
                    OMP_MPO_delTracks.executeUpdate();
                }
                if (OMP_MPO_project.OMP_MPO_getTracks() != null && !OMP_MPO_project.OMP_MPO_getTracks().isEmpty()) {
                    try (PreparedStatement OMP_MPO_psTrack = OMP_MPO_conn.prepareStatement("""
                            INSERT INTO tracks (id, project_id, name, stem_type, audio_file_path, muted, solo, volume)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                            """)) {
                        for (OMP_MPO_InstrumentTrack OMP_MPO_track : OMP_MPO_project.OMP_MPO_getTracks()) {
                            OMP_MPO_psTrack.setString(1, OMP_MPO_track.OMP_MPO_getId());
                            OMP_MPO_psTrack.setString(2, OMP_MPO_project.OMP_MPO_getId());
                            OMP_MPO_psTrack.setString(3, OMP_MPO_track.OMP_MPO_getName());
                            OMP_MPO_psTrack.setString(4, OMP_MPO_track.OMP_MPO_getStemType().name());
                            OMP_MPO_psTrack.setString(5, OMP_MPO_track.OMP_MPO_getAudioFilePath());
                            OMP_MPO_psTrack.setInt(6, OMP_MPO_track.OMP_MPO_isMuted() ? 1 : 0);
                            OMP_MPO_psTrack.setInt(7, OMP_MPO_track.OMP_MPO_isSolo() ? 1 : 0);
                            OMP_MPO_psTrack.setDouble(8, OMP_MPO_track.OMP_MPO_getVolume());
                            OMP_MPO_psTrack.addBatch();
                        }
                        OMP_MPO_psTrack.executeBatch();
                    }
                }

                OMP_MPO_conn.commit();
            } catch (Exception OMP_MPO_e) {
                OMP_MPO_conn.rollback();
                throw OMP_MPO_e;
            }
        } catch (Exception OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error guardando proyecto en SQLite: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public List<OMP_MPO_Project> OMP_MPO_findAll() {
        List<OMP_MPO_Project> OMP_MPO_projects = new ArrayList<>();
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("SELECT * FROM projects ORDER BY updated_at DESC");
             ResultSet OMP_MPO_rs = OMP_MPO_ps.executeQuery()) {
            while (OMP_MPO_rs.next()) {
                OMP_MPO_Project OMP_MPO_p = OMP_MPO_mapProjectRow(OMP_MPO_rs);
                OMP_MPO_projects.add(OMP_MPO_p);
            }
            return OMP_MPO_projects;
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error listando proyectos: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public Optional<OMP_MPO_Project> OMP_MPO_findById(String OMP_MPO_id) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("SELECT * FROM projects WHERE id = ?")) {
            OMP_MPO_ps.setString(1, OMP_MPO_id);
            try (ResultSet OMP_MPO_rs = OMP_MPO_ps.executeQuery()) {
                if (!OMP_MPO_rs.next()) {
                    return Optional.empty();
                }
                OMP_MPO_Project OMP_MPO_p = OMP_MPO_mapProjectRow(OMP_MPO_rs);
                OMP_MPO_loadProjectDetails(OMP_MPO_conn, OMP_MPO_p);
                return Optional.of(OMP_MPO_p);
            }
        } catch (Exception OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error cargando proyecto " + OMP_MPO_id + ": " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public void OMP_MPO_deleteById(String OMP_MPO_id) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("DELETE FROM projects WHERE id = ?")) {
            OMP_MPO_ps.setString(1, OMP_MPO_id);
            OMP_MPO_ps.executeUpdate();
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error eliminando proyecto " + OMP_MPO_id + ": " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public int OMP_MPO_countProjects() {
        return OMP_MPO_countTable("projects");
    }

    public int OMP_MPO_countExports() {
        return OMP_MPO_countTable("export_history");
    }

    public void OMP_MPO_recordExport(String OMP_MPO_projectId, String OMP_MPO_format, String OMP_MPO_outputPath) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("""
                     INSERT INTO export_history (id, project_id, export_format, output_path, created_at)
                     VALUES (?, ?, ?, ?, ?)
                     """)) {
            OMP_MPO_ps.setString(1, UUID.randomUUID().toString());
            OMP_MPO_ps.setString(2, OMP_MPO_projectId);
            OMP_MPO_ps.setString(3, OMP_MPO_format);
            OMP_MPO_ps.setString(4, OMP_MPO_outputPath);
            OMP_MPO_ps.setString(5, Instant.now().toString());
            OMP_MPO_ps.executeUpdate();
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error registrando exportación: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public void OMP_MPO_saveModelStatus(OMP_MPO_ModelInfo OMP_MPO_info) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("""
                     INSERT INTO model_registry (id, name, task_type, relative_path, version, license,
                                                 size_bytes, sha256, status, last_verified_at)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                     ON CONFLICT(id) DO UPDATE SET
                         size_bytes = excluded.size_bytes,
                         sha256 = excluded.sha256,
                         status = excluded.status,
                         last_verified_at = excluded.last_verified_at
                     """)) {
            OMP_MPO_ps.setString(1, OMP_MPO_info.OMP_MPO_getId());
            OMP_MPO_ps.setString(2, OMP_MPO_info.OMP_MPO_getName());
            OMP_MPO_ps.setString(3, OMP_MPO_info.OMP_MPO_getTaskType());
            OMP_MPO_ps.setString(4, OMP_MPO_info.OMP_MPO_getRelativePath());
            OMP_MPO_ps.setString(5, OMP_MPO_info.OMP_MPO_getVersion());
            OMP_MPO_ps.setString(6, OMP_MPO_info.OMP_MPO_getLicense());
            OMP_MPO_ps.setLong(7, OMP_MPO_info.OMP_MPO_getActualSizeBytes());
            OMP_MPO_ps.setString(8, OMP_MPO_info.OMP_MPO_getActualSha256());
            OMP_MPO_ps.setString(9, OMP_MPO_info.OMP_MPO_getStatus().name());
            OMP_MPO_ps.setString(10, Instant.now().toString());
            OMP_MPO_ps.executeUpdate();
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error actualizando registro de modelos: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public void OMP_MPO_putSetting(String OMP_MPO_key, String OMP_MPO_value) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("""
                     INSERT INTO application_settings (setting_key, setting_value, updated_at)
                     VALUES (?, ?, ?)
                     ON CONFLICT(setting_key) DO UPDATE SET
                         setting_value = excluded.setting_value,
                         updated_at = excluded.updated_at
                     """)) {
            OMP_MPO_ps.setString(1, OMP_MPO_key);
            OMP_MPO_ps.setString(2, OMP_MPO_value);
            OMP_MPO_ps.setString(3, Instant.now().toString());
            OMP_MPO_ps.executeUpdate();
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error guardando ajuste " + OMP_MPO_key + ": " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    public String OMP_MPO_getSetting(String OMP_MPO_key, String OMP_MPO_defaultValue) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("SELECT setting_value FROM application_settings WHERE setting_key = ?")) {
            OMP_MPO_ps.setString(1, OMP_MPO_key);
            try (ResultSet OMP_MPO_rs = OMP_MPO_ps.executeQuery()) {
                return OMP_MPO_rs.next() ? OMP_MPO_rs.getString(1) : OMP_MPO_defaultValue;
            }
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error leyendo ajuste " + OMP_MPO_key + ": " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    private int OMP_MPO_countTable(String OMP_MPO_table) {
        try (Connection OMP_MPO_conn = OMP_MPO_db.OMP_MPO_getConnection();
             Statement OMP_MPO_st = OMP_MPO_conn.createStatement();
             ResultSet OMP_MPO_rs = OMP_MPO_st.executeQuery("SELECT COUNT(*) FROM " + OMP_MPO_table)) {
            return OMP_MPO_rs.next() ? OMP_MPO_rs.getInt(1) : 0;
        } catch (SQLException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error contando registros en " + OMP_MPO_table, OMP_MPO_e);
        }
    }

    private OMP_MPO_Project OMP_MPO_mapProjectRow(ResultSet OMP_MPO_rs) throws SQLException {
        OMP_MPO_Project OMP_MPO_p = new OMP_MPO_Project();
        OMP_MPO_p.OMP_MPO_setId(OMP_MPO_rs.getString("id"));
        OMP_MPO_p.OMP_MPO_setName(OMP_MPO_rs.getString("name"));
        OMP_MPO_p.OMP_MPO_setDescription(OMP_MPO_rs.getString("description"));
        OMP_MPO_p.OMP_MPO_setAudioFilePath(OMP_MPO_rs.getString("audio_file_path"));
        double OMP_MPO_bpmVal = OMP_MPO_rs.getDouble("custom_bpm");
        if (!OMP_MPO_rs.wasNull()) OMP_MPO_p.OMP_MPO_setCustomBpm(OMP_MPO_bpmVal);
        String OMP_MPO_tonic = OMP_MPO_rs.getString("custom_key_tonic");
        String OMP_MPO_mode = OMP_MPO_rs.getString("custom_key_mode");
        if (OMP_MPO_tonic != null && OMP_MPO_mode != null) {
            OMP_MPO_p.OMP_MPO_setCustomKey(new OMP_MPO_KeySignature(OMP_MPO_tonic, OMP_MPO_KeySignature.OMP_MPO_Mode.valueOf(OMP_MPO_mode), 1.0));
        }
        OMP_MPO_p.OMP_MPO_setNotesEdited(OMP_MPO_rs.getInt("notes_edited") == 1);
        OMP_MPO_p.OMP_MPO_setCreatedAt(Instant.parse(OMP_MPO_rs.getString("created_at")));
        OMP_MPO_p.OMP_MPO_setUpdatedAt(Instant.parse(OMP_MPO_rs.getString("updated_at")));
        return OMP_MPO_p;
    }

    private void OMP_MPO_loadProjectDetails(Connection OMP_MPO_conn, OMP_MPO_Project OMP_MPO_project) throws Exception {
        OMP_MPO_AudioMetadata OMP_MPO_audioMeta = null;
        try (PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("SELECT * FROM audio_files WHERE project_id = ? LIMIT 1")) {
            OMP_MPO_ps.setString(1, OMP_MPO_project.OMP_MPO_getId());
            try (ResultSet OMP_MPO_rs = OMP_MPO_ps.executeQuery()) {
                if (OMP_MPO_rs.next()) {
                    OMP_MPO_audioMeta = new OMP_MPO_AudioMetadata(
                            OMP_MPO_rs.getString("file_path"),
                            OMP_MPO_rs.getString("file_name"),
                            OMP_MPO_rs.getString("format"),
                            OMP_MPO_rs.getDouble("duration_seconds"),
                            OMP_MPO_rs.getInt("sample_rate"),
                            OMP_MPO_rs.getInt("channels"),
                            OMP_MPO_rs.getInt("bit_depth"),
                            OMP_MPO_rs.getLong("file_size_bytes"),
                            OMP_MPO_rs.getString("sha256")
                    );
                }
            }
        }

        try (PreparedStatement OMP_MPO_ps = OMP_MPO_conn.prepareStatement("SELECT * FROM analysis_sessions WHERE project_id = ? ORDER BY created_at DESC LIMIT 1")) {
            OMP_MPO_ps.setString(1, OMP_MPO_project.OMP_MPO_getId());
            try (ResultSet OMP_MPO_rs = OMP_MPO_ps.executeQuery()) {
                if (OMP_MPO_rs.next()) {
                    OMP_MPO_AnalysisResult OMP_MPO_ar = new OMP_MPO_AnalysisResult();
                    OMP_MPO_ar.OMP_MPO_setId(OMP_MPO_rs.getString("id"));
                    OMP_MPO_ar.OMP_MPO_setAudioMetadata(OMP_MPO_audioMeta);
                    OMP_MPO_ar.OMP_MPO_setAnalysisEngine(OMP_MPO_rs.getString("engine_used"));
                    OMP_MPO_ar.OMP_MPO_setBpm(OMP_MPO_rs.getDouble("bpm"));
                    OMP_MPO_ar.OMP_MPO_setBpmConfidence(OMP_MPO_rs.getDouble("bpm_confidence"));
                    OMP_MPO_ar.OMP_MPO_setKeySignature(new OMP_MPO_KeySignature(
                            OMP_MPO_rs.getString("key_tonic"),
                            OMP_MPO_KeySignature.OMP_MPO_Mode.valueOf(OMP_MPO_rs.getString("key_mode")),
                            OMP_MPO_rs.getDouble("key_confidence")
                    ));
                    OMP_MPO_ar.OMP_MPO_setTimeSignatureNumerator(OMP_MPO_rs.getInt("time_sig_num"));
                    OMP_MPO_ar.OMP_MPO_setTimeSignatureDenominator(OMP_MPO_rs.getInt("time_sig_den"));
                    OMP_MPO_ar.OMP_MPO_setCreatedAt(Instant.parse(OMP_MPO_rs.getString("created_at")));

                    try (PreparedStatement OMP_MPO_psN = OMP_MPO_conn.prepareStatement("SELECT * FROM musical_notes WHERE session_id = ? ORDER BY start_seconds ASC")) {
                        OMP_MPO_psN.setString(1, OMP_MPO_ar.OMP_MPO_getId());
                        try (ResultSet OMP_MPO_rsN = OMP_MPO_psN.executeQuery()) {
                            List<OMP_MPO_MusicalNote> OMP_MPO_notes = new ArrayList<>();
                            while (OMP_MPO_rsN.next()) {
                                OMP_MPO_MusicalNote OMP_MPO_note = new OMP_MPO_MusicalNote();
                                OMP_MPO_note.OMP_MPO_setId(OMP_MPO_rsN.getString("id"));
                                OMP_MPO_note.OMP_MPO_setTrackId(OMP_MPO_rsN.getString("track_id"));
                                OMP_MPO_note.OMP_MPO_setNoteName(OMP_MPO_rsN.getString("note_name"));
                                OMP_MPO_note.OMP_MPO_setOctave(OMP_MPO_rsN.getInt("octave"));
                                OMP_MPO_note.OMP_MPO_setMidiNumber(OMP_MPO_rsN.getInt("midi_number"));
                                OMP_MPO_note.OMP_MPO_setFrequencyHz(OMP_MPO_rsN.getDouble("frequency_hz"));
                                OMP_MPO_note.OMP_MPO_setStartSeconds(OMP_MPO_rsN.getDouble("start_seconds"));
                                OMP_MPO_note.OMP_MPO_setEndSeconds(OMP_MPO_rsN.getDouble("end_seconds"));
                                OMP_MPO_note.OMP_MPO_setIntensity(OMP_MPO_rsN.getDouble("intensity"));
                                OMP_MPO_note.OMP_MPO_setConfidence(OMP_MPO_rsN.getDouble("confidence"));
                                OMP_MPO_note.OMP_MPO_setQuantizedDuration(OMP_MPO_rsN.getString("quantized_duration"));
                                OMP_MPO_notes.add(OMP_MPO_note);
                            }
                            OMP_MPO_ar.OMP_MPO_setNotes(OMP_MPO_notes);
                        }
                    }

                    try (PreparedStatement OMP_MPO_psC = OMP_MPO_conn.prepareStatement("SELECT * FROM chords WHERE session_id = ? ORDER BY start_seconds ASC")) {
                        OMP_MPO_psC.setString(1, OMP_MPO_ar.OMP_MPO_getId());
                        try (ResultSet OMP_MPO_rsC = OMP_MPO_psC.executeQuery()) {
                            List<OMP_MPO_ChordEvent> OMP_MPO_chords = new ArrayList<>();
                            while (OMP_MPO_rsC.next()) {
                                List<String> OMP_MPO_chordNotes = OMP_MPO_mapper.readValue(OMP_MPO_rsC.getString("notes_json"), new TypeReference<>()
                                      {});
                                OMP_MPO_ChordEvent OMP_MPO_chord = new OMP_MPO_ChordEvent(
                                        OMP_MPO_rsC.getString("root"),
                                        OMP_MPO_ChordEvent.OMP_MPO_ChordQuality.valueOf(OMP_MPO_rsC.getString("quality")),
                                        OMP_MPO_chordNotes,
                                        OMP_MPO_rsC.getDouble("start_seconds"),
                                        OMP_MPO_rsC.getDouble("end_seconds"),
                                        OMP_MPO_rsC.getDouble("confidence")
                                );
                                OMP_MPO_chord.OMP_MPO_setId(OMP_MPO_rsC.getString("id"));
                                OMP_MPO_chords.add(OMP_MPO_chord);
                            }
                            OMP_MPO_ar.OMP_MPO_setChords(OMP_MPO_chords);
                        }
                    }
                    OMP_MPO_project.OMP_MPO_setAnalysisResult(OMP_MPO_ar);
                }
            }
        }

        try (PreparedStatement OMP_MPO_psT = OMP_MPO_conn.prepareStatement("SELECT * FROM tracks WHERE project_id = ?")) {
            OMP_MPO_psT.setString(1, OMP_MPO_project.OMP_MPO_getId());
            try (ResultSet OMP_MPO_rsT = OMP_MPO_psT.executeQuery()) {
                List<OMP_MPO_InstrumentTrack> OMP_MPO_tracks = new ArrayList<>();
                while (OMP_MPO_rsT.next()) {
                    OMP_MPO_InstrumentTrack OMP_MPO_t = new OMP_MPO_InstrumentTrack();
                    OMP_MPO_t.OMP_MPO_setId(OMP_MPO_rsT.getString("id"));
                    OMP_MPO_t.OMP_MPO_setName(OMP_MPO_rsT.getString("name"));
                    OMP_MPO_t.OMP_MPO_setStemType(OMP_MPO_InstrumentTrack.OMP_MPO_StemType.valueOf(OMP_MPO_rsT.getString("stem_type")));
                    OMP_MPO_t.OMP_MPO_setAudioFilePath(OMP_MPO_rsT.getString("audio_file_path"));
                    OMP_MPO_t.OMP_MPO_setMuted(OMP_MPO_rsT.getInt("muted") == 1);
                    OMP_MPO_t.OMP_MPO_setSolo(OMP_MPO_rsT.getInt("solo") == 1);
                    OMP_MPO_t.OMP_MPO_setVolume(OMP_MPO_rsT.getDouble("volume"));
                    OMP_MPO_tracks.add(OMP_MPO_t);
                }
                OMP_MPO_project.OMP_MPO_setTracks(OMP_MPO_tracks);
            }
        }
    }
}
