# --- Taifa Mail SDKs -------------------------------------------------------
# Per-package releases are tag-driven (see .github/workflows/release.yml).
# Usage: make release-ts v=0.1.0   (same pattern for every package)

PACKAGES = ts dotnet py java rust ruby php swift

.PHONY: $(addprefix release-,$(PACKAGES)) test

$(addprefix release-,$(PACKAGES)): release-%:
	./scripts/release.sh $* "$(v)"

# Run every test suite that has its toolchain installed locally.
test:
	-cd packages/typescript && pnpm test
	-cd packages/python && python -m pytest
	-cd packages/dotnet && dotnet test tests/TaifaMail.Sdk.Tests.csproj
	-cd packages/java && ./gradlew test
	-cd packages/rust && cargo test
	-cd packages/ruby && rake test
	-cd packages/php && ./vendor/bin/phpunit
	-cd packages/swift && swift test
	-cd packages/go && go test ./...
