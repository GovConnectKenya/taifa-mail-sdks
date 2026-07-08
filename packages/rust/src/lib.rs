//! Async Rust SDK for the [Taifa Mail](https://govconnect.ke) API.
//!
//! Send transactional and bulk email, manage sending domains, mailboxes,
//! subscriber lists, suppressions, templates, and webhooks. Built on
//! `reqwest` + `serde`, with a single transport layer that owns bearer auth,
//! JSON, retries on `429`/`5xx` (honouring `Retry-After`), and error mapping
//! to [`TaifaMailError`].
//!
//! # Quickstart
//!
//! ```no_run
//! use taifa_mail::{TaifaMail, SendEmail};
//!
//! #[tokio::main]
//! async fn main() -> Result<(), taifa_mail::TaifaMailError> {
//!     let client = TaifaMail::new(std::env::var("TAIFA_MAIL_API_KEY").unwrap())?;
//!
//!     let message = SendEmail::builder(
//!         ("hello@yourdomain.com", "Your Company"),
//!         "customer@example.com",
//!         "Your receipt",
//!     )
//!     .html("<p>Thanks for your order.</p>")
//!     .build();
//!
//!     let res = client.emails().send(&message).await?;
//!     println!("queued message {}", res.id);
//!     Ok(())
//! }
//! ```
//!
//! Resources are reached through accessor methods: [`TaifaMail::emails`],
//! [`TaifaMail::domains`], [`TaifaMail::mailboxes`], [`TaifaMail::contacts`],
//! [`TaifaMail::suppressions`], [`TaifaMail::templates`], and
//! [`TaifaMail::webhooks`].

#![forbid(unsafe_code)]
#![warn(missing_docs)]

mod client;
mod error;
mod http;
mod models;
mod resources;

pub use client::{TaifaMail, TaifaMailBuilder};
pub use error::{TaifaMailError, Result};
pub use models::*;
pub use resources::{Contacts, Domains, Emails, Mailboxes, Suppressions, Templates, Webhooks};
