# University Management System

A scalable University Management System implemented in Java using JDBC, MySQL, and HikariCP.

## Features
- Role-Based Access Control (Admin, Faculty, Student)
- Course Management & Enrollment
- Grade Assignment & Tracking
- Concurrency Handling (Pessimistic Locking)
- Secure Authentication

## Setup
1. Configure MySQL database in `src/main/resources/application.properties`.
2. Run `src/main/resources/schema.sql` to initialize the database.
3. Build with Maven: `mvn clean install`.
4. Run: `mvn exec:java -Dexec.mainClass="com.university.Main"`.
