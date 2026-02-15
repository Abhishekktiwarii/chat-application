# Setup and Testing Guide

This guide provides step-by-step instructions to set up, run, and test the Redis Chat Application.

## Quick Start (5 Minutes)

### Step 1: Prerequisites Check

**1. Verify Java Installation**
```bash
java -version
# Expected: java version "17" or higher
```

**2. Verify Maven Installation**
```bash
mvn -version
# Expected: Apache Maven 3.6.x or higher
```

**3. Install and Start Redis**

**For Ubuntu/Debian:**
```bash
sudo apt-get update
sudo apt-get install redis-server -y
sudo systemctl start redis-server
sudo systemctl status redis-server
```

**For macOS:**
```bash
brew install redis
brew services start redis
```

**For Windows:**
- Download Redis from: https://github.com/microsoftarchive/redis/releases
- Extract and run `redis-server.exe`

**Verify Redis is running:**
```bash
redis-cli ping
# Expected output: PONG
```

### Step 2: Build and Run Application

**1. Navigate to project directory**
```bash
cd redis-chat-app
```

**2. Build the project**
```bash
mvn clean install
```

**3. Run the application**
```bash
mvn spring-boot:run
```

**Alternative: Run using JAR**
```bash
java -jar target/redis-chat-application-1.0.0.jar
```

**4. Verify application is running**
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

## Manual Testing with cURL

### Test Scenario: Complete Chat Flow

**1. Create a chat room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "general"}'
```

Expected response:
```json
{
  "message": "Chat room 'general' created successfully.",
  "roomId": "general",
  "status": "success"
}
```

**2. Join the chat room (User 1)**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "alice"}'
```

**3. Join the chat room (User 2)**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "bob"}'
```

**4. Send message from Alice**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "alice", "message": "Hello everyone!"}'
```

**5. Send message from Bob**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "bob", "message": "Hi Alice! Welcome to the chat!"}'
```

**6. Send another message from Alice**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "alice", "message": "Thanks Bob! Great to be here."}'
```

**7. Retrieve chat history**
```bash
curl http://localhost:8080/api/chatapp/chatrooms/general/messages?limit=10
```

Expected response:
```json
{
  "messages": [
    {
      "participant": "alice",
      "message": "Hello everyone!",
      "timestamp": "2024-01-01T10:00:00Z"
    },
    {
      "participant": "bob",
      "message": "Hi Alice! Welcome to the chat!",
      "timestamp": "2024-01-01T10:00:05Z"
    },
    {
      "participant": "alice",
      "message": "Thanks Bob! Great to be here.",
      "timestamp": "2024-01-01T10:00:10Z"
    }
  ]
}
```

## Testing with Postman

### Import and Setup

**1. Import the Postman Collection**
- Open Postman
- Click "Import" button (top left)
- Select `postman_collection.json` from the project root
- Click "Import"

**2. Test the Complete Flow**

Execute requests in this order:
1. Health Check
2. Create Chat Room
3. Join Chat Room (run multiple times with different participants)
4. Send Message (run multiple times)
5. Get Chat History

**3. Test Error Scenarios**

Try these to verify error handling:
- "Error Test - Duplicate Room"
- "Error Test - Join Non-existent Room"
- "Error Test - Send to Non-existent Room"

## Verifying Redis Data

You can inspect the data stored in Redis:

**1. Connect to Redis CLI**
```bash
redis-cli
```

**2. View all keys**
```redis
KEYS *
```

**3. View chat room metadata**
```redis
HGETALL chatroom:metadata:general
```

**4. View participants**
```redis
SMEMBERS chatroom:participants:general
```

**5. View messages**
```redis
LRANGE chatroom:messages:general 0 -1
```

**6. Monitor Pub/Sub in real-time**

Open two terminals:

Terminal 1 - Subscribe to channel:
```bash
redis-cli
SUBSCRIBE chatroom:channel:general
```

Terminal 2 - Send a message via API:
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "test", "message": "Testing Pub/Sub!"}'
```

You should see the message appear in Terminal 1 in real-time!

## Running Tests

### Run all tests
```bash
mvn test
```

### Run tests with coverage report
```bash
mvn clean test jacoco:report
```

### View coverage report
```bash
# Linux/Mac
open target/site/jacoco/index.html

# Windows
start target/site/jacoco/index.html
```

### Run specific test class
```bash
mvn test -Dtest=ChatServiceTest
mvn test -Dtest=ChatControllerTest
```

## Performance Testing

### Create Multiple Chat Rooms
```bash
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/chatapp/chatrooms \
    -H "Content-Type: application/json" \
    -d "{\"roomName\": \"room$i\"}"
done
```

### Send Multiple Messages
```bash
for i in {1..50}; do
  curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
    -H "Content-Type: application/json" \
    -d "{\"participant\": \"user$((i % 5))\", \"message\": \"Message $i\"}"
done
```

### Retrieve Large History
```bash
curl http://localhost:8080/api/chatapp/chatrooms/general/messages?limit=50
```

## Troubleshooting

### Issue: Application won't start

**Solution 1: Check if port 8080 is already in use**
```bash
# Linux/Mac
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Solution 2: Change the port**

Edit `src/main/resources/application.properties`:
```properties
server.port=8081
```

### Issue: Redis connection refused

**Solution: Make sure Redis is running**
```bash
# Check Redis status
redis-cli ping

# If not running, start it
# Linux
sudo systemctl start redis-server

# Mac
brew services start redis
```

### Issue: Tests failing

**Solution: Clean and rebuild**
```bash
mvn clean install -U
```

### Issue: Out of memory

**Solution: Increase heap size**
```bash
export MAVEN_OPTS="-Xmx1024m"
mvn spring-boot:run
```

## Clean Up

### Stop the application
Press `Ctrl + C` in the terminal where the app is running

### Clear Redis data
```bash
redis-cli FLUSHALL
```

### Stop Redis
```bash
# Linux
sudo systemctl stop redis-server

# Mac
brew services stop redis
```

## Next Steps

1. **Explore the Code**
   - Check out the layered architecture
   - Review the design patterns used
   - Understand the Redis data structures

2. **Extend the Application**
   - Add user authentication
   - Implement private messaging
   - Add message editing/deletion
   - Create a web UI

3. **Performance Optimization**
   - Implement connection pooling
   - Add caching strategies
   - Optimize query patterns

## Support

For issues or questions:
1. Check the main README.md
2. Review the code comments
3. Inspect the test cases for usage examples

---

**Happy Testing! 🚀**
