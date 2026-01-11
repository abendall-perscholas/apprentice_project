# STORY-024: Spring Boot Project Setup and Configuration

**Module:** JDBC and Hibernate (305)  
**Date Range:** 3/13 - 3/18  
**Story Points:** 5

---

## What You're Building

The foundational Spring Boot project structure with proper dependencies, package organization, and configuration profiles. This is the skeleton that all backend code will live in.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/pom.xml` | Maven dependencies (update existing) |
| `backend/src/main/resources/application.properties` | Base configuration |
| `backend/src/main/resources/application-dev.properties` | Development profile |
| `backend/src/main/resources/application-prod.properties` | Production profile |
| `backend/src/main/java/.../EmployeeEngagementApplication.java` | Main application class |

---

## Project Structure

```
backend/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/company/engagement/
│   │   │   ├── EmployeeEngagementApplication.java
│   │   │   ├── config/          ← Security, CORS, etc.
│   │   │   ├── controller/      ← REST endpoints
│   │   │   ├── dto/             ← Request/Response objects
│   │   │   ├── entity/          ← JPA entities
│   │   │   ├── exception/       ← Custom exceptions
│   │   │   ├── repository/      ← Data access
│   │   │   └── service/         ← Business logic
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       ├── application-prod.properties
│   │       └── db/
│   │           └── migration/   ← Flyway migrations
│   └── test/
│       └── java/com/company/engagement/
│           └── ...              ← Test classes
```

---

## Acceptance Criteria

```gherkin
Given I run the Spring Boot application
When the application starts
Then it should listen on port 8080
And the health endpoint should return OK
And the H2 console should be accessible in dev mode

Given the project uses profiles
When I set spring.profiles.active=dev
Then it should use H2 in-memory database
When I set spring.profiles.active=prod
Then it should connect to MySQL

Given I run mvn clean package
When the build completes
Then all tests should pass
And an executable JAR should be created
```

---

## Your Task

### Step 1: Update pom.xml Dependencies

**File:** `backend/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
    </parent>
    
    <groupId>com.company</groupId>
    <artifactId>employee-engagement</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>
    
    <properties>
        <java.version>17</java.version>
        <jjwt.version>0.12.3</jjwt.version>
    </properties>
    
    <dependencies>
        <!-- TODO: Add Spring Web Starter -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- TODO: Add Spring Data JPA Starter -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        
        <!-- TODO: Add Spring Security Starter -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        
        <!-- TODO: Add Validation Starter -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <!-- Database Drivers -->
        <!-- TODO: Add MySQL Connector -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- TODO: Add H2 for development -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- JWT Authentication -->
        <!-- TODO: Add JJWT dependencies -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Lombok (optional but recommended) -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Step 2: Create Application Properties

**File:** `backend/src/main/resources/application.properties`

```properties
# Application Name
spring.application.name=employee-engagement

# Server Configuration
server.port=8080

# Default Profile (can be overridden)
spring.profiles.active=dev

# Jackson (JSON) Configuration
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.default-property-inclusion=non_null

# JWT Configuration (shared across profiles)
jwt.secret=${JWT_SECRET:your-256-bit-secret-key-for-development-only}
jwt.expiration=86400000
```

**File:** `backend/src/main/resources/application-dev.properties`

```properties
# Development Profile - H2 In-Memory Database

# H2 Console for debugging
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# H2 Database
spring.datasource.url=jdbc:h2:mem:engagementdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA Settings
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# TODO: Disable security for development (we'll enable later)
# spring.security.enabled=false

# Logging
logging.level.com.company.engagement=DEBUG
logging.level.org.springframework.security=DEBUG
```

**File:** `backend/src/main/resources/application-prod.properties`

```properties
# Production Profile - MySQL Database

# MySQL Database (values from environment variables)
spring.datasource.url=${DATABASE_URL:jdbc:mysql://localhost:3306/engagement}
spring.datasource.username=${DATABASE_USER:root}
spring.datasource.password=${DATABASE_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Settings
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Security
# TODO: Configure proper security settings

# Logging
logging.level.com.company.engagement=INFO
logging.level.org.springframework.security=WARN
```

### Step 3: Create Main Application Class

**File:** `backend/src/main/java/com/company/engagement/EmployeeEngagementApplication.java`

```java
package com.company.engagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeeEngagementApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EmployeeEngagementApplication.class, args);
    }
}
```

### Step 4: Create Package Structure

Create empty packages (with package-info.java or a placeholder class):

```
src/main/java/com/company/engagement/
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
└── service/
```

---

## Verification

- [ ] `mvn clean compile` succeeds
- [ ] Application starts with `mvn spring-boot:run`
- [ ] Accessing http://localhost:8080 returns something (may be error page, that's OK)
- [ ] H2 console accessible at http://localhost:8080/h2-console (in dev)
- [ ] All 7 packages exist under `com.company.engagement`
- [ ] Both profile property files exist

---

## Test Your Setup

```bash
# Build the project
cd backend
mvn clean compile

# Run with dev profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# In another terminal, test health
curl http://localhost:8080/actuator/health
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Spring Boot project structure conventions
- [ ] Maven dependency management
- [ ] Spring profiles for environment-specific configuration
- [ ] Property externalization with environment variables
- [ ] Layered architecture package organization
