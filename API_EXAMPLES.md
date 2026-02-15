# API Examples and Use Cases

This document provides detailed examples and common use cases for the Redis Chat Application API.

## Table of Contents
- [Basic Usage](#basic-usage)
- [Advanced Scenarios](#advanced-scenarios)
- [Error Handling Examples](#error-handling-examples)
- [Best Practices](#best-practices)

## Basic Usage

### Scenario 1: Simple Two-Person Chat

**Step 1: Create a chat room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "tech-talk"}'
```

Response:
```json
{
  "message": "Chat room 'tech-talk' created successfully.",
  "roomId": "tech-talk",
  "status": "success"
}
```

**Step 2: Alice joins**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/tech-talk/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "alice"}'
```

**Step 3: Bob joins**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/tech-talk/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "bob"}'
```

**Step 4: Conversation**
```bash
# Alice sends
curl -X POST http://localhost:8080/api/chatapp/chatrooms/tech-talk/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "alice", "message": "Hey Bob, what do you think about Redis?"}'

# Bob responds
curl -X POST http://localhost:8080/api/chatapp/chatrooms/tech-talk/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "bob", "message": "Redis is amazing for caching and real-time features!"}'

# Alice continues
curl -X POST http://localhost:8080/api/chatapp/chatrooms/tech-talk/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "alice", "message": "Agreed! The Pub/Sub feature is really powerful."}'
```

**Step 5: View conversation**
```bash
curl http://localhost:8080/api/chatapp/chatrooms/tech-talk/messages?limit=10
```

### Scenario 2: Group Discussion

**Create a team chat room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "project-alpha"}'
```

**Multiple team members join**
```bash
# Team Lead
curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "john_lead"}'

# Developer 1
curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "sarah_dev"}'

# Developer 2
curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "mike_dev"}'

# Designer
curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "lisa_design"}'
```

**Team discussion**
```bash
# Stand-up meeting messages
curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "john_lead", "message": "Good morning team! Daily standup time."}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "sarah_dev", "message": "Completed the authentication module yesterday."}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "mike_dev", "message": "Working on the API integration today."}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/project-alpha/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "lisa_design", "message": "UI mockups are ready for review!"}'
```

## Advanced Scenarios

### Scenario 3: Customer Support Chat

**Create support room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "support-ticket-1234"}'
```

**Customer and agent join**
```bash
# Customer joins
curl -X POST http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "customer_john"}'

# Support agent joins
curl -X POST http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "agent_emma"}'
```

**Support conversation**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "customer_john", "message": "I am unable to login to my account."}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "agent_emma", "message": "I will help you with that. Can you provide your email address?"}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "customer_john", "message": "Sure, its john.doe@example.com"}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "agent_emma", "message": "I have sent a password reset link to your email. Please check."}'
```

**Agent reviews full conversation**
```bash
curl http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234/messages?limit=50
```

**Close ticket (delete room)**
```bash
curl -X DELETE http://localhost:8080/api/chatapp/chatrooms/support-ticket-1234
```

### Scenario 4: Event Live Chat

**Create event room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "webinar-spring-boot-2024"}'
```

**Moderator joins**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/webinar-spring-boot-2024/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "moderator_alex"}'
```

**Attendees join**
```bash
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/chatapp/chatrooms/webinar-spring-boot-2024/join \
    -H "Content-Type: application/json" \
    -d "{\"participant\": \"attendee_$i\"}"
done
```

**Live Q&A**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/webinar-spring-boot-2024/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "moderator_alex", "message": "Welcome everyone! Feel free to ask questions."}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/webinar-spring-boot-2024/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "attendee_1", "message": "What is the best way to handle exceptions in Spring Boot?"}'

curl -X POST http://localhost:8080/api/chatapp/chatrooms/webinar-spring-boot-2024/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "moderator_alex", "message": "Great question! Use @ControllerAdvice for global exception handling."}'
```

## Error Handling Examples

### Error 1: Duplicate Room Creation

**Attempt to create existing room**
```bash
# First creation - Success
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "duplicate-test"}'

# Second creation - Error
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "duplicate-test"}'
```

Response (409 Conflict):
```json
{
  "message": "Chat room 'duplicate-test' already exists",
  "status": "error"
}
```

### Error 2: Joining Non-existent Room

**Attempt to join non-existent room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/nonexistent-room/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "test_user"}'
```

Response (404 Not Found):
```json
{
  "message": "Chat room 'nonexistent-room' not found",
  "status": "error"
}
```

### Error 3: Sending to Non-existent Room

**Attempt to send message to non-existent room**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/nonexistent-room/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "test_user", "message": "Hello"}'
```

Response (404 Not Found):
```json
{
  "message": "Chat room 'nonexistent-room' not found",
  "status": "error"
}
```

### Error 4: Validation Errors

**Empty room name**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": ""}'
```

Response (400 Bad Request):
```json
{
  "roomName": "Room name is required"
}
```

**Empty participant name**
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
  -H "Content-Type: application/json" \
  -d '{"participant": ""}'
```

Response (400 Bad Request):
```json
{
  "participant": "Participant name is required"
}
```

## Best Practices

### 1. Room Naming Convention

Use descriptive, hyphenated names:
```bash
# Good
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "backend-team-standup"}'

# Avoid spaces (use hyphens instead)
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "backend-team-standup"}'
```

### 2. Participant Naming

Use unique identifiers:
```bash
# Good - includes role/identifier
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "dev_john_123"}'

# Better - with timestamp for guest users
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
  -H "Content-Type: application/json" \
  -d '{"participant": "guest_1704096000"}'
```

### 3. Message History Pagination

Start with small limits and increase as needed:
```bash
# Get recent messages
curl http://localhost:8080/api/chatapp/chatrooms/general/messages?limit=10

# Get more history if needed
curl http://localhost:8080/api/chatapp/chatrooms/general/messages?limit=50
```

### 4. Room Cleanup

Delete inactive rooms to save resources:
```bash
# After discussion is complete
curl -X DELETE http://localhost:8080/api/chatapp/chatrooms/completed-project
```

### 5. Batch Operations

Use loops for bulk operations:
```bash
# Create multiple rooms for different teams
for team in frontend backend devops qa; do
  curl -X POST http://localhost:8080/api/chatapp/chatrooms \
    -H "Content-Type: application/json" \
    -d "{\"roomName\": \"team-$team\"}"
done
```

## Testing Real-Time Pub/Sub

### Terminal 1: Subscribe to messages
```bash
redis-cli
SUBSCRIBE chatroom:channel:general
```

### Terminal 2: Send messages via API
```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "tester", "message": "Testing real-time delivery!"}'
```

You will see the message appear in Terminal 1 instantly!

## Performance Tips

### 1. Optimize Message Retrieval
```bash
# Only get what you need
curl http://localhost:8080/api/chatapp/chatrooms/general/messages?limit=5
```

### 2. Concurrent Operations
```bash
# Use parallel requests for better performance
curl -X POST http://localhost:8080/api/chatapp/chatrooms/room1/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "user1", "message": "Hello"}' &

curl -X POST http://localhost:8080/api/chatapp/chatrooms/room2/messages \
  -H "Content-Type: application/json" \
  -d '{"participant": "user2", "message": "Hi"}' &

wait
```

## Integration Examples

### Script: Automated Chat Bot
```bash
#!/bin/bash

ROOM="bot-test"
BOT_NAME="chatbot"

# Create room
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d "{\"roomName\": \"$ROOM\"}"

# Join room
curl -X POST http://localhost:8080/api/chatapp/chatrooms/$ROOM/join \
  -H "Content-Type: application/json" \
  -d "{\"participant\": \"$BOT_NAME\"}"

# Send periodic messages
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/chatapp/chatrooms/$ROOM/messages \
    -H "Content-Type: application/json" \
    -d "{\"participant\": \"$BOT_NAME\", \"message\": \"Bot message $i\"}"
  sleep 2
done
```

---

**For more information, see README.md and SETUP_GUIDE.md**
