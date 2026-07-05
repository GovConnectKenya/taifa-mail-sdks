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

taifamail = TaifaMail(api_key="axm_k_your_api_key")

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
taifamail.emails.send_batch([{...}, {...}])      # bare array under the hood
taifamail.emails.get(res["id"])                   # status
taifamail.emails.validate({...})                  # dry-run: would this send?
taifamail.domains.list()                          # your sending domains

# Scheduling (Starter plan and up)
from datetime import datetime, timedelta, timezone
taifamail.emails.send({..., "send_at": datetime.now(timezone.utc) + timedelta(hours=1)})
```

### Errors and retries

Non-2xx responses raise `TaifaMailError` (`.status`, `.code`, `.args[0]` message).
The client retries 429 and 5xx with exponential backoff (configurable via
`max_retries`).

Get an API key at [govconnect.ke](https://govconnect.ke). Docs: <https://govconnect.ke/docs>.

MIT (c) Taifa Mail
