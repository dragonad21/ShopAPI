from uuid import UUID

import pytest
import pytest_asyncio
from app.config import Settings
from app.db import create_engines, metadata
from app.repository import (
    PhotoAlreadyExists,
    PhotoNotFound,
    PhotoRecord,
    PhotoRepository,
)


@pytest_asyncio.fixture
async def engines():
    engines = create_engines(Settings())

    for engine in engines:
        async with engine.begin() as conn:
            await conn.run_sync(metadata.create_all)

    yield engines

    for engine in engines:
        await engine.dispose()


@pytest.mark.parametrize("first", ["0", "4", "8", "c"])
async def test_crud_in_each_shard(engines, first: str) -> None:
    repo = PhotoRepository(engines)
    photo_id = UUID(f"{first}0000000-0000-4000-8000-000000000000")

    try:
        await repo.delete(photo_id)
    except PhotoNotFound:
        pass

    await repo.insert(photo_id, "image/png", b"test")
    assert await repo.get(photo_id) == PhotoRecord("image/png", b"test")

    with pytest.raises(PhotoAlreadyExists):
        await repo.insert(photo_id, "image/png", b"test")

    await repo.update(photo_id, "image/jpeg", b"updated")
    assert await repo.get(photo_id) == PhotoRecord("image/jpeg", b"updated")

    await repo.delete(photo_id)
    assert await repo.get(photo_id) is None

    with pytest.raises(PhotoNotFound):
        await repo.delete(photo_id)

    with pytest.raises(PhotoNotFound):
        await repo.update(photo_id, "image/png", b"missing")
