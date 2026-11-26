package com.musicai.studio.database;

import com.musicai.studio.exception.OMP_MPO_PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class OMP_MPO_DatabaseManager {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_DatabaseManager.class);
    private final Path OMP_MPO_dbPath;
    private final String OMP_MPO_jdbcUrl;

    public OMP_MPO_DatabaseManager() {
        this(com.musicai.studio.util.OMP_MPO_AppPaths.OMP_MPO_databaseFile());
    }

    public OMP_MPO_DatabaseManager(Path OMP_MPO_dbPath) {
        this.OMP_MPO_dbPath = OMP_MPO_dbPath;
        this.OMP_MPO_jdbcUrl = "jdbc:sqlite:" + OMP_MPO_dbPath.toAbsolutePath();
        OMP_MPO_initializeSchema();
    }

    public Connection OMP_MPO_getConnection() throws SQLException {
        Connection OMP_MPO_conn = DriverManager.getConnection(OMP_MPO_jdbcUrl);
        try (Statement OMP_MPO_st = OMP_MPO_conn.createStatement()) {
            OMP_MPO_st.execute("PRAGMA foreign_keys = ON;");
        }
        return OMP_MPO_conn;
    }

    public Path OMP_MPO_getDbPath() {
        return OMP_MPO_dbPath;
    }

    public void OMP_MPO_backupTo(Path OMP_MPO_backupFile) {
        try {
            Files.createDirectories(OMP_MPO_backupFile.toAbsolutePath().getParent());
            Files.deleteIfExists(OMP_MPO_backupFile);
            try (Connection OMP_MPO_conn = OMP_MPO_getConnection();
                 Statement OMP_MPO_st = OMP_MPO_conn.createStatement()) {
                String OMP_MPO_escaped = OMP_MPO_backupFile.toAbsolutePath().toString().replace("'", "''");
                OMP_MPO_st.execute("VACUUM INTO '" + OMP_MPO_escaped + "';");
            }
            OMP_MPO_log.info("Copia de seguridad SQLite creada en {}", OMP_MPO_backupFile);
        } catch (SQLException | IOException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error creando copia de seguridad SQLite: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }

    private void OMP_MPO_initializeSchema() {
        try {
            if (OMP_MPO_dbPath.getParent() != null) {
                Files.createDirectories(OMP_MPO_dbPath.getParent());
            }
            try (Connection OMP_MPO_conn = OMP_MPO_getConnection();
                 Statement OMP_MPO_st = OMP_MPO_conn.createStatement()) {
                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS projects (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            description TEXT,
                            audio_file_path TEXT,
                            custom_bpm REAL,
                            custom_key_tonic TEXT,
                            custom_key_mode TEXT,
                            notes_edited INTEGER DEFAULT 0,
                            created_at TEXT NOT NULL,
                            updated_at TEXT NOT NULL
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS audio_files (
                            id TEXT PRIMARY KEY,
                            project_id TEXT NOT NULL,
                            file_path TEXT NOT NULL,
                            file_name TEXT NOT NULL,
                            format TEXT,
                            duration_seconds REAL,
                            sample_rate INTEGER,
                            channels INTEGER,
                            bit_depth INTEGER,
                            file_size_bytes INTEGER,
                            sha256 TEXT,
                            FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS analysis_sessions (
                            id TEXT PRIMARY KEY,
                            project_id TEXT NOT NULL,
                            engine_used TEXT,
                            bpm REAL,
                            bpm_confidence REAL,
                            key_tonic TEXT,
                            key_mode TEXT,
                            key_confidence REAL,
                            time_sig_num INTEGER DEFAULT 4,
                            time_sig_den INTEGER DEFAULT 4,
                            created_at TEXT NOT NULL,
                            FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS musical_notes (
                            id TEXT PRIMARY KEY,
                            session_id TEXT NOT NULL,
                            track_id TEXT,
                            note_name TEXT NOT NULL,
                            octave INTEGER NOT NULL,
                            midi_number INTEGER NOT NULL,
                            frequency_hz REAL NOT NULL,
                            start_seconds REAL NOT NULL,
                            end_seconds REAL NOT NULL,
                            intensity REAL NOT NULL,
                            confidence REAL NOT NULL,
                            quantized_duration TEXT,
                            FOREIGN KEY (session_id) REFERENCES analysis_sessions(id) ON DELETE CASCADE
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS chords (
                            id TEXT PRIMARY KEY,
                            session_id TEXT NOT NULL,
                            root TEXT NOT NULL,
                            quality TEXT NOT NULL,
                            notes_json TEXT NOT NULL,
                            start_seconds REAL NOT NULL,
                            end_seconds REAL NOT NULL,
                            confidence REAL NOT NULL,
                            FOREIGN KEY (session_id) REFERENCES analysis_sessions(id) ON DELETE CASCADE
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS instruments (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            category TEXT NOT NULL,
                            tuning_json TEXT,
                            string_count INTEGER DEFAULT 0
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS tracks (
                            id TEXT PRIMARY KEY,
                            project_id TEXT NOT NULL,
                            name TEXT NOT NULL,
                            stem_type TEXT NOT NULL,
                            audio_file_path TEXT,
                            muted INTEGER DEFAULT 0,
                            solo INTEGER DEFAULT 0,
                            volume REAL DEFAULT 1.0,
                            FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS model_registry (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            task_type TEXT NOT NULL,
                            relative_path TEXT NOT NULL,
                            version TEXT,
                            license TEXT,
                            size_bytes INTEGER,
                            sha256 TEXT,
                            status TEXT NOT NULL,
                            last_verified_at TEXT NOT NULL
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS export_history (
                            id TEXT PRIMARY KEY,
                            project_id TEXT,
                            export_format TEXT NOT NULL,
                            output_path TEXT NOT NULL,
                            created_at TEXT NOT NULL
                        );
                        """);

                OMP_MPO_st.execute("""
                        CREATE TABLE IF NOT EXISTS application_settings (
                            setting_key TEXT PRIMARY KEY,
                            setting_value TEXT NOT NULL,
                            updated_at TEXT NOT NULL
                        );
                        """);

                OMP_MPO_st.execute("""
                        INSERT OR IGNORE INTO instruments (id, name, category, tuning_json, string_count) VALUES
                        ('piano', 'Piano de Concierto (88 teclas)', 'KEYBOARD', '[]', 0),
                        ('guitar-std', 'Guitarra Estándar', 'FRETTED', '["E2","A2","D3","G3","B3","E4"]', 6),
                        ('bass-std', 'Bajo Eléctrico 4 Cuerdas', 'FRETTED', '["E1","A1","D2","G2"]', 4),
                        ('violin-std', 'Violín Estándar', 'BOWED', '["G3","D4","A4","E5"]', 4);
                        """);
            }
        } catch (SQLException | IOException OMP_MPO_e) {
            throw new OMP_MPO_PersistenceException("Error inicializando base de datos SQLite: " + OMP_MPO_e.getMessage(), OMP_MPO_e);
        }
    }
}
