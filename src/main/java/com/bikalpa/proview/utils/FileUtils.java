package com.bikalpa.proview.utils;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.prefs.Preferences;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class FileUtils {
    private static final Preferences prefs = Preferences.userNodeForPackage(FileUtils.class);
    private static final String RECENT_FOLDERS_KEY = "recent_folders";

    public static void openInExplorer(File file) {
        if (!Desktop.isDesktopSupported()) return;
        try {
            if (file.isDirectory()) {
                Desktop.getDesktop().open(file);
            } else {
                Desktop.getDesktop().open(file.getParentFile());
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void addToRecentFolders(String folderPath) {
        String recent = prefs.get(RECENT_FOLDERS_KEY, "");
        String[] folders = recent.split(";");
        StringBuilder newRecent = new StringBuilder(folderPath);

        for (String f : folders) {
            if (!f.isEmpty() && !f.equals(folderPath)) {
                newRecent.append(";").append(f);
            }
        }

        String[] all = newRecent.toString().split(";");
        if (all.length > Constants.MAX_RECENT_FOLDERS) {
            StringBuilder limited = new StringBuilder();
            for (int i = 0; i < Constants.MAX_RECENT_FOLDERS; i++) {
                if (i > 0) limited.append(";");
            }
            newRecent = limited;
        }
        prefs.put(RECENT_FOLDERS_KEY, newRecent.toString());
    }

    public static String[] getRecentFolders() {
        String recent = prefs.get(RECENT_FOLDERS_KEY, "");
        if (recent.isEmpty()) return new String[0];
        return recent.split(";");
    }

    public static boolean deleteFile(File file) {
        return file.delete();
    }

    public static boolean renameFile(File file, String newName) {
        return file.renameTo(new File(newName));
    }
}
