# PhishGuard: Phishing URL Detection & Secure Threat Intelligence Sharing

A full-stack web application that classifies URLs as **legitimate** or **phishing** using a Random Forest machine learning model, and records detected threats in a **SHA-256 hash-linked ledger** so the threat history is tamper-evident.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![React](https://img.shields.io/badge/React-Vite-blue)
![MySQL](https://img.shields.io/badge/MySQL-8-informational)
![Weka](https://img.shields.io/badge/ML-Weka%20Random%20Forest-lightgrey)

---

## Table of Contents

1. [Overview](#overview)
2. [Key Features](#key-features)
3. [System Architecture](#system-architecture)
4. [Tech Stack](#tech-stack)
5. [Machine Learning Model](#machine-learning-model)
6. [Hash-Linked Threat Ledger](#hash-linked-threat-ledger)
7. [Project Structure](#project-structure)
8. [Getting Started](#getting-started)
9. [API Endpoints](#api-endpoints)
10. [Screenshots](#screenshots)
11. [Limitations & Future Work](#limitations--future-work)
12. [Author](#author)

---

## Overview

Phishing URLs imitate trusted websites to steal credentials and personal data. PhishGuard analyses a submitted URL, extracts **20 URL-based features**, and uses a trained Random Forest classifier to predict whether the URL is safe or malicious. Every confirmed threat is appended to a hash-linked ledger, and all scans are stored for review on a dashboard.

## Key Features

- **Real-time URL scanning** with a phishing / legitimate verdict and probability score
- **20 extracted URL features** displayed alongside each result for transparency
- **Scan history** persisted for later review
- **Threat statistics** dashboard (totals, phishing vs. legitimate counts)
- **Tamper-evident threat ledger** where each record is linked to the previous one with SHA-256
- **Ledger verification** to detect any modification of stored threat records
- **RESTful backend** cleanly separated from the React frontend

## System Architecture

```
┌──────────────────┐   REST / JSON   ┌─────────────────────────────┐
│  React Dashboard │ ──────────────► │  Spring Boot Backend        │
│  (Vite)          │ ◄────────────── │                             │
└──────────────────┘                 │  ├─ Feature Extractor (20)  │
                                     │  ├─ Weka Random Forest      │
                                     │  ├─ Scan History Service    │──► MySQL
                                     │  └─ Hash-Linked Ledger      │──► JSON store
                                     └─────────────────────────────┘
```

**Request flow:** URL submitted → features extracted → Random Forest predicts → result returned and saved to scan history → if phishing, a block is appended to the ledger.

## Tech Stack

| Layer       | Technology                                   |
|-------------|----------------------------------------------|
| Frontend    | React.js, Vite, CSS                          |
| Backend     | Java, Spring Boot, REST APIs                 |
| ML          | Weka (Random Forest)                         |
| Database    | MySQL (scan history)                         |
| Ledger      | SHA-256 hash chain, JSON storage             |
| Tools       | Git, GitHub, Maven, Postman                  |

## Machine Learning Model

| Item            | Detail                                              |
|-----------------|-----------------------------------------------------|
| Algorithm       | Random Forest (Weka)                                |
| Input features  | 20 URL-based features                               |
| Dataset         | [dataset name and size, e.g. 10,000 URLs]           |
| Train/Test split| [e.g. 80% / 20%]                                    |
| Trained model   | `phishguard-backend/data/random_forest.model`       |

**Performance on the test set**

| Metric    | Score  |
|-----------|--------|
| Accuracy  | 84.54% |
| Precision | 85.00% |
| Recall    | 83.82% |
| F1-score  | 84.41% |

**Why Random Forest:** it handles mixed numeric and binary URL features well, resists overfitting through ensemble averaging, and needs little feature scaling.

### Extracted Features (examples)

URL length, number of dots, presence of `@` symbol, use of IP address instead of a domain, number of hyphens, HTTPS usage, number of subdomains, presence of suspicious keywords, and similar lexical indicators. *(Replace with your exact list of 20.)*

## Hash-Linked Threat Ledger

Detected phishing threats are stored as blocks in `data/blockchain.json`. Each block contains:

```json
{
  "index": 1,
  "timestamp": "2026-12-01T10:30:00",
  "url": "http://example-phish.com",
  "previousHash": "<hash of previous block>",
  "hash": "<SHA-256 of this block's contents + previousHash>"
}
```

Because every block includes the previous block's hash, changing any past record invalidates all later hashes, which makes tampering detectable.

> **Note:** This is a single-node, hash-linked ledger intended to demonstrate tamper evidence. It is not a distributed blockchain with consensus or peer-to-peer networking.

## Project Structure

```
Phishing-url-detection/
├── phishguard-backend/
│   ├── src/main/java/...        # Controllers, services, models
│   ├── data/
│   │   ├── random_forest.model  # Trained Weka model
│   │   ├── blockchain.json      # Hash-linked threat ledger
│   │   └── scan-history.json    # Scan records
│   └── pom.xml
├── phishguard-frontend/
│   ├── src/                     # React components and pages
│   ├── public/
│   └── package.json
└── README.md
```

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+ and npm
- MySQL 8+

### 1. Clone the repository

```bash
git clone https://github.com/magisha/Phishing-url-detection.git
cd Phishing-url-detection
```

### 2. Set up the database

```sql
CREATE DATABASE phishguard;
```

### 3. Configure and run the backend

Open `phishguard-backend/src/main/resources/application.properties` and set your credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/phishguard
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

Then start the server:

```bash
cd phishguard-backend
mvn spring-boot:run
```

The API runs at `http://localhost:8080`.

### 4. Run the frontend

```bash
cd phishguard-frontend
npm install
npm run dev
```

The dashboard runs at `http://localhost:5173`.

## API Endpoints

> Update the paths below to match your controllers.

| Method | Endpoint            | Description                                   |
|--------|---------------------|-----------------------------------------------|
| POST   | `/api/scan`         | Scan a URL and return the prediction          |
| GET    | `/api/history`      | Retrieve scan history                         |
| GET    | `/api/stats`        | Retrieve threat statistics                    |
| GET    | `/api/ledger`       | Retrieve the hash-linked threat ledger        |
| GET    | `/api/ledger/verify`| Verify the integrity of the ledger            |

**Example request**

```bash
curl -X POST http://localhost:8080/api/scan \
  -H "Content-Type: application/json" \
  -d '{"url": "http://secure-login-verify.example.com"}'
```

**Example response**

```json
{
  "url": "http://secure-login-verify.example.com",
  "prediction": "PHISHING",
  "probability": 0.91
}
```

## Screenshots

Add screenshots to a `screenshots/` folder and link them here:

```
![Dashboard](screenshots/dashboard.png)
![Scan Result](screenshots/scan-result.png)
```

## Limitations & Future Work

- Model accuracy (84.54%) can be improved with a larger dataset and additional content-based or WHOIS/DNS features
- Replace the single-node ledger with a distributed ledger for multi-party threat sharing
- Add user authentication and role-based access
- Integrate live threat feeds such as PhishTank
- Provide a browser extension for real-time protection
- Containerize the application with Docker

## Author

**Magiisha Mugeshvarmaa**
B.Tech Information Technology, New Prince Shri Bhavani College of Engineering and Technology, Chennai
[GitHub](https://github.com/magisha) · magiishamugesvarmaa@gmail.com
