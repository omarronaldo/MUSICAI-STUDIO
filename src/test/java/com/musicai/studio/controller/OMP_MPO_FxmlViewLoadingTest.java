package com.musicai.studio.controller;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OMP_MPO_FxmlViewLoadingTest {

    @BeforeAll
    static void OMP_MPO_startJavaFx() throws InterruptedException {
        CountDownLatch OMP_MPO_started = new CountDownLatch(1);
        try {
            Platform.startup(OMP_MPO_started::countDown);
        } catch (IllegalStateException OMP_MPO_alreadyStarted) {
            OMP_MPO_started.countDown();
        }
        assertTrue(OMP_MPO_started.await(10, TimeUnit.SECONDS), "JavaFX toolkit did not start");
        Platform.setImplicitExit(false);
    }

    @AfterAll
    static void OMP_MPO_stopJavaFx() {
        Platform.setImplicitExit(false);
    }

    @Test
    void OMP_MPO_everyFxmlViewLoadsItsControllerAndActionHandlers() throws InterruptedException {
        CountDownLatch OMP_MPO_finished = new CountDownLatch(1);
        AtomicReference<Throwable> OMP_MPO_failure = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                for (String OMP_MPO_view : List.of(
                        "MainView.fxml",
                        "DashboardView.fxml",
                        "AnalysisView.fxml",
                        "PianoView.fxml",
                        "GuitarView.fxml",
                        "SheetView.fxml",
                        "SettingsView.fxml")) {
                    URL OMP_MPO_resource = getClass().getResource("/fxml/" + OMP_MPO_view);
                    assertNotNull(OMP_MPO_resource, "Missing FXML resource: " + OMP_MPO_view);
                    FXMLLoader OMP_MPO_loader = new FXMLLoader(OMP_MPO_resource);
                    Parent OMP_MPO_root = OMP_MPO_loader.load();
                    assertNotNull(OMP_MPO_root, "FXML root was not created: " + OMP_MPO_view);
                    assertNotNull(OMP_MPO_loader.getController(), "FXML controller was not created: " + OMP_MPO_view);
                }
            } catch (Throwable OMP_MPO_throwable) {
                OMP_MPO_failure.set(OMP_MPO_throwable);
            } finally {
                OMP_MPO_finished.countDown();
            }
        });

        assertTrue(OMP_MPO_finished.await(30, TimeUnit.SECONDS), "FXML loading timed out");
        assertNull(OMP_MPO_failure.get(), () -> "FXML failed to load: " + OMP_MPO_failure.get());
    }
}
