# Loan service API

Developer reference / 8 application routes / Kotlin, Spring MVC and MySQL

[Authentication](#authentication) · [Create](#create-a-loan) · [Retrieve](#retrieve-loans) · [Approve or reject](#approve-or-reject) · [Repayments](#record-a-repayment) · [Errors](#errors-and-retry-guidance)

Use this guide to sign in, create a loan, record a decision and submit repayments. The examples use a local test account and illustrative IDs. Replace IDs and tokens with values from your own responses.

### Endpoint directory

| Method | Path | Required JWT scope | HTTP |
| --- | --- | --- | --- |
| POST | `/v1/auth/login` | Public | 200 |
| POST | `/v1/auth/refresh-token` | See refresh caveat | 200* |
| POST | `/v1/loans` | loans:write | 201 |
| GET | `/v1/loans/{id}` | loans:read | 200 |
| GET | `/v1/loans?borrowerId={id}` | loans:read | 200 |
| PUT | `/v1/loans/{id}/approve` | loans:write | 200 |
| PUT | `/v1/loans/{id}/reject` | loans:write | 200 |
| POST | `/v1/repayments` | repayments:write | 200 |

> [!WARNING]
> The refresh controller declares a successful token response, but its route and decoder configuration can prevent a valid refresh. See [Authentication](#authentication).

### Start a local session

```bash
export BASE="http://127.0.0.1:8080"
curl -i "$BASE/actuator/health"
```

Health is public. The service also exposes /actuator/info behind authentication. Use JSON for request bodies except the raw refresh token. All curl examples use the same shell session.

### Source and verification

Derived from the controllers, DTOs, services, exception handlers, configuration and migrations on main. See [commit 900d3a7](https://github.com/allan2012/upskill-springboot-loan-api/tree/900d3a73b03fbb78266b1e97f134baa26b7ab316). Examples illustrate source behaviour and have not been verified against a running server.

## Authentication

Use the access token for API requests. Keep the refresh token separate.

### POST /v1/auth/login • 200 OK

Send an email and password for an active user. The DTO declares a nonblank email in email format and a nonblank password. The controller omits @Valid, so field validation errors are not guaranteed.

```bash
curl -i -X POST "$BASE/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"REPLACE_ME"}'
```

### LoginResponse

```json
{
  "accessToken": "<access JWT>",
  "refreshToken": "<refresh JWT>",
  "expiresIn": 3600,
  "tokenType": "Bearer"
}
```

Both JWTs currently expire after 3,600 seconds. The subject is the user ID. The access token carries space-separated scopes. Spring maps loans:read to SCOPE_loans:read. Invalid credentials return 401.

```bash
export TOKEN='<accessToken value>'
export REFRESH='<refreshToken value>'
```

### POST /v1/auth/refresh-token • raw text body

```bash
curl -i -X POST "$BASE/v1/auth/refresh-token" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: text/plain" --data-raw "$REFRESH" 
```

The controller accepts a bare token string and aims to return a new LoginResponse. The example includes a valid access token because the current filter chain requires one on this path.

> [!WARNING]
> Integration caveat   /   SecurityConfig permits /v1/auth/refresh, but the controller maps /v1/auth/refresh-token. AuthService also injects an unqualified JwtDecoder while the access decoder is primary. If refresh fails, log in again. The code has no individual token revocation endpoint.

## Create a loan

POST /v1/loans • loans:write • 201 Created

The borrower must have no PENDING or APPROVED loan. The service creates a PENDING loan and sets the initial outstanding balance equal to the total amount.

| Required field | JSON type | Validation |
| --- | --- | --- |
| principalAmount | Decimal | At least 10.00 |
| interestRate | Decimal | 0.00 through 100.00 inclusive |
| termInMonths | Integer | 1 through 120 inclusive |
| borrowerId | Integer (Long) | Greater than zero |

### Example request

```bash
curl -i -X POST "$BASE/v1/loans" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"principalAmount":10000.00,"interestRate":0.10,
       "termInMonths":3,"borrowerId":42}'
```

### LoanResponse / example created on 1 January 2027

```json
{
  "id": 17,
  "principalAmount": 10000.00,
  "interestRate": 0.10,
  "termInMonths": 3,
  "borrowerId": 42,
  "status": "PENDING",
  "totalAmount": 11000.00,
  "outstandingBalance": 11000.00,
  "dueDate": "2027-04-01"
}
```

> [!WARNING]
> Rate convention   /   The mapper calculates principal + principal × rate. In this version, 0.10 produces 10% interest. Entering 10 produces a total of 110,000 on a principal of 10,000. Confirm the intended unit before using real amounts.

The due date uses the server date at creation plus the term in calendar months. Invalid input returns 400. An existing open loan triggers 409.

## Retrieve loans

GET requests require loans:read. Neither operation accepts a request body.

### GET /v1/loans/{id} • 200 OK

Replace {id} with the numeric loan ID returned at creation. The result is a single LoanResponse with the fields shown in [Create a loan](#create-a-loan). An unknown loan ID returns 404.

```bash
export LOAN_ID=17
curl -i "$BASE/v1/loans/$LOAN_ID" \
  -H "Authorization: Bearer $TOKEN" 
```

### GET /v1/loans • 200 OK

List loans for one borrower. The borrower ID is a required query parameter and is distinct from the loan ID.

| Parameter | Required | Meaning |
| --- | --- | --- |
| borrowerId | Yes | Borrower identifier (Long) |
| page | No | Zero-based index, default 0 |
| size | No | Default 10, maximum 100 |
| sort | No | Default id,asc. Example: id,desc |

```bash
curl -i "$BASE/v1/loans?borrowerId=42&page=0&size=10&sort=id,desc" \
  -H "Authorization: Bearer $TOKEN" 
```

### Page response / example with no matches

```json
{
  "content": [],
  "page": {
    "size": 10, "number": 0,
    "totalElements": 0, "totalPages": 0
  }
}
```

Each content item is a full LoanResponse. For a nonempty page, request the next page while number + 1 is less than totalPages. An empty list is a successful lookup.

## Approve or reject

PUT requests require loans:write. Send the loan ID in the path and leave the body empty.

Choose one action for a PENDING loan. Both endpoints return HTTP 200 and the full LoanResponse on success. Use a different pending loan to try the alternative action.

### PUT /v1/loans/{id}/approve

```bash
curl -i -X PUT "$BASE/v1/loans/$LOAN_ID/approve" \
  -H "Authorization: Bearer $TOKEN" 
```

The status changes to APPROVED. The loan can now accept repayments. The approval step leaves the existing due date and balance unchanged.

### PUT /v1/loans/{id}/reject

```bash
curl -i -X PUT "$BASE/v1/loans/$LOAN_ID/reject" \
  -H "Authorization: Bearer $TOKEN" 
```

The status changes to REJECTED. The repayment service will reject payments against this loan.

### State transitions

| Starting state | Operation | Result |
| --- | --- | --- |
| PENDING | Approve | APPROVED |
| PENDING | Reject | REJECTED |
| APPROVED | Partial repayment | APPROVED |
| APPROVED | Pay remaining balance | PAID |
| Any other state | Invalid transition | 409 Conflict |

A missing loan returns 404. After a conflict, retrieve the loan again before deciding whether to submit another action. Concurrent version conflicts lack a dedicated 409 handler.

> [!WARNING]
> Permission note   /   The controller checks loans:write for both decisions. A token containing only loans:approve does not satisfy that check.

## Record a repayment

POST /v1/repayments • repayments:write • 200 OK

| Field | Type | Rules |
| --- | --- | --- |
| loanId | Long | Required, positive, loan must be APPROVED |
| amount | Decimal | At least 0.01, up to 17 whole and 2 fractional digits |
| channel | String | Required: CASH, BANK or M-PESA |
| transactionId | String or null | Optional, up to 255 characters |

```bash
curl -i -X POST "$BASE/v1/repayments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"loanId":17,"amount":2500.00,"channel":"M-PESA",
       "transactionId":"DEMO-017-01"}'
```

### RepaymentResponse

```json
{
  "id": 81, "loanId": 17, "borrowerId": 42,
  "amount": 2500.00, "repaymentDate": "2027-01-01"
}
```

The loan supplies borrowerId. With 11,000 outstanding, this payment leaves 8,500. Fetch the loan to see the updated balance. A zero balance changes its status to PAID.

> [!WARNING]
> Non-null transaction IDs must be unique per channel. The API has no dedicated duplicate response. Check the recorded payment before retrying an uncertain submission.

## Errors and retry guidance

Use the HTTP status first. Parse the response body only when it is present.

| HTTP | Typical cause |
| --- | --- |
| 400 | Invalid loan or payment fields, or an unreadable request body |
| 401 | Invalid credentials or missing or invalid bearer token |
| 403 | Insufficient authority. Method-level errors may reach the generic handler. |
| 404 | Loan ID does not exist |
| 409 | Loan state prevents the requested operation |
| 422 | Payment exceeds the outstanding balance |
| 500 | Unhandled exception, potentially including a database conflict |

```json
{"status":400,"message":"Validation failed",
 "errors":[{"borrowerId":"must be greater than 0"}]}
```

The errors array is optional. Security filters and framework errors may use a different body.

### Client handling

For a 400 validation response, each item in errors maps a field to its message. A field can appear more than once. Malformed JSON uses a separate 400 response.

```json
{"status":404,"message":"Loan with ID 17 not found","errors":null}
```

For a 409 or 422, fetch the current loan and check its state and balance. For a 500 or timeout after a payment, reconcile the original transaction before attempting another write.

### Implementation notes

V8 initializes existing outstanding balances to zero without reconciling older repayments. Verify historical balances before relying on them. V9 adds uniqueness for channel and transaction ID.

The API currently exposes no repayment history endpoint. Use the loan lookup for current balance and consult the database for individual transaction records in development.
