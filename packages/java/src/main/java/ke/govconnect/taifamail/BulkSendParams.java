package ke.govconnect.taifamail;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Parameters for a templated bulk send to a contact list. Subject/html/text may
 * use {@code {{email}}}, {@code {{name}}}, and {@code {{metadata_key}}}
 * placeholders. Build with {@link #builder()}.
 */
public final class BulkSendParams {
    private final String mailboxId;
    private final String subject;
    private final String html;
    private final String text;
    private final List<String> tags;

    private BulkSendParams(Builder b) {
        this.mailboxId = b.mailboxId;
        this.subject = b.subject;
        this.html = b.html;
        this.text = b.text;
        this.tags = b.tags;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Build the JSON wire body. The caller injects {@code contact_list_id}; here
     * we map {@code mailboxId} to {@code mailbox_id}.
     */
    Map<String, Object> toWire(String listId) {
        if (mailboxId == null) throw new IllegalStateException("mailboxId is required");
        if (subject == null) throw new IllegalStateException("subject is required");
        Map<String, Object> m = Wire.map();
        m.put("contact_list_id", listId);
        m.put("mailbox_id", mailboxId);
        m.put("subject", subject);
        Wire.putIfNotNull(m, "html", html);
        Wire.putIfNotNull(m, "text", text);
        Wire.putIfNotNull(m, "tags", tags);
        return m;
    }

    /** Fluent builder for {@link BulkSendParams}. */
    public static final class Builder {
        private String mailboxId;
        private String subject;
        private String html;
        private String text;
        private List<String> tags;

        public Builder mailboxId(String id) { this.mailboxId = id; return this; }
        public Builder subject(String subject) { this.subject = subject; return this; }
        public Builder html(String html) { this.html = html; return this; }
        public Builder text(String text) { this.text = text; return this; }
        public Builder tag(String tag) { (tags = tags == null ? new ArrayList<>() : tags).add(tag); return this; }
        public Builder tags(List<String> tags) { this.tags = tags; return this; }

        public BulkSendParams build() { return new BulkSendParams(this); }
    }
}
