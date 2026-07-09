package ke.govconnect.taifamail;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A mailbox (sending identity) registered on a domain. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Mailbox {
    public String id;
    @JsonProperty("org_id") public String orgId;
    @JsonProperty("domain_id") public String domainId;
    @JsonProperty("user_id") public String userId;
    @JsonProperty("local_part") public String localPart;
    /** The full email address (local_part@domain). */
    public String address;
    @JsonProperty("display_name") public String displayName;
    public String type;
    public String maildir;
    @JsonProperty("quota_bytes") public long quotaBytes;
    public boolean active;
    /** Bytes of storage used, snapshotted server-side; null if never scanned. */
    @JsonProperty("storage_used_bytes") public Long storageUsedBytes;
    /** When {@link #storageUsedBytes} was last snapshotted; null if never scanned. */
    @JsonProperty("storage_used_at") public String storageUsedAt;
}
