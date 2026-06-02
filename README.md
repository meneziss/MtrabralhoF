# Sistema de Envio de E-mails em Lote com RabbitMQ

Aplicação **Java + Spring Boot** que cadastra um grupo de e-mails em banco de dados e
realiza o **envio em lote de forma assíncrona** usando uma fila do **RabbitMQ**.

A requisição de envio **não** dispara os e-mails diretamente: ela publica uma mensagem
na fila (Producer), e um **Consumer** processa essa mensagem depois, enviando os e-mails
para todos os destinatários cadastrados.

## Integrantes

- Nome completo 1
- Nome completo 2
- Nome completo 3

> Substitua pelos nomes do grupo.

---

## Arquitetura

```
   [Front-end HTML]                 [Spring Boot]                       [RabbitMQ]
        |                                |                                  |
        |  POST /api/envios              |                                  |
        |------------------------------> |  EmailController                 |
        |                                |        |                         |
        |                                |   EmailService.solicitarEnvio    |
        |                                |        |  (busca destinatários    |
        |                                |        |   no banco H2)           |
        |                                |   EmailProducer.publicar -------> | exchange -> routingkey -> FILA
        |  202 Accepted (na hora)        |                                  |        |
        | <----------------------------- |                                  |        v
        |                                |   EmailConsumer.consumir <------- | (@RabbitListener)
        |                                |        |                         |
        |                                |   EnvioEmailService.enviar        |
        |                                |   (loop: 1 e-mail por destinatário)
```

**Comunicação assíncrona:** o front-end recebe a resposta `202 Accepted`
imediatamente, enquanto o envio real acontece em segundo plano, consumido da fila.

### Componentes do RabbitMQ (configurados em `RabbitMQConfig`)

| Elemento     | Valor              |
|--------------|--------------------|
| Exchange     | `email.exchange` (Direct) |
| Fila (Queue) | `email.queue`      |
| Routing key  | `email.routingkey` |

---

## Principais classes do projeto

| Camada        | Classe | Responsabilidade |
|---------------|--------|------------------|
| Configuração  | [`RabbitMQConfig`](src/main/java/com/faculdade/emailqueue/config/RabbitMQConfig.java) | Declara fila, exchange, routing key, binding e o conversor JSON |
| Configuração  | [`DataLoader`](src/main/java/com/faculdade/emailqueue/config/DataLoader.java) | Popula e-mails de exemplo na 1ª execução |
| Model (JPA)   | [`Email`](src/main/java/com/faculdade/emailqueue/model/Email.java) | Entidade persistida na tabela `emails` |
| Model (DTO)   | [`MensagemEmail`](src/main/java/com/faculdade/emailqueue/model/MensagemEmail.java) | Objeto que trafega na fila (assunto, corpo, destinatários) |
| Repository    | [`EmailRepository`](src/main/java/com/faculdade/emailqueue/repository/EmailRepository.java) | Acesso ao banco (Spring Data JPA) |
| **Producer**  | [`EmailProducer`](src/main/java/com/faculdade/emailqueue/producer/EmailProducer.java) | Publica a solicitação na exchange/fila |
| **Consumer**  | [`EmailConsumer`](src/main/java/com/faculdade/emailqueue/consumer/EmailConsumer.java) | `@RabbitListener` que consome a fila e envia em lote |
| Service       | [`EmailService`](src/main/java/com/faculdade/emailqueue/service/EmailService.java) | Regras de negócio: cadastra, lista e solicita o envio |
| Service       | [`EnvioEmailService`](src/main/java/com/faculdade/emailqueue/service/EnvioEmailService.java) | Faz o envio (simulado por log ou SMTP real) |
| Controller    | [`EmailController`](src/main/java/com/faculdade/emailqueue/controller/EmailController.java) | API REST consumida pelo front-end |
| Front-end     | [`index.html`](src/main/resources/static/index.html) | Interface web simples |

---

## Tecnologias

- Java 21, Spring Boot 3.3.5
- Spring Web, Spring Data JPA, Spring AMQP (RabbitMQ), Spring Mail
- Banco **H2** (arquivo local em `./data/emaildb`)
- RabbitMQ via **CloudAMQP**
- Front-end HTML/CSS/JS puro

---

## Como executar

> Não é preciso instalar o Maven: use o **Maven Wrapper** (`mvnw`) já incluído.

### 1. Configurar o RabbitMQ (CloudAMQP)

1. Crie uma instância gratuita em <https://www.cloudamqp.com/> (plano *Little Lemur*).
2. No painel da instância, copie os dados de conexão.
3. No arquivo [`application.properties`](src/main/resources/application.properties),
   preencha **uma** das opções:

   **Opção A — URL única (mais simples):** descomente e cole a URL `amqps://...`:
   ```properties
   spring.rabbitmq.addresses=amqps://usuario:senha@host.cloudamqp.com/vhost
   ```

   **Opção B — campos separados:**
   ```properties
   spring.rabbitmq.host=SEU_HOST.cloudamqp.com
   spring.rabbitmq.port=5671
   spring.rabbitmq.username=SEU_USER
   spring.rabbitmq.password=SUA_SENHA
   spring.rabbitmq.virtual-host=SEU_VHOST
   ```
   > CloudAMQP usa TLS na porta **5671** (`amqps`).

### 2. Rodar a aplicação

No PowerShell, dentro da pasta do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

ou, gerando o `.jar`:

```powershell
.\mvnw.cmd -DskipTests package
java -jar target\email-queue-1.0.0.jar
```

### 3. Acessar

| Recurso             | URL |
|---------------------|-----|
| Front-end           | <http://localhost:8080/> |
| API de e-mails      | <http://localhost:8080/api/emails> |
| Console do banco H2 | <http://localhost:8080/h2-console> |

No **H2 Console**, use `JDBC URL: jdbc:h2:file:./data/emaildb`, usuário `sa`, senha em branco,
e consulte `SELECT * FROM EMAILS;` para ver os e-mails cadastrados.

---

## Endpoints da API

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/emails` | Cadastra um e-mail. Body: `{ "nome": "...", "endereco": "..." }` |
| `GET`  | `/api/emails` | Lista os e-mails cadastrados |
| `DELETE` | `/api/emails/{id}` | Remove um e-mail |
| `POST` | `/api/envios` | Publica a solicitação de envio na fila. Body: `{ "assunto": "...", "corpo": "..." }` |

---

## Envio dos e-mails

Por padrão a aplicação roda em **modo simulado** (`app.email.modo-simulado=true`):
o consumidor registra no console/log cada e-mail "enviado". Exemplo de evidência no log:

```
>> [PRODUCER] Solicitação publicada na fila 'email.queue' | assunto='Comunicado' | 3 destinatário(s)
<< [CONSUMER] Mensagem recebida da fila 'email.queue' | assunto='Comunicado'
<< [CONSUMER] (1/3) enviado para ana.souza@exemplo.com
<< [CONSUMER] (2/3) enviado para bruno.lima@exemplo.com
<< [CONSUMER] (3/3) enviado para carla.dias@exemplo.com
<< [CONSUMER] Lote concluído: 3 e-mail(s) processado(s).
```

### Usar SMTP real (Mailtrap) — opcional

No `application.properties`, mude para `app.email.modo-simulado=false` e configure:

```properties
spring.mail.host=sandbox.smtp.mailtrap.io
spring.mail.port=2525
spring.mail.username=SEU_USER_MAILTRAP
spring.mail.password=SUA_SENHA_MAILTRAP
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

---

## Checklist de entrega

- [ ] Link do repositório no GitHub
- [ ] Vídeo explicativo demonstrando o sistema funcionando
- [ ] Nomes completos dos integrantes (preencher acima)
- [ ] Print do RabbitMQ/CloudAMQP mostrando a fila
- [ ] Print do banco (H2 Console) com os e-mails cadastrados
- [ ] Demonstração do front-end
- [ ] Demonstração do envio (logs do console / Mailtrap)
