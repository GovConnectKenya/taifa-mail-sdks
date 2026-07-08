/**
 * The TaifaMail client. Composes the HTTP transport with the resource groups. This
 * is the entry point most code touches.
 * @module
 */
import { HttpTransport } from './http';
import { Emails } from './resources/emails';
import { Domains } from './resources/domains';
import { Mailboxes } from './resources/mailboxes';
import { Contacts } from './resources/contacts';
import { Suppressions } from './resources/suppressions';
import { Templates } from './resources/templates';
import { Webhooks } from './resources/webhooks';
import type { TaifaMailOptions } from './types';

/**
 * Taifa Mail API client.
 *
 * @example
 * ```ts
 * import { TaifaMail } from '@taifamail/sdk';
 *
 * const taifamail = new TaifaMail({ apiKey: process.env.TAIFA_MAIL_API_KEY! });
 * await taifamail.emails.send({
 *   from: 'hello@yourdomain.com',
 *   to: 'customer@example.com',
 *   subject: 'Your receipt',
 *   html: '<p>Thanks for your order.</p>',
 * });
 * ```
 */
export class TaifaMail {
  /** Send, search, schedule, and inspect emails. */
  readonly emails: Emails;
  /** Register, verify, and transfer sending domains. */
  readonly domains: Domains;
  /** Manage sending identities (mailboxes) available to the org. */
  readonly mailboxes: Mailboxes;
  /** Manage subscriber lists and bulk sends. */
  readonly contacts: Contacts;
  /** Manage the do-not-send suppression list. */
  readonly suppressions: Suppressions;
  /** Manage reusable email templates. */
  readonly templates: Templates;
  /** Manage event webhooks and inspect deliveries. */
  readonly webhooks: Webhooks;

  constructor(options: TaifaMailOptions) {
    const http = new HttpTransport(options);
    this.emails = new Emails(http);
    this.domains = new Domains(http);
    this.mailboxes = new Mailboxes(http);
    this.contacts = new Contacts(http);
    this.suppressions = new Suppressions(http);
    this.templates = new Templates(http);
    this.webhooks = new Webhooks(http);
  }
}
