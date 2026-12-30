from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_file=None,
        extra="ignore",
        case_sensitive=False,
    )

    photo_db_0_dsn: str = (
        "postgresql+asyncpg://postgres:postgres@localhost:5433/photos_0"
    )
    photo_db_1_dsn: str = (
        "postgresql+asyncpg://postgres:postgres@localhost:5433/photos_1"
    )
    photo_db_2_dsn: str = (
        "postgresql+asyncpg://postgres:postgres@localhost:5433/photos_2"
    )
    photo_db_3_dsn: str = (
        "postgresql+asyncpg://postgres:postgres@localhost:5433/photos_3"
    )
    grpc_port: int = 9090


@lru_cache
def get_settings() -> Settings:
    return Settings()
