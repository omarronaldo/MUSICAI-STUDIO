package com.musicai.studio.controller;

import com.musicai.studio.application.OMP_MPO_StudioContext;
import javafx.scene.control.Alert;

abstract class OMP_MPO_ContextAwareController {

    protected OMP_MPO_StudioContext OMP_MPO_context;

    public void OMP_MPO_setContext(OMP_MPO_StudioContext OMP_MPO_context) {
        this.OMP_MPO_context = OMP_MPO_context;
    }

    public void OMP_MPO_onViewHidden() {
    }

    protected void OMP_MPO_showMessage(Alert.AlertType OMP_MPO_type, String OMP_MPO_title, String OMP_MPO_message) {
        Alert OMP_MPO_alert = new Alert(OMP_MPO_type);
        OMP_MPO_alert.setTitle(OMP_MPO_title);
        OMP_MPO_alert.setHeaderText(null);
        OMP_MPO_alert.setContentText(OMP_MPO_message);
        OMP_MPO_alert.showAndWait();
    }
}
