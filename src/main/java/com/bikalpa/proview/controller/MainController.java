package com.bikalpa.proview.controller;


import com.bikalpa.proview.model.ImageFileInfo;
import com.bikalpa.proview.service.*;
import com.bikalpa.proview.ui.components.MetadataPanel;
import com.bikalpa.proview.ui.components.ThumbnailListViewCell;
import com.bikalpa.proview.ui.components.ZoomableImageView;
import com.bikalpa.proview.utils.Constants;
import com.bikalpa.proview.utils.FileUtils;
import com.bikalpa.proview.utils.ImageFileFilter;
import com.drew.metadata.Metadata;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Optional;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */

public class MainController {
    private final ImageLoadingService imageLoadingService = new ImageLoadingService();
    private final ThumbnailService thumbnailService = new ThumbnailService();
    private final MetadataService metadataService = new MetadataService();
    private FolderWatchService folderWatchService = new FolderWatchService();
    private SlideshowService slideshowService = new SlideshowService();

    private ListView<ImageFileInfo> thumbnailListView;
    private ZoomableImageView zoomableImageView;
    private MetadataPanel metadataPanel;
    private Label statusLabel;
    private Label imageCounterLabel;
    private Button slideshowButton;
    private Stage primaryStage;
    private BorderPane root;
    private boolean fullscreen = false;

    public void createUI(BorderPane root) {
        this.root = root;

        // Create toolbar
        ToolBar toolBar = createToolBar();
        root.setTop(toolBar);

        // Create split pane for sidebar and main content
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.HORIZONTAL);

        // Left sidebar with thumbnails
        VBox sidebar = createSidebar();
        splitPane.getItems().add(sidebar);

        // Right content area
        VBox contentArea = createContentArea();
        splitPane.getItems().add(contentArea);

        splitPane.setDividerPositions(0.2);
        root.setCenter(splitPane);

        // Bottom status bar
        HBox statusBar = createStatusBar();
        root.setBottom(statusBar);

        setupDragAndDrop();
        setupRecentFoldersMenu();
    }

    private ToolBar createToolBar() {
        ToolBar toolBar = new ToolBar();

        Button openFolderBtn = new Button("📁 Open Folder");
        openFolderBtn.setOnAction(e -> openFolder());

        Button prevBtn = new Button("◀ Prev");
        prevBtn.setOnAction(e -> previousImage());

        Button nextBtn = new Button("Next ▶");
        nextBtn.setOnAction(e -> nextImage());

        Button zoomInBtn = new Button("➕ Zoom In");
        zoomInBtn.setOnAction(e -> zoomableImageView.zoomIn());

        Button zoomOutBtn = new Button("➖ Zoom Out");
        zoomOutBtn.setOnAction(e -> zoomableImageView.zoomOut());

        Button fitBtn = new Button("⬚ Fit");
        fitBtn.setOnAction(e -> zoomableImageView.fitToScreen());

        Button rotateLeftBtn = new Button("↺ Rotate Left");
        rotateLeftBtn.setOnAction(e -> zoomableImageView.rotateLeft());

        Button rotateRightBtn = new Button("↻ Rotate Right");
        rotateRightBtn.setOnAction(e -> zoomableImageView.rotateRight());

        Button resetBtn = new Button("⟲ Reset");
        resetBtn.setOnAction(e -> {
            zoomableImageView.resetZoom();
            zoomableImageView.resetRotation();
        });

        Button fullscreenBtn = new Button("⛶ Fullscreen");
        fullscreenBtn.setOnAction(e -> toggleFullscreen(getStage()));

        slideshowButton = new Button("▶ Slideshow");
        slideshowButton.setOnAction(e -> toggleSlideshow());

        toolBar.getItems().addAll(openFolderBtn, new Separator(), prevBtn, nextBtn, new Separator(),
                zoomInBtn, zoomOutBtn, fitBtn, new Separator(),
                rotateLeftBtn, rotateRightBtn, resetBtn, new Separator(),
                fullscreenBtn, slideshowButton);

        return toolBar;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(200);

        Label titleLabel = new Label("Thumbnails");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-padding: 10;");

        thumbnailListView = new ListView<>();
        thumbnailListView.setCellFactory(lv -> new ThumbnailListViewCell(thumbnailService));

        thumbnailListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadImage(newVal);
                updateMetadata(newVal);
                updateStatus();
            }
        });

        sidebar.getChildren().addAll(titleLabel, thumbnailListView);
        return sidebar;
    }

    private VBox createContentArea() {
        VBox contentArea = new VBox();

        // Metadata panel
        metadataPanel = new MetadataPanel();

        // Image viewer
        zoomableImageView = new ZoomableImageView();
        VBox.setVgrow(zoomableImageView, javafx.scene.layout.Priority.ALWAYS);

        contentArea.getChildren().addAll(zoomableImageView, metadataPanel);
        return contentArea;
    }

    private HBox createStatusBar() {
        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        statusBar.setSpacing(20);

        statusLabel = new Label("No image loaded");
        imageCounterLabel = new Label("0 / 0");

        statusBar.getChildren().addAll(statusLabel, imageCounterLabel);
        return statusBar;
    }

    private void openFolder() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Image Folder");
        File selectedFolder = directoryChooser.showDialog(getStage());

        if (selectedFolder != null) {
            loadFolder(selectedFolder);
            FileUtils.addToRecentFolders(selectedFolder.getAbsolutePath());
            startFolderWatching(selectedFolder);
        }
    }

    private void loadFolder(File folder) {
        thumbnailService.clearCache();

        var images = imageLoadingService.loadFolder(folder);
        thumbnailListView.setItems(images);

        if (!images.isEmpty()) {
            thumbnailListView.getSelectionModel().selectFirst();
        }

        updateImageCounter();

        // Setup listener for dynamic updates
        images.addListener((ListChangeListener<ImageFileInfo>) c -> {
            updateImageCounter();
            Platform.runLater(this::updateStatus);
        });
    }

    private void loadImage(ImageFileInfo imageInfo) {
        statusLabel.setText("Loading: " + imageInfo.getName());

        // Load full image in background
        javafx.scene.image.Image fullImage = new javafx.scene.image.Image(
                imageInfo.getFile().toURI().toString(),
                true
        );

        fullImage.progressProperty().addListener((obs, old, prog) -> {
            if (prog.doubleValue() >= 1.0) {
                Platform.runLater(() -> {
                    zoomableImageView.setImage(fullImage);
                    imageInfo.setWidth((int) fullImage.getWidth());
                    imageInfo.setHeight((int) fullImage.getHeight());
                    updateMetadata(imageInfo);
                    statusLabel.setText("Loaded: " + imageInfo.getName());
                });
            }
        });
    }

    private void updateMetadata(ImageFileInfo imageInfo) {
        metadataService.loadMetadataAsync(imageInfo, new MetadataService.MetadataCallback() {
            @Override
            public void onMetadataLoaded(ImageFileInfo info) {
                Platform.runLater(() -> metadataPanel.update(info));
            }

            @Override
            public void onMetadataFailed(Exception e) {
                Platform.runLater(() -> metadataPanel.update(imageInfo));
            }
        });
    }

    public void previousImage() {
        int selectedIndex = thumbnailListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex > 0) {
            thumbnailListView.getSelectionModel().select(selectedIndex - 1);
            thumbnailListView.scrollTo(selectedIndex - 1);
        }
    }

    public void nextImage() {
        int selectedIndex = thumbnailListView.getSelectionModel().getSelectedIndex();
        int size = thumbnailListView.getItems().size();
        if (selectedIndex < size - 1) {
            thumbnailListView.getSelectionModel().select(selectedIndex + 1);
            thumbnailListView.scrollTo(selectedIndex + 1);
        }
    }

    private void updateImageCounter() {
        int index = thumbnailListView.getSelectionModel().getSelectedIndex() + 1;
        int total = thumbnailListView.getItems().size();
        imageCounterLabel.setText(index + " / " + total);
    }

    private void updateStatus() {
        if (!thumbnailListView.getItems().isEmpty()) {
            updateImageCounter();
        } else {
            imageCounterLabel.setText("0 / 0");
        }
    }

    private void startFolderWatching(File folder) {
        try {
            folderWatchService.startWatching(folder, new FolderWatchService.FolderChangeListener() {
                @Override
                public void onFileAdded(File file) {
                    imageLoadingService.addImage(file);
                }

                @Override
                public void onFileDeleted(File file) {
                    imageLoadingService.removeImage(file);
                    if (thumbnailListView.getItems().isEmpty()) {
                        zoomableImageView.setImage(null);
                        metadataPanel.update(null);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupDragAndDrop() {
        root.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });

        root.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            if (db.hasFiles()) {
                File file = db.getFiles().get(0);
                if (file.isDirectory()) {
                    loadFolder(file);
                } else if (file.isFile() && ImageFileFilter.isImageFile(file)) {
                    // Load single image - load its folder
                    loadFolder(file.getParentFile());
                    // Select the dropped image
                    thumbnailListView.getItems().stream()
                            .filter(info -> info.getFile().equals(file))
                            .findFirst()
                            .ifPresent(info -> thumbnailListView.getSelectionModel().select(info));
                }
                event.setDropCompleted(true);
            }
            event.consume();
        });
    }

    private void setupRecentFoldersMenu() {
        // Would be integrated into menu bar, simplified for demo
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        Menu recentMenu = new Menu("Recent Folders");

        String[] recentFolders = FileUtils.getRecentFolders();
        for (String folderPath : recentFolders) {
            MenuItem item = new MenuItem(folderPath);
            item.setOnAction(e -> loadFolder(new File(folderPath)));
            recentMenu.getItems().add(item);
        }

        MenuItem openItem = new MenuItem("Open Folder...");
        openItem.setOnAction(e -> openFolder());
        fileMenu.getItems().addAll(openItem, recentMenu);
        menuBar.getMenus().add(fileMenu);

        // Insert at top
        root.setTop(new VBox(menuBar, root.getTop()));
    }

    private void toggleSlideshow() {
        if (slideshowService.isRunning()) {
            slideshowService.stop();
            slideshowButton.setText("▶ Slideshow");
        } else {
            slideshowService.start(() -> {
                Platform.runLater(() -> nextImage());
            }, Constants.SLIDESHOW_DELAY_SECONDS);
            slideshowButton.setText("⏸ Stop");
        }
    }

    public void toggleFullscreen(Stage stage) {
        this.primaryStage = stage;
        fullscreen = !fullscreen;
        stage.setFullScreen(fullscreen);
    }

    public boolean isFullscreen() {
        return fullscreen;
    }

    private Stage getStage() {
        return (Stage) root.getScene().getWindow();
    }

    public void shutdown() {
        folderWatchService.stopWatching();
        imageLoadingService.shutdown();
        thumbnailService.shutDown();
        slideshowService.stop();
    }
}
