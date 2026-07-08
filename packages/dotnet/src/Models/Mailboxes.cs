using System.Text.Json.Serialization;

namespace TaifaMail.Sdk
{
    /// <summary>A mailbox (sending identity) registered to an organization.</summary>
    public sealed class Mailbox
    {
        /// <summary>The mailbox id.</summary>
        [JsonPropertyName("id")] public string Id { get; set; } = "";
        /// <summary>The mailbox email address.</summary>
        [JsonPropertyName("email")] public string Email { get; set; } = "";
        /// <summary>The mailbox display name, if set.</summary>
        [JsonPropertyName("display_name")] public string? DisplayName { get; set; }
        /// <summary>The id of the domain this mailbox is on.</summary>
        [JsonPropertyName("domain_id")] public string DomainId { get; set; } = "";
        /// <summary>Whether this mailbox is active and can send.</summary>
        [JsonPropertyName("is_active")] public bool IsActive { get; set; }
        /// <summary>Whether this mailbox is in sandbox mode.</summary>
        [JsonPropertyName("is_sandbox")] public bool IsSandbox { get; set; }
        /// <summary>Creation timestamp (ISO 8601).</summary>
        [JsonPropertyName("created_at")] public string? CreatedAt { get; set; }
    }
}
