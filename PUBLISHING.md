# Publishing checklist

Everything in this repo is rebranded and publish-ready. What remains is
account setup, GitHub repo creation, and the actual first publishes. Work
through this list top to bottom.

## 1. Accounts and namespaces to claim

| Registry | What to claim | Notes |
|---|---|---|
| GitHub | Org `GovConnectKenya` | Push this repo as `GovConnectKenya/taifa-mail-sdks`. Also create the mirror repos `taifa-mail-go`, `taifa-mail-swift`, `taifa-mail-php` (their consumers resolve from a repo root). |
| npm | Org `@taifamail` | Package `@taifamail/sdk`. Add an `NPM_TOKEN` repo secret (automation token) for the release workflow; provenance is already enabled in `package.json`. |
| PyPI | Project `taifa-mail` | Configure Trusted Publishing (OIDC) for `GovConnectKenya/taifa-mail-sdks`, workflow `release.yml`, environment none. No API token needed. |
| NuGet | Package id `TaifaMail.Sdk` | Create the nuget.org account, then a Trusted Publishing policy for this repo. Update the `user:` field in the `NuGet/login` step of `.github/workflows/release.yml` (currently `kentom`) to the owning account. |
| Maven Central | Namespace `ke.govconnect` | Register on the Sonatype Central Portal and verify the namespace via a DNS TXT record on `govconnect.ke` (domain-based verification; you own the domain). Generate a GPG key and set the four `ORG_GRADLE_PROJECT_*` secrets used by `release.yml`. |
| crates.io | Crate `taifa-mail` | First publish claims the name and needs `CARGO_REGISTRY_TOKEN` as a repo secret; switch the crate to OIDC trusted publishing afterwards. |
| RubyGems | Gem `taifa-mail` | Create the account, then configure Trusted Publishing (OIDC) for this repo so `rubygems/release-gem` works without an API key. |
| Packagist | Package `taifamail/sdk` | Submit the `GovConnectKenya/taifa-mail-php` mirror repo to Packagist once it exists; enable the GitHub webhook so tags auto-sync. |
| SwiftPM | No registry | Consumers resolve `https://github.com/GovConnectKenya/taifa-mail-swift` by git tag. |
| Go | No registry | Consumers resolve `github.com/GovConnectKenya/taifa-mail-go` by git tag; the module path in `packages/go/go.mod` already matches. |

## 2. Git tag conventions

Monorepo tags are per-package with a prefix; the tag push triggers the
matching publish job in `.github/workflows/release.yml`:

```
ts-vX.Y.Z      -> npm (@taifamail/sdk)
dotnet-vX.Y.Z  -> NuGet (TaifaMail.Sdk)
py-vX.Y.Z      -> PyPI (taifa-mail)
java-vX.Y.Z    -> Maven Central (ke.govconnect:taifa-mail-sdk)
rust-vX.Y.Z    -> crates.io (taifa-mail)
ruby-vX.Y.Z    -> RubyGems (taifa-mail)
php-vX.Y.Z     -> test gate only; Packagist syncs from the php mirror repo tag
swift-vX.Y.Z   -> test gate only; SwiftPM resolves the swift mirror repo tag
```

The Go, Swift, and PHP mirror repos use plain `vX.Y.Z` tags on the mirror.
Every package currently sits at version 0.1.0.

Helper: `make release-<pkg> v=0.1.0` (wraps `scripts/release.sh`, which
validates a clean tree on main and pushes the tag).

## 3. Publish commands (manual fallback)

If you publish by hand instead of via Actions, from each package directory:

| Package | Command |
|---|---|
| TypeScript | `npm install && npm test && npm run build && npm publish --access public` |
| Python | `pip install build && python -m build && twine upload dist/*` |
| .NET | `dotnet pack TaifaMail.Sdk.csproj -c Release && dotnet nuget push bin/Release/TaifaMail.Sdk.0.1.0.nupkg --source https://api.nuget.org/v3/index.json --api-key <key>` |
| Java | `./gradlew publishAndReleaseToMavenCentral --no-daemon --no-configuration-cache` (needs the `ORG_GRADLE_PROJECT_*` credentials in `~/.gradle/gradle.properties` or env) |
| Rust | `cargo publish` |
| Ruby | `gem build taifa-mail.gemspec && gem push taifa-mail-0.1.0.gem` |
| PHP | Nothing to upload: push the mirror repo, tag `v0.1.0`, submit to Packagist |
| Swift | Nothing to upload: push the mirror repo and tag `v0.1.0` |
| Go | Nothing to upload: push the mirror repo and tag `v0.1.0` |

## 4. Mirror repos (Go, Swift, PHP)

Their source lives here under `packages/`; on release, copy the package
directory contents to the root of the mirror repo, commit, and tag `vX.Y.Z`:

- `packages/go` -> `github.com/GovConnectKenya/taifa-mail-go`
- `packages/swift` -> `github.com/GovConnectKenya/taifa-mail-swift`
- `packages/php` -> `github.com/GovConnectKenya/taifa-mail-php`

## 5. Sanity checks before the first publish

- CI secrets set: `NPM_TOKEN`, `CARGO_REGISTRY_TOKEN`, the four
  `ORG_GRADLE_PROJECT_*` values; OIDC trusted publishing configured for
  PyPI, NuGet, and RubyGems.
- The API at `https://govconnect.ke` accepts the `tfm_` keys the SDKs send
  (the key prefix is unchanged from the upstream API on purpose).
- MCP host referenced in docs: `https://mcp.govconnect.ke`.
- Run `make test` locally for the toolchains you have installed.
