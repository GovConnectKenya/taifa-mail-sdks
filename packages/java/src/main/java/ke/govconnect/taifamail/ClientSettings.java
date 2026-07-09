package ke.govconnect.taifamail;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** IMAP/SMTP/POP connection settings returned when a mailbox is created. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ClientSettings {
    @JsonProperty("imap_host") public String imapHost;
    @JsonProperty("imap_port") public int imapPort;
    @JsonProperty("smtp_host") public String smtpHost;
    @JsonProperty("smtp_port") public int smtpPort;
    @JsonProperty("pop_host") public String popHost;
    @JsonProperty("pop_port") public int popPort;
    public String username;
    public String security;
    @JsonProperty("webmail_url") public String webmailUrl;
}
