from uuid import UUID

import grpc
from proto import photo_pb2, photo_pb2_grpc

from app.repository import (
    PhotoAlreadyExists,
    PhotoNotFound,
    PhotoRepository,
)

CHUNK_SIZE = 64 * 1024
MAX_PHOTO_SIZE = 15 * 1024 * 1024


async def _parse_photo_id(raw_id: str, context: grpc.aio.ServicerContext) -> UUID:
    try:
        return UUID(raw_id)
    except ValueError:
        await context.abort(
            grpc.StatusCode.INVALID_ARGUMENT, "photo_id must be a valid UUID"
        )


async def _read_photo_stream(request_iterator, context):
    metadata = None
    photo_id = None
    data = bytearray()

    async for request in request_iterator:
        kind = request.WhichOneof("payload")

        if metadata is None:
            if kind != "metadata":
                await context.abort(
                    grpc.StatusCode.INVALID_ARGUMENT,
                    "First message must contain metadata",
                )

            metadata = request.metadata
            photo_id = await _parse_photo_id(metadata.photo_id, context)

            if not metadata.content_type:
                await context.abort(
                    grpc.StatusCode.INVALID_ARGUMENT, "content_type is required"
                )
            continue

        if kind != "chunk":
            await context.abort(
                grpc.StatusCode.INVALID_ARGUMENT,
                "Only chunk messages are allowed after metadata",
            )

        data.extend(request.chunk)
        if len(data) > MAX_PHOTO_SIZE:
            await context.abort(
                grpc.StatusCode.RESOURCE_EXHAUSTED, "Photo is too large"
            )

    if metadata is None or photo_id is None:
        await context.abort(grpc.StatusCode.INVALID_ARGUMENT, "Photo stream is empty")

    if not data:
        await context.abort(grpc.StatusCode.INVALID_ARGUMENT, "Photo data is empty")

    return photo_id, metadata, bytes(data)


class PhotoServiceHandler(photo_pb2_grpc.PhotoServiceServicer):
    def __init__(self, repository: PhotoRepository) -> None:
        self._repository = repository

    async def Upload(self, request_iterator, context):
        photo_id, metadata, data = await _read_photo_stream(request_iterator, context)

        try:
            await self._repository.insert(photo_id, metadata.content_type, data)
        except PhotoAlreadyExists:
            await context.abort(
                grpc.StatusCode.ALREADY_EXISTS,
                f"Photo {photo_id} already exists",
            )
        except Exception as e:
            await context.abort(grpc.StatusCode.INTERNAL, f"Failed to save photo: {e}")

        return photo_pb2.UploadPhotoResponse(
            photo_id=str(photo_id),
            size_bytes=len(data),
        )

    async def Update(self, request_iterator, context):
        photo_id, metadata, data = await _read_photo_stream(request_iterator, context)

        try:
            await self._repository.update(photo_id, metadata.content_type, data)
        except PhotoNotFound:
            await context.abort(
                grpc.StatusCode.NOT_FOUND,
                f"Photo {photo_id} not found",
            )
        except Exception as e:
            await context.abort(
                grpc.StatusCode.INTERNAL, f"Failed to update photo: {e}"
            )

        return photo_pb2.UpdatePhotoResponse(
            photo_id=str(photo_id),
            size_bytes=len(data),
        )

    async def Download(self, request, context):
        photo_id = await _parse_photo_id(request.photo_id, context)

        try:
            record = await self._repository.get(photo_id)
        except Exception as exc:
            await context.abort(
                grpc.StatusCode.INTERNAL,
                f"Failed to read photo: {exc}",
            )

        if record is None:
            await context.abort(
                grpc.StatusCode.NOT_FOUND,
                f"Photo {photo_id} not found",
            )

        yield photo_pb2.DownloadPhotoResponse(
            metadata=photo_pb2.DownloadMetadata(
                photo_id=str(photo_id),
                content_type=record.content_type,
                size_bytes=len(record.data),
            )
        )

        for start in range(0, len(record.data), CHUNK_SIZE):
            yield photo_pb2.DownloadPhotoResponse(
                chunk=record.data[start : start + CHUNK_SIZE]
            )

    async def Delete(self, request, context):
        photo_id = await _parse_photo_id(request.photo_id, context)

        try:
            await self._repository.delete(photo_id)
        except PhotoNotFound:
            await context.abort(
                grpc.StatusCode.NOT_FOUND,
                f"Photo {photo_id} not found",
            )
        except Exception as exc:
            await context.abort(
                grpc.StatusCode.INTERNAL,
                f"Failed to delete photo: {exc}",
            )

        return photo_pb2.DeletePhotoResponse(photo_id=str(photo_id))
