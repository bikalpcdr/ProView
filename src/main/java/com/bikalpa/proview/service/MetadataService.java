package com.bikalpa.proview.service;

import com.bikalpa.proview.model.ImageFileInfo;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import javafx.concurrent.Task;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class MetadataService {

    public void loadMetadataAsync(ImageFileInfo imageInfo, MetadataCallback callback) {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                try {
                    Metadata metadata = ImageMetadataReader.readMetadata(imageInfo.getFile());

                    // try to get image dimentions from metadata first
                    ExifIFD0Directory exifDir = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
                    if (exifDir != null) {
                        Integer width = exifDir.getInteger(ExifIFD0Directory.TAG_IMAGE_WIDTH);
                        Integer height = exifDir.getInteger(ExifIFD0Directory.TAG_IMAGE_HEIGHT);
                        if (width != null && height != null) {
                            imageInfo.setWidth(width);
                            imageInfo.setHeight(height);
                        }
                    }
                    callback.onMetadataLoaded(imageInfo);
                } catch (Exception e) {
                    callback.onMetadataFailed(e);
                }
                return null;
            }
        };

        new Thread(task).start();
    }

    public interface MetadataCallback {
        void onMetadataLoaded(ImageFileInfo imageInfo);

        void onMetadataFailed(Exception e);
    }
}
