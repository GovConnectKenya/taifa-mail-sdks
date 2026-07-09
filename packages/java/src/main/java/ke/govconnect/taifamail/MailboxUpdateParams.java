package ke.govconnect.taifamail;

import java.util.Map;

/**
 * Parameters for updating a mailbox's display name and/or quota. Build with
 * {@link #builder()}.
 */
public final class MailboxUpdateParams {
    private final String displayName;
    private final Long quotaBytes;

    private MailboxUpdateParams(Builder b) {
        this.displayName = b.displayName;
        this.quotaBytes = b.quotaBytes;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Build the JSON wire body.
     */
    Map<String, Object> toWire() {
        Map<String, Object> m = Wire.map();
        Wire.putIfNotNull(m, "display_name", displayName);
        Wire.putIfNotNull(m, "quota_bytes", quotaBytes);
        return m;
    }

    /** Fluent builder for {@link MailboxUpdateParams}. */
    public static final class Builder {
        private String displayName;
        private Long quotaBytes;

        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder quotaBytes(Long quotaBytes) { this.quotaBytes = quotaBytes; return this; }

        public MailboxUpdateParams build() { return new MailboxUpdateParams(this); }
    }
}
