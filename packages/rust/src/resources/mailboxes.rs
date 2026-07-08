//! The `mailboxes` resource: manage sending identities.

use reqwest::Method;

use super::urlencode;
use crate::error::Result;
use crate::http::HttpTransport;
use crate::models::{CreateMailbox, Mailbox, ToggleMailbox};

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
    /// `is_active=true` AND the parent domain is verified. This is the "from"
    /// picker source for compose, broadcasts, and contact bulk-sends.
    pub async fn list_sendable(&self) -> Result<Vec<Mailbox>> {
        self.http
            .request(Method::GET, "/v1/mailboxes/sendable")
            .await
    }

    /// Register a new mailbox (sending identity) on a domain owned by the org.
    /// A mailbox only becomes sendable once it is active AND its parent domain
    /// is verified.
    pub async fn create(&self, params: &CreateMailbox) -> Result<Mailbox> {
        self.http
            .request_json(Method::POST, "/v1/mailboxes/", params)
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

    /// Flip a mailbox's active flag. Inactive mailboxes are excluded from
    /// `list_sendable` and rejected as a send-from address (422).
    pub async fn set_active(&self, id: &str, is_active: bool) -> Result<Mailbox> {
        self.http
            .request_json(
                Method::POST,
                &format!("/v1/mailboxes/{}/toggle", urlencode(id)),
                &ToggleMailbox { is_active },
            )
            .await
    }
}
