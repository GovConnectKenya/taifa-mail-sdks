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
    /// (is_active=true AND parent domain is verified).
    public func listSendable() async throws -> [Mailbox] {
        try await http.request("GET", "/v1/mailboxes/sendable")
    }

    /// Register a new mailbox (sending identity) on a domain owned by the org.
    public func create(email: String, displayName: String? = nil, domainId: String) async throws -> Mailbox {
        let body = RequestBody([
            ("email", .string(email)),
            ("display_name", displayName.map(JSONValue.string)),
            ("domain_id", .string(domainId))
        ])
        return try await http.request("POST", "/v1/mailboxes/", body: body)
    }

    /// Remove a mailbox.
    public func remove(_ id: String) async throws {
        try await http.requestVoid("DELETE", "/v1/mailboxes/\(esc(id))")
    }

    /// Flip a mailbox's active flag. Inactive mailboxes are excluded from
    /// listSendable and rejected as a send-from address.
    public func setActive(_ id: String, isActive: Bool) async throws -> Mailbox {
        let body = RequestBody([
            ("is_active", .bool(isActive))
        ])
        return try await http.request("POST", "/v1/mailboxes/\(esc(id))/toggle", body: body)
    }
}
