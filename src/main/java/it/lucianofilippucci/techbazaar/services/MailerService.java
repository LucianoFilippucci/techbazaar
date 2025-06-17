package it.lucianofilippucci.techbazaar.services;

import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;
import it.lucianofilippucci.techbazaar.helpers.MailTemplates.MailtrapMailTemplates;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.NotificationType;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.UserNotification;
import it.lucianofilippucci.techbazaar.helpers.exceptions.EmailException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Component
public class MailerService {
    @Value("${techbazaar.mailtrap.api-token}")
    private String apiToken;

    @Value("${techbazaar.mailtrap.mail-sender}")
    private String mailSender;

    private final MailtrapClient mailtrapClient;

    public MailerService() {
        MailtrapConfig config = new MailtrapConfig.Builder()
                .token(apiToken)
                .build();

        mailtrapClient = MailtrapClientFactory.createMailtrapClient(config);
    }

    public void changeEmail(String otp, String username, String receiver) throws EmailException {
        final MailtrapMail mail = MailtrapMail.builder()
                .from(new Address("noreply@homecitadel.ovh", "Techbazaar"))
                .to(List.of(new Address(receiver)))
                .templateUuid("1d05215f-883f-47dd-82b2-bbb94f298ec9")
                .templateVariables(Map.of(
                        "company_info_name", "Techbazaar",
                        "name", username,
                        "otp", otp
                ))
                .build();
        try {
            System.out.println(this.mailtrapClient.send(mail));
        } catch (Exception e) {
            System.out.println("Caught exception : " + e);
        }
    }

    public void sendNotification(String username, String receiver, MailtrapMail mail) throws EmailException {
        try {
            System.out.println(this.mailtrapClient.send(mail));
        } catch (Exception e) {
            System.out.println("Caught exception : " + e);
        }
    }
}
