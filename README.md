# ProjetoPicpay

Sistema de transferência entre usuários dividido em três serviços Spring Boot que se comunicam por Kafka.

| Serviço | Porta | Papel |
|---|---|---|
| **Order** | 8081 | Expõe a API REST, cria usuários e registra a solicitação de transferência |
| **Payment** | 8082 | Consome as solicitações, consulta o autorizador externo e liquida a transferência |
| **Notify** | 8083 | Consome o resultado e notifica os envolvidos |

## Fluxo de uma transferência

```
POST /transfer  →  Order grava tb_transfer (PENDING) e publica em transfer_requests
                        ↓
                   Payment consulta o autorizador externo,
                   debita o pagador, credita o recebedor,
                   grava APPROVED ou DECLINED e publica em transfer-notify
                        ↓
                   Notify imprime as notificações no console
```

Order e Payment publicam pelo padrão **outbox transacional**: o evento é gravado na tabela `tb_outbox` na mesma transação da mudança de estado, e um relay agendado o envia ao Kafka. Isso garante que nunca exista transferência sem evento nem evento sem transferência.

## Pré-requisitos

- JDK 21+
- Docker e Docker Compose
- Maven

## Ordem de execução

A ordem importa: o **Order é o dono do schema**. Ele roda as migrations do Flyway; Payment e Notify sobem com `ddl-auto: validate` e falham se as tabelas ainda não existirem.

Os três serviços compartilham o banco `order_db`. Isso é necessário porque o Payment precisa alterar saldo e status na mesma transação, e transação só é atômica dentro de um banco.

**1. Subir a infraestrutura**

```bash
docker compose up -d
```

Sobe o Postgres (`localhost:5433`), o Kafka (`localhost:9092`) e o Kafka UI (http://localhost:8080).

**2. Subir o Order** — cria as tabelas

```bash
mvn -pl Order spring-boot:run
```

**3. Subir o Payment**

```bash
mvn -pl Payment spring-boot:run
```

**4. Subir o Notify**

```bash
mvn -pl Notify spring-boot:run
```

Payment e Notify podem subir em qualquer ordem entre si, desde que depois do Order.

### Recriar o banco do zero

Se uma migration mudar, o Flyway acusa divergência de checksum. Para zerar:

```bash
docker compose down -v
docker compose up -d
```

## Endpoints

Todos no Order, em `http://localhost:8081`.

### Criar usuário

```
POST /user/create
Content-Type: application/json
```

```json
{
  "nome": "Alice Souza",
  "cpf": "12345678901",
  "email": "alice@exemplo.com",
  "senha": "senha123",
  "tipo": "USUARIO"
}
```

`tipo` aceita `USUARIO` ou `LOJISTA`. Lojistas só recebem transferências, nunca enviam.

O usuário é criado com saldo zero. CPF e e-mail precisam ser únicos.

**Resposta `202 Accepted`**

```json
{
  "id": 1,
  "nome": "Alice Souza",
  "cpf": "12345678901",
  "email": "alice@exemplo.com",
  "saldo": 0,
  "tipo": "USUARIO"
}
```

Retorna `400 Bad Request` com corpo vazio se o CPF ou o e-mail já existirem.

```bash
curl -X POST http://localhost:8081/user/create \
  -H "Content-Type: application/json" \
  -d '{"nome":"Alice Souza","cpf":"12345678901","email":"alice@exemplo.com","senha":"senha123","tipo":"USUARIO"}'
```

### Adicionar saldo

```
POST /user/addbalance
Content-Type: application/json
```

```json
{
  "id": 1,
  "valor": 500.00
}
```

O valor precisa ser maior que zero e ter no máximo duas casas decimais — a coluna é `NUMERIC(19,2)` e um valor mais preciso seria arredondado em silêncio.

**Resposta `202 Accepted`** com o corpo `Sucesso!`.

Retorna `400 Bad Request` com a mensagem do erro no corpo se o usuário não existir ou o valor for inválido.

```bash
curl -X POST http://localhost:8081/user/addbalance \
  -H "Content-Type: application/json" \
  -d '{"id":1,"valor":500.00}'
```

### Transferência

```
POST /transfer
Content-Type: application/json
```

```json
{
  "value": 100.00,
  "payer": 1,
  "payee": 2
}
```

`payer` é quem envia, `payee` quem recebe.

**Resposta `200 OK`** com o id da transferência criada no corpo.

A resposta confirma que a **solicitação** foi registrada, não que o dinheiro foi transferido. A transferência nasce `PENDING` e é liquidada de forma assíncrona pelo Payment. Para acompanhar o resultado, consulte o status em `tb_transfer` ou observe o console do Notify.

Retorna `400 Bad Request` com a mensagem do erro em qualquer destes casos:

| Situação | Mensagem |
|---|---|
| Pagador ou recebedor inexistente | `Pagador não encontrado.` / `Recebedor não encontrado.` |
| Pagador é lojista | `Lojistas não podem enviar dinheiro, apenas receber.` |
| Saldo insuficiente | `Saldo insuficiente.` |
| Pagador igual ao recebedor | `Pagador e recebedor não podem ser o mesmo usuário.` |
| Valor zero ou negativo | `O valor da transferência deve ser maior que zero.` |
| Mais de duas casas decimais | `O valor da transferência não pode ter mais de duas casas decimais.` |

```bash
curl -X POST http://localhost:8081/transfer \
  -H "Content-Type: application/json" \
  -d '{"value":100.00,"payer":1,"payee":2}'
```

Se a transferência for aprovada, o console do Notify imprime:

```
[alice@exemplo.com] Transferência de R$100.00 APROVADA para bob@exemplo.com
[bob@exemplo.com] Você recebeu uma transferência de R$100.00 de alice@exemplo.com
```

Se for negada, apenas a primeira linha, com `NEGADA`.

## Autorizador externo

Antes de liquidar, o Payment consulta `https://util.devi.tools/api/v2/authorize` e só aprova se a resposta trouxer `data.authorization: true`.

Falha de rede ou erro 5xx **não** viram recusa: a transação é revertida, a transferência continua `PENDING` e o Kafka reentrega a mensagem. Indisponibilidade de terceiro não deve recusar transferência legítima.

> ⚠️ O `Payment/src/main/resources/application.yml` está com `authorizer.insecure-tls: true`, o que **desativa a validação de certificado TLS** dessa chamada. Foi necessário porque o certificado do mock expirou. Volte para `false` assim que for renovado, e nunca use isso fora do ambiente local.

## Tópicos Kafka

| Tópico | Produtor | Consumidor |
|---|---|---|
| `transfer_requests` | Order | Payment |
| `transfer-notify` | Payment | Notify |

O Kafka UI em http://localhost:8080 permite inspecionar as mensagens.
