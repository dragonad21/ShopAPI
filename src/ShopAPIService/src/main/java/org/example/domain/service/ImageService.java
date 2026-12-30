package org.example.domain.service;

import org.example.api.dto.ImageResponseDto;

import java.util.List;
import java.util.UUID;

public interface ImageService {
    ImageResponseDto uploadImage(byte[] imageData, String contentType, UUID productId);
    byte[] getImageById(UUID imageId);
    List<ImageResponseDto> getImagesByProductId(UUID productId);
    void updateImage(UUID imageId, byte[] newImageData, String contentType);
    void delete(UUID imageId);
}