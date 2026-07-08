# taifa-mail (Python)

Official Python client for [Taifa Mail](https://govconnect.ke). Send receipts,
confirmations, and campaigns from your institution's official domain.

Pure standard library: no runtime dependencies. Python 3.8+.

## Install

```bash
pip install taifa-mail
```

## Usage

```python
from taifa_mail import TaifaMail

taifamail = TaifaMail(api_key="tfm_k_your_api_key")

res = taifamail.emails.send({
    "from": {"email": "hello@yourdomain.com", "name": "Your Shop"},
    "to": "customer@example.com",
    "subject": "Your receipt",
    "html": "<p>Thanks for your order.</p>",
    "text": "Thanks for your order.",
})
print("queued", res["id"])
```

`from`, `to`, `cc`, `bcc` accept a string, a `{"email", "name"}` dict, or a list of either.

### More

```python
taifamail.emails.send_batch([{...}, {...}])      # up to 500 emails per request
taifamail.emails.get(res["id"])                   # status
taifamail.emails.validate({...})                  # dry-run: would this send?
taifamail.domains.list()                          # your sending domains

# Mailboxes: the sending identities available to your institution. There is
# no separate "sender address" concept - contacts.bulk_send() and every other
# send path validate against an active mailbox on a verified domain.
taifamail.mailboxes.list()                          # every mailbox, any status
taifamail.mailboxes.list_sendable()                 # active mailboxes on verified domains
mbx = taifamail.mailboxes.create("registry@ministry.gov.ke", domain_id, display_name="Registry")
taifamail.mailboxes.set_active(mbx["id"], False)    # deactivate
taifamail.mailboxes.remove(mbx["id"])

taifamail.contacts.bulk_send("cl_1", mbx["id"], "Notice for {{name}}", html="<p>Hi {{name}}</p>")

# Scheduling
from datetime import datetime, timedelta, timezone
taifamail.emails.send({..., "send_at": datetime.now(timezone.utc) + timedelta(hours=1)})
```

### Errors and retries

Non-2xx responses raise `TaifaMailError` (`.status`, `.code`, `.args[0]` message).
The client retries 429 and 5xx with exponential backoff (configurable via
`max_retries`).

Get an API key at [govconnect.ke](https://govconnect.ke). Docs: <https://govconnect.ke/docs>.

MIT (c) Taifa Mail
