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
        /// (active=true AND parent domain is verified).
        /// </summary>
        public Task<List<Mailbox>> ListSendableAsync(CancellationToken ct = default)
            => _transport.RequestAsync<List<Mailbox>>(HttpMethod.Get, "v1/mailboxes/sendable", null, ct);

        /// <summary>List the mailboxes assigned to the authenticated user.</summary>
        public Task<List<Mailbox>> ListMineAsync(CancellationToken ct = default)
            => _transport.RequestAsync<List<Mailbox>>(HttpMethod.Get, "v1/mailboxes/mine", null, ct);

        /// <summary>Fetch a single mailbox by id.</summary>
        public Task<Mailbox> GetAsync(string id, CancellationToken ct = default)
            => _transport.RequestAsync<Mailbox>(HttpMethod.Get, $"v1/mailboxes/{Uri.EscapeDataString(id)}", null, ct);

        /// <summary>
        /// Register a new mailbox (sending identity) on a domain owned by the org.
        /// <paramref name="localPart"/> is the part before the <c>@</c>; the full address
        /// is derived from it and the domain. Returns the new mailbox plus its one-time
        /// app password and client settings; the app password is shown only once.
        /// </summary>
        public Task<MailboxCreateResult> CreateAsync(string localPart, string domainId, string? displayName = null,
            long? quotaBytes = null, string? type = null, CancellationToken ct = default)
            => _transport.RequestAsync<MailboxCreateResult>(HttpMethod.Post, "v1/mailboxes/",
                Wire.Prune(new Dictionary<string, object?>
                {
                    ["local_part"] = localPart,
                    ["domain_id"] = domainId,
                    ["display_name"] = displayName,
                    ["quota_bytes"] = quotaBytes,
                    ["type"] = type,
                }), ct);

        /// <summary>Update a mailbox's display name and/or quota.</summary>
        public Task<Mailbox> UpdateAsync(string id, string? displayName = null, long? quotaBytes = null,
            CancellationToken ct = default)
            => _transport.RequestAsync<Mailbox>(new HttpMethod("PATCH"), $"v1/mailboxes/{Uri.EscapeDataString(id)}",
                Wire.Prune(new Dictionary<string, object?>
                {
                    ["display_name"] = displayName,
                    ["quota_bytes"] = quotaBytes,
                }), ct);

        /// <summary>
        /// Reactivate a suspended mailbox so it can send again and reappears in
        /// ListSendableAsync.
        /// </summary>
        public Task<Mailbox> ActivateAsync(string id, CancellationToken ct = default)
            => _transport.RequestAsync<Mailbox>(HttpMethod.Post, $"v1/mailboxes/{Uri.EscapeDataString(id)}/activate", null, ct);

        /// <summary>
        /// Suspend a mailbox. It drops out of ListSendableAsync and is rejected as a
        /// send-from address (422).
        /// </summary>
        public Task<Mailbox> SuspendAsync(string id, CancellationToken ct = default)
            => _transport.RequestAsync<Mailbox>(HttpMethod.Post, $"v1/mailboxes/{Uri.EscapeDataString(id)}/suspend", null, ct);

        /// <summary>Remove a mailbox.</summary>
        public Task RemoveAsync(string id, CancellationToken ct = default)
            => _transport.RequestNoContentAsync(HttpMethod.Delete, $"v1/mailboxes/{Uri.EscapeDataString(id)}", null, ct);
    }
}
