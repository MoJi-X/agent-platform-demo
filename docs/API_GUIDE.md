# API Guide - Intelligent Agent Platform

## Overview

This document provides comprehensive API documentation for the Intelligent Agent Platform microservices.

## Base URLs

- **Auth Service**: `http://localhost:8081/auth`
- **Agent Service**: `http://localhost:8082`
- **Logging Service**: `http://localhost:8083/logs`
- **Monitor Service**: `http://localhost:8084/monitoring`
- **Cost Service**: `http://localhost:8085/costs`

## Authentication

### Register User

```http
POST /auth/register
Content-Type: application/json

{
  "username": "admin",
  "password": "password",
  "email": "admin@example.com",
  "role": "ADMIN",
  "department": "IT"
}
```

**Response (200 OK)**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "role": "ADMIN",
    "department": "IT"
  },
  "message": "User created successfully"
}
```

### Login

```http
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password"
}
```

**Response (200 OK)**
```json
{
  "success": true,
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "token_type": "Bearer"
  },
  "message": "Login successful"
}
```

### Get Current User

```http
GET /auth/me
Authorization: Bearer <access_token>
```

### Refresh Token

```http
POST /auth/refresh
Content-Type: application/json

{
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## Agent Management

### Get Agents

```http
GET /agents?page=0&size=10&sortBy=createdAt&sortDir=desc
X-User-Id: 1
```

**Response (200 OK)**
```json
{
  "success": true,
  "data": {
    "data": [
      {
        "id": 1,
        "name": "MyAgent",
        "description": "A sample AI agent",
        "status": "ACTIVE",
        "framework": "LANGCHAIN",
        "createdAt": "2024-01-01T10:00:00"
      }
    ],
    "total": 1,
    "page": 0,
    "size": 10,
    "hasNext": false,
    "hasPrevious": false
  }
}
```

### Create Agent

```http
POST /agents
Content-Type: application/json
X-User-Id: 1

{
  "name": "MyAgent",
  "description": "A sample AI agent",
  "endpointUrl": "http://agent-endpoint.com",
  "healthCheckUrl": "http://agent-endpoint.com/health",
  "framework": "LANGCHAIN",
  "metadata": {
    "version": "1.0",
    "environment": "production"
  }
}
```

### Update Agent

```http
PUT /agents/1
Content-Type: application/json
X-User-Id: 1

{
  "name": "UpdatedAgent",
  "description": "Updated description",
  "endpointUrl": "http://new-endpoint.com"
}
```

### Update Agent Status

```http
PUT /agents/1/status
Content-Type: application/json
X-User-Id: 1

{
  "status": "ACTIVE"
}
```

### Agent Versions

```http
GET /agents/1/versions
X-User-Id: 1
```

```http
POST /agents/1/versions
Content-Type: application/json
X-User-Id: 1

{
  "version": "1.1.0",
  "config": {
    "temperature": 0.7,
    "maxTokens": 1000
  },
  "promptTemplate": "You are a helpful assistant. Context: {{context}}"
}
```

## Logging

### Collect Log

```http
POST /logs/collect
Content-Type: application/json

{
  "traceId": "trace-123",
  "agentId": "agent-1",
  "userId": "user-1",
  "requestTime": "2024-01-01T10:00:00",
  "responseTime": "2024-01-01T10:00:01",
  "status": "SUCCESS",
  "inputTokens": 100,
  "outputTokens": 200,
  "cost": 0.05,
  "requestData": {
    "prompt": "Hello, how are you?"
  },
  "responseData": {
    "response": "I'm doing well, thank you!"
  },
  "metadata": {
    "model": "gpt-3.5-turbo"
  }
}
```

### Search Logs

```http
GET /logs/search?agentId=agent-1&startTime=2024-01-01T00:00:00&endTime=2024-01-02T00:00:00&page=0&size=10
```

### Get Trace

```http
GET /logs/trace/trace-123
```

### Get Agent Traces

```http
GET /logs/agents/agent-1/traces?startTime=2024-01-01T00:00:00&endTime=2024-01-02T00:00:00
```

## Monitoring

### Get Monitoring Overview

```http
GET /monitoring/overview
```

### Get Agent Metrics

```http
GET /monitoring/agents/1/metrics
```

### Create Alert Rule

```http
POST /monitoring/alerts/rules
Content-Type: application/json

{
  "name": "High Response Time",
  "agentId": 1,
  "metric": "RESPONSE_TIME",
  "operator": "GREATER_THAN",
  "threshold": 5000,
  "condition": "duration > 5000ms",
  "enabled": true
}
```

## Cost Management

### Get Cost Overview

```http
GET /costs/overview
```

### Get Agent Cost Analysis

```http
GET /costs/agents/1/analysis
```

### Get Cost Trends

```http
GET /costs/trends?period=DAILY&days=30
```

## Error Responses

All services use a standard error response format:

```json
{
  "success": false,
  "message": "Error description",
  "errorCode": "ERROR_CODE",
  "timestamp": "2024-01-01T10:00:00"
}
```

### Common Error Codes

- `1000`: Authentication required
- `1001`: Invalid or expired token
- `1002`: Insufficient permissions
- `2000`: Agent not found
- `2001`: Agent already exists
- `9000`: Internal server error
- `9001`: Validation error
- `9002`: Resource not found
- `9003`: Resource already exists

## Pagination

Most list endpoints support pagination with the following query parameters:

- `page`: Page number (0-based, default: 0)
- `size`: Page size (default: 10, max: 100)
- `sortBy`: Field to sort by (default varies by endpoint)
- `sortDir`: Sort direction (`asc` or `desc`, default: `desc`)

Response includes:
- `data`: Array of results
- `total`: Total number of items
- `page`: Current page number
- `size`: Page size
- `hasNext`: Boolean indicating if there's a next page
- `hasPrevious`: Boolean indicating if there's a previous page

## Rate Limiting

API endpoints may be subject to rate limiting. When rate limited, you'll receive:

```http
HTTP/1.1 429 Too Many Requests
Retry-After: 60
```

## Authentication Headers

Most endpoints require authentication:

```http
Authorization: Bearer <access_token>
X-User-Id: <user_id>
```

## Content Types

All requests and responses use JSON:

```
Content-Type: application/json
```

## Date/Time Formats

All timestamps use ISO 8601 format:

```
2024-01-01T10:00:00
```

## Data Types

- `string`: Text values
- `integer`: Whole numbers
- `number`: Decimal numbers
- `boolean`: true or false
- `object`: JSON objects
- `array`: JSON arrays
- `null`: Null values