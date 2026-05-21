package com.bikalpa.proview.service;


import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class SlideshowService {
    private Timeline timeline;
    private SlideShowListener listener;
    private boolean running = false;

    public interface SlideShowListener {
        void onNextImage();
    }

    public void start(SlideShowListener listener, int delaySeconds) {
        if (running) stop();

        this.listener = listener;
        timeline = new Timeline(
                new KeyFrame(Duration.seconds(delaySeconds), event -> listener.onNextImage())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
        running = true;
    }

    public void stop() {
        if (timeline != null) timeline.stop();
        running = false;
    }

    public boolean isRunning() {
        return running;
    }
}
