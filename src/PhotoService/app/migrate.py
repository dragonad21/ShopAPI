import asyncio

from sqlalchemy.ext.asyncio import AsyncEngine

from app.config import get_settings
from app.db import create_engines, metadata


async def create_tables(engines: list[AsyncEngine]) -> None:
    for engine in engines:
        async with engine.begin() as conn:
            await conn.run_sync(metadata.create_all)


async def main() -> None:
    engines = create_engines(get_settings())
    try:
        await create_tables(engines)
    finally:
        for engine in engines:
            await engine.dispose()


if __name__ == "__main__":
    asyncio.run(main())
