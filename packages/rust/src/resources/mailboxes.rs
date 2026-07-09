//! The `mailboxes` resource: manage sending identities.

use reqwest::Method;

use super::urlencode;
use crate::error::Result;
use crate::http::HttpTransport;
use crate::models::{CreateMailbox, Mailbox, MailboxCreateResult, UpdateMailbox};

/// Accessed as `client.mailboxes()`.
#[derive(Debug, Clone)]
pub struct Mailboxes {
    http: HttpTransport,
}

impl Mailboxes {
    pub(crate) fn new(http: HttpTransport) -> Self {
        Self { http }
    }

    /// List every mailbox registered to the active org, regardless of
    /// active/verification status.
    pub async fn list(&self) -> Result<Vec<Mailbox>> {
        self.http.request(Method::GET, "/v1/mailboxes/").await
    }

    /// List only mailboxes that can currently be used as a send-from identity:
    /// `active=true` AND the parent domain is verified. This is the "from"
    /// picker source for compose, broadcasts, and contact bulk-sends.
    pub async fn list_sendable(&self) -> Result<Vec<Mailbox>> {
        self.http
            .request(Method::GET, "/v1/mailboxes/sendable")
            .await
    }

    /// List the mailboxes assigned to the authenticated user.
    pub async fn list_mine(&self) -> Result<Vec<Mailbox>> {
        self.http.request(Method::GET, "/v1/mailboxes/mine").await
    }

    /// Fetch a single mailbox by id.
    pub async fn get(&self, id: &str) -> Result<Mailbox> {
        self.http
            .request(Method::GET, &format!("/v1/mailboxes/{}", urlencode(id)))
            .await
    }

    /// Register a new mailbox (sending identity) on a domain owned by the org.
    /// The local part is the part before the `@`; the full address is derived
    /// from it and the domain. Returns the new mailbox plus its one-time app
    /// password and client settings; the app password is shown only once. A
    /// mailbox only becomes sendable once it is active AND its parent domain is
    /// verified.
    pub async fn create(&self, params: &CreateMailbox) -> Result<MailboxCreateResult> {
        self.http
            .request_json(Method::POST, "/v1/mailboxes/", params)
            .await
    }

    /// Update a mailbox's display name and/or quota.
    pub async fn update(&self, id: &str, params: &UpdateMailbox) -> Result<Mailbox> {
        self.http
            .request_json(
                Method::PATCH,
                &format!("/v1/mailboxes/{}", urlencode(id)),
                params,
            )
            .await
    }

    /// Reactivate a suspended mailbox so it can send again and reappears in
    /// `list_sendable`.
    pub async fn activate(&self, id: &str) -> Result<Mailbox> {
        self.http
            .request(
                Method::POST,
                &format!("/v1/mailboxes/{}/activate", urlencode(id)),
            )
            .await
    }

    /// Suspend a mailbox. It drops out of `list_sendable` and is rejected as a
    /// send-from address (422).
    pub async fn suspend(&self, id: &str) -> Result<Mailbox> {
        self.http
            .request(
                Method::POST,
                &format!("/v1/mailboxes/{}/suspend", urlencode(id)),
            )
            .await
    }

    /// Remove a mailbox. A mailbox that is referenced by scheduled sends or an
    /// in-flight broadcast cannot be deleted (409).
    pub async fn remove(&self, id: &str) -> Result<()> {
        self.http
            .request_empty(
                Method::DELETE,
                &format!("/v1/mailboxes/{}", urlencode(id)),
            )
            .await
    }
}
