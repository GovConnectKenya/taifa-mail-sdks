# frozen_string_literal: true

require_relative "lib/taifa_mail/version"

Gem::Specification.new do |spec|
  spec.name = "taifa-mail"
  spec.version = TaifaMail::VERSION
  spec.authors = ["Taifa Mail"]
  spec.email = ["engineering@govconnect.ke"]

  spec.summary = "Ruby SDK for the Taifa Mail API."
  spec.description = "Send email, manage domains, contacts, suppressions, templates, " \
                     "and webhooks through the Taifa Mail API. Zero runtime dependencies."
  spec.homepage = "https://govconnect.ke"
  spec.license = "MIT"
  spec.required_ruby_version = ">= 3.0"

  spec.metadata = {
    "homepage_uri" => spec.homepage,
    "source_code_uri" => "https://github.com/GovConnectKenya/taifa-mail-sdks",
    "documentation_uri" => "https://govconnect.ke/docs",
    "rubygems_mfa_required" => "true"
  }

  spec.files = Dir["lib/**/*.rb"] + ["README.md", "LICENSE"]
  spec.require_paths = ["lib"]

  # Zero runtime dependencies: the SDK uses only the Ruby standard library
  # (net/http, json, securerandom, uri).

  spec.add_development_dependency "minitest", "~> 5.0"
  spec.add_development_dependency "rake", "~> 13.0"
end
