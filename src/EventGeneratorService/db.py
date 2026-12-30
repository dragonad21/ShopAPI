import logging
import os
import time
import psycopg2
from psycopg2.extras import RealDictCursor

logger = logging.getLogger(__name__)


class DatabaseClient:
    def __init__(self):
        self.database_url = os.getenv("DATABASE_URL")
        self.host = os.getenv("DB_HOST", "postgres")
        self.port = int(os.getenv("DB_PORT", "5432"))
        self.dbname = os.getenv("DB_NAME", "shop")
        self.user = os.getenv("DB_USER", "postgres")
        self.password = os.getenv("DB_PASSWORD", "postgres")
        self.table_name = os.getenv("DB_PRODUCTS_TABLE", "products")
        self.conn = None

    def connect(self, max_retries: int = 15, delay: int = 3):
        for attempt in range(1, max_retries + 1):
            try:
                if self.database_url:
                    self.conn = psycopg2.connect(self.database_url)
                else:
                    self.conn = psycopg2.connect(
                        host=self.host,
                        port=self.port,
                        dbname=self.dbname,
                        user=self.user,
                        password=self.password,
                    )
                self.conn.autocommit = True
                logger.info("Успешное подключение к PostgreSQL")
                return
            except psycopg2.OperationalError as exc:
                logger.warning(
                    "PostgreSQL недоступен (попытка %d/%d): %s",
                    attempt,
                    max_retries,
                    exc,
                )
                time.sleep(delay)

        raise RuntimeError("Не удалось подключиться к PostgreSQL")

    def get_random_product(self) -> dict | None:
        if self.conn is None or self.conn.closed:
            self.connect()

        query = f"""
            SELECT id, name, price, available_stock
            FROM {self.table_name}
            ORDER BY RANDOM()
            LIMIT 1;
        """
        try:
            with self.conn.cursor(cursor_factory=RealDictCursor) as cur:
                cur.execute(query)
                row = cur.fetchone()
                return dict(row) if row else None
        except psycopg2.Error as exc:
            logger.error("Ошибка при запросе к PostgreSQL: %s", exc)
            self.close()
            return None

    def close(self):
        if self.conn and not self.conn.closed:
            self.conn.close()
            logger.info("Соединение с PostgreSQL закрыто")