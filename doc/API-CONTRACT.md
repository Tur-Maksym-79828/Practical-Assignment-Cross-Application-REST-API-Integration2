# Shared API contract

Both applications implement this contract. They may use any language, framework and database.

## Product

| Field         | Type                          | Rules                                      |
|---------------|-------------------------------|--------------------------------------------|
| `id`          | integer                       | assigned by the server                     |
| `name`        | string                        | required, up to 100 characters             |
| `description` | string                        | optional in requests, up to 1000 characters |
| `price`       | number                        | required, 0 or more, up to 2 decimals      |
| `currency`    | string                        | required, three capital letters (`PLN`)    |
| `quantity`    | integer                       | required, 0 or more                        |

## Endpoints

| Method | Path                 | Success              | Errors   |
|--------|----------------------|----------------------|----------|
| GET    | `/api/products`      | 200, array of products | –      |
| GET    | `/api/products/{id}` | 200, product         | 404      |
| POST   | `/api/products`      | 201, created product | 400      |
| PUT    | `/api/products/{id}` | 200, updated product | 400, 404 |
| DELETE | `/api/products/{id}` | 204, no body         | 404      |

## Rules

1. `GET /api/products` returns a plain JSON array, not an object that wraps one.
2. It returns **only the application's own products**. Adding the partner's products would make the applications call each other endlessly.
3. The partner's API is called from the backend, not from browser JavaScript.
4. Unknown JSON fields are ignored, so either side can add fields later.
5. Set a timeout on the call to the partner. If it fails, show a message and keep local products working.
