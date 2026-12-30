from dataclasses import dataclass
from uuid import UUID

from sqlalchemy import delete, insert, select, update
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncEngine

from app.db import photos
from app.sharding import shard_for


class PhotoAlreadyExists(Exception):
    pass


class PhotoNotFound(Exception):
    pass


@dataclass(frozen=True)
class PhotoRecord:
    content_type: str
    data: bytes


class PhotoRepository:
    def __init__(self, engines: list[AsyncEngine]) -> None:
        if len(engines) != 4:
            raise ValueError("Expected 4 database engines")
        self._engines = engines

    def _engine(self, photo_id: UUID) -> AsyncEngine:
        return self._engines[shard_for(photo_id)]

    async def insert(self, photo_id: UUID, content_type: str, data: bytes) -> None:
        query = insert(photos).values(
            id=photo_id,
            content_type=content_type,
            size_bytes=len(data),
            data=data,
        )
        try:
            async with self._engine(photo_id).begin() as conn:
                await conn.execute(query)
        except IntegrityError as e:
            raise PhotoAlreadyExists(str(photo_id)) from e

    async def get(self, photo_id: UUID) -> PhotoRecord | None:
        query = select(photos.c.content_type, photos.c.data).where(
            photos.c.id == photo_id
        )
        async with self._engine(photo_id).connect() as conn:
            row = (await conn.execute(query)).first()

        if row is None:
            return None

        return PhotoRecord(content_type=row.content_type, data=bytes(row.data))

    async def update(self, photo_id: UUID, content_type: str, data: bytes) -> None:
        query = (
            update(photos)
            .where(photos.c.id == photo_id)
            .values(content_type=content_type, size_bytes=len(data), data=data)
        )
        async with self._engine(photo_id).begin() as conn:
            result = await conn.execute(query)

        if result.rowcount == 0:
            raise PhotoNotFound(str(photo_id))

    async def delete(self, photo_id: UUID) -> None:
        query = delete(photos).where(photos.c.id == photo_id)
        async with self._engine(photo_id).begin() as conn:
            result = await conn.execute(query)

        if result.rowcount == 0:
            raise PhotoNotFound(str(photo_id))
