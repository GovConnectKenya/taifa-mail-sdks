package ke.govconnect.taifamail;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Result of {@link Mailboxes#create(MailboxCreateParams)}: the new mailbox plus
 * its one-time app password and ready-to-use client settings. The
 * {@link #appPassword} is shown only once and is never retrievable again.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class MailboxCreateResult {
    public Mailbox mailbox;
    @JsonProperty("app_password") public String appPassword;
    @JsonProperty("client_settings") public ClientSettings clientSettings;
}
