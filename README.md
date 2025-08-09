# Microsserviços com Quarkus e Apache Kafka

Este projeto demonstra uma arquitetura básica de microsserviços baseada em eventos, utilizando o Apache Kafka como broker de mensageria, com serviços implementados em Quarkus. O Redpanda Console é usado como interface de observabilidade para os tópicos Kafka.
Também aplicamos técnicas de resiliência com o SmallRye Fault Tolerance para aumentar a estabilidade e a tolerância a falhas.

## 🔧 Tecnologias Utilizadas

- Quarkus
- Apache Kafka
- Zookeeper
- Redpanda Console
- Docker / Docker Compose
- Gradle
- Smallrye Fault Tolerance

## 📦 Estrutura dos Microsserviços

- **OrderService**: expõe uma API REST que publica pedidos no tópico Kafka `orders`.
- **PaymentService**: consome do tópico `orders`, simula o pagamento e publica no tópico `payments`.
- **NotificationService**: consome o tópico `payments` e simula o envio de notificações.

## ▶️ Como Executar

### 1. Subir o ambiente Kafka + Redpanda Console

```bash
docker compose up -d
````

> Acesse o Redpanda Console em: [http://localhost:8081](http://localhost:8081)

### 2. Iniciar cada microsserviço

Acesse a pasta de cada serviço (`order-service`, `payment-service`, `notification-service`) e execute:

```bash
./gradlew quarkusDev
```

### 3. Enviar pedidos de teste

Execute no terminal:

```bash
for i in $(seq 1 1000); do
  orderId=$i
  value=$(awk -v min=10 -v max=500 'BEGIN{srand(); print min+rand()*(max-min)}')
  json=$(printf '{"orderId":%d,"value":%.2f}' "$orderId" "$value")
  curl -s -X POST http://localhost:8080/orders -H "Content-Type: application/json" -d "$json" > /dev/null
done
echo "1000 pedidos enviados!"
```

## 📈 Observabilidade

Você pode visualizar os tópicos `orders` e `payments` e as mensagens trafegadas pelo Redpanda Console.

---

## 📁 Estrutura de Diretórios

```
.
├── docker-compose.yml
├── docs
├── notification-service
├── order-service
├── payment-service
└── README.md
```

## 📄 Licença

Este projeto é livre para uso educacional.