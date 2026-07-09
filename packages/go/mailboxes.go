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
// send-from identity: active=true AND the parent domain is verified. This
// is the "from" picker source for compose and bulk-send UIs.
func (m *Mailboxes) ListSendable(ctx context.Context) ([]Mailbox, error) {
	var out []Mailbox
	if err := m.http.doRequest(ctx, "GET", "/v1/mailboxes/sendable", nil, &out); err != nil {
		return nil, err
	}
	return out, nil
}

// ListMine returns the mailboxes assigned to the authenticated user.
func (m *Mailboxes) ListMine(ctx context.Context) ([]Mailbox, error) {
	var out []Mailbox
	if err := m.http.doRequest(ctx, "GET", "/v1/mailboxes/mine", nil, &out); err != nil {
		return nil, err
	}
	return out, nil
}

// Get fetches a single mailbox by id.
func (m *Mailboxes) Get(ctx context.Context, id string) (*Mailbox, error) {
	var out Mailbox
	if err := m.http.doRequest(ctx, "GET", "/v1/mailboxes/"+url.PathEscape(id), nil, &out); err != nil {
		return nil, err
	}
	return &out, nil
}

// Create registers a new mailbox on a domain owned by the org. LocalPart is the
// part before the @; the full Address is derived from it and the domain.
// Creating a mailbox consumes the org's ICTA-approved allocation. It returns the
// new mailbox plus its one-time app password and client settings; the app
// password is shown only once. A mailbox only becomes sendable once it is active
// and its parent domain is verified.
func (m *Mailboxes) Create(ctx context.Context, params CreateMailboxParams) (*MailboxCreateResult, error) {
	var out MailboxCreateResult
	if err := m.http.doRequest(ctx, "POST", "/v1/mailboxes/", params, &out); err != nil {
		return nil, err
	}
	return &out, nil
}

// Update changes a mailbox's display name and/or quota.
func (m *Mailboxes) Update(ctx context.Context, id string, params UpdateMailboxParams) (*Mailbox, error) {
	var out Mailbox
	if err := m.http.doRequest(ctx, "PATCH", "/v1/mailboxes/"+url.PathEscape(id), params, &out); err != nil {
		return nil, err
	}
	return &out, nil
}

// Activate reactivates a suspended mailbox so it can send again and reappears
// in ListSendable.
func (m *Mailboxes) Activate(ctx context.Context, id string) (*Mailbox, error) {
	var out Mailbox
	if err := m.http.doRequest(ctx, "POST", "/v1/mailboxes/"+url.PathEscape(id)+"/activate", nil, &out); err != nil {
		return nil, err
	}
	return &out, nil
}

// Suspend suspends a mailbox. It drops out of ListSendable and is rejected as a
// send-from address (422).
func (m *Mailboxes) Suspend(ctx context.Context, id string) (*Mailbox, error) {
	var out Mailbox
	if err := m.http.doRequest(ctx, "POST", "/v1/mailboxes/"+url.PathEscape(id)+"/suspend", nil, &out); err != nil {
		return nil, err
	}
	return &out, nil
}

// Remove deletes a mailbox. A mailbox referenced by a scheduled send or an
// in-flight broadcast cannot be deleted (409).
func (m *Mailboxes) Remove(ctx context.Context, id string) error {
	return m.http.doRequest(ctx, "DELETE", "/v1/mailboxes/"+url.PathEscape(id), nil, nil)
}
