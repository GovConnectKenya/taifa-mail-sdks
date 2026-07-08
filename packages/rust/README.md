# taifa-mail (Rust)

Async Rust SDK for the [Taifa Mail](https://govconnect.ke) API. Send
transactional and bulk email, manage sending domains, mailboxes, subscriber
lists, suppressions, templates, and webhooks.

Built on `reqwest` and `serde`, with a single transport layer that handles
bearer auth, JSON encoding/decoding, retries on `429`/`5xx` with backoff
(honouring `Retry-After`), multipart uploads, and error mapping.

## Install

```toml
[dependencies]
taifa-mail = "0.1"
tokio = { version = "1", features = ["full"] }
```

## Quickstart

```rust
use taifa_mail::{TaifaMail, SendEmail};

#[tokio::main]
async fn main() -> Result<(), taifa_mail::TaifaMailError> {
    let client = TaifaMail::new(std::env::var("TAIFA_MAIL_API_KEY").unwrap())?;

    let message = SendEmail::builder(
        ("hello@yourdomain.com", "Your Company"),
        "customer@example.com",
        "Your receipt",
    )
    .html("<p>Thanks for your order.</p>")
    .text("Thanks for your order.")
    .tags(vec!["receipt".into()])
    .build();

    let res = client.emails().send(&message).await?;
    println!("queued message {}", res.id);
    Ok(())
}
```

The API key starts with `tfm_k_`. The default base URL is
`https://govconnect.ke`; override it (and retries/timeout) via the builder:

```rust
use std::time::Duration;
use taifa_mail::TaifaMail;

let client = TaifaMail::builder("tfm_k_...")
    .base_url("https://staging.govconnect.ke")
    .max_retries(5)
    .timeout(Duration::from_secs(60))
    .build()?;
# Ok::<(), taifa_mail::TaifaMailError>(())
```

## Resources

Reach each resource through an accessor on the client.

### emails

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::SendEmail;

let a = SendEmail::builder("from@ex.com", "a@ex.com", "Hi A").text("hi").build();
let b = SendEmail::builder("from@ex.com", "b@ex.com", "Hi B").text("hi").build();

client.emails().send(&a).await?;                       // single send
client.emails().send_batch(&[a, b]).await?;            // bare-array batch
client.emails().validate(&SendEmail::builder("from@ex.com", "c@ex.com", "Check").build()).await?;
client.emails().list(None, Some(0), Some(20)).await?;  // page is zero-based
client.emails().get("em_123").await?;
client.emails().events("em_123").await?;
client.emails().retry("em_123").await?;
client.emails().search(Some("status:bounced"), None, None, Some(0), Some(20)).await?;
client.emails().list_scheduled().await?;
client.emails().cancel_scheduled("em_123").await?;
client.emails().send_scheduled_now("em_123").await?;
client.emails().updates("2026-06-13T00:00:00Z").await?;
client.emails().get_saved_searches().await?;
# Ok(())
# }
```

### domains

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::TransferDomain;

client.domains().list().await?;
let domain = client.domains().create("send.yourdomain.com").await?;
client.domains().verify(&domain.id).await?;
client.domains().health(&domain.id).await?;
client.domains().rotate_dkim(&domain.id).await?;
client.domains().transfer(&domain.id, &TransferDomain::new("new-owner@ex.com").note("handover")).await?;
client.domains().check_availability("send.yourdomain.com").await?;
# Ok(())
# }
```

`mx_status` and `published_records` return `serde_json::Value` because their
shapes vary by provider.

### mailboxes

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::CreateMailbox;

client.mailboxes().list().await?;                           // all mailboxes
client.mailboxes().list_sendable().await?;                  // active + verified domain
let mbox = client.mailboxes().create(&CreateMailbox::new("support@yourdomain.com", "dom_123").display_name("Support Team")).await?;
client.mailboxes().set_active(&mbox.id, true).await?;      // toggle active state
client.mailboxes().remove(&mbox.id).await?;                // remove a mailbox
# Ok(())
# }
```

### contacts

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::{AddContact, BulkSend, CreateList};

let list = client.contacts().create_list(&CreateList::new("Newsletter")).await?;
client.contacts().add_contact(&list.id, &AddContact::new("reader@ex.com").name("Reader")).await?;
client.contacts().upload_csv(&list.id, std::fs::read("contacts.csv").unwrap(), "contacts.csv").await?;
client.contacts().bulk_send(&list.id, &BulkSend::new("mbox_123", "Hello {{name}}").html("<p>hi {{name}}</p>")).await?;
# Ok(())
# }
```

`bulk_send` sets `contact_list_id` to the given list id automatically. The `mailbox_id` parameter is the id of the mailbox to send from (see `mailboxes().list_sendable()`).


### suppressions

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::AddSuppression;

let page = client.suppressions().list(Some(0), Some(50), None).await?;  // envelope
println!("{} of {}", page.items.len(), page.total);
client.suppressions().add(&AddSuppression::new("blocked@ex.com").reason("bounce")).await?;
client.suppressions().bulk_upload(b"a@ex.com\nb@ex.com\n".to_vec(), "list.txt").await?;
# Ok(())
# }
```

### templates

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::CreateTemplate;

client.templates().create(&CreateTemplate::new("Welcome").html("<p>Hi {{name}}</p>")).await?;
client.templates().list().await?;
client.templates().duplicate("tpl_1").await?;
# Ok(())
# }
```

### webhooks

```rust
# async fn demo(client: &taifa_mail::TaifaMail) -> Result<(), taifa_mail::TaifaMailError> {
use taifa_mail::{CreateWebhook, UpdateWebhook};

let wh = client.webhooks().create(&CreateWebhook::new("https://ex.com/hook", vec!["email.delivered".into()])).await?;
client.webhooks().update(&wh.id, &UpdateWebhook::default().is_active(false)).await?;
client.webhooks().test(&wh.id).await?;
let deliveries = client.webhooks().list_deliveries(&wh.id, Some(0), Some(20), None).await?;  // envelope
println!("{} deliveries", deliveries.total);
# Ok(())
# }
```

## Error handling

Every method returns `Result<T, TaifaMailError>`. `TaifaMailError` carries `status: u16`,
`code: Option<String>`, and `message: String`, and implements `std::error::Error`.
A `status` of `0` indicates a transport failure with no HTTP response.

```rust
# async fn demo(client: &taifa_mail::TaifaMail) {
match client.emails().get("missing").await {
    Ok(email) => println!("{}", email.email.id),
    Err(e) if e.status == 404 => println!("not found"),
    Err(e) => eprintln!("error {}: {}", e.status, e.message),
}
# }
```

## Pagination

`page` is zero-based everywhere (`page = 0` is the first page). Bare-array
endpoints return a plain `Vec<T>`; envelope endpoints (suppressions list and
webhook deliveries) return `Page<T>` with `items`, `total`, `page`, and `limit`.

## License

MIT
