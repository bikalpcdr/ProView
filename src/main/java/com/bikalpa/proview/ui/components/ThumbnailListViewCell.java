package com.bikalpa.proview.ui.components;


import com.bikalpa.proview.model.ImageFileInfo;
import com.bikalpa.proview.service.ThumbnailService;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class ThumbnailListViewCell extends ListCell<ImageFileInfo> {
    private final ImageView thumbnailView = new ImageView();
    private final StackPane container = new StackPane();
    private final ThumbnailService thumbnailService;
    private final LoadingIndicator loadingIndicator;

    public ThumbnailListViewCell(ThumbnailService thumbnailService) {
        this.thumbnailService = thumbnailService;

        thumbnailView.setFitWidth(100);
        thumbnailView.setFitHeight(75);
        thumbnailView.setPreserveRatio(true);

        loadingIndicator = new LoadingIndicator();
        container.getChildren().addAll(thumbnailView, loadingIndicator);
        setGraphic(container);
    }

    @Override
    protected void updateItem(ImageFileInfo item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setGraphic(null);
            return;
        }

        setGraphic(container);
        thumbnailView.setImage(null);
        loadingIndicator.show();

        thumbnailService.loadThumbnail(item, new ThumbnailService.ThumbnailCallback() {
            @Override
            public void onThumbnailLoaded(Image thumbnail) {
                if (getItem() == item) {
                    thumbnailView.setImage(thumbnail);
                    loadingIndicator.hide();
                }
            }

            @Override
            public void onThumbnailLoadFailed() {
                if (getItem() == item) {
                    loadingIndicator.hide();
                }
            }
        });
    }
}
