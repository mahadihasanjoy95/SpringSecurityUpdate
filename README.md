# 🔐 Spring Security JWT Authentication (Spring Boot 3 + Java 21)

A complete, modern implementation of **JWT-based Authentication & Authorization** using  
**Spring Boot 3.x**, **Spring Security 6**, **Java 21**, and **MySQL**.

---

## 🚀 Features

✅ JWT-based **Access & Refresh Tokens**  
✅ Stateless authentication (no sessions)  
✅ Role-based authorization (`USER`, `ADMIN`)  
✅ Centralized **exception handling** (JSON errors)  
✅ **BCrypt password hashing**  
✅ Modern **SecurityFilterChain** (no deprecated config)  
✅ Ready for **CORS + Swagger/OpenAPI**  
✅ Built with **Java Records** for clean DTOs

---

## 🏗️ Tech Stack

| Component | Version / Description |
|------------|-----------------------|
| **Java** | 21 (LTS) |
| **Spring Boot** | 3.5.x |
| **Spring Security** | 6.x |
| **Spring Data JPA** | ORM for MySQL |
| **Database** | MySQL 8 |
| **JWT** | io.jsonwebtoken (JJWT 0.11.5) |
| **Lombok** | Boilerplate reduction |

---

## ⚙️ Configuration

### 🔧 `application.properties`
```properties
spring.application.name=SpringSecurityJwt

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASS}
security.jwt.secret=${JWT_SECRET}
security.jwt.expiration=${JWT_EXPIRATION:3600000}
security.jwt.refresh-expiration=${JWT_REFRESH_EXPIRATION:604800000}

