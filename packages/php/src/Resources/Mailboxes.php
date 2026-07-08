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
     * (is_active=true AND parent domain is verified). This is the "from" picker
     * source for compose, broadcasts, and contact bulk-sends.
     *
     * @return list<array<string, mixed>>
     */
    public function listSendable(): array
    {
        return $this->transport->request('GET', '/v1/mailboxes/sendable');
    }

    /**
     * Register a new mailbox (sending identity) on a domain owned by the org.
     * A mailbox only becomes sendable once it is active AND its parent domain
     * is verified.
     *
     * @param array{email: string, displayName?: string|null, domainId: string} $params
     * @return array<string, mixed>
     */
    public function create(array $params): array
    {
        return $this->transport->request('POST', '/v1/mailboxes/', Internal::prune([
            'email' => $params['email'] ?? null,
            'display_name' => $params['displayName'] ?? null,
            'domain_id' => $params['domainId'] ?? null,
        ]));
    }

    /**
     * Remove a mailbox. A mailbox that is referenced by scheduled sends or an
     * in-flight broadcast cannot be deleted (409).
     */
    public function remove(string $id): void
    {
        $this->transport->request('DELETE', '/v1/mailboxes/' . rawurlencode($id));
    }

    /**
     * Flip a mailbox's active flag. Inactive mailboxes are excluded from
     * listSendable() and rejected as a send-from address.
     *
     * @param array{isActive: bool} $params
     * @return array<string, mixed>
     */
    public function setActive(string $id, array $params): array
    {
        return $this->transport->request(
            'POST',
            '/v1/mailboxes/' . rawurlencode($id) . '/toggle',
            Internal::prune([
                'is_active' => $params['isActive'] ?? null,
            ]),
        );
    }
}
