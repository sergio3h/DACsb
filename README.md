# Distributed Payment System with Kafka & Stripe Integration

## Overview
This project demonstrates a distributed architecture for payment processing. It consists of two microservices that communicate asynchronously via Apache Kafka.

### Architecture Flow:
1. **Order Service**: User creates an order via REST API $\rightarrow$ Order is saved in DB $\rightarrow$ `OrderCreatedEvent` is published to Kafka.
2. **Payment Service**: Consumes `OrderCreatedEvent` $\rightarrow$ Generates a PaymentIntent via Stripe API $\rightarrow$ Saves payment record.
3. **Stripe Gateway**: The user completes the payment on Stripe's hosted page.
4. **Webhook**: Stripe notifies the Payment Service via a webhook $\rightarrow$ Payment status is updated to `SUCCEEDED`.

## Tech Stack
- **Java 21** & **Spring Boot 3.2.3**
- **Apache Kafka** (Messaging)
- **PostgreSQL** (Persistent Storage - Database per service)
- **Stripe API** (Payment Gateway)
- **Docker Compose** (Infrastructure Orchestration)
- **SpringDoc OpenAPI (Swagger)** (API Documentation)

## Getting Started

### 1. Infrastructure Setup
Start the Kafka and PostgreSQL containers:
```bash
cd /home/sergio/Documentos/DAC
docker-compose up -d
```

### 2. Configuration
Update the `.env` file with your Stripe credentials:
- `STRIPE_SECRET_KEY`: Your Stripe secret key from the Dashboard.
- `STRIPE_WEBHOOK_SECRET`: The secret provided when you create a webhook endpoint in Stripe.

### 3. Running the Services
You can run the services using Maven:

**Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

**Payment Service:**
```bash
cd payment-service
mvn spring-boot:run
```

## API Documentation
Once the services are running, access the Swagger UI:
- Order Service: `http://localhost:8081/swagger-ui.html`
- Payment Service: `http://localhost:8082/swagger-ui.html`

## Verification Guide (Postman/Insomnia)

### Test 1: Order Creation
- **Endpoint**: `POST http://localhost:8081/api/orders`
- **Body**:
```json
{
  "customerId": "cust_123",
  "totalAmount": 50.00,
  "currency": "usd"
}
```
- **Expected**: `202 Accepted` and a JSON response containing the `orderId`.

### Test 2: Verify Payment Generation
- **Endpoint**: `GET http://localhost:8082/api/payments/history/cust_123`
- **Expected**: A list containing a payment record with status `REQUIRES_ACTION` and a `stripePaymentIntentId`.

### Test 3: Simulate Payment Success (Webhook)
Use the Stripe CLI to trigger a webhook event:
```bash
stripe trigger payment_intent.succeeded
```
- **Verify**: Call `GET http://localhost:8082/api/payments/status/{paymentId}` and ensure status is `SUCCEEDED`.

## Deliverables Check
- [x] **Spring Boot** utilized.
- [x] **Apache Kafka** implemented (Producer/Consumer).
- [x] **Stripe Gateway** integrated.
- [x] **REST Endpoints** for Order, Payment, Status, and History.
- [x] **DTOs** and **Exception Handling** applied.
- [x] **Swagger/OpenAPI** documentation included.
- [x] **Docker Compose** for easy deployment.
# DACsb
