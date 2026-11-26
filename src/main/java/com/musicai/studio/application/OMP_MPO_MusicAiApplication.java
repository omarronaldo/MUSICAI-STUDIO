package com.musicai.studio.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public class OMP_MPO_MusicAiApplication extends Application {

    private static final Logger OMP_MPO_log = LoggerFactory.getLogger(OMP_MPO_MusicAiApplication.class);
    private OMP_MPO_StudioContext OMP_MPO_context;

    public static void OMP_MPO_launchApp(String[] OMP_MPO_args) {
        launch(OMP_MPO_args);
    }

    @Override
    public void start(Stage OMP_MPO_primaryStage) throws IOException {
        OMP_MPO_log.info("Iniciando MUSICAI STUDIO...");
        OMP_MPO_context = new OMP_MPO_StudioContext();
        URL OMP_MPO_fxmlUrl = Objects.requireNonNull(
                getClass().getResource("/fxml/MainView.fxml"),
                "No se encontró /fxml/MainView.fxml"
        );
        FXMLLoader OMP_MPO_loader = new FXMLLoader(OMP_MPO_fxmlUrl);
        Parent OMP_MPO_root = OMP_MPO_loader.load();
        ((com.musicai.studio.controller.OMP_MPO_MainController) OMP_MPO_loader.getController()).OMP_MPO_setContext(OMP_MPO_context);

        Scene OMP_MPO_scene = new Scene(OMP_MPO_root, 1440, 900);
        String OMP_MPO_themeCss = Objects.requireNonNull(
                getClass().getResource("/css/theme.css"),
                "No se encontró /css/theme.css"
        ).toExternalForm();
        String OMP_MPO_componentsCss = Objects.requireNonNull(
                getClass().getResource("/css/components.css"),
                "No se encontró /css/components.css"
        ).toExternalForm();
        OMP_MPO_scene.getStylesheets().addAll(OMP_MPO_themeCss, OMP_MPO_componentsCss);

        OMP_MPO_primaryStage.setTitle("MUSICAI STUDIO — Análisis y Transcripción Musical Offline");
        for (int OMP_MPO_size : new int[]{16, 24, 32, 48, 64, 128, 256}) {
            URL OMP_MPO_icon = getClass().getResource("/icons/musicai-" + OMP_MPO_size + ".png");
            if (OMP_MPO_icon != null) {
                OMP_MPO_primaryStage.getIcons().add(new javafx.scene.image.Image(OMP_MPO_icon.toExternalForm()));
            }
        }
        OMP_MPO_primaryStage.setMinWidth(1180);
        OMP_MPO_primaryStage.setMinHeight(740);
        OMP_MPO_primaryStage.setScene(OMP_MPO_scene);
        ((com.musicai.studio.controller.OMP_MPO_MainController) OMP_MPO_loader.getController()).OMP_MPO_configureWindowControls(OMP_MPO_scene);
        OMP_MPO_primaryStage.show();
        OMP_MPO_log.info("Ventana principal de MUSICAI STUDIO abierta.");
    }

    @Override
    public void stop() {
        if (OMP_MPO_context != null) {
            OMP_MPO_context.close();
        }
    }
}
