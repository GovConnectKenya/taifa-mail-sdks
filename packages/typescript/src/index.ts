/**
 * Taifa Mail SDK for TypeScript / JavaScript.
 *
 * Email delivery for Kenyan government ministries, counties, and agencies:
 * send notices, confirmations, and bulletins from your institution's official domain.
 *
 * @example
 * ```ts
 * import { TaifaMail } from '@taifamail/sdk';
 * const taifamail = new TaifaMail({ apiKey: process.env.TAIFA_MAIL_API_KEY! });
 * const { id } = await taifamail.emails.send({
 *   from: 'hello@yourdomain.com',
 *   to: 'customer@example.com',
 *   subject: 'Your receipt',
 *   html: '<p>Thanks for your order.</p>',
 * });
 * ```
 *
 * @packageDocumentation
 */
export { TaifaMail } from './client';
export { TaifaMailError } from './errors';
export { Emails } from './resources/emails';
export { Domains } from './resources/domains';
export { Mailboxes } from './resources/mailboxes';
export { Contacts } from './resources/contacts';
export { Suppressions } from './resources/suppressions';
export { Templates } from './resources/templates';
export { Webhooks } from './resources/webhooks';
export type {
  TaifaMailOptions,
  Address,
  Attachment,
  SendEmailParams,
  SendEmailResponse,
  BatchResponse,
  Email,
  EmailDetail,
  EmailEvent,
  EmailSearchHit,
  ScheduledEmail,
  ListEmailsParams,
  SearchEmailsParams,
  ValidationResult,
  ValidationIssue,
  Page,
  DomainListItem,
  Domain,
  DnsRecord,
  DomainHealth,
  DomainHealthCheck,
  DomainDiagnosis,
  DkimRotation,
  DomainTransfer,
  DomainAvailability,
  DomainCheck,
  Mailbox,
  ClientSettings,
  MailboxCreateResult,
  CreateMailboxParams,
  UpdateMailboxParams,
  ContactList,
  Contact,
  ContactListDetail,
  CreateListParams,
  UpdateListParams,
  AddContactParams,
  CsvImportResult,
  BulkSendParams,
  BulkSendResult,
  Suppression,
  AddSuppressionParams,
  BulkSuppressionResult,
  Template,
  CreateTemplateParams,
  UpdateTemplateParams,
  Webhook,
  CreateWebhookParams,
  UpdateWebhookParams,
  WebhookDelivery,
  WebhookDeliveryDetail,
} from './types';
