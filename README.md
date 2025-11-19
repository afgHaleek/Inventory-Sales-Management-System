# 📦 Inventory & Sales Management System
A complete, production-ready **Inventory & Sales Management System** built with **Spring Boot**, **Spring Security**, **Thymeleaf**, and **PostgreSQL**.  
Designed for small and medium businesses to manage products, inventory levels, sales, invoices, user access, and operations — all in a clean, modern UI.

This project demonstrates **full-stack development**, **secure authentication**, **role-based authorization**, **email verification**, clean MVC design, and strong coding standards suitable for enterprise applications.

---

# 🧠 Table of Contents
- [Overview](#-overview)
- [Core Features](#-core-features)
- [Screenshots](#-screenshots)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Database Schema](#-database-schema)
- [Project Structure](#-project-structure)
- [Installation & Setup](#-installation--setup)
- [Build & Run](#-build--run)
- [Future Improvements](#-future-improvements)
- [Author](#-author)

---

# ⭐ Overview
This system manages all the key functions of a small retail, wholesale, pharmacy, or general business:

- Product & inventory tracking
- Creating and managing sales
- Generating printable invoices
- Maintaining user roles (Admin / Staff)
- Email verification during registration
- Forgot-password via token-based email recovery
- Dashboard with real-time metrics

Everything is implemented using production-ready Spring Boot patterns: controllers, services, repositories, DTOs, validations, and security configurations.

---

# 🚀 Core Features

### 🔐 **Authentication & Security**
- Registration with **email verification**
- Secure **Spring Security** configuration
- Role-based access control (Admin / Staff)
- Forgot password with email reset token
- Password hashing using BCrypt
- Custom login page styled with Tailwind

---

### 👤 **User & Role Management**
- Admin dashboard to create/manage users
- Assign roles dynamically
- Activate / deactivate accounts
- Email-based communication

---

### 📦 **Product Management**
- Add, update, delete products
- Upload product images
- Category, price, barcode, SKU, vendor support
- Real-time stock quantity display
- Low-stock highlighting

---

### 🏬 **Inventory Management**
- Track stock increases and decreases
- Inventory logs history
- Automatic stock deduction when a sale is created
- Prevent overselling when stock is insufficient
- Multiple units of measurement supported

---

### 🧾 **Sales & Invoicing**
- Create and process sales
- Add multiple sale items per invoice
- Automatic total calculation
- Printable invoice with company info
- Track sold quantity, profit, daily/weekly sales

---

### 📊 **Dashboard (Real-Time)**
- Total products
- Total sales
- Low-stock alerts
- Daily sales summary
- Graph or data table ready
- Clean and modern UI (Tailwind + Thymeleaf)

---

### 🖼 **Media Upload Handling**
- Secure static resource mapping
- Separate upload folder (`uploads/images/`)
- Prevents pushing media files to GitHub
- File size and extension validation

---

### ✉️ **Email Services**
- Verification email
- Password reset email
- Time-limited secure tokens
- Custom HTML email templates

---

### ⚙️ **Complete Admin Panel**
- Manage users
- Manage roles
- Manage products
- Manage inventory
- Manage sales
- View logs and reports

---

# 🖼 Screenshots


### Login & Dashboard
| Login | Dashboard                            |
|-------|--------------------------------------|
| ![](screenshots/login.png) | ![](screenshots/whole-dashboard.png) |

### Products & Inventory
| Product List | Product Form                  |
|--------------|-------------------------------|
| ![](screenshots/products.png) | ![](screenshots/products.png) |

### Sales & Invoice
| Sales | Invoice                    |
|-------|----------------------------|
| ![](screenshots/sales.png) | ![](screenshots/sales.png) |

### Settings
![](screenshots/app-settings.png)

---

# 🧰 Tech Stack

### Backend
- Java 17
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate ORM
- JavaMailSender

### Frontend
- Thymeleaf
- Tailwind CSS
- Vanilla JavaScript

### Database
- PostgreSQL

### Tools
- Maven
- IntelliJ IDEA / VS Code
- Git & GitHub

---

# 🏛 Architecture

This system follows the **MVC (Model–View–Controller) pattern**:

- **Controller Layer:** Handles web requests
- **Service Layer:** Business logic
- **Repository Layer:** Communicates with database
- **Entity Layer:** JPA/Hibernate models
- **DTO Layer:** Forms and data transfer
- **Security Layer:** Configurations, filters, user details
- **Email Layer:** Token generation and verification

---

# 🗄 Database Schema

### Main Entities:
- **User**
- **Role**
- **VerificationToken**
- **Product**
- **Inventory**
- **Sale**
- **SaleItem**

> ERD / diagram can be added later in `/docs/`.

---

# 📁 Project Structure

src/
 ├── main/
 │   ├── java/com/daoudz/InventoryApplication/
 │   │      ├── config/              # Security, MVC, and other configurations
 │   │      ├── controller/          # Web controllers (Admin, Product, Sales, Auth)
 │   │      ├── customValidation/    # Custom form validators
 │   │      ├── dto/                 # Data Transfer Objects
 │   │      ├── entity/              # JPA entities (User, Role, Product, Sale, etc.)
 │   │      ├── enums/               # Enum definitions
 │   │      ├── exception/           # Custom exception handling
 │   │      ├── repository/          # Spring Data JPA repositories
 │   │      ├── service/             # Interfaces for business logic
 │   │      ├── serviceImpl/         # Service implementations
 │   │      ├── user_service/        # User-related services
 │   │      └── utilities/           # Helper classes (e.g., token generators)
 │   │
 │   └── resources/
 │          ├── static/              # CSS, JS, product images
 │          └── templates/           # Thymeleaf pages (auth, admin, product, sale, etc.)
 │
 └── test/                            # Unit tests



# ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/AfgHaleek/inventory-management.git
cd inventory-management


CREATE DATABASE inventory_db;

create or update:
src/main/resources/application.properties

spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_db
spring.datasource.username=YOUR_DATABASE_USERNAME
spring.datasource.password=YOUR_DATABASE_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Email (Gmail, Outlook, etc.)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_EMAIL
spring.mail.password=YOUR_EMAIL_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# File upload directory
app.upload.dir=uploads/images/


# File uploads
app.upload.dir=uploads/images/

# 👨‍💻 Author

**Daoud Shagiwal**  
Dublin, Ireland  

📧 Email: **daoud.shagiwal@yahoo.com**  
🔗 LinkedIn: *https://www.linkedin.com/in/daoud-shagiwal-55a277360/*  
🐙 GitHub: https://github.com/afgHaleek

