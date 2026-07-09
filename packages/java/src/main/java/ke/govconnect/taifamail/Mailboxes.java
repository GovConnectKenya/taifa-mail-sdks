package ke.govconnect.taifamail;

/** Manage mailboxes (sending identities). Accessed as {@code client.mailboxes()}. */
public final class Mailboxes {

    private final ApiTransport transport;

    Mailboxes(ApiTransport transport) {
        this.transport = transport;
    }

    /**
     * List all mailboxes registered to the active org, regardless of active or
     * verification status.
     *
     * @return the mailboxes.
     */
    public java.util.List<Mailbox> list() {
        return transport.request("GET", "/v1/mailboxes/", null, transport.listType(Mailbox.class));
    }

    /**
     * List only mailboxes that can currently be used as a send-from identity
     * (active=true AND parent domain is verified). This is the "from" picker
     * source for compose, broadcasts, and contact bulk-sends.
     *
     * @return the sendable mailboxes.
     */
    public java.util.List<Mailbox> listSendable() {
        return transport.request("GET", "/v1/mailboxes/sendable", null, transport.listType(Mailbox.class));
    }

    /**
     * List the mailboxes assigned to the authenticated user.
     *
     * @return the caller's mailboxes.
     */
    public java.util.List<Mailbox> listMine() {
        return transport.request("GET", "/v1/mailboxes/mine", null, transport.listType(Mailbox.class));
    }

    /**
     * Fetch a single mailbox by id.
     *
     * @param id the mailbox id.
     * @return the mailbox.
     */
    public Mailbox get(String id) {
        return transport.request("GET", "/v1/mailboxes/" + Query.enc(id), null, transport.type(Mailbox.class));
    }

    /**
     * Register a new mailbox (sending identity) on a domain owned by the org.
     * The local part is the part before the {@code @}; the full address is
     * derived from it and the domain. Returns the new mailbox plus its one-time
     * app password and client settings; the app password is shown only once. A
     * mailbox only becomes sendable once it is active AND its parent domain is
     * verified.
     *
     * @param params the creation parameters.
     * @return the created mailbox with its app password and client settings.
     */
    public MailboxCreateResult create(MailboxCreateParams params) {
        return transport.request("POST", "/v1/mailboxes/", params.toWire(), transport.type(MailboxCreateResult.class));
    }

    /**
     * Update a mailbox's display name and/or quota.
     *
     * @param id the mailbox id.
     * @param params the update parameters.
     * @return the updated mailbox.
     */
    public Mailbox update(String id, MailboxUpdateParams params) {
        return transport.request("PATCH", "/v1/mailboxes/" + Query.enc(id), params.toWire(), transport.type(Mailbox.class));
    }

    /**
     * Reactivate a suspended mailbox so it can send again and reappears in
     * listSendable().
     *
     * @param id the mailbox id.
     * @return the updated mailbox.
     */
    public Mailbox activate(String id) {
        return transport.request("POST", "/v1/mailboxes/" + Query.enc(id) + "/activate", null, transport.type(Mailbox.class));
    }

    /**
     * Suspend a mailbox. It drops out of listSendable() and is rejected as a
     * send-from address (422).
     *
     * @param id the mailbox id.
     * @return the updated mailbox.
     */
    public Mailbox suspend(String id) {
        return transport.request("POST", "/v1/mailboxes/" + Query.enc(id) + "/suspend", null, transport.type(Mailbox.class));
    }

    /**
     * Remove a mailbox. A mailbox that is referenced by scheduled sends or an
     * in-flight broadcast cannot be deleted (409).
     *
     * @param id the mailbox id.
     */
    public void remove(String id) {
        transport.request("DELETE", "/v1/mailboxes/" + Query.enc(id), null, transport.type(Void.class));
    }
}
