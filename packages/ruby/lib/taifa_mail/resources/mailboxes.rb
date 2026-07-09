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
      # @return [Array<Hash>] each item has {id, org_id, domain_id, user_id,
      #   local_part, address, display_name, type, maildir, quota_bytes, active,
      #   storage_used_bytes, storage_used_at}
      def list
        @transport.request(:get, "/v1/mailboxes/")
      end

      # List only mailboxes that can currently be used as a send-from identity:
      # active=true AND the parent domain is verified. This is the "from"
      # picker source for compose, broadcasts, and contact bulk-sends.
      #
      # @return [Array<Hash>]
      def list_sendable
        @transport.request(:get, "/v1/mailboxes/sendable")
      end

      # List the mailboxes assigned to the authenticated user.
      #
      # @return [Array<Hash>]
      def list_mine
        @transport.request(:get, "/v1/mailboxes/mine")
      end

      # Fetch a single mailbox by id.
      #
      # @param id [String]
      # @return [Hash]
      def get(id)
        @transport.request(:get, "/v1/mailboxes/#{Util.escape(id)}")
      end

      # Register a new mailbox (sending identity) on a domain owned by the org.
      # +local_part+ is the part before the @; the full +address+ is derived
      # from it and the domain. Returns the new mailbox plus its one-time
      # +app_password+ and +client_settings+; the app password is shown only
      # once. A mailbox only becomes sendable once it is active AND its parent
      # domain is verified.
      #
      # @param local_part [String]
      # @param domain_id [String]
      # @param display_name [String, nil]
      # @param quota_bytes [Integer, nil]
      # @param type [String, nil]
      # @return [Hash] with keys {mailbox, app_password, client_settings}
      def create(local_part:, domain_id:, display_name: nil, quota_bytes: nil, type: nil)
        @transport.request(:post, "/v1/mailboxes/",
                           body: Util.prune(local_part: local_part, domain_id: domain_id,
                                            display_name: display_name, quota_bytes: quota_bytes, type: type))
      end

      # Update a mailbox's display name and/or quota.
      #
      # @param id [String]
      # @param display_name [String, nil]
      # @param quota_bytes [Integer, nil]
      # @return [Hash]
      def update(id, display_name: nil, quota_bytes: nil)
        @transport.request(:patch, "/v1/mailboxes/#{Util.escape(id)}",
                           body: Util.prune(display_name: display_name, quota_bytes: quota_bytes))
      end

      # Reactivate a suspended mailbox so it can send again and reappears in
      # list_sendable.
      #
      # @param id [String]
      # @return [Hash]
      def activate(id)
        @transport.request(:post, "/v1/mailboxes/#{Util.escape(id)}/activate")
      end

      # Suspend a mailbox. It drops out of list_sendable and is rejected as a
      # send-from address (422).
      #
      # @param id [String]
      # @return [Hash]
      def suspend(id)
        @transport.request(:post, "/v1/mailboxes/#{Util.escape(id)}/suspend")
      end

      # Remove a mailbox. A mailbox that is referenced by scheduled sends or an
      # in-flight broadcast cannot be deleted (409).
      #
      # @param id [String]
      # @return [nil]
      def remove(id)
        @transport.request(:delete, "/v1/mailboxes/#{Util.escape(id)}")
      end
    end
  end
end
