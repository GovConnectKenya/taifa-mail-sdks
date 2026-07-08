/**
 * The `mailboxes` resource: manage the sending identities available to the
 * active org. There is no separate "sender address" concept; every send
 * path (transactional `from`, contacts bulk-send) validates the sender
 * against an active mailbox on a verified domain.
 * @module
 */
import type { HttpTransport } from '../http';
import { prune } from '../internal/serialize';
import type { CreateMailboxParams, Mailbox } from '../types';

/** Accessed as `taifamail.mailboxes`. */
export class Mailboxes {
  /** @internal */
  constructor(private readonly http: HttpTransport) {}

  /** List every mailbox registered to the active org, regardless of active/verification status. */
  list(): Promise<Mailbox[]> {
    return this.http.request<Mailbox[]>('GET', '/v1/mailboxes/');
  }

  /**
   * List only mailboxes that can currently be used as a send-from identity:
   * `is_active=true` AND the parent domain is verified. This is the "from"
   * picker source for compose/bulk-send flows.
   */
  listSendable(): Promise<Mailbox[]> {
    return this.http.request<Mailbox[]>('GET', '/v1/mailboxes/sendable');
  }

  /**
   * Register a new mailbox on a domain owned by the org. A mailbox only
   * becomes sendable once it is active AND its parent domain is verified;
   * see {@link Mailboxes.listSendable}.
   */
  create(params: CreateMailboxParams): Promise<Mailbox> {
    return this.http.request<Mailbox>(
      'POST',
      '/v1/mailboxes/',
      prune({ email: params.email, display_name: params.displayName, domain_id: params.domainId }),
    );
  }

  /** Remove a mailbox. Fails with 409 if referenced by a scheduled send or an in-flight broadcast. */
  remove(id: string): Promise<void> {
    return this.http.request<void>('DELETE', `/v1/mailboxes/${encodeURIComponent(id)}`);
  }

  /**
   * Flip a mailbox's active flag. Inactive mailboxes drop out of
   * {@link Mailboxes.listSendable} and are rejected as a send-from address.
   */
  setActive(id: string, isActive: boolean): Promise<Mailbox> {
    return this.http.request<Mailbox>('POST', `/v1/mailboxes/${encodeURIComponent(id)}/toggle`, {
      is_active: isActive,
    });
  }
}
