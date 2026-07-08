package ke.govconnect.taifamail;

import java.util.Map;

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
     * (is_active=true AND parent domain is verified). This is the "from" picker
     * source for compose, broadcasts, and contact bulk-sends.
     *
     * @return the sendable mailboxes.
     */
    public java.util.List<Mailbox> listSendable() {
        return transport.request("GET", "/v1/mailboxes/sendable", null, transport.listType(Mailbox.class));
    }

    /**
     * Register a new mailbox (sending identity) on a domain owned by the org.
     * A mailbox only becomes sendable once it is active AND its parent domain is
     * verified.
     *
     * @param params the creation parameters.
     * @return the created mailbox.
     */
    public Mailbox create(MailboxCreateParams params) {
        return transport.request("POST", "/v1/mailboxes/", params.toWire(), transport.type(Mailbox.class));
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

    /**
     * Flip a mailbox's active flag. Inactive mailboxes are excluded from
     * listSendable() and rejected as a send-from address.
     *
     * @param id the mailbox id.
     * @param isActive whether the mailbox should be active.
     * @return the updated mailbox.
     */
    public Mailbox setActive(String id, boolean isActive) {
        Map<String, Object> body = Wire.map();
        body.put("is_active", isActive);
        return transport.request("POST", "/v1/mailboxes/" + Query.enc(id) + "/toggle", body, transport.type(Mailbox.class));
    }
}
