# frozen_string_literal: true

module TaifaMail
  module Resources
    # The +mailboxes+ resource: manage sending identities. Accessed as
    # +client.mailboxes+. A mailbox is an active sending address on a verified
    # domain; there is no separate "sender address" concept.
    class Mailboxes
      # @param transport [TaifaMail::Transport]
      def initialize(transport)
        @transport = transport
      end

      # List every mailbox registered to the active org, regardless of
      # active/verification status.
      #
      # @return [Array<Hash>] each item has {id, email, display_name, domain_id, is_active, is_sandbox, created_at}
      def list
        @transport.request(:get, "/v1/mailboxes/")
      end

      # List only mailboxes that can currently be used as a send-from identity:
      # is_active=true AND the parent domain is verified. This is the "from"
      # picker source for compose, broadcasts, and contact bulk-sends.
      #
      # @return [Array<Hash>]
      def list_sendable
        @transport.request(:get, "/v1/mailboxes/sendable")
      end

      # Register a new mailbox (sending identity) on a domain owned by the org.
      # A mailbox only becomes sendable once it is active AND its parent domain
      # is verified.
      #
      # @param email [String]
      # @param display_name [String, nil]
      # @param domain_id [String]
      # @return [Hash]
      def create(email:, display_name: nil, domain_id:)
        @transport.request(:post, "/v1/mailboxes/",
                           body: Util.prune(email: email, display_name: display_name, domain_id: domain_id))
      end

      # Remove a mailbox. A mailbox that is referenced by scheduled sends or an
      # in-flight broadcast cannot be deleted (409).
      #
      # @param id [String]
      # @return [nil]
      def remove(id)
        @transport.request(:delete, "/v1/mailboxes/#{Util.escape(id)}")
      end

      # Flip a mailbox's active flag. Inactive mailboxes are excluded from
      # list_sendable and rejected as a send-from address (422).
      #
      # @param id [String]
      # @param is_active [Boolean]
      # @return [Hash]
      def set_active(id, is_active)
        @transport.request(:post, "/v1/mailboxes/#{Util.escape(id)}/toggle",
                           body: { is_active: is_active })
      end
    end
  end
end
