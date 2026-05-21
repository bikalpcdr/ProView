package com.bikalpa.proview.ui.components;

import com.bikalpa.proview.model.ImageFileInfo;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class MetadataPanel extends VBox {
    private final Label nameLabel = new Label();
    private final Label resolutionLabel = new Label();
    private final Label sizeLabel = new Label();
    private final Label modifiedLabel = new Label();

    public MetadataPanel() {
        setSpacing(8);
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #2a2a2f; -fx-border-color: #3a3a3f; -fx-border-width: 1;");

        Label title = new Label("Image Info");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        getChildren().addAll(title, nameLabel, resolutionLabel, sizeLabel, modifiedLabel);
        clear();
    }

    public void update(ImageFileInfo info) {
        if (info == null) {
            clear();
            return;
        }

        nameLabel.setText("Name: " + info.getName());
        resolutionLabel.setText("Resolution: " + info.getResolution());
        sizeLabel.setText("Size: " + info.getFileSizeFormatted());
        modifiedLabel.setText("Modified: " + info.getLastModified().toLocalDate());
    }

    private void clear() {
        nameLabel.setText("Name: -");
        resolutionLabel.setText("Resolution: -");
        sizeLabel.setText("Size: -");
        modifiedLabel.setText("Modified: -");
    }
}
