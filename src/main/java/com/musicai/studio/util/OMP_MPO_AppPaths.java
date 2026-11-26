package com.musicai.studio.util;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class OMP_MPO_AppPaths {

    public static final String OMP_MPO_APP_NAME = "MUSICAI STUDIO";
    private static final String OMP_MPO_MARKER = "models/basic-pitch/nmp.onnx";

    private static volatile Path OMP_MPO_resourceRoot;
    private static volatile Path OMP_MPO_dataRoot;

    private OMP_MPO_AppPaths() {
    }

    public static boolean OMP_MPO_isInstalled() {
        return System.getProperty("jpackage.app-path") != null;
    }

    public static Path OMP_MPO_resourceRoot() {
        Path OMP_MPO_cached = OMP_MPO_resourceRoot;
        if (OMP_MPO_cached == null) {
            synchronized (OMP_MPO_AppPaths.class) {
                if (OMP_MPO_resourceRoot == null) {
                    OMP_MPO_resourceRoot = OMP_MPO_detectResourceRoot();
                }
                OMP_MPO_cached = OMP_MPO_resourceRoot;
            }
        }
        return OMP_MPO_cached;
    }

    public static Path OMP_MPO_dataRoot() {
        Path OMP_MPO_cached = OMP_MPO_dataRoot;
        if (OMP_MPO_cached == null) {
            synchronized (OMP_MPO_AppPaths.class) {
                if (OMP_MPO_dataRoot == null) {
                    OMP_MPO_dataRoot = OMP_MPO_detectDataRoot();
                }
                OMP_MPO_cached = OMP_MPO_dataRoot;
            }
        }
        return OMP_MPO_cached;
    }

    public static Path OMP_MPO_resource(String OMP_MPO_relative) {
        return OMP_MPO_resourceRoot().resolve(OMP_MPO_relative);
    }

    public static Path OMP_MPO_databaseFile() {
        return OMP_MPO_dataRoot().resolve("database").resolve("musicai.db");
    }

    public static Path OMP_MPO_logsDir() {
        return OMP_MPO_dataRoot().resolve("logs");
    }

    public static Path OMP_MPO_cacheDir() {
        return OMP_MPO_dataRoot().resolve("cache");
    }

    public static Path OMP_MPO_exportsDir() {
        if (OMP_MPO_isInstalled()) {
            Path OMP_MPO_docs = Path.of(System.getProperty("user.home"), "Documents");
            if (Files.isDirectory(OMP_MPO_docs)) {
                return OMP_MPO_docs.resolve(OMP_MPO_APP_NAME).resolve("Exportaciones");
            }
        }
        return OMP_MPO_dataRoot().resolve("exports");
    }

    private static Path OMP_MPO_detectResourceRoot() {
        List<Path> OMP_MPO_candidates = new ArrayList<>();
        String OMP_MPO_override = System.getProperty("musicai.home");
        if (OMP_MPO_override != null && !OMP_MPO_override.isBlank()) {
            OMP_MPO_candidates.add(Path.of(OMP_MPO_override));
        }
        String OMP_MPO_launcher = System.getProperty("jpackage.app-path");
        if (OMP_MPO_launcher != null) {
            Path OMP_MPO_exeDir = Path.of(OMP_MPO_launcher).toAbsolutePath().getParent();
            OMP_MPO_candidates.add(OMP_MPO_exeDir.resolve("app"));
            OMP_MPO_candidates.add(OMP_MPO_exeDir);
        }
        Path OMP_MPO_codeLocation = OMP_MPO_codeSourceLocation();
        if (OMP_MPO_codeLocation != null) {
            Path OMP_MPO_p = OMP_MPO_codeLocation;
            for (int OMP_MPO_i = 0; OMP_MPO_i < 4 && OMP_MPO_p != null; OMP_MPO_i++) {
                OMP_MPO_candidates.add(OMP_MPO_p);
                OMP_MPO_p = OMP_MPO_p.getParent();
            }
        }
        OMP_MPO_candidates.add(Path.of("").toAbsolutePath());

        for (Path OMP_MPO_candidate : OMP_MPO_candidates) {
            if (Files.isRegularFile(OMP_MPO_candidate.resolve(OMP_MPO_MARKER))) {
                return OMP_MPO_candidate.toAbsolutePath().normalize();
            }
        }
        return OMP_MPO_candidates.get(0).toAbsolutePath().normalize();
    }

    private static Path OMP_MPO_detectDataRoot() {
        String OMP_MPO_override = System.getProperty("musicai.data");
        if (OMP_MPO_override != null && !OMP_MPO_override.isBlank()) {
            return Path.of(OMP_MPO_override).toAbsolutePath();
        }
        if (OMP_MPO_isInstalled()) {
            String OMP_MPO_appData = System.getenv("APPDATA");
            Path OMP_MPO_base = OMP_MPO_appData != null && !OMP_MPO_appData.isBlank()
                    ? Path.of(OMP_MPO_appData)
                    : Path.of(System.getProperty("user.home"), "AppData", "Roaming");
            return OMP_MPO_base.resolve(OMP_MPO_APP_NAME);
        }
        return OMP_MPO_resourceRoot().resolve("data");
    }

    private static Path OMP_MPO_legacyDataRoot() {
        String OMP_MPO_localAppData = System.getenv("LOCALAPPDATA");
        Path OMP_MPO_base = OMP_MPO_localAppData != null && !OMP_MPO_localAppData.isBlank()
                ? Path.of(OMP_MPO_localAppData)
                : Path.of(System.getProperty("user.home"), "AppData", "Local");
        return OMP_MPO_base.resolve(OMP_MPO_APP_NAME);
    }

    public static void OMP_MPO_migrateLegacyData() {
        if (!OMP_MPO_isInstalled() || System.getProperty("musicai.data") != null) return;
        Path OMP_MPO_legacyDatabase = OMP_MPO_legacyDataRoot().resolve("database").resolve("musicai.db");
        Path OMP_MPO_database = OMP_MPO_databaseFile();
        if (Files.isRegularFile(OMP_MPO_database) || !Files.isRegularFile(OMP_MPO_legacyDatabase)) return;
        try {
            Files.createDirectories(OMP_MPO_database.getParent());
            Files.copy(OMP_MPO_legacyDatabase, OMP_MPO_database);
        } catch (java.io.IOException | RuntimeException OMP_MPO_ignored) {
        }
    }

    private static Path OMP_MPO_codeSourceLocation() {
        try {
            var OMP_MPO_source = OMP_MPO_AppPaths.class.getProtectionDomain().getCodeSource();
            if (OMP_MPO_source == null || OMP_MPO_source.getLocation() == null) {
                return null;
            }
            Path OMP_MPO_location = Path.of(OMP_MPO_source.getLocation().toURI()).toAbsolutePath();
            return Files.isRegularFile(OMP_MPO_location) ? OMP_MPO_location.getParent() : OMP_MPO_location;
        } catch (URISyntaxException | RuntimeException OMP_MPO_e) {
            return null;
        }
    }
}
