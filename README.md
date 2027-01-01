# Arara Java SDK

[![Java](https://img.shields.io/badge/Java-17%2B-orange)](https://www.java.com/)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)
[![Docs](https://img.shields.io/badge/Docs-docs.ararahq.com-orange)](https://docs.ararahq.com)

SDK oficial em Java para a API da **[AraraHQ](https://ararahq.com)**.

AraraHQ: WhatsApp para empresas brasileiras, com atendimento em equipe com IA, campanhas para a base e sistemas conectados pela API.

## Requisitos

- Java 17 ou superior
- Chave de API da Arara (painel → Configurações → Chaves de API)

## Instalação

A partir da 2.0.0 o SDK é publicado no **Maven Central**, sem repositório extra nem token.

Gradle:

```gradle
dependencies {
    implementation 'com.ararahq:arara-java-sdk:2.1.0'
}
```

Maven:

```xml
<dependency>
    <groupId>com.ararahq</groupId>
    <artifactId>arara-java-sdk</artifactId>
    <version>2.1.0</version>
</dependency>
```

Cada versão também sai no GitHub Packages (`https://maven.pkg.github.com/ararahq/arara-java-sdk`), que exige token com `read:packages` até para leitura.

## Permissões da chave

A API confere a permissão da chave em cada chamada. Chave `ADMIN` libera tudo o que uma chave pode fazer.

- `READ`: consultas de mensagens, templates, campanhas, números, contatos, conversas e extrato (`getWallet().transactions`).
- `MESSAGES_SEND`: envio de mensagens e upload de mídia.
- `TEMPLATES_WRITE`, `CAMPAIGNS_SEND`, `CONTACTS_WRITE`: escrita de templates, campanhas e contatos.
- `ADMIN`: `getAuth().me()`, escrita em conversas e números, `smartLinks`, `optOuts`, consulta da recarga automática e `organizations`.

Só uma pessoa logada altera recarga automática e plano: a API recusa essas escritas a chaves de API (`403 DASHBOARD_ONLY`). Altere pelo painel.

Alguns recursos também dependem do plano da conta e do papel de quem criou a chave. Sem permissão a API responde 403 (`AraraAuthException`).

`getMessages().getById(id)` com 403 de corpo vazio significa mensagem de outra conta (ou inexistente para essa chave): o SDK lança `AraraApiException` com `getCode()` = `NOT_FOUND` e status 403, não erro de autenticação.

Gerenciar chaves de API e o webhook da organização não é possível por chave: faça pelo painel.

## Início rápido

```java
Arara arara = Arara.builder()
        .apiKey(System.getenv("ARARA_API_KEY"))
        .build();

MessageResponse sent = arara.getMessages().send(SendMessageRequest.builder()
        .receiver("+5511999998888")
        .templateName("boas_vindas")
        .templateVariables(List.of("Ana"))
        .build());
```

### Outros tipos de envio

```java
// SMS e e-mail
arara.getMessages().send(SendMessageRequest.builder()
        .channel("email").receiver("ana@example.com").subject("Olá").html("<p>Olá</p>").build());

// Arquivo: suba e envie (body é a legenda)
MediaUploadResponse media = arara.getMedia().upload(Files.readAllBytes(path), "nota.pdf", "application/pdf");
arara.getMessages().send(SendMessageRequest.builder()
        .receiver("+5511999998888").body("Sua nota").mediaUrl(media.getUrl()).build());

// Chave vinculada a número e template: só o telefone e as variáveis
arara.getMessages().sendWithKeyTemplate(KeyTemplateRequest.builder()
        .phone("+5511999998888").variables(List.of("Ana")).build(), "pedido-43");
```

`SendMessageRequest` também aceita `interactive`, `location`, `reaction`, `charge` e `replyTo`.

Uma chave de idempotência em branco é recusada com `AraraException`; espaços nas pontas são removidos.

O `receiver` aceita `whatsapp:+5511999998888`, `+5511999998888` ou só os dígitos (7 a 15 dígitos, mesma regra da API).

### Idempotência e retry

`getMessages().send`, `sendBatch`, `sendWithKeyTemplate` e `getCampaigns().create` **sempre** mandam o header `Idempotency-Key`. Sem chave sua, o SDK gera um UUID v4 por chamada e reutiliza a mesma chave em todos os retries dela, então um timeout nunca vira envio duplicado. Para retentar por conta própria (por exemplo, depois de reiniciar o processo), passe a sua chave:

```java
arara.getMessages().send(request, "pedido-4521-lembrete");
arara.getCampaigns().create(campaign, "campanha-black-friday");
```

O retry automático (padrão 3, `maxRetries`) cobre falha de rede, 5xx e 429, e honra `Retry-After` até 30 s; acima disso não espera e lança a exceção com `getRetryAfter()`. A recusa de frequência de marketing não é repetida. POST e PATCH sem `Idempotency-Key` **nunca** são repetidos; GET, PUT e DELETE sim.

## Recursos

| Serviço | Métodos | Endpoint |
|---|---|---|
| `getMessages()` | `send`, `sendBatch` (até 1000), `sendWithKeyTemplate`, `getById`, `listByBatch` | `/v1/messages` |
| `getMedia()` | `upload` | `/v1/media/upload` |
| `getCampaigns()` | `create`, `list`, `getById`, `cancel` | `/v1/campaigns` |
| `getTemplates()` | `create`, `list`, `getById`, `getStatus`, `delete`, `analytics` | `/v1/templates` |
| `getSmartLinks()` | `create`, `update`, `list`, `stats` | `/v1/smart-links/whatsapp` |
| `getNumbers()` | `list`, `update`, `delete`, `request`, `listRequests`, `sync`, `warming` | `/v1/organizations/me/numbers` |
| `getAuth()` | `me` (ADMIN) | `/auth/me` |
| `getContacts()` | `list`, `importBatch`, `stats`, `reactivationCandidates`, `listTags`, `get`, `update`, `messages` | `/v1/contacts` |
| `getConversations()` | `list`, `leadStats`, `messages`, `reply`, `updateStatus`, `windowStatus` (escrita: ADMIN) | `/v1/conversations` |
| `getWallet()` | `transactions`, `getAutoRecharge`, `updateAutoRecharge` (consultar recarga: ADMIN; alterar: só pessoa logada) | `/v1/wallet` |
| `getOptOuts()` | `list`, `add`, `get`, `remove` (ADMIN) | `/v1/opt-outs` |
| `getOrganizations()` | `me`, `updateBusinessProfile`, `getPlan` (ADMIN), `changePlan` (só pessoa logada) | `/v1/organizations/me` |

### Templates são por id

`getById`, `getStatus`, `delete` e `analytics(id, period)` recebem o **id (UUID)** do template, nunca o nome. Para achar pelo nome, filtre a lista:

```java
PaginatedResponse<TemplateResponse> page = arara.getTemplates().list("boas_vindas", "APPROVED", 0, 50);
UUID id = page.getData().get(0).getId();
```

### Paginação

A API não usa um formato só, e o SDK segue cada endpoint:

- `getTemplates().list` e `getSmartLinks().list` → `PaginatedResponse<T>` com `getData()` e `getPagination()` (`page`, `size`, `totalElements`, `totalPages`).
- `getCampaigns().list` → `CampaignPage` e `getWallet().transactions` → `WalletTransactionPage`, ambos com `getContent()`, `getTotalPages()`, `getTotalElements()`.
- `getContacts().list` → `ContactsListResponse` (`contacts`, `total`, `page`, `size`, `totalPages`).

## Erros

Toda resposta de erro vira exceção; nada é engolido.

```java
try {
    arara.getMessages().send(request);
} catch (PlanFeatureLockedException e) {
    // 403 PLAN_FEATURE_LOCKED
    log.info("Libere {} no plano {} (atual: {})", e.getFeature(), e.getUpgradeTo(), e.getCurrentPlan());
} catch (AraraAuthException e) {
    // 401, ou 403 sem código: chave inválida, expirada ou sem permissão
} catch (AraraRateLimitException e) {
    // 429 depois dos retries; e.getRetryAfter()
} catch (AraraApiException e) {
    // e.getStatusCode(), e.getCode() (ex.: INVALID_RECIPIENT), e.getMessage(), e.getDetails(), e.getRetryAfter()
} catch (AraraNetworkException e) {
    // timeout ou falha de conexão
}
```

Um 403 com código de negócio (`NO_DEDICATED_NUMBER`, `PLAN_LIMIT_REACHED`, `RESOURCE_FORBIDDEN`...) é `AraraApiException` com o código, não erro de autenticação.

## Webhooks

Confira a assinatura antes de ler o corpo, com os bytes exatamente como chegaram. A URL e o segredo são configurados no painel.

```java
boolean valid = WebhookSignature.verify(
        rawBody,
        request.getHeader("X-Arara-Signature"),
        request.getHeader("X-Arara-Timestamp"),
        System.getenv("ARARA_WEBHOOK_SECRET"));
```

A janela contra repetição é de 5 minutos. A mesma entrega pode chegar mais de uma vez: use `X-Arara-Delivery-Id` para descartar repetidas.

## Configuração

```java
Arara arara = Arara.builder()
        .apiKey(apiKey)
        .baseUrl("https://api.ararahq.com")
        .connectTimeout(Duration.ofSeconds(10))
        .readTimeout(Duration.ofSeconds(30))
        .callTimeout(Duration.ofMinutes(2))
        .maxRetries(3)
        .build();
```

## Desenvolvimento

```bash
./gradlew build          # compila, roda os testes (contra servidor HTTP fake) e confere cobertura mínima de 80%
./gradlew jacocoTestReport
```

A publicação é automática: todo push na `main` com versão nova em `gradle.properties` publica no Maven Central (assinado) e no GitHub Packages, e cria a tag `vX.Y.Z` com release.

## Licença

[MIT](LICENSE). Dúvidas: suporte@ararahq.com.
