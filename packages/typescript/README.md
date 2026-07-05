# @taifamail/sdk

Official TypeScript / JavaScript SDK for [Taifa Mail](https://govconnect.ke).
Send receipts, confirmations, and campaigns from your institution's official domain.

Zero runtime dependencies. Works in Node 18+, Bun, Deno, and edge runtimes (anywhere `fetch` exists).

## Install

```bash
npm install @taifamail/sdk
```

## Usage

```ts
import { TaifaMail } from '@taifamail/sdk';

const taifamail = new TaifaMail({ apiKey: process.env.TAIFA_MAIL_API_KEY! });

const { id } = await taifamail.emails.send({
  from: { email: 'hello@yourdomain.com', name: 'Your Shop' },
  to: 'customer@example.com',
  subject: 'Your receipt',
  html: '<p>Thanks for your order.</p>',
  text: 'Thanks for your order.',
});

console.log('queued', id);
```

### Recipients

`to`, `cc`, `bcc` accept a string, an object, or arrays of either:

```ts
to: 'a@example.com'
to: { email: 'a@example.com', name: 'Ada' }
to: ['a@example.com', { email: 'b@example.com', name: 'Bee' }]
```

### More

```ts
await taifamail.emails.sendBatch([ /* up to your plan's batch limit */ ]);
const email = await taifamail.emails.get(id);            // status
const events = await taifamail.emails.events(id);         // delivered / opened / clicked / bounced
await taifamail.emails.validate('someone@example.com');   // address check
await taifamail.domains.list();                           // your sending domains

// Scheduling (Starter plan and up)
await taifamail.emails.send({ from, to, subject, html, sendAt: new Date(Date.now() + 3600_000) });
```

### Errors & retries

Non-2xx responses throw `TaifaMailError` (`.status`, `.code`, `.message`). The client
automatically retries `429` and `5xx` with exponential backoff (configurable via
`maxRetries`).

```ts
import { TaifaMail, TaifaMailError } from '@taifamail/sdk';
try {
  await taifamail.emails.send({ /* … */ });
} catch (e) {
  if (e instanceof TaifaMailError) console.error(e.status, e.code, e.message);
}
```

### Options

```ts
new TaifaMail({
  apiKey: '…',                       // required, starts with tfm_k_
  baseUrl: 'https://govconnect.ke',  // override if self-hosting
  maxRetries: 3,
  timeoutMs: 30000,
  fetch: customFetch,                // for Node < 18
});
```

Get an API key at [govconnect.ke](https://govconnect.ke). Docs: <https://govconnect.ke/docs>.

MIT © Taifa Mail
