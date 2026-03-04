package com.lab3;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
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

    private Model model;
    private ImageIterator iterator;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            model = new Model();

            URL imagesUrl = getClass().getResource("/images");

            if (imagesUrl == null) {
                imagesUrl = getClass().getResource("/com/lab3/images");

                if (imagesUrl == null) {
                    imagesUrl = getClass().getResource("images");
                }
            }

            if (imagesUrl == null) {
                System.err.println("НЕ НАЙДЕНА ПАПКА С ИЗОБРАЖЕНИЯМИ!");
                System.err.println("Проверенные пути:");
                System.err.println("- /images");
                System.err.println("- /com/lab3/images");
                System.err.println("- images (относительно класса)");

                // Для отладки выведем все ресурсы
                System.out.println("ClassLoader resources:");
                try {
                    java.util.Enumeration<URL> resources_list = getClass().getClassLoader().getResources("");
                    while (resources_list.hasMoreElements()) {
                        System.out.println(resources_list.nextElement());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                fileInfoLabel.setText("ОШИБКА: Папка images не найдена!");
                return;
            }

            // Преобразуем URL в путь к файловой системе
            String imageFolderPath = imagesUrl.getPath();

            // Декодируем путь (убираем %20, %D0 и т.д.)
            try {
                imageFolderPath = java.net.URLDecoder.decode(imageFolderPath, "UTF-8");
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Для Windows убираем первый слеш
            if (imageFolderPath.startsWith("/") && System.getProperty("os.name").toLowerCase().contains("windows")) {
                imageFolderPath = imageFolderPath.substring(1);
            }

            System.out.println("Путь к изображениям: " + imageFolderPath);
            System.out.println("Папка существует: " + new java.io.File(imageFolderPath).exists());

            // Загружаем изображения
            iterator = model.loadImagesFromFolder(imageFolderPath);

            if (iterator.getTotalCount() == 0) {
                System.out.println("В папке нет изображений!");
                // Попробуем загрузить напрямую из ресурсов как файлы
                loadImagesDirectly();
            }

            updateView();

        } catch (Exception e) {
            e.printStackTrace();
            fileInfoLabel.setText("Ошибка: " + e.getMessage());
        }
    }

    // Запасной метод загрузки изображений прямо из ресурсов
    private void loadImagesDirectly() {
        try {
            System.out.println("Пробуем загрузить изображения напрямую...");

            // Проверяем, есть ли файлы 1.png, 2.png, 3.png в ресурсах
            String[] imageNames = {"1.png", "2.png", "3.png"};
            List<java.io.File> tempFiles = new ArrayList<>();

            for (String imageName : imageNames) {
                URL imageUrl = getClass().getResource("/images/" + imageName);
                if (imageUrl == null) {
                    imageUrl = getClass().getResource("/com/lab3/images/" + imageName);
                }

                if (imageUrl != null) {
                    System.out.println("Найдено изображение: " + imageUrl);
                    // Создаем временный файл или используем прямо URL
                    // Для простоты будем использовать прямо URL в итераторе
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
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
        if (iterator.getCurrentIndex() % 2 == 0) {
            applyFadeTransition(newImage);
        } else {
            applyScaleTransition(newImage);
        }
    }

    private void applyFadeTransition(Image newImage) {
        FadeTransition ft = new FadeTransition(Duration.millis(500), imageView);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        imageView.setImage(newImage);
        ft.play();
    }

    private void applyScaleTransition(Image newImage) {
        ScaleTransition st = new ScaleTransition(Duration.millis(500), imageView);
        st.setFromX(0.8);
        st.setFromY(0.8);
        st.setToX(1.0);
        st.setToY(1.0);
        imageView.setImage(newImage);
        st.play();
    }
}