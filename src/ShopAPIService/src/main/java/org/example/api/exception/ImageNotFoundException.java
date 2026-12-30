package org.example.api.exception;

import java.util.UUID;

public class ImageNotFoundException extends RuntimeException {
    public ImageNotFoundException(UUID id) {
        super("Изображение с ID " + id + " не найдено");
    }
}