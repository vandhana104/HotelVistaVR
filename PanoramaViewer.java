
package com.hotelvista;

import java.net.URL;
import java.util.function.Consumer;

import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class PanoramaViewer {

    // Correct path: panorama.html is directly inside src/main/resources
    private static final String VIEWER_HTML_RESOURCE = "/panorama.html";

    private final WebView webView;
    private final WebEngine webEngine;
    private final VBox fallbackBox;
    private final Label fallbackTitle;
    private final Label fallbackMessage;
    private boolean pageReady = false;

    public PanoramaViewer() {
        this.webView = new WebView();
        this.webEngine = webView.getEngine();
        this.fallbackTitle = new Label("360° Viewer Unavailable");
        this.fallbackMessage = new Label("");
        this.fallbackBox = buildFallbackOverlay();
    }

    public Scene createScene(
            String hotelName,
            String roomType,
            Consumer<Button> buttonStyler,
            Runnable onBack) {

        PanoramaRepository.PanoramaInfo info =
                PanoramaRepository.getPanorama(hotelName, roomType);

        String imageDataUri =
                PanoramaRepository.loadImageAsDataUri(info.getResourcePath());

        // Back button
        Button backButton = new Button("BACK TO ROOM");
        buttonStyler.accept(backButton);

        backButton.setOnAction(e -> {
            stopViewer();
            onBack.run();
        });

        // Header
        Label hotelRoomLabel =
                new Label(hotelName + "  —  " + roomType);

        hotelRoomLabel.setStyle(
                "-fx-font-size: 22px; " +
                "-fx-font-weight: bold; " +
                "-fx-text-fill: #D8B56D;"
        );

        Label subtitleLabel = new Label(
                "Interactive 360° Virtual Room Tour  •  " +
                "Drag to look around, scroll to zoom"
        );

        subtitleLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: #DCE5F2;"
        );

        VBox titleBox = new VBox(4, hotelRoomLabel, subtitleLabel);
        titleBox.setAlignment(Pos.CENTER);

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();

        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        Label badgeLabel = new Label("360° VR");

        badgeLabel.setStyle(
                "-fx-background-color: rgba(216,181,109,0.16);" +
                "-fx-text-fill: #D8B56D;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #D8B56D;" +
                "-fx-border-radius: 16;"
        );

        HBox headerBar = new HBox(
                16,
                backButton,
                leftSpacer,
                titleBox,
                rightSpacer,
                badgeLabel
        );

        headerBar.setAlignment(Pos.CENTER);
        headerBar.setPadding(new Insets(14, 22, 14, 22));

        headerBar.setStyle(
                "-fx-background-color: #0D1728;" +
                "-fx-border-color: rgba(216,181,109,0.35);" +
                "-fx-border-width: 0 0 1 0;"
        );

        // Viewer area
        StackPane viewerPane = new StackPane(webView, fallbackBox);

        viewerPane.setStyle(
                "-fx-background-color: #0D1728;" +
                "-fx-border-color: rgba(216,181,109,0.35);" +
                "-fx-border-width: 1;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;"
        );

        StackPane.setMargin(webView, new Insets(1));

        // Viewer controls
        Button zoomInBtn = new Button("ZOOM IN (+)");
        Button zoomOutBtn = new Button("ZOOM OUT (-)");
        Button resetBtn = new Button("RESET VIEW");
        Button autoRotateBtn = new Button("AUTO ROTATE: OFF");

        buttonStyler.accept(zoomInBtn);
        buttonStyler.accept(zoomOutBtn);
        buttonStyler.accept(resetBtn);
        buttonStyler.accept(autoRotateBtn);

        zoomInBtn.setOnAction(e ->
                executeJs("window.zoomInPanorama && window.zoomInPanorama();")
        );

        zoomOutBtn.setOnAction(e ->
                executeJs("window.zoomOutPanorama && window.zoomOutPanorama();")
        );

        resetBtn.setOnAction(e -> {
            executeJs("window.stopAutoRotate && window.stopAutoRotate();");
            autoRotateBtn.setText("AUTO ROTATE: OFF");
            executeJs("window.resetPanoramaView && window.resetPanoramaView();");
        });

        autoRotateBtn.setOnAction(e -> {
            Object result = executeJs(
                    "window.toggleAutoRotate ? window.toggleAutoRotate() : false;"
            );

            boolean active = Boolean.TRUE.equals(result);

            autoRotateBtn.setText(
                    active ? "AUTO ROTATE: ON" : "AUTO ROTATE: OFF"
            );
        });

        HBox controlsBar = new HBox(
                16,
                zoomInBtn,
                zoomOutBtn,
                resetBtn,
                autoRotateBtn
        );

        controlsBar.setAlignment(Pos.CENTER);
        controlsBar.setPadding(new Insets(14, 20, 16, 20));
        controlsBar.setStyle("-fx-background-color: #0D1728;");

        // Main layout
        BorderPane root = new BorderPane();

        root.setTop(headerBar);
        root.setCenter(viewerPane);

        BorderPane.setMargin(
                viewerPane,
                new Insets(12, 18, 0, 18)
        );

        root.setBottom(controlsBar);

        root.setStyle(
                "-fx-background-color: " +
                "linear-gradient(to bottom right, #0D1728, #172943);"
        );

        loadViewerContent(imageDataUri, info.getResourcePath());

        Scene scene = new Scene(root, 1100, 760);

        // Keyboard controls
        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.PLUS
                    || event.getCode() == KeyCode.EQUALS
                    || event.getCode() == KeyCode.ADD) {

                executeJs(
                        "window.zoomInPanorama && window.zoomInPanorama();"
                );

            } else if (event.getCode() == KeyCode.MINUS
                    || event.getCode() == KeyCode.SUBTRACT) {

                executeJs(
                        "window.zoomOutPanorama && window.zoomOutPanorama();"
                );

            } else if (event.getCode() == KeyCode.R) {

                executeJs(
                        "window.resetPanoramaView && window.resetPanoramaView();"
                );
            }
        });

        return scene;
    }

    private VBox buildFallbackOverlay() {

        fallbackTitle.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #D8B56D;"
        );

        fallbackMessage.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #DCE5F2;" +
                "-fx-text-alignment: center;"
        );

        fallbackMessage.setWrapText(true);
        fallbackMessage.setMaxWidth(520);

        VBox box = new VBox(
                12,
                fallbackTitle,
                fallbackMessage
        );

        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setStyle(
                "-fx-background-color: rgba(13, 23, 40, 0.94);"
        );

        box.setVisible(false);
        box.setManaged(false);

        return box;
    }

    private void showFallback(String title, String message) {

        fallbackTitle.setText(title);
        fallbackMessage.setText(message);

        fallbackBox.setVisible(true);
        fallbackBox.setManaged(true);
    }

    private void hideFallback() {

        fallbackBox.setVisible(false);
        fallbackBox.setManaged(false);
    }

    private void loadViewerContent(
            String imageDataUri,
            String resourcePath) {

        if (imageDataUri == null) {

            showFallback(
                    "360° Panorama Image Missing",
                    "Could not find the panorama resource (" +
                    resourcePath + "). " +
                    "Use the Back button to return to the room details screen."
            );

            return;
        }

        URL htmlUrl =
                PanoramaViewer.class.getResource(VIEWER_HTML_RESOURCE);

        if (htmlUrl == null) {

            showFallback(
                    "Viewer Template Missing",
                    "Could not locate " +
                    VIEWER_HTML_RESOURCE +
                    " on the classpath."
            );

            return;
        }

        webEngine.setOnError(event ->
                showFallback(
                        "WebView Rendering Error",
                        "An error occurred in the 360° viewer: " +
                        event.getMessage()
                )
        );

        webEngine.getLoadWorker().stateProperty().addListener(
                (obs, oldState, newState) -> {

                    if (newState == Worker.State.SUCCEEDED) {

                        pageReady = true;
                        hideFallback();

                        String safeUri = imageDataUri
                                .replace("\\", "\\\\")
                                .replace("'", "\\'");

                        executeJs(
                                "window.loadPanorama && " +
                                "window.loadPanorama('" + safeUri + "');"
                        );

                    } else if (newState == Worker.State.FAILED
                            || newState == Worker.State.CANCELLED) {

                        Throwable ex =
                                webEngine.getLoadWorker().getException();

                        String detail = ex != null
                                ? ex.getMessage()
                                : "Unknown WebEngine loading failure.";

                        showFallback(
                                "Failed to Load 360° Viewer",
                                detail
                        );
                    }
                }
        );

        webEngine.load(htmlUrl.toExternalForm());
    }

    private Object executeJs(String script) {

        if (!pageReady) {
            return null;
        }

        try {
            return webEngine.executeScript(script);

        } catch (Exception e) {

            System.err.println(
                    "WebEngine script error: " + e.getMessage()
            );

            return null;
        }
    }

    private void stopViewer() {

        executeJs(
                "window.stopAutoRotate && window.stopAutoRotate();"
        );
    }
}
