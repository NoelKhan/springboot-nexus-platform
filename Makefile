.PHONY: all build test lint clean infra-up infra-down dev help

MAVEN := mvn
COMPOSE := docker compose

# ─────────────────────────────────────────────────────────
# DEFAULT
# ─────────────────────────────────────────────────────────
all: build

help:
	@echo "Nexus Platform — Makefile targets"
	@echo ""
	@echo "  build         Build all Maven modules (skip tests)"
	@echo "  test          Run all tests (Testcontainers required)"
	@echo "  lint          Run checkstyle + SpotBugs"
	@echo "  clean         Clean all build artifacts"
	@echo ""
	@echo "  infra-up      Start all Docker infrastructure"
	@echo "  infra-down    Stop all Docker infrastructure"
	@echo "  infra-logs    Tail infrastructure logs"
	@echo ""
	@echo "  config-start  Start Config Server"
	@echo "  registry-start Start Eureka Registry"
	@echo "  dev           Start all services in order"
	@echo ""
	@echo "  ollama-pull   Pull default LLM (llama3.2:3b)"
	@echo "  topics-create Create required Kafka topics"

# ─────────────────────────────────────────────────────────
# BUILD
# ─────────────────────────────────────────────────────────
build:
	$(MAVEN) clean package -DskipTests

build-service:
	$(MAVEN) clean package -DskipTests -pl $(SERVICE) -am

test:
	$(MAVEN) verify

test-service:
	$(MAVEN) test -pl $(SERVICE)

lint:
	$(MAVEN) checkstyle:check

clean:
	$(MAVEN) clean
	find . -name "*.log" -delete

# ─────────────────────────────────────────────────────────
# INFRASTRUCTURE
# ─────────────────────────────────────────────────────────
infra-up:
	$(COMPOSE) up -d postgres mongodb redis elasticsearch kafka zookeeper kafka-ui zipkin prometheus grafana
	@echo "Waiting for services to be healthy..."
	@sleep 10
	@make topics-create

infra-down:
	$(COMPOSE) down

infra-logs:
	$(COMPOSE) logs -f

infra-reset:
	$(COMPOSE) down -v
	$(COMPOSE) up -d

# ─────────────────────────────────────────────────────────
# KAFKA TOPICS
# ─────────────────────────────────────────────────────────
topics-create:
	docker exec nexus-kafka kafka-topics \
		--bootstrap-server localhost:9092 --create --if-not-exists \
		--topic nexus.deal.events --partitions 3 --replication-factor 1
	docker exec nexus-kafka kafka-topics \
		--bootstrap-server localhost:9092 --create --if-not-exists \
		--topic nexus.iot.readings --partitions 6 --replication-factor 1
	docker exec nexus-kafka kafka-topics \
		--bootstrap-server localhost:9092 --create --if-not-exists \
		--topic nexus.notifications --partitions 3 --replication-factor 1
	docker exec nexus-kafka kafka-topics \
		--bootstrap-server localhost:9092 --create --if-not-exists \
		--topic nexus.ai.insights --partitions 3 --replication-factor 1

# ─────────────────────────────────────────────────────────
# LOCAL LLM
# ─────────────────────────────────────────────────────────
ollama-start:
	$(COMPOSE) up -d ollama

ollama-pull:
	docker exec nexus-ollama ollama pull llama3.2:3b

# ─────────────────────────────────────────────────────────
# SERVICE STARTUP (in order — start infra first)
# ─────────────────────────────────────────────────────────
config-start:
	cd nexus-config && $(MAVEN) spring-boot:run &

registry-start:
	cd nexus-registry && $(MAVEN) spring-boot:run &

gateway-start:
	cd nexus-gateway && $(MAVEN) spring-boot:run &

dev: config-start
	sleep 5 && make registry-start
	sleep 5 && make gateway-start
	@echo "Infrastructure services started. Start individual services with:"
	@echo "  cd nexus-auth && mvn spring-boot:run"
	@echo "  cd nexus-journal && mvn spring-boot:run"
	@echo "  cd nexus-crm && mvn spring-boot:run"
	@echo "  cd nexus-ai && mvn spring-boot:run"
	@echo "  cd nexus-iot && mvn spring-boot:run"
	@echo "  cd nexus-notify && mvn spring-boot:run"
	@echo "  cd nexus-analytics && mvn spring-boot:run"

# ─────────────────────────────────────────────────────────
# PORTS REFERENCE
# ─────────────────────────────────────────────────────────
ports:
	@echo "Service Ports:"
	@echo "  Config Server  : http://localhost:8888"
	@echo "  Eureka UI      : http://localhost:8761"
	@echo "  API Gateway    : http://localhost:8080"
	@echo "  Auth Service   : http://localhost:8081"
	@echo "  Journal Service: http://localhost:8082"
	@echo "  CRM Service    : http://localhost:8083"
	@echo "  AI Service     : http://localhost:8084"
	@echo "  IoT Service    : http://localhost:8085"
	@echo "  Notify Service : http://localhost:8086"
	@echo "  Analytics Svc  : http://localhost:8087"
	@echo ""
	@echo "Infrastructure:"
	@echo "  PostgreSQL     : localhost:5432"
	@echo "  MongoDB        : localhost:27017"
	@echo "  Redis          : localhost:6379"
	@echo "  Elasticsearch  : http://localhost:9200"
	@echo "  Kafka          : localhost:9092"
	@echo "  Kafka UI       : http://localhost:8090"
	@echo "  Zipkin         : http://localhost:9411"
	@echo "  Prometheus     : http://localhost:9090"
	@echo "  Grafana        : http://localhost:3001 (admin/nexus_secret)"
	@echo "  Ollama         : http://localhost:11434"
