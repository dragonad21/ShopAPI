COMPOSE        := docker compose
COMPOSE_FILE   := docker-compose.yml
.DEFAULT_GOAL := up

check-docker:
	@docker info >/dev/null 2>&1 || { echo "Docker не запущен: open -a Docker"; exit 1; }

build-images: check-docker
	$(COMPOSE) -f $(COMPOSE_FILE) build backend auth-service photo-service

keys:
	@mkdir -p secrets
	@if [ ! -f secrets/jwt-access-private.pem ]; then \
		openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 \
			-out secrets/jwt-access-private.pem; \
		chmod 600 secrets/jwt-access-private.pem; \
		echo "Сгенерирован приватный ключ JWT: secrets/jwt-access-private.pem"; \
	fi
	@if [ ! -f secrets/jwt-access-public.pem ]; then \
		openssl pkey -in secrets/jwt-access-private.pem -pubout \
			-out secrets/jwt-access-public.pem; \
	fi

up: build-images certs keys
	$(COMPOSE) -f $(COMPOSE_FILE) up -d --force-recreate backend auth-service photo-service
	$(COMPOSE) -f $(COMPOSE_FILE) up -d
	@echo "Перезапуск nginx для сброса кеша IP..."
	$(COMPOSE) -f $(COMPOSE_FILE) restart nginx

down:
	$(COMPOSE) -f $(COMPOSE_FILE) down

logs:
	$(COMPOSE) -f $(COMPOSE_FILE) logs -f

ps:
	$(COMPOSE) -f $(COMPOSE_FILE) ps

backend-rebuild: check-docker
	$(COMPOSE) -f $(COMPOSE_FILE) build backend
	$(COMPOSE) -f $(COMPOSE_FILE) up -d --force-recreate backend backend-ro-1 backend-ro-2
	$(COMPOSE) -f $(COMPOSE_FILE) restart nginx

auth-rebuild: check-docker
	$(COMPOSE) -f $(COMPOSE_FILE) build auth-service
	$(COMPOSE) -f $(COMPOSE_FILE) up -d --force-recreate auth-service

photo-rebuild: check-docker
	$(COMPOSE) -f $(COMPOSE_FILE) build photo-service
	$(COMPOSE) -f $(COMPOSE_FILE) up -d --force-recreate photo-service

nginx-reload:
	$(COMPOSE) -f $(COMPOSE_FILE) restart nginx

test-backend:
	cd $(BACKEND_DIR) && ./gradlew test

certs:
	@if [ ! -f nginx/certs/cert.crt ] || [ ! -f nginx/certs/cert.key ]; then \
		mkdir -p nginx/certs; \
		openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
			-keyout nginx/certs/cert.key \
			-out nginx/certs/cert.crt \
			-subj "/C=RU/ST=Tatarstan/L=Kazan/O=ShopAPI/CN=localhost"; \
	fi

.PHONY: check-docker build-images up down logs ps backend-rebuild auth-rebuild photo-rebuild nginx-reload certs keys