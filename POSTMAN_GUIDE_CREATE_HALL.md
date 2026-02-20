# Postman Guide: Create a Hall as Provost

This guide shows you how to create a hall using Postman as a PROVOST user.

## Prerequisites

- Server running on `http://localhost:8080` (default port)
- Postman installed

## Step 1: Register a Provost User (if you don't have one)

**Endpoint:** `POST http://localhost:8080/api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "email": "provost@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "gender": "MALE",
  "roles": ["PROVOST"]
}
```

**Response:** You'll receive a JWT token in the response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "id": "uuid-here",
  "email": "provost@example.com",
  "roles": ["PROVOST"]
}
```

**Note:** Save the `accessToken` for the next step.

---

## Step 2: Login as Provost (Alternative to Registration)

If you already have a provost account, use login instead:

**Endpoint:** `POST http://localhost:8080/api/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "email": "provost@example.com",
  "password": "SecurePassword123!"
}
```

**Response:** Same as registration - save the `accessToken`.

---

## Step 3: Create a Hall

**Endpoint:** `POST http://localhost:8080/api/halls`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer YOUR_ACCESS_TOKEN_HERE
```

Replace `YOUR_ACCESS_TOKEN_HERE` with the `accessToken` from Step 1 or 2.

**Body (JSON):**
```json
{
  "name": "Shahidullah Hall",
  "uniqueUsername": "shahidullah-hall",
  "campusName": "Main Campus",
  "description": "A residential hall for undergraduate students",
  "address": "123 University Road, Dhaka",
  "contactEmail": "shahidullah@university.edu",
  "contactPhone": "+8801234567890",
  "maxCapacity": 500
}
```

**Required Fields:**
- `name` (String) - Hall name
- `uniqueUsername` (String) - Unique identifier for the hall (must be unique)

**Optional Fields:**
- `campusName` (String) - Name of the campus
- `description` (String) - Description of the hall
- `address` (String) - Physical address
- `contactEmail` (String) - Contact email
- `contactPhone` (String) - Contact phone number
- `maxCapacity` (Integer) - Maximum capacity (default: 100)

**Success Response (201 Created):**
```json
{
  "id": "uuid-here",
  "name": "Shahidullah Hall",
  "uniqueUsername": "shahidullah-hall",
  "campusName": "Main Campus",
  "description": "A residential hall for undergraduate students",
  "address": "123 University Road, Dhaka",
  "contactEmail": "shahidullah@university.edu",
  "contactPhone": "+8801234567890",
  "maxCapacity": 500,
  "currentStudents": 0,
  "isActive": true,
  "createdAt": "2026-02-16T10:30:00"
}
```

**Error Responses:**

- **401 Unauthorized:** Missing or invalid token
- **403 Forbidden:** User doesn't have PROVOST role
- **400 Bad Request:** Validation errors (e.g., missing required fields, duplicate uniqueUsername)

---

## Postman Collection Setup

### Collection Variables

Create a Postman collection and set these variables:

1. `base_url` = `http://localhost:8080`
2. `access_token` = (will be set automatically after login)

### Request 1: Register Provost
- Method: POST
- URL: `{{base_url}}/api/auth/register`
- Body: (as shown in Step 1)
- Tests Tab: Add this script to save the token:
```javascript
if (pm.response.code === 200) {
    const jsonData = pm.response.json();
    pm.collectionVariables.set("access_token", jsonData.accessToken);
}
```

### Request 2: Create Hall
- Method: POST
- URL: `{{base_url}}/api/halls`
- Headers:
  - `Authorization`: `Bearer {{access_token}}`
  - `Content-Type`: `application/json`
- Body: (as shown in Step 3)

---

## Quick Test Example

**Minimal Request Body:**
```json
{
  "name": "Test Hall",
  "uniqueUsername": "test-hall-001",
  "maxCapacity": 200
}
```

This will create a hall with only the required fields.

---

## Troubleshooting

1. **403 Forbidden:** Make sure your user has the PROVOST role. Check the roles array in the login/register response.

2. **400 Bad Request - Duplicate Username:** The `uniqueUsername` must be unique. Try a different value.

3. **401 Unauthorized:** 
   - Check that the token is included in the Authorization header
   - Make sure the token format is: `Bearer <token>` (with a space)
   - Token might be expired (default expiration: 15 minutes)

4. **Connection Error:** Make sure the server is running on port 8080.
