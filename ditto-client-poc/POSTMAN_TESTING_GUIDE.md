# Postman Testing Guide for Ditto Client POC

## Prerequisites
1. Ensure your Spring Boot application is running on port **8182**
2. Ensure Ditto server is running and accessible at `ws://localhost:8081/ws/2`
3. Verify the Ditto connection is established (check application logs)

## Testing the `/api/things` Endpoint

### Step 1: Create a New Request in Postman

1. Open Postman
2. Click **New** → **HTTP Request**
3. Set the method to **POST**
4. Enter the URL: `http://localhost:8182/api/things`

### Step 2: Configure Headers

1. Go to the **Headers** tab
2. Add the following header:
   - **Key**: `Content-Type`
   - **Value**: `application/json`

### Step 3: Configure Request Body

1. Go to the **Body** tab
2. Select **raw**
3. Select **JSON** from the dropdown (if available) or leave as **Text**
4. Paste one of the example JSON payloads below

### Example 1: Simple Thing (Minimal)

```json
{
  "thingId": "org.eclipse.ditto:my-thing-001",
  "attributes": {
    "manufacturer": "ACME Corp",
    "model": "Widget 3000"
  }
}
```

### Example 2: Thing with Features

```json
{
  "thingId": "org.eclipse.ditto:smart-device-001",
  "attributes": {
    "manufacturer": "TechCorp",
    "model": "SmartSensor Pro",
    "location": "Building A, Floor 3"
  },
  "features": {
    "temperature": {
      "properties": {
        "value": 22.5,
        "unit": "celsius"
      }
    },
    "humidity": {
      "properties": {
        "value": 45,
        "unit": "percent"
      }
    }
  }
}
```

### Example 3: Thing with Policy Reference

```json
{
  "thingId": "org.eclipse.ditto:secure-device-001",
  "policyId": "org.eclipse.ditto:my-policy",
  "attributes": {
    "name": "Secure IoT Device",
    "type": "sensor"
  },
  "features": {
    "status": {
      "properties": {
        "online": true,
        "lastSeen": "2024-01-15T10:30:00Z"
      }
    }
  }
}
```

### Example 4: Thing without thingId (Auto-generated)

```json
{
  "attributes": {
    "name": "Auto-generated Thing",
    "description": "This thing will get an auto-generated ID"
  },
  "features": {
    "sensor": {
      "properties": {
        "reading": 42.0
      }
    }
  }
}
```

## Expected Responses

### Success Response (200 OK)
```json
{
  "thingId": "org.eclipse.ditto:my-thing-001",
  "policyId": null,
  "attributes": {
    "manufacturer": "ACME Corp",
    "model": "Widget 3000"
  },
  "features": {},
  "revision": 1,
  "modified": "2024-01-15T10:30:00.000Z",
  "created": "2024-01-15T10:30:00.000Z"
}
```

### Error Response (500 Internal Server Error)
If there's an error, you'll receive a response like:
```json
{
  "timestamp": "2024-01-15T10:30:00.000+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Error details here",
  "path": "/api/things"
}
```

## Troubleshooting

### Connection Issues
- **Error**: "Failed to connect to Ditto"
  - **Solution**: Verify Ditto server is running at `ws://localhost:8081/ws/2`
  - Check application logs for connection status

### Invalid JSON
- **Error**: "Invalid JSON format"
  - **Solution**: Ensure your JSON is properly formatted
  - Use a JSON validator if needed

### Authentication Issues
- **Error**: "Authentication failed"
  - **Solution**: Verify credentials in `application.yml` match your Ditto instance
  - Default: username: `ditto`, password: `ditto`

### Port Issues
- **Error**: "Connection refused"
  - **Solution**: Ensure Spring Boot app is running on port 8182
  - Check `application.properties` for `server.port` setting

## Quick Test Collection

You can import this as a Postman Collection:

```json
{
  "info": {
    "name": "Ditto Client POC",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Create Simple Thing",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"thingId\": \"org.eclipse.ditto:my-thing-001\",\n  \"attributes\": {\n    \"manufacturer\": \"ACME Corp\",\n    \"model\": \"Widget 3000\"\n  }\n}"
        },
        "url": {
          "raw": "http://localhost:8182/api/things",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8182",
          "path": ["api", "things"]
        }
      }
    }
  ]
}
```

## Notes

- The endpoint returns a `CompletionStage<Thing>`, which Spring Boot handles asynchronously
- The response may take a moment if the Ditto connection is still establishing
- Check application logs for detailed information about the request processing
- Thing IDs should follow the format: `namespace:thing-name` (e.g., `org.eclipse.ditto:my-thing`)

