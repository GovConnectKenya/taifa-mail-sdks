<?php

declare(strict_types=1);

namespace TaifaMail\Sdk\Resources;

use TaifaMail\Sdk\Internal;
use TaifaMail\Sdk\Transport;

/**
 * The `mailboxes` resource: manage sending identities (mailboxes) registered
 * to your organisation. Accessed as `$client->mailboxes`.
 */
final class Mailboxes
{
    /** @internal */
    public function __construct(private readonly Transport $transport)
    {
    }

    /**
     * List all mailboxes registered to the active org, regardless of active or
     * verification status.
     *
     * @return list<array<string, mixed>>
     */
    public function list(): array
    {
        return $this->transport->request('GET', '/v1/mailboxes/');
    }

    /**
     * List only mailboxes that can currently be used as a send-from identity
     * (active=true AND parent domain is verified). This is the "from" picker
     * source for compose, broadcasts, and contact bulk-sends.
     *
     * @return list<array<string, mixed>>
     */
    public function listSendable(): array
    {
        return $this->transport->request('GET', '/v1/mailboxes/sendable');
    }

    /**
     * List the mailboxes assigned to the authenticated user.
     *
     * @return list<array<string, mixed>>
     */
    public function listMine(): array
    {
        return $this->transport->request('GET', '/v1/mailboxes/mine');
    }

    /**
     * Fetch a single mailbox by id.
     *
     * @return array<string, mixed>
     */
    public function get(string $id): array
    {
        return $this->transport->request('GET', '/v1/mailboxes/' . rawurlencode($id));
    }

    /**
     * Register a new mailbox (sending identity) on a domain owned by the org.
     * `localPart` is the part before the `@`; the full address is derived from
     * it and the domain. Returns the new mailbox plus its one-time
     * `app_password` and `client_settings`; the app password is shown only
     * once. A mailbox only becomes sendable once it is active AND its parent
     * domain is verified.
     *
     * @param array{localPart: string, domainId: string, displayName?: string|null, quotaBytes?: int|null, type?: string|null} $params
     * @return array<string, mixed>
     */
    public function create(array $params): array
    {
        return $this->transport->request('POST', '/v1/mailboxes/', Internal::prune([
            'local_part' => $params['localPart'] ?? null,
            'domain_id' => $params['domainId'] ?? null,
            'display_name' => $params['displayName'] ?? null,
            'quota_bytes' => $params['quotaBytes'] ?? null,
            'type' => $params['type'] ?? null,
        ]));
    }

    /**
     * Update a mailbox's display name and/or quota.
     *
     * @param array{displayName?: string|null, quotaBytes?: int|null} $params
     * @return array<string, mixed>
     */
    public function update(string $id, array $params): array
    {
        return $this->transport->request('PATCH', '/v1/mailboxes/' . rawurlencode($id), Internal::prune([
            'display_name' => $params['displayName'] ?? null,
            'quota_bytes' => $params['quotaBytes'] ?? null,
        ]));
    }

    /**
     * Reactivate a suspended mailbox so it can send again and reappears in
     * listSendable().
     *
     * @return array<string, mixed>
     */
    public function activate(string $id): array
    {
        return $this->transport->request('POST', '/v1/mailboxes/' . rawurlencode($id) . '/activate');
    }

    /**
     * Suspend a mailbox. It drops out of listSendable() and is rejected as a
     * send-from address (422).
     *
     * @return array<string, mixed>
     */
    public function suspend(string $id): array
    {
        return $this->transport->request('POST', '/v1/mailboxes/' . rawurlencode($id) . '/suspend');
    }

    /**
     * Remove a mailbox. A mailbox that is referenced by scheduled sends or an
     * in-flight broadcast cannot be deleted (409).
     */
    public function remove(string $id): void
    {
        $this->transport->request('DELETE', '/v1/mailboxes/' . rawurlencode($id));
    }
}
