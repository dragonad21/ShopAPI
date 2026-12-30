from sqlalchemy import (
    BigInteger,
    Column,
    DateTime,
    LargeBinary,
    MetaData,
    Table,
    Text,
    Uuid,
    func,
)
from sqlalchemy.ext.asyncio import AsyncEngine, create_async_engine

from app.config import Settings

metadata = MetaData()

photos = Table(
    "photos",
    metadata,
    Column("id", Uuid(as_uuid=True), primary_key=True),
    Column("content_type", Text, nullable=False),
    Column("size_bytes", BigInteger, nullable=False),
    Column("data", LargeBinary, nullable=False),
    Column(
        "created_at", DateTime(timezone=True), nullable=False, server_default=func.now()
    ),
)


def create_engines(settings: Settings) -> list[AsyncEngine]:
    dsns = (
        settings.photo_db_0_dsn,
        settings.photo_db_1_dsn,
        settings.photo_db_2_dsn,
        settings.photo_db_3_dsn,
    )
    return [create_async_engine(dsn, pool_pre_ping=True) for dsn in dsns]
