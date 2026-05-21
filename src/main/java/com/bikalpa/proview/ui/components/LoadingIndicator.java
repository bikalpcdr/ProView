package com.bikalpa.proview.ui.components;

import javafx.animation.Animation;
import javafx.animation.RotateTransition;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class LoadingIndicator extends StackPane {
    private final ProgressIndicator indicator;
    private final RotateTransition rotation;

    public LoadingIndicator() {
        indicator = new ProgressIndicator();
        indicator.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        indicator.setMaxSize(40, 40);

        rotation = new RotateTransition(Duration.seconds(1), indicator);
        rotation.setByAngle(360);
        rotation.setCycleCount(Animation.INDEFINITE);

        getChildren().add(indicator);
        setVisible(false);
    }

    public void show() {
        setVisible(true);
    }

    public void hide() {
        setVisible(false);
        rotation.stop();
    }
}
