package ke.govconnect.taifamail;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A mailbox (sending identity) registered on a domain. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Mailbox {
    public String id;
    public String email;
    @JsonProperty("display_name") public String displayName;
    @JsonProperty("domain_id") public String domainId;
    @JsonProperty("is_active") public boolean isActive;
    @JsonProperty("is_sandbox") public boolean isSandbox;
    @JsonProperty("created_at") public String createdAt;
}
