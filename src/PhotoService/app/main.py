import asyncio
import logging

import grpc
from proto import photo_pb2_grpc

from app.config import get_settings
from app.db import create_engines
from app.grpc_handlers import PhotoServiceHandler
from app.repository import PhotoRepository

logger = logging.getLogger(__name__)

HOST = "[::]"


async def serve() -> None:
    settings = get_settings()
    port = settings.grpc_port
    engines = create_engines(settings)
    repository = PhotoRepository(engines)

    server = grpc.aio.server()
    photo_pb2_grpc.add_PhotoServiceServicer_to_server(
        PhotoServiceHandler(repository),
        server,
    )
    server.add_insecure_port(f"{HOST}:{port}")

    await server.start()
    logger.info("PhotoService gRPC server started on port %s", port)

    try:
        await server.wait_for_termination()
    finally:
        await server.stop(grace=5)
        for engine in engines:
            await engine.dispose()


if __name__ == "__main__":
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(name)s: %(message)s",
    )
    try:
        asyncio.run(serve())
    except KeyboardInterrupt:
        logger.info("PhotoService stopped")
