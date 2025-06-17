package it.lucianofilippucci.techbazaar.helpers.NotificationSystem;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserNotification {
    private NotificationType type;
    private String message;
    private int code;
    private String from;
    private String subject;
    private String roomId;
    private String additionalData;
}


