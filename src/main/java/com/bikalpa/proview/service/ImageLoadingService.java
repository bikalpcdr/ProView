package com.bikalpa.proview.service;

import com.bikalpa.proview.model.ImageFileInfo;
import com.bikalpa.proview.utils.ImageFileFilter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ImageLoadingService {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ObservableList<ImageFileInfo> currentImages = FXCollections.observableArrayList();
    private File currentFolder;

    public ObservableList<ImageFileInfo> loadFolder(File folder) {
        currentFolder = folder;
        File[] imageFiles = folder.listFiles(new ImageFileFilter());
        if (imageFiles == null) return FXCollections.observableArrayList();

        ObservableList<ImageFileInfo> images = FXCollections.observableArrayList();
        for (File file : imageFiles) {
            images.add(new ImageFileInfo(file));
        }

        // sort by filename
        images.sort(Comparator.comparing(ImageFileInfo::getName));
        currentImages.setAll(images);
        return currentImages;
    }

    public ObservableList<ImageFileInfo> getCurrentImages() {
        return currentImages;
    }

    public File getCurrentFolder() {
        return currentFolder;
    }

    public void addImage(File file) {
        if (ImageFileFilter.isImageFile(file)) {
            ImageFileInfo newImage = new ImageFileInfo(file);
            if (!currentImages.contains(newImage)) {
                currentImages.add(newImage);
                currentImages.sort(Comparator.comparing(ImageFileInfo::getName));
            }
        }
    }

    public void removeImage(File file) {
        currentImages.removeIf(info-> info.getFile().equals(file));
    }

    public void shutdown() {
        executor.shutdown();
    }
}
