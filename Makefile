.PHONY: all up down clean seed logs help

COMPOSE     := docker compose
DB_CONTAINER := ecoclean-db
DB_USER     := ecoclean
DB_NAME     := ecoclean

# ─── Default target ────────────────────────────────────────────────────────────
all: env-check up wait-db wait-schema seed
	@echo ""
	@echo "  EcoCLean is up and running!"
	@echo ""
	@echo "  Frontend  →  http://localhost:5173"
	@echo "  Backend   →  http://localhost:8080"
	@echo "  Database  →  localhost:5434  (db: $(DB_NAME), user: $(DB_USER))"
	@echo ""
	@echo "  Run 'make logs' to tail all container logs."
	@echo "  Run 'make down' to stop."
	@echo ""

# ─── Environment ───────────────────────────────────────────────────────────────
env-check:
	@if [ ! -f .env ]; then \
		cp .env.example .env; \
		echo ""; \
		echo "  [!] .env not found — created from .env.example."; \
		echo "      Review it before proceeding."; \
		echo ""; \
	fi

# ─── Containers ────────────────────────────────────────────────────────────────
up:
	@echo "Building and starting containers..."
	@$(COMPOSE) up --build -d

down:
	@$(COMPOSE) down
	@echo "All containers stopped."

clean:
	@$(COMPOSE) down -v
	@echo "All containers and data volumes removed."

logs:
	@$(COMPOSE) logs -f

# ─── Database ──────────────────────────────────────────────────────────────────
wait-db:
	@printf "Waiting for database"
	@until docker exec $(DB_CONTAINER) pg_isready -U $(DB_USER) -q 2>/dev/null; do \
		printf "."; sleep 1; \
	done
	@echo " ready."

wait-schema:
	@printf "Waiting for backend to create schema"
	@until docker exec $(DB_CONTAINER) psql -U $(DB_USER) -d $(DB_NAME) \
		-c "SELECT 1 FROM information_schema.tables WHERE table_name='junk'" \
		2>/dev/null | grep -q "1 row"; do \
		printf "."; sleep 3; \
	done
	@echo " done."

seed:
	@echo "Seeding database..."
	@docker exec -i $(DB_CONTAINER) psql -U $(DB_USER) -d $(DB_NAME) < seed.sql
	@echo "Database seeded."

# ─── Help ──────────────────────────────────────────────────────────────────────
help:
	@echo ""
	@echo "Usage: make [target]"
	@echo ""
	@echo "  make          Full setup: build, start, and seed (default)"
	@echo "  make down     Stop all containers"
	@echo "  make clean    Stop containers and wipe all data volumes"
	@echo "  make seed     Re-run database seed (idempotent)"
	@echo "  make logs     Tail all container logs"
	@echo "  make help     Show this message"
	@echo ""
