<?php

declare(strict_types=1);

namespace TaifaMail\Sdk;

use TaifaMail\Sdk\Resources\Contacts;
use TaifaMail\Sdk\Resources\Domains;
use TaifaMail\Sdk\Resources\Emails;
use TaifaMail\Sdk\Resources\Mailboxes;
use TaifaMail\Sdk\Resources\Suppressions;
use TaifaMail\Sdk\Resources\Templates;
use TaifaMail\Sdk\Resources\Webhooks;

/**
 * Taifa Mail API client. Composes the HTTP transport with the resource
 * groups; this is the entry point most code touches.
 *
 * @example
 * ```php
 * use TaifaMail\Sdk\Client;
 *
 * $taifamail = new Client(getenv('TAIFA_MAIL_API_KEY'));
 * $taifamail->emails->send([
 *     'from' => 'hello@yourdomain.com',
 *     'to' => 'customer@example.com',
 *     'subject' => 'Your receipt',
 *     'html' => '<p>Thanks for your order.</p>',
 * ]);
 * ```
 */
final class Client
{
    /** Send, search, schedule, and inspect emails. */
    public readonly Emails $emails;

    /** Register, verify, and transfer sending domains. */
    public readonly Domains $domains;

    /** Manage mailboxes (sending identities). */
    public readonly Mailboxes $mailboxes;

    /** Manage subscriber lists and bulk sends. */
    public readonly Contacts $contacts;

    /** Manage the do-not-send suppression list. */
    public readonly Suppressions $suppressions;

    /** Manage reusable email templates. */
    public readonly Templates $templates;

    /** Manage event webhooks and inspect deliveries. */
    public readonly Webhooks $webhooks;

    /**
     * @param string $apiKey Your API key (required; starts with `tfm_k_`).
     * @param array{
     *     baseUrl?: string,
     *     maxRetries?: int,
     *     timeout?: float|int,
     *     http?: \GuzzleHttp\ClientInterface
     * } $options Optional: baseUrl (default https://govconnect.ke), maxRetries
     *     (default 3), timeout in seconds (default 30), and a custom Guzzle
     *     client (mainly for testing).
     */
    public function __construct(string $apiKey, array $options = [])
    {
        $transport = new Transport($apiKey, $options);

        $this->emails = new Emails($transport);
        $this->domains = new Domains($transport);
        $this->mailboxes = new Mailboxes($transport);
        $this->contacts = new Contacts($transport);
        $this->suppressions = new Suppressions($transport);
        $this->templates = new Templates($transport);
        $this->webhooks = new Webhooks($transport);
    }
}
