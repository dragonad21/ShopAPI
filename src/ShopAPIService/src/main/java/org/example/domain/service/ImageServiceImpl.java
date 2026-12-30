package org.example.domain.service;

import lombok.AllArgsConstructor;
import org.example.api.dto.ImageResponseDto;
import org.example.api.exception.ImageNotFoundException;
import org.example.api.exception.ProductNotFoundException;
import org.example.api.grpc.PhotoGrpcClient;
import org.example.datasource.entites.ProductEntity;
import org.example.datasource.repository.ProductRepository;
import org.example.photo.grpc.DeletePhotoRequest;
import org.example.photo.grpc.UploadPhotoResponse;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final ProductRepository productRepository;
    private final PhotoGrpcClient photoGrpcClient;
    private final RedisTemplate<String, byte[]> redisTemplate;

    private static final Duration IMAGE_TTL = Duration.ofHours(1);

    @Override
    @Transactional
    public ImageResponseDto uploadImage(byte[] imageData, String contentType, UUID productId) {
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        UploadPhotoResponse response = photoGrpcClient.upload(imageData, contentType);

        UUID photoId = UUID.fromString(response.getPhotoId());
        product.getPhotoIds().add(photoId);
        productRepository.save(product);

        return new ImageResponseDto(photoId, productId, imageData);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getImageById(UUID imageId) {
        String key = "image:id:" + imageId;
        byte[] cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }

        byte[] data = photoGrpcClient.download(imageId.toString());
        redisTemplate.opsForValue().set(key, data, IMAGE_TTL);

        return data;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImageResponseDto> getImagesByProductId(UUID productId) {
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getPhotoIds().isEmpty()) {
            throw new ImageNotFoundException(productId);
        }

        return product.getPhotoIds().stream()
                .map(photoId -> new ImageResponseDto(
                        photoId,
                        productId,
                        getImageById(photoId)
                ))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateImage(UUID imageId, byte[] newImageData, String contentType) {
        photoGrpcClient.update(imageId.toString(), newImageData, contentType);
        redisTemplate.delete("image:id:" + imageId);
    }

    @Override
    @Transactional
    public void delete(UUID imageId) {
        photoGrpcClient.delete(DeletePhotoRequest.newBuilder()
                .setPhotoId(imageId.toString())
                .build());
        redisTemplate.delete("image:id:" + imageId);

        productRepository.findByPhotoIdsContaining(imageId).ifPresent(p -> {
            p.getPhotoIds().remove(imageId);
            productRepository.save(p);
        });
    }
}