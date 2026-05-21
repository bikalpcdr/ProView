package com.bikalpa.proview.utils;

import java.io.File;
import java.io.FileFilter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ImageFileFilter implements FileFilter {

    private static final Set<String> EXTENSIONS = new HashSet<>(
            Arrays.asList(Constants.SUPPORTED_EXTENSIONS)
    );

    @Override
    public boolean accept(File file) {
        return isImageFile(file);
    }

    public static boolean isImageFile(File file) {
        if (file == null || !file.exists() || file.isDirectory()) {
            return false;
        }
        return hasValidExtension(file.getName());
    }

    private static boolean hasValidExtension(String fileName) {
        String name = fileName.toLowerCase();
        int lastDot = name.lastIndexOf('.');
        if (lastDot == -1) return false;

        String ext = name.substring(lastDot + 1);
        return EXTENSIONS.contains(ext);
    }
}
