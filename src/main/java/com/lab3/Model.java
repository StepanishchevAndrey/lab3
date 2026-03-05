package com.lab3;

import javafx.scene.image.Image;
import java.io.File;
import java.util.*;

//Интерфейсы паттерна Итератор
interface ImageIterator {
    boolean hasNext();
    boolean hasPrevious();
    Image next();
    Image previous();
    Image first();
    Image last();
    int getCurrentIndex();
    int getTotalCount();
    String getCurrentFileName();
    void setFilter(List<String> extensions);
    void loadImages(String folderPath);
    void reset(); // Сброс итератора в начало
}

interface ImageAggregate {
    ImageIterator createIterator();
}

//Реализация модели (Model)
public class Model implements ImageAggregate {
    private List<File> allImages = new ArrayList<>();
    private List<File> filteredImages = new ArrayList<>();
    private String currentFolderPath;

    // Внутренний класс - реализация итератора
    private class ConcreteImageIterator implements ImageIterator {
        private int currentIndex = 0;
        private List<String> currentFilter = new ArrayList<>();

        @Override
        public boolean hasNext() {
            return !filteredImages.isEmpty();
        }

        @Override
        public boolean hasPrevious() {
            return !filteredImages.isEmpty();
        }

        @Override
        public Image next() {
            if (filteredImages.isEmpty()) return null;
            currentIndex = (currentIndex + 1) % filteredImages.size();
            return loadImage(filteredImages.get(currentIndex));
        }

        @Override
        public Image previous() {
            if (filteredImages.isEmpty()) return null;
            currentIndex = (currentIndex - 1 + filteredImages.size()) % filteredImages.size();
            return loadImage(filteredImages.get(currentIndex));
        }

        @Override
        public Image first() {
            if (filteredImages.isEmpty()) return null;
            currentIndex = 0;
            return loadImage(filteredImages.get(currentIndex));
        }

        @Override
        public Image last() {
            if (filteredImages.isEmpty()) return null;
            currentIndex = filteredImages.size() - 1;
            return loadImage(filteredImages.get(currentIndex));
        }

        @Override
        public int getCurrentIndex() {
            return filteredImages.isEmpty() ? 0 : currentIndex + 1;
        }

        @Override
        public int getTotalCount() {
            return filteredImages.size();
        }

        @Override
        public String getCurrentFileName() {
            if (filteredImages.isEmpty()) return "Нет файлов";
            return filteredImages.get(currentIndex).getName();
        }

        @Override
        public void setFilter(List<String> extensions) {
            currentFilter = extensions != null ? extensions : new ArrayList<>();
            applyFilter();
        }

        private void applyFilter() {
            filteredImages.clear();

            if (currentFilter.isEmpty()) {
                // Если фильтр пустой - показываем все
                filteredImages.addAll(allImages);
            } else {
                for (File file : allImages) {
                    String fileName = file.getName().toLowerCase();
                    for (String ext : currentFilter) {
                        if (fileName.endsWith(ext.toLowerCase())) {
                            filteredImages.add(file);
                            break;
                        }
                    }
                }
            }

            // Сбрасываем индекс, если он вышел за границы
            if (currentIndex >= filteredImages.size()) {
                currentIndex = filteredImages.isEmpty() ? 0 : filteredImages.size() - 1;
            }
        }

        @Override
        public void reset() {
            currentIndex = 0;
        }

        @Override
        public void loadImages(String folderPath) {
            allImages.clear();
            currentFolderPath = folderPath;
            File folder = new File(folderPath);
            File[] files = folder.listFiles();

            if (files != null) {
                // Поддерживаемые форматы
                List<String> supportedExtensions = Arrays.asList("png", "jpg", "jpeg", "gif", "bmp");
                for (File file : files) {
                    if (file.isFile()) {
                        String fileName = file.getName().toLowerCase();
                        for (String ext : supportedExtensions) {
                            if (fileName.endsWith(ext)) {
                                allImages.add(file);
                                break;
                            }
                        }
                    }
                }
            }

            // Сортируем по имени
            allImages.sort(Comparator.comparing(File::getName));

            // Применяем текущий фильтр (если есть)
            applyFilter();
        }

        private Image loadImage(File file) {
            return new Image(file.toURI().toString(), true);
        }
    }

    @Override
    public ImageIterator createIterator() {
        return new ConcreteImageIterator();
    }

    // Метод для загрузки изображений из папки
    public ImageIterator loadImagesFromFolder(String folderPath) {
        ConcreteImageIterator iterator = new ConcreteImageIterator();
        iterator.loadImages(folderPath);
        return iterator;
    }
}