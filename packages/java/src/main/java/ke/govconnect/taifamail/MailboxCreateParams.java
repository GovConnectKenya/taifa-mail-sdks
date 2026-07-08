package ke.govconnect.taifamail;

import java.util.Map;

/**
 * Parameters for creating a mailbox (sending identity). Build with
 * {@link #builder()}.
 */
public final class MailboxCreateParams {
    private final String email;
    private final String displayName;
    private final String domainId;

    private MailboxCreateParams(Builder b) {
        this.email = b.email;
        this.displayName = b.displayName;
        this.domainId = b.domainId;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Build the JSON wire body.
     */
    Map<String, Object> toWire() {
        if (email == null) throw new IllegalStateException("email is required");
        if (domainId == null) throw new IllegalStateException("domainId is required");
        Map<String, Object> m = Wire.map();
        m.put("email", email);
        m.put("domain_id", domainId);
        Wire.putIfNotNull(m, "display_name", displayName);
        return m;
    }

    /** Fluent builder for {@link MailboxCreateParams}. */
    public static final class Builder {
        private String email;
        private String displayName;
        private String domainId;

        public Builder email(String email) { this.email = email; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder domainId(String domainId) { this.domainId = domainId; return this; }

        public MailboxCreateParams build() { return new MailboxCreateParams(this); }
    }
}
