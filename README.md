# Crypto Wallet API

A containerized RESTful API for managing crypto wallets, assets, and portfolio simulations.

The application runs fully on **Docker Compose** and exposes a simple JSON API for creating wallets, adding assets, retrieving wallet information, and simulating portfolio performance.

---

## 📦 Features

- Create crypto wallets
- Add crypto assets to wallets
- Retrieve wallet details and total balance
- Simulate portfolio performance
- Fully Dockerized with Docker Compose
- OpenAPI 3.1 compatible

---

## 🧰 Tech Stack

- JAVA 21
- H2 Database
- Redis
- Resilience4J

---

## 📁 Run App

1. Please add a valid bear-token in <code>application.yaml</code>. Search for: <code>insert token here</code>
2. Run the following command:
```
docker compose up --build
```
3. Visit: http://localhost:8080

