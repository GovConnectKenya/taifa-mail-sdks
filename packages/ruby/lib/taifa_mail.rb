# frozen_string_literal: true

require_relative "taifa_mail/version"
require_relative "taifa_mail/error"
require_relative "taifa_mail/util"
require_relative "taifa_mail/transport"
require_relative "taifa_mail/client"

# Taifa Mail namespace.
# Ruby SDK for the Taifa Mail API (https://govconnect.ke).
#
# @example
#   require "taifa_mail"
#   client = TaifaMail::Client.new(api_key: ENV.fetch("TAIFA_MAIL_API_KEY"))
#   client.emails.send(from: "hi@you.io", to: "x@example.com", subject: "Hi")
module TaifaMail
end
