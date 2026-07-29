# Offline bKash via Bluetooth Mesh - Demo Backend

This project is a proof-of-concept backend for enabling bKash transactions offline using a Bluetooth Mesh network. It simulates a resilient, decentralized method of transmitting transaction packets across devices without internet connectivity until they reach a "bridge node" that has an active internet connection.

## Features

- **Mesh Network Simulator**: Built-in API endpoints to simulate devices, inject packets into the mesh, gossip packets between nodes, and flush them to the server.
- **Bridge Ingestion Endpoint**: The primary production endpoint where internet-connected bridge nodes upload captured mesh packets.
- **Idempotency Handling**: Robust mechanism to prevent duplicate transactions if multiple bridge nodes upload the same transaction packet simultaneously.
- **Packet Freshness Validation**: Rejects replayed or stale packets beyond a configurable TTL (Time-To-Live).
- **Hybrid Encryption**: Uses RSA-OAEP for encrypting AES-256-GCM session keys to ensure packet contents remain secure across the mesh network.
- **In-Memory Database**: Uses an embedded H2 database for zero-setup execution and testing.
- **Demo Dashboard**: Integrated Thymeleaf-based UI to view simulated mesh state, accounts, and live transactions.

## Technologies Used
- **Java 21**
- **Spring Boot 3.3.5** (Web, Data JPA, Thymeleaf, Validation)
- **H2 Database** (In-memory)
- **Maven** for build and dependency management

## Prerequisites
- Java 21 or higher
- Maven 3.6+ (Optional, project includes `mvnw` wrapper)

## Running the Application

To run the application locally without any setup:



# On Windows
 ....bash
./mvnw.cmd spring-boot:run
```

The server will start on `http://localhost:8080`.

## Endpoints Overview

### Public Key API
- `GET /api/server-key`: Allows sender phones to fetch the server's RSA public key for packet encryption.

### Demo & Simulator APIs
- `POST /api/demo/send`: Simulate a sender creating a packet and injecting it into the mesh.
- `GET /api/mesh/state`: View the state of all virtual devices in the mesh.
- `POST /api/mesh/gossip`: Simulate a single round of Bluetooth broadcasting between devices.
- `POST /api/mesh/flush`: Simulate bridge nodes finding an internet connection and concurrently uploading held packets.
- `POST /api/mesh/reset`: Clear the simulated mesh and idempotency cache.

### Bridge Ingestion API (Production)
- `POST /api/bridge/ingest`: The main endpoint for internet-connected nodes to push offline mesh packets to the bKash servers.

### View Endpoints
- `GET /api/accounts`: List all registered accounts and balances.
- `GET /api/transactions`: View the latest 20 settled transactions.

## Accessing the H2 Console
The application uses an in-memory database. You can inspect tables and data by visiting:
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:bkashmesh`
- **Username**: `sa`
- **Password**: *(leave blank)*

## Security & Concurrency
A primary focus of this demo is handling edge cases inherent to mesh networks:
- **Concurrent duplicate uploads**: Solved via `IdempotencyService` that remembers processed packet hashes.
- **Replay attacks**: Packets are cryptographically signed and have an enforced max age (TTL).


