# Taifa Mail Go SDK

Official Go client for the [Taifa Mail](https://govconnect.ke) API: email
sending, domains, contacts, suppressions, templates, and webhooks.

Stdlib only. Go 1.21+. MIT licensed.

## Install

```sh
go get github.com/GovConnectKenya/taifa-mail-go
```

```go
import taifamail "github.com/GovConnectKenya/taifa-mail-go"
```

## Quickstart

```go
package main

import (
	"context"
	"log"

	taifamail "github.com/GovConnectKenya/taifa-mail-go"
)

func main() {
	client := taifamail.New("axm_k_...")

	resp, err := client.Emails.Send(context.Background(), taifamail.SendEmail{
		From:    taifamail.Addr("hello@yourdomain.com"),
		To:      []taifamail.Address{taifamail.Addr("customer@example.com")},
		Subject: "Your receipt",
		HTML:    "<p>Thanks for your order.</p>",
	})
	if err != nil {
		log.Fatal(err)
	}
	log.Printf("queued %s (%s)", resp.ID, resp.Status)
}
```

A sender or recipient is an `Address`. Use `taifamail.Addr("a@b.io")` for the
common case, or build one with a display name:

```go
taifamail.Address{Email: "a@b.io", Name: "Support"}
```

## Configuration

`New` takes the API key and optional functional options:

```go
client := taifamail.New(
	"axm_k_...",
	taifamail.WithBaseURL("https://govconnect.ke"), // default
	taifamail.WithMaxRetries(3),                    // default
	taifamail.WithTimeout(30*time.Second),          // default
	taifamail.WithHTTPClient(myHTTPClient),         // optional
)
```

The client retries `429` and `5xx` responses with exponential backoff,
honoring the `Retry-After` header. It never retries other `4xx` responses.

## Errors

Every method returns an `error` that is a `*taifamail.Error` on a non-2xx response
or a transport failure:

```go
_, err := client.Emails.Send(ctx, msg)
if err != nil {
	var ae *taifamail.Error
	if errors.As(err, &ae) {
		log.Printf("status=%d code=%s message=%s", ae.Status, ae.Code, ae.Message)
	}
}
```

`Status` is `0` for a network/transport failure with no HTTP response.

## Resources

- `client.Emails` - Send, SendBatch, Validate, List, Get, Events, Retry,
  Search, ListScheduled, CancelScheduled, SendScheduledNow, Updates,
  GetSavedSearches, SetSavedSearches.
- `client.Domains` - List, Create, Get, Delete, Verify, Health, Diagnose,
  MxStatus, PublishedRecords, RotateDkim, Transfer, CheckAvailability, Check.
- `client.Contacts` - ListLists, CreateList, GetList, UpdateList, DeleteList,
  AddContact, RemoveContact, UploadCSV, BulkSend.
- `client.Suppressions` - List, Add, BulkUpload, Remove.
- `client.Templates` - List, Create, Get, Update, Delete, Duplicate.
- `client.Webhooks` - List, Create, Update, Delete, Test, ListDeliveries,
  GetDelivery.

### Pagination

Pagination is zero-based: `Page: 0` is the first page. Most list endpoints
return a bare slice. Suppressions list and webhook deliveries return a
`Page[T]` envelope:

```go
page, _ := client.Suppressions.List(ctx, taifamail.ListSuppressionsParams{Page: 0, Limit: 50})
for _, s := range page.Items {
	log.Println(s.EmailAddress)
}
log.Printf("%d total", page.Total)
```

### CSV uploads

`Contacts.UploadCSV` and `Suppressions.BulkUpload` send the file as
`multipart/form-data` under the field name `file`:

```go
data, _ := os.ReadFile("contacts.csv")
res, _ := client.Contacts.UploadCSV(ctx, listID, data, "contacts.csv")
log.Printf("imported %d, skipped %d", res.Imported, res.Skipped)
```

## Not yet covered

The advanced domain endpoints (ns-provider, BIMI, domain-connect) are not
wrapped in this version.

## License

MIT
