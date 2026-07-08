using System;
using System.Collections.Generic;
using System.Net.Http;
using System.Threading;
using System.Threading.Tasks;
using TaifaMail.Sdk.Internal;

namespace TaifaMail.Sdk
{
    /// <summary>
    /// Manage sending identities (mailboxes). Accessed as <c>client.Mailboxes</c>.
    /// </summary>
    public sealed class MailboxesResource
    {
        private readonly ApiTransport _transport;

        internal MailboxesResource(ApiTransport transport) => _transport = transport;

        /// <summary>List all mailboxes in the active workspace, regardless of active status.</summary>
        public Task<List<Mailbox>> ListAsync(CancellationToken ct = default)
            => _transport.RequestAsync<List<Mailbox>>(HttpMethod.Get, "v1/mailboxes/", null, ct);

        /// <summary>
        /// List only mailboxes that can currently be used as a send-from identity
        /// (is_active=true AND parent domain is verified).
        /// </summary>
        public Task<List<Mailbox>> ListSendableAsync(CancellationToken ct = default)
            => _transport.RequestAsync<List<Mailbox>>(HttpMethod.Get, "v1/mailboxes/sendable", null, ct);

        /// <summary>Register a new mailbox (sending identity) on a domain owned by the org.</summary>
        public Task<Mailbox> CreateAsync(string email, string domainId, string? displayName = null, CancellationToken ct = default)
            => _transport.RequestAsync<Mailbox>(HttpMethod.Post, "v1/mailboxes/",
                Wire.Prune(new Dictionary<string, object?> { ["email"] = email, ["domain_id"] = domainId, ["display_name"] = displayName }), ct);

        /// <summary>Remove a mailbox.</summary>
        public Task RemoveAsync(string id, CancellationToken ct = default)
            => _transport.RequestNoContentAsync(HttpMethod.Delete, $"v1/mailboxes/{Uri.EscapeDataString(id)}", null, ct);

        /// <summary>
        /// Flip a mailbox's active flag. Inactive mailboxes are excluded from listSendable
        /// and rejected as a send-from address.
        /// </summary>
        public Task<Mailbox> SetActiveAsync(string id, bool isActive, CancellationToken ct = default)
            => _transport.RequestAsync<Mailbox>(HttpMethod.Post, $"v1/mailboxes/{Uri.EscapeDataString(id)}/toggle",
                Wire.Prune(new Dictionary<string, object?> { ["is_active"] = isActive }), ct);
    }
}
