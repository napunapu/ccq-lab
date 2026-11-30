# Kestrel Wholesale: error handling in the order service

Synthetic; for the course's labs.

## 1. Purpose

How the order service's integration flows tell a caller that a request
failed, so that callers can handle errors the same way everywhere.

## 2. Kinds of error

- **Validation error:** the request itself is wrong, such as a missing
  or invalid field. The flow raises an `IllegalArgumentException`. The
  caller can correct the request and send it again
- **Backend error:** a system behind the flow, such as the ERP, did not
  answer or failed. Any other exception. The caller can retry later

## 3. Logging

Every error is logged with the message processing log's id. Payloads
are never logged.

## 4. Response to the caller

The response has a JSON body and an HTTP status:

| Kind of error    | HTTP status | `error`      |
| ---------------- | ----------- | ------------ |
| Validation error | 400         | `validation` |
| Backend error    | 500         | `backend`    |

The body has exactly these fields:

- `error`: the kind of error, from the table above
- `message`: the exception's message, as it is
- `correlationId`: the value of the request's header
  `X-Correlation-ID`, so that the caller can match the error to its
  request

Example, for a request without a customer id:

```text
status 400
{"error": "validation", "message": "customerId missing", "correlationId": "c-1001"}
```

## 5. Alerts

Backend errors also send an alert to the integration team.
