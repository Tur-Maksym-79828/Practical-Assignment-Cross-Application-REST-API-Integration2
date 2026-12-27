# Office Corner – Cross-Application REST API Integration

An online marketplace that shows its own products next to products of an external supplier. The supplier is a separate application, Gadget Hub. Each application has its own database, and they exchange data only through REST APIs, in both directions.

|                      | This application (Office Corner) | Partner application (Gadget Hub) |
|----------------------|-------------------------------|-------------------------------------|
| Student ID           | 79828                         | 79828                               |
| Deployed application | TODO                          | TODO                                |
| GitHub repository    | this repository               | TODO                                |

I completed this assignment without a partner, as permitted by the lecturer, and built both applications. They are independent projects with separate repositories, databases and deployments.

## Features

- Create, view, edit and delete our own products in the web interface or through the REST API.
- Show supplier products in a separate, labelled, read-only section.
- Keep working when the supplier's API is down: the supplier section shows a message and retries every 20 seconds, while our own products stay available.

Built with Java 21, Spring Boot, Spring Data JPA, PostgreSQL (H2 for local use) and plain HTML, CSS and JavaScript.

## Architecture

```mermaid
flowchart LR
    U1([User]) --> W1
    U2([User]) --> W2
    subgraph A[Application A: Office Corner]
        W1[Web interface] -->|"/api/products<br/>/api/external-products"| B1[Spring Boot backend]
        B1 --> D1[(PostgreSQL A)]
    end
    subgraph B[Application B: Gadget Hub]
        W2[Web interface] -->|"/api/products<br/>/api/external-products"| B2[Spring Boot backend]
        B2 --> D2[(PostgreSQL B)]
    end
    B1 -->|"GET /api/products (JSON)"| B2
    B2 -->|"GET /api/products (JSON)"| B1
```

The browser never calls the partner application. Our backend does, with a 3-second connection timeout and a 10-second response timeout. `/api/products` returns only our own data, so the two applications cannot call each other in a loop.

## REST API

The format shared by both applications is described in [doc/API-CONTRACT.md](doc/API-CONTRACT.md). Interactive documentation is available at `/swagger-ui.html`.

| Method | Endpoint                 | Description                              | Status codes  |
|--------|--------------------------|------------------------------------------|---------------|
| GET    | `/api/products`          | Our products (called by the partner)     | 200           |
| GET    | `/api/products/{id}`     | One product                              | 200, 400, 404 |
| POST   | `/api/products`          | Create a product                         | 201, 400      |
| PUT    | `/api/products/{id}`     | Update a product                         | 200, 400, 404 |
| DELETE | `/api/products/{id}`     | Delete a product                         | 204, 400, 404 |
| GET    | `/api/external-products` | Supplier products, fetched from the partner | 200        |
| GET    | `/api/info`              | Application information and health check | 200           |

### List products

```bash
curl http://localhost:8081/api/products
```

```json
[
  {
    "id": 1,
    "name": "Office Chair",
    "description": "Ergonomic chair with lumbar support",
    "price": 899.00,
    "currency": "PLN",
    "quantity": 4
  }
]
```

### Get one product

```bash
curl http://localhost:8081/api/products/1
```

The response is a single object in the same format. For an unknown ID the API returns 404:

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "Product 999 not found",
  "instance": "/api/products/999"
}
```

### Create a product

```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Footrest","description":"Adjustable tilt","price":159.90,"currency":"PLN","quantity":6}'
```

```json
{
  "id": 5,
  "name": "Footrest",
  "description": "Adjustable tilt",
  "price": 159.90,
  "currency": "PLN",
  "quantity": 6
}
```

### Update a product

```bash
curl -X PUT http://localhost:8081/api/products/5 \
  -H "Content-Type: application/json" \
  -d '{"name":"Footrest","description":"Adjustable tilt","price":139.90,"currency":"PLN","quantity":4}'
```

The response is the updated product. Invalid data returns 400:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Invalid request content.",
  "instance": "/api/products/5"
}
```

### Delete a product

```bash
curl -X DELETE http://localhost:8081/api/products/5
```

The response is 204 with no body.

### Supplier products

```bash
curl http://localhost:8081/api/external-products
```

```json
{
  "supplier": "Gadget Hub",
  "available": true,
  "message": null,
  "products": [
    {
      "id": 2,
      "name": "Wireless Mouse",
      "description": "Silent clicks, USB-C charging",
      "price": 129.99,
      "currency": "PLN",
      "quantity": 30
    }
  ]
}
```

When the partner's API is down, the endpoint still answers with 200:

```json
{
  "supplier": "Gadget Hub",
  "available": false,
  "message": "The supplier API is temporarily unavailable.",
  "products": []
}
```

## Running locally

Only JDK 21 or newer is needed. Data is kept in an H2 file in `data/`.

```bash
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. The application opens at <http://localhost:8081>.

To see the integration, run both applications from their own folders. Start this one with:

```bash
PARTNER_NAME="Gadget Hub" PARTNER_PRODUCTS_URL=http://localhost:8080/api/products ./mvnw spring-boot:run
```

Start Gadget Hub, which uses port 8080, with:

```bash
PARTNER_NAME="Office Corner" PARTNER_PRODUCTS_URL=http://localhost:8081/api/products ./mvnw spring-boot:run
```

Run the tests with `./mvnw test`.

| Variable                               | Default              | Purpose                                 |
|----------------------------------------|----------------------|-----------------------------------------|
| `PORT`                                 | `8081`               | HTTP port                               |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | local H2 file        | Database connection                     |
| `PARTNER_PRODUCTS_URL`                 | empty                | Full URL of the partner's product list  |
| `PARTNER_NAME`                         | `Partner supplier`   | Supplier name shown in the interface    |
| `APP_NAME`                             | `Office Corner`         | Application name                        |
| `SAMPLE_DATA`                          | `true`               | Add sample products to an empty database |

Deployment steps are in [doc/DEPLOYMENT.md](doc/DEPLOYMENT.md).

## Screenshots

### Local and external products

![Our products and products from Gadget Hub](doc/01-local-and-external.png)

### Supplier API unavailable

![Our products still work while Gadget Hub is stopped](doc/02-supplier-unavailable.png)

## Limitations

The API has no authentication, so anyone with the link can edit the products. This keeps the demo easy to test.
