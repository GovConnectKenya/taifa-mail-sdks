/**
 * Official Java client for Taifa Mail.
 *
 * <p>Email delivery for Kenyan government ministries, counties, and agencies:
 * send notices, confirmations, and bulletins from your institution's official domain.
 *
 * <p>The entry point is {@link ke.govconnect.taifamail.TaifaMailClient}. Messages are
 * built with the fluent {@link ke.govconnect.taifamail.SendEmail#builder()}; failures
 * surface as {@link ke.govconnect.taifamail.TaifaMailException}.
 *
 * <pre>{@code
 * TaifaMailClient taifamail = new TaifaMailClient("axm_k_your_api_key");
 * SendEmailResult res = taifamail.emails().send(SendEmail.builder()
 *     .from("hello@yourdomain.com", "Your Shop")
 *     .to("customer@example.com")
 *     .subject("Your receipt")
 *     .html("<p>Thanks for your order.</p>")
 *     .build());
 * }</pre>
 */
package ke.govconnect.taifamail;
