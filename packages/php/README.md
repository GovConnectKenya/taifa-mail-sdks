# Taifa Mail PHP SDK

Official PHP client for the [Taifa Mail](https://govconnect.ke) API. Bulk and
transactional email for Kenyan government ministries, counties, and agencies.

## Requirements

- PHP 8.1+
- [Guzzle](https://docs.guzzlephp.org/) 7.5+ (installed as a dependency)

## Install

```bash
composer require taifamail/sdk
```

## Quickstart

```php
<?php

require 'vendor/autoload.php';

use TaifaMail\Sdk\Client;
use TaifaMail\Sdk\TaifaMailException;

$taifamail = new Client(getenv('TAIFA_MAIL_API_KEY')); // key starts with tfm_k_

try {
    $result = $taifamail->emails->send([
        'from' => 'hello@yourdomain.com',
        'to' => 'customer@example.com',
        'subject' => 'Your receipt',
        'html' => '<p>Thanks for your order.</p>',
    ]);

    echo $result['id'];
} catch (TaifaMailException $e) {
    // $e->getStatus() is the HTTP status; $e->getCode() is the API error code.
    fwrite(STDERR, $e->getStatus() . ' ' . $e->getMessage() . "\n");
}
```

### Configuration

```php
$taifamail = new Client('tfm_k_...', [
    'baseUrl' => 'https://govconnect.ke', // default
    'maxRetries' => 3,                    // 429/5xx retries with backoff
    'timeout' => 30,                      // seconds
]);
```

## Addresses

Anywhere an address is expected (`from`, `to`, `cc`, `bcc`, `replyTo`) you can
pass either a bare string or an array. A string is sugar for `['email' => ...]`.

```php
$taifamail->emails->send([
    'from' => ['email' => 'hello@yourdomain.com', 'name' => 'Acme'],
    'to' => ['a@example.com', ['email' => 'b@example.com', 'name' => 'B']],
    'subject' => 'Hi',
    'text' => 'Hello there',
]);
```

## Resources

The client exposes seven resource groups. Methods return associative arrays
(decoded JSON). List endpoints return either a bare array or a paginated
envelope `['items' => ..., 'total' => ..., 'page' => ..., 'limit' => ...]`,
matching the API. Pagination is **zero-based** (`page = 0` is the first page).

### Emails

```php
$taifamail->emails->send($message);
$taifamail->emails->sendBatch([$messageA, $messageB]);
$taifamail->emails->validate($message);          // dry run, never sends
$taifamail->emails->list(['status' => 'sent', 'page' => 0, 'limit' => 20]);
$taifamail->emails->get($id);
$taifamail->emails->events($id);
$taifamail->emails->retry($id);
$taifamail->emails->search(['q' => 'to:user@x.io status:bounced']);
$taifamail->emails->listScheduled();
$taifamail->emails->cancelScheduled($id);
$taifamail->emails->sendScheduledNow($id);
$taifamail->emails->updates('2026-06-13T00:00:00Z'); // since (required)
$taifamail->emails->getSavedSearches();
$taifamail->emails->setSavedSearches($searches);
```

### Domains

```php
$taifamail->domains->list();
$taifamail->domains->create('mail.yourdomain.com');
$taifamail->domains->get($id);
$taifamail->domains->delete($id);
$taifamail->domains->verify($id);
$taifamail->domains->health($id);
$taifamail->domains->diagnose($id);
$taifamail->domains->mxStatus($id);
$taifamail->domains->publishedRecords($id);
$taifamail->domains->rotateDkim($id);
$taifamail->domains->transfer($id, ['targetEmail' => 'new@owner.io', 'note' => 'handover']);
$taifamail->domains->checkAvailability('yourdomain.com');
$taifamail->domains->check('yourdomain.com');
```

> Advanced domain features (NS provider, BIMI, Domain Connect) are not yet
> covered by this SDK.

### Mailboxes

Mailboxes are sending identities registered to your institution. Every send (transactional,
bulk, broadcast) validates against an active mailbox on a verified domain.

```php
$taifamail->mailboxes->list();
$taifamail->mailboxes->listSendable();  // active + verified only
$taifamail->mailboxes->create([
    'email' => 'hello@yourdomain.com',
    'displayName' => 'Your Institution',
    'domainId' => $domainId,
]);
$taifamail->mailboxes->setActive($mailboxId, ['isActive' => true]);
$taifamail->mailboxes->remove($mailboxId);
```

### Contacts

```php
$taifamail->contacts->listLists();
$taifamail->contacts->createList(['name' => 'Newsletter', 'iconSeed' => 'abc']);
$taifamail->contacts->getList($listId, ['page' => 0, 'limit' => 50]);
$taifamail->contacts->updateList($listId, ['name' => 'Renamed']);
$taifamail->contacts->deleteList($listId);
$taifamail->contacts->addContact($listId, ['email' => 'a@x.io', 'name' => 'A']);
$taifamail->contacts->removeContact($listId, $contactId);
$taifamail->contacts->uploadCsv($listId, file_get_contents('contacts.csv'), 'contacts.csv');
$taifamail->contacts->bulkSend($listId, [
    'mailboxId' => $mailboxId,
    'subject' => 'Hello {{name}}',
    'html' => '<p>Hi {{name}}</p>',
]);
```

### Suppressions

```php
$taifamail->suppressions->list(['page' => 0, 'limit' => 50, 'search' => 'x.io']);
$taifamail->suppressions->add(['email' => 'bounce@x.io', 'reason' => 'manual']);
$taifamail->suppressions->bulkUpload(file_get_contents('list.txt'), 'list.txt');
$taifamail->suppressions->remove($id);
```

### Templates

```php
$taifamail->templates->list();
$taifamail->templates->create(['name' => 'Welcome', 'html' => '<p>{{name}}</p>']);
$taifamail->templates->get($id);
$taifamail->templates->update($id, ['subject' => 'New subject']);
$taifamail->templates->delete($id);
$taifamail->templates->duplicate($id);
```

### Webhooks

```php
$taifamail->webhooks->list();
$taifamail->webhooks->create(['url' => 'https://x.io/hook', 'events' => ['email.delivered']]);
$taifamail->webhooks->update($id, ['isActive' => false]);
$taifamail->webhooks->delete($id);
$taifamail->webhooks->test($id);
$taifamail->webhooks->listDeliveries($id, ['page' => 0, 'limit' => 20]);
$taifamail->webhooks->getDelivery($id, $deliveryId);
```

## Errors

Every non-2xx response (and any transport failure that survives retries) throws
`TaifaMail\Sdk\TaifaMailException`:

- `getStatus(): int` the HTTP status (`0` for a network failure)
- `getCode(): ?string` the machine-readable API error code, when present
- `getMessage(): string` the human-readable message
- `getDetail(): mixed` the raw decoded response body

Requests are retried automatically on `429` and `5xx` with exponential backoff,
honouring the `Retry-After` header. `4xx` errors are never retried.

## Development

```bash
composer install
./vendor/bin/phpunit
```

## License

MIT
