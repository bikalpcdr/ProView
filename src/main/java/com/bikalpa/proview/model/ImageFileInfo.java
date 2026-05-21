package com.bikalpa.proview.model;

import java.io.File;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ImageFileInfo {
    private final File file;
    private String name;
    private int width;
    private int height;
    private long fileSize;
    private LocalDateTime lastModified;
    private boolean isValidImage;

    public ImageFileInfo(File file) {
        this.file = file;
        this.name = file.getName();
        this.fileSize = file.length();
        this.lastModified = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(file.lastModified()),
                ZoneId.systemDefault()
        );
        this.isValidImage = false;
        this.width = 0;
        this.height = 0;
    }

    // getter and setters
    public File getFile() {
        return file;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public long getFileSize() {
        return fileSize;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public boolean isValidImage() {
        return isValidImage;
    }

    public void setValidImage(boolean isValidImage) {
        this.isValidImage = isValidImage;
    }

    public String getFileSizeFormatted() {
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024));
    }

    public String getResolution() {
        if (width > 0 && height > 0) {
            return width + "x" + height;
        }
        return "Unknown";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ImageFileInfo that = (ImageFileInfo) obj;
        return file.equals(that.file);
    }

    @Override
    public int hashCode() {
        return file.hashCode();
    }
}
