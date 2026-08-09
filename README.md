# 🛍️ ShopSphere AI - Backend

# AI-Powered E-Commerce REST API

A secure, scalable, and production-oriented backend for the **ShopSphere AI** e-commerce platform, built with **Java** and **Spring Boot**.

---

## 📖 Overview

ShopSphere AI Backend provides the REST APIs and business logic that power the ShopSphere AI e-commerce platform.

The backend handles authentication, authorization, customer management, product management, cart and wishlist operations, order processing, order tracking, and administrative operations.

The application follows a layered architecture to maintain a clean separation between API controllers, business services, data access, security, and persistence.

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
* Order Validation

### 👨‍💼 Administration

* 📊 Admin Operations
* 👥 Customer Management
* 📦 Product Management
* 🏷️ Category Management
* 📋 Order Management
* 🔐 Role-based Admin Authorization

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

ShopSphere AI follows a layered backend architecture:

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

## 🔐 Authentication Flow

ShopSphere AI uses **JWT-based authentication** with Spring Security.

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

ShopSphere AI supports role-based access control.

Typical roles include:

| Role       | Access                                     |
| ---------- | ------------------------------------------ |
| `CUSTOMER` | Shopping, cart, wishlist, checkout, orders |
| `ADMIN`    | Administrative operations and management   |

Administrative endpoints are protected using Spring Security authorization rules.

---

## 🗄️ Database

ShopSphere AI uses **Oracle Database** for persistent data storage.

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
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/XEPDB1
spring.datasource.username=USERNAME
spring.datasource.password=PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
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

Update:

```text
src/main/resources/application.properties
```

with your database configuration.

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

The ShopSphere AI frontend is built using **React.js and Vite**.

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
