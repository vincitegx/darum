# **Employee Management System**

This is a comprehensive RESTful Employee Management System built with Spring Boot microservices architecture that supports core HR operations with secure authentication, service communication, and deployment automation.
---

## **System Overview**

### **Core Microservices Architecture**
- **Eureka Discovery Service (8761)**: Service registration and discovery
- **API Gateway (8080)**: Request routing and security
- **Config Server (8888)**: Centralized configuration management
- **Authentication Service (8081)**: User authentication and role-based control
- **Employee Management Service (8082)**: Employee and departmental data management

- **Run Specific Service Tests)**: 
    - cd auth-service, mvn test
    - cd employee-service mvn test
- **Docker Setup**: 
    - **Package all the microservices**: mvn clean package -DskipTests
    - **Start up docker compose**: docker-compose up -d

### Access the application
* Swagger Doc: http://localhost:8080/swagger-ui.html