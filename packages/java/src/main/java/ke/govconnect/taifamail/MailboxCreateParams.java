package ke.govconnect.taifamail;

import java.util.Map;

/**
 * Parameters for creating a mailbox (sending identity). Build with
 * {@link #builder()}.
 */
public final class MailboxCreateParams {
    private final String localPart;
    private final String domainId;
    private final String displayName;
    private final Long quotaBytes;
    private final String type;

    private MailboxCreateParams(Builder b) {
        this.localPart = b.localPart;
        this.domainId = b.domainId;
        this.displayName = b.displayName;
        this.quotaBytes = b.quotaBytes;
        this.type = b.type;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Build the JSON wire body.
     */
    Map<String, Object> toWire() {
        if (localPart == null) throw new IllegalStateException("localPart is required");
        if (domainId == null) throw new IllegalStateException("domainId is required");
        Map<String, Object> m = Wire.map();
        m.put("local_part", localPart);
        m.put("domain_id", domainId);
        Wire.putIfNotNull(m, "display_name", displayName);
        Wire.putIfNotNull(m, "quota_bytes", quotaBytes);
        Wire.putIfNotNull(m, "type", type);
        return m;
    }

    /** Fluent builder for {@link MailboxCreateParams}. */
    public static final class Builder {
        private String localPart;
        private String domainId;
        private String displayName;
        private Long quotaBytes;
        private String type;

        /** The part before the {@code @} (max 64 chars); the full address is derived from it and the domain. */
        public Builder localPart(String localPart) { this.localPart = localPart; return this; }
        public Builder domainId(String domainId) { this.domainId = domainId; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder quotaBytes(Long quotaBytes) { this.quotaBytes = quotaBytes; return this; }
        /** Mailbox type; defaults to {@code person} server-side. */
        public Builder type(String type) { this.type = type; return this; }

        public MailboxCreateParams build() { return new MailboxCreateParams(this); }
    }
}
