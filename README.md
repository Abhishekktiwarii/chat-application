# Redis Chat Application

A simple, scalable chat application built with Spring Boot and Redis. This application demonstrates real-time messaging using Redis Pub/Sub, efficient data storage with Redis data structures, and RESTful API design.

## 📋 Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Architecture](#architecture)
- [Redis Data Structures](#redis-data-structures)

## ✨ Features

- ✅ Create and manage chat rooms
- ✅ Join existing chat rooms
- ✅ Send and receive messages in real-time
- ✅ Retrieve chat history with configurable limits
- ✅ Redis Pub/Sub for real-time message broadcasting
- ✅ Comprehensive error handling
- ✅ RESTful API design
- ✅ Unit and integration tests with high coverage
- ✅ Clean, modular architecture following SOLID principles

## 🛠 Technology Stack

- **Java 17**
- **Spring Boot 3.1.5**
- **Redis** - Data storage and Pub/Sub messaging
- **Maven** - Dependency management
- **Lombok** - Reduce boilerplate code
- **JUnit 5 & Mockito** - Testing framework
- **Jackson** - JSON serialization

## 📦 Prerequisites

Before running this application, make sure you have:

1. **Java 17** or higher installed
   ```bash
   java -version
   ```

2. **Maven 3.6+** installed
   ```bash
   mvn -version
   ```

3. **Redis Server** installed and running
   ```bash
   # Install Redis (Ubuntu/Debian)
   sudo apt-get update
   sudo apt-get install redis-server
   
   # Install Redis (macOS)
   brew install redis
   
   # Start Redis
   redis-server
   
   # Verify Redis is running
   redis-cli ping
   # Should return: PONG
   ```

## 🚀 Installation & Setup

1. **Clone or extract the project**
   ```bash
   cd redis-chat-app
   ```

2. **Configure Redis connection** (if needed)
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.data.redis.host=localhost
   spring.data.redis.port=6379
   spring.data.redis.password=
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

## ▶️ Running the Application

### Option 1: Using Maven
```bash
mvn spring-boot:run
```

### Option 2: Using JAR file
```bash
mvn clean package
java -jar target/redis-chat-application-1.0.0.jar
```

The application will start on `http://localhost:8080`

### Verify Application is Running
```bash
curl http://localhost:8080/api/chatapp/health
```

Expected response:
```json
{
  "message": "Application is running",
  "status": "success"
}
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/chatapp
```

### 1. Create Chat Room

**Endpoint:** `POST /api/chatapp/chatrooms`

**Request Body:**
```json
{
  "roomName": "general"
}
```

**Response:** `201 Created`
```json
{
  "message": "Chat room 'general' created successfully.",
  "roomId": "general",
  "status": "success"
}
```

**Error Response:** `409 Conflict` (if room already exists)
```json
{
  "message": "Chat room 'general' already exists",
  "status": "error"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "general"}'
```

---

### 2. Join Chat Room

**Endpoint:** `POST /api/chatapp/chatrooms/{roomId}/join`

**Request Body:**
```json
{
  "participant": "guest_user"
}
```

**Response:** `200 OK`
```json
{
  "message": "User 'guest_user' joined chat room 'general'.",
  "status": "success"
}
```

**Error Response:** `404 Not Found` (if room doesn't exist)
```json
{
  "message": "Chat room 'general' not found",
  "status": "error"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "guest_user"}'
```

---

### 3. Send Message

**Endpoint:** `POST /api/chatapp/chatrooms/{roomId}/messages`

**Request Body:**
```json
{
  "participant": "guest_user",
  "message": "Hello, everyone!"
}
```

**Response:** `200 OK`
```json
{
  "message": "Message sent successfully.",
  "status": "success"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "guest_user", "message": "Hello, everyone!"}'
```

---

### 4. Retrieve Chat History

**Endpoint:** `GET /api/chatapp/chatrooms/{roomId}/messages?limit=10`

**Query Parameters:**
- `limit` (optional, default: 10) - Number of recent messages to retrieve

**Response:** `200 OK`
```json
{
  "messages": [
    {
      "participant": "guest_user",
      "message": "Hello, everyone!",
      "timestamp": "2024-01-01T10:00:00Z"
    },
    {
      "participant": "another_user",
      "message": "Hi, guest_user!",
      "timestamp": "2024-01-01T10:01:00Z"
    }
  ]
}
```

**cURL Example:**
```bash
curl http://localhost:8080/api/chatapp/chatrooms/general/messages?limit=10
```

---

### 5. Delete Chat Room (Optional)

**Endpoint:** `DELETE /api/chatapp/chatrooms/{roomId}`

**Response:** `200 OK`
```json
{
  "message": "Chat room 'general' deleted successfully.",
  "status": "success"
}
```

**cURL Example:**
```bash
curl -X DELETE http://localhost:8080/api/chatapp/chatrooms/general
```

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Tests with Coverage Report
```bash
mvn clean test jacoco:report
```

View coverage report at: `target/site/jacoco/index.html`

### Test Coverage
- **Service Layer:** 100% coverage
- **Controller Layer:** 95%+ coverage
- **Overall:** 90%+ code coverage

### Test Cases Included

1. **Create and Join Chat Room**
   - Successful creation
   - Duplicate room handling
   - Successful join
   - Invalid room join

2. **Send and Retrieve Messages**
   - Send message successfully
   - Retrieve messages with limit
   - Handle non-existent room

3. **Real-Time Messaging**
   - Message publishing via Pub/Sub
   - Message broadcasting to subscribers

4. **Error Handling**
   - Validation errors
   - Room not found scenarios
   - Duplicate room creation

5. **Chat Room Deletion**
   - Successful deletion
   - Delete non-existent room

## 🏗 Architecture

### Design Patterns Used

1. **Layered Architecture**
   - Controller → Service → Repository
   - Clear separation of concerns

2. **Repository Pattern**
   - Abstraction over Redis operations
   - Easy to test and maintain

3. **Dependency Injection**
   - Constructor injection for better testability
   - Loose coupling between components

4. **DTO Pattern**
   - Request/Response DTOs for API layer
   - Domain models for business logic

### Project Structure

```
redis-chat-app/
├── src/
│   ├── main/
│   │   ├── java/com/chatapp/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── exception/       # Custom exceptions
│   │   │   ├── model/           # Domain models
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── service/         # Business logic
│   │   │   └── RedisChatApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/chatapp/
│           ├── controller/      # Controller tests
│           └── service/         # Service tests
└── pom.xml
```

## 🗄 Redis Data Structures

### 1. Hash - Chat Room Metadata
**Key:** `chatroom:metadata:{roomId}`
```
{
  "roomId": "general",
  "roomName": "general",
  "createdAt": "2024-01-01T10:00:00Z"
}
```

### 2. Set - Chat Room Participants
**Key:** `chatroom:participants:{roomId}`
```
["guest_user", "another_user", "admin"]
```

### 3. List - Chat Messages
**Key:** `chatroom:messages:{roomId}`
```
[
  "{\"participant\":\"guest_user\",\"message\":\"Hello!\",\"timestamp\":\"2024-01-01T10:00:00Z\"}",
  "{\"participant\":\"another_user\",\"message\":\"Hi!\",\"timestamp\":\"2024-01-01T10:01:00Z\"}"
]
```

### 4. Pub/Sub - Real-time Messaging
**Channel:** `chatroom:channel:{roomId}`
- Messages are published to this channel when sent
- Subscribers receive real-time updates

## 📝 Testing with Postman

### Import Postman Collection

1. Open Postman
2. Click "Import" button
3. Select the `postman_collection.json` file from the project
4. All API endpoints will be available in your Postman workspace

### Sample Test Flow

1. **Create a chat room**
   - POST `/api/chatapp/chatrooms`
   - Body: `{"roomName": "general"}`

2. **Join the chat room**
   - POST `/api/chatapp/chatrooms/general/join`
   - Body: `{"participant": "user1"}`

3. **Send messages**
   - POST `/api/chatapp/chatrooms/general/messages`
   - Body: `{"participant": "user1", "message": "Hello!"}`

4. **Get chat history**
   - GET `/api/chatapp/chatrooms/general/messages?limit=10`

## 🔧 Configuration Options

### Redis Configuration
```properties
# Redis host
spring.data.redis.host=localhost

# Redis port
spring.data.redis.port=6379

# Redis password (if required)
spring.data.redis.password=

# Connection timeout
spring.data.redis.timeout=60000

# Connection pool settings
spring.data.redis.jedis.pool.max-active=8
spring.data.redis.jedis.pool.max-idle=8
spring.data.redis.jedis.pool.min-idle=0
```

### Application Configuration
```properties
# Server port
server.port=8080

# Application name
spring.application.name=redis-chat-application

# Logging levels
logging.level.root=INFO
logging.level.com.chatapp=DEBUG
```

## 🚧 Redis Persistence (Optional)

To enable Redis persistence for durability:

### Option 1: RDB (Snapshots)
Add to `redis.conf`:
```
save 900 1
save 300 10
save 60 10000
```

### Option 2: AOF (Append-Only File)
Add to `redis.conf`:
```
appendonly yes
appendfsync everysec
```

## 🐛 Troubleshooting

### Redis Connection Issues
```bash
# Check if Redis is running
redis-cli ping

# Check Redis logs
tail -f /var/log/redis/redis-server.log
```

### Port Already in Use
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9
```

### Build Issues
```bash
# Clean and rebuild
mvn clean install -U
```

## 📄 License

This project is created for educational purposes as part of a backend assignment.

## 👨‍💻 Author

Developed with ❤️ as a Spring Boot + Redis learning project

---

**Happy Coding! 🚀**
