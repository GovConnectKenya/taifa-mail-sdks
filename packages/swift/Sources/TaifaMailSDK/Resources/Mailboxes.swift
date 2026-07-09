import Foundation

/// The `mailboxes` resource. Accessed as `taifamail.mailboxes`.
public final class Mailboxes {
    private let http: Transport
    init(_ http: Transport) { self.http = http }

    /// List all mailboxes in the active workspace, regardless of active status.
    public func list() async throws -> [Mailbox] {
        try await http.request("GET", "/v1/mailboxes/")
    }

    /// List only mailboxes that can currently be used as a send-from identity
    /// (active=true AND parent domain is verified).
    public func listSendable() async throws -> [Mailbox] {
        try await http.request("GET", "/v1/mailboxes/sendable")
    }

    /// List the mailboxes assigned to the authenticated user.
    public func listMine() async throws -> [Mailbox] {
        try await http.request("GET", "/v1/mailboxes/mine")
    }

    /// Fetch a single mailbox by id.
    public func get(_ id: String) async throws -> Mailbox {
        try await http.request("GET", "/v1/mailboxes/\(esc(id))")
    }

    /// Register a new mailbox (sending identity) on a domain owned by the org.
    /// `localPart` is the part before the `@`; the full address is derived from
    /// it and the domain. Returns the new mailbox plus its one-time app password
    /// and client settings; the app password is shown only once.
    public func create(
        localPart: String,
        domainId: String,
        displayName: String? = nil,
        quotaBytes: Int? = nil,
        type: String? = nil
    ) async throws -> MailboxCreateResult {
        let body = RequestBody([
            ("local_part", .string(localPart)),
            ("domain_id", .string(domainId)),
            ("display_name", displayName.map(JSONValue.string)),
            ("quota_bytes", quotaBytes.map { JSONValue.number(Double($0)) }),
            ("type", type.map(JSONValue.string))
        ])
        return try await http.request("POST", "/v1/mailboxes/", body: body)
    }

    /// Update a mailbox's display name and/or quota.
    public func update(
        _ id: String,
        displayName: String? = nil,
        quotaBytes: Int? = nil
    ) async throws -> Mailbox {
        let body = RequestBody([
            ("display_name", displayName.map(JSONValue.string)),
            ("quota_bytes", quotaBytes.map { JSONValue.number(Double($0)) })
        ])
        return try await http.request("PATCH", "/v1/mailboxes/\(esc(id))", body: body)
    }

    /// Reactivate a suspended mailbox so it can send again and reappears in
    /// ``listSendable()``.
    public func activate(_ id: String) async throws -> Mailbox {
        try await http.request("POST", "/v1/mailboxes/\(esc(id))/activate")
    }

    /// Suspend a mailbox. It drops out of ``listSendable()`` and is rejected as a
    /// send-from address (422).
    public func suspend(_ id: String) async throws -> Mailbox {
        try await http.request("POST", "/v1/mailboxes/\(esc(id))/suspend")
    }

    /// Remove a mailbox.
    public func remove(_ id: String) async throws {
        try await http.requestVoid("DELETE", "/v1/mailboxes/\(esc(id))")
    }
}
