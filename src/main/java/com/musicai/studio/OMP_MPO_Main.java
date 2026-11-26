package com.musicai.studio;

import com.musicai.studio.application.OMP_MPO_MusicAiApplication;
import com.musicai.studio.util.OMP_MPO_AppPaths;

import java.nio.file.Files;
import java.nio.file.Path;

public final class OMP_MPO_Main {

    private OMP_MPO_Main() {
    }

    public static void main(String[] OMP_MPO_args) {
        System.setProperty("musicai.logdir", OMP_MPO_AppPaths.OMP_MPO_logsDir().toString());
        OMP_MPO_AppPaths.OMP_MPO_migrateLegacyData();
        OMP_MPO_preloadVisualCppRuntime();
        if (OMP_MPO_args.length > 0 && "--selftest".equalsIgnoreCase(OMP_MPO_args[0])) {
            System.exit(com.musicai.studio.application.OMP_MPO_SelfTest.OMP_MPO_run());
        }
        OMP_MPO_MusicAiApplication.OMP_MPO_launchApp(OMP_MPO_args);
    }

    private static void OMP_MPO_preloadVisualCppRuntime() {
        Path OMP_MPO_bin = Path.of(System.getProperty("java.home"), "bin");
        for (String OMP_MPO_dll : new String[]{"vcruntime140.dll", "vcruntime140_1.dll", "msvcp140.dll"}) {
            Path OMP_MPO_file = OMP_MPO_bin.resolve(OMP_MPO_dll);
            if (Files.isRegularFile(OMP_MPO_file)) {
                try {
                    System.load(OMP_MPO_file.toAbsolutePath().toString());
                } catch (Throwable OMP_MPO_ignored) {
                }
            }
        }
    }
}
