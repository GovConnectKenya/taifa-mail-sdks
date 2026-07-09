using System.Text.Json.Serialization;

namespace TaifaMail.Sdk
{
    /// <summary>A mailbox (sending identity) registered to an organization.</summary>
    public sealed class Mailbox
    {
        /// <summary>The mailbox id.</summary>
        [JsonPropertyName("id")] public string Id { get; set; } = "";
        /// <summary>The owning organization id, if any.</summary>
        [JsonPropertyName("org_id")] public string? OrgId { get; set; }
        /// <summary>The id of the domain this mailbox is on.</summary>
        [JsonPropertyName("domain_id")] public string DomainId { get; set; } = "";
        /// <summary>The assigned user id, if any.</summary>
        [JsonPropertyName("user_id")] public string? UserId { get; set; }
        /// <summary>The part before the <c>@</c>.</summary>
        [JsonPropertyName("local_part")] public string LocalPart { get; set; } = "";
        /// <summary>The full email address (local_part@domain).</summary>
        [JsonPropertyName("address")] public string Address { get; set; } = "";
        /// <summary>The mailbox display name, if set.</summary>
        [JsonPropertyName("display_name")] public string? DisplayName { get; set; }
        /// <summary>The mailbox type (e.g. <c>person</c>).</summary>
        [JsonPropertyName("type")] public string Type { get; set; } = "";
        /// <summary>The server-side maildir path.</summary>
        [JsonPropertyName("maildir")] public string Maildir { get; set; } = "";
        /// <summary>Quota in bytes.</summary>
        [JsonPropertyName("quota_bytes")] public long QuotaBytes { get; set; }
        /// <summary>Whether this mailbox is active and can send.</summary>
        [JsonPropertyName("active")] public bool Active { get; set; }
        /// <summary>Bytes of storage used, snapshotted server-side; null if never scanned.</summary>
        [JsonPropertyName("storage_used_bytes")] public long? StorageUsedBytes { get; set; }
        /// <summary>When <see cref="StorageUsedBytes"/> was last snapshotted; null if never scanned.</summary>
        [JsonPropertyName("storage_used_at")] public string? StorageUsedAt { get; set; }
    }

    /// <summary>IMAP/SMTP/POP connection settings returned when a mailbox is created.</summary>
    public sealed class ClientSettings
    {
        /// <summary>IMAP host.</summary>
        [JsonPropertyName("imap_host")] public string ImapHost { get; set; } = "";
        /// <summary>IMAP port.</summary>
        [JsonPropertyName("imap_port")] public int ImapPort { get; set; }
        /// <summary>SMTP host.</summary>
        [JsonPropertyName("smtp_host")] public string SmtpHost { get; set; } = "";
        /// <summary>SMTP port.</summary>
        [JsonPropertyName("smtp_port")] public int SmtpPort { get; set; }
        /// <summary>POP host.</summary>
        [JsonPropertyName("pop_host")] public string PopHost { get; set; } = "";
        /// <summary>POP port.</summary>
        [JsonPropertyName("pop_port")] public int PopPort { get; set; }
        /// <summary>Login username.</summary>
        [JsonPropertyName("username")] public string Username { get; set; } = "";
        /// <summary>Connection security (e.g. <c>SSL/TLS</c>).</summary>
        [JsonPropertyName("security")] public string Security { get; set; } = "";
        /// <summary>Webmail URL.</summary>
        [JsonPropertyName("webmail_url")] public string WebmailUrl { get; set; } = "";
    }

    /// <summary>
    /// Result of <see cref="MailboxesResource.CreateAsync"/>: the new mailbox plus its
    /// one-time app password and ready-to-use client settings. The app password is
    /// shown only once and is never retrievable again.
    /// </summary>
    public sealed class MailboxCreateResult
    {
        /// <summary>The newly created mailbox.</summary>
        [JsonPropertyName("mailbox")] public Mailbox Mailbox { get; set; } = new();
        /// <summary>One-time app password (shown only once).</summary>
        [JsonPropertyName("app_password")] public string AppPassword { get; set; } = "";
        /// <summary>Ready-to-use client settings for the mailbox.</summary>
        [JsonPropertyName("client_settings")] public ClientSettings ClientSettings { get; set; } = new();
    }
}
