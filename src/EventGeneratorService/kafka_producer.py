import json
import logging
import os
import time
from kafka import KafkaProducer
from kafka.errors import KafkaError, NoBrokersAvailable

logger = logging.getLogger(__name__)


class EventKafkaProducer:
    def __init__(self):
        servers = os.getenv("KAFKA_BOOTSTRAP_SERVERS", "kafka:9092")
        self.bootstrap_servers = [s.strip() for s in servers.split(",")]
        self.topic = os.getenv("KAFKA_TOPIC", "product-updates")
        self.producer = None

    def connect(self, max_retries: int = 20, delay: int = 3):
        for attempt in range(1, max_retries + 1):
            try:
                self.producer = KafkaProducer(
                    bootstrap_servers=self.bootstrap_servers,
                    key_serializer=lambda k: str(k).encode("utf-8"),
                    value_serializer=lambda v: json.dumps(v, default=str).encode("utf-8"),
                    acks="all",
                    retries=3,
                )
                logger.info(
                    "Успешное подключение к Kafka (%s), топик '%s'",
                    self.bootstrap_servers,
                    self.topic,
                )
                return
            except NoBrokersAvailable as exc:
                logger.warning(
                    "Kafka недоступна (попытка %d/%d): %s",
                    attempt,
                    max_retries,
                    exc,
                )
                time.sleep(delay)

        raise RuntimeError("Не удалось подключиться к Kafka")

    def send_event(self, product_id: int, payload: dict) -> bool:
        if self.producer is None:
            self.connect()

        try:
            future = self.producer.send(
                self.topic,
                key=product_id,
                value=payload,
            )
            record_metadata = future.get(timeout=10)
            logger.info(
                "Событие отправлено в Kafka [topic=%s, partition=%d, offset=%d]: %s",
                record_metadata.topic,
                record_metadata.partition,
                record_metadata.offset,
                payload,
            )
            return True
        except KafkaError as exc:
            logger.error("Ошибка отправки сообщения в Kafka: %s", exc)
            return False

    def close(self):
        if self.producer:
            self.producer.flush()
            self.producer.close()
            logger.info("Kafka producer закрыт")