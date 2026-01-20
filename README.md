# Amazing Books – Microservices Application

## Project Overview
Amazing Books is a microservices-based library management system built using Spring Boot and Spring Cloud.  
The application allows managing books, issuing and returning books, and monitoring system health using modern observability tools.

This project demonstrates:
- Microservices architecture
- API Gateway routing
- Service discovery
- Inter-service communication using Feign
- Resilience patterns (Circuit Breaker, Retry)
- Dockerized deployment
- Monitoring with Prometheus and Grafana
- API documentation using Swagger (OpenAPI)

---

## Architecture
Client requests are routed through an API Gateway to backend microservices.

Client
|
API Gateway
|
+---- Book Service (bookms)
|
+---- Issue Service (issuerms)
---

## Services

| Service | Description |
|-------|------------|
| discovery-server | Eureka service registry |
| api-gateway | Central routing and entry point |
| bookms | Manages books and inventory |
| issuerms | Manages book issuing and returning |

---

## Technology Stack
- Java 11
- Spring Boot
- Spring Cloud (Eureka, Gateway, OpenFeign)
- Spring Data JPA
- Resilience4j
- H2 Database
- Docker & Docker Compose
- Prometheus
- Grafana
- Swagger / OpenAPI

---

## API Endpoints

### Book Service (via Gateway)
Base URL: {{gatewayUrl}}/bookms/api/books

| Method | Endpoint | Description |
|------|--------|------------|
| GET | /api/books | Get all books |
| GET | /api/books/{isbn} | Get book by ISBN |
| POST | /api/books | Create a book |
| PUT | /api/books/{isbn} | Update a book |
| DELETE | /api/books/{isbn} | Delete a book |
| POST | /api/books/{isbn}/issue | Issue copies |
| POST | /api/books/{isbn}/return | Return copies |

---

### Issue Service (via Gateway)
Base URL: {{gatewayUrl}}/issuerms/api/issues

| Method | Endpoint | Description |
|------|--------|------------|
| GET | /api/issues | Get all issues |
| POST | /api/issues | Issue a book |
| DELETE | /api/issues?id={id} | Cancel an issue |
| GET | /api/issues/customer/{custId} | Get issues by customer |
| DELETE | /api/issues/book/{isbn} | Delete all issues for a book |
| DELETE | /api/issues/{issueId} | Delete issue by ID |

---

## Error Handling
The application returns meaningful HTTP responses:

| Scenario | Status |
|--------|-------|
| Book not found | 404 |
| Not enough copies | 400 |
| Invalid request | 400 |
| Book service unavailable | 503 |
| Delete book with issued copies | 409 |
| No issues found | 404 |

---

## Resilience
- Circuit Breaker using Resilience4j
- Retry mechanism for transient failures
- Graceful handling when dependent services are down

---

## Swagger API Documentation
Swagger UI is enabled for both services:

- Book Service:  
  `http://localhost:8081/swagger-ui.html`

- Issue Service:  
  `http://localhost:8082/swagger-ui.html`

---

## Monitoring

### Actuator Endpoints
/actuator/health
/actuator/prometheus

### Prometheus
- Scrapes metrics from gateway and services

### Grafana
- Dashboards display:
    - Request metrics
    - JVM metrics
    - Circuit breaker states

---

## Docker Usage

### Build and Run
```bash
docker-compose build
docker-compose up

### Restart Services
docker-compose restart bookms
docker-compose restart issuerms

###Stop All Containers
docker-compose down


