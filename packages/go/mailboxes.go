package taifamail

import (
	"context"
	"net/url"
)

// Mailboxes is the mailboxes resource, reached as client.Mailboxes.
//
// A mailbox is the sending identity a government institution sends from.
// There is no separate "sender address" concept: every send path (Emails.Send,
// Contacts.BulkSend) validates its from address against an active mailbox on
// a verified domain.
type Mailboxes struct {
	http *transport
}

// List returns every mailbox registered to the active org, regardless of
// active or verification status.
func (m *Mailboxes) List(ctx context.Context) ([]Mailbox, error) {
	var out []Mailbox
	if err := m.http.doRequest(ctx, "GET", "/v1/mailboxes/", nil, &out); err != nil {
		return nil, err
	}
	return out, nil
}

// ListSendable returns only mailboxes that can currently be used as a
// send-from identity: is_active=true AND the parent domain is verified. This
// is the "from" picker source for compose and bulk-send UIs.
func (m *Mailboxes) ListSendable(ctx context.Context) ([]Mailbox, error) {
	var out []Mailbox
	if err := m.http.doRequest(ctx, "GET", "/v1/mailboxes/sendable", nil, &out); err != nil {
		return nil, err
	}
	return out, nil
}

// Create registers a new mailbox on a domain owned by the org. A mailbox only
// becomes sendable once it is active and its parent domain is verified.
func (m *Mailboxes) Create(ctx context.Context, params CreateMailboxParams) (*Mailbox, error) {
	var out Mailbox
	if err := m.http.doRequest(ctx, "POST", "/v1/mailboxes/", params, &out); err != nil {
		return nil, err
	}
	return &out, nil
}

// Remove deletes a mailbox. A mailbox referenced by a scheduled send or an
// in-flight broadcast cannot be deleted (409).
func (m *Mailboxes) Remove(ctx context.Context, id string) error {
	return m.http.doRequest(ctx, "DELETE", "/v1/mailboxes/"+url.PathEscape(id), nil, nil)
}

// SetActive flips a mailbox's active flag. Inactive mailboxes are excluded
// from ListSendable and rejected as a send-from address (422).
func (m *Mailboxes) SetActive(ctx context.Context, id string, isActive bool) (*Mailbox, error) {
	var out Mailbox
	body := struct {
		IsActive bool `json:"is_active"`
	}{IsActive: isActive}
	if err := m.http.doRequest(ctx, "POST", "/v1/mailboxes/"+url.PathEscape(id)+"/toggle", body, &out); err != nil {
		return nil, err
	}
	return &out, nil
}
