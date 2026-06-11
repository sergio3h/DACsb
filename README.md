# Sistema de Pagamentos Distribuído com Kafka e Stripe

## Visão Geral
Este projeto demonstra uma arquitetura distribuída para processamento de pagamentos. Consiste em dois microsserviços que se comunicam de forma assíncrona pelo Apache Kafka.

### Fluxo da Arquitetura:
1. **Order Service**: O usuário cria um pedido via API REST → O pedido é salvo no banco de dados → `OrderCreatedEvent` é publicado no Kafka.
2. **Payment Service**: Consome o `OrderCreatedEvent` → Gera um PaymentIntent via API Stripe → Salva o registro de pagamento.
3. **Stripe Gateway**: O usuário conclui o pagamento na página hospedada pela Stripe.
4. **Webhook**: A Stripe notifica o Payment Service por webhook → O status do pagamento é atualizado para `SUCCEEDED`.

## Tecnologias
- **Java 21** e **Spring Boot 3.2.3**
- **Apache Kafka** (mensageria)
- **PostgreSQL** (armazenamento persistente - banco de dados por serviço)
- **Stripe API** (gateway de pagamento)
- **Docker Compose** (orquestração de infraestrutura)
- **SpringDoc OpenAPI (Swagger)** (documentação de API)

## Como Executar

### 1. Configuração da infraestrutura
Inicie os contêineres do Kafka e PostgreSQL:
```bash
cd /home/sergio/Documentos/DAC
docker-compose up -d
```

### 2. Configuração
Atualize o arquivo `.env` com suas credenciais Stripe:
- `STRIPE_SECRET_KEY`: sua chave secreta da Stripe.
- `STRIPE_WEBHOOK_SECRET`: o segredo do webhook fornecido ao criar o endpoint na Stripe.

### 3. Executando os serviços
Execute os serviços com Maven:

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

## Documentação da API
Com os serviços em execução, acesse o Swagger UI:
- Order Service: `http://localhost:8081/swagger-ui.html`
- Payment Service: `http://localhost:8082/swagger-ui.html`

## Guia de Verificação (Postman/Insomnia)

### Teste 1: Criação de Pedido
- **Endpoint**: `POST http://localhost:8081/api/orders`
- **Corpo**:
```json
{
  "customerId": "cust_123",
  "totalAmount": 50.00,
  "currency": "usd"
}
```
- **Esperado**: `202 Accepted` e resposta JSON contendo o `orderId`.

### Teste 2: Verificar Geração de Pagamento
- **Endpoint**: `GET http://localhost:8082/api/payments/history/cust_123`
- **Esperado**: Uma lista contendo um registro de pagamento com status `REQUIRES_ACTION` e um `stripePaymentIntentId`.

### Teste 3: Simular Pagamento Aprovado (Webhook)
Use a Stripe CLI para disparar um evento de webhook:
```bash
stripe trigger payment_intent.succeeded
```
- **Verifique**: Chame `GET http://localhost:8082/api/payments/status/{paymentId}` e confirme que o status está `SUCCEEDED`.

## Checklist de Entregas
- [x] **Spring Boot** utilizado.
- [x] **Apache Kafka** implementado (Producer/Consumer).
- [x] **Stripe Gateway** integrado.
- [x] **Endpoints REST** para Pedido, Pagamento, Status e Histórico.
- [x] **DTOs** e **Tratamento de Exceções** aplicados.
- [x] **Swagger/OpenAPI** incluído.
- [x] **Docker Compose** para deploy simplificado.
# DACsb
