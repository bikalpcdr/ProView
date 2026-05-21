package com.bikalpa.proview.service;

import com.bikalpa.proview.model.ImageFileInfo;
import com.bikalpa.proview.utils.Constants;
import com.bikalpa.proview.utils.ImageUtils;
import com.bikalpa.proview.utils.ThumbnailCache;
import javafx.application.Platform;
import javafx.scene.image.Image;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ThumbnailService {
    private final ThumbnailCache cache = new ThumbnailCache();
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public void loadThumbnail(ImageFileInfo imageInfo, ThumbnailCallback callback) {
        // check cache first
        Image cached = cache.get(imageInfo);
        if (cached != null) {
            callback.onThumbnailLoaded(cached);
        }

        executor.submit(() -> {
            Image thumbnail = ImageUtils.createThumbnail(
                    imageInfo.getFile(),
                    Constants.THUMBNAIL_WIDTH,
                    Constants.THUMBNAIL_HEIGHT
            );

            if (thumbnail != null) {
                cache.put(imageInfo, thumbnail);
                Platform.runLater(() -> callback.onThumbnailLoaded(thumbnail));
            } else {
                Platform.runLater(callback::onThumbnailLoadFailed);
            }
        });
    }

    public void clearCache() {
        cache.clear();
    }

    public void shutDown() {
        executor.shutdown();
    }

    public interface ThumbnailCallback {
        void onThumbnailLoaded(Image thumbnail);

        void onThumbnailLoadFailed();
    }
}
