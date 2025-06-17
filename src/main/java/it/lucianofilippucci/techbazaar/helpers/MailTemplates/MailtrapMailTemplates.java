package it.lucianofilippucci.techbazaar.helpers.MailTemplates;

import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;

import java.util.List;
import java.util.Map;

public class MailtrapMailTemplates {

    public static MailtrapMail getAuctionEndTemplate(String subject, String email, String auctionId, String body) {
        return MailtrapMail.builder()
                .from(new Address("noreply@homecitadel.ovh", "Techbazaar"))
                .to(List.of(new Address(email)))
                .templateUuid("24af6f5b-206a-477d-b844-40964cca216e")
                .templateVariables(Map.of(
                        "subject", subject,
                        "body", body,
                        "auctionid", auctionId
                ))
                .build();

    }

    public static MailtrapMail getChatMessageTemplate(String subject, String email, String body ) {
        return MailtrapMail.builder()
                .from(new Address("noreply@homecitadel.ovh", "Techbazaar"))
                .to(List.of(new Address(email)))
                .templateUuid("4f2c3b99-7b80-4857-b0c7-57e63515028f")
                .templateVariables(Map.of(
                        "subject", subject,
                        "body", body
                ))
                .build();
    }

    public static MailtrapMail getChangeMailTemplate(String username, String otp, String email) {
        return MailtrapMail.builder()
                .from(new Address("noreply@homecitadel.ovh", "Techbazaar"))
                .to(List.of(new Address(email)))
                .templateUuid("1d05215f-883f-47dd-82b2-bbb94f298ec9")
                .templateVariables(Map.of(
                        "name", username,
                        "otp", otp
                ))
                .build();
    }

    public static MailtrapMail getPasswordResetTemplate(String username, String email, String url) {
        return MailtrapMail.builder()
                .from(new Address("noreply@homecitadel.ovh", "Techbazaar"))
                .to(List.of(new Address(email)))
                .templateUuid("1d05215f-883f-47dd-82b2-bbb94f298ec9")
                .templateVariables(Map.of(
                        "name", username,
                        "email", email,
                        "url", url
                ))
                .build();
    }
}
