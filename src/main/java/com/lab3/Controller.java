package com.lab3;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.*;

public class Controller implements Initializable {

    @FXML
    private ImageView imageView;
    @FXML
    private Label positionLabel;
    @FXML
    private Label fileInfoLabel;
    @FXML
    private ComboBox<String> filterComboBox;
    @FXML
    private ComboBox<String> animationComboBox;

    private Model model;
    private ImageIterator iterator;
    private Timeline slideshowTimeline;
    private boolean isPlaying = false;
    private String currentAnimationType = "Чередование";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            model = new Model();

            // Загружаем изображения
            URL imagesUrl = getClass().getResource("/images");

            if (imagesUrl == null) {
                fileInfoLabel.setText("ОШИБКА: Папка images не найдена!");
                return;
            }

            String imageFolderPath = imagesUrl.getPath();
            if (imageFolderPath.startsWith("/") && System.getProperty("os.name").toLowerCase().contains("windows")) {
                imageFolderPath = imageFolderPath.substring(1);
            }

            try {
                imageFolderPath = java.net.URLDecoder.decode(imageFolderPath, "UTF-8");
            } catch (Exception e) {
                e.printStackTrace();
            }

            iterator = model.loadImagesFromFolder(imageFolderPath);

            // Настройка комбобоксов
            setupComboBoxes();

            // Создаем таймер для слайд-шоу
            createSlideshowTimeline();

            updateView();

        } catch (Exception e) {
            e.printStackTrace();
            fileInfoLabel.setText("Ошибка: " + e.getMessage());
        }
    }

    private void setupComboBoxes() {
        // Фильтр
        filterComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            applyFilter(newVal);
        });
        filterComboBox.getSelectionModel().selectFirst();

        // Анимация
        animationComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            currentAnimationType = newVal;
        });
        animationComboBox.getSelectionModel().selectFirst();
    }

    private void applyFilter(String filterType) {
        if (iterator == null) return;

        List<String> extensions = new ArrayList<>();

        switch (filterType) {
            case "PNG только":
                extensions.add("png");
                break;
            case "JPG только":
                extensions.add("jpg");
                extensions.add("jpeg");
                break;
            case "Все форматы":
            default:
                extensions.clear(); // пустой список = все форматы
                break;
        }

        iterator.setFilter(extensions);

        // Показываем первое изображение после фильтрации
        if (iterator.getTotalCount() > 0) {
            Image firstImage = iterator.first();
            imageView.setImage(firstImage);
            updateInfo();
        } else {
            imageView.setImage(null);
            fileInfoLabel.setText("Нет изображений по фильтру");
            positionLabel.setText("0 из 0");
        }
    }

    private void createSlideshowTimeline() {
        slideshowTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2), event -> {
                    if (iterator != null && iterator.getTotalCount() > 0) {
                        Image nextImage = iterator.next();
                        changeImageWithAnimation(nextImage);
                        updateInfo();
                    }
                })
        );
        slideshowTimeline.setCycleCount(Timeline.INDEFINITE);
    }

    @FXML
    private void onPlay() {
        if (!isPlaying && iterator != null && iterator.getTotalCount() > 0) {
            slideshowTimeline.play();
            isPlaying = true;
        }
    }

    @FXML
    private void onPause() {
        if (isPlaying) {
            slideshowTimeline.stop();
            isPlaying = false;
        }
    }

    @FXML
    private void onNext() {
        if (iterator == null || iterator.getTotalCount() == 0) return;
        Image newImage = iterator.next();
        changeImageWithAnimation(newImage);
        updateInfo();
    }

    @FXML
    private void onPrevious() {
        if (iterator == null || iterator.getTotalCount() == 0) return;
        Image newImage = iterator.previous();
        changeImageWithAnimation(newImage);
        updateInfo();
    }

    @FXML
    private void onFirst() {
        if (iterator == null || iterator.getTotalCount() == 0) return;
        Image newImage = iterator.first();
        imageView.setImage(newImage);
        updateInfo();
    }

    @FXML
    private void onLast() {
        if (iterator == null || iterator.getTotalCount() == 0) return;
        Image newImage = iterator.last();
        imageView.setImage(newImage);
        updateInfo();
    }

    private void updateView() {
        if (iterator != null && iterator.getTotalCount() > 0) {
            Image firstImage = iterator.first();
            imageView.setImage(firstImage);
            updateInfo();
        } else {
            fileInfoLabel.setText("Нет изображений для показа");
            positionLabel.setText("0 из 0");
        }
    }

    private void updateInfo() {
        positionLabel.setText(iterator.getCurrentIndex() + " из " + iterator.getTotalCount());
        fileInfoLabel.setText(iterator.getCurrentFileName());
    }

    private void changeImageWithAnimation(Image newImage) {
        String animationType = currentAnimationType;

        switch (animationType) {
            case "Исчезание":
                applyFadeTransition(newImage);
                break;
            case "Масштабирование":
                applyScaleTransition(newImage);
                break;
            case "Сдвиг":
                applyTranslateTransition(newImage);
                break;
            case "Чередование":
            default:
                // Чередуем анимации
                if (iterator.getCurrentIndex() % 3 == 0) {
                    applyFadeTransition(newImage);
                } else if (iterator.getCurrentIndex() % 3 == 1) {
                    applyScaleTransition(newImage);
                } else {
                    applyTranslateTransition(newImage);
                }
                break;
        }
    }

    private void applyFadeTransition(Image newImage) {
        FadeTransition ft = new FadeTransition(Duration.millis(800), imageView);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        imageView.setImage(newImage);
        ft.play();
    }

    private void applyScaleTransition(Image newImage) {
        ScaleTransition st = new ScaleTransition(Duration.millis(800), imageView);
        st.setFromX(0.7);
        st.setFromY(0.7);
        st.setToX(1.0);
        st.setToY(1.0);
        imageView.setImage(newImage);
        st.play();
    }

    private void applyTranslateTransition(Image newImage) {
        // Сдвиг слева направо
        TranslateTransition tt = new TranslateTransition(Duration.millis(800), imageView);
        tt.setFromX(-50);
        tt.setToX(0);

        // Одновременно с появлением
        FadeTransition ft = new FadeTransition(Duration.millis(800), imageView);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);

        imageView.setImage(newImage);

        ParallelTransition pt = new ParallelTransition(imageView, tt, ft);
        pt.play();
    }
}