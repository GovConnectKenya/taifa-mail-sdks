# Taifa Mail SDKs

[![License: MIT](https://img.shields.io/badge/License-MIT-1F8A5B?style=flat-square&labelColor=050100)](LICENSE)
[![npm](https://img.shields.io/badge/npm-%40taifamail%2Fsdk-CB3837?style=flat-square&labelColor=050100)](https://www.npmjs.com/package/@taifamail/sdk)
[![NuGet](https://img.shields.io/badge/NuGet-TaifaMail.Sdk-004880?style=flat-square&labelColor=050100)](https://www.nuget.org/packages/TaifaMail.Sdk)
[![Maven Central](https://img.shields.io/badge/Maven-ke.govconnect%3Ataifa--mail--sdk-C71A36?style=flat-square&labelColor=050100)](https://central.sonatype.com/)
[![Built in Kenya](https://img.shields.io/badge/Built%20in-Nairobi%2C%20Kenya-006900?style=flat-square&labelColor=050100)](https://govconnect.ke)

Official client libraries for [Taifa Mail](https://govconnect.ke): email for the Kenyan public service.
Send notices, confirmations, and bulletins from your institution's official domain.

This is a spec-driven monorepo: every client wraps the same public API
(`spec/openapi.json`), so the libraries stay consistent across languages.

| Language | Package | Registry | Status |
|---|---|---|---|
| TypeScript / JavaScript | [`@taifamail/sdk`](packages/typescript) | npm | ✅ ready |
| .NET (C#) | [`TaifaMail.Sdk`](packages/dotnet) | NuGet | ✅ ready |
| Python | [`taifa-mail`](packages/python) | PyPI | ✅ ready |
| Java | [`ke.govconnect:taifa-mail-sdk`](packages/java) | Maven Central | ✅ ready |
| Rust | [`taifa-mail`](packages/rust) | crates.io | ✅ ready |
| Ruby | [`taifa-mail`](packages/ruby) | RubyGems | ✅ ready |
| PHP | [`taifamail/sdk`](packages/php) | Packagist | 🚧 repo ready, submit to Packagist |
| Swift | [`TaifaMailSDK`](packages/swift) | SwiftPM (git tag) | ✅ v0.1.0 |
| Go | [`taifamail`](packages/go) | git tag | ✅ v0.1.0 |

Every client covers the same Core surface (emails, domains, mailboxes,
contacts, suppressions, templates, webhooks), defined once in
[`spec/SURFACE.md`](spec/SURFACE.md) and [`spec/DESIGN.md`](spec/DESIGN.md)
and extracted from the live backend. Sending (transactional, broadcasts, and
contact bulk-sends) always resolves to a **mailbox**: an active sending
identity on a verified domain in your institution's account. There is no
separate "sender address" concept.

> **Git-based clients have their own repos** because their consumers resolve from
> a repo root: Go ([`taifa-mail-go`](https://github.com/GovConnectKenya/taifa-mail-go)),
> Swift ([`taifa-mail-swift`](https://github.com/GovConnectKenya/taifa-mail-swift)),
> and PHP/Packagist ([`taifa-mail-php`](https://github.com/GovConnectKenya/taifa-mail-php)).
> Their source is developed here under `packages/` and mirrored to those repos on release.

## Quickstart

**TypeScript**
```bash
npm install @taifamail/sdk
```
```ts
import { TaifaMail } from '@taifamail/sdk';
const taifamail = new TaifaMail({ apiKey: process.env.TAIFA_MAIL_API_KEY! });
await taifamail.emails.send({
  from: 'hello@yourdomain.com',
  to: 'customer@example.com',
  subject: 'Your receipt',
  html: '<p>Thanks for your order.</p>',
});
```

**.NET**
```bash
dotnet add package TaifaMail.Sdk
```
```csharp
using TaifaMail.Sdk;
var taifamail = new TaifaMailClient("tfm_k_your_api_key");
await taifamail.SendAsync(new SendEmail {
    From = "hello@yourdomain.com",
    To = { "customer@example.com" },
    Subject = "Your receipt",
    Html = "<p>Thanks for your order.</p>",
});
```

Get an API key from your dashboard at [govconnect.ke](https://govconnect.ke).
Full docs: <https://govconnect.ke/docs>.

## Releasing

Each package releases independently via a tag prefix (see `.github/workflows/release.yml`):

```bash
git tag ts-v0.1.0     && git push --tags   # -> npm
git tag dotnet-v0.1.0 && git push --tags   # -> NuGet
git tag py-v0.1.0     && git push --tags   # -> PyPI
git tag java-v0.1.0   && git push --tags   # -> Maven Central
git tag rust-v0.1.0   && git push --tags   # -> crates.io
git tag ruby-v0.1.0   && git push --tags   # -> RubyGems
git tag php-v0.1.0    && git push --tags   # -> Packagist (auto-sync on tag)
git tag swift-v0.1.0  && git push --tags   # -> SwiftPM resolves the tag
```

- **npm** uses `NPM_TOKEN` (repo secret) + provenance.
- **NuGet**, **PyPI**, and **RubyGems** use Trusted Publishing (OIDC), so no
  API keys are stored.
- **crates.io** uses `CARGO_REGISTRY_TOKEN` for the first publish (which claims
  the crate name); switch it to OIDC once the crate exists.
- **Maven Central** uses the Sonatype Central Portal (GPG-signed, `ke.govconnect`).
- **Packagist** auto-syncs from git tags via its webhook; **SwiftPM** resolves
  the git tag directly. Both release jobs only run tests as a gate.
- Every release runs the package's tests before publishing.

## Keeping the spec in sync

`spec/openapi.json` is the public surface of the Taifa Mail API (admin/internal
routes are intentionally excluded). Regenerate it from the backend with
`scripts/export-spec.sh` whenever the API changes.

## Contributing

Contributions are welcome. The SDKs are spec-driven, so most changes start from
`spec/openapi.json`. Open an issue to discuss larger changes, then send a pull
request. Run the per-package test suites before submitting.

## License

MIT © Taifa Mail
