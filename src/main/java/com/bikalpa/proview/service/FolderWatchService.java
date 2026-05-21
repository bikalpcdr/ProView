package com.bikalpa.proview.service;

import javafx.application.Platform;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static java.nio.file.StandardWatchEventKinds.*;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class FolderWatchService {

    private WatchService watchService;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Map<WatchKey, Path> keys = new HashMap<>();
    private FolderChangeListener listener;
    private boolean watching = false;

    public interface FolderChangeListener {
        void onFileAdded(File file);

        void onFileDeleted(File file);
    }

    public void startWatching(File file, FolderChangeListener listener) throws IOException {
        if (watching) stopWatching();

        this.listener = listener;
        watchService = FileSystems.getDefault().newWatchService();
        Path path = file.toPath();

        WatchKey key = path.register(watchService, ENTRY_CREATE, ENTRY_DELETE);

        keys.put(key, path);
        watching = true;

        executor.submit(() -> {
            while (watching) {
                try {
                    WatchKey watchKey = watchService.take();
                    Path dir = keys.get(watchKey);
                    if (dir == null) continue;
                    for (WatchEvent<?> event : watchKey.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();

                        if (kind == OVERFLOW) continue;

                        Path fileName = (Path) event.context();
                        File changedFile = dir.resolve(fileName).toFile();

                        Platform.runLater(() -> {
                            if (kind == ENTRY_CREATE) {
                                listener.onFileAdded(changedFile);
                            } else if (kind == ENTRY_DELETE) {
                                listener.onFileDeleted(changedFile);
                            }
                        });
                    }

                    if (!watchKey.reset()) {
                        keys.remove(watchKey);
                        if (keys.isEmpty()) break;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    public void stopWatching() {
        watching = false;
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        executor.shutdown();
    }
}
