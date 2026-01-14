# Ashtavakra Backend

Backend service for the **Wisdom of Ashtavakra** platform, built with Java and Spring Boot. This application provides RESTful APIs for user authentication, chatbot interactions, newsletter subscriptions, and managing verses and tags.

## 🚀 Quality & Features

- **Authentication**: Secure user registration and login using JWT (JSON Web Tokens).
- **Chatbot Integration**: specialized endpoints for processing chatbot messages and retrieving chat history.
- **Content Management**: APIs to manage and retrieve "Wisdom of Ashtavakra" verses and associated tags.
- **Newsletter**: Functionality for users to subscribe to newsletters.
- **RESTful Architecture**: Follows standard REST principles with clean controller-service-repository layering.
- **API Documentation**: Integrated with Swagger UI for easy API exploration.

## 🛠️ Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2.3
- **Database**: MongoDB
- **Security**: Spring Security, JJWT (Auto-configuration for JWT)
- **Documentation**: SpringDoc OpenAPI (Swagger UI)
- **Build Tool**: Maven
- **Utilities**: Lombok

## 📋 Prerequisites

Ensure you have the following installed:
- [Java 17+](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- [Maven](https://maven.apache.org/)
- [MongoDB](https://www.mongodb.com/) (Running locally or a URI for a remote instance)

## ⚙️ Setup & Installation

1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    cd Ashtavakra-Server-Java
    ```

2.  **Configure the Database:**
    - Update `src/main/resources/application.properties` (or `application.yml`) with your MongoDB connection details.
    ```properties
    spring.data.mongodb.uri=mongodb://localhost:27017/ashtavakra_db
    ```

3.  **Build the project:**
    ```bash
    mvn clean install
    ```

## 🏃‍♂️ Running the Application

Run the application using Maven:
```bash
mvn spring-boot:run
```

The server will typically start on port `8080`.

## 📚 API Documentation

Once the application is running, you can access the interactive API documentation (Swagger UI) at:

```
http://localhost:8080/swagger-ui/index.html
```

## 🔐 API Endpoints Overview

### Authentication (`/api/auth`)
- `POST /register`: Register a new user.
- `POST /login`: Authenticate and get a JWT token.

### Chatbot (`/api/chatbot` - *Inferred*)
- Endpoints for sending messages and retrieving history.

### Verses & Tags
- Manage and retrieve verses and tags data.

## 🤝 Contributing

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request
