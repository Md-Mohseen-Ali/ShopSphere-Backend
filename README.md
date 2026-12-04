# ShopSphere — E-Commerce Backend

# E-Commerce REST API

A layered Spring Boot backend for the **ShopSphere** e-commerce platform, built with **Java** and **Spring Boot**.

---

## 📖 Overview

ShopSphere Backend provides the REST APIs and business logic that power the ShopSphere e-commerce platform.

The backend handles authentication, authorization, customer management, product management, cart and wishlist operations, order processing, order tracking, and administrative operations.

The application follows a layered architecture to maintain a clean separation between API controllers, business services, data access, security, and persistence. Product images are explicitly supplied by an administrator as HTTP(S) URLs; the backend does not guess images from external product catalogues.

---

## ✨ Features

### 🔐 Authentication & Security

* 👤 Customer Registration
* 🔑 Secure Login
* 🔐 JWT-based Authentication
* 🛡️ Spring Security
* 👥 Role-based Authorization
* 👨‍💼 Admin Authentication
* 🔒 Protected REST APIs
* 🚪 Secure Logout
* 🔑 Password Management

### 👤 Customer Management

* Customer Registration
* Customer Login
* Customer Profile Management
* Account Management
* Customer Data Validation

### 🛍️ Product Management

* 📦 Product Creation
* ✏️ Product Updates
* 🗑️ Product Deletion
* 🔍 Product Retrieval
* 🔎 Product Search
* 🏷️ Category Management
* 📊 Product Availability Management

### ❤️ Wishlist

* Add Product to Wishlist
* Remove Product from Wishlist
* View Wishlist
* Wishlist Validation

### 🛒 Shopping Cart

* Add Products to Cart
* Update Cart Quantity
* Remove Products from Cart
* View Cart
* Cart Total Calculation
* Stock Validation

### 📦 Order Management

* Create Orders
* Order Processing
* Order History
* Order Details
* Order Status Management
* Order Tracking
* Simulated payment attempts (not a real payment gateway)
* Browsing-history/category-based product suggestions (rule-based, not ML)
* Order Validation

### 👨‍💼 Administration

* 📊 Admin Operations
* 👥 Customer Management
* 📦 Product Management
* 🏷️ Category Management
* 📋 Order Management
* 🔐 Role-based Admin Authorization

### 🖼️ Product Image Handling

* Admin-managed image URL on product create/edit
* HTTP(S) URL validation
* Frontend fallback image when a remote image cannot load
* Remote URL availability and visual correctness still require catalogue QA

### 🛡️ Backend Quality

* RESTful API Design
* Layered Architecture
* DTO-based API Communication
* Global Exception Handling
* Request Validation
* Centralized API Error Handling
* Secure Password Handling
* Database Transaction Management

---

## 🛠️ Tech Stack

| Technology      | Purpose                              |
| --------------- | ------------------------------------ |
| Java            | Backend Programming Language         |
| Spring Boot     | Backend Framework                    |
| Spring Web      | REST API Development                 |
| Spring Security | Authentication & Authorization       |
| JWT             | Token-based Authentication           |
| Hibernate / JPA | ORM and Persistence                  |
| Oracle Database | Relational Database                  |
| Maven           | Dependency Management and Build Tool |
| Lombok          | Boilerplate Code Reduction           |
| REST API        | Frontend-Backend Communication       |

---

## 🏗️ Application Architecture

ShopSphere follows a layered backend architecture:

```text
Client / React Frontend
        │
        ▼
REST Controllers
        │
        ▼
Service Layer
        │
        ▼
Repository Layer
        │
        ▼
Hibernate / JPA
        │
        ▼
Oracle Database
```

Security is applied across the request flow:

```text
HTTP Request
     │
     ▼
JWT Authentication Filter
     │
     ▼
Spring Security
     │
     ▼
Authorization
     │
     ▼
Controller
     │
     ▼
Service
     │
     ▼
Repository
     │
     ▼
Oracle Database
```

---

## 📁 Project Structure

```text
src/
│
├── main/
│   │
│   ├── java/
│   │   └── com/
│   │       └── shopsphere/
│   │
│   │           ├── config/
│   │           │
│   │           ├── controller/
│   │           │
│   │           ├── dto/
│   │           │
│   │           ├── entity/
│   │           │
│   │           ├── exception/
│   │           │
│   │           ├── repository/
│   │           │
│   │           ├── security/
│   │           │
│   │           ├── service/
│   │           │
│   │           └── ShopSphereApplication.java
│   │
│   └── resources/
│       ├── application.properties
│       └── ...
│
└── test/
```

> Package names may vary depending on the current backend implementation.

---

## 🧾 Important scope notes

* Payment is currently simulated. The customer can choose a simulated success or failure; no card, UPI, or bank transaction is performed.
* Recommendations are based on product views and preferred category counts. There is no trained AI/ML model.
* Product image URL validation checks the URL format, not whether the remote image exists or depicts the correct product.
* Approved password resets increment a per-user session version, invalidating previously issued JWTs. Existing Oracle databases must apply `db/manual/001_add_session_version.sql` before production validation can pass.
* Reviews require a delivered order with a successful payment.

## 🔐 Authentication Flow

ShopSphere uses **JWT-based authentication** with Spring Security.

```text
User
 │
 ▼
Login Request
 │
 ▼
Authentication Controller
 │
 ▼
Authentication Service
 │
 ▼
User Authentication
 │
 ▼
JWT Generation
 │
 ▼
JWT Token
 │
 ▼
React Frontend
```

For protected requests:

```text
React Frontend
 │
 │ Authorization: Bearer <JWT>
 ▼
Spring Security Filter
 │
 ▼
JWT Validation
 │
 ▼
User Authentication
 │
 ▼
Role Authorization
 │
 ▼
REST Controller
 │
 ▼
Business Logic
```

---

## 👥 Role-Based Authorization

ShopSphere supports role-based access control.

Typical roles include:

| Role       | Access                                     |
| ---------- | ------------------------------------------ |
| `CUSTOMER` | Shopping, cart, wishlist, checkout, orders |
| `ADMIN`    | Administrative operations and management   |

Administrative endpoints are protected using Spring Security authorization rules.

---

## 🗄️ Database

ShopSphere uses **Oracle Database** for persistent data storage.

Major data domains include:

* Users
* Roles
* Products
* Categories
* Wishlist
* Cart
* Cart Items
* Orders
* Order Items
* Order Status

Hibernate/JPA is used to map Java entities to relational database tables.

---

## 🔗 REST API

The backend exposes RESTful endpoints consumed by the React frontend.

Major API areas include:

```text
/api/auth
/api/users
/api/products
/api/categories
/api/cart
/api/wishlist
/api/orders
/api/admin
```

The exact endpoint structure should be considered according to the current backend controller implementation.

---

## ⚙️ Configuration

Application configuration is maintained in:

```text
src/main/resources/application.properties
```

Typical configuration includes:

```properties
DB_URL=jdbc:oracle:thin:@localhost:1521/XEPDB1
DB_USERNAME=shopsphere
DB_PASSWORD=your-local-password
JWT_SECRET=base64-encoded-secret-of-at-least-256-bits
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=your-admin-password
ADMIN_PHONE=9876543210
ADMIN_NAME=ShopSphere Admin
CORS_ALLOWED_ORIGINS=http://localhost:5173

# Local development defaults to JPA_DDL_AUTO=update.
# Production profile uses validate and requires a prepared schema.
```

JWT configuration should also be provided through environment-specific configuration rather than hardcoding production secrets.

---

## 🔑 Environment & Secrets

Sensitive configuration should not be committed to Git.

Examples include:

```text
Database username
Database password
JWT secret
Production API credentials
Third-party service credentials
```

For production deployments, configure these values through environment variables or the deployment platform's secret-management system.

---

## ⚙️ Environment configuration

Required environment variables are `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_PHONE`, and `ADMIN_NAME`. Set `DB_URL`, `DB_USERNAME`, `CORS_ALLOWED_ORIGINS`, and `PORT` for the target environment. Use a strong Base64 JWT key containing at least 256 bits of key material.

For production, set `SPRING_PROFILES_ACTIVE=prod`, configure `CORS_ALLOWED_ORIGINS` to the exact deployed frontend origin(s), apply the SQL update in `db/manual/001_add_session_version.sql` to an existing Oracle schema, and prepare the remaining database schema before startup. The production profile uses Hibernate `validate`; this repository does not yet contain a complete Flyway migration history, so do not point it at an empty production database.

## 🚀 Installation

### Clone the Repository

```bash
git clone https://github.com/Md-Mohseen-Ali/ShopSphere-Backend.git
```

### Navigate to the Project

```bash
cd ShopSphere-Backend
```

### Configure Oracle Database

Make sure Oracle Database is running and create/configure the required database user.

Create a local `.env` in the backend process environment (do not commit it) with the variables shown in the configuration example below. The application reads database, JWT, initial-admin, CORS, and port configuration from environment variables.

### Build the Project

Using Maven:

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

The backend will be available at:

```text
http://localhost:8080
```

---

## 📦 Build for Production

Create the production JAR:

```bash
mvn clean package
```

Run the generated JAR:

```bash
java -jar target/ShopSphere-Backend.jar
```

The exact JAR filename may vary depending on the project's Maven configuration.

---

## 🧪 Testing

Run the test suite using:

```bash
mvn test
```

Tests can cover:

* Authentication
* Authorization
* REST controllers
* Service-layer business logic
* Repository operations
* Validation
* Exception handling

---

## 🔗 Frontend Repository

The ShopSphere frontend is built using **React.js and Vite**.

Frontend Repository:

https://github.com/Md-Mohseen-Ali/ShopSphere-Frontend

---

## 🔗 Backend Repository

Backend Repository:

https://github.com/Md-Mohseen-Ali/ShopSphere-Backend

---

## 👨‍💻 Developer

**Md Mohseen Ali**

B.Tech – Computer Science & Engineering

Lovely Professional University

---

## 📄 License

This project is developed for **educational and portfolio purposes**.
