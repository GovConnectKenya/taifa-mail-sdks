/**
 * The `mailboxes` resource: manage the sending identities available to the
 * active org. There is no separate "sender address" concept; every send
 * path (transactional `from`, contacts bulk-send) validates the sender
 * against an active mailbox on a verified domain.
 * @module
 */
import type { HttpTransport } from '../http';
import { prune } from '../internal/serialize';
import type {
  CreateMailboxParams,
  Mailbox,
  MailboxCreateResult,
  UpdateMailboxParams,
} from '../types';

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
   * `active=true` AND the parent domain is verified. This is the "from"
   * picker source for compose/bulk-send flows.
   */
  listSendable(): Promise<Mailbox[]> {
    return this.http.request<Mailbox[]>('GET', '/v1/mailboxes/sendable');
  }

  /** List the mailboxes assigned to the authenticated user. */
  listMine(): Promise<Mailbox[]> {
    return this.http.request<Mailbox[]>('GET', '/v1/mailboxes/mine');
  }

  /** Fetch a single mailbox by id. */
  get(id: string): Promise<Mailbox> {
    return this.http.request<Mailbox>('GET', `/v1/mailboxes/${encodeURIComponent(id)}`);
  }

  /**
   * Register a new mailbox on a domain owned by the org. `localPart` is the
   * part before the `@`; the full `address` is derived from it and the domain.
   * Creating a mailbox consumes the org's ICTA-approved allocation. Returns
   * the new mailbox plus its one-time `app_password` and `client_settings`;
   * the app password is shown only once. A mailbox only becomes sendable once
   * it is active AND its parent domain is verified; see {@link Mailboxes.listSendable}.
   */
  create(params: CreateMailboxParams): Promise<MailboxCreateResult> {
    return this.http.request<MailboxCreateResult>(
      'POST',
      '/v1/mailboxes/',
      prune({
        local_part: params.localPart,
        domain_id: params.domainId,
        display_name: params.displayName,
        quota_bytes: params.quotaBytes,
        type: params.type,
      }),
    );
  }

  /** Update a mailbox's display name and/or quota. */
  update(id: string, params: UpdateMailboxParams): Promise<Mailbox> {
    return this.http.request<Mailbox>(
      'PATCH',
      `/v1/mailboxes/${encodeURIComponent(id)}`,
      prune({ display_name: params.displayName, quota_bytes: params.quotaBytes }),
    );
  }

  /**
   * Reactivate a suspended mailbox so it can send again and reappears in
   * {@link Mailboxes.listSendable}.
   */
  activate(id: string): Promise<Mailbox> {
    return this.http.request<Mailbox>('POST', `/v1/mailboxes/${encodeURIComponent(id)}/activate`);
  }

  /**
   * Suspend a mailbox. It drops out of {@link Mailboxes.listSendable} and is
   * rejected as a send-from address (422).
   */
  suspend(id: string): Promise<Mailbox> {
    return this.http.request<Mailbox>('POST', `/v1/mailboxes/${encodeURIComponent(id)}/suspend`);
  }

  /** Remove a mailbox. Fails with 409 if referenced by a scheduled send or an in-flight broadcast. */
  remove(id: string): Promise<void> {
    return this.http.request<void>('DELETE', `/v1/mailboxes/${encodeURIComponent(id)}`);
  }
}
