# TaifaMail.Sdk

Official .NET client for [Taifa Mail](https://govconnect.ke). Send receipts, confirmations,
and campaigns from your institution's official domain.

Targets `netstandard2.0` and `net8.0`, so it works from .NET Framework, .NET Core,
.NET 8, and Unity.

## Install

```bash
dotnet add package TaifaMail.Sdk
```

## Usage

```csharp
using TaifaMail.Sdk;

var taifamail = new TaifaMailClient("tfm_k_your_api_key");

var result = await taifamail.SendAsync(new SendEmail
{
    From = new Address("hello@yourdomain.com", "Your Shop"),
    To = { "customer@example.com" },
    Subject = "Your receipt",
    Html = "<p>Thanks for your order.</p>",
    Text = "Thanks for your order.",
});

Console.WriteLine($"queued {result.Id}");
```

`Address` converts implicitly from a string, so `To = { "a@example.com" }` works.

### More

```csharp
await taifamail.SendBatchAsync(new[] { /* up to 500 emails per request */ });
var email = await taifamail.GetAsync(result.Id);          // status
await taifamail.ValidateAsync("someone@example.com");      // address check

// Scheduling
await taifamail.SendAsync(new SendEmail { /* … */, SendAt = DateTimeOffset.UtcNow.AddHours(1) });

// Domains
var domains = await taifamail.Domains.ListAsync();
await taifamail.Domains.CreateAsync("send.yourdomain.com");

// Mailboxes (sending identities)
var mailboxes = await taifamail.Mailboxes.ListAsync();
var sendable = await taifamail.Mailboxes.ListSendableAsync();
await taifamail.Mailboxes.CreateAsync(email: "hello@yourdomain.com", domainId: "dom_1", displayName: "Hello");
await taifamail.Mailboxes.SetActiveAsync(id, isActive: false);

// Contacts & bulk send
var lists = await taifamail.Contacts.ListListsAsync();
await taifamail.Contacts.BulkSendAsync(listId, mailboxId: "mbx_1", subject: "Hi {{name}}", html: "<p>...</p>");
```

### Dependency injection

Pass your own `HttpClient` (e.g. from `IHttpClientFactory`):

```csharp
services.AddHttpClient();
services.AddSingleton(sp =>
    new TaifaMailClient(
        apiKey: config["TaifaMail:ApiKey"]!,
        httpClient: sp.GetRequiredService<IHttpClientFactory>().CreateClient()));
```

### Taifa Mail

This SDK targets Taifa Mail, the government-email platform for Kenya. Mailboxes
are sending identities (one email per mailbox); all send paths (transactional,
bulk, broadcast) route through an active, verified mailbox.

### Errors & retries

Non-2xx responses throw `TaifaMailException` (`.Status`, `.Code`, `.Message`). The client
retries `429` and `5xx` with exponential backoff (configurable via `maxRetries`).

Get an API key at [govconnect.ke](https://govconnect.ke). Docs: <https://govconnect.ke/docs>.

MIT © Taifa Mail
