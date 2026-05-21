package com.bikalpa.proview.ui.components;

import javafx.geometry.Bounds;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ZoomableImageView extends ScrollPane {
    private final ImageView imageView;
    private final StackPane contentPane;
    private double zoomFactor = 1.0;
    private double rotationalAngle = 0;

    public ZoomableImageView() {
        imageView = new ImageView();
        contentPane = new StackPane(imageView);
        setContent(contentPane);

        setPannable(true);
        setFitToHeight(true);
        setFitToWidth(true);

        /*zoom with mouse wheel*/
        setOnScroll(event -> {
            if (event.isControlDown()) {
                double delta = event.getDeltaY() > 0 ? 1.1 : 0.9;
                zoom(delta, event.getX(), event.getY());
                event.consume();
            }
        });
    }

    public void setImage(Image image) {
        imageView.setImage(image);
    }

    public void zoom(double factor, double mouseX, double mouseY) {
        double oldZoom = zoomFactor;
        zoomFactor *= factor;
        zoomFactor = Math.max(0.1, Math.min(zoomFactor, 10.0));

        // adjusting viewport position to zoom around mouse
        Bounds viewportBounds = getViewportBounds();
        double hbarValue = getHvalue();
        double vbarValue = getVvalue();

        double factorRatio = zoomFactor / oldZoom;
        double mouseXRelative = (mouseX + hbarValue * viewportBounds.getWidth()) / (contentPane.getBoundsInLocal().getWidth());
        double mouseYRelative = (mouseY + vbarValue * viewportBounds.getHeight()) / (contentPane.getBoundsInLocal().getHeight());

        imageView.setScaleX(zoomFactor);
        imageView.setScaleY(zoomFactor);

        // updating scroll position
        setHvalue(mouseXRelative - (mouseX / viewportBounds.getWidth())
                * (viewportBounds.getWidth() / (contentPane.getBoundsInLocal().getWidth() * zoomFactor / oldZoom)));
        setVvalue(mouseYRelative - (mouseY / viewportBounds.getHeight()) * (viewportBounds.getHeight() /
                (contentPane.getBoundsInLocal().getHeight() * zoomFactor / oldZoom)));
    }

    public void zoomIn() {
        zoom(1.2, getWidth() / 2, getHeight() / 2);
    }

    public void zoomOut() {
        zoom(0.8, getWidth() / 2, getHeight() / 2);
    }

    public void resetZoom() {
        zoomFactor = 1.0;
        imageView.setScaleX(1.0);
        imageView.setScaleY(1.0);
        setHvalue(0.5);
        setVvalue(0.5);
    }

    public void fitToScreen() {
        if (imageView.getImage() == null) return;

        double viewportWidth = getViewportBounds().getWidth();
        double viewportHeight = getViewportBounds().getHeight();
        double imageWidth = imageView.getImage().getWidth();
        double imageHeight = imageView.getImage().getHeight();

        double scaleX = viewportWidth / imageWidth;
        double scaleY = viewportHeight / imageHeight;

        double fitScale = Math.min(scaleX, scaleY);

        zoomFactor = fitScale;
        imageView.setScaleX(fitScale);
        imageView.setScaleY(fitScale);

        setHvalue(0.5);
        setVvalue(0.5);
    }

    public void rotateLeft() {
        rotationalAngle -= 90;
        imageView.setRotate(rotationalAngle);
        fitToScreen();
    }

    public void rotateRight() {
        rotationalAngle += 90;
        imageView.setRotate(rotationalAngle);
        fitToScreen();
    }

    public void resetRotation(){
        rotationalAngle = 0;
        imageView.setRotate(rotationalAngle);
        fitToScreen();
    }
}
