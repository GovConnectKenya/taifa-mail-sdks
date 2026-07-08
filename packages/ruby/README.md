# taifa-mail (Ruby)

Ruby SDK for the [Taifa Mail](https://govconnect.ke) API. Send email, manage
domains, mailboxes, contacts, suppressions, templates, and webhooks. Zero
runtime dependencies (standard library only). Ruby 3.0+.

## Install

```ruby
# Gemfile
gem "taifa-mail"
```

```sh
bundle install
# or
gem install taifa-mail
```

## Quickstart

```ruby
require "taifa_mail"

client = TaifaMail::Client.new(api_key: ENV.fetch("TAIFA_MAIL_API_KEY"))

# Send a single email. A bare string is sugar for { email: ... }.
result = client.emails.send(
  from: "hello@yourdomain.com",
  to: "customer@example.com",
  subject: "Your receipt",
  html: "<p>Thanks for your order.</p>"
)
puts result[:id]
```

The client exposes seven resources: `emails`, `domains`, `mailboxes`,
`contacts`, `suppressions`, `templates`, and `webhooks`. Methods return
parsed Ruby `Hash`/`Array` values with symbol keys.

### Addresses

Anywhere an address is accepted you may pass a plain string or a hash:

```ruby
client.emails.send(
  from: { email: "hello@yourdomain.com", name: "Acme" },
  to: ["a@example.com", { email: "b@example.com", name: "B" }],
  subject: "Hi",
  text: "Plain text body"
)
```

### Batch and validation

```ruby
client.emails.send_batch([
  { from: "hi@you.io", to: "a@example.com", subject: "1" },
  { from: "hi@you.io", to: "b@example.com", subject: "2" }
])

check = client.emails.validate(from: "hi@you.io", to: "a@example.com", subject: "Test")
puts check[:can_send]
```

### Mailboxes

```ruby
# List all mailboxes for the active org.
client.mailboxes.list

# List only active mailboxes on verified domains (sendable addresses).
client.mailboxes.list_sendable

# Create a new mailbox on a domain.
client.mailboxes.create(
  email: "support@yourdomain.com",
  display_name: "Support Team",
  domain_id: "dom_123"
)

# Toggle a mailbox's active state.
client.mailboxes.set_active("mbox_456", true)

# Remove a mailbox.
client.mailboxes.remove("mbox_456")
```

### Contacts and CSV upload

```ruby
list = client.contacts.create_list(name: "Newsletter")

# Upload accepts raw bytes or a file path.
client.contacts.upload_csv(list[:id], "contacts.csv", filename: "contacts.csv")

client.contacts.bulk_send(
  list[:id],
  mailbox_id: "mbox_123",
  subject: "Hello {{name}}",
  html: "<p>Hi {{name}}</p>"
)
```

### Suppressions, templates, webhooks

```ruby
client.suppressions.add(email: "bounce@example.com")
page = client.suppressions.list(page: 0, limit: 50)  # envelope: items/total/page/limit

client.templates.create(name: "Welcome", html: "<p>Hi</p>", text: "Hi")

hook = client.webhooks.create(url: "https://you.io/hooks", events: ["email.delivered"])
client.webhooks.update(hook[:id], is_active: false)
```

### Errors

Non-2xx responses raise `TaifaMail::Error`:

```ruby
begin
  client.emails.get("nope")
rescue TaifaMail::Error => e
  warn "#{e.status} #{e.code}: #{e.message}"
end
```

A `status` of `0` indicates a transport failure (no HTTP response). Requests
that fail with `429` or `5xx` are retried automatically with backoff, honoring
the `Retry-After` header.

### Configuration

```ruby
TaifaMail::Client.new(
  api_key: "tfm_k_...",
  base_url: "https://govconnect.ke",  # default
  max_retries: 3,                     # default
  timeout: 30                         # seconds, default
)
```

Pagination is zero-based (`page: 0` is the first page).

## License

MIT
