import uuid

import grpc
import pytest
import pytest_asyncio
from app.config import Settings
from app.db import create_engines, metadata
from app.grpc_handlers import PhotoServiceHandler
from app.repository import PhotoRepository
from proto import photo_pb2, photo_pb2_grpc

CHUNK_SIZE = 64 * 1024


@pytest_asyncio.fixture
async def stub():
    engines = create_engines(Settings())

    for engine in engines:
        async with engine.begin() as conn:
            await conn.run_sync(metadata.create_all)

    server = grpc.aio.server()
    photo_pb2_grpc.add_PhotoServiceServicer_to_server(
        PhotoServiceHandler(PhotoRepository(engines)),
        server,
    )

    port = server.add_insecure_port("127.0.0.1:0")
    await server.start()

    async with grpc.aio.insecure_channel(f"127.0.0.1:{port}") as channel:
        yield photo_pb2_grpc.PhotoServiceStub(channel)

    await server.stop(grace=0)
    for engine in engines:
        await engine.dispose()


def make_photo_id(first: str) -> str:
    return str(uuid.UUID(f"{first}{uuid.uuid4().hex[1:]}"))


async def upload_requests(
    photo_id: str,
    data: bytes,
    content_type: str = "image/png",
):
    yield photo_pb2.UploadPhotoRequest(
        metadata=photo_pb2.UploadMetadata(
            photo_id=photo_id,
            content_type=content_type,
        )
    )
    for start in range(0, len(data), CHUNK_SIZE):
        yield photo_pb2.UploadPhotoRequest(chunk=data[start : start + CHUNK_SIZE])


async def update_requests(
    photo_id: str,
    data: bytes,
    content_type: str = "image/jpeg",
):
    yield photo_pb2.UpdatePhotoRequest(
        metadata=photo_pb2.UpdateMetadata(
            photo_id=photo_id,
            content_type=content_type,
        )
    )
    for start in range(0, len(data), CHUNK_SIZE):
        yield photo_pb2.UpdatePhotoRequest(chunk=data[start : start + CHUNK_SIZE])


async def download(stub, photo_id: str):
    messages = [
        message
        async for message in stub.Download(
            photo_pb2.DownloadPhotoRequest(photo_id=photo_id)
        )
    ]

    assert messages
    assert messages[0].WhichOneof("payload") == "metadata"
    received = b"".join(message.chunk for message in messages[1:])
    return messages[0].metadata, received


@pytest.mark.parametrize("first", ["0", "4", "8", "c"])
async def test_roundtrip_in_each_shard(stub, first: str) -> None:
    photo_id = make_photo_id(first)
    data = b"photo-data" * 10_000

    try:
        upload = await stub.Upload(upload_requests(photo_id, data))

        assert upload.photo_id == photo_id
        assert upload.size_bytes == len(data)

        metadata_response, downloaded = await download(stub, photo_id)
        assert metadata_response.photo_id == photo_id
        assert metadata_response.content_type == "image/png"
        assert metadata_response.size_bytes == len(data)
        assert downloaded == data

        with pytest.raises(grpc.aio.AioRpcError) as exc:
            await stub.Upload(upload_requests(photo_id, data))

        assert exc.value.code() == grpc.StatusCode.ALREADY_EXISTS

        updated_data = b"updated-photo" * 8_000
        update = await stub.Update(
            update_requests(photo_id, updated_data, content_type="image/jpeg")
        )
        assert update.photo_id == photo_id
        assert update.size_bytes == len(updated_data)

        metadata_after_update, downloaded_after_update = await download(stub, photo_id)
        assert metadata_after_update.content_type == "image/jpeg"
        assert metadata_after_update.size_bytes == len(updated_data)
        assert downloaded_after_update == updated_data

        deleted = await stub.Delete(photo_pb2.DeletePhotoRequest(photo_id=photo_id))
        assert deleted.photo_id == photo_id

        with pytest.raises(grpc.aio.AioRpcError) as exc:
            await download(stub, photo_id)

        assert exc.value.code() == grpc.StatusCode.NOT_FOUND

        with pytest.raises(grpc.aio.AioRpcError) as exc:
            await stub.Delete(photo_pb2.DeletePhotoRequest(photo_id=photo_id))

        assert exc.value.code() == grpc.StatusCode.NOT_FOUND
    finally:
        try:
            await stub.Delete(photo_pb2.DeletePhotoRequest(photo_id=photo_id))
        except grpc.aio.AioRpcError:
            pass


async def test_invalid_uuid(stub) -> None:
    with pytest.raises(grpc.aio.AioRpcError) as exc:
        await stub.Delete(photo_pb2.DeletePhotoRequest(photo_id="not-a-uuid"))

    assert exc.value.code() == grpc.StatusCode.INVALID_ARGUMENT


async def test_chunk_before_metadata(stub) -> None:
    async def bad_requests():
        yield photo_pb2.UploadPhotoRequest(chunk=b"data")

    with pytest.raises(grpc.aio.AioRpcError) as exc:
        await stub.Upload(bad_requests())

    assert exc.value.code() == grpc.StatusCode.INVALID_ARGUMENT


async def test_update_missing_photo(stub) -> None:
    photo_id = make_photo_id("8")

    with pytest.raises(grpc.aio.AioRpcError) as exc:
        await stub.Update(update_requests(photo_id, b"data"))

    assert exc.value.code() == grpc.StatusCode.NOT_FOUND


async def test_empty_upload(stub) -> None:
    async def empty_requests():
        if False:
            yield photo_pb2.UploadPhotoRequest()

    with pytest.raises(grpc.aio.AioRpcError) as exc:
        await stub.Upload(empty_requests())

    assert exc.value.code() == grpc.StatusCode.INVALID_ARGUMENT
