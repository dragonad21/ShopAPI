import logging
import os
import random
import signal
import sys
import time
from datetime import datetime, timezone

from db import DatabaseClient
from kafka_producer import EventKafkaProducer

logging.basicConfig(
    level=os.getenv("LOG_LEVEL", "INFO"),
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
    stream=sys.stdout,
)
logger = logging.getLogger("EventGeneratorService")

running = True


def handle_shutdown(signum, frame):
    global running
    logger.info("Получен сигнал %s, завершаем работу...", signum)
    running = False


def generate_updated_attributes(product: dict) -> dict:
    """Генерирует новую стоимость и остаток на основе текущих значений товара."""
    old_price = float(product["price"])
    old_stock = int(product["available_stock"])

    price_factor = random.uniform(0.8, 1.2)
    new_price = round(max(1.0, old_price * price_factor), 2)

    stock_delta = random.randint(-5, 10)
    new_stock = max(0, old_stock + stock_delta)

    return {
        "productId": str(product["id"]),
        "price": new_price,
        "availableStock": new_stock,
    }


def main():
    signal.signal(signal.SIGINT, handle_shutdown)
    signal.signal(signal.SIGTERM, handle_shutdown)

    interval_sec = float(os.getenv("EVENT_INTERVAL_SEC", "5"))

    db = DatabaseClient()
    producer = EventKafkaProducer()

    try:
        db.connect()
        producer.connect()

        logger.info("Сервис запущен. Интервал генерации: %.1f сек.", interval_sec)

        while running:
            product = db.get_random_product()

            if product is None:
                logger.warning("В БД не найдено товаров. Повтор через %.1f сек.", interval_sec)
            else:
                event = generate_updated_attributes(product)
                producer.send_event(product_id=product["id"], payload=event)

            slept = 0.0
            while running and slept < interval_sec:
                step = min(0.5, interval_sec - slept)
                time.sleep(step)
                slept += step
    finally:
        producer.close()
        db.close()
        logger.info("EventGeneratorService остановлен")


if __name__ == "__main__":
    main()