package com.bikalpa.proview.utils;

import com.bikalpa.proview.model.ImageFileInfo;
import javafx.scene.image.Image;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ThumbnailCache {
    private final Map<ImageFileInfo, Image> cache;

    public ThumbnailCache() {
        cache = new LinkedHashMap<>(Constants.THUMBNAIL_CACHE_SIZE, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<ImageFileInfo, Image> eldest) {
                return size() > Constants.THUMBNAIL_CACHE_SIZE;
            }
        };
    }

    public void put(ImageFileInfo key, Image thumbnail) {
        cache.put(key, thumbnail);
    }

    public Image get(ImageFileInfo key) {
        return cache.get(key);
    }

    public boolean contains(ImageFileInfo key) {
        return cache.containsKey(key);
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }
}
