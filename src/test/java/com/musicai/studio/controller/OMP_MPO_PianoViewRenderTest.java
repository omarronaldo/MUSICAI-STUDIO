package com.musicai.studio.controller;

import com.musicai.studio.application.OMP_MPO_StudioContext;
import com.musicai.studio.audio.OMP_MPO_AudioMetadata;
import com.musicai.studio.model.OMP_MPO_AnalysisResult;
import com.musicai.studio.model.OMP_MPO_MusicalNote;
import com.musicai.studio.model.OMP_MPO_Project;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OMP_MPO_PianoViewRenderTest {

    private static OMP_MPO_StudioContext OMP_MPO_context;

    @BeforeAll
    static void OMP_MPO_startJavaFx() throws InterruptedException {
        CountDownLatch OMP_MPO_started = new CountDownLatch(1);
        try {
            Platform.startup(OMP_MPO_started::countDown);
        } catch (IllegalStateException OMP_MPO_alreadyStarted) {
            OMP_MPO_started.countDown();
        }
        assertTrue(OMP_MPO_started.await(10, TimeUnit.SECONDS), "JavaFX no inició");
        Platform.setImplicitExit(false);
        System.setProperty("musicai.data", java.nio.file.Path.of("target", "test-data").toAbsolutePath().toString());
        OMP_MPO_context = new OMP_MPO_StudioContext();
        OMP_MPO_Project OMP_MPO_project = new OMP_MPO_Project("Prueba piano", null);
        OMP_MPO_AnalysisResult OMP_MPO_result = new OMP_MPO_AnalysisResult();
        OMP_MPO_AudioMetadata OMP_MPO_metadata = new OMP_MPO_AudioMetadata();
        OMP_MPO_metadata.OMP_MPO_setDurationSeconds(240.0);
        OMP_MPO_metadata.OMP_MPO_setFilePath("prueba-piano.wav");
        OMP_MPO_metadata.OMP_MPO_setFileName("prueba-piano.wav");
        OMP_MPO_metadata.OMP_MPO_setFormat("WAV");
        OMP_MPO_result.OMP_MPO_setAudioMetadata(OMP_MPO_metadata);
        List<OMP_MPO_MusicalNote> OMP_MPO_notes = new ArrayList<>();
        int[] OMP_MPO_melody = {60, 62, 64, 65, 67, 65, 64, 62};
        for (int OMP_MPO_i = 0; OMP_MPO_i < 480; OMP_MPO_i++) {
            double OMP_MPO_start = OMP_MPO_i * 0.5;
            OMP_MPO_notes.add(new OMP_MPO_MusicalNote(OMP_MPO_melody[OMP_MPO_i % OMP_MPO_melody.length], OMP_MPO_start, OMP_MPO_start + 0.45, 0.8, 0.9, "main"));
        }
        OMP_MPO_result.OMP_MPO_setNotes(OMP_MPO_notes);
        OMP_MPO_project.OMP_MPO_setAnalysisResult(OMP_MPO_result);
        OMP_MPO_context.OMP_MPO_setCurrentProject(OMP_MPO_project);
    }

    @AfterAll
    static void OMP_MPO_stopJavaFx() {
        if (OMP_MPO_context.OMP_MPO_getCurrentProject() != null) {
            OMP_MPO_context.OMP_MPO_getProjectRepository().OMP_MPO_deleteById(OMP_MPO_context.OMP_MPO_getCurrentProject().OMP_MPO_getId());
        }
        OMP_MPO_context.close();
    }

    @Test
    void OMP_MPO_pianoRollShowsNotesOfLongSongInVisibleArea() throws InterruptedException {
        CountDownLatch OMP_MPO_finished = new CountDownLatch(1);
        AtomicReference<Throwable> OMP_MPO_failure = new AtomicReference<>();
        AtomicReference<String> OMP_MPO_report = new AtomicReference<>("");
        Platform.runLater(() -> {
            try {
                FXMLLoader OMP_MPO_loader = new FXMLLoader(getClass().getResource("/fxml/PianoView.fxml"));
                Parent OMP_MPO_root = OMP_MPO_loader.load();
                Scene OMP_MPO_scene = new Scene(OMP_MPO_root, 1440, 900);
                OMP_MPO_root.applyCss();
                OMP_MPO_root.layout();
                ((OMP_MPO_PianoController) OMP_MPO_loader.getController()).OMP_MPO_setContext(OMP_MPO_context);
                OMP_MPO_root.applyCss();
                OMP_MPO_root.layout();
                ((OMP_MPO_PianoController) OMP_MPO_loader.getController()).OMP_MPO_setContext(OMP_MPO_context);
                OMP_MPO_root.layout();

                Canvas OMP_MPO_roll = (Canvas) OMP_MPO_root.lookup("#OMP_MPO_pianoRollCanvas");
                Node OMP_MPO_viewport = OMP_MPO_root.lookup("#OMP_MPO_pianoRollScrollPane");
                Canvas OMP_MPO_keyboard = (Canvas) OMP_MPO_root.lookup("#OMP_MPO_pianoKeyboardCanvas");
                assertTrue(OMP_MPO_roll.getWidth() <= 8192, "lienzo demasiado ancho: " + OMP_MPO_roll.getWidth() + " px");

                OMP_MPO_context.OMP_MPO_getAudioPlayer().OMP_MPO_seek(0.0);
                javax.imageio.ImageIO.write(javafx.embed.swing.SwingFXUtils.fromFXImage(OMP_MPO_root.snapshot(null, null), null),
                        "png", new java.io.File("target/piano-view.png"));
                int OMP_MPO_rollDark = OMP_MPO_countDark(OMP_MPO_viewport.snapshot(null, null));
                int OMP_MPO_keyboardWhite = OMP_MPO_countWhite(OMP_MPO_keyboard.snapshot(null, null));
                OMP_MPO_report.set("ancho del lienzo=" + OMP_MPO_roll.getWidth() + " px, píxeles de notas visibles=" + OMP_MPO_rollDark
                        + ", teclado=" + OMP_MPO_keyboard.getWidth() + " px");
                assertTrue(OMP_MPO_rollDark > 2000, "no se ven notas en el área visible del piano roll: " + OMP_MPO_report.get());
                assertTrue(OMP_MPO_keyboardWhite > 2000, "el teclado no se dibujó: " + OMP_MPO_report.get());
                assertTrue(OMP_MPO_scene.getWidth() > 0);

                Label OMP_MPO_pressedLabel = (Label) OMP_MPO_root.lookup("#OMP_MPO_lastPressedKeyLabel");
                double OMP_MPO_whiteWidth = OMP_MPO_keyboard.getWidth() / 52.0;
                OMP_MPO_press(OMP_MPO_keyboard, 23.5 * OMP_MPO_whiteWidth, OMP_MPO_keyboard.getHeight() - 10);
                assertTrue(OMP_MPO_pressedLabel.getText().contains("C4"), "tecla blanca: " + OMP_MPO_pressedLabel.getText());
                OMP_MPO_press(OMP_MPO_keyboard, 24.0 * OMP_MPO_whiteWidth, 15);
                assertTrue(OMP_MPO_pressedLabel.getText().contains("C#4"), "tecla negra: " + OMP_MPO_pressedLabel.getText());

                int OMP_MPO_before = OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().size();
                double OMP_MPO_zoom = ((javafx.scene.control.Slider) OMP_MPO_root.lookup("#OMP_MPO_zoomSlider")).getValue();
                double OMP_MPO_x = 46.0 + 1.0 * OMP_MPO_zoom;
                double OMP_MPO_y = (108 - 50) * 12.0 + 6;
                OMP_MPO_click(OMP_MPO_roll, OMP_MPO_x, OMP_MPO_y, 2);
                assertTrue(OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().size() == OMP_MPO_before + 1
                        && OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().stream().anyMatch(OMP_MPO_n -> OMP_MPO_n.OMP_MPO_getMidiNumber() == 50),
                        "doble clic en espacio vacío debe crear la nota D3");
                OMP_MPO_click(OMP_MPO_roll, OMP_MPO_x + 3, OMP_MPO_y, 2);
                assertTrue(OMP_MPO_context.OMP_MPO_getCurrentAnalysis().OMP_MPO_getNotes().size() == OMP_MPO_before,
                        "doble clic sobre la nota debe eliminarla");
            } catch (Throwable OMP_MPO_throwable) {
                OMP_MPO_failure.set(OMP_MPO_throwable);
            } finally {
                OMP_MPO_finished.countDown();
            }
        });
        assertTrue(OMP_MPO_finished.await(60, TimeUnit.SECONDS), "tiempo agotado");
        System.out.println("Piano: " + OMP_MPO_report.get());
        assertNull(OMP_MPO_failure.get(), () -> "Fallo del piano: " + OMP_MPO_failure.get());
    }

    private static void OMP_MPO_press(Canvas OMP_MPO_canvas, double OMP_MPO_x, double OMP_MPO_y) {
        javafx.geometry.Point2D OMP_MPO_p = OMP_MPO_canvas.localToScene(OMP_MPO_x, OMP_MPO_y);
        OMP_MPO_canvas.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, OMP_MPO_p.getX(), OMP_MPO_p.getY(), OMP_MPO_p.getX(), OMP_MPO_p.getY(), MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, false, false, true, null));
    }

    private static void OMP_MPO_click(Canvas OMP_MPO_canvas, double OMP_MPO_x, double OMP_MPO_y, int OMP_MPO_count) {
        javafx.geometry.Point2D OMP_MPO_p = OMP_MPO_canvas.localToScene(OMP_MPO_x, OMP_MPO_y);
        OMP_MPO_canvas.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, OMP_MPO_p.getX(), OMP_MPO_p.getY(), OMP_MPO_p.getX(), OMP_MPO_p.getY(), MouseButton.PRIMARY, OMP_MPO_count,
                false, false, false, false, false, false, false, false, false, true, null));
    }

    private static int OMP_MPO_countDark(WritableImage OMP_MPO_image) {
        PixelReader OMP_MPO_reader = OMP_MPO_image.getPixelReader();
        int OMP_MPO_dark = 0;
        for (int OMP_MPO_y = 0; OMP_MPO_y < OMP_MPO_image.getHeight(); OMP_MPO_y++) {
            for (int OMP_MPO_x = 0; OMP_MPO_x < OMP_MPO_image.getWidth(); OMP_MPO_x++) {
                Color OMP_MPO_c = OMP_MPO_reader.getColor(OMP_MPO_x, OMP_MPO_y);
                if (OMP_MPO_c.getBrightness() < 0.5) OMP_MPO_dark++;
            }
        }
        return OMP_MPO_dark;
    }

    private static int OMP_MPO_countWhite(WritableImage OMP_MPO_image) {
        PixelReader OMP_MPO_reader = OMP_MPO_image.getPixelReader();
        int OMP_MPO_white = 0;
        for (int OMP_MPO_y = 0; OMP_MPO_y < OMP_MPO_image.getHeight(); OMP_MPO_y++) {
            for (int OMP_MPO_x = 0; OMP_MPO_x < OMP_MPO_image.getWidth(); OMP_MPO_x++) {
                if (OMP_MPO_reader.getColor(OMP_MPO_x, OMP_MPO_y).getBrightness() > 0.95) OMP_MPO_white++;
            }
        }
        return OMP_MPO_white;
    }
}
