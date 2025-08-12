# 💰 Money Management API

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.0.33-blue)
![Redis](https://img.shields.io/badge/Redis-Cache-red)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-Event%20Streaming-black)

## 📌 Deskripsi
Money Management is a **Spring Boot-based** backend application for managing income, expenses, and financial 
reports. It supports **JWT authentication**, **Redis caching**, 
and **event-driven features with Kafka.**

---

## ⚙️ Tech Stack
| Layer            | Tools & Libraries |
|------------------|-------------------|
| **Framework**    | Spring Boot 3.5.4 |
| **Database**     | MySQL 8.0.33 + Flyway |
| **Caching**      | Redis |
| **Messaging**    | Apache Kafka |
| **Security**     | Spring Security + JWT |
| **Utilities**    | Lombok, Apache POI, SpringDoc OpenAPI |

---

## 📂 Spring Boot Modules Used
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-web`
- `spring-boot-starter-security`
- `spring-boot-starter-mail`
- `spring-boot-starter-thymeleaf`
- `spring-boot-starter-data-redis`
- `spring-kafka`

---

## 📧 Email & Report Features

This application provides automatic reporting and notification features to help users monitor their finances.
---

### ✉️ Email Service

Using **Spring JavaMailSender** to send:
- Email common (plain text / HTML)
- Email with format (Excel / PDF)

## ⏰ Cron Job & Scheduled Tasks

This app features automated tasks that run in the background using Spring @Scheduled.
The goal is to remind users, generate reports, and send notifications without the need for manual triggers.
---

### 📅 Jadwal Otomatis

| Time (WIB) | Feature                         | Description                                                        |
|------------|---------------------------------|--------------------------------------------------------------------|
| 22:00      | Daily Income & Expense Reminder | Send reminder emails for users to fill in today's income/expenses. |
| 23:00      | Daily Expense Summary           | Sending a summary of today's expenses.                             |

---

This feature uses Spring Boot's `@Scheduled` annotation.
The time zone has been adjusted to **Asia/Jakarta.**.