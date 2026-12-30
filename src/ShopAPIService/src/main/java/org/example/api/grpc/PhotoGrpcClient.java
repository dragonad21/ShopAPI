package org.example.api.grpc;

import com.google.protobuf.ByteString;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.photo.grpc.*;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

@Component
public class PhotoGrpcClient {

    private static final int CHUNK_SIZE = 1024 * 1024; // 1 МБ

    @GrpcClient("photo-service")
    private PhotoServiceGrpc.PhotoServiceStub photoStub; // для Upload/Update/Download

    @GrpcClient("photo-service")
    private PhotoServiceGrpc.PhotoServiceBlockingStub photoBlockingStub; // для Delete

    public UploadPhotoResponse upload(byte[] data, String contentType) {
        String photoId = UUID.randomUUID().toString();
        CompletableFuture<UploadPhotoResponse> future = new CompletableFuture<>();

        StreamObserver<UploadPhotoRequest> requestObserver = photoStub.upload(new StreamObserver<>() {
            @Override
            public void onNext(UploadPhotoResponse response) { future.complete(response); }

            @Override
            public void onError(Throwable t) { future.completeExceptionally(t); }

            @Override
            public void onCompleted() {}
        });

        requestObserver.onNext(UploadPhotoRequest.newBuilder() //собираем protobuf-сообщение
                .setMetadata(UploadMetadata.newBuilder() //только метаднные пикчи
                        .setPhotoId(photoId)
                        .setContentType(contentType)
                        .build())
                .build());

        sendChunks(requestObserver, data, part -> UploadPhotoRequest.newBuilder()
                .setChunk(ByteString.copyFrom(part))
                .build());

        requestObserver.onCompleted();

        try {
            return future.get(10, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new RuntimeException("Photo upload timed out", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload photo", e);
        }
    }

    //UpdatePhotoResponse никуда не идет пока
    public UpdatePhotoResponse update(String photoId, byte[] data, String contentType) {
        CompletableFuture<UpdatePhotoResponse> future = new CompletableFuture<>();

        StreamObserver<UpdatePhotoRequest> requestObserver = photoStub.update(new StreamObserver<>() {
            @Override
            public void onNext(UpdatePhotoResponse response) {
                future.complete(response);
            }

            @Override
            public void onError(Throwable t) {
                future.completeExceptionally(t);
            }

            @Override
            public void onCompleted() {
            }
        });

        requestObserver.onNext(UpdatePhotoRequest.newBuilder()
                .setMetadata(UpdateMetadata.newBuilder()
                        .setPhotoId(photoId)
                        .setContentType(contentType)
                        .build())
                .build());

        sendChunks(requestObserver, data, part -> UpdatePhotoRequest.newBuilder()
                .setChunk(ByteString.copyFrom(part))
                .build());

        requestObserver.onCompleted();

        try {
            return future.get(10, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new RuntimeException("Photo update timed out", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update photo", e);
        }
    }

    private <T> void sendChunks(
            StreamObserver<T> requestObserver,
            byte[] data,
            Function<byte[], T> chunkBuilder
    ) {
        for (int offset = 0; offset < data.length; offset += CHUNK_SIZE) {
            int end = Math.min(offset + CHUNK_SIZE, data.length);
            byte[] part = Arrays.copyOfRange(data, offset, end);
            requestObserver.onNext(chunkBuilder.apply(part));
        }
    }

    public byte[] download(String photoId) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CompletableFuture<Void> future = new CompletableFuture<>();

        photoStub.download(DownloadPhotoRequest.newBuilder()
                .setPhotoId(photoId)
                .build(), new StreamObserver<>() {
            @Override
            public void onNext(DownloadPhotoResponse response) {
                if (response.hasChunk()) {
                    out.writeBytes(response.getChunk().toByteArray());
                }
            }

            @Override
            public void onError(Throwable t) {
                future.completeExceptionally(t);
            }

            @Override
            public void onCompleted() {
                future.complete(null);
            }
        });

        try {
            future.get(10, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new RuntimeException("Photo download timed out", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to download photo", e);
        }

        return out.toByteArray();
    }

    public DeletePhotoResponse delete(DeletePhotoRequest request) {
        return photoBlockingStub.delete(request);
    }
}