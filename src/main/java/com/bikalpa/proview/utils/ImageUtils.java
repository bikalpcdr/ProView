package com.bikalpa.proview.utils;


import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ImageUtils {

    public static Image loadImage(
            File file, double width, double height, boolean preserveRatio, boolean smooth) {
        return new Image(file.toURI().toString(), width, height, preserveRatio, smooth);
    }

    public static BufferedImage loadBufferedImage(File file) throws IOException {
        return ImageIO.read(file);
    }

    public static Image createThumbnail(File file, int thumbWidth, int thumbHeight) {
        try {
            BufferedImage original = ImageIO.read(file);
            if (original == null) return null;
            BufferedImage thumbnail = new BufferedImage(thumbWidth, thumbHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = thumbnail.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(original, 0, 0, thumbWidth, thumbHeight, null);
            g2d.dispose();

            return SwingFXUtils.toFXImage(thumbnail, null);
        } catch (IOException e) {
            return null;
        }
    }

    public static Image getPlaceholderImage() {
        return new Image(ImageUtils.class.getResourceAsStream("/images/placeholder.png"),
                100, 100, true, true);
    }
}
