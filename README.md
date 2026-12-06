# E-Invoicing Compliance Hub

Spring Boot microservices (gateway, invoice-ingest, orchestrator, adapter-sg) with MySQL, Kafka,
Redis, Flyway and Resilience4j, plus a WireMock fake tax authority.

Run order: MySQL, Kafka, Redis, WireMock (mock-authority/), then invoice-ingest, orchestrator,
adapter-sg, gateway (`mvn spring-boot:run` in each). Then `./demo.sh`.