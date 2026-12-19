# Product Search Service

A RESTful Product Search Service built with **Java, Spring Boot, Spring Data Elasticsearch, and Docker**.

This project demonstrates how to integrate Elasticsearch with Spring Boot to build a powerful search engine that supports product indexing, full-text search, filtering, sorting, and pagination.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Elasticsearch Concepts](#elasticsearch-concepts)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Docker Setup](#docker-setup)
- [API Endpoints](#api-endpoints)
- [Sample Requests](#sample-requests)
- [Elasticsearch Queries](#elasticsearch-queries)
- [Future Improvements](#future-improvements)

---

## Overview

Product Search Service is a backend application designed to provide efficient product searching and management using Elasticsearch.

Unlike traditional relational database queries, Elasticsearch provides advanced full-text search capabilities, relevance scoring, and flexible filtering.

The application uses Spring Boot to expose REST APIs and Spring Data Elasticsearch to interact with the Elasticsearch cluster.

### Main Use Cases

- Searching products by name and description.
- Finding products by brand or category.
- Filtering products by availability and price.
- Sorting search results.
- Managing product documents.
- Supporting advanced search queries.

---

## Architecture

The application follows a layered architecture:

```text
                 Client
                   |
                   v
          REST API Controller
                   |
                   v
              Service Layer
                   |
                   v
          Elasticsearch Repository
                   |
                   v
             Elasticsearch
                   |
                   v
               Products
                  Index
```

### Main Components

| Component | Responsibility |
|---|---|
| Controller | Exposes REST endpoints |
| Service | Implements business logic |
| Repository | Handles Elasticsearch operations |
| Document | Defines the product document structure |
| Elasticsearch | Stores and searches product documents |

---

## Technologies

| Technology | Purpose |
|---|---|
| Java 17 | Programming Language |
| Spring Boot | Backend Framework |
| Spring Data Elasticsearch | Elasticsearch Integration |
| Elasticsearch | Search and Analytics Engine |
| Kibana | Data Visualization and Management |
| Docker | Containerization |
| Docker Compose | Local Environment Management |
| Maven | Dependency Management |
| Lombok | Boilerplate Code Reduction |
| Postman | API Testing |

---

## Project Structure

```text
product-search-service/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/ragheb/elasticsearch/
│       │       │
│       │       ├── controller/
│       │       │   └── ProductSearchController.java
│       │       │
│       │       ├── service/
│       │       │   ├── ProductService.java
│       │       │   ├── ProductServiceImpl.java
│       │       │   └── ProductSearchService.java
│       │       │
│       │       ├── repository/
│       │       │   └── ProductRepository.java
│       │       │
│       │       ├── document/
│       │       │   └── ProductDocument.java
│       │       │
│       │       ├── dto/
│       │       │   └── ProductSearchRequest.java
│       │       │
│       │       └── ProductSearchApplication.java
│       │
│       └── resources/
│           └── application.yml
│
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## Elasticsearch Concepts

The project demonstrates the following Elasticsearch fundamentals:

### 1. Cluster and Nodes

Understanding Elasticsearch distributed architecture and how multiple nodes work together.

### 2. Indices and Documents

- Index: A collection of related documents.
- Document: A JSON-based data record.
- Field: An individual property inside a document.

### 3. Mapping

Defining field types:

- `text`
- `keyword`
- `long`
- `double`
- `boolean`
- `date`

### 4. Inverted Index

Understanding how Elasticsearch indexes terms to provide efficient full-text searching.

### 5. Analyzers

Understanding tokenization, lowercase filters, and text analysis.

### 6. Shards and Replicas

Understanding data distribution, scalability, and availability.

---

## Features

### Product Management

- Create product documents.
- Retrieve products by ID.
- Retrieve all products.
- Delete products.

### Search Capabilities

- Full-text search using Match Query.
- Exact matching using Term Query.
- Search by brand.
- Search by category.
- Filter by price range.
- Filter by product availability.
- Fuzzy search for spelling mistakes.

### Advanced Search

- Dynamic filtering.
- Multiple search conditions.
- Boolean queries.
- Sorting.
- Pagination.
- Search relevance scoring.

### Analytics

- Category-based aggregations.
- Average product price.
- Maximum product price.

---

## Prerequisites

Make sure you have the following installed:

- JDK 17 or compatible Java version.
- Maven.
- Docker.
- Docker Compose.
- Postman (optional).

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/raghebelsaidi4/spring-devops-toutorial.git

cd product-search-service
```

### 2. Configure Elasticsearch

Update `application.yml`:

```yaml
spring:
  application:
    name: product-search-service

  elasticsearch:
    uris: http://localhost:9200
```

### 3. Start the Application

```bash
mvn spring-boot:run
```

---

## Docker Setup

The project uses Docker Compose to run Elasticsearch and Kibana.

### docker-compose.yml

```yaml
services:

  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.17.0
    container_name: elasticsearch
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
      - ES_JAVA_OPTS=-Xms1g -Xmx1g
    ports:
      - "9200:9200"
    volumes:
      - elasticsearch_data:/usr/share/elasticsearch/data

  kibana:
    image: docker.elastic.co/kibana/kibana:8.17.0
    container_name: kibana
    environment:
      - ELASTICSEARCH_HOSTS=http://elasticsearch:9200
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch

volumes:
  elasticsearch_data:
```

Start the containers:

```bash
docker compose up -d
```

Check Elasticsearch:

```text
http://localhost:9200
```

Access Kibana:

```text
http://localhost:5601
```

> **Note:** Security is disabled in this local development configuration only. Production deployments must enable authentication, TLS, and appropriate access controls.

---

## API Endpoints

Base URL:

```text
http://localhost:8080/api/v1/products
```

| Method | Endpoint | Description |
|---|---|---|
| POST | `/` | Create a product |
| GET | `/{id}` | Get product by ID |
| GET | `/` | Get all products |
| GET | `/search?keyword={keyword}` | Search products by name |
| GET | `/brand/{brand}` | Find products by brand |
| GET | `/category/{category}` | Find products by category |
| DELETE | `/{id}` | Delete a product |
| POST | `/advanced-search` | Advanced product search |

---

## Sample Requests

### 1. Create Product

**POST** `/api/v1/products`

Request Body:

```json
{
  "id": "101",
  "name": "Samsung Galaxy S25 Ultra",
  "brand": "Samsung",
  "description": "Premium Android smartphone",
  "category": "Smartphones",
  "price": 1200,
  "available": true
}
```

### 2. Search Products

**GET**

```http
/api/v1/products/search?keyword=Samsung
```

### 3. Search by Brand

**GET**

```http
/api/v1/products/brand/Samsung
```

### 4. Search by Category

**GET**

```http
/api/v1/products/category/Smartphones
```

### 5. Advanced Search

**POST**

```http
/api/v1/products/advanced-search
```

Request Body:

```json
{
  "keyword": "Samsung Galaxy",
  "brand": "Samsung",
  "category": "Smartphones",
  "minPrice": 500,
  "maxPrice": 1500,
  "available": true,
  "page": 0,
  "size": 10,
  "sortBy": "price",
  "direction": "ASC"
}
```

---

## Elasticsearch Queries

The project explores several Elasticsearch Query DSL operations.

### Match Query

Full-text search:

```json
{
  "query": {
    "match": {
      "name": "Samsung Galaxy"
    }
  }
}
```

### Term Query

Exact matching:

```json
{
  "query": {
    "term": {
      "brand": "Samsung"
    }
  }
}
```

### Range Query

Price filtering:

```json
{
  "query": {
    "range": {
      "price": {
        "gte": 500,
        "lte": 1500
      }
    }
  }
}
```

### Bool Query

Combining multiple conditions:

```json
{
  "query": {
    "bool": {
      "must": [
        {
          "match": {
            "name": "Samsung"
          }
        }
      ],
      "filter": [
        {
          "term": {
            "available": true
          }
        },
        {
          "range": {
            "price": {
              "gte": 500,
              "lte": 1500
            }
          }
        }
      ]
    }
  }
}
```

---

## Future Improvements

The following features can be added to extend the project:

- [ ] Custom Elasticsearch Mapping and Analyzers.
- [ ] Autocomplete and Search Suggestions.
- [ ] Fuzzy Search Optimization.
- [ ] Advanced Aggregations.
- [ ] Search Highlighting.
- [ ] Search After Pagination.
- [ ] PostgreSQL Integration.
- [ ] Kafka-based Data Synchronization.
- [ ] Transactional Outbox Pattern.
- [ ] Centralized Logging using ELK Stack.
- [ ] Unit and Integration Testing.
- [ ] Elasticsearch Security Configuration.
- [ ] Production Deployment using Docker.

---

## Learning Objectives

By completing this project, you will gain practical experience with:

- Elasticsearch fundamentals and distributed architecture.
- Full-text search and inverted indexing.
- Mapping and analyzers.
- Elasticsearch Query DSL.
- Spring Data Elasticsearch.
- Building RESTful search APIs.
- Advanced filtering and pagination.
- Search relevance and aggregations.
- Integrating Elasticsearch into Spring Boot applications.

---

## Author

**Ragheb ElGhreeb Elsaedy**

Java Backend Developer

**Technologies:** Java, Spring Boot, Elasticsearch, Docker, PostgreSQL, Kafka.

---

*Built as a practical learning project to explore Elasticsearch integration with Spring Boot.*
