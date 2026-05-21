package com.bikalpa.proview.utils;

import javafx.scene.paint.Color;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class Constants {
    // support images formats
    public static final String[] SUPPORTED_EXTENSIONS = {
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    };

    // thumbnail settings
    public static final int THUMBNAIL_WIDTH = 120;
    public static final int THUMBNAIL_HEIGHT = 90;
    public static final int THUMBNAIL_CACHE_SIZE = 200;

    // slideshow settings
    public static final int SLIDESHOW_DELAY_SECONDS = 3;

    // recent folders limit
    public static final int MAX_RECENT_FOLDERS = 10;

    // UI colors (dark theme)
    public static final Color BG_COLOR = Color.rgb(30, 30, 35);
    public static final Color SIDEBAR_COLOR = Color.rgb(35, 35, 40);
    public static final Color ACCENT_COLOR = Color.rgb(66, 133, 244);
    public static final Color TEXT_COLOR = Color.rgb(220, 220, 220);
    public static final Color HOVER_COLOR = Color.rgb(50, 50, 55);


}
