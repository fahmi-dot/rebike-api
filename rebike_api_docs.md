# Rebike API Documentation

**Version:** 1.1.0  
**Base URL:** https://api.rebike.app/v1  
**Description:** The complete API Specification for the Rebike rental application, fully synchronized with the class diagram.

## Content Type
All API requests and responses use `application/json` content type unless specified otherwise.

## Rate Limiting
API calls are subject to rate limiting. Specific limits will be communicated via response headers.

## Error Response Format
All error responses follow this standard format:
```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable error message",
    "details": "Additional error details (optional)"
  }
}
```

## Table of Contents

- [Authentication](#authentication)
- [General Endpoints](#general-endpoints)
- [Bike Endpoints](#bike-endpoints)
- [Transaction Endpoints](#transaction-endpoints)
- [Partner Endpoints](#partner-endpoints)
- [Admin Endpoints](#admin-endpoints)
- [Data Models](#data-models)

## Authentication

All authenticated endpoints require a Bearer token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

**Token Expiration:** JWT tokens expire after 24 hours. You'll need to login again to get a new token.

**Role-Based Access:**
- 🔓 **Public** - No authentication required
- 🔒 **Customer** - Requires valid JWT token with CUSTOMER role
- 🔒 **Partner** - Requires valid JWT token with PARTNER role  
- 🔒 **Admin** - Requires valid JWT token with ADMIN role

### Register User
**POST** `/auth/register`

Register a new user in the system.

**Request Body:**
```json
{
  "name": "string",
  "email": "user@example.com",
  "password": "string (min 8 characters)",
  "role": "CUSTOMER | PARTNER"
}
```

**Responses:**
- `201` - User registered successfully
- `400` - Bad request (email already exists, invalid data)

### Login User
**POST** `/auth/login`

Login a user to get an access token.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "string"
}
```

**Responses:**
- `200` - Successful login
  ```json
  {
    "accessToken": "jwt-token-string"
  }
  ```
- `401` - Invalid credentials

## General Endpoints

### Get Pickup Points
**GET** `/pickup-points`

Get a list of all available pickup points.

**Response:**
```json
[
  {
    "pointID": 1,
    "locationName": "string",
    "address": "string"
  }
]
```

## Bike Endpoints

### Search Bikes
**GET** `/bikes`

🔓 **Public Endpoint**

Search for available bikes with optional filters.

**Query Parameters:**
- `location` (string, optional) - Pickup location name (exact match)
- `startDate` (string, optional) - Rental start date (format: YYYY-MM-DD)
- `endDate` (string, optional) - Rental end date (format: YYYY-MM-DD)

**Notes:**
- If no parameters provided, returns all available bikes
- Date filters only return bikes available for the entire period
- Results are paginated (default: 50 items per page)

**Response:**
```json
[
  {
    "bikeID": "uuid",
    "name": "string",
    "photoURL": "string",
    "brand": "string",
    "weekdayPricePerDay": 0.0
  }
]
```

### Get Bike Details
**GET** `/bikes/{bikeId}`

🔓 **Public Endpoint**

Get detailed information about a specific bike.

**Path Parameters:**
- `bikeId` (uuid, required) - Unique bike identifier

**Response (200):**
```json
{
  "bikeID": "uuid",
  "name": "string",
  "photoURL": "string",
  "brand": "string",
  "plateNumber": "string",
  "year": 2023,
  "transmission": "string",
  "capacity": "string",
  "weekdayPricePerDay": 0.0,
  "weekendPricePerDay": 0.0,
  "status": "string",
  "usagePolicies": [
    {
      "policyID": "uuid",
      "policyName": "string",
      "description": "string",
      "isPermitted": true
    }
  ]
}
```

## Transaction Endpoints

🔒 **Authentication Required**

### Get Transaction History
**GET** `/transactions`

Get the authenticated user's transaction history.

**Response:**
```json
[
  {
    "transactionID": "uuid",
    "startDate": "2023-01-01",
    "endDate": "2023-01-05",
    "baseCost": 100.0,
    "totalCost": 120.0,
    "paymentStatus": "UNPAID | PENDING_CONFIRMATION | PAID | REFUNDED",
    "bookingStatus": "PENDING | CONFIRMED | IN_PROGRESS | COMPLETED | CANCELLED",
    "additionalFees": [
      {
        "feeID": "uuid",
        "description": "string",
        "amount": 20.0
      }
    ]
  }
]
```

### Create Booking
**POST** `/transactions`

🔒 **Customer Authentication Required**

Create a new bike booking.

**Request Body:**
```json
{
  "bikeId": "uuid (required)",
  "startDate": "2023-01-01 (required, format: YYYY-MM-DD)",
  "endDate": "2023-01-05 (required, format: YYYY-MM-DD)",
  "pickupPointId": 1
}
```

**Business Rules:**
- Start date must be in the future
- End date must be after start date
- Maximum rental period: 30 days
- Bike must be available for the entire period
- Pickup point must exist and be active

**Response:**
- `201` - Booking created successfully (returns TransactionDetailed object)
- `400` - Invalid request (bike unavailable, invalid dates, etc.)
- `404` - Bike or pickup point not found

### Get Transaction Details
**GET** `/transactions/{transactionId}`

Get detailed information about a specific transaction.

**Path Parameters:**
- `transactionId` (uuid) - Transaction identifier

**Response:**
- `200` - Transaction details (TransactionDetailed object)
- `404` - Transaction not found

### Upload Payment Proof
**POST** `/transactions/{transactionId}/payment`

🔒 **Customer Authentication Required**

Upload payment proof for a transaction.

**Path Parameters:**
- `transactionId` (uuid, required) - Transaction identifier

**Request Body:**
- Content-Type: `multipart/form-data`
- Form field: `paymentProof` (file, required)
- Supported formats: JPG, PNG, PDF
- Maximum file size: 5MB

**Business Rules:**
- Transaction must belong to authenticated user
- Transaction status must be PENDING or UNPAID
- Only one payment proof per transaction

**Response:**
- `200` - Payment proof uploaded successfully
- `400` - Invalid file format or size
- `403` - Transaction doesn't belong to user
- `404` - Transaction not found

## Partner Endpoints

🔒 **Authentication Required** (Partner role)

### Update Partner Profile
**PUT** `/partner/profile`

Update the logged-in partner's profile information.

**Request Body:**
```json
{
  "locationName": "string"
}
```

**Response:**
- `200` - Profile updated successfully

### Get Bank Information
**GET** `/partner/bank-info`

Get the logged-in partner's bank information.

**Response:**
```json
{
  "bankName": "string",
  "bankAccountName": "string",
  "bankAccountNumber": "string"
}
```

### Update Bank Information
**PUT** `/partner/bank-info`

Create or update the logged-in partner's bank information.

**Request Body:**
```json
{
  "bankName": "string",
  "bankAccountName": "string",
  "bankAccountNumber": "string"
}
```

**Response:**
- `200` - Bank information updated successfully

### Get Partner's Bikes
**GET** `/partner/bikes`

Get all bikes owned by the logged-in partner.

**Response:**
- Array of BikeDetailed objects

### Add New Bike
**POST** `/partner/bikes`

Add a new bike to the partner's inventory.

**Request Body:**
```json
{
  "name": "string",
  "photoURL": "string",
  "plateNumber": "string",
  "brand": "string",
  "year": 2023,
  "transmission": "string",
  "capacity": "string",
  "weekdayPricePerDay": 0.0,
  "weekendPricePerDay": 0.0,
  "stock": 1
}
```

**Response:**
- `201` - Bike added successfully

### Update Bike
**PUT** `/partner/bikes/{bikeId}`

Update a bike in the partner's inventory.

**Path Parameters:**
- `bikeId` (uuid) - Bike identifier

**Request Body:**
- Same as Add New Bike

**Response:**
- `200` - Bike updated successfully

### Delete Bike
**DELETE** `/partner/bikes/{bikeId}`

Delete a bike from the partner's inventory.

**Path Parameters:**
- `bikeId` (uuid) - Bike identifier

**Response:**
- `204` - Bike deleted successfully
- `404` - Bike not found

## Admin Endpoints

🔒 **Authentication Required** (Admin role)

### Verify Partner
**POST** `/admin/partners/{partnerId}/verify`

Verify a new partner.

**Path Parameters:**
- `partnerId` (uuid) - Partner identifier

**Request Body:**
```json
{
  "isVerified": true
}
```

**Response:**
- `200` - Partner verified successfully

### Verify Payment
**POST** `/admin/transactions/{transactionId}/verify-payment`

Verify or reject a payment for a transaction.

**Path Parameters:**
- `transactionId` (uuid) - Transaction identifier

**Request Body:**
```json
{
  "isValid": true,
  "reason": "string (required if isValid is false)"
}
```

**Response:**
- `200` - Payment verification processed

## Data Models

### PickupPoint
```json
{
  "pointID": "integer",
  "locationName": "string",
  "address": "string"
}
```

### UsagePolicy
```json
{
  "policyID": "uuid",
  "policyName": "string",
  "description": "string",
  "isPermitted": "boolean"
}
```

### AdditionalFee
```json
{
  "feeID": "uuid",
  "description": "string",
  "amount": "number"
}
```

### BankInfo
```json
{
  "bankName": "string (nullable)",
  "bankAccountName": "string (nullable)",
  "bankAccountNumber": "string (nullable)"
}
```

### BikeSummary
```json
{
  "bikeID": "uuid",
  "name": "string",
  "photoURL": "string",
  "brand": "string",
  "weekdayPricePerDay": "number"
}
```

### BikeDetailed
Extends BikeSummary with additional fields:
```json
{
  "plateNumber": "string",
  "year": "integer",
  "transmission": "string",
  "capacity": "string",
  "weekendPricePerDay": "number",
  "status": "string",
  "usagePolicies": "array of UsagePolicy"
}
```

### TransactionDetailed
```json
{
  "transactionID": "uuid",
  "startDate": "date",
  "endDate": "date",
  "baseCost": "number",
  "totalCost": "number",
  "paymentStatus": "UNPAID | PENDING_CONFIRMATION | PAID | REFUNDED",
  "bookingStatus": "PENDING | CONFIRMED | IN_PROGRESS | COMPLETED | CANCELLED",
  "additionalFees": "array of AdditionalFee"
}
```

## Status Codes

- `200` - OK - Request successful
- `201` - Created - Resource created successfully  
- `204` - No Content - Request successful, no response body
- `400` - Bad Request - Invalid request data or business rules violated
- `401` - Unauthorized - Authentication required or invalid token
- `403` - Forbidden - Valid authentication but insufficient permissions
- `404` - Not Found - Requested resource doesn't exist
- `409` - Conflict - Resource already exists or conflicting state
- `422` - Unprocessable Entity - Valid syntax but semantic errors
- `429` - Too Many Requests - Rate limit exceeded
- `500` - Internal Server Error - Server error

## Date Formats

All dates in the API use **ISO 8601** format:
- Date only: `YYYY-MM-DD` (e.g., "2023-12-25")
- Date with time: `YYYY-MM-DDTHH:mm:ssZ` (e.g., "2023-12-25T10:30:00Z")

## Pagination

Endpoints that return lists support pagination:
```json
{
  "data": [...],
  "pagination": {
    "page": 1,
    "limit": 50,
    "total": 150,
    "totalPages": 3
  }
}
```

Query parameters for pagination:
- `page` (integer, default: 1) - Page number
- `limit` (integer, default: 50, max: 100) - Items per page

## Common Business Rules

**Bike Availability:**
- Bikes with status "MAINTENANCE" or "UNAVAILABLE" cannot be booked
- Stock must be > 0 for booking

**Rental Periods:**
- Minimum rental: 1 day
- Maximum rental: 30 days  
- Weekend pricing applies to Saturday-Sunday
- Weekday pricing applies to Monday-Friday

**Payment Process:**
1. Create booking (status: PENDING, payment: UNPAID)
2. Upload payment proof (payment: PENDING_CONFIRMATION)
3. Admin verification (payment: PAID/REFUNDED, booking: CONFIRMED/CANCELLED)