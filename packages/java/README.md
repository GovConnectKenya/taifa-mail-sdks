# ke.govconnect:taifa-mail-sdk (Java)

Official Java client for [Taifa Mail](https://govconnect.ke). Send receipts, confirmations,
and campaigns from your institution's official domain.

Targets Java 11+. One dependency (Jackson) for JSON.

## Install

Gradle:
```kotlin
implementation("ke.govconnect:taifa-mail-sdk:0.1.0")
```

Maven:
```xml
<dependency>
  <groupId>ke.govconnect</groupId>
  <artifactId>taifa-mail-sdk</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Usage

```java
import ke.govconnect.taifamail.*;

TaifaMailClient taifamail = new TaifaMailClient("tfm_k_your_api_key");

SendEmailResult res = taifamail.send(SendEmail.builder()
    .from("hello@yourdomain.com", "Your Shop")
    .to("customer@example.com")
    .subject("Your receipt")
    .html("<p>Thanks for your order.</p>")
    .text("Thanks for your order.")
    .build());

System.out.println("queued " + res.id);
```

### More

```java
taifamail.sendBatch(List.of(/* up to 500 emails per request */));
EmailRecord email = taifamail.get(res.id);              // status
taifamail.validate("someone@example.com");               // address check
List<DomainRecord> domains = taifamail.listDomains();     // your sending domains

// Mailboxes
List<Mailbox> mailboxes = taifamail.mailboxes().list();
List<Mailbox> sendable = taifamail.mailboxes().listSendable();  // active + verified only
Mailbox created = taifamail.mailboxes().create(MailboxCreateParams.builder()
    .email("hello@yourdomain.com")
    .displayName("Your Institution")
    .domainId(domainUUID)
    .build());
taifamail.mailboxes().setActive(mailboxId, true);
taifamail.mailboxes().remove(mailboxId);

// Bulk send to contact list
BulkSendResult bulk = taifamail.contacts().bulkSend(listId, BulkSendParams.builder()
    .mailboxId(mailboxId)
    .subject("Hello {{name}}")
    .html("<p>Welcome {{email}}</p>")
    .build());

// Scheduling
taifamail.send(SendEmail.builder()
    .from("hello@yourdomain.com").to("a@example.com").subject("s")
    .sendAt(java.time.Instant.now().plusSeconds(3600))
    .build());
```

### Errors and retries

Non-2xx responses throw `TaifaMailException` (`getStatus()`, `getCode()`, `getMessage()`).
The client retries 429 and 5xx with exponential backoff (configurable via the
`maxRetries` constructor argument).

Get an API key at [govconnect.ke](https://govconnect.ke). Docs: <https://govconnect.ke/docs>.

MIT (c) Taifa Mail
